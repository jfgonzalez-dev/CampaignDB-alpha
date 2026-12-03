package dev.jfgonzalez.campaigndb.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import dev.jfgonzalez.campaigndb.model.Player;
import dev.jfgonzalez.campaigndb.repository.PlayerRepository;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final PlayerRepository playerRepository;
    private final AuditLogService auditLogService;

    public CustomOidcUserService(
        PlayerRepository playerRepository,
        AuditLogService auditLogService
    ) {
        this.playerRepository = playerRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        Map<String, Object> attributes = oidcUser.getAttributes();

        String email = (String) attributes.get("email");
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_user_info"),
                "No se pudo obtener el correo electrónico de la cuenta OIDC."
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
                "Jugador registrado automáticamente vía OAuth2/OIDC: " + player.getEmail()
            );
        } else {
            player = matches.get(0);
        }

        auditLogService.log(
            "LOGIN", "Player", player.getId().toString(),
            "Inicio de sesión con OAuth2 (" + userRequest.getClientRegistration().getRegistrationId() + "): " + player.getEmail()
        );

        return oidcUser;
    }
}