package com.testbot.demo.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.testbot.demo.model.Message;
import com.testbot.demo.model.User;
import com.testbot.demo.repository.MessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final MessageRepository messageRepository;

    // Recuperer les 50 derniers messages de l'utilisateur pour le contexte
    public List<Map<String, String>> getHistorique(User user) {
        List<Message> messages = messageRepository
                                .findTop50ByUserChatIdOrderByCreatedAtDesc(user);

        // Inverser l'ordre pour que les messages soient du plus ancien au plus récent
        Collections.reverse(messages);

        List<Map<String, String>> historique = new ArrayList<>();
        for (Message message : messages) {
            historique.add(Map.of(
                "user", message.getUserMessage(),
                "bot", message.getBotResponse()
            ));
        }
        return historique;
    }

    public void sauvegarderEchange(User user, String userMessage, String botResponse) {
        Message message = new Message();
        message.setUser(user);
        message.setUserMessage(userMessage);
        message.setBotResponse(botResponse);
        messageRepository.save(message);
    }

}