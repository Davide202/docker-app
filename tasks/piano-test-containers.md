# Piano di Test - ContainersController

## Inventario Endpoint

| # | Metodo | Percorso | Parametri | Descrizione |
|---|--------|----------|-----------|-------------|
| 1 | GET | `/containers` | - | Lista container |
| 2 | GET | `/containers/create` | - | Form creazione |
| 3 | POST | `/containers/create` | CreateContainerRequest | Crea container |
| 4 | POST | `/containers/delete` | selected (List<String>) | Delete multiplo |
| 5 | POST | `/containers/delete/{id}` | id (path) | Delete singolo |
| 6 | POST | `/containers/start/{id}` | id (path) | Start container |
| 7 | POST | `/containers/stop/{id}` | id (path) | Stop container |
| 8 | POST | `/containers/restart/{id}` | id (path) | Restart container |
| 9 | GET | `/containers/{id}/logs` | id (path), tail (query, default 200) | Mostra log |
| 10 | GET | `/containers/download-logs/{id}` | id (path) | Download log |

---

## Casi di Test

### Endpoint 1: GET /containers - Lista container

**Caso 1.1 - Pagina raggiungibile**
- Comando: `curl -s http://localhost:8000/containers`
- Atteso: HTTP 200, pagina HTML con tabella container
- Verifica: risposta contiene `<table>` o lista container

**Caso 1.2 - Container di prova visibili**
- Prerequisito: creare container test-xxx
- Comando: `curl -s http://localhost:8000/containers`
- Atteso: HTTP 200, pagina contiene nome container test-xxx

---

### Endpoint 2: GET /containers/create - Form creazione

**Caso 2.1 - Form risponde 200**
- Comando: `curl -s http://localhost:8000/containers/create`
- Atteso: HTTP 200, pagina HTML con form

**Caso 2.2 - Menu immagini locali presente**
- Prerequisito: avere immagini docker locali (docker images)
- Comando: `curl -s http://localhost:8000/containers/create`
- Atteso: HTTP 200, pagina contiene `<select>` con immagini

---

### Endpoint 3: POST /containers/create - Creazione container

**Caso 3.1 - Creazione valida completa**
- Payload: image=alpine, name=test-full, command="sleep 3600", envVars=["TEST=OK"], ports=["8080:80"], volumes=["/tmp:/data"], restartPolicy="always", startOnCreate=true
- Comando: `curl -s -X POST http://localhost:8000/containers/create -d "..."`
- Atteso: HTTP 302 redirect a /containers
- Verifica docker:
  - `docker inspect test-full` -> Env contiene TEST=OK
  - `docker inspect test-full` -> HostConfig.PortBindings ha 8080:80
  - `docker inspect test-full` -> Mounts ha /tmp:/data
  - `docker inspect test-full` -> HostConfig.RestartPolicy è always
  - `docker ps` -> container in stato Up

**Caso 3.2 - Creazione con soli campi obbligatori**
- Payload: image=alpine, command="sleep 3600", startOnCreate=true (niente name, env, ports, volumes, restart)
- Atteso: HTTP 302 redirect, container creato con nome auto-generato

**Caso 3.3 - Creazione senza avvio immediato**
- Payload: image=alpine, name=test-no-start, command="sleep 3600", startOnCreate=false
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps -a` -> container esiste ma stato Exited

---

### Errori di Creazione (Endpoint 3)

**Caso 3.4 - Immagine mancante**
- Payload: name=test-missing-img, startOnCreate=true (niente image)
- Atteso: HTTP 200, torna al form con messaggio errore "Immagine richiesta è obbligatoria", valori preservati

**Caso 3.5 - Nome già in uso**
- Prerequisito: container test-name-used esiste
- Payload: image=alpine, name=test-name-used, command="sleep 3600", startOnCreate=true
- Atteso: HTTP 200, torna al form con messaggio errore, nessun nuovo container creato

**Caso 3.6 - Riga env senza "="**
- Payload: image=alpine, name=test-bad-env, command="sleep 3600", envVars=["INVALID"], startOnCreate=true
- Atteso: HTTP 200, torna al form con messaggio errore "Variabile d'ambiente non valida"

**Caso 3.7 - Porta non numerica**
- Payload: image=alpine, name=test-bad-port, command="sleep 3600", ports=["abc:def"], startOnCreate=true
- Atteso: HTTP 200, torna al form con messaggio errore "Formato porta non valido"

**Caso 3.8 - Porta host già occupata**
- Prerequisito: container che usa porta 8080
- Payload: image=alpine, name=test-port-used, command="sleep 3600", ports=["8080:80"], startOnCreate=true
- Atteso: HTTP 200, torna al form con messaggio errore (BindException o simile)

**Caso 3.9 - Volume formato sbagliato**
- Payload: image=alpine, name=test-bad-vol, command="sleep 3600", volumes=["nocolon"], startOnCreate=true
- Atteso: HTTP 200, torna al form con messaggio errore "Formato volume non valido"

---

### Endpoint 4: POST /containers/delete - Delete multiplo

**Caso 4.1 - Delete multiplo funzionante**
- Prerequisito: container test-del1, test-del2 esistono
- Payload: selected=["test-del1", "test-del2"]
- Comando: `curl -s -X POST http://localhost:8000/containers/delete -d "selected=test-del1&selected=test-del2"`
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps -a` -> container test-del1 e test-del2 non esistono più

---

### Endpoint 5: POST /containers/delete/{id} - Delete singolo

**Caso 5.1 - Delete singolo funzionante**
- Prerequisito: container test-del-single esiste
- Comando: `curl -s -X POST http://localhost:8000/containers/delete/test-del-single`
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps -a` -> container non esiste più

**Caso 5.2 - Delete id inesistente**
- Comando: `curl -s -X POST http://localhost:8000/containers/delete/nonexistent12345`
- Atteso: HTTP 200 o 302, app non crasha (può mostrare errore o redirect)

