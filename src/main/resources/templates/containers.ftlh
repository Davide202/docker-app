<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Docker Manager - Containers</title>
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
        <h2>Containers</h2>
        <div class="d-flex gap-2">
            <a href="/containers/create" class="btn btn-primary">Nuovo container</a>
            <button type="submit" form="bulkDeleteForm" class="btn btn-danger"
                    onclick="return confirm('Eliminare i container selezionati?')">
                Elimina selezionati
            </button>
        </div>
    </div>

    <form id="bulkDeleteForm" action="/containers/delete" method="post">
        <div class="card shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th style="width: 40px;">
                            <input type="checkbox" class="form-check-input" id="selectAll" onclick="toggleAll(this)">
                        </th>
                        <th>ID</th>
                        <th>Nomi</th>
                        <th>Immagine</th>
                        <th>Stato</th>
                        <th>Porte</th>
                        <th class="text-end">Azioni</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#if containers?has_content>
                        <#list containers as container>
                            <tr>
                                <td>
                                    <input type="checkbox" class="form-check-input item-checkbox"
                                           name="selected" value="${container.id}">
                                </td>
                                <td><code>${container.id?truncate(12, '')}</code></td>
                                <td>
                                    <#if container.name?has_content>
                                        <#list container.name as n>
                                            <span class="badge bg-secondary">${n}</span>
                                        </#list>
                                    <#else>
                                        -
                                    </#if>
                                </td>
                                <td>${container.image!'-'}</td>
                                <td>
                                    <span class="badge ${container.status?lower_case?starts_with('up')?then('bg-success', 'bg-warning text-dark')}">
                                        ${container.status!'-'}
                                    </span>
                                </td>
                                <td>
                                    <#if container.ports?has_content>
                                        <#list container.ports as port>
                                            <small class="d-block text-muted">${port}</small>
                                        </#list>
                                    <#else>
                                        -
                                    </#if>
                                </td>
                                <td class="text-end">
                                    <a href="/containers/${container.id}/logs" class="btn btn-sm btn-outline-primary">
                                        Logs
                                    </a>
                                    <#if container.status?lower_case?starts_with('up')>
                                        <button type="submit"
                                                formaction="/containers/stop/${container.id}"
                                                formmethod="post"
                                                class="btn btn-sm btn-outline-warning"
                                                onclick="return confirm('Fermare il container ${container.id?truncate(12, '')}?')">
                                            Stop
                                        </button>
                                        <button type="submit"
                                                formaction="/containers/restart/${container.id}"
                                                formmethod="post"
                                                class="btn btn-sm btn-outline-info"
                                                onclick="return confirm('Riavviare il container ${container.id?truncate(12, '')}?')">
                                            Restart
                                        </button>
                                    <#else>
                                        <button type="submit"
                                                formaction="/containers/start/${container.id}"
                                                formmethod="post"
                                                class="btn btn-sm btn-outline-success">
                                            Avvia
                                        </button>
                                    </#if>
                                    <button type="submit"
                                            formaction="/containers/delete/${container.id}"
                                            formmethod="post"
                                            class="btn btn-sm btn-outline-danger"
                                            onclick="return confirm('Eliminare il container ${container.id?truncate(12, '')}?')">
                                        Elimina
                                    </button>
                                </td>
                            </tr>
                        </#list>
                    <#else>
                        <tr>
                            <td colspan="7" class="text-center py-4 text-muted">Nessun container trovato.</td>
                        </tr>
                    </#if>
                    </tbody>
                </table>
            </div>
        </div>
    </form>
</div>

<script>
    function toggleAll(source) {
        document.querySelectorAll('.item-checkbox').forEach(cb => cb.checked = source.checked);
    }
</script>
</body>
</html>