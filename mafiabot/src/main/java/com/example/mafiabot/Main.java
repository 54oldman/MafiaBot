package com.example.mafiabot;


import com.example.mafiabot.game.GameManager;
import com.example.mafiabot.telegram.MafiaTelegramBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) throws Exception {

        String botUsername = "WhoWannaBeMafiabot";


        String botToken = "8436029855:AAFaETydOPKVZ_RTbKfyYixn4XHLYAX7cGg";

        GameManager gm = new GameManager();
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        MafiaTelegramBot bot = new MafiaTelegramBot(botUsername, botToken, gm);
        botsApi.registerBot(bot);

        System.out.println("Bot started");
    }
}
