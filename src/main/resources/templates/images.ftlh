<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Docker Manager - Images</title>
<#--    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">-->
    <link href="/css_bootstrap.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="/containers">Docker App</a>
        <div class="navbar-nav">
            <a class="nav-link" href="/containers">Containers</a>
            <a class="nav-link active" href="/images">Images</a>
            <a class="nav-link" href="/volumes">Volumes</a>
        </div>
    </div>
</nav>

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2>Images</h2>
        <button type="submit" form="bulkDeleteForm" class="btn btn-danger"
                onclick="return confirm('Eliminare le immagini selezionate?')">
            Elimina selezionate
        </button>
    </div>

    <form id="bulkDeleteForm" action="/images/delete" method="post">
        <div class="card shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th style="width: 40px;">
                            <input type="checkbox" class="form-check-input" id="selectAll" onclick="toggleAll(this)">
                        </th>
                        <th>ID</th>
                        <th>Tag</th>
                        <th>Parent / Name</th>
                        <th>Dimensione (Bytes)</th>
                        <th>Creata il</th>
                        <th class="text-end">Azioni</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#if images?has_content>
                        <#list images as image>
                            <tr>
                                <td>
                                    <input type="checkbox" class="form-check-input item-checkbox"
                                           name="selected" value="${image.id}">
                                </td>
                                <td><code>${image.id?replace('sha256:', '')?truncate(12, '')}</code></td>
                                <td><strong>${image.tag!'-'}</strong></td>
                                <td><small class="text-muted">${image.name!'-'}</small></td>
                                <td>${image.size!'-'}</td>
                                <td>${image.created!'-'}</td>
                                <td class="text-end">
                                    <button type="submit"
                                            formaction="/images/delete/${image.id}"
                                            formmethod="post"
                                            class="btn btn-sm btn-outline-danger"
                                            onclick="return confirm('Eliminare questa immagine?')">
                                        Elimina
                                    </button>
                                </td>
                            </tr>
                        </#list>
                    <#else>
                        <tr>
                            <td colspan="7" class="text-center py-4 text-muted">Nessuna immagine trovata.</td>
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