package view;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

import controller.PessoaController;
import controller.UnidadeController;

public class TelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private PessoaController pessoaController = PessoaController.getInstance();
	private UnidadeController unidadeController = UnidadeController.getInstance();
	private PainelAnimais painelAnimais;
	private PainelAdocoes painelAdocoes;
	private JTabbedPane abas;
	private boolean administrador;

	public TelaPrincipal() {
		this(false);
	}

	public TelaPrincipal(boolean administrador) {
		this.administrador = administrador;
		String nomeTela = administrador ? "Administrador" : pessoaController.getLogado().getNome();
		setTitle("AdotaPet - " + nomeTela);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1000, 560);
		setLocationRelativeTo(null);

		painelAnimais = new PainelAnimais(administrador);
		painelAdocoes = new PainelAdocoes(administrador);
		abas = new JTabbedPane();
		abas.addTab("Animais", painelAnimais);
		abas.addTab("Adoções", painelAdocoes);
		if (administrador) abas.addTab("Usuários", new PainelPessoas());
		abas.addChangeListener(e -> atualizar());
		add(abas);

		JMenuItem itemSair = new JMenuItem("Sair");
		itemSair.addActionListener(e -> sair());
		JMenu menuConta = new JMenu("Conta");
		menuConta.add(itemSair);

		JMenuBar barra = new JMenuBar();
		barra.add(menuConta);
		if (!administrador) {
			JMenuItem itemRelatorio = new JMenuItem("Relatório");
			itemRelatorio.addActionListener(e -> JOptionPane.showMessageDialog(this, unidadeController.gerarRelatorio(),
					"Relatório", JOptionPane.INFORMATION_MESSAGE));
			JMenu menuUnidade = new JMenu("Unidade");
			menuUnidade.add(itemRelatorio);
			barra.add(menuUnidade);
		}

		setJMenuBar(barra);

		atualizar();
	}

	private void atualizar() {
		if (abas.getSelectedIndex() == 0) {
			painelAnimais.atualizar();
		} else if (abas.getSelectedIndex() == 1) {
			painelAdocoes.atualizar();
		}
	}

	private void sair() {
		pessoaController.logout();
		dispose();
		new TelaLogin().setVisible(true);
	}
}
