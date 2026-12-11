package controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Adocao;
import model.Animal;
import model.Cao;
import model.Gato;
import model.Porte;
import model.Temperamento;
import model.Unidade;
import model.dao.AnimalDAO;

public class AnimalController {

	private static AnimalController instancia;
	private AnimalDAO dao = new AnimalDAO();
	private Unidade unidade;

	private AnimalController() {
		unidade = UnidadeController.getInstance().getUnidade();
		try {
			for (Animal a : dao.listar()) {
				unidade.cadastrarAnimal(a);
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Erro ao carregar os animais: " + e.getMessage(), e);
		}
	}

	public static AnimalController getInstance() {
		if (instancia == null) {
			instancia = new AnimalController();
		}
		return instancia;
	}

	public Cao cadastrarCao(String nome, String descricao, String foto, String sexo, String raca, int idade,
			Porte porte) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		validarAnimal(nome, descricao, raca, idade);
		// o id começa em 0 e o banco devolve o verdadeiro dentro do dao.inserir
		Cao cao = new Cao(0, nome.trim(), descricao.trim(), foto.trim(), sexo, raca.trim(), idade, porte);
		salvarNovo(cao);
		return cao;
	}

	public Gato cadastrarGato(String nome, String descricao, String foto, String sexo, String raca, int idade,
			Temperamento temperamento) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		validarAnimal(nome, descricao, raca, idade);
		Gato gato = new Gato(0, nome.trim(), descricao.trim(), foto.trim(), sexo, raca.trim(), idade,
				temperamento);
		salvarNovo(gato);
		return gato;
	}

	public void editarAnimal(Animal animal, String nome, String descricao, String foto, String sexo, String raca,
			int idade, Porte porte, Temperamento temperamento) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		validarAnimal(nome, descricao, raca, idade);
		animal.atualizarDados(nome.trim(), descricao.trim(), sexo, raca.trim(), idade);
		animal.atualizarFoto(foto.trim());
		if (animal instanceof Cao) {
			((Cao) animal).setPorte(porte);
		} else {
			((Gato) animal).setTemperamento(temperamento);
		}
		try {
			dao.atualizar(animal);
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		unidade.editarAnimal(animal);
	}

	public void removerAnimal(Animal animal) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		for (Adocao a : animal.getAdocoes()) {
			if (a.getStatus().equals("Aprovada") || a.getStatus().equals("Finalizada")) {
				throw new ControllerException("Este animal possui uma adoção aprovada ou finalizada.");
			}
		}
		try {
			dao.remover(animal.getIdAnimal());
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		unidade.removerAnimal(animal.getIdAnimal());
	}

	public void alterarStatus(Animal animal, String status) throws ControllerException {
		PessoaController.getInstance().verificarLogin();
		if (animal.getStatus().equals("Adotado") && !status.equals("Adotado")) {
			throw new ControllerException("Um animal adotado não pode voltar a ficar disponível.");
		}
		try {
			dao.atualizarStatus(animal.getIdAnimal(), status);
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		animal.alterarStatus(status);
		unidade.atualizarEstatisticas();
	}

	public List<Animal> buscarAnimais(String nome, String status, Porte porte) {
		List<Animal> resultado = new ArrayList<>();
		for (Animal a : unidade.consultarAnimais()) {
			boolean achouNome = a.getNome().toLowerCase().contains(nome.trim().toLowerCase());
			boolean achouStatus = status == null || a.getStatus().equals(status);
			boolean achouPorte = porte == null || (a instanceof Cao && ((Cao) a).getPorte() == porte);
			if (achouNome && achouStatus && achouPorte) {
				resultado.add(a);
			}
		}
		resultado.sort((a, b) -> a.getNome().compareToIgnoreCase(b.getNome()));
		return resultado;
	}

	private void salvarNovo(Animal animal) throws ControllerException {
		try {
			dao.inserir(animal, unidade.getIdUnidade());
		} catch (SQLException e) {
			throw erroBanco(e);
		}
		unidade.cadastrarAnimal(animal);
	}

	private ControllerException erroBanco(SQLException e) {
		return new ControllerException("Erro ao acessar o banco de dados: " + e.getMessage());
	}

	private void validarAnimal(String nome, String descricao, String raca, int idade) throws ControllerException {
		if (nome.trim().isEmpty()) {
			throw new ControllerException("Informe o nome do animal.");
		}
		if (raca.trim().isEmpty()) {
			throw new ControllerException("Informe a raça do animal.");
		}
		if (idade < 0) {
			throw new ControllerException("Idade inválida.");
		}
		if (descricao.length() > 500) {
			throw new ControllerException("A descrição deve ter no máximo 500 caracteres.");
		}
	}
}
