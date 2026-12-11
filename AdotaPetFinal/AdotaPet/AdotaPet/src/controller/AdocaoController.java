package controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Adocao;
import model.Animal;
import model.Pessoa;
import model.Unidade;
import model.dao.AdocaoDAO;
import model.dao.AnimalDAO;

public class AdocaoController {

	private static AdocaoController instancia;
	private AdocaoDAO adocaoDAO = new AdocaoDAO();
	private AnimalDAO animalDAO = new AnimalDAO();
	private Unidade unidade;
	private PessoaController pessoaController;

	private AdocaoController() {
		unidade = UnidadeController.getInstance().getUnidade();
		pessoaController = PessoaController.getInstance();
		AnimalController.getInstance(); // garante que os animais já foram carregados
		try {
			// já liga cada adoção ao animal e à pessoa
			adocaoDAO.listar(unidade.consultarAnimais(), pessoaController.listarPessoas());
		} catch (SQLException e) {
			throw new IllegalStateException("Erro ao carregar as adoções: " + e.getMessage(), e);
		}
	}

	public static AdocaoController getInstance() {
		if (instancia == null) {
			instancia = new AdocaoController();
		}
		return instancia;
	}

	public void solicitarAdocao(Animal animal) throws ControllerException {
		pessoaController.verificarLogin();
		Pessoa logado = pessoaController.getLogado();
		if (!animal.consultarDisponibilidade()) {
			throw new ControllerException("Este animal não está disponível para adoção.");
		}
		for (Adocao a : animal.getAdocoes()) {
			boolean emAndamento = a.getStatus().equals("Solicitada") || a.getStatus().equals("Aprovada");
			if (a.getPessoa() == logado && emAndamento) {
				throw new ControllerException("Você já solicitou a adoção deste animal.");
			}
		}
		logado.solicitarAdocao(animal);
		List<Adocao> adocoes = logado.consultarAdocoes();
		Adocao nova = adocoes.get(adocoes.size() - 1);
		try {
			adocaoDAO.inserir(nova); // o banco devolve o id da adoção
		} catch (SQLException e) {
			animal.getAdocoes().remove(nova); // desfaz a ligação em memória
			logado.getAdocoes().remove(nova);
			throw erroBanco(e);
		}
	}

	public List<Adocao> listarAdocoes(boolean apenasMinhas) {
		List<Adocao> resultado = new ArrayList<>();
		for (Adocao a : unidade.consultarAdocoes()) {
			if (!apenasMinhas || a.getPessoa() == pessoaController.getLogado()) {
				resultado.add(a);
			}
		}
		resultado.sort((a, b) -> a.getIdAdocao() - b.getIdAdocao());
		return resultado;
	}

	public void aprovarAdocao(Adocao adocao) throws ControllerException {
		pessoaController.verificarLogin();
		if (!adocao.getStatus().equals("Solicitada")) {
			throw new ControllerException("Apenas solicitações pendentes podem ser aprovadas.");
		}
		if (adocao.getPessoa() == pessoaController.getLogado()) {
			throw new ControllerException("Você não pode aprovar a sua própria solicitação.");
		}
		Animal animal = adocao.getAnimal();
		if (!animal.consultarDisponibilidade()) {
			throw new ControllerException("O animal não está mais disponível.");
		}
		unidade.aprovarAdocao(adocao.getIdAdocao());
		List<Adocao> alteradas = new ArrayList<>();
		alteradas.add(adocao);
		for (Adocao outra : animal.getAdocoes()) {
			if (outra != adocao && outra.getStatus().equals("Solicitada")) {
				outra.recusarAdocao();
				alteradas.add(outra);
			}
		}
		try {
			adocaoDAO.atualizarVarias(alteradas);
			animalDAO.atualizarStatus(animal.getIdAnimal(), animal.getStatus());
		} catch (SQLException e) {
			throw erroBanco(e);
		}
	}

	public void recusarAdocao(Adocao adocao) throws ControllerException {
		pessoaController.verificarLogin();
		if (!adocao.getStatus().equals("Solicitada")) {
			throw new ControllerException("Apenas solicitações pendentes podem ser recusadas.");
		}
		if (adocao.getPessoa() == pessoaController.getLogado()) {
			throw new ControllerException("Você não pode recusar a sua própria solicitação.");
		}
		adocao.recusarAdocao();
		salvar(adocao);
	}

	public void finalizarAdocao(Adocao adocao) throws ControllerException {
		pessoaController.verificarLogin();
		if (!adocao.getStatus().equals("Aprovada")) {
			throw new ControllerException("Apenas adoções aprovadas podem ser finalizadas.");
		}
		if (adocao.getPessoa() == pessoaController.getLogado()) {
			throw new ControllerException("Você não pode finalizar a sua própria adoção.");
		}
		adocao.finalizarAdocao();
		unidade.atualizarEstatisticas();
		salvar(adocao);
	}

	public void cancelarAdocao(Adocao adocao) throws ControllerException {
		pessoaController.verificarLogin();
		if (!adocao.getStatus().equals("Solicitada") && !adocao.getStatus().equals("Aprovada")) {
			throw new ControllerException("Esta adoção não pode mais ser cancelada.");
		}
		if (adocao.getPessoa() != pessoaController.getLogado()) {
			throw new ControllerException("Apenas quem solicitou pode cancelar a adoção.");
		}
		adocao.cancelarAdocao();
		unidade.atualizarEstatisticas();
		salvar(adocao);
	}

	public void avaliarAdocao(Adocao adocao, float nota) throws ControllerException {
		pessoaController.verificarLogin();
		if (!adocao.getStatus().equals("Finalizada")) {
			throw new ControllerException("Apenas adoções finalizadas podem ser avaliadas.");
		}
		if (adocao.getPessoa() == pessoaController.getLogado()) {
			throw new ControllerException("Você não pode avaliar a sua própria adoção.");
		}
		if (nota < 0 || nota > 5) {
			throw new ControllerException("A nota deve estar entre 0 e 5.");
		}
		adocao.registrarAvaliacao(nota);
		salvar(adocao);
	}

	// grava a adoção e o status atual do animal (finalizar/cancelar também mexem nele)
	private void salvar(Adocao adocao) throws ControllerException {
		try {
			adocaoDAO.atualizar(adocao);
			if (adocao.getAnimal() != null) {
				animalDAO.atualizarStatus(adocao.getAnimal().getIdAnimal(), adocao.getAnimal().getStatus());
			}
		} catch (SQLException e) {
			throw erroBanco(e);
		}
	}

	private ControllerException erroBanco(SQLException e) {
		return new ControllerException("Erro ao acessar o banco de dados: " + e.getMessage());
	}
}
