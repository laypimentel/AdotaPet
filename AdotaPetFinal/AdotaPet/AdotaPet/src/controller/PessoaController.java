package controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pessoa;
import model.Pessoa.QuantEstrelas;
import model.dao.PessoaDAO;

public class PessoaController {

	private static PessoaController instancia;
	private PessoaDAO dao = new PessoaDAO();
	private List<Pessoa> pessoas;
	private Pessoa logado;
	private boolean administradorLogado;
	private static final String ADMIN_USUARIO = "admin";
	private static final String ADMIN_SENHA = "myfirstsoftware";

	private PessoaController() {
		try {
			pessoas = dao.listar();
		} catch (SQLException e) {
			throw new IllegalStateException("Erro ao carregar as pessoas: " + e.getMessage(), e);
		}
	}

	public static PessoaController getInstance() {
		if (instancia == null) {
			instancia = new PessoaController();
		}
		return instancia;
	}

	public Pessoa cadastrarPessoa(String nome, String cpf, String email, String telefone, String senha)
			throws ControllerException {
		cpf = cpf.replaceAll("[^0-9]", "");
		email = email.trim().toLowerCase();
		if (nome.trim().isEmpty()) {
			throw new ControllerException("Informe o nome.");
		}
		if (cpf.length() != 11) {
			throw new ControllerException("O CPF deve ter 11 dígitos.");
		}
		if (!email.contains("@") || !email.contains(".")) {
			throw new ControllerException("E-mail inválido.");
		}
		if (telefone.trim().isEmpty()) {
			throw new ControllerException("Informe o telefone.");
		}
		if (senha.length() < 6) {
			throw new ControllerException("A senha deve ter no mínimo 6 caracteres.");
		}
		for (Pessoa p : pessoas) {
			if (p.getEmail().equals(email)) {
				throw new ControllerException("Este e-mail já está cadastrado.");
			}
			if (p.getCpf().equals(cpf)) {
				throw new ControllerException("Este CPF já está cadastrado.");
			}
		}
		Pessoa pessoa = new Pessoa(cpf, email, telefone.trim(), Criptografia.gerarHash(senha), nome.trim(),
				QuantEstrelas.REGULAR);
		try {
			dao.inserir(pessoa);
		} catch (SQLException e) {
			throw new ControllerException("Erro ao salvar no banco de dados: " + e.getMessage());
		}
		pessoas.add(pessoa);
		return pessoa;
	}

	public void login(String email, String senha) throws ControllerException {
		for (Pessoa p : pessoas) {
			if (p.getEmail().equalsIgnoreCase(email.trim())) {
				String hash = Criptografia.gerarHash(senha, p.getSenha());
				if (p.fazerLogin(p.getEmail(), hash)) {
					logado = p;
					administradorLogado = false;
					return;
				}
			}
		}
		throw new ControllerException("E-mail ou senha incorretos.");
	}

	public void loginAdministrador(String usuario, String senha) throws ControllerException {
		if (ADMIN_USUARIO.equals(usuario.trim()) && ADMIN_SENHA.equals(senha)) {
			logado = null;
			administradorLogado = true;
			return;
		}
		throw new ControllerException("Usuário ou senha de administrador incorretos.");
	}

	public boolean isAdministradorLogado() {
		return administradorLogado;
	}

	public List<Pessoa> listarPessoas() {
		return new ArrayList<>(pessoas);
	}

	public void logout() {
		logado = null;
		administradorLogado = false;
	}

	public Pessoa getLogado() {
		return logado;
	}

	public void verificarLogin() throws ControllerException {
		if (logado == null) {
			throw new ControllerException("Faça login para continuar.");
		}
	}
}
