package dev.jfgonzalez.campaigndb.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dev.jfgonzalez.campaigndb.model.Campaign;
import dev.jfgonzalez.campaigndb.model.GameCharacter;
import dev.jfgonzalez.campaigndb.model.Player;
import dev.jfgonzalez.campaigndb.repository.CampaignRepository;
import dev.jfgonzalez.campaigndb.repository.GameCharacterRepository;
import dev.jfgonzalez.campaigndb.repository.PlayerRepository;

@Controller
@RequestMapping("/search")
public class SearchController {
    private static final String CAMPAIGNS_ATTR = "campaigns";
    private static final String GAME_CHARACTERS_ATTR = "gameCharacters";

    private final CampaignRepository campaignRepository;
    private final GameCharacterRepository gameCharacterRepository;
    private final PlayerRepository playerRepository;

    public SearchController(
        CampaignRepository campaignRepository,
        GameCharacterRepository gameCharacterRepository,
        PlayerRepository playerRepository
    ) {
        this.campaignRepository = campaignRepository;
        this.gameCharacterRepository = gameCharacterRepository;
        this.playerRepository = playerRepository;
    }

    @GetMapping
    public String searchByName(
        @RequestParam(defaultValue = "campaign") String entity,
        @RequestParam(defaultValue = "0") int pageNumber,
        @RequestParam(defaultValue = "10") int pageSize,
        @RequestParam(defaultValue = "") String name,
        @RequestParam(defaultValue = "") String gameSystem,
        @RequestParam(defaultValue = "") String status,
        @RequestParam(required = false) UUID ownerId,
        @RequestParam(required = false) UUID campaignId,
        @RequestParam(defaultValue = "false") boolean pcOnly,
        @RequestParam(defaultValue = "") String comparator,
        @RequestParam(required = false) Integer level,
        Model model
    ) {
        if ("campaign".equals(entity)) {
            searchCampaigns(pageNumber, pageSize, model, name, gameSystem, status, ownerId);
        } else if ("gameCharacter".equals(entity)) {
            searchGameCharacters(pageNumber, pageSize, model, name, campaignId, pcOnly, comparator, level);
        }

        model.addAttribute("allPlayers", playerRepository.findAll());
        model.addAttribute("allCampaigns", campaignRepository.findAll());
        model.addAttribute("gameSystems", fetchGameSystems());
        model.addAttribute("entity", entity);
        return "search";
    }

    private List<String> fetchGameSystems() {
        return campaignRepository.findAll().stream().map(Campaign::getGameSystem).distinct().toList();
    }

    private <T> Page<T> toPage(List<T> list, int pageNumber, int pageSize) {
        int start = Math.min(pageNumber * pageSize, list.size());
        int end = Math.min(start + pageSize, list.size());
        return new PageImpl<>(list.subList(start, end), PageRequest.of(pageNumber, pageSize), list.size());
    }

    private List<Campaign> filterCampaignsByName(List<Campaign> list, String name) {
        return list.stream()
            .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase()))
            .toList();
    }

    private List<Campaign> filterByGameSystem(List<Campaign> list, String gameSystem) {
        return list.stream()
            .filter(c -> c.getGameSystem() != null && c.getGameSystem().equalsIgnoreCase(gameSystem))
            .toList();
    }

    private void searchCampaigns(
        int pageNumber,
        int pageSize,
        Model model,
        String name,
        String gameSystem,
        String status,
        UUID ownerId
    ) {
        List<Campaign> campaigns;
        if (ownerId != null) {
            campaigns = campaignRepository.findByOwnerIdOrderByStatus(ownerId);
            if (!status.isBlank()) {
                Player owner = playerRepository.findById(ownerId).orElseThrow();
                campaigns = campaignRepository.findByOwnerAndStatusContainsIgnoreCase(owner, status);
                if (!gameSystem.isBlank()) {
                    campaigns = filterByGameSystem(campaigns, gameSystem);
                }
                if (!name.isBlank()) {
                    campaigns = filterCampaignsByName(campaigns, name);
                }
            } else {
                if (!gameSystem.isBlank()) {
                    campaigns = filterByGameSystem(campaigns, gameSystem);
                }
                if (!name.isBlank()) {
                    campaigns = filterCampaignsByName(campaigns, name);
                }
            }
        } else {
            if (!status.isBlank()) {
                campaigns = campaignRepository.findByStatusIgnoreCase(status);
                if (!gameSystem.isBlank()) {
                    campaigns = campaignRepository.findByGameSystemIgnoreCaseAndStatusContainsIgnoreCase(gameSystem, status);
                }
                if (!name.isBlank()) {
                    campaigns = filterCampaignsByName(campaigns, name);
                }
            } else {
                if (!gameSystem.isBlank()) {
                    campaigns = filterByGameSystem(
                        name.isBlank() ? campaignRepository.findAll() : campaignRepository.findByNameContainsIgnoreCase(name),
                        gameSystem
                    );
                } else {
                    campaigns = name.isBlank()
                        ? campaignRepository.findAll()
                        : campaignRepository.findByNameContainsIgnoreCase(name);
                }
            }
        }

        model.addAttribute(CAMPAIGNS_ATTR, toPage(campaigns, pageNumber, pageSize));
    }

    private void searchGameCharacters(
        int pageNumber,
        int pageSize,
        Model model,
        String name,
        UUID campaignId,
        boolean pcOnly,
        String comparator,
        Integer level
    ) {
        List<GameCharacter> characters;

        if (campaignId != null && !comparator.isBlank() && level != null) {
            characters = gameCharacterRepository.findByCampaignIdCompareTo(campaignId, comparator, level);
        } else if (campaignId != null && pcOnly) {
            characters = gameCharacterRepository.findByCampaignIdAndPcTrue(campaignId);
        } else if (!name.isBlank()) {
            characters = gameCharacterRepository.findByNameContainsIgnoreCase(name, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        } else {
            characters = gameCharacterRepository.findAll();
        }

        if (campaignId != null) {
            characters = characters.stream()
                .filter(gc -> gc.getCampaign() != null && gc.getCampaign().getId().equals(campaignId))
                .toList();
        }
        if (pcOnly) {
            characters = characters.stream()
                .filter(GameCharacter::isPc)
                .toList();
        }
        if (!comparator.isBlank() && level != null) {
            characters = characters.stream()
                .filter(gc -> switch (comparator) {
                    case "EQ" -> gc.getLevel() == level;
                    case "GT" -> gc.getLevel() > level;
                    case "LT" -> gc.getLevel() < level;
                    default -> true;
                })
                .toList();
        }
        if (!name.isBlank()) {
            characters = characters.stream()
                .filter(gc -> gc.getName() != null && gc.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
        }

        model.addAttribute(GAME_CHARACTERS_ATTR, toPage(characters, pageNumber, pageSize));
    }
}