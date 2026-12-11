package com.tienda.bot;

import java.nio.file.Files;
import java.nio.file.Path;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) throws Exception {
        // Archivos locales (NO se suben a GitHub)
        String token = Files.readString(Path.of("token.txt")).trim();
        String credenciales = Files.readString(Path.of("credenciales.txt")).lines().findFirst().orElse("").trim(); // usuario:password
        String apiUrl = System.getenv().getOrDefault("API_URL", "http://localhost:8080");
        String username = System.getenv().getOrDefault("BOT_USERNAME", "test_axelwebbot");

        ApiClient api = new ApiClient(apiUrl, credenciales);
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(new TiendaBot(token, username, api));
        System.out.println("Bot @" + username + " corriendo contra " + apiUrl);
    }
}
