package controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Animal;
import model.AplicacaoVacina;
import model.Vacina;
import model.dao.AplicacaoVacinaDAO;
import model.dao.VacinaDAO;

public class VacinaController {

	private static VacinaController instancia;
	private VacinaDAO vacinaDAO = new VacinaDAO();
	private AplicacaoVacinaDAO aplicacaoDAO = new AplicacaoVacinaDAO();
	private List<Vacina> vacinas;

	private VacinaController() {
		// os animais precisam estar carregados antes das aplicações
		AnimalController.getInstance();
		List<Animal> animais = UnidadeController.getInstance().getUnidade().consultarAnimais();
		try {
			vacinas = vacinaDAO.listar();
			aplicacaoDAO.listar(animais, vacinas); // já liga cada aplicação ao animal e à vacina
		} catch (SQLException e) {
			throw new IllegalStateException("Erro ao carregar as vacinas: " + e.getMessage(), e);
		}
	}

	public static VacinaController getInstance() {
		if (instancia == null) {
			instancia = new VacinaController();
		}
		return instancia;
	}

	public List<Vacina> listarVacinas() {
		return new ArrayList<>(vacinas);
	}

	public Vacina cadastrarVacina(String nome, String doencas) throws ControllerException {
		if (nome.trim().isEmpty() || doencas.trim().isEmpty()) {
			throw new ControllerException("Informe o nome e as doenças prevenidas.");
		}
		for (Vacina v : vacinas) {
			if (v.getNomeVacina().equalsIgnoreCase(nome.trim())) {
				throw new ControllerException("Esta vacina já está cadastrada.");
			}
		}
		Vacina vacina = new Vacina(0, nome.trim(), doencas.trim());
		try {
			vacinaDAO.inserir(vacina);
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		vacinas.add(vacina);
		return vacina;
	}

	public void aplicarVacina(Animal animal, Vacina vacina, LocalDate data, String dose) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		if (data.isAfter(LocalDate.now())) {
			throw new ControllerException("A data da aplicação não pode ser futura.");
		}
		if (dose.trim().isEmpty()) {
			throw new ControllerException("Informe a dose.");
		}
		// o construtor já liga a aplicação ao animal e à vacina
		AplicacaoVacina aplicacao = new AplicacaoVacina(data, dose.trim(), animal, vacina);
		try {
			aplicacaoDAO.inserir(aplicacao);
		} catch (SQLException e) {
			aplicacao.excluirAplicacao(); // desfaz a ligação em memória
			throw erroBanco(e);
		}
	}

	public List<AplicacaoVacina> listarAplicacoes(Animal animal) {
		List<AplicacaoVacina> resultado = new ArrayList<>(animal.getAplicacoesVacina());
		resultado.sort((a, b) -> b.getData().compareTo(a.getData()));
		return resultado;
	}

	public void removerAplicacao(AplicacaoVacina aplicacao) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		try {
			aplicacaoDAO.remover(aplicacao);
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		aplicacao.excluirAplicacao();
	}

	private ControllerException erroBanco(SQLException e) {
		return new ControllerException("Erro ao acessar o banco de dados: " + e.getMessage());
	}
}
