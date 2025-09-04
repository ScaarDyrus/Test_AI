package com.app.playerservicejava.service.chat;

import com.app.playerservicejava.model.Player;
import io.github.ollama4j.OllamaAPI;
import io.github.ollama4j.exceptions.OllamaBaseException;
import io.github.ollama4j.models.Model;
import io.github.ollama4j.models.OllamaResult;
import io.github.ollama4j.types.OllamaModelType;
import io.github.ollama4j.utils.Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.github.ollama4j.utils.OptionsBuilder;
import io.github.ollama4j.utils.PromptBuilder;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

@Service
public class ChatClientService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChatClientService.class);

    @Autowired
    private OllamaAPI ollamaAPI;

    public List<Model> listModels() throws OllamaBaseException, IOException, URISyntaxException, InterruptedException {
        List<Model> models = ollamaAPI.listModels();
        return models;
    }

    public String chat() throws OllamaBaseException, IOException, InterruptedException {
        String model = OllamaModelType.TINYLLAMA;

        // https://ollama4j.github.io/ollama4j/intro
        PromptBuilder promptBuilder =
                new PromptBuilder()
                        .addLine("Recite a haiku about recursion.");

        boolean raw = false;
        OllamaResult response = ollamaAPI.generate(model, promptBuilder.build(), raw, new OptionsBuilder().build());
        return response.getResponse();
    }


    public String chatWithPlayerContext(Player player, String prompt) throws OllamaBaseException, IOException, InterruptedException {
        String model = OllamaModelType.TINYLLAMA;
        String playerContext = String.format("Player: %s %s (ID: %s), Weight:%s lbs, Height:%s ",
                player.getFirstName(),player.getLastName(),player.getPlayerId(),player.getWeight(),player.getHeight());
        PromptBuilder promptBuilder = new PromptBuilder().addLine("You are a baseball analyst. Here's player information").addLine(playerContext).addLine("User:question "+prompt);
        boolean raw = false;
        OllamaResult result = ollamaAPI.generate(model,promptBuilder.build(),raw, new OptionsBuilder().build());
        return result.getResponse();
    }

    public String chatWithPlayersContext(List<Player> players, String prompt) throws OllamaBaseException, IOException, InterruptedException {
        boolean raw = false;
        String model = OllamaModelType.TINYLLAMA;
        StringBuilder playerContext = new StringBuilder("Team Comparison:\n");

        for(int i = 0; i < players.size(); i++) {
            playerContext.append("Player ").append(i + 1).append(": ")
                    .append(buildPlayerContext(players.get(i))).append("\n");
        }

        PromptBuilder promptBuilder = new PromptBuilder().addLine("You are a baseball analyst. Here's team information").addLine(playerContext.toString()).addLine("User Question: "+prompt);
        OllamaResult result = ollamaAPI.generate(model,promptBuilder.build(),raw, new OptionsBuilder().build());
        return result.getResponse();
    }

    public String chatWithPlayerNames(List<Player> listPlayer, String prompt) throws OllamaBaseException, IOException, InterruptedException {
        String model =  OllamaModelType.TINYLLAMA;
        StringBuilder playerContext = new StringBuilder("Players with same name:\n");

        for(int i = 0; i < listPlayer.size(); i++) {
            playerContext.append("Player ").append(i + 1).append(": ").append(buildPlayerContext(listPlayer.get(i))).append("\n");
        }

        PromptBuilder promptBuilder = new PromptBuilder().addLine("You are a baseball analyst. Here's player information").addLine(playerContext.toString()).addLine("User:question "+prompt);
        boolean raw = false;
        OllamaResult result = ollamaAPI.generate(model,promptBuilder.build(),raw, new OptionsBuilder().build());
        return result.getResponse();
    }

    private String buildPlayerContext(Player player) {
        return String.format("%s %s (ID: %s), Weight: %s lbs, Height: %s inches",
                player.getFirstName(),
                player.getLastName(),
                player.getPlayerId(),
                player.getWeight(),
                player.getHeight());
    }

}
