package org.example.agentservice.controller;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/api/agent")
public class ChatController {

    private final ChatClient chatClient;

    /**
     * McpSyncClient découvre automatiquement TOUS les outils MCP
     * des services configurés dans application.properties
     */
    public ChatController(
            ChatClient.Builder builder,
            ChatMemory memory,
            SyncMcpToolCallbackProvider mcpTools) {

        String systemPrompt = """
            Tu es un assistant intelligent qui aide à gérer les produits et les stocks.
            
            Tu as accès à deux services:
            - Service Produit: rechercher, lister, ajouter des produits
            - Service Stock: vérifier, ajouter, retirer du stock
            
            Instructions:
            - Réponds toujours en français
            - Utilise les outils disponibles pour répondre aux questions
            - Sois clair et précis dans tes réponses
            """;

        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .defaultToolCallbacks(mcpTools)
                // Découvre TOUS les outils MCP (Produit + Stock)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build()) // constructeur privé remplacé par builder
                .build();
    }

    @GetMapping("/ask")



    public Flux<String> ask(@RequestParam String message) {
        return chatClient
                .prompt()
                .user(message)
                .stream()
                .content();
    }
}
