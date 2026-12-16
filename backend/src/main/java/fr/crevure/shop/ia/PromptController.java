package fr.crevure.shop.ia;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia")
public class PromptController {

    private final ChatClient chatClient;

    public PromptController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @PostMapping("/prompt")
    public Reponse prompt(@Valid @RequestBody Demande demande) {
        return new Reponse(chatClient.prompt(demande.prompt()).call().content());
    }

    public record Demande(@NotBlank String prompt) {
    }

    public record Reponse(String reponse) {
    }
}
