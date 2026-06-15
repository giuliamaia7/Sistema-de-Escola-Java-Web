# Sistema de Escola — Grupo 1

Sistema com API REST desenvolvida com **Java Servlet (Jakarta EE)** + **Gson**, rodando no **Apache Tomcat 10.x**.  
Os dados são mantidos em memória no escopo `application` (`ServletContext`).

---

## Estrutura do Projeto

```
Grupo1_SistemaEscola/
├── src/
│   └── main/
│       ├── java/br/edu/grupo/
│       │   ├── modelo/
│       │   │   ├── Aluno.java
│       │   │   └── Disciplina.java
│       │   └── servlet/
│       │       ├── AlunoServlet.java
│       │       └── DisciplinaServlet.java
│       └── webapp/
│           ├── index.html         
│           ├── css/global.css
│           ├── js/
│           │   ├── aluno.js
│           │   └── disciplina.js
│           └── WEB-INF/
│               ├── web.xml
│               └── lib/
│                   └── gson-2.10.1.jar
└── docs/
    ├── README.md     
    └── endpoints.md    
```

---

## Pré-requisitos

| Ferramenta | Versão recomendada |
|------------|-------------------|
| JDK        | 17 ou superior    |
| Apache Tomcat | 10.x (Jakarta EE 9+) |
| IDE        | Eclipse IDE for Enterprise Java (ou IntelliJ IDEA Ultimate) |

> **Atenção:** Tomcat **9.x** usa `javax.servlet`, enquanto o projeto usa `jakarta.servlet`.  
> Use obrigatoriamente **Tomcat 10.x** ou superior.

---

## Como Executar (Eclipse)

### 1. Importar o projeto
1. Abra o Eclipse → `File > Import > Existing Projects into Workspace`
2. Selecione a pasta raiz do projeto
3. Clique em **Finish**

### 2. Configurar o Tomcat
1. Vá em `Window > Preferences > Server > Runtime Environments`
2. Clique em **Add** → selecione **Apache Tomcat v10.x**
3. Aponte para o diretório de instalação do Tomcat → **Finish**

### 3. Adicionar o Tomcat ao projeto
1. Clique com botão direito no projeto → `Properties > Targeted Runtimes`
2. Marque o Tomcat 10.x configurado → **Apply and Close**

### 4. Configurar o Build Path (Gson)
1. Clique com botão direito no projeto → `Build Path > Configure Build Path`
2. Aba **Libraries** → `Add JARs...`
3. Navegue até `src/main/webapp/WEB-INF/lib/gson-2.10.1.jar` → **OK**

### 5. Executar
1. Clique com botão direito no projeto → `Run As > Run on Server`
2. Selecione o Tomcat 10.x configurado → **Finish**
3. O Eclipse abrirá o browser automaticamente em `http://localhost:8080/<nome-do-projeto>/`

---

## Acessando o Sistema

Após iniciar o servidor, acesse:

```
http://localhost:8080/<nome-do-projeto>/
```

O front-end exibirá duas abas:
- **Alunos** — Cadastro, listagem, edição e exclusão de alunos
- **Disciplinas** — Cadastro, listagem (com filtro por situação), edição e exclusão

---

## Base URL da API

```
http://localhost:8080/<nome-do-projeto>/api/
```

| Recurso      | URL base                    |
|--------------|-----------------------------|
| Alunos       | `/api/alunos`               |
| Disciplinas  | `/api/disciplinas`          |

---

## Testando com Postman / Insomnia

Importe as requisições abaixo ou consulte `endpoints.md` para a tabela completa.

**Exemplo — Criar aluno:**
```
POST http://localhost:8080/<projeto>/api/alunos
Content-Type: application/json

{
  "nome": "Ana Silva",
  "matricula": "2025001",
  "curso": "Engenharia de Software",
  "ativo": true
}
```

**Exemplo — Filtrar disciplinas por situação:**
```
GET http://localhost:8080/<projeto>/api/disciplinas?situacao=aprovado
```

---

## Dados Pré-Carregados (init)

### Alunos
| ID | Nome | Matrícula | Curso | Ativo |
|----|------|-----------|-------|-------|
| 1 | Giulia Maia | 2024001 | Ciência da Computação | ✅ |
| 2 | Natália Isabel | 2024002 | Engenharia de Software | ✅ |
| 3 | Yara Almeida | 2023050 | Sistemas de Informação | ❌ |

### Disciplinas
| ID | Nome | Professor | CH | ID Aluno | Nota | Situação |
|----|------|-----------|----|----------|------|----------|
| 1 | Prog. Orientada a Objetos | Prof. João Souza | 80h | 1 | 8.5 | aprovado |
| 2 | Banco de Dados | Prof. Maria Lima | 60h | 1 | 4.0 | reprovado |
| 3 | Estruturas de Dados | Prof. Carlos Rocha | 80h | 2 | 0.0 | cursando |

---

## 👥 Integrantes do Grupo

> Edite esta seção com os nomes reais do grupo.

- Giulia Maia
- Natália Isabel
- Yara Almeida

---

## Tecnologias Utilizadas

- **Java 17** — linguagem principal
- **Jakarta Servlet 5.0** — framework web (via Tomcat 10.x)
- **Gson 2.10.1** — serialização/desserialização JSON
- **Apache Tomcat 10.x** — servidor de aplicação
- **HTML5 / CSS3/ BOOTSTRAP / JavaScript (ES6+)** — front-end (Fetch API)