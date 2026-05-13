package com.testbot.demo.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.testbot.demo.config.GeminiConfig;

import lombok.RequiredArgsConstructor;
import reactor.netty.http.client.HttpClient;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final GeminiConfig geminiConfig;
    
    public String genererReponse(String userMessage, List<Map<String, String>> historique) {
        
        try {
            WebClient webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .clientConnector(new ReactorClientHttpConnector(
                    HttpClient.create()
                        .responseTimeout(Duration.ofSeconds(30))
                ))
                .build();

            // Construire le contexte de la conversation à partir de l'historique et du message utilisateur
            StringBuilder contexte = new StringBuilder();
            contexte.append(geminiConfig.getSystemPrompt()).append("\n\n");

            for (Map<String, String> msg : historique) {
                contexte.append("User: ").append(msg.get("user")).append("\n");
                contexte.append("Bot: ").append(msg.get("bot")).append("\n");
            }
            contexte.append("User: ").append(userMessage);

            // Corps de la requête à envoyer à l'API Gemini
            Map<String, Object> body = Map.of(
                "contents", List.of(
                    Map.of( "parts", List.of(
                        Map.of("text", contexte.toString())
                    ))
                )
            );

            String bodyString = "{\"contents\":[{\"parts\":[{\"text\":\"" + contexte.toString().replace("\"", "\\\"").replace("\n", "\\n") + "\"}]}]}";

            // Appeler l'API Gemini pour obtenir la réponse
            Map response = webClient.post()
                .uri("/v1beta/models/" + geminiConfig.getModel() + ":generateContent?key=" + geminiConfig.getApiKey())
                .header("Content-Type", "application/json")
                .bodyValue(bodyString)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

            List candidates = (List) response.get("candidates");
            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");
            List parts = (List) content.get("parts");
            Map part = (Map) parts.get(0);

            return (String) part.get("text");
        } catch (Exception e) {
            System.out.println("ERREUR GEMINI :" + e.getMessage());
            e.printStackTrace();
            return "Désolé, une erreur est survenue lors de la génération de la réponse.";
        }
    }

}
