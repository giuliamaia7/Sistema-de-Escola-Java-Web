package br.edu.grupo.modelo;

//essa classe representa um Aluno no sistema.

public class Aluno {

	//atributos
    private int id;
    private String nome;
    private String matricula;
    private String curso;
    private boolean ativo;

    // construtor vazio
    // O Gson (biblioteca que converte JSON <-> Java) precisa deste construtor, para conseguir criar um objeto Aluno na hora de ler um JSON recebido.
    // sem ele, o Gson não consegue funcionar.
    public Aluno() {
    }

    //construtor completo
    public Aluno(int id, String nome, String matricula, String curso, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.matricula = matricula;
        this.curso = curso;
        this.ativo = ativo;
    }
    
//gets e sets
    public int getId() {
    	return id; 
    }
    
    public void setId(int id) { 
    	this.id = id; 
	}

    public String getNome() { 
    	return nome; 
	}
    
    public void setNome(String nome) { 
    	this.nome = nome; 
	}

    public String getMatricula() { 
    	return matricula; 
	}
    
    public void setMatricula(String matricula) { 
    	this.matricula = matricula; 
	}

    public String getCurso() {
    	return curso; 
	}
    
    public void setCurso(String curso) {
    	this.curso = curso;
	}

    public boolean isAtivo() {
    	return ativo; 
	}
    
    public void setAtivo(boolean ativo) {
    	this.ativo = ativo; 
	}
}
