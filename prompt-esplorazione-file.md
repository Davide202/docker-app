# Lavoro 07: esplorazione dei file dentro il container.
## Obiettivo: dalla lista container, un pulsante "File" apre una pagina che mostra il contenuto di una cartella del container (default /). Le cartelle sono cliccabili per entrarci, i file sono cliccabili per vederne il contenuto testuale in pagina. Link per tornare alla cartella superiore.
## Vincoli tecnici:
- Lettura tramite docker-java copyArchiveFromContainerCmd, che restituisce uno stream tar. Vietato exec dentro il container, vietato usare shell.
- Service esistente: aggiungi un record annidato FileEntry(String name, boolean directory, long size), un metodo listFiles(containerId, path) che restituisce SOLO i figli diretti della cartella (il tar e' ricorsivo, filtra per profondita', massimo 1000 voci, prima le cartelle poi i file, ordine alfabetico), e un metodo readFile(containerId, path) che restituisce il contenuto come stringa UTF-8.
- Limiti readFile: se il file supera 512 KB o contiene byte zero (binario), restituisci un messaggio di avviso invece del contenuto.
- Controller esistente: GET /containers/{id}/files con parametro path default "/", e GET /containers/{id}/files/view con parametro path obbligatorio. Entrambi usano la stessa vista "files" con attributi: containerId, path, parentPath, entries (solo nel primo), content e fileName (solo nel secondo).
- Normalizza sempre il path: deve iniziare con /, niente sequenze ".." nel risultato finale.
- Vista nuova templates/files.ftlh: la scrivi TU con write, e' l'unico file nuovo consentito. Tabella Bootstrap coerente con le altre pagine: nome, tipo, dimensione. Il contenuto del file va in un tag pre con escaping FreeMarker ?html, obbligatorio.
- Pulsante "File" nella lista container esistente, accanto a Logs, stesso stile btn-outline.
- Prima controlla nel pom se commons-compress e' gia' disponibile come dipendenza transitiva di docker-java; se non c'e', aggiungi un sotto-task per il pom.
  Prima leggi tu i file coinvolti (service, controller, lista container, pom) per ricavare percorsi, nomi e stringhe esatte.
  Poi spezza in piccoli sotto-task, uno per modifica, in tasks/07-1.md, tasks/07-2.md, ecc. (cartella tasks, mai .tasks). Ogni sotto-task contiene SOLO: percorso esatto del file, oldString corta (max 3 righe) e newString esatta. Niente descrizioni in prosa. Gli import nuovi sono sotto-task separati.
  Delega a @app-builder un sotto-task alla volta, passandogli solo il percorso del file task. Aspetta l'esito prima del successivo.
  Dopo ogni sotto-task, verifica tu con read che nel file modificato ci sia la newString attesa. Se manca o il builder ha dato errore, semplifica il sotto-task e ridelegalo, massimo 2 tentativi. Se fallisce ancora, fai tu la modifica e segnalalo nel report.
  Alla fine compila con ./mvnw -q compile e riporta: esito di ogni sotto-task, chi l'ha eseguito (builder o tu), esito compilazione.