package br.edu.grupo.servlet; 

import br.edu.grupo.modelo.Disciplina; 
import com.google.gson.Gson; // importa a biblioteca gson para converter json e objetos java
import jakarta.servlet.ServletException; 
import jakarta.servlet.annotation.WebServlet; 
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest; 
import jakarta.servlet.http.HttpServletResponse; 

import java.io.IOException; 
import java.util.ArrayList; 
import java.util.List; 

@WebServlet("/api/disciplinas/*") 
public class DisciplinaServlet extends HttpServlet { 

    private static final long serialVersionUID = 1L; 
    private final Gson gson = new Gson(); // instancia o objeto gson para ser usado globalmente no servlet
    private static final String CHAVE = "listaDisciplinas"; 

    // popula a lista com 3 disciplinas de exemplo
    @Override 
    public void init() throws ServletException { 
        List<Disciplina> lista = new ArrayList<>(); 
        lista.add(new Disciplina(1, "Programação Orientada a Objetos", "Prof. João Souza",  80, 1, 8.5, "aprovado")); 
        lista.add(new Disciplina(2, "Banco de Dados", "Prof. Maria Lima", 60, 1, 4.0, "reprovado")); 
        lista.add(new Disciplina(3, "Estruturas de Dados", "Prof. Carlos Rocha",  80, 2, 0.0, "cursando")); 
        getServletContext().setAttribute(CHAVE, lista); // grava a lista povoada dentro do escopo global da aplicacao
    } 

    @SuppressWarnings("unchecked") 
    private List<Disciplina> pegarListaDaMemoria() {
        return (List<Disciplina>) getServletContext().getAttribute(CHAVE); // busca a lista no servletcontext e faz a conversao de tipo
    } 

    private void responder(HttpServletResponse response, int statusHttp, Object dados) throws IOException { 
    	response.setContentType("application/json"); // configura um formato json
        response.setCharacterEncoding("UTF-8"); // configura para aceitar acentos 
        response.setStatus(statusHttp); // define o codigo de status http
        if (dados instanceof String) { // verifica se os dados enviados ja sao uma string de texto puro
            response.getWriter().print(dados); // escreve o texto diretamente no corpo da resposta http
        } else { 
            response.getWriter().print(gson.toJson(dados)); // converte o objeto java em uma string json usando o gson e escreve na resposta
        } 
        response.getWriter().flush(); // limpa o fluxo e garante a entrega imediata dos dados escritos para o cliente
    } 
        

    private int extrairId(HttpServletRequest request) { // metodo auxiliar privado para descobrir se existe um id numerico no fim da url
        String pathInfo = request.getPathInfo(); // captura todo o caminho de texto localizado apos a rota base cadastrada
        if (pathInfo == null || pathInfo.equals("/")) {
        	return -1; 
        } 
        try { 
            return Integer.parseInt(pathInfo.substring(1)); // ignora a primeira barra, pega o texto restante e converte para numero inteiro
        } catch (NumberFormatException e) { // captura o erro caso o texto enviado apos a barra nao seja um numero valido
            return -1; 
        }
    } 

    private boolean situacaoValida(String situacao) { // metodo auxiliar privado para validar as strings aceitas na regra de negocio
        return "cursando".equalsIgnoreCase(situacao) 
            || "aprovado".equalsIgnoreCase(situacao) 
            || "reprovado".equalsIgnoreCase(situacao);
    } 

    
    
    // GET 
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id =  extrairId(request); // tenta buscar o id numerico passado na url da requisicao http
        List<Disciplina> lista = pegarListaDaMemoria(); // recupera a lista atualizada de disciplinas guardada na memoria do servidor

