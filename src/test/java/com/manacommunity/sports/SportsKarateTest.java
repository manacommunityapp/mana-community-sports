package com.manacommunity.sports;

import com.intuit.karate.junit5.Karate;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.security.JwtTokenProvider;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.sports.email.EmailMessage;
import com.manacommunity.sports.email.EmailService;
import com.manacommunity.sports.scheduler.PushNotificationService;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SportsKarateTest {

    @TestConfiguration
    @ComponentScan({"com.manacommunity.common.security", "com.manacommunity.common.util"})
    static class SecurityBeansConfig {
        @Bean
        PushNotificationService pushNotificationService() {
            return (recipients, title, body) -> {};
        }

        @Bean
        EmailService emailService() {
            return new EmailService() {
                @Override public void send(EmailMessage message) {}
                @Override public void sendAll(java.util.List<EmailMessage> messages) {}
            };
        }
    }

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private EntityManager em;

    @Autowired
    private TransactionTemplate tx;

    @Karate.Test
    Karate sportsApi() {
        long ts = System.nanoTime() % 1_000_000_000L;
        AppUser[] usersOut = new AppUser[2];
        tx.executeWithoutResult(status -> {
            Community own = Community.builder().type("APARTMENT").active(true).name("Sports Society " + ts).build();
            em.persist(own);
            AppUser resident = AppUser.builder()
                    .email("res_" + ts + "@sports.test").fullName("Sports Resident").role("MEMBER")
                    .phone("925" + (ts % 10000000L)).passwordHash("x").dateOfBirth(LocalDate.of(1992, 1, 1))
                    .gender("OTHER").isActive(true).community(own).build();
            AppUser admin = AppUser.builder()
                    .email("adm_" + ts + "@sports.test").fullName("Sports Admin").role("ADMIN")
                    .phone("825" + (ts % 10000000L)).passwordHash("x").dateOfBirth(LocalDate.of(1990, 1, 1))
                    .gender("OTHER").isActive(true).community(own).build();
            em.persist(resident);
            em.persist(admin);
            em.flush();
            usersOut[0] = resident;
            usersOut[1] = admin;
        });

        System.setProperty("karate.baseUrl", "http://localhost:" + port);
        System.setProperty("karate.residentToken", jwtTokenProvider.generateToken(usersOut[0]));
        System.setProperty("karate.adminToken", jwtTokenProvider.generateToken(usersOut[1]));
        return Karate.run("classpath:karate/sports.feature");
    }
}
