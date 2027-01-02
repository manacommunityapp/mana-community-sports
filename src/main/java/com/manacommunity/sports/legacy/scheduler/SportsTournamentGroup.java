package com.manacommunity.sports.legacy.scheduler;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity @Table(name = "sports_tournament_group")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SportsTournamentGroup {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_id")
    private SportsTournamentConfig config;

    @Column(nullable = false)
    private String groupName;     // "Group A", "Group B", ...

    @Column(nullable = false)
    private Integer groupOrder;   // 1, 2, 3 …

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    private List<SportsGroupTeamStanding> standings;
}
