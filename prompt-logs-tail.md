PASSO 1: usa write per creare tasks/02-logs-tail.md con questo contenuto esatto.
PASSO 2: usa read per verificarlo.
PASSO 3: delega a @app-builder passandogli solo il percorso relativo del task. Tu non modificare codice.

Contenuto del task:
# Task 02 - Tail configurabile nei log container
Obiettivo: l'utente sceglie quante righe di log vedere: 200, 500, 1000, 5000. Default 200.
Prima leggi con read i 3 file da modificare, cercali con glob: ContainersController.java, ContainerService.java, e la vista dei log (logs.* in templates). Usa solo percorsi relativi.
Modifiche esatte:
1. ContainerService: cambia firma in getLogs(DockerContainer dc, int tail). Dentro, sostituisci withTail(200) con withTail(tail). Nient'altro cambia.
2. ContainersController.showLogs: aggiungi parametro @RequestParam(defaultValue = "200") int tail. Passa tail a getLogs(container, tail) e aggiungi model.addAttribute("tail", tail).
3. Vista logs: sopra la card dei log aggiungi un form method="get" con una select name="tail" con opzioni 200, 500, 1000, 5000, onchange="this.form.submit()". L'opzione uguale a ${tail} deve avere selected, usa <#if tail == 200>selected</#if> e cosi per le altre.
4. Vista logs: dai id="logBox" al tag pre esistente e in fondo alla pagina aggiungi uno script che scorre in fondo: document.getElementById('logBox').scrollTop = document.getElementById('logBox').scrollHeight; con controllo che l'elemento esista.
   Verifica obbligatoria: rileggi con read i 3 file modificati e controlla che le 4 modifiche ci siano. Poi compila con bash: ./mvnw -q compile (se non c'e mvnw, usa mvn -q compile). Riporta l'esito della compilazione. Se fallisce, correggi e ricompila.