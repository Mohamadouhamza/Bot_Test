package com.testbot.demo.service;

import org.springframework.stereotype.Service;

@Service
public class BotEngine {

    public String traiterMessage(String text){
        String texte = text.toLowerCase().trim();

        if (texte.contains("bonjour") || texte.contains("slt")) {
            return "Bonjour Mon Petit, comment puis-je t'aider ?";
        } else if (texte.contains("aide")) {
            return "Je suis un bot Java. Posez-moi vos Questions !";
        } else if (texte.contains("heure")) {
            return "Il est actuellement :" + java.time.LocalTime.now();
        } else {
            return "Je n'ai pas compris. Tapez 'aide' pour voir ce que je sais faire.";
        }
    }

}
