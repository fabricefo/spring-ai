package com.fabrice.springaidemo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AgentController {
    private final AgentCatalog catalog;
    private final AgentService service;

    public AgentController(AgentCatalog catalog, AgentService service) {
        this.catalog = catalog;
        this.service = service;
    }

    @GetMapping("/agent")
    public Map<String, Object> agent() {
        return Map.of("name", catalog.name(), "model", catalog.model(), "skills", catalog.skills(), "tools", catalog.tools(),
            "memory", catalog.memory(), "modelAvailable", service.isConfigured());
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String id = request.conversationId() == null ? UUID.randomUUID().toString() : request.conversationId();
        return new ChatResponse(id, service.reply(request.message(), id));
    }

    @ExceptionHandler(ModelUnavailableException.class)
    ResponseEntity<Map<String, String>> missingKey(ModelUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", ex.getMessage()));
    }

    public record ChatRequest(@NotBlank @Size(max = 4000) String message,
                              @Size(min = 36, max = 36) String conversationId) {}
    public record ChatResponse(String conversationId, String reply) {}
}