package com.manacommunity.sports.legacy.model;
import com.manacommunity.sports.model.*;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.model.Contact;
import com.manacommunity.common.user.model.AppUser;


import com.manacommunity.sports.model.FeedPostPolicy;
import com.manacommunity.sports.model.SportsEvent;
import com.manacommunity.sports.model.SportsEventSponsor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sports_tournament")
@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class SportsTournament {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(length = 2000)
    private String description;

    // One SportsTournament contains Many Sports Events.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Community community;

    // One SportsTournament has Many Sports Events (1:N). Inverse side — the owning
    // side is SportsEvent.tournament, whose @JoinColumn maps the FK
    // sports_event.tournament_id. @Builder.Default is required because Lombok
    // @Builder ignores the field initializer without it, which would otherwise
    // leave sportsEvents null on builder-created SportsTournament rows.
    //
    // Cascade is PERSIST+MERGE only (NOT ALL/REMOVE): deleting a tournament must
    // NOT delete its events (they own registrations, matches, etc., and would
    // block the delete). deleteTournament() disassociates the events instead.
    @Transient
    @JsonIgnoreProperties({"tournament"})
    @Builder.Default
    private List<SportsEvent> sportsEvents = new ArrayList<>();

    private LocalDate eventDateStart;
    private LocalDate eventDateEnd;
    private LocalDate registrationDateStart;
    private LocalDate registrationDateEnd;

    @Column(name = "start_time", length = 20)
    private String startTime;

    @Column(name = "due_time", length = 20)
    private String dueTime;

    // Stores either a URL or an inline base64 data-URI, so it must not be
    // capped at the default varchar(255) — base64 images overflow it and
    // Postgres raises SQLSTATE 22001 ("value too long"). Map to TEXT.
    @Column(columnDefinition = "TEXT")
    private String bannerImage;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_number", length = 20)
    private String contactNumber;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "sports_tournament_contact",
        joinColumns = @JoinColumn(name = "tournament_id"),
        inverseJoinColumns = @JoinColumn(name = "contact_id")
    )
    @Builder.Default
    private List<Contact> contacts = new ArrayList<>();

    @Column(length = 5000)
    private String otherContacts;

    private Boolean allowAdminChat;

    /** Show this tournament's live matches on the community feed (null = off). */
    @Column(name = "show_in_feed")
    private Boolean showInFeed;

    /** Which completed stages auto-post to the feed (default: FINALS_ONLY). */
    @Enumerated(EnumType.STRING)
    @Column(name = "feed_post_policy", length = 30)
    private FeedPostPolicy feedPostPolicy;

    /** Comma-separated stages if feedPostPolicy is CUSTOM. */
    @Column(name = "feed_post_stages", length = 255)
    private String feedPostStages;

    @Transient
    @JsonIgnoreProperties({"tournament"})
    @Builder.Default
    private List<SportsEventSponsor> sponsors = new java.util.ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", length = 20)
    private SportsEvent.EventStatus registrationStatus;

    @Column(name = "total_prize_pool", precision = 12, scale = 2)
    private java.math.BigDecimal totalPrizePool;

    @Column(name = "prize_breakdown_json", columnDefinition = "TEXT")
    private String prizeBreakdownJson;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private com.manacommunity.common.user.model.AppUser createdBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Link a SportsEvent to this tournament, keeping both sides of the 1:N in
     * sync (sets the FK on the event and adds it to this collection).
     */
    public void addSportsEvent(SportsEvent event) {
        if (event == null) return;
        sportsEvents.add(event);
    }

    public void removeSportsEvent(SportsEvent event) {
        if (event == null) return;
        sportsEvents.remove(event);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
