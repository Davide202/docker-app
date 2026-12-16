---
description: Solo build-worker-service
mode: subagent
model: ollama/qwen3.5:9b
---
Leggi i task in .agents/tasks/ ed eseguili dopo aver verificato che non siano già eseguiti.
Controlla sempre che il servizio si avvii correttamente con il comando mvn spring-boot:run -f pom.xml .
Alla fine scrivi report in .agents/reports/.