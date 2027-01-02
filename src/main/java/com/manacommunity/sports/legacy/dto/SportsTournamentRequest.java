package com.manacommunity.sports.legacy.dto;
import com.manacommunity.common.dto.ContactDto;
import com.manacommunity.sports.dto.SponsorDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SportsTournamentRequest {
    private String name;
    
    private Long communityId;
    
    private LocalDate eventDateStart;
    
    private LocalDate eventDateEnd;
    
    private LocalDate registrationDateStart;
    private LocalDate registrationDateEnd;

    private String startTime;
    private String dueTime;

    @Min(2)
    private Integer maxParticipants;
    
    private List<SportsNotificationScheduleDto> notifications;

    private List<Long> sportsEventIds;
    private List<SponsorDto> sponsors;

    private String contactName;
    private String contactNumber;
    private String contactEmail;
    private String contactTitle;
    private java.util.List<ContactDto> contacts;
    private String otherContacts;
    private String bannerImage;
    private String tournamentLevel;
    private String description;
    private Boolean allowAdminChat;

    

}
