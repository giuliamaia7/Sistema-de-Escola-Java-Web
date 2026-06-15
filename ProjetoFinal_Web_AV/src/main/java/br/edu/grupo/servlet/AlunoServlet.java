package br.edu.grupo.servlet; 

import java.io.IOException;
import java.util.ArrayList; 
import java.util.List; 

import com.google.gson.Gson; // importa a biblioteca gson para converter json e objetos java
import jakarta.servlet.ServletException; 
import jakarta.servlet.annotation.WebServlet; 
import jakarta.servlet.http.HttpServlet; 
import jakarta.servlet.http.HttpServletRequest; 
import jakarta.servlet.http.HttpServletResponse;

import br.edu.grupo.modelo.Aluno; // importa a classe de modelo do aluno


@WebServlet("/api/alunos/*") 
public class AlunoServlet extends HttpServlet { 

    private static final long serialVersionUID = 1L; 
    
    // objeto Gson que vai ser usado em todos os métodos, para converter objetos Java em texto JSON e vice-versa
    private final Gson gson = new Gson(); // instancia o objeto gson para ser usado globalmente no servlet
    
    // nome da chave usada para identificar a lista no contexto da aplicação.
    private static final String CHAVE_CONTEXTO = "listaAlunos"; // define o nome da chave usada para guardar os dados no contexto

    // pré-popula os 3 alunos
    @Override 
    public void init() throws ServletException { 
        List<Aluno> lista = new ArrayList<>(); // cria uma lista temporaria em memoria para armazenar alunos
        lista.add(new Aluno(1, "Giulia Maia", "2024001", "Ciência da Computação", true)); 
        lista.add(new Aluno(2, "Natália Isabel", "2024002", "Engenharia de Software", true)); 
        lista.add(new Aluno(3, "Yara Almeida", "2023050", "Sistemas de Informação", false)); 
        
        getServletContext().setAttribute(CHAVE_CONTEXTO, lista); // grava a lista povoada dentro do escopo global da aplicacao
    } 


    @SuppressWarnings("unchecked") 
    private List<Aluno> obterLista() {
        return (List<Aluno>) getServletContext().getAttribute(CHAVE_CONTEXTO); // busca a lista no servletcontext e faz a conversao de tipo
    } 
    
    
    // método auxiliar unificado para configurar cabeçalhos e enviar respostas JSON
    private void responder(HttpServletResponse response, int status, Object dados) throws IOException { 
        response.setContentType("application/json"); // configura  formato json
        response.setCharacterEncoding("UTF-8"); //  para aceitar acentos 
        response.setStatus(status); // define o codigo de status http 


        // se for um Objeto ou uma Lista, o Gson converte automaticamente.
        if (dados instanceof String) { // verifica se ja sao uma string de texto 
            response.getWriter().print(dados); // escreve o texto diretamente no corpo da resposta http
        } else { 
            response.getWriter().print(gson.toJson(dados)); // converte o objeto java em uma string json usando o gson e escreve na resposta
        }
        response.getWriter().flush(); //  limpa o fluxo e garante a entrega imediata dos dados
    } 
       

    // método auxiliar para validar campos obrigatórios
    private String validarAluno(Aluno aluno) {
        if (aluno == null) return "Dados inválidos"; 
        if (aluno.getNome() == null || aluno.getNome().trim().isEmpty()) return "O campo nome é obrigatório"; 
        if (aluno.getMatricula() == null || aluno.getMatricula().trim().isEmpty()) return "O campo matricula é obrigatório"; 
        if (aluno.getCurso() == null || aluno.getCurso().trim().isEmpty()) return "O campo curso é obrigatório"; 
        return null; 
    } 
    

    // metodo auxiliar privado para descobrir se existe um id numerico no fim da url
    private int extrairId(HttpServletRequest request) {
        String path = request.getPathInfo(); // captura todo o caminho de texto localizado apos a rota base cadastrada
        if (path == null || path.equals("/")) { 
        	return -1; 
        }
        try { 
            return Integer.parseInt(path.substring(1)); // ignora a primeira barra, pega o texto restante e converte para numero inteiro
        } catch (NumberFormatException e) { // captura o erro caso o texto enviado apos a barra nao seja um numero valido
            return -1; 
        } 
    } 
    

    // GET 
    @Override 
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = extrairId(request); // tenta buscar o id numerico passado na url da requisicao http
        List<Aluno> lista = obterLista(); // recupera a lista atualizada de alunos guardada na memoria do servidor

        // se não passou ID, retorna a lista completa 
        if (id == -1) { 
            responder(response, HttpServletResponse.SC_OK, lista); // responde enviando a lista completa com todos os alunos salvos com status 200 
            return; 
        } 
        
