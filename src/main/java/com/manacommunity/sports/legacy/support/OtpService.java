package com.manacommunity.sports.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("legacySportsOtpService")
public class OtpService {
    public void assertEmailVerified(String email) {
        log.debug("OTP email verification noop for {}", email);
    }
}
