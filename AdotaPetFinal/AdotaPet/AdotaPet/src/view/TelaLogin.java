package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import controller.PessoaController;
import controller.ControllerException;

public class TelaLogin extends JFrame {

	private static final long serialVersionUID = 1L;
	private PessoaController pessoaController = PessoaController.getInstance();
	private JTextField txtEmail;
	private JPasswordField txtSenha;

	public TelaLogin() {
		setTitle("AdotaPet - Login");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(360, 230);
		setLocationRelativeTo(null);

		JLabel lblTitulo = new JLabel("AdotaPet", SwingConstants.CENTER);
		lblTitulo.setFont(lblTitulo.getFont().deriveFont(22f));
		lblTitulo.setBorder(new EmptyBorder(15, 0, 0, 0));

		txtEmail = new JTextField();
		txtSenha = new JPasswordField();
		JPanel painelCampos = new JPanel(new GridLayout(2, 2, 5, 10));
		painelCampos.setBorder(new EmptyBorder(15, 20, 5, 20));
		painelCampos.add(new JLabel("E-mail:"));
		painelCampos.add(txtEmail);
		painelCampos.add(new JLabel("Senha:"));
		painelCampos.add(txtSenha);

		JButton btnEntrar = new JButton("Entrar");
		JButton btnCadastrar = new JButton("Criar conta");
		JButton btnAdmin = new JButton("Acesso administrador");
		btnEntrar.addActionListener(e -> entrar());
		btnCadastrar.addActionListener(e -> cadastrar());
		btnAdmin.addActionListener(e -> entrarComoAdministrador());
		getRootPane().setDefaultButton(btnEntrar);

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		painelBotoes.add(btnAdmin);
		painelBotoes.add(btnCadastrar);
		painelBotoes.add(btnEntrar);

		add(lblTitulo, BorderLayout.NORTH);
		add(painelCampos, BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);
	}

	private void entrar() {
		try {
			pessoaController.login(txtEmail.getText(), new String(txtSenha.getPassword()));
			new TelaPrincipal().setVisible(true);
			dispose();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			txtSenha.setText("");
		}
	}

	private void entrarComoAdministrador() {
		JTextField txtUsuario = new JTextField();
		JPasswordField txtSenhaAdmin = new JPasswordField();
		JPanel painel = new JPanel(new GridLayout(2, 2, 5, 8));
		painel.add(new JLabel("Usuário:"));
		painel.add(txtUsuario);
		painel.add(new JLabel("Senha:"));
		painel.add(txtSenhaAdmin);
		int opcao = JOptionPane.showConfirmDialog(this, painel, "Acesso administrador",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcao != JOptionPane.OK_OPTION) return;
		try {
			pessoaController.loginAdministrador(txtUsuario.getText(), new String(txtSenhaAdmin.getPassword()));
			new TelaPrincipal(true).setVisible(true);
			dispose();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cadastrar() {
		TelaCadastro tela = new TelaCadastro(this);
		tela.setVisible(true);
		if (tela.getEmail() != null) {
			txtEmail.setText(tela.getEmail());
			txtSenha.requestFocus();
		}
	}
}
