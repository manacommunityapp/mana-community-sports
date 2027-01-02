package com.manacommunity.sports.legacy.dto;

import com.manacommunity.sports.dto.RegistrationRequest;
import lombok.Data;
import java.util.List;

@Data
public class SportsMultiRegisterRequest {
    private List<RegistrationRequest> registrations;
}
