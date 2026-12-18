package com.fabrice.springaidemo;

import java.util.Arrays;
import java.util.List;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springaicommunity.agent.utils.Skills;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Configuration
public class AgentConfiguration {
    private static final List<Resource> SKILL_RESOURCES = List.of(
        new ClassPathResource("skills/explain"),
        new ClassPathResource("skills/compare")
    );

    @Bean
    List<SkillsTool.Skill> registeredSkills() {
        return List.copyOf(Skills.loadResources(SKILL_RESOURCES));
    }

    @Bean
    ToolCallback skillsCallback() {
        var builder = SkillsTool.builder();
        SKILL_RESOURCES.forEach(builder::addSkillsResource);
        return builder.build();
    }

    @Bean
    SessionService sessionService() {
        return DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder().build()).build();
    }

    @Bean
    ChatClient demoChatClient(ChatModel model, DemoTools tools, ToolCallback skillsCallback, SessionService sessions) {
        return ChatClient.builder(model)
            .defaultSystem("Tu es un assistant pédagogique en français. Utilise les skills explain et compare pour les questions pertinentes. Le glossaire et la date sont disponibles via les outils; ne prétends pas avoir exécuté un outil si tu ne l'as pas fait. N'exécute aucune action externe.")
            .defaultTools(tools)
            .defaultToolCallbacks(skillsCallback)
            .defaultAdvisors(SessionAdvisors.builder(sessions).build())
            .build();
    }

    @Bean
    AgentCatalog agentCatalog(List<SkillsTool.Skill> registeredSkills,
                              @Value("${spring.ai.google.genai.chat.model}") String model) {
        var skills = registeredSkills.stream().map(skill -> new AgentCatalog.Item(
            skill.name(), String.valueOf(skill.frontMatter().get("description")))).toList();
        var tools = Arrays.stream(DemoTools.class.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Tool.class))
            .map(method -> new AgentCatalog.Item(method.getName(), method.getAnnotation(Tool.class).description()))
            .sorted(java.util.Comparator.comparing(AgentCatalog.Item::name)).toList();
        return new AgentCatalog("spring-ai-demo", model, skills, tools, "Mémoire en session, en mémoire vive uniquement");
    }
}