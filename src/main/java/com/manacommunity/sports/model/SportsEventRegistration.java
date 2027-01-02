package com.manacommunity.sports.model;

import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.sports.legacy.support.FamilyMember;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "sports_event_registration")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SportsEventRegistration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private SportsEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_member_id")
    private FamilyMember familyMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private AppUser reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private PlayerCategory category;

    @Enumerated(EnumType.STRING)
    private SportsEvent.MatchFormat matchType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "format_id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private SportsEventFormat eventFormat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_user_id")
    private AppUser partner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_family_member_id")
    private FamilyMember partnerFamilyMember;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RegistrationStatus status = RegistrationStatus.PENDING;

    private String playerName;
    private String email;
    private String relation;
    private String flatNumber;
    private Integer age;
    private String role;

    @Column(name = "reject_reason", length = 1000)
    private String rejectReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_confirmation_status")
    private PartnerConfirmationStatus partnerConfirmationStatus;

    @Column(name = "partner_confirmed_at")
    private LocalDateTime partnerConfirmedAt;

    @Column(name = "partner_decline_reason", length = 1000)
    private String partnerDeclineReason;

    @Column(name = "looking_for_partner")
    @Builder.Default
    private Boolean lookingForPartner = false;

    @Column(name = "partner_search_updated_at")
    private LocalDateTime partnerSearchUpdatedAt;

    @Builder.Default
    private Boolean captainNomination = false;
    @Builder.Default
    private Boolean captainConfirmation = false;
    private String proposedTeamName;

    @Column(name = "team_logo_url", columnDefinition = "TEXT")
    private String teamLogoUrl;

    @Column(name = "team_logo_emoji", length = 16)
    private String teamLogoEmoji;

    @Column(name = "seed")
    private Integer seed;

    @Column(name = "cricheroes_url", length = 500)
    private String cricheroesUrl;

    @Column(name = "cricheroes_id", length = 100)
    private String cricheroesId;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_source", length = 32)
    @Builder.Default
    private RegistrationSource registrationSource = RegistrationSource.MANA_NATIVE;

    @Column(length = 50)
    private String phone;

    @Column(name = "external_response_id", length = 255)
    private String externalResponseId;

    @Column(name = "external_form_id")
    private Long externalFormId;

    @Column(name = "is_external_guest")
    @Builder.Default
    private Boolean isExternalGuest = false;

    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RegistrationSource { MANA_NATIVE, GOOGLE_FORMS, EXTERNAL_FORM }
    public enum RegistrationStatus { PENDING, REGISTERED, CONFIRMED, WITHDRAWN, REJECTED }
    public enum PartnerConfirmationStatus { PENDING, CONFIRMED, DECLINED }
}
