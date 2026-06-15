# API - Sistema de Escola

**Base URL:** `http://localhost:8080/<nome-do-projeto>/api`
**Content-Type:** `application/json`

---

# Alunos

Endpoint base: `/api/alunos`

## Estrutura do Aluno

```json
{
  "id": 1,
  "nome": "Giulia Maia",
  "matricula": "2024001",
  "curso": "Ciência da Computação",
  "ativo": true
}
```

| Campo     | Tipo    | Obrigatório | Descrição           |
| --------- | ------- | ----------- | ------------------- |
| nome      | string  | Sim           | Nome completo       |
| matricula | string  | Sim           | Número de matrícula |
| curso     | string  | Sim           | Nome do curso       |
| ativo     | boolean | Sim           | Status do aluno     |

## Endpoints

| Método | Endpoint           | Descrição                   |
| ------ | ------------------ | --------------------------- |
| GET    | `/api/alunos`      | Lista todos os alunos       |
| GET    | `/api/alunos/{id}` | Busca um aluno por ID       |
| POST   | `/api/alunos`      | Cadastra um novo aluno      |
| PUT    | `/api/alunos/{id}` | Atualiza um aluno existente |
| DELETE | `/api/alunos/{id}` | Remove um aluno             |

### Cadastrar ou Atualizar Aluno

```json
{
  "nome": "Ana Silva",
  "matricula": "2025001",
  "curso": "Engenharia de Software",
  "ativo": true
}
```

### Respostas Possíveis

| Status          | Descrição                                |
| --------------- | ---------------------------------------- |
| 200 OK          | Operação realizada com sucesso           |
| 201 Created     | Registro criado com sucesso              |
| 400 Bad Request | Dados obrigatórios inválidos ou ausentes |
| 404 Not Found   | Aluno não encontrado                     |

Exemplo de erro:

```json
{
  "erro": "Aluno não encontrado"
}
```

---

# Disciplinas

Endpoint base: `/api/disciplinas`

## Estrutura da Disciplina

```json
{
  "id": 1,
  "nome": "Programação Orientada a Objetos",
  "professor": "Prof. João Souza",
  "cargaHoraria": 80,
  "idAluno": 1,
  "nota": 8.5,
  "situacao": "aprovado"
}
```

| Campo        | Tipo   | Obrigatório | Descrição                       |
| ------------ | ------ | ----------- | ------------------------------- |
| nome         | string | Sim           | Nome da disciplina              |
| professor    | string | Sim           | Nome do professor               |
| cargaHoraria | int    | Sim           | Carga horária em horas          |
| idAluno      | int    | Sim           | ID do aluno vinculado           |
| nota         | float  | Não           | Nota de 0 a 10                  |
| situacao     | string | Sim           | aprovado, reprovado ou cursando |

## Endpoints

| Método | Endpoint                               | Descrição                         |
| ------ | -------------------------------------- | --------------------------------- |
| GET    | `/api/disciplinas`                     | Lista todas as disciplinas        |
| GET    | `/api/disciplinas?situacao={situacao}` | Filtra disciplinas por situação   |
| GET    | `/api/disciplinas/{id}`                | Busca uma disciplina por ID       |
| POST   | `/api/disciplinas`                     | Cadastra uma nova disciplina      |
| PUT    | `/api/disciplinas/{id}`                | Atualiza uma disciplina existente |
| DELETE | `/api/disciplinas/{id}`                | Remove uma disciplina             |

### Filtro por Situação

Valores aceitos:

* `aprovado`
* `reprovado`
* `cursando`

Exemplo:

```http
GET /api/disciplinas?situacao=aprovado
```

### Cadastrar ou Atualizar Disciplina

```json
{
  "nome": "Redes de Computadores",
  "professor": "Prof. Ana Lima",
  "cargaHoraria": 60,
  "idAluno": 2,
  "nota": 7.0,
  "situacao": "cursando"
}
```

### Respostas Possíveis

| Status          | Descrição                                |
| --------------- | ---------------------------------------- |
| 200 OK          | Operação realizada com sucesso           |
| 201 Created     | Registro criado com sucesso              |
| 400 Bad Request | Dados obrigatórios inválidos ou ausentes |
| 404 Not Found   | Disciplina não encontrada                |

Exemplo de erro:

```json
{
  "erro": "Disciplina não encontrada"
}
```

---

# Resumo Geral

| Método | Endpoint                               |
| ------ | -------------------------------------- |
| GET    | `/api/alunos`                          |
| GET    | `/api/alunos/{id}`                     |
| POST   | `/api/alunos`                          |
| PUT    | `/api/alunos/{id}`                     |
| DELETE | `/api/alunos/{id}`                     |
| GET    | `/api/disciplinas`                     |
| GET    | `/api/disciplinas?situacao={situacao}` |
| GET    | `/api/disciplinas/{id}`                |
| POST   | `/api/disciplinas`                     |
| PUT    | `/api/disciplinas/{id}`                |
| DELETE | `/api/disciplinas/{id}`                |

```
```
