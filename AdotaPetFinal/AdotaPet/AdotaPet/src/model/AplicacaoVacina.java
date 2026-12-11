package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class AplicacaoVacina {
    private int idAplicacao;
    private LocalDate data;
    private String dose;
    private Animal animal;
    private Vacina vacina;

    public AplicacaoVacina() {
    }

    public AplicacaoVacina(LocalDate data, String dose, Animal animal, Vacina vacina) {
        this.data = data;
        this.dose = dose;
        setAnimal(animal);
        setVacina(vacina);
    }

    public void registrarAplicacao() {
        if (animal != null) animal.adicionarAplicacaoVacina(this);
        if (vacina != null && !vacina.getAplicacoes().contains(this)) {
            vacina.getAplicacoes().add(this);
        }
    }

    public void atualizarAplicacao() {
        // Atualização realizada pelos setters.
    }

    public AplicacaoVacina consultarAplicacao() {
        return this;
    }

    public void excluirAplicacao() {
        if (animal != null) animal.getAplicacoesVacina().remove(this);
        if (vacina != null) vacina.getAplicacoes().remove(this);
    }

    public List<AplicacaoVacina> consultarHistorico() {
        if (animal == null) return new ArrayList<>();
        return new ArrayList<>(animal.getAplicacoesVacina());
    }

    @Override
    public String toString() {
        return "AplicacaoVacina{data=" + data + ", dose='" + dose + "'}";
    }

    public int getIdAplicacao() { return idAplicacao; }
    public void setIdAplicacao(int idAplicacao) { this.idAplicacao = idAplicacao; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getDose() { return dose; }
    public void setDose(String dose) { this.dose = dose; }
    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) {
        this.animal = animal;
        if (animal != null) animal.adicionarAplicacaoVacina(this);
    }
    public Vacina getVacina() { return vacina; }
    public void setVacina(Vacina vacina) {
        this.vacina = vacina;
        if (vacina != null && !vacina.getAplicacoes().contains(this)) {
            vacina.getAplicacoes().add(this);
        }
    }
}
