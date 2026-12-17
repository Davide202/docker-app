<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Docker Manager - Nuovo Container</title>
    <link href="/css_bootstrap.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="/containers">Docker App</a>
        <div class="navbar-nav">
            <a class="nav-link" href="/containers">Containers</a>
            <a class="nav-link" href="/images">Images</a>
            <a class="nav-link" href="/volumes">Volumes</a>
        </div>
    </div>
</nav>

<div class="container">
    <h2>Nuovo Container</h2>
    
    <#if error?has_content>
        <div class="alert alert-danger mt-3">${error}</div>
    </#if>
    
    <form action="/containers/create" method="post" id="createForm">
        <div class="card p-4">
            <div class="mb-3">
                <label for="image" class="form-label">Immagine *</label>
                <select class="form-select" id="image" name="image" required>
                    <option value="">Seleziona un'immagine...</option>
                    <#list images?default([]) as image>
                        <option value="${image.fullName}">${image.fullName}</option>
                    </#list>
                </select>
                <#if images?size == 0>
                    <small class="text-muted">Nessuna immagine locale disponibile</small>
                </#if>
            </div>
            
            <div class="mb-3">
                <label for="name" class="form-label">Nome container (opzionale)</label>
                <input type="text" class="form-control" id="name" name="name" value="${request.name?default('')}">
            </div>
            
            <div class="mb-3">
                <label for="command" class="form-label">Command/Args (opzionale)</label>
                <textarea class="form-control" id="command" name="command" rows="2">${request.command?default('')}</textarea>
                <small class="form-text text-muted">Comando e argomenti separati da spazi</small>
            </div>
            
            <div class="mb-3">
                <label for="envVars" class="form-label">Environment Variables (opzionale)</label>
                <textarea class="form-control" id="envVars" name="envVars" rows="3" placeholder="KEY=value"></textarea>
                <small class="form-text text-muted">Una variabile per riga, formato KEY=value</small>
            </div>
            
            <div class="mb-3">
                <label for="ports" class="form-label">Ports (opzionale)</label>
                <textarea class="form-control" id="ports" name="ports" rows="2" placeholder="8080:80"></textarea>
                <small class="form-text text-muted">Una porta per riga, formato host:container</small>
            </div>
            
            <div class="mb-3">
                <label for="volumes" class="form-label">Volumes (opzionale)</label>
                <textarea class="form-control" id="volumes" name="volumes" rows="2" placeholder="/host/path:/container/path"></textarea>
                <small class="form-text text-muted">Un volume per riga, formato hostPath:containerPath</small>
            </div>
            
            <div class="mb-3">
                <label for="restartPolicy" class="form-label">Restart Policy</label>
                <select class="form-select" id="restartPolicy" name="restartPolicy">
                    <option value="no" <#if request.restartPolicy?default('no') == 'no'>selected</#if>>no</option>
                    <option value="always" <#if request.restartPolicy?default('no') == 'always'>selected</#if>>always</option>
                    <option value="unless-stopped" <#if request.restartPolicy?default('no') == 'unless-stopped'>selected</#if>>unless-stopped</option>
                    <option value="on-failure" <#if request.restartPolicy?default('no') == 'on-failure'>selected</#if>>on-failure</option>
                </select>
            </div>
            
            <div class="mb-3 form-check">
                <input type="checkbox" class="form-check-input" id="startOnCreate" name="startOnCreate" <#if request.startOnCreate?default(true)>checked</#if>>
                <label class="form-check-label" for="startOnCreate">Avvia container dopo la creazione</label>
            </div>
            
            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-primary" <#if images?size == 0>disabled</#if>>Crea Container</button>
                <a href="/containers" class="btn btn-secondary">Annulla</a>
            </div>
        </div>
    </form>
</div>

<script>
document.getElementById('createForm').addEventListener('submit', function(e) {
    const envText = document.getElementById('envVars').value;
    const portText = document.getElementById('ports').value;
    const volText = document.getElementById('volumes').value;
    
    // Convert textarea to hidden inputs for array submission
    function createHiddenInputs(id, name, text) {
        const existing = document.querySelectorAll('input[name="' + name + '"]');
        existing.forEach(el => el.remove());
        
        if (text.trim()) {
            const lines = text.split('\n').filter(line => line.trim());
            lines.forEach(line => {
                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = name;
                input.value = line.trim();
                e.target.appendChild(input);
            });
        }
    }
    
    createHiddenInputs('envVars', 'envVars', envText);
    createHiddenInputs('ports', 'ports', portText);
    createHiddenInputs('volumes', 'volumes', volText);
});
</script>

</body>
</html>
