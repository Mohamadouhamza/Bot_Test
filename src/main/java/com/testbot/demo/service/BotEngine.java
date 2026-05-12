package com.testbot.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.testbot.demo.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BotEngine {

    private final GeminiService geminiService;
    private final ConversationService conversationService;

    public String traiterMessage(String texte, User user) {

        // Commandes spéciales
        if (texte.equals("/start")) {
            return "Bonjour " + user.getFirstName() + "! Comment puis-je vous aider aujourd'hui?";
        }

        if (texte.equals("/help")) {
            return """
                Voici les commandes disponibles:
                    /start - Démarrer la conversation
                    /help - Afficher ce message d'aide
                    /reset - Réinitialiser la conversation
                    Ou posez simplement votre question et je ferai de mon mieux pour y répondre!
                """;
        }

        if (texte.equals("/reset")) {  
            conversationService.supprimerHistorique(user);                                                                                                                                                                                                                              
            return "La conversation a été réinitialisée. Comment puis-je vous aider maintenant?";
        } 

        // Récupérer l'historique des messages pour le contexte
        List<Map<String, String>> historique = conversationService.getHistorique(user);

        // Appel à Gemini
        String reponse = geminiService.genererReponse(texte, historique);

        // Sauvegarder l'échange.
        conversationService.sauvegarderEchange(user, texte, reponse);

        return reponse;
    }

}