package com.manacommunity.sports.sportsops.service;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.sports.sportsops.entity.OpenPlayParticipant;
import com.manacommunity.sports.sportsops.entity.OpenPlaySession;
import com.manacommunity.sports.sportsops.repository.OpenPlayParticipantRepository;
import com.manacommunity.sports.sportsops.repository.OpenPlaySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OpenPlayService {
    public static final String STATUS_JOINED = "JOINED";
    public static final String STATUS_HOLD = "HOLD_PENDING_PAYMENT";
    public static final String STATUS_WAITLISTED = "WAITLISTED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final Duration HOLD_DURATION = Duration.ofMinutes(15);

    private final OpenPlaySessionRepository sessionRepo;
    private final OpenPlayParticipantRepository participantRepo;

    @Autowired(required = false)
    private AppUserRepository userRepository;

    public List<OpenPlaySession> listOpen(Long communityId) {
        return sessionRepo.findByCommunityIdAndStatus(communityId, "OPEN");
    }

    @Transactional(readOnly = true)
    public List<OpenPlaySession> listPublicOpen(String sport, String skillLevel) {
        String sportFilter = sport == null ? "" : sport.trim().toLowerCase(Locale.ROOT);
        String skillFilter = skillLevel == null ? "" : skillLevel.trim().toLowerCase(Locale.ROOT);
        return sessionRepo.findByStatusOrderBySessionDateAscStartTimeAsc("OPEN").stream()
                .filter(s -> Boolean.TRUE.equals(s.getAllowExternalPlayers()))
                .filter(s -> sportFilter.isEmpty() || (s.getSport() != null
                        && s.getSport().toLowerCase(Locale.ROOT).contains(sportFilter)))
                .filter(s -> skillFilter.isEmpty() || (s.getSkillLevel() != null
                        && s.getSkillLevel().toLowerCase(Locale.ROOT).contains(skillFilter)))
                .toList();
    }

    public List<OpenPlaySession> listAll(Long communityId) {
        return sessionRepo.findByCommunityId(communityId);
    }

    @Transactional
    public OpenPlaySession create(OpenPlaySession session) {
        return sessionRepo.save(session);
    }

    @Transactional
    public OpenPlayParticipant join(Long communityId, Long sessionId, Long userId) {
        OpenPlaySession session = sessionRepo.findByIdForUpdate(sessionId)
            .filter(s -> "OPEN".equals(s.getStatus()))
            .filter(s -> (communityId != null && communityId.equals(s.getCommunityId()))
                    || Boolean.TRUE.equals(s.getAllowExternalPlayers()))
            .orElseThrow(() -> new IllegalArgumentException("Session not available"));
        expireStaleHoldsForSession(session);
        int count = countActiveSeats(sessionId);
        if (count >= session.getMaxPlayers()) {
            throw new IllegalStateException("Session is full");
        }
        var existingOpt = participantRepo.findBySessionIdAndUserId(sessionId, userId);
        if (existingOpt.isPresent() && !isInactiveStatus(existingOpt.get().getStatus())) {
            throw new IllegalStateException("Already joined");
        }
        boolean isExternalCaller = communityId == null || !communityId.equals(session.getCommunityId());
        if (isExternalCaller && session.getMaxExternalPlayers() != null) {
            if (session.getMaxExternalPlayers() <= 0
                    || countExternalActive(session) >= session.getMaxExternalPlayers()) {
                throw new IllegalStateException("External player slots are full");
            }
        }
        OpenPlayParticipant p = existingOpt.orElseGet(OpenPlayParticipant::new);
        p.setSessionId(sessionId);
        p.setUserId(userId);
        p.setWaitlistPosition(null);
        p.setIsExternal(isExternalCaller);
        p.setPaymentOrderId(null);
        if (isExternalCaller && isPaidSession(session)) {
            placeOnPaymentHold(p);
        } else {
            p.setStatus(STATUS_JOINED);
            p.setHoldExpiresAt(null);
            if (isExternalCaller) {
                issueGatePass(p, session);
            } else {
                p.setGatePassCode(null);
                p.setGatePassExpiresAt(null);
            }
        }
        return participantRepo.save(p);
    }

    @Transactional
    public OpenPlayParticipant joinWaitlist(Long communityId, Long sessionId, Long userId) {
        OpenPlaySession session = sessionRepo.findByIdForUpdate(sessionId)
            .filter(s -> "OPEN".equals(s.getStatus()))
            .filter(s -> (communityId != null && communityId.equals(s.getCommunityId()))
                    || Boolean.TRUE.equals(s.getAllowExternalPlayers()))
            .orElseThrow(() -> new IllegalArgumentException("Session not available"));
        var existingOpt = participantRepo.findBySessionIdAndUserId(sessionId, userId);
        if (existingOpt.isPresent() && !isInactiveStatus(existingOpt.get().getStatus())) {
            throw new IllegalStateException("Already joined or waitlisted");
        }
        boolean isExternalCaller = communityId == null || !communityId.equals(session.getCommunityId());
        List<OpenPlayParticipant> waitlisted =
                participantRepo.findBySessionIdAndStatusOrderByWaitlistPositionAsc(sessionId, STATUS_WAITLISTED);
        int nextPos = waitlisted.stream()
                .map(OpenPlayParticipant::getWaitlistPosition)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
        OpenPlayParticipant p = existingOpt.orElseGet(OpenPlayParticipant::new);
        p.setSessionId(sessionId);
        p.setUserId(userId);
        p.setStatus(STATUS_WAITLISTED);
        p.setIsExternal(isExternalCaller);
        p.setWaitlistPosition(nextPos);
        p.setHoldExpiresAt(null);
        p.setPaymentOrderId(null);
        p.setGatePassCode(null);
        p.setGatePassExpiresAt(null);
        return participantRepo.save(p);
    }

    @Transactional
    public OpenPlayParticipant leaveAndPromote(Long sessionId, Long userId) {
        OpenPlaySession session = sessionRepo.findByIdForUpdate(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        OpenPlayParticipant target = participantRepo.findBySessionIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Participant not found in session"));
        boolean heldSeat = STATUS_JOINED.equalsIgnoreCase(target.getStatus())
                || STATUS_HOLD.equalsIgnoreCase(target.getStatus());
        target.setStatus(STATUS_CANCELLED);
        target.setGatePassCode(null);
        target.setGatePassExpiresAt(null);
        target.setWaitlistPosition(null);
        target.setHoldExpiresAt(null);
        participantRepo.save(target);

        if (!heldSeat) {
            return null;
        }
        return promoteNextEligible(session);
    }

    @Transactional
    public OpenPlayParticipant confirmPayment(Long sessionId, Long userId, Long paymentOrderId) {
        OpenPlaySession session = sessionRepo.findByIdForUpdate(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        OpenPlayParticipant p = participantRepo.findBySessionIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        if (STATUS_JOINED.equalsIgnoreCase(p.getStatus())
                && paymentOrderId != null && paymentOrderId.equals(p.getPaymentOrderId())) {
            return p;
        }
        if (!STATUS_HOLD.equalsIgnoreCase(p.getStatus())) {
            throw new IllegalStateException("Participant does not have an active payment hold");
        }
        if (p.getHoldExpiresAt() != null && !p.getHoldExpiresAt().isAfter(Instant.now())) {
            p.setStatus(STATUS_EXPIRED);
            p.setHoldExpiresAt(null);
            participantRepo.save(p);
            promoteNextEligible(session);
            throw new IllegalStateException("Payment hold expired");
        }
        p.setStatus(STATUS_JOINED);
        p.setConfirmed(true);
        p.setPaymentOrderId(paymentOrderId);
        p.setHoldExpiresAt(null);
        if (Boolean.TRUE.equals(p.getIsExternal())) {
            issueGatePass(p, session);
        }
        return participantRepo.save(p);
    }

    @Transactional
    public int releaseExpiredHolds(Long sessionId) {
        OpenPlaySession session = sessionRepo.findByIdForUpdate(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        return expireStaleHoldsForSession(session);
    }

    private int expireStaleHoldsForSession(OpenPlaySession session) {
        List<OpenPlayParticipant> holds = participantRepo.findBySessionIdAndStatus(session.getId(), STATUS_HOLD);
        if (holds == null || holds.isEmpty()) return 0;
        Instant now = Instant.now();
        int expired = 0;
        for (OpenPlayParticipant hold : holds) {
            if (hold.getHoldExpiresAt() != null && !hold.getHoldExpiresAt().isAfter(now)) {
                hold.setStatus(STATUS_EXPIRED);
                hold.setHoldExpiresAt(null);
                hold.setGatePassCode(null);
                hold.setGatePassExpiresAt(null);
                participantRepo.save(hold);
                expired++;
                promoteNextEligible(session);
            }
        }
        return expired;
    }

    private OpenPlayParticipant promoteNextEligible(OpenPlaySession session) {
        long externalActive = countExternalActive(session);
        List<OpenPlayParticipant> waitlisted =
                participantRepo.findBySessionIdAndStatusOrderByWaitlistPositionAsc(session.getId(), STATUS_WAITLISTED);
        for (OpenPlayParticipant candidate : waitlisted) {
            boolean candExternal = Boolean.TRUE.equals(candidate.getIsExternal());
            if (candExternal && session.getMaxExternalPlayers() != null
                    && externalActive >= session.getMaxExternalPlayers()) {
                continue;
            }
            candidate.setWaitlistPosition(null);
            if (candExternal && isPaidSession(session)) {
                placeOnPaymentHold(candidate);
            } else {
                candidate.setStatus(STATUS_JOINED);
                candidate.setHoldExpiresAt(null);
                if (candExternal) issueGatePass(candidate, session);
            }
            return participantRepo.save(candidate);
        }
        return null;
    }

    private int countActiveSeats(Long sessionId) {
        return participantRepo.countBySessionIdAndStatus(sessionId, STATUS_JOINED)
                + participantRepo.countBySessionIdAndStatus(sessionId, STATUS_HOLD);
    }

    private static boolean isPaidSession(OpenPlaySession session) {
        return session.getEntryFeeInr() != null && session.getEntryFeeInr().signum() > 0;
    }

    private static boolean isInactiveStatus(String status) {
        return STATUS_CANCELLED.equalsIgnoreCase(status) || STATUS_EXPIRED.equalsIgnoreCase(status);
    }

    private static void placeOnPaymentHold(OpenPlayParticipant p) {
        p.setStatus(STATUS_HOLD);
        p.setConfirmed(false);
        p.setHoldExpiresAt(Instant.now().plus(HOLD_DURATION));
        p.setGatePassCode(null);
        p.setGatePassExpiresAt(null);
    }

    private long countExternalActive(OpenPlaySession session) {
        List<OpenPlayParticipant> existing = participantRepo.findBySessionId(session.getId()).stream()
                .filter(p -> p.getStatus() == null
                        || STATUS_JOINED.equalsIgnoreCase(p.getStatus())
                        || STATUS_HOLD.equalsIgnoreCase(p.getStatus()))
                .toList();
        if (userRepository == null) {
            return existing.stream().filter(p -> Boolean.TRUE.equals(p.getIsExternal())).count();
        }
        List<Long> existingUserIds = existing.stream()
                .map(OpenPlayParticipant::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (existingUserIds.isEmpty()) return 0;
        return userRepository.findAllById(existingUserIds).stream()
                .filter(u -> isExternalUser(u, session.getCommunityId()))
                .count();
    }

    private static void issueGatePass(OpenPlayParticipant p, OpenPlaySession session) {
        String code = "OP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        p.setGatePassCode(code);
        Instant expires = (session.getSessionDate() != null && session.getEndTime() != null)
                ? ZonedDateTime.of(session.getSessionDate(), session.getEndTime(), ZoneOffset.UTC).plusHours(1).toInstant()
                : Instant.now().plus(Duration.ofHours(24));
        p.setGatePassExpiresAt(expires);
    }

    private boolean isExternalUser(AppUser user, Long sessionCommunityId) {
        return user.getCommunity() == null || user.getCommunity().getId() == null
                || !sessionCommunityId.equals(user.getCommunity().getId());
    }

    @Transactional
    public OpenPlaySession close(Long communityId, Long sessionId) {
        OpenPlaySession session = sessionRepo.findById(sessionId)
            .filter(s -> s.getCommunityId().equals(communityId))
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setStatus("CLOSED");
        return sessionRepo.save(session);
    }

    @Transactional(readOnly = true)
    public List<OpenPlayParticipant> participants(Long communityId, Long sessionId) {
        sessionRepo.findById(sessionId)
            .filter(s -> communityId != null && communityId.equals(s.getCommunityId()))
            .orElseThrow(() -> new IllegalArgumentException("Session not found in community"));
        return participantRepo.findBySessionId(sessionId);
    }

    public List<OpenPlayParticipant> participants(Long sessionId) {
        return participantRepo.findBySessionId(sessionId);
    }
}
