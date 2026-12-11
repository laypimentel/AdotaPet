package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Unidade {
    private int idUnidade;
    private int totalAnimais;
    private int totalAdocao;
    private LocalDate dataCriacao;
    private List<Animal> animais;

    public Unidade() {
        setAnimais(new ArrayList<>());
        setDataCriacao(LocalDate.now());
    }

    public Unidade(int idUnidade, LocalDate dataCriacao) {
        this();
        setIdUnidade(idUnidade);
        setDataCriacao(dataCriacao);
    }

    public void cadastrarAnimal(Animal animal) {
        if (animal != null && !animais.contains(animal)) {
            animais.add(animal);
            animal.setOrigem(this);
            atualizarEstatisticas();
        }
    }

    public void editarAnimal(Animal animal) {
        if (animal == null || !animais.contains(animal)) {
            throw new IllegalArgumentException("Animal não pertence a esta unidade.");
        }
        // Os dados são alterados diretamente pelos métodos/setters do próprio animal.
    }

    public void removerAnimal(int id) {
        animais.removeIf(animal -> animal.getIdAnimal() == id);
        atualizarEstatisticas();
    }

    public List<Animal> consultarAnimais() {
        return new ArrayList<>(animais);
    }

    public List<Adocao> consultarAdocoes() {
        List<Adocao> resultado = new ArrayList<>();
        for (Animal animal : animais) {
            resultado.addAll(animal.getAdocoes());
        }
        return resultado;
    }

    public boolean aprovarAdocao(int id) {
        for (Adocao adocao : consultarAdocoes()) {
            if (adocao.getIdAdocao() == id) {
                adocao.aprovarAdocao();
                atualizarEstatisticas();
                return true;
            }
        }
        return false;
    }

    public void gerarRelatorio() {
        atualizarEstatisticas();
        System.out.println("Relatório da unidade " + idUnidade
                + ": animais=" + totalAnimais + ", adoções=" + totalAdocao);
    }

    public void atualizarEstatisticas() {
        totalAnimais = animais.size();
        totalAdocao = 0;
        for (Animal animal : animais) {
            for (Adocao adocao : animal.getAdocoes()) {
                if ("Finalizada".equalsIgnoreCase(adocao.getStatus())) {
                    totalAdocao++;
                }
            }
        }
    }

    public static Unidade cadastrar() {
        return new Unidade();
    }

    public static Unidade excluir(Unidade unidade) {
        return null;
    }

    @Override
    public String toString() {
        return "Unidade{idUnidade=" + idUnidade + ", totalAnimais="
                + totalAnimais + ", totalAdocao=" + totalAdocao
                + ", dataCriacao=" + dataCriacao + "}";
    }

    public int getIdUnidade() { return idUnidade; }
    public void setIdUnidade(int idUnidade) { this.idUnidade = idUnidade; }
    
    public int getTotalAnimais() { return totalAnimais; }
    public void setTotalAnimais(int totalAnimais) { this.totalAnimais = totalAnimais; }
    
    public int getTotalAdocao() { return totalAdocao; }
    public void setTotalAdocao(int totalAdocao) { this.totalAdocao = totalAdocao; }
    
    public LocalDate getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; }
    
    public List<Animal> getAnimais() { return animais; }
    public void setAnimais(List<Animal> animais) {
        this.animais = animais;
        for (Animal animal : animais) animal.setOrigem(this);
        atualizarEstatisticas();
    }
    
}
