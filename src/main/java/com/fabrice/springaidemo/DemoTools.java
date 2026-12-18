package com.fabrice.springaidemo;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class DemoTools {
    private static final Map<String, String> GLOSSARY = Map.of(
        "llm", "Large Language Model : modèle de langage entraîné sur de grands corpus.",
        "rag", "Retrieval-Augmented Generation : réponse enrichie par des documents récupérés.",
        "tool calling", "Capacité du modèle à demander l'exécution d'une fonction déclarée.",
        "skill", "Instruction spécialisée chargée à la demande pour guider une tâche."
    );

    @Tool(description = "Chercher la définition d'un terme dans un petit glossaire local et fixe (LLM, RAG, tool calling, skill).")
    public String lookupGlossary(@ToolParam(description = "Terme à chercher") String term) {
        if (term == null) return "Terme absent du glossaire.";
        return GLOSSARY.getOrDefault(term.strip().toLowerCase(Locale.ROOT), "Terme absent du glossaire.");
    }

    @Tool(description = "Donner la date actuelle en UTC, sans accès réseau ni fichier.")
    public String currentDateUtc() {
        return LocalDate.now(ZoneOffset.UTC).toString();
    }
}