const API_DISC = 'api/disciplinas';

/* ---------- helpers ---------- */
function badgeSituacao(sit) {
    var map = {
        aprovado:  '<span class="badge badge-green">Aprovado</span>',
        reprovado: '<span class="badge badge-red">Reprovado</span>',
        cursando:  '<span class="badge badge-blue">Cursando</span>'
    };
    return map[(sit || '').toLowerCase()] || '<span class="badge badge-gray">' + sit + '</span>';
}

/* ---------- listar (com filtro opcional) ---------- */
function listarDisciplinas(situacaoFiltro) {
    var url = API_DISC;
    if (situacaoFiltro && situacaoFiltro !== '') {
        url += '?situacao=' + encodeURIComponent(situacaoFiltro);
    }
    fetch(url)
        .then(function(res) {
            return res.json();
        })
        .then(function(data) {
            renderTabelaDisciplinas(data);
        })
        .catch(function() {
            toast('Erro ao carregar disciplinas', 'error');
        });
}

function renderTabelaDisciplinas(lista) {
    var tbody = document.querySelector('#tabela-disc tbody');
    if (!lista || lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty">Nenhuma disciplina encontrada.</td></tr>';
        return;
    }
    tbody.innerHTML = lista.map(function(d) {
        return '<tr>' +
            '<td>' + d.id + '</td>' +
            '<td>' + d.nome + '</td>' +
            '<td>' + d.professor + '</td>' +
            '<td>' + d.cargaHoraria + 'h</td>' +
            '<td>' + d.idAluno + '</td>' +
            '<td>' + d.nota.toFixed(1) + '</td>' +
            '<td>' + badgeSituacao(d.situacao) + '</td>' +
            '<td>' +
                '<button class="btn btn-warning" onclick="preencherEdicaoDisc(' +
                    d.id + ',\'' + esc(d.nome) + '\',' +
                    '\'' + esc(d.professor) + '\',' +
                    d.cargaHoraria + ',' +
                    d.idAluno + ',' +
                    d.nota + ',' +
                    '\'' + d.situacao + '\')">Editar</button> ' +
                '<button class="btn btn-danger" onclick="deletarDisc(' + d.id + ')">Excluir</button>' +
            '</td>' +
        '</tr>';
    }).join('');
}

function aplicarFiltro() {
    var val = document.getElementById('filtro-situacao').value;
    listarDisciplinas(val);
}

function limparFiltro() {
    document.getElementById('filtro-situacao').value = '';
    listarDisciplinas();
}

/* ---------- cadastrar ---------- */
function cadastrarDisc() {
    var body = {
        nome:         document.getElementById('d-nome').value.trim(),
        professor:    document.getElementById('d-professor').value.trim(),
        cargaHoraria: parseInt(document.getElementById('d-carga').value, 10),
        idAluno:      parseInt(document.getElementById('d-idaluno').value, 10),
        nota:         parseFloat(document.getElementById('d-nota').value),
        situacao:     document.getElementById('d-situacao').value
    };

    if (!body.nome || !body.professor || !body.cargaHoraria || !body.idAluno || !body.situacao) {
        toast('Preencha todos os campos obrigatórios', 'error');
        return;
    }

    fetch(API_DISC, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.status === 201) {
                toast('Disciplina "' + data.nome + '" cadastrada! (ID: ' + data.id + ')', 'success');
                limparFormDisc();
                listarDisciplinas();
            } else {
                toast(data.erro || 'Erro ao cadastrar', 'error');
            }
        });
    })
    .catch(function() {
        toast('Erro de conexão', 'error');
    });
}

/* ---------- editar ---------- */
function preencherEdicaoDisc(id, nome, professor, carga, idAluno, nota, situacao) {
    document.getElementById('d-edit-id').value      = id;
    document.getElementById('d-edit-nome').value    = nome;
    document.getElementById('d-edit-prof').value    = professor;
    document.getElementById('d-edit-carga').value   = carga;
    document.getElementById('d-edit-idaluno').value = idAluno;
    document.getElementById('d-edit-nota').value    = nota;
    document.getElementById('d-edit-sit').value     = situacao;
    document.getElementById('card-editar-disc').style.display = 'block';
    document.getElementById('card-editar-disc').scrollIntoView({ behavior: 'smooth' });
}

function atualizarDisc() {
    var id   = document.getElementById('d-edit-id').value;
    var body = {
        nome:         document.getElementById('d-edit-nome').value.trim(),
        professor:    document.getElementById('d-edit-prof').value.trim(),
        cargaHoraria: parseInt(document.getElementById('d-edit-carga').value, 10),
        idAluno:      parseInt(document.getElementById('d-edit-idaluno').value, 10),
        nota:         parseFloat(document.getElementById('d-edit-nota').value),
        situacao:     document.getElementById('d-edit-sit').value
    };

    if (!body.nome || !body.professor || !body.cargaHoraria || !body.idAluno || !body.situacao) {
        toast('Preencha todos os campos obrigatórios', 'error');
        return;
    }

    fetch(API_DISC + '/' + id, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.ok) {
                toast('Disciplina atualizada com sucesso!', 'success');
                cancelarEdicaoDisc();
                listarDisciplinas();
            } else {
                toast(data.erro || 'Erro ao atualizar', 'error');
            }
        });
    })
    .catch(function() {
        toast('Erro de conexão', 'error');
    });
}

function cancelarEdicaoDisc() {
    document.getElementById('card-editar-disc').style.display = 'none';
}

/* ---------- deletar ---------- */
function deletarDisc(id) {
    if (!confirm('Deseja realmente excluir a disciplina ID ' + id + '?')) return;

    fetch(API_DISC + '/' + id, { method: 'DELETE' })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.ok) {
                toast(data.mensagem || 'Disciplina removida com sucesso', 'success');
                listarDisciplinas();
            } else {
                toast(data.erro || 'Erro ao excluir', 'error');
            }
        });
    })
    .catch(function() {
        toast('Erro de conexão', 'error');
    });
}

/* ---------- helpers de UI ---------- */
function limparFormDisc() {
    ['d-nome', 'd-professor', 'd-carga', 'd-idaluno', 'd-nota'].forEach(function(id) {
        document.getElementById(id).value = '';
    });
    document.getElementById('d-situacao').value = 'cursando';
}

function esc(str) {
    return String(str).replace(/'/g, "\\'");
}