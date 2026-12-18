# Migrate demo from OpenAI to Gemini

> **For Hermes:** Use subagent-driven-development skill to implement this plan task-by-task.

**Goal:** Keep the existing chat, skills, tools and frontend while using Google Gemini via `GEMINI_API_KEY` instead of OpenAI.

**Architecture:** Replace only the Spring AI model starter and model configuration; retain ChatClient, session advisor, skill callbacks, safe tools and HTTP contract. Preserve keyless startup and 503 behavior. Make the model identity visible to the user.

**Tech Stack:** Java 21, Spring Boot 4.2.1, Spring AI 2.1.1 Google GenAI starter, Gemini 2.5 Flash.

---

### Task 1: Configure Gemini dependency and properties
**Files:** `pom.xml`, `src/main/resources/application.properties`.
**Steps:** Replace OpenAI starter with `spring-ai-starter-model-google-genai`. Configure `spring.ai.google.genai.api-key=${GEMINI_API_KEY:missing-key}` and `spring.ai.google.genai.chat.model=gemini-2.5-flash`. Run Docker Maven test; resolve compatibility failures against official Spring AI docs.

### Task 2: Update keyless flow and agent identity
**Files:** `AgentService.java`, `ModelUnavailableException.java`, `AgentController.java`, `app.js`, `AgentIntegrationTest.java`.
**Steps:** Adapt key check and error text to GEMINI_API_KEY; expose configured model name without secrets via `/api/agent` and show it on frontend. Update tests; verify missing key 503 and catalog payload; keep conversation/session behavior.

### Task 3: Docs, browser and publication
**Files:** `README.md`, `tests/chat-ui.test.cjs` if UI contract changes.
**Steps:** Document Gemini API key setup, run Maven clean package and Node tests, HTTP/browser smoke, review for secrets, commit and publish. Verify exact GitHub commit and CI. A live Gemini response cannot be claimed without a real key.

**Non-goals:** No key storage in repository, no switchable provider UI, no deployment, no unsupported assertion that live Gemini API was tested.