package com.educonnect.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configurando SecurityFilterChain RBAC");
        http
                .csrf(csrf -> csrf.disable())
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/estudiantes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/estudiantes").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/estudiantes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/cursos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/cursos").hasAnyRole("ADMIN", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.POST, "/api/inscripciones").hasAnyRole("ADMIN", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/inscripciones/curso/**").hasAnyRole("ADMIN", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.DELETE, "/api/inscripciones/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }
}