        // se não foi passado um ID numérico na URL (/api/disciplinas), testamos se há filtros query parameters
        if (id == -1) { 
        	// pega o parâmetro ?situacao= da URL
            String filtroSituacao = request.getParameter("situacao"); // lê o valor contido na variavel de parametro de busca

            // filtra a lista antes de responder
            if (filtroSituacao != null && !filtroSituacao.trim().isEmpty()) { // verifica se o parametro de busca foi realmente enviado preenchido
                List<Disciplina> listaFiltrada = new ArrayList<>(); 
                for (Disciplina d : lista) {
                    // ignora maiúsculas/minúsculas ao comparar a situação
                    if (d.getSituacao().equalsIgnoreCase(filtroSituacao)) { // testa se a situacao da disciplina bate com a string enviada no filtro
                        listaFiltrada.add(d); 
                    } 
                } 
                responder(response, HttpServletResponse.SC_OK, listaFiltrada); // responde com status 200 
                return; 
            } 

            // se não tem ID nem filtro na URL, exibe todas as disciplinas
            responder(response, HttpServletResponse.SC_OK, lista); // responde enviando a lista completa com todas as disciplinas salvas com status 200 ok
            return; 
        } 

        // buscar por ID específico 
        Disciplina encontrada = null; 
        for (Disciplina d : lista) { // percorre toda a lista de disciplinas registradas na memoria do servidor
            if (d.getId() == id) { encontrada = d; 
            break;
            } 
        }

