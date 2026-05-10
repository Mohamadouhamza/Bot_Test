package com.testbot.demo.bot;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import com.testbot.demo.config.BotConfig;
import com.testbot.demo.service.BotEngine;

@Component
@RequiredArgsConstructor
public class TelegramBot extends TelegramLongPollingBot {

    private final BotConfig botConfig;
    private final BotEngine botEngine;

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String texte = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            String reponse = botEngine.traiterMessage(texte);

            SendMessage message = new SendMessage();
            message.setChatId(String.valueOf(chatId));
            message.setText(reponse);

            try { execute(message); }
            catch (TelegramApiException e) { e.printStackTrace(); }
        }
    }

    @Override
    public String getBotUsername() { return botConfig.getUsername(); }
    public String getBotToken() { return botConfig.getToken(); }

}
