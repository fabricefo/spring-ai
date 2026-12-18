package com.fabrice.springaidemo;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AgentIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired List<SkillsTool.Skill> registeredSkills;
    @Autowired ToolCallback skillsCallback;
    @Autowired DemoTools tools;

    @Test
    void catalogReflectsRegisteredSkillsAndTools() throws Exception {
        org.junit.jupiter.api.Assertions.assertEquals(2, registeredSkills.size());
        org.junit.jupiter.api.Assertions.assertFalse(skillsCallback.getToolDefinition().description().isBlank());
        org.junit.jupiter.api.Assertions.assertTrue(skillsCallback.call("{\"command\":\"explain\"}").contains("analogie"));
        org.junit.jupiter.api.Assertions.assertTrue(skillsCallback.call("{\"command\":\"compare\"}").contains("tableau"));
        mvc.perform(get("/api/agent"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.skills", hasSize(2)))
            .andExpect(jsonPath("$.skills[0].name", is(registeredSkills.get(0).name())))
            .andExpect(jsonPath("$.tools", hasSize(2)))
            .andExpect(jsonPath("$.model", is("gemini-2.5-flash")))
            .andExpect(jsonPath("$.modelAvailable", is(false)))
            .andExpect(jsonPath("$.apiKey").doesNotExist());
    }

    @Test
    void withoutKeyReturnsHelpful503WithoutCallingModel() throws Exception {
        mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON)
            .content("{\"message\":\"Bonjour\"}"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.error", is("Définissez GEMINI_API_KEY pour activer le chat.")));
    }

    @Test
    void malformedMessagesAreRejected() throws Exception {
        mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON)
            .content("{\"message\":\"   \"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON)
            .content("{\"message\":\"Bonjour\",\"conversationId\":\"bad\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void safeGlossaryIsBounded() {
        org.junit.jupiter.api.Assertions.assertTrue(tools.lookupGlossary("RAG").contains("Retrieval"));
        org.junit.jupiter.api.Assertions.assertEquals("Terme absent du glossaire.", tools.lookupGlossary("arbitrary"));
    }
}