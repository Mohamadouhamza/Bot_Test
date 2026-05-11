package com.testbot.demo.bot;

import org.springframework.stereotype.Component;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import com.testbot.demo.config.BotConfig;
import com.testbot.demo.model.User;
import com.testbot.demo.service.BotEngine;
import com.testbot.demo.service.UserService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TelegramBot extends TelegramLongPollingBot {

    private final BotConfig botConfig;
    private final UserService userService;
    private final BotEngine botEngine;

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {

            // 1. Récupérer ou créer le user
            User user = userService.getOrCreateUser(update);

            // 2. Recuperer le texte
            String texte = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();  

            // 3. Envoyer indication de saisie en cours
            envoyerTyping(chatId);

            // 4. Traiter le message
            String reponse = botEngine.traiterMessage(texte, user);

            // 5. mettre à jour lastSeen
            userService.updateLastSeen(user);

            // 6. Envoyer la réponse
            envoyerMessage(chatId, reponse);

        }
        
    }
    
    private void envoyerMessage(long chatId, String texte) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(texte);
        message.setParseMode("Markdown");

        try { execute(message); } 
        catch (TelegramApiException e) { e.printStackTrace(); }
    }

    public void envoyerTyping(long chatId) {
        org.telegram.telegrambots.meta.api.methods.ActionType action = org.telegram.telegrambots.meta.api.methods.ActionType.TYPING;
        org.telegram.telegrambots.meta.api.methods.send.SendChatAction chatAction = new org.telegram.telegrambots.meta.api.methods.send.SendChatAction();
        chatAction.setChatId(String.valueOf(chatId));
        chatAction.setAction(action);

        try { execute(chatAction); } 
        catch (TelegramApiException e) { e.printStackTrace(); }
    }

    @Override
    public String getBotUsername() {
        return botConfig.getUsername();
    }

    @Override
    public String getBotToken() {
        return botConfig.getToken();
    }
    
}