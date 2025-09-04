package com.app.playerservicejava.controller.chat;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.service.PlayerService;
import com.app.playerservicejava.service.chat.ChatClientService;
import io.github.ollama4j.exceptions.OllamaBaseException;
import io.github.ollama4j.models.Model;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

@RestController
@RequestMapping(value = "v1/chat", produces = { MediaType.APPLICATION_JSON_VALUE })
public class ChatController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatClientService chatClientService;

    @Autowired
    private PlayerService playerService;

    @PostMapping
    public @ResponseBody String chat() throws OllamaBaseException, IOException, InterruptedException {
        return chatClientService.chat();
    }

    @GetMapping("/list-models")
    public ResponseEntity<List<Model>> listModels() throws OllamaBaseException, IOException, URISyntaxException, InterruptedException {
        List<Model> models = chatClientService.listModels();
        return ResponseEntity.ok(models);
    }

    @GetMapping("/player-analytics")
    public ResponseEntity<String> analyzePlayer(@RequestBody Map<String, String> request) throws OllamaBaseException, IOException, InterruptedException {
       String playerId = request.get("playerId");
       String prompt = request.getOrDefault("prompt", "Analyze this player's profile");
        if (playerId == null || playerId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("playerId is required");
        }

        Optional<Player> player = playerService.getPlayerById(playerId);
       if(player.isEmpty()){
           return ResponseEntity.notFound().build();
       }
       String analysis = chatClientService.chatWithPlayerContext(player.get(),prompt);
       return ResponseEntity.ok(analysis);
    }

    @PostMapping("/team-comparison")
    public ResponseEntity<String> analyzePlayers(@RequestBody Map<String, Object> request) throws OllamaBaseException, IOException, InterruptedException {

        List<String> playerIds= (List<String>) request.get("playerIds");
        String prompt = (String)request.getOrDefault("prompt", "Based on their stats, which positions should they play and how do they compare against each other");

        if(playerIds == null || playerIds.isEmpty()){
            return ResponseEntity.badRequest().body("playerIds array is required and cannot be empty");
        }

        List<Player> players = new ArrayList<>();
        for(String playerId : playerIds) {
            if(playerId == null || playerId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("All playerIds must be valid");
            }

            Optional<Player> player = playerService.getPlayerById(playerId);
            if(player.isEmpty()){
                return ResponseEntity.notFound().build();
            }
            players.add(player.get());
        }

        String analysis = chatClientService.chatWithPlayersContext(players,prompt);
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/search-and-chat")
    public ResponseEntity<String> SameNameComparo(@RequestParam @NotBlank @Size(min = 1, max = 15) String name,
                                                  @RequestParam(defaultValue = "tell me how they differ in performance and background") String prompt) throws OllamaBaseException, IOException, InterruptedException {

        List<Player> listPlayer = playerService.getPlayerByName(name);
        if(listPlayer == null || listPlayer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        String analysis = chatClientService.chatWithPlayerNames(listPlayer,prompt);
        return ResponseEntity.ok(analysis);
    }

}
