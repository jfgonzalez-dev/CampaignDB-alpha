package dev.jfgonzalez.campaigndb.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.campaigndb.model.Campaign;
import dev.jfgonzalez.campaigndb.repository.CampaignRepository;
import dev.jfgonzalez.campaigndb.repository.GameCharacterRepository;
import dev.jfgonzalez.campaigndb.repository.PlayerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/stats")
public class StatsController {
    private final CampaignRepository campaignRepository;
    private final GameCharacterRepository gameCharacterRepository;
    private final PlayerRepository playerRepository;

    public StatsController(
        CampaignRepository campaignRepository,
        GameCharacterRepository gameCharacterRepository,
        PlayerRepository playerRepository
    ) {
        this.campaignRepository = campaignRepository;
        this.gameCharacterRepository = gameCharacterRepository;
        this.playerRepository = playerRepository;
    }

    @GetMapping
    public String getStats(
        @RequestParam(defaultValue = "") String gameSystem,
        Model model
    ) {
        long totalCampaigns = campaignRepository.count();
        long totalGameCharacters = gameCharacterRepository.count(); 
        long totalPlayers = playerRepository.count();
        long wipCount = campaignRepository.countByStatusIgnoreCase("wip");
        long activeCount = campaignRepository.countByStatusIgnoreCase("active");
        long onHoldCount = campaignRepository.countByStatusIgnoreCase("onhold");
        long finishedCount = campaignRepository.countByStatusIgnoreCase("finished");
        List<String> gameSystems = campaignRepository.findAll().stream().map(c -> c.getGameSystem()).distinct().toList();

        if (gameSystem.isBlank() && !gameSystems.isEmpty()) {
            gameSystem = gameSystems.get(0);
        }

        List<Campaign> topCampaigns = gameSystem.isBlank() ? List.of() : campaignRepository.findTop10ByGameSystemIgnoreCaseOrderBySecondsPlayedDesc(gameSystem);

        model.addAttribute("totalCampaigns", totalCampaigns);
        model.addAttribute("totalGameCharacters", totalGameCharacters);
        model.addAttribute("totalPlayers", totalPlayers);
        model.addAttribute("wipCount", wipCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("onHoldCount", onHoldCount);
        model.addAttribute("finishedCount", finishedCount);
        model.addAttribute("gameSystems", gameSystems);
        model.addAttribute("selectedSystem", gameSystem);
        model.addAttribute("topCampaigns", topCampaigns);

        return "stats";
    }
    
}
