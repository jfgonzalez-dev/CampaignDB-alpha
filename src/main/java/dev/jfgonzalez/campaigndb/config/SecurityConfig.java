package dev.jfgonzalez.campaigndb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import dev.jfgonzalez.campaigndb.service.CustomOAuth2UserService;
import dev.jfgonzalez.campaigndb.service.CustomOidcUserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    CustomOAuth2UserService oauth2UserService;
    CustomOidcUserService oidcUserService;

    public SecurityConfig(CustomOAuth2UserService oauth2UserService, CustomOidcUserService oidcUserService) {
        this.oauth2UserService = oauth2UserService;
        this.oidcUserService = oidcUserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/",
                "/campaign",
                "/campaign/{id}/details",
                "/gameCharacter",
                "/gameCharacter/{id}/details",
                "/search",
                "/stats",
                "/login/**",
                "/error",
                "/css/**",
                "/js/**",
                "/images/**"
            ).permitAll().anyRequest().authenticated()
        ).oauth2Login(oauth -> oauth
            .userInfoEndpoint(info -> info
                .userService(oauth2UserService)
                .oidcUserService(oidcUserService)
            )
            .defaultSuccessUrl("/campaign",true)
        ).logout(logout -> logout
            .logoutSuccessUrl("/campaign")
            .permitAll()
        );

        return http.build();
    }
}
