package br.edu.grupo.modelo;

//essa classe representa uma Disciplina no sistema
//cada disciplina está ligada a um Aluno através do campo "idAluno".

public class Disciplina {

	//atributos
    private int id;
    private String nome;
    private String professor;
    private int cargaHoraria;
    private int idAluno;
    private double nota;
    private String situacao;

    // construtor vazio — obrigatório para o Gson funcionar
    public Disciplina() {
    }

    //construtor completo
    public Disciplina(int id, String nome, String professor, int cargaHoraria,
                      int idAluno, double nota, String situacao) {
        this.id = id;
        this.nome = nome;
        this.professor = professor;
        this.cargaHoraria = cargaHoraria;
        this.idAluno = idAluno;
        this.nota = nota;
        this.situacao = situacao;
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

    public String getProfessor() { 
    	return professor; 
    }
    
    public void setProfessor(String professor) {
    	this.professor = professor; 
    }

    public int getCargaHoraria() { 
    	return cargaHoraria; 
    }
    
    public void setCargaHoraria(int cargaHoraria) { this.cargaHoraria = cargaHoraria; }

    public int getIdAluno() { 
    	return idAluno;
    }
    
    public void setIdAluno(int idAluno) {
    	this.idAluno = idAluno; 
    }

    public double getNota() {
    	return nota;
    }
    
    public void setNota(double nota) {
    	this.nota = nota;
    }

    public String getSituacao() { 
    	return situacao; 
    }
    public void setSituacao(String situacao) { 
    	this.situacao = situacao; 
    }
}