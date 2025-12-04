package com.catchgame.ws;

import com.catchgame.Game;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    private WebSocketSession player1;
    private WebSocketSession player2;
    private Game game;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if (player1 == null) {
            player1 = session;
            game = new Game(); 
            sendJson(session, Map.of("type", "WAIT", "msg", "Aguardando Jogador 2...", "player", 1));
        } else if (player2 == null) {
            player2 = session;
            sendJson(session, Map.of("type", "START", "msg", "Jogo Iniciado! Você é o Jogador 2.", "player", 2));
            sendJson(player1, Map.of("type", "START", "msg", "Jogo Iniciado! Você é o Jogador 1.", "player", 1));
            broadcastState();
        } else {
            sendJson(session, Map.of("type", "FULL", "msg", "Sala cheia!"));
            session.close();
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if (player1 == null || player2 == null) return;

        Map<String, Object> payload = mapper.readValue(message.getPayload(), Map.class);
        String type = (String) payload.get("type");

        if ("MOVE".equals(type)) {
            int row = (int) payload.get("row");
            int col = (int) payload.get("col");
            int player = (session == player1) ? 1 : 2;

            if (game.makeMove(player, row, col)) {
                broadcastState();
                if (game.isFinished()) {
                    broadcastGameOver();
                }
            } else {
                sendJson(session, Map.of("type", "ERROR", "msg", "Jogada Inválida!"));
            }
        } else if ("RESTART".equals(type)) {
            game = new Game();
            broadcastState();
        }
    }

    private void broadcastState() throws IOException {
        Map<String, Object> state = Map.of(
            "type", "UPDATE",
            "board", game.getBoard(),
            "turn", game.getCurrentPlayer(),
            "s1", game.getScoreP1(),
            "s2", game.getScoreP2()
        );
        String json = mapper.writeValueAsString(state);
        if (player1 != null && player1.isOpen()) player1.sendMessage(new TextMessage(json));
        if (player2 != null && player2.isOpen()) player2.sendMessage(new TextMessage(json));
    }

    private void broadcastGameOver() throws IOException {
        if (player1 != null) player1.close();
        if (player2 != null) player2.close();
        player1 = null;
        player2 = null;
    }

    private void sendJson(WebSocketSession session, Map<String, Object> data) throws IOException {
        session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        if (session == player1 || session == player2) {
            player1 = null;
            player2 = null;
            game = new Game(); 
        }
    }
}