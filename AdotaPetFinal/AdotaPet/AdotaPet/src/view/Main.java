package view;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import controller.ControllerException;
import controller.Sistema;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				Sistema.iniciar(); // conecta no banco e carrega os dados
			} catch (ControllerException e) {
				JOptionPane.showMessageDialog(null,
						"Não foi possível iniciar o AdotaPet.\n" + e.getMessage()
								+ "\n\nVerifique se o PostgreSQL está ligado e se o banco 'adotarpet' existe.",
						"Erro de conexão", JOptionPane.ERROR_MESSAGE);
				System.exit(1);
			}
			new TelaLogin().setVisible(true);
		});
	}
}
