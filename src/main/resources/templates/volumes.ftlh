<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Docker Manager - Volumes</title>
<#--    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">-->
    <link href="/css_bootstrap.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="/containers">Docker App</a>
        <div class="navbar-nav">
            <a class="nav-link" href="/containers">Containers</a>
            <a class="nav-link" href="/images">Images</a>
            <a class="nav-link active" href="/volumes">Volumes</a>
        </div>
    </div>
</nav>

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2>Volumes</h2>
        <button type="submit" form="bulkDeleteForm" class="btn btn-danger"
                onclick="return confirm('Eliminare i volumi selezionati?')">
            Elimina selezionati
        </button>
    </div>

    <form id="bulkDeleteForm" action="/volumes/delete" method="post">
        <div class="card shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th style="width: 40px;">
                            <input type="checkbox" class="form-check-input" id="selectAll" onclick="toggleAll(this)">
                        </th>
                        <th>Nome</th>
                        <th>Driver</th>
                        <th>Mountpoint</th>
                        <th>Creato il</th>
                        <th class="text-end">Azioni</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#if volumes?has_content>
                        <#list volumes as volume>
                            <tr>
                                <td>
                                    <input type="checkbox" class="form-check-input item-checkbox"
                                           name="selected" value="${volume.name}">
                                </td>
                                <td><strong>${volume.name}</strong></td>
                                <td><span class="badge bg-secondary">${volume.driver!'-'}</span></td>
                                <td><code>${volume.mountpoint!'-'}</code></td>
                                <td>${volume.created!'-'}</td>
                                <td class="text-end">
                                    <button type="submit"
                                            formaction="/volumes/delete/${volume.name}"
                                            formmethod="post"
                                            class="btn btn-sm btn-outline-danger"
                                            onclick="return confirm('Eliminare il volume ${volume.name}?')">
                                        Elimina
                                    </button>
                                </td>
                            </tr>
                        </#list>
                    <#else>
                        <tr>
                            <td colspan="6" class="text-center py-4 text-muted">Nessun volume trovato.</td>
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