package com.app.playerservicejava.service;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerService playerService;

    private Player testPlayer;
    private Player testPlayer2;

    @BeforeEach
    void setUp() {
        testPlayer = new Player();
        testPlayer.setPlayerId("test001");
        testPlayer.setFirstName("John");
        testPlayer.setLastName("Doe");
        testPlayer.setWeight("180");
        testPlayer.setHeight("72");

        testPlayer2 = new Player();
        testPlayer2.setPlayerId("test002");
        testPlayer2.setFirstName("Jane");
        testPlayer2.setLastName("Smith");
        testPlayer2.setWeight("150");
        testPlayer2.setHeight("68");
    }

    @Test
    void createPlayer_ShouldReturnSavedPlayer() {
        when(playerRepository.save(any(Player.class))).thenReturn(testPlayer);
        Player result = playerService.createPlayer(testPlayer);
        assertNotNull(result);
        assertEquals("test001", result.getPlayerId());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        verify(playerRepository, times(1)).save(testPlayer);
    }

    @Test
    void getPlayerById_WhenPlayerExists_ShouldReturnPlayer() {
        when(playerRepository.findById("test001")).thenReturn(Optional.of(testPlayer));
        Optional<Player> result = playerService.getPlayerById("test001");
        assertTrue(result.isPresent());
        assertEquals("test001", result.get().getPlayerId());
        assertEquals("John", result.get().getFirstName());
        verify(playerRepository, times(1)).findById("test001");
    }

    @Test
    void getPlayerById_WhenPlayerNotExists_ShouldReturnEmpty() {
        when(playerRepository.findById("nonexistent")).thenReturn(Optional.empty());
        Optional<Player> result = playerService.getPlayerById("nonexistent");
        assertFalse(result.isPresent());
        verify(playerRepository, times(1)).findById("nonexistent");
    }

    @Test
    void getPlayers_ShouldReturnPagedResults() {
        List<Player> players = Arrays.asList(testPlayer, testPlayer2);
        Page<Player> playerPage = new PageImpl<>(players);
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by("playerId").ascending());
        when(playerRepository.findAll(any(PageRequest.class))).thenReturn(playerPage);
        Page<Player> result = playerService.getPlayers(0, 20, "playerId", "asc");
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("test001", result.getContent().get(0).getPlayerId());
        assertEquals("test002", result.getContent().get(1).getPlayerId());
        verify(playerRepository, times(1)).findAll(any(PageRequest.class));
    }



    @Test
    void getPlayerByName_ShouldReturnMatchingPlayers() {
        List<Player> players = Arrays.asList(testPlayer);
        when(playerRepository.findByFirstNameContainsIgnoreCase("John")).thenReturn(players);
        List<Player> result = playerService.getPlayerByName("John");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
        verify(playerRepository, times(1)).findByFirstNameContainsIgnoreCase("John");
    }

}