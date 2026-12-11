package model;

public class Cao extends Animal{
	
	// porte pode ser enum
	
	private Porte porte;
	
	public Cao(int idAnimal, String nome, String descricao, String foto,
            String sexo, String raca, int idade, Porte porte) {
     super(idAnimal, nome, descricao, foto, sexo, raca, idade);

		setPorte(porte);
		
	}

	public Porte getPorte() {
		return porte;
	}

	public void setPorte(Porte porte) {
		this.porte = porte;
	}



	@Override
	public String toString() {
		return "Cao [porte=" + porte + "]";
	}
	
}
