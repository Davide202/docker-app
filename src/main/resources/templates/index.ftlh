<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Spring Boot + FreeMarker</title>
</head>
<body>
<h1>Ciao, ${nome}!</h1>

<#if citta?has_content>
    <ul>
        <#list citta as item>
            <li>${item}</li>
        </#list>
    </ul>
<#else>
    <p>Nessuna città disponibile.</p>
</#if>
</body>
</html>
