package com.manacommunity.sports.unit.service;

import com.manacommunity.common.exception.AuctionStateException;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.security.AuditService;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.sports.model.AuctionConfig;
import com.manacommunity.sports.model.AuctionPlayer;
import com.manacommunity.sports.model.SportsEvent;
import com.manacommunity.sports.repository.*;
import com.manacommunity.sports.service.AuctionWebSocketService;
import com.manacommunity.sports.service.NotificationManagementService;
import com.manacommunity.sports.service.impl.AuctionServiceImpl;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SportsTenantIsolationTest {

    @Mock private AuctionConfigRepository configRepo;
    @Mock private AuctionPlayerRepository playerRepo;
    @Mock private AuctionBidRepository bidRepo;
    @Mock private AuctionTeamRepository teamRepo;
    @Mock private AuctionSessionLogRepository logRepo;
    @Mock private SportMetaRepository sportRepo;
    @Mock private AppUserRepository userRepo;
    @Mock private AuctionConfigCategoryRepository auctionConfigCategoryRepo;
    @Mock private AuctionDisputeCommitteeRepository committeeRepo;
    @Mock private SportsEventRegistrationRepository registrationRepo;
    @Mock private SportsEventRepository eventRepo;
    @Mock private AuditService auditService;
    @Mock private MeterRegistry meterRegistry;
    @Mock private NotificationManagementService notificationService;
    @Mock private AuctionWebSocketService auctionWs;

    @Test
    void auctionVerifyConfigAndPlayerRejectCrossCommunityAccess() {
        AuctionServiceImpl service = new AuctionServiceImpl(
                configRepo, playerRepo, bidRepo, teamRepo, logRepo, sportRepo, userRepo,
                auctionConfigCategoryRepo, committeeRepo, registrationRepo, eventRepo,
                auditService, meterRegistry, notificationService, auctionWs);

        Community comm2 = Community.builder().id(2L).build();
        SportsEvent eventComm2 = new SportsEvent();
        eventComm2.setCommunity(comm2);
        AuctionConfig config = AuctionConfig.builder().id(10L).event(eventComm2).build();
        AuctionPlayer player = AuctionPlayer.builder().id(20L).config(config).build();

        when(configRepo.findById(10L)).thenReturn(Optional.of(config));
        when(playerRepo.findById(20L)).thenReturn(Optional.of(player));

        assertThrows(AccessDeniedException.class, () -> service.verifyConfigCommunity(10L, 1L));
        assertThrows(AccessDeniedException.class, () -> service.verifyPlayerCommunity(20L, 1L));
    }
}