        if (encontrada != null) { // verifica se encontrou com sucesso o objeto procurado na busca
            responder(response, HttpServletResponse.SC_OK, encontrada); // devolve o objeto encontrado com status 200 ok
        } else { 
            responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Registro não encontrado\"}"); // envia a mensagem de erro com status 404
        } 
    } 
    

    // POST 
    @Override 
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 

    	Disciplina nova = gson.fromJson(request.getReader(), Disciplina.class); // converte o corpo json recebido da requisicao em um objeto java da classe disciplina

        // validações
    	//todos responde com erro e status 400 bad request se der errado
        //nome
        if (nova == null || nova.getNome() == null || nova.getNome().trim().isEmpty()) { // verifica se o objeto veio nulo ou com o campo nome em branco
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo nome é obrigatório\"}"); 
            return; 
        } 
        
        //professor
        if (nova.getProfessor() == null || nova.getProfessor().trim().isEmpty()) { // verifica se o campo de professor veio nulo ou sem conteudo digitado
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo professor é obrigatório\"}"); 
            return; 
        } 

        //carga horaria
        if (nova.getCargaHoraria() <= 0) { // verifica se o valor numerico informado para a carga horaria e menor ou igual a zero
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo cargaHoraria deve ser maior que zero\"}"); 
            return;
        } 

        //id aluno
        if (nova.getIdAluno() <= 0) { // verifica se o vinculo de id do aluno informado e invalido ou menor/igual a zero
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo idAluno é obrigatório\"}"); 
            return; 
        } 

        // valida se a situação é um dos três valores permitidos
        if (nova.getSituacao() == null || !situacaoValida(nova.getSituacao())) { // testa se a situacao e nula ou se falhou na checagem dos tres termos aceitos
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Situação inválida. Use: cursando, aprovado ou reprovado\"}");
            return; 
        } 

        //logica do id
        List<Disciplina> lista = pegarListaDaMemoria(); // carrega a lista atual de disciplinas salva na aplicacao
        int maiorId = 0;
        for (Disciplina d : lista) { // itera por todos os elementos persistidos na lista em memoria
            if (d.getId() > maiorId) maiorId = d.getId(); // se encontrar um id maior atualiza o valor da variavel rastreadora
        }
        nova.setId(maiorId + 1); // define o id do novo registro aplicando o auto-incremento de somar um ao maior id encontrado
        
        lista.add(nova); 

        responder(response, HttpServletResponse.SC_CREATED, nova); // devolve a nova disciplina com seu id gerado e status 201 created
    }

    
    
    // PUT
    @Override 
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        // extrai o ID da URL usando o método auxiliar
        int id = extrairId(request); // ou extrairId(request), use o nome que está no seu arquivo 
        
        // se não passou o ID na URL, barra a requisição na hora com o erro 404
        if (id == -1) { 
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Informe o ID na URL. Ex: /api/disciplinas/1\"}"); 
            return; 
        } 

        // busca a lista na memória e descobre a posição do registro pelo ID
        List<Disciplina> lista = pegarListaDaMemoria(); 
        int posicao = -1; // var para guardar o indice correspondente da posicao do item na lista
        for (int i = 0; i < lista.size(); i++) { 
            if (lista.get(i).getId() == id) { // compara o id de cada item do loop com o id que foi extraido da url
                posicao = i;
                break; 
            } 
        } 

        // se varreu a lista inteira e não achou a posição, retorna 404 Not Found
        if (posicao == -1) { 
            responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Disciplina não encontrada\"}"); 
            return; 
        } 

        // converte o JSON vindo do front-end diretamente para o objeto Disciplina
        Disciplina atualizada = gson.fromJson(request.getReader(), Disciplina.class); // decodifica o payload json enviado no corpo do put em uma instancia da classe disciplina

        // validações
        //todos responde informando que o campo e obrigatorio com status 400 se der erro
        //nome
        if (atualizada == null || atualizada.getNome() == null || atualizada.getNome().trim().isEmpty()) { // valida se o objeto ou campo nome estao incorretos ou em branco
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo nome é obrigatório\"}"); 
            return;
        }

        //professor
        if (atualizada.getProfessor() == null || atualizada.getProfessor().trim().isEmpty()) { // valida se o texto do professor esta ausente ou em branco na edicao
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo professor é obrigatório\"}");  
            return; 
        }
        
        //carga hoaria
        if (atualizada.getCargaHoraria() <= 0) { // verifica se o novo valor de carga horaria submetido e invalido ou menor que um
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo cargaHoraria deve ser maior que zero\"}");
            return; 
        }
        
        //id aluno
        if (atualizada.getIdAluno() <= 0) { // checa se a associacao de id do aluno enviado e inadequada ou vazia
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"O campo idAluno é obrigatório\"}");
            return;
        }
        
        // valida se o campo texto da situação é exatamente um dos três permitidos
        if (atualizada.getSituacao() == null || !situacaoValida(atualizada.getSituacao())) { // valida se o novo status e valido conforme os padroes pre-definidos
            responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Situação inválida. Use: cursando, aprovado ou reprovado\"}"); 
            return;
        }

        //salva as alterações
        atualizada.setId(id);// garante que o ID não mude na atualização 
        lista.set(posicao, atualizada); // substitui o objeto antigo pelo novo na lista

        // retorna o objeto atualizado com Status 200 OK em apenas uma linha
        responder(response, HttpServletResponse.SC_OK, atualizada); 
    }
    

	 // DELETE 
	@Override
	 protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	     // captura o ID vindo na URL
	     int id = extrairId(request); // ou extrairId(request), use o nome do seu método auxiliar // realiza o isolamento e leitura do id passado no final da string da url
	     
	     // Se não passou o ID, barra na hora com erro 400 Bad Request
	     if (id == -1) { 
	         responder(response, HttpServletResponse.SC_BAD_REQUEST, "{\"erro\": \"Informe o ID na URL. Ex: /api/disciplinas/1\"}"); 
	         return; 
	     } 
	
	     // varre a lista e remove o objeto se o ID bater. Retorna 'true' se encontrou e apagou.
	     boolean removido = pegarListaDaMemoria().removeIf(d -> d.getId() == id);  // executa a expressao lambda removendo qualquer item cujo id coincida e salva o resultado boleano
	
	     // envia a resposta baseada no sucesso da remoção
	     if (removido) { 
	         // retorna Status 200 OK com o JSON de sucesso
	         responder(response, HttpServletResponse.SC_OK, "{\"mensagem\": \"Registro removido com sucesso\", \"id\": " + id + "}");
	     } else { 
	         // se o ID não existia na lista, retorna 404 Not Found
	         responder(response, HttpServletResponse.SC_NOT_FOUND, "{\"erro\": \"Disciplina não encontrada\"}"); 
	     } 
 } 
} 
