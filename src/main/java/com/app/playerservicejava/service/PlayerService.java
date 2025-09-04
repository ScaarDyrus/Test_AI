package com.app.playerservicejava.service;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.Players;
import com.app.playerservicejava.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerService.class);

    @Autowired
    private PlayerRepository playerRepository;

    public Page<Player> getPlayers(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return playerRepository.findAll(pageable);
    }

    @Cacheable(value = "players", key = "#playerId")
    public Optional<Player> getPlayerById(String playerId) {
        Optional<Player> player = null;

        /* simulated network delay */
        try {
            player = playerRepository.findById(playerId);
            Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getPlayerById; exception={}", e.toString());
            return Optional.empty();
        }
        return player;
    }

    @Cacheable(value = "playerSearch", key = "#playerName")
    public List<Player> getPlayerByName(String playerName) {
       return playerRepository.findByFirstNameContainsIgnoreCase(playerName);
    }

    public Player createPlayer(Player player) {
         return playerRepository.save(player);
    }

    @Transactional
    public Player updatePlayer(String id, Player player){
        LOGGER.info("Updating player with id={}", id);
        Optional<Player> found = playerRepository.findById(id);
        if(found.isPresent()){
            LOGGER.info("Player getting updated with id{}", id);
            Player newPlayer = found.get();
            newPlayer.setFirstName(player.getFirstName());
            newPlayer.setLastName(player.getLastName());
           return playerRepository.save(newPlayer);
        } else {
            LOGGER.warn("Player not found with id while updating player with id={}", id);
          return null;
        }

    }

    @Transactional
    public Boolean deleteSinglePlayer(String id) {
        Optional<Player> found = playerRepository.findById(id);
        if(found.isPresent()){
            LOGGER.info("Player getting deleted with id{}", id);
            playerRepository.deleteById(id);
            return true;
        }
        LOGGER.warn("Player not found while deleting with id with value={}", id);
        return false;
    }
}
