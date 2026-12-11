package model;

import java.util.ArrayList;
import java.util.List;


public class Pessoa {
	private String cpf;
	private String email;
	private String telefone;
	private String senha; 
	private String nome;
	private QuantEstrelas quant_estrelas;
	private List<Adocao> adocoes;

	
	public enum QuantEstrelas{
		PESSIMO,
		RUIM,
		REGULAR,
		BOM,
		OTIMO
	}
	public Pessoa(String cpf, String email, String telefone, String senha, String nome, QuantEstrelas quant_estrelas) {
		setCpf(cpf);
		setEmail(email);
		setTelefone(telefone);
		setSenha(senha);
		setNome(nome);
		setQuant_estrelas(quant_estrelas);
		setAdocoes(new ArrayList<>());
	}
	
	
	public void cadastrar() {
        // Cadastro persistente será realizado pela camada de controle.
    }

    public boolean fazerLogin(String email, String senha) {
        return this.email != null && this.senha != null
                && this.email.equals(email) && this.senha.equals(senha);
    }

   public void atualizarCadastro() {
        // Os dados podem ser atualizados pelos setters.
    }

    public void cadastrarAnimal(Animal animal) {
        throw new UnsupportedOperationException(
                "Cadastre o animal por meio de uma Unidade.");
    }

    public void editarAnimal(Animal animal) {
        if (animal == null) throw new IllegalArgumentException("Animal inválido.");
        animal.atualizarDados(animal.getNome(), animal.getDescricao(),
                animal.getSexo(), animal.getRaca(), animal.getIdade());
    }

    public void excluirAnimal(int id) {
        // A remoção deve ser solicitada à Unidade de origem do animal.
    }

    public List<Animal> consultarAnimais(Unidade unidade) {
        return unidade == null ? new ArrayList<>() : unidade.consultarAnimais();
    }

    public void solicitarAdocao(Animal animal) {
        if (animal == null || !animal.consultarDisponibilidade()) {
            throw new IllegalArgumentException("Animal indisponível para adoção.");
        }
        Adocao adocao = new Adocao();
        adocao.solicitarAdocao(animal, this);
    }

    public List<Adocao> consultarAdocoes() {
        return new ArrayList<>(adocoes);
    }

    public void adicionarAdocao(Adocao adocao) {
        if (adocao != null && !adocoes.contains(adocao)) {
            adocoes.add(adocao);
        }
    }

    
    
	// getters e setters
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getTelefone() {
		return telefone;
	}
	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public QuantEstrelas getQuant_estrelas() {
		return quant_estrelas;
	}
	public void setQuant_estrelas(QuantEstrelas quant_estrelas) {
		this.quant_estrelas = quant_estrelas;
	}
	
	public List<Adocao> getAdocoes() {
		return adocoes;
	}


	public void setAdocoes(List<Adocao> adocoes) {
		this.adocoes = adocoes;
	}


	@Override
	public String toString() {
		return "Pessoa [cpf=" + cpf + ", email=" + email + ", telefone=" + telefone + ", senha=" + senha + ", nome="
				+ nome + ", quant_estrelas=" + quant_estrelas + "]";
	}
	
}
