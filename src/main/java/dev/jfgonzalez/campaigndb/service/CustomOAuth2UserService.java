package dev.jfgonzalez.campaigndb.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import dev.jfgonzalez.campaigndb.model.Player;
import dev.jfgonzalez.campaigndb.repository.PlayerRepository;

@Service 
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final PlayerRepository playerRepository;
    private final AuditLogService auditLogService;

    public CustomOAuth2UserService(
        PlayerRepository playerRepository,
        AuditLogService auditLogService
    ) {
        this.playerRepository = playerRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        Map<String,Object> attributes = oauth2User.getAttributes();

        String email = (String) attributes.get("email");
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_user_info"),
                "No se pudo obtener el correo electrónico de la cuenta OAuth2."
            );
        }

        String name = (String) attributes.get("name");
        if (name == null || name.isBlank()) {
            name = email.substring(0, email.indexOf('@'));
        }

        List<Player> matches = playerRepository.findByEmail(email);
        Player player;
        if (matches.isEmpty()) {
            Player newPlayer = new Player();
            newPlayer.setEmail(email);
            newPlayer.setName(name);
            newPlayer.setAdmin(false);
            player = playerRepository.save(newPlayer);
            auditLogService.log(
                "CREATE", "Player", player.getId().toString(),
                "Jugador registrado automáticamente via OAuth2: " + player.getEmail()
            );
        } else {
            player = matches.get(0);
        }

        auditLogService.log(
            "LOGIN", "Player", player.getId().toString(),
            "Inicio de sesión con OAuth2 (" + userRequest.getClientRegistration().getRegistrationId() + "): " + player.getEmail()
        );

        return oauth2User;
    }
}