---

### Endpoint 6: POST /containers/start/{id} - Start container

**Caso 6.1 - Start container fermo**
- Prerequisito: container test-start-stop è Exited
- Comando: `curl -s -X POST http://localhost:8000/containers/start/test-start-stop`
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps` -> container in stato Up

**Caso 6.2 - Start id inesistente**
- Comando: `curl -s -X POST http://localhost:8000/containers/start/nonexistent12345`
- Atteso: HTTP 200 o 302, app non crasha

---

### Endpoint 7: POST /containers/stop/{id} - Stop container

**Caso 7.1 - Stop container running**
- Prerequisito: container test-start-stop è Up
- Comando: `curl -s -X POST http://localhost:8000/containers/stop/test-start-stop`
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps -a` -> container in stato Exited

**Caso 7.2 - Stop id inesistente**
- Comando: `curl -s -X POST http://localhost:8000/containers/stop/nonexistent12345`
- Atteso: HTTP 200 o 302, app non crasha

---

### Endpoint 8: POST /containers/restart/{id} - Restart container

**Caso 8.1 - Restart container running**
- Prerequisito: container test-restart è Up
- Comando: `curl -s -X POST http://localhost:8000/containers/restart/test-restart`
- Atteso: HTTP 302 redirect
- Verifica docker: `docker ps` -> container ancora Up, stato refreshato

**Caso 8.2 - Restart id inesistente**
- Comando: `curl -s -X POST http://localhost:8000/containers/restart/nonexistent12345`
- Atteso: HTTP 200 o 302, app non crasha

---

### Endpoint 9: GET /containers/{id}/logs - Mostra log

**Caso 9.1 - Log container con output**
- Prerequisito: container test-logs creato con command="echo 'linea1'; echo 'linea2'; sleep 3600"
- Comando: `curl -s "http://localhost:8000/containers/test-logs/logs?tail=10"`
- Atteso: HTTP 200, pagina contiene "linea1" e "linea2"

**Caso 9.2 - Log con tail diverso**
- Comando: `curl -s "http://localhost:8000/containers/test-logs/logs?tail=5"`
- Atteso: HTTP 200, pagina mostra max 5 righe

**Caso 9.3 - Log id inesistente**
- Comando: `curl -s http://localhost:8000/containers/nonexistent12345/logs`
- Atteso: HTTP 200, app non crasha (pagina vuota o messaggio)

---

### Endpoint 10: GET /containers/download-logs/{id} - Download log

**Caso 10.1 - Download log funzionante**
- Prerequisito: container test-logs esiste
- Comando: `curl -s -I http://localhost:8000/containers/test-logs/download-logs`
- Atteso: HTTP 200, header Content-Disposition con filename .log

**Caso 10.2 - Download id inesistente**
- Comando: `curl -s -I http://localhost:8000/containers/nonexistent12345/download-logs`
- Atteso: HTTP 200 o 404, app non crasha

---

## Sequenza di Esecuzione

1. Avviare app in background
2. Creare container test-full (caso 3.1) - verifica completa
3. Test casi errori creazione (3.4-3.9)
4. Test start/stop/restart su container dedicati
5. Test log con container che produce output
6. Test delete singolo e multiplo
7. Pulizia: rimuovere tutti i container test-*

## Container di Prova da Creare

| Nome | Scopo | Comando |
|------|-------|---------|
| test-full | Creazione completa | sleep 3600 |
| test-no-start | Senza avvio | sleep 3600 |
| test-start-stop | Start/stop/restart | sleep 3600 |
| test-restart | Restart | sleep 3600 |
| test-logs | Log con output | echo 'linea1'; echo 'linea2'; sleep 3600 |
| test-del-single | Delete singolo | sleep 3600 |
| test-del1, test-del2 | Delete multiplo | sleep 3600 |

## Pulizia Finale

```bash
docker rm -f test-full test-no-start test-start-stop test-restart test-logs test-del-single test-del1 test-del2 2>/dev/null
```