        //busca o aluno específico
        Aluno encontrado = null; 
        for (Aluno a : lista) { // percorre toda a lista de alunos registrados na memoria do servidor
            if (a.getId() == id) { // se o id bater com o procurado guarda na variavel e para o laco de repeticao
                encontrado = a; // armazena 
                break;
            }
        }
        
        // se achou manda o aluno
        if (encontrado == null) { // verifica se a busca terminou sem encontrar nenhum registro com o id informado
            responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Aluno não encontrado\"}"); // mensagem de erro padrao status 404
        } else { 
            responder(response, HttpServletResponse.SC_OK, encontrado); // devolve o objeto encontrado com status 200 
        }
    } 
    

    // POST
    @Override 
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 
    	// converte o corpo JSON da requisição direto para o objeto Aluno
        Aluno novo = gson.fromJson(request.getReader(), Aluno.class); 

        //validacao
        String erroValidacao = validarAluno(novo); 
        if (erroValidacao != null) { 
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"" + erroValidacao + "\"}"); // responde erro com status 400
            return;
        }

        List<Aluno> lista = obterLista(); 
        int maiorId = 0; // variavel contadora para rastrear o maior id cadastrado 
        for (Aluno a : lista) { 
            if (a.getId() > maiorId) { // id do elemento atual > maior id conhecido
                maiorId = a.getId(); // atualiza o valor da variavel rastreadora com o novo id maximo encontrado
            }
        } 
        novo.setId(maiorId + 1); // define o id do novo registro aplicando o auto-incremento de somar um ao maior id encontrado
        
        lista.add(novo); // insere de fato o objeto do novo aluno validado na lista geral do servidor

        responder(response, HttpServletResponse.SC_CREATED, novo); // devolve o novo aluno com seu id gerado e status 201 created
    } 

    
    //PUT
    @Override 
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	int id = extrairId(request); // invoca a extracao para pegar o numero do id passado na rota
        if (id == -1) { // checa se a url nao informou nenhum id valido para a atualizacao do registro
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Informe o ID na URL. Ex: /api/alunos/1\"}"); // erro com status 400 bad request
            return; 
        } 

        List<Aluno> lista = obterLista(); // pega a referencia da lista persistida no servidor
        int index = -1; // declara uma variavel para guardar o indice correspondente da posicao do item na lista
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) { // compara o id de cada item do loop com o id que foi extraido da url
            	index = i; // localiza o indice da posicao do item correspondente dentro da arraylist
            	break; 
            } 
        
        } 

        if (index == -1) { // verifica se a busca encerrou sem achar nenhuma posicao valida com aquele id recebido
            responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Aluno não encontrado\"}"); // devolve o json avisando que nao achou o registro com status 404 not found
            return;
        } 
        
        // novos dados enviados do front-end
        Aluno updated = gson.fromJson(request.getReader(), Aluno.class); // decodifica o json enviado no corpo do put em uma instancia da classe aluno 
        Aluno atualizado = updated; // repassa a referencia mantendo a consistencia do nome de variavel
        
        // validacao
        String erroValidacao = validarAluno(atualizado); // invoca o metodo de validacao de campos para conferir o novo json modificado
        if (erroValidacao != null) { // testa se a validacao encontrou falhas 
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"" + erroValidacao + "\"}"); // impede a atualizacao devolvendo o erro com status 400 bad request
            return;
        }

        atualizado.setId(id); // garante que o ID original permaneça o mesmo 
        lista.set(index, atualizado); // substitui o antigo pelo atualizado na lista 

        responder(response, HttpServletResponse.SC_OK, atualizado); // envia os dados consolidados com status de sucesso 200 
    } 

    
    // DELETE 
    @Override 
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 
    	int id = extrairId(request); // realiza o isolamento e leitura do id passado no final da string da url
        if (id == -1) { // testa se nao foi enviado nenhum numero de id legivel para a operacao de delecao
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Informe o ID na URL. Ex: /api/alunos/1\"}"); // recusa informando a ausencia do id com status 400
            return;
        } 

        // remove da lista se o ID bater usando expressão lambda
        boolean removido = obterLista().removeIf(a -> a.getId() == id); 
        
        if (removido) { // verifica se a flag boleana retornou verdadeira indicando exclusao executada com sucesso
            responder(response, HttpServletResponse.SC_OK, "{\"mensagem\": \"Registro removido com sucesso\", \"id\": " + id + "}"); // responde com a string do json exigido no trabalho e status 200 
        } else { // caso a flag boleana do removeif tenha retornado falso por nao encontrar correspondencias com o id procurado
            responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Aluno não encontrado\"}"); // responde com o aviso especifico do objeto nao localizado com status 404 not found
        } 
    } 
} 
