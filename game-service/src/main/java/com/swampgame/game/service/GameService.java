package com.swampgame.game.service;

import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;
import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private final LobbyCacheService lobbyCacheService;

    public boolean startGame(Long lobbyId) {
        dealCards(lobbyId);

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        cache.setLobbyState(LobbyState.LS_CHOOSING_CARD);
        lobbyCacheService.put(lobbyId, cache);
        for (Player player : cache.getPlayers()) {
            System.out.println(String.format("Player %s (id %d)", player.getDisplayName(), player.getUserId()));
            for (byte i = 0; i < 4; i++)
                System.out.println(player.getCard(i));
        }
        return false;
    }

    public boolean finishGame() {
        return false;
    }

    private void dealCards(Long lobbyId) {

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null) throw new LobbyCacheNotFoundByIdException(lobbyId);

        List<Card> allCards = new ArrayList<>();

        for (int i = 0; i < cache.getPlayers().size(); i++) {
            for (CardSuit suit : CardSuit.values()) {
                allCards.add(new Card(suit, CardRank.values()[i]));
            }

        }

        Collections.shuffle(allCards);

        int cardsPerPlayer = 4;
        int currentCardIndex = 0;
        for (byte cardNumber = 0; cardNumber < cardsPerPlayer; cardNumber++) {
            for (Player player : cache.getPlayers()) {
                player.giveCard(allCards.get(currentCardIndex), cardNumber);
                currentCardIndex++;
            }
        }

        lobbyCacheService.put(lobbyId, cache);

    }

    public void swapCards(Long lobbyId) {

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null) throw new LobbyCacheNotFoundByIdException(lobbyId);
        cache.swapCards();
        lobbyCacheService.put(lobbyId, cache);
        
    }

    // public void foldCards(Long lobbyId, Long userId) {
        
    //     LobbyCache cache = lobbyCacheService.get(lobbyId);
    //     if (cache == null) throw new LobbyCacheNotFoundByIdException(lobbyId);
    //     cache.foldCards(userId);
    //     lobbyCacheService.put(lobbyId, cache);

    // }

}
