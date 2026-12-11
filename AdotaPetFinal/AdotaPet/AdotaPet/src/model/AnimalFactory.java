package model;

public class AnimalFactory {
	
	public Cao animalFactory(int idAnimal, String nome, String descricao, String foto,
            String sexo, String raca, int idade, Porte porte) throws StatusDoNotExistsException {
		Cao cao = new Cao( idAnimal,  nome, descricao, foto, sexo,raca, idade, porte);
		return cao;
	}
	public Gato animalFactory(int idAnimal, String nome, String descricao, String foto,
            String sexo, String raca, int idade, Temperamento temperamentoFelino) throws StatusDoNotExistsException {
		Gato gato = new Gato(idAnimal,  nome, descricao, foto, sexo,raca, idade, temperamentoFelino);
		return gato;
	}
}
