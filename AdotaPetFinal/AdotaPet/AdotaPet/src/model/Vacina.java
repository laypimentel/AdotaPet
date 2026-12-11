package model;

/*import java.util.List;

public class Vacina {
	
	//tenho q guardar a data e a dose, nao sei onde é mas tenho crtz de que não é aqui
	
	
	private int idVacina;
	private String nome;
	private List<String> doencasPrevenidas;
	
	public Vacina(int idVacina, String nome, List<String> doencasPrevenidas) {
		setIdVacina(idVacina);
		setNome(nome);
		setDoencasPrevenidas(doencasPrevenidas);
	}
	
	
	public void atualizarVacina (int idVacina, String nome, List<String> doencasPrevenidas) {
		setIdVacina(idVacina);
		setNome(nome);
		setDoencasPrevenidas(doencasPrevenidas);
	}
	
	public Vacina consultarVacina() {
		return this;
	}
	
	public void excluirVacina() {
		this.idVacina = 0;
		this.nome = null;
		this.doencasPrevenidas = null;
	/* aqui deve-se adicionar um codigo pra excluir a vacina do banco de dados
	}
	
	
	public int getIdVacina() {
		return idVacina;
	}

	public void setIdVacina(int idVacina) {
		this.idVacina = idVacina;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<String> getDoencasPrevenidas() {
		return doencasPrevenidas;
	}

	public void setDoencasPrevenidas(List<String> doencasPrevenidas) {
		this.doencasPrevenidas = doencasPrevenidas;
	}

	@Override
	public String toString() {
		return "Vacina [idVacina=" + idVacina + ", nome=" + nome + ", doencasPrevenidas=" + doencasPrevenidas + "]";
	}
} */

import java.util.ArrayList;
import java.util.List;

public class Vacina {
    private int idVacina;
    private String nomeVacina;
    private String doencasPrevenidas;
    private List<AplicacaoVacina> aplicacoes;

    public Vacina() {
        this.aplicacoes = new ArrayList<>();
    }

    public Vacina(int idVacina, String nomeVacina, String doencasPrevenidas) {
        this();
        this.idVacina = idVacina;
        this.nomeVacina = nomeVacina;
        this.doencasPrevenidas = doencasPrevenidas;
    }

    public void cadastrarVacina() {
        // A inclusão em banco/lista de vacinas será feita pela camada de controle.
    }

    public void atualizarVacina() {
        // Os atributos podem ser atualizados pelos setters.
    }

    public Vacina consultarVacina() {
        return this;
    }

    public void excluirVacina() {
        // A exclusão persistente será feita pela camada de controle.
    }

    public void adicionarAplicacao(AplicacaoVacina aplicacao) {
        if (aplicacao != null && !aplicacoes.contains(aplicacao)) {
            aplicacoes.add(aplicacao);
            aplicacao.setVacina(this);
        }
    }

    @Override
    public String toString() {
        return "Vacina{idVacina=" + idVacina + ", nomeVacina='"
                + nomeVacina + "', doencasPrevenidas='" + doencasPrevenidas + "'}";
    }

    public int getIdVacina() { return idVacina; }
    public void setIdVacina(int idVacina) { this.idVacina = idVacina; }
    public String getNomeVacina() { return nomeVacina; }
    public void setNomeVacina(String nomeVacina) { this.nomeVacina = nomeVacina; }
    public String getDoencasPrevenidas() { return doencasPrevenidas; }
    public void setDoencasPrevenidas(String doencasPrevenidas) {
        this.doencasPrevenidas = doencasPrevenidas;
    }
    public List<AplicacaoVacina> getAplicacoes() { return aplicacoes; }
    public void setAplicacoes(List<AplicacaoVacina> aplicacoes) {
        this.aplicacoes = aplicacoes;
    }
}
