**Obiettivo: testare dal vivo TUTTI gli endpoint di ContainersController e sistemare quelli che non funzionano, uno alla volta.

Regole di sicurezza per i test:
- Non toccare MAI i container gia' esistenti: niente stop, restart o delete su di loro.
- Usa solo container di prova creati da te, con nome che inizia per "test-", e rimuovili tutti alla fine.
- Immagine di prova: alpine con comando "sleep 3600", cosi' il container resta attivo. Se alpine non e' presente in locale, scaricala con docker pull alpine da terminale (solo per il test, non e' una funzionalita' dell'app). Non usare hello-world: stampa e muore subito, non va bene per testare start/stop/restart.

Fase 1 - Piano di test, prima di toccare qualsiasi cosa:
- Leggi ContainersController e fai l'inventario completo degli endpoint: metodo, percorso, parametri.
- Scrivi il piano in tasks/piano-test-containers.md: per ogni endpoint, i casi da provare, sia input validi sia input sbagliati o limite. Al minimo:
    - Lista container: pagina raggiungibile, i container di prova compaiono.
    - Form di creazione: risponde 200, il menu contiene le immagini locali.
    - Creazione valida completa: nome, comando sleep 3600, una variabile d'ambiente, una porta mappata, un volume, restart policy, avvio immediato. Verifica con docker inspect che TUTTO sia stato applicato davvero: env presente, porta mappata come richiesto, volume montato, restart policy corretta, container in stato running.
    - Creazione con soli campi obbligatori: niente nome, niente comando, niente env/porte/volumi.
    - Creazione senza avvio immediato: il container deve esistere ma essere fermo.
    - Errori di creazione, uno per caso: immagine mancante, nome gia' in uso, riga env senza "=", porta non numerica, porta host gia' occupata, volume con formato sbagliato. In ogni caso l'app deve tornare al form con un messaggio chiaro e i valori inseriti ancora presenti, mai pagina di errore generica, e nessun container deve essere stato creato.
    - Start, stop, restart su un container di prova: dopo ogni azione verifica lo stato reale con docker ps -a, non fidarti solo della risposta HTTP.
    - Log: genera qualche riga di log in un container di prova e verifica che la pagina dei log le mostri, con i vari valori di tail.
    - Delete singolo e delete multiplo, se esistono: verifica con docker ps -a che i container di prova siano spariti davvero.
    - Endpoint con id inesistente: log, start, stop, delete con un id inventato non devono far esplodere l'app.
- Mostrami il piano in chat e aspetta il mio ok prima di eseguire.

Fase 2 - Esecuzione, un endpoint alla volta:
- Avvia l'app in background, aspetta che risponda, poi esegui i casi del piano con curl, registrando per ognuno: comando usato, codice HTTP, esito atteso, esito ottenuto.
- Se un caso fallisce: fermati su quel caso, individua la causa nel codice, crea un piccolo task di fix in tasks/ con percorso esatto e oldString/newString esatti, delegalo a @app-builder, verifica con read, ricompila, riavvia l'app e ripeti quel caso finche' passa. Solo dopo passa al caso successivo.
- Se @app-builder fallisce o si tronca: NON fare la modifica tu in fallback. Fermati e riferiscimi l'errore esatto.
- Dopo ogni fix, riesegui anche i casi gia' passati dello stesso endpoint, per controllare di non aver rotto altro.

Fase 3 - Chiusura:
- Rimuovi tutti i container di prova rimasti, ferma l'app che hai avviato.
- Report finale in tabella: endpoint, caso, esito prima del fix, fix applicato (numero task), esito dopo. In fondo: elenco dei container di prova rimossi e conferma che nessun container preesistente e' stato toccato.**