Task 6: Creazione funzionalità download file di log del container.

Nella pagina dei log aggiungi un pulsante che permetta il download di un file contenente tutti i log del container dalla sua creazione.

Spezza il task in tanti piccoli sotto-task ognuno deve contenere una semplice modifica di poche righe di un singolo file, 
per ciascun sotto-task scrivi un file all'interno della cartella tasks con la descrizione puntuale e più dettagliata possibile
indicando con precisione il file da modificare e le modifiche da apportare, 
delega ogni sotto-task all'agente @app-builder,
al termine di ciascun sotto task verifica che l'agente @app-builder abbia portato a termine correttamente il sotto-task
verificando che il contenuto del file sia quello atteso.

Se l'agente @app-builder termina correttamente un sotto-task passa al successivo sotto-task,
se l'agente @app-builder termina in errore un sotto-task prova a semplificare il sotto-task o a descriverlo meglio modificando il relativo file di sotto-task.


# Lavoro 06: download dei log del container.
## Obiettivo: nella pagina dei log, un pulsante "Scarica log" che scarica un file .log con TUTTI i log del container dalla creazione, senza limite di righe.
## Vincoli: endpoint GET /containers/{id}/logs/download nel controller esistente, risposta come allegato (Content-Disposition attachment, nome file con id container e estensione .log), metodo nuovo nel service esistente riusando il pattern di getLogs ma senza withTail, pulsante come semplice link nella vista logs esistente. Niente file nuovi di codice.
Prima leggi tu i 3 file coinvolti per ricavare percorsi, nomi e stringhe esatte.
Poi spezza in piccoli sotto-task, uno per file, ognuno in tasks/06-1.md, tasks/06-2.md, ecc. (cartella tasks, mai .tasks). Ogni sotto-task contiene SOLO: percorso esatto del file, oldString corta (max 3 righe) e newString esatta. Niente descrizioni in prosa.
Delega a @app-builder un sotto-task alla volta, passandogli solo il percorso del file task. Aspetta l'esito prima del successivo.
Dopo ogni sotto-task, verifica tu con read che nel file modificato ci sia la newString attesa. Se manca o il builder ha dato errore, semplifica il sotto-task e ridelegalo, massimo 2 tentativi per sotto-task. Se fallisce ancora, fai tu la modifica e segnalalo nel report finale.
Alla fine compila con ./mvnw -q compile e riporta: esito di ogni sotto-task, chi l'ha eseguito (builder o tu), esito compilazione.