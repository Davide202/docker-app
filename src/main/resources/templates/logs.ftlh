<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Docker Manager - Container Logs</title>
<#--    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">-->
    <link href="/css_bootstrap.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="/containers">Docker App</a>
        <div class="navbar-nav">
            <a class="nav-link active" href="/containers">Containers</a>
            <a class="nav-link" href="/images">Images</a>
            <a class="nav-link" href="/volumes">Volumes</a>
        </div>
    </div>
</nav>

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h2 class="mb-0">Logs Container</h2>
            <#if container??>
                <small class="text-muted">
                    <span>ID: <code>${container.id}</code> |</span>
                    <span>Nome: <strong>${container.name[0]!'-'}</strong> |</span>
                    <span>Immagine: <strong>${container.image!'-'}</strong> </span>
                </small>
            </#if>
        </div>
        <a href="/containers" class="btn btn-secondary">Torna ai Containers</a>
    </div>

    <#if container??>
        <div class="d-flex gap-2">
            <form method="get" style="display: inline;">
                <select name="tail" onchange="this.form.submit()">
                    <option value="200"<#if tail == 200> selected</#if>>200 righe</option>
                    <option value="500"<#if tail == 500> selected</#if>>500 righe</option>
                    <option value="1000"<#if tail == 1000> selected</#if>>1000 righe</option>
                    <option value="5000"<#if tail == 5000> selected</#if>>5000 righe</option>
                </select>
            </form>
            <a href="/containers/download-logs/${container.id}" class="btn btn-outline-primary btn-sm">Download Log</a>
        </div>
        <div class="card bg-dark text-light shadow-sm">
            <div class="card-header border-secondary d-flex justify-content-between">
                <span>Console Output</span>
                <span class="badge bg-info text-dark">${container.status!''}</span>
            </div>
            <div class="card-body">
                <#if logs?has_content>
                    <pre id="logBox" class="mb-0" style="max-height: 600px; overflow-y: auto; font-size: 0.875rem;">
                        <#list logs as line>${line}</#list>
                    </pre>
                <#else>
                    <p class="text-secondary mb-0">Nessun log disponibile per questo container.</p>
                </#if>
            </div>
        </div>
    <#else>
        <div class="alert alert-warning">
            Container non trovato.
        </div>
    </#if>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        var logBox = document.getElementById('logBox');
        if (logBox) {
            logBox.scrollTop = logBox.scrollHeight;
        }
    });
</script>
</body>
</html>