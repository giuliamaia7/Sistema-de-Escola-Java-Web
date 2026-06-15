const API_ALUNOS = 'api/alunos';

/* ---------- helpers ---------- */
function badgeAtivo(ativo) {
    return ativo
        ? '<span class="badge badge-green">Ativo</span>'
        : '<span class="badge badge-gray">Inativo</span>';
}

/* ---------- listar ---------- */
function listarAlunos() {
    fetch(API_ALUNOS)
        .then(function(res) {
            return res.json();
        })
        .then(function(data) {
            renderTabelaAlunos(data);
        })
        .catch(function() {
            toast('Erro ao carregar alunos', 'error');
        });
}

function renderTabelaAlunos(lista) {
    var tbody = document.querySelector('#tabela-alunos tbody');
    if (!lista || lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty">Nenhum aluno cadastrado.</td></tr>';
        return;
    }
    tbody.innerHTML = lista.map(function(a) {
        return '<tr>' +
            '<td>' + a.id + '</td>' +
            '<td>' + a.nome + '</td>' +
            '<td>' + a.matricula + '</td>' +
            '<td>' + a.curso + '</td>' +
            '<td>' + badgeAtivo(a.ativo) + '</td>' +
            '<td>' +
                '<button class="btn btn-warning" onclick="preencherEdicaoAluno(' +
                    a.id + ',\'' + escapar(a.nome) + '\',' +
                    '\'' + escapar(a.matricula) + '\',' +
                    '\'' + escapar(a.curso) + '\',' +
                    a.ativo + ')">Editar</button> ' +
                '<button class="btn btn-danger" onclick="deletarAluno(' + a.id + ')">Excluir</button>' +
            '</td>' +
        '</tr>';
    }).join('');
}

/* ---------- cadastrar ---------- */
function cadastrarAluno() {
    var body = {
        nome:      document.getElementById('a-nome').value.trim(),
        matricula: document.getElementById('a-matricula').value.trim(),
        curso:     document.getElementById('a-curso').value.trim(),
        ativo:     document.getElementById('a-ativo').value === 'true'
    };

    if (!body.nome || !body.matricula || !body.curso) {
        toast('Preencha todos os campos obrigatórios', 'error');
        return;
    }

    fetch(API_ALUNOS, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.status === 201) {
                toast('Aluno "' + data.nome + '" cadastrado com sucesso! (ID: ' + data.id + ')', 'success');
                limparFormAluno();
                listarAlunos();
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
function preencherEdicaoAluno(id, nome, matricula, curso, ativo) {
    document.getElementById('a-edit-id').value        = id;
    document.getElementById('a-edit-nome').value      = nome;
    document.getElementById('a-edit-matricula').value = matricula;
    document.getElementById('a-edit-curso').value     = curso;
    document.getElementById('a-edit-ativo').value     = String(ativo);
    document.getElementById('card-editar-aluno').style.display = 'block';
    document.getElementById('card-editar-aluno').scrollIntoView({ behavior: 'smooth' });
}

function atualizarAluno() {
    var id   = document.getElementById('a-edit-id').value;
    var body = {
        nome:      document.getElementById('a-edit-nome').value.trim(),
        matricula: document.getElementById('a-edit-matricula').value.trim(),
        curso:     document.getElementById('a-edit-curso').value.trim(),
        ativo:     document.getElementById('a-edit-ativo').value === 'true'
    };

    if (!body.nome || !body.matricula || !body.curso) {
        toast('Preencha todos os campos obrigatórios', 'error');
        return;
    }

    fetch(API_ALUNOS + '/' + id, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.ok) {
                toast('Aluno atualizado com sucesso!', 'success');
                cancelarEdicaoAluno();
                listarAlunos();
            } else {
                toast(data.erro || 'Erro ao atualizar', 'error');
            }
        });
    })
    .catch(function() {
        toast('Erro de conexão', 'error');
    });
}

function cancelarEdicaoAluno() {
    document.getElementById('card-editar-aluno').style.display = 'none';
}

/* ---------- deletar ---------- */
function deletarAluno(id) {
    if (!confirm('Deseja realmente excluir o aluno ID ' + id + '?')) return;

    fetch(API_ALUNOS + '/' + id, { method: 'DELETE' })
    .then(function(res) {
        return res.json().then(function(data) {
            if (res.ok) {
                toast(data.mensagem || 'Aluno removido com sucesso', 'success');
                listarAlunos();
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
function limparFormAluno() {
    ['a-nome', 'a-matricula', 'a-curso'].forEach(function(id) {
        document.getElementById(id).value = '';
    });
    document.getElementById('a-ativo').value = 'true';
}

function escapar(str) {
    return String(str).replace(/'/g, "\\'");
}