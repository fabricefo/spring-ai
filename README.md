# Démonstration Spring AI

Application pédagogique Spring Boot avec conversation Gemini, deux outils locaux sûrs, deux fichiers `SKILL.md` réellement enregistrés comme callback Spring AI Agent Utils, et mémoire isolée par identifiant de conversation. Le panneau de configuration lit les descriptions issues des mêmes ressources et annotations que les outils enregistrés.

## Démarrer

Prérequis : Java 21 et Maven 3.9 (ou Docker). La clé Gemini n'est **pas** nécessaire pour démarrer, mais le chat renvoie alors HTTP 503 avec une explication.

```bash
export GEMINI_API_KEY='votre-clé'
mvn spring-boot:run
```

Ouvrir `http://localhost:8080`. Sans Java local :

```bash
docker run --rm -p 8080:8080 -e GEMINI_API_KEY \
  -v "$PWD":/workspace -w /workspace maven:3.9-eclipse-temurin-21 mvn spring-boot:run
```

### Console BootUI (développement uniquement)

BootUI est une console de diagnostic de l'application, **distincte du chat**. Le profil Maven `dev` ajoute le starter BootUI et active le profil Spring `dev` :

```bash
mvn -Pdev spring-boot:run
```

Ouvrir `http://localhost:8080/bootui` pour BootUI ; le chat reste sur `http://localhost:8080/`. Sans Java local :

```bash
docker run --rm -p 127.0.0.1:8080:8080 -e GEMINI_API_KEY \
  -e BOOTUI_TRUST_CONTAINER_GATEWAY=AUTO \
  -v "$PWD":/workspace -w /workspace maven:3.9-eclipse-temurin-21 mvn -Pdev spring-boot:run
```

Sans `-Pdev`, BootUI n'est pas ajouté à l'application. Garder cette console locale ; ne pas l'activer sur un déploiement public. Une clé Gemini n'est nécessaire que pour utiliser le chat.

Pour les tests : `mvn test` ou `docker run --rm -v "$PWD":/workspace -w /workspace maven:3.9-eclipse-temurin-21 mvn test`.

## API

- `GET /api/agent` : modèle Gemini (`gemini-2.5-flash`), compétences, outils, mémoire et disponibilité du modèle (jamais la clé).
- `POST /api/chat` : `{"message":"Explique le RAG","conversationId":null}`. Répond avec `conversationId` et `reply`. Réutiliser cet ID pour garder le contexte; ne pas le partager. Message vide ou trop long : HTTP 400; clé absente : HTTP 503.

Les outils `lookupGlossary` (glossaire statique) et `currentDateUtc` n'ont aucun effet externe. Les skills `explain` et `compare` sont chargés depuis `src/main/resources/skills/`. Les tests ne contactent pas Gemini. La mémoire est uniquement en RAM et perdue au redémarrage; pas d'authentification, de persistance, de streaming ni de déploiement de production. L'ID de conversation est conservé dans `sessionStorage` (un onglet). Ne pas exposer cette démo publique sans authentification et contrôle de coûts.