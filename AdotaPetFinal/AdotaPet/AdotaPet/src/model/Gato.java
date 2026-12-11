package model;

public class Gato extends Animal {
	
	private Temperamento temperamento;
	
	public Gato(int idAnimal, String nome, String descricao, String foto,
            String sexo, String raca, int idade, Temperamento temperamentoFelino) {
    super(idAnimal, nome, descricao, foto, sexo, raca, idade);
    setTemperamento(temperamentoFelino);
}


	public Temperamento getTemperamento() {
		return temperamento;
	}
	public void setTemperamento(Temperamento temperamento) {
		this.temperamento = temperamento;
	}
	@Override
	public String toString() {
		return "Gato [temperamento=" + temperamento + "]";
	}
	
}
