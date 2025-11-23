package com.example.mafiabot.telegram;


import com.example.mafiabot.game.GameManager;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MafiaTelegramBot extends TelegramLongPollingBot {
    private final String botUsername;
    private final String botToken;
    private final GameManager gameManager;

    public MafiaTelegramBot(String botUsername, String botToken, GameManager gm) {
        this.botUsername = botUsername;
        this.botToken = botToken;
        this.gameManager = gm;
    }

    @Override
    public String getBotUsername() { return botUsername; }
    @Override
    public String getBotToken() { return botToken; }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) return;
        Message msg = update.getMessage();
        long chatId = msg.getChatId();
        String text = msg.getText() == null ? "" : msg.getText().trim();

        try {
            if (text.startsWith("/start")) {
                send(chatId, "Привет! Это бот — игра в мафию. /newgame /join /startgame /accuse @user /status");
            } else if (text.startsWith("/join")) {
                String username = msg.getFrom().getUserName() != null ? msg.getFrom().getUserName() : msg.getFrom().getFirstName();
                gameManager.joinPlayer(chatId, username);
                send(chatId, "Ты присоединился как " + username);
            } else if (text.startsWith("/newgame")) {
                // простой: очищаем и начинаем новую игру
                // в основе GameManager можно добавить reset()
                send(chatId, "Новая игра будет создана. Пусть игроки /join.");
            } else if (text.startsWith("/startgame")) {
                gameManager.startGame();
                send(chatId, "Игра началась! Роли распределены (приватно).");
                // в реале: отправлять каждому игроку приватное сообщение с ролью
                for (var p : gameManager.getPlayers()) {
                    send(p.getChatId(), "Твоя роль: " + p.getRole());
                }
            } else if (text.startsWith("/accuse")) {
                // format: /accuse @username
                String[] parts = text.split("\\s+");
                if (parts.length < 2) { send(chatId, "Укажи цель: /accuse @username"); return; }
                String target = parts[1].replace("@","");
                long targetChatId = findChatIdByUsername(target);
                if (targetChatId == -1) { send(chatId, "Игрок не найден: "+target); return; }
                String res = gameManager.accuse(chatId, targetChatId);
                send(chatId, res);
            } else if (text.startsWith("/status")) {
                StringBuilder sb = new StringBuilder("Игроки:\n");
                for (var p : gameManager.getPlayers()) {
                    sb.append(p.getUsername()).append(" - ").append(p.getRole()).append(" - ").append(p.isAlive() ? "alive":"dead").append("\n");
                }
                send(chatId, sb.toString());
            }
        } catch (Exception e) {
            send(chatId, "Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private long findChatIdByUsername(String username) {
        for (var p : gameManager.getPlayers()) {
            if (p.getUsername().equalsIgnoreCase(username)) return p.getChatId();
        }
        return -1;
    }

    private void send(long chatId, String text) {
        SendMessage sm = new SendMessage(String.valueOf(chatId), text);
        try { execute(sm); } catch (TelegramApiException e) { e.printStackTrace(); }
    }
}