package dz.khaled.benakdour.controller;


import java.util.ArrayList;
import java.util.List;

import dz.khaled.benakdour.fewshot.FormatReponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fewshot")
public class FewShotController {

    private static final String SYSTEM = "Tu es un assistant RH interne";

    public record Verification(String message, String reponse, boolean formatRespecte) {
    }

    private final ChatClient chatClient;

    public FewShotController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    /** Deux couples question / réponse : un cas connu, un cas « information non disponible ». */
    private static List<Message> exemples() {
        return List.of(
                new UserMessage("Combien de jours de télétravail par semaine ?"),
                new AssistantMessage(
                        "Réponse : 2 jours par semaine, avec l'accord du responsable.\n"
                                + "Source : Charte du télétravail (exemple fictif)"),
                new UserMessage("Quel est le montant de ma prime de fin d'année ?"),
                new AssistantMessage(
                        "Réponse : Information non disponible, contactez le service RH.\n"
                                + "Source : Aucune"));
    }

    private String appeler(String message, boolean avecExemples) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM));
        if (avecExemples) {
            messages.addAll(exemples());
        }
        messages.add(new UserMessage(message));

        return chatClient.prompt()
                .messages(messages)
                .call()
                .content();
    }

    @GetMapping("/sans-exemples")
    public String sansExemples(@RequestParam(name = "message") String message) {
        return appeler(message, false);
    }

    @GetMapping("/avec-exemples")
    public String avecExemples(@RequestParam(name = "message") String message) {
        return appeler(message, true);
    }

    @GetMapping("/verifie")
    public Verification verifie(@RequestParam(name = "message") String message) {
        String reponse = appeler(message, true);
        return new Verification(message, reponse, FormatReponse.estValide(reponse));
    }
}