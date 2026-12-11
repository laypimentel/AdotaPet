package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import controller.PessoaController;
import controller.ControllerException;

public class TelaCadastro extends JDialog {

	private static final long serialVersionUID = 1L;
	private PessoaController pessoaController = PessoaController.getInstance();
	private JTextField txtNome;
	private JTextField txtCpf;
	private JTextField txtEmail;
	private JTextField txtTelefone;
	private JPasswordField txtSenha;
	private JPasswordField txtConfirmar;
	private String email;

	public TelaCadastro(Window dono) {
		super(dono, "Criar conta", ModalityType.APPLICATION_MODAL);
		setSize(380, 330);
		setLocationRelativeTo(dono);

		txtNome = new JTextField();
		txtCpf = new JTextField();
		txtEmail = new JTextField();
		txtTelefone = new JTextField();
		txtSenha = new JPasswordField();
		txtConfirmar = new JPasswordField();

		JPanel painelCampos = new JPanel(new GridLayout(6, 2, 5, 10));
		painelCampos.setBorder(new EmptyBorder(15, 20, 5, 20));
		painelCampos.add(new JLabel("Nome:"));
		painelCampos.add(txtNome);
		painelCampos.add(new JLabel("CPF:"));
		painelCampos.add(txtCpf);
		painelCampos.add(new JLabel("E-mail:"));
		painelCampos.add(txtEmail);
		painelCampos.add(new JLabel("Telefone:"));
		painelCampos.add(txtTelefone);
		painelCampos.add(new JLabel("Senha:"));
		painelCampos.add(txtSenha);
		painelCampos.add(new JLabel("Confirmar senha:"));
		painelCampos.add(txtConfirmar);

		JButton btnSalvar = new JButton("Cadastrar");
		JButton btnCancelar = new JButton("Cancelar");
		btnSalvar.addActionListener(e -> salvar());
		btnCancelar.addActionListener(e -> dispose());

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		painelBotoes.add(btnCancelar);
		painelBotoes.add(btnSalvar);

		add(painelCampos, BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);
	}

	public String getEmail() {
		return email;
	}

	private void salvar() {
		String senha = new String(txtSenha.getPassword());
		if (!senha.equals(new String(txtConfirmar.getPassword()))) {
			JOptionPane.showMessageDialog(this, "As senhas não conferem.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		try {
			pessoaController.cadastrarPessoa(txtNome.getText(), txtCpf.getText(), txtEmail.getText(),
					txtTelefone.getText(), senha);
			email = txtEmail.getText().trim();
			JOptionPane.showMessageDialog(this, "Conta criada com sucesso.");
			dispose();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
