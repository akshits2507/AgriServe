package com.agriServe.advisoryservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Internal endpoints — no JWT required (secured at gateway/network level)
                .requestMatchers("/api/internal/**").permitAll()

                .requestMatchers(HttpMethod.GET, "/api/advisory/**")
                    .hasAnyRole("FARMER", "OFFICER", "MANAGER", "ADMIN", "COMPLIANCE", "AUDITOR")

                .requestMatchers(HttpMethod.POST, "/api/advisory/**")
                    .hasAnyRole("FARMER", "OFFICER", "MANAGER", "ADMIN", "COMPLIANCE")
                .requestMatchers(HttpMethod.PUT, "/api/advisory/**")
                    .hasAnyRole("FARMER", "OFFICER", "MANAGER", "ADMIN", "COMPLIANCE")
                .requestMatchers(HttpMethod.DELETE, "/api/advisory/**")
                    .hasAnyRole("OFFICER", "MANAGER", "ADMIN")

                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler)
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
