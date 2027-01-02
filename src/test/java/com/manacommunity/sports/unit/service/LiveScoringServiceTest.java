package com.manacommunity.sports.unit.service;

import com.manacommunity.sports.model.scheduler.MatchStatus;
import com.manacommunity.sports.dto.scheduler.BallEventRequest;
import com.manacommunity.sports.dto.scheduler.BallEventResponse;
import com.manacommunity.sports.model.AuctionConfig;
import com.manacommunity.sports.model.AuctionPlayer;
import com.manacommunity.sports.model.AuctionTeam;
import com.manacommunity.sports.model.scheduler.MatchBallEvent;
import com.manacommunity.sports.model.scheduler.TournamentMatch;
import com.manacommunity.sports.repository.AuctionPlayerRepository;
import com.manacommunity.sports.repository.scheduler.MatchBallEventRepository;
import com.manacommunity.sports.repository.scheduler.TournamentMatchRepository;
import com.manacommunity.sports.service.scheduler.LiveScoringService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiveScoringServiceTest {

    @Mock private MatchBallEventRepository ballRepo;
    @Mock private TournamentMatchRepository matchRepo;
    @Mock private AuctionPlayerRepository playerRepo;

    @InjectMocks private LiveScoringService liveScoringService;

    @Test
    void recordBall_withoutPlayerIds_usesFallbackSquadOrStandInPlayers() {
        AuctionConfig config = AuctionConfig.builder().id(5L).build();
        AuctionTeam teamA = AuctionTeam.builder().id(10L).config(config).teamName("Royals").build();
        AuctionTeam teamB = AuctionTeam.builder().id(20L).config(config).teamName("Titans").build();
        TournamentMatch match = TournamentMatch.builder()
                .id(1L)
                .status(MatchStatus.LIVE)
                .teamA(teamA)
                .teamB(teamB)
                .build();

        AuctionPlayer batter = AuctionPlayer.builder().id(100L).config(config).assignedTeam(teamA).playerName("Batter A").build();
        AuctionPlayer bowler = AuctionPlayer.builder().id(200L).config(config).assignedTeam(teamB).playerName("Bowler B").build();

        when(matchRepo.findById(1L)).thenReturn(Optional.of(match));
        when(ballRepo.findByMatchIdAndInningsNumberAndIsUndoneFalseOrderByDeliveryNumber(1L, 1)).thenReturn(List.of());
        when(playerRepo.findByConfigId(5L)).thenReturn(List.of(batter, bowler));
        when(ballRepo.save(any(MatchBallEvent.class))).thenAnswer(inv -> {
            MatchBallEvent ev = inv.getArgument(0);
            ev.setId(99L);
            return ev;
        });

        BallEventResponse response = liveScoringService.recordBall(
                new BallEventRequest(1L, 1, null, null, null, 4, true, false, null, 0, false, null, null, null, "Four!"),
                7L);

        assertNotNull(response);
        assertEquals(4, response.totalRuns());
        assertEquals("Batter A", response.batsmanName());
        assertEquals("Bowler B", response.bowlerName());
    }
}
