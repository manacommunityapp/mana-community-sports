package com.manacommunity.sports.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("legacySportsRecaptchaService")
public class RecaptchaService {
    public void verify(String token, String action) {
        log.debug("Recaptcha verify noop action={}", action);
    }
}
