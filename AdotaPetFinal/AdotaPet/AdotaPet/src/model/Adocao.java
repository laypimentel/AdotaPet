package model;


import java.time.LocalDate;


public class Adocao {
    private int idAdocao;
    private LocalDate data;
    private String status;
    private float pmAvaliacao;
    private Animal animal;
    private Pessoa pessoa;

    public Adocao() {
        setData(LocalDate.now());
        setStatus("Solicitada");
    }

    public Adocao(int idAdocao, LocalDate data, String status,
                  float pmAvaliacao, Animal animal, Pessoa pessoa) {
        setIdAdocao(idAdocao);
        setData(data);
        setStatus(status);
        setPmAvaliacao(pmAvaliacao);
        setAnimal(animal);
        setPessoa(pessoa);
    }

    public void solicitarAdocao(Animal animal, Pessoa pessoa) {
        if (animal == null || pessoa == null) {
            throw new IllegalArgumentException("Animal e pessoa são obrigatórios.");
        }
        if (!animal.consultarDisponibilidade()) {
            throw new IllegalStateException("Este animal não está disponível.");
        }
        setAnimal(animal);
        setPessoa(pessoa);
        setData(LocalDate.now());
        setStatus("Solicitada");
        animal.adicionarAdocao(this);
        pessoa.adicionarAdocao(this);
    }

    public void aprovarAdocao() {
        if (animal == null) throw new IllegalStateException("Adoção sem animal.");
        setStatus("Aprovada");
        animal.alterarStatus("Adotado");
    }

    public void recusarAdocao() {
        setStatus("Recusada");
    }

    public void cancelarAdocao() {
    	 setStatus("Cancelada");
        if (animal != null && "Adotado".equalsIgnoreCase(animal.getStatus())) {
            animal.alterarStatus("Disponível");
        }
    }

    public void finalizarAdocao() {
        if (!"Aprovada".equalsIgnoreCase(status)) {
            throw new IllegalStateException("A adoção precisa estar aprovada.");
        }
        setStatus("Finalizada");
        if (animal != null) animal.alterarStatus("Adotado");
    }

    public void registrarAvaliacao(float nota) {
        if (nota < 0 || nota > 5) {
            throw new IllegalArgumentException("A avaliação deve estar entre 0 e 5.");
        }
       setPmAvaliacao(nota);
    }

    public String consultarStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Adocao{idAdocao=" + idAdocao + ", data=" + data
                + ", status='" + status + "', pmAvaliacao=" + pmAvaliacao + "}";
    }

    public int getIdAdocao() { return idAdocao; }
    public void setIdAdocao(int idAdocao) { this.idAdocao = idAdocao; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public float getPmAvaliacao() { return pmAvaliacao; }
    public void setPmAvaliacao(float pmAvaliacao) { this.pmAvaliacao = pmAvaliacao; }
    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) { this.animal = animal; }
    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }
}
