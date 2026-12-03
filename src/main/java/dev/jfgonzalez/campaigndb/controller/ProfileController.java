package dev.jfgonzalez.campaigndb.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.campaigndb.model.Player;
import dev.jfgonzalez.campaigndb.repository.PlayerRepository;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final PlayerRepository playerRepository;

    public ProfileController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if (principal == null) {
            return "redirect:/oauth2/authorization/google";
        }

        String email = principal.getAttribute("email");
        String picture = principal.getAttribute("picture");
        List<Player> players = email != null ? playerRepository.findByEmail(email) : List.of();
        Player player = players.isEmpty() ? null : players.get(0);

        model.addAttribute("player", player);
        model.addAttribute("email", email);
        model.addAttribute("picture", picture);
        model.addAttribute("attributes", principal.getAttributes());

        return "profile";
    }
}