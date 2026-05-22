package com.example.security;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
        http.with(VaadinSecurityConfigurer.vaadin(), configurer ->
            configurer.loginView("/login")
        );
        return http.build();
    }

    @Bean
    @SuppressWarnings("deprecation")
    public UserDetailsService users() {
        var user = User.withDefaultPasswordEncoder()
                .username("inspector")
                .password("inspector")
                .roles("USER")
                .build();
        var manager = User.withDefaultPasswordEncoder()
                .username("manager")
                .password("manager")
                .roles("USER", "MANAGER")
                .build();
        return new InMemoryUserDetailsManager(user, manager);
    }
}
