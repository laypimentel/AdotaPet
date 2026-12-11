package controller;

/**
 * Carrega tudo do banco uma vez, na ordem certa, antes de abrir as telas.
 * Pessoas, animais e vacinas vêm primeiro; aplicações de vacina e adoções
 * dependem deles (cada controller já garante a sua dependência).
 */
public class Sistema {

	public static void iniciar() throws ControllerException {
		try {
			UnidadeController.getInstance();
			PessoaController.getInstance();
			AnimalController.getInstance();
			VacinaController.getInstance();
			AdocaoController.getInstance();
		} catch (IllegalStateException e) {
			throw new ControllerException(e.getMessage());
		}
	}
}
