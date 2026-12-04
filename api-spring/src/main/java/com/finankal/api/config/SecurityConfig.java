package com.finankal.api.config;

import com.finankal.api.security.RateLimiter;
import com.finankal.api.security.UserDirectory;
import com.finankal.api.security.UserFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Clock;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserDirectory users, Clock clock,
            @Value("${finankal.rate-limit.requests-per-minute}") int requestsPerMinute,
            @Value("${finankal.rate-limit.imports-per-hour}") int importsPerHour) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                // not a @Bean: Boot would also register it as a plain servlet filter, before security runs
                .addFilterAfter(new UserFilter(users, new RateLimiter(requestsPerMinute, importsPerHour, clock)), BearerTokenAuthenticationFilter.class)
                .build();
    }
}
