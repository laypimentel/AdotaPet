package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Animal {
    private int idAnimal;
    private String nome;
    private String descricao;
    private String foto;
    private String sexo;
    private String raca;
    private int idade;
    private String status;
    private Unidade origem;
    private List<AplicacaoVacina> aplicacoesVacina;
    private List<Adocao> adocoes;

    public Animal() {
        setAplicacoesVacina(new ArrayList<>());
        setAdocoes(new ArrayList<>());
        setStatus("Disponível");
    }

    public Animal(int idAnimal, String nome, String descricao, String foto,
                  String sexo, String raca, int idade) {
        this();
        setIdAnimal(idAnimal);
        setNome(nome);
        setDescricao( descricao);
        setFoto(foto);
        setSexo(sexo);
        setRaca(raca);
        setIdade(idade);
    }

    public void atualizarDados(String nome, String descricao, String sexo,
                               String raca, int idade) {
    	setNome(nome);
        setDescricao( descricao);
        setSexo(sexo);
        setRaca(raca);
        setIdade(idade);
    }

    public void alterarStatus(String status) {
        setStatus(status);
    }

    public boolean consultarDisponibilidade() {
        return "Disponível".equalsIgnoreCase(status);
    }

    public void atualizarFoto(String foto) {
        setFoto(foto);
    }

    public void adicionarAplicacaoVacina(AplicacaoVacina aplicacao) {
        if (aplicacao != null && !aplicacoesVacina.contains(aplicacao)) {
            aplicacoesVacina.add(aplicacao);
        }
    }

    public void adicionarAdocao(Adocao adocao) {
        if (adocao != null && !adocoes.contains(adocao)) {
            adocoes.add(adocao);
        }
    }

    @Override
    public String toString() {
        return "Animal{idAnimal=" + idAnimal + ", nome='" + nome
                + "', especie='" + getClass().getSimpleName()
                + "', status='" + status + "'}";
    }

    public int getIdAnimal() { return idAnimal; }
    public void setIdAnimal(int idAnimal) { this.idAnimal = idAnimal; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    
    public String getRaca() { return raca; }
    public void setRaca(String raca) { this.raca = raca; }
    
    public int getIdade() { return idade; }
    public void setIdade(int idade) { this.idade = idade; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Unidade getOrigem() { return origem; }
    public void setOrigem(Unidade origem) { this.origem = origem; }
    
    public List<AplicacaoVacina> getAplicacoesVacina() { return aplicacoesVacina; }
    public void setAplicacoesVacina(List<AplicacaoVacina> aplicacoesVacina) {
        this.aplicacoesVacina = aplicacoesVacina;
    }
    
    
    public List<Adocao> getAdocoes() { return adocoes; }
    public void setAdocoes(List<Adocao> adocoes) { this.adocoes = adocoes; }
}

