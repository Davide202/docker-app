Verifica e avvio del progetto.
Obiettivo: il progetto deve compilare, avviarsi e rispondere. Correggi gli errori che trovi, uno alla volta.
Procedura:
1. Leggi pom.xml e annota: versione Spring Boot, versione Java, dipendenze principali con le loro versioni. Leggi anche application.properties per la porta del server.
2. Compila con ./mvnw -q compile. Se compila, vai al passo 5.
3. Se ci sono errori, affronta SOLO il primo errore dell'output, gli altri spesso sono conseguenze. Leggi il file coinvolto e capisci la causa prima di toccare qualsiasi cosa.
   - Se l'errore riguarda un import, una classe non trovata o una dipendenza: confronta con le versioni nel pom. Esempio tipico: Spring Boot 3 usa jakarta.* e non javax.*, Spring Boot 2 il contrario. Adatta il codice alla versione presente nel pom, NON cambiare le versioni nel pom per far contento il codice, salvo che una dipendenza manchi del tutto: in quel caso aggiungila con la versione gestita da Spring Boot, senza specificare versioni a mano se il parent le gestisce gia'.
   - Vietato aggiornare o retrocedere versioni maggiori di Spring Boot o Java.
4. Per ogni correzione: crea un piccolo task in tasks/fix-N.md con percorso esatto, oldString corta e newString esatta, delegalo a @app-builder, verifica con read che la modifica ci sia, poi ricompila. Ripeti dal passo 3, massimo 5 cicli di correzione. Se un fix fallisce 2 volte col builder, fallo tu e segnalalo.
5. Quando compila, avvia l'app in background: nohup ./mvnw spring-boot:run > /tmp/docker-app.log 2>&1 & poi aspetta qualche secondo e controlla il log.
6. Verifica che risponda: curl -s -o /dev/null -w "%{http_code}" http://localhost:PORTA/containers usando la porta letta da application.properties. Se non risponde o il log contiene errori di avvio, leggili, correggi come al passo 3 e riprova, massimo 3 tentativi di avvio.
7. Alla fine ferma sempre l'app avviata da te, non lasciarla in esecuzione.
Report finale: versioni trovate nel pom (Spring Boot e Java), errori trovati e come li hai corretti, chi ha eseguito ogni fix (builder o tu), esito compilazione, esito avvio con codice HTTP della verifica.