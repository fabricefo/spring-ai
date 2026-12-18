package com.fabrice.springaidemo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AgentService {
    private final ChatClient client;
    private final boolean configured;

    public AgentService(ChatClient client, @Value("${GEMINI_API_KEY:missing-key}") String apiKey) {
        this.client = client;
        this.configured = !apiKey.isBlank() && !apiKey.equals("missing-key");
    }

    public String reply(String message, String conversationId) {
        if (!configured) throw new ModelUnavailableException();
        return client.prompt().user(message).advisors(SessionAdvisors.session(conversationId)).call().content();
    }

    public boolean isConfigured() { return configured; }
}