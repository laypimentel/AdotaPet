package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.AnimalController;
import controller.AdocaoController;
import controller.ControllerException;
import model.Animal;
import model.Cao;
import model.Gato;
import model.Porte;

public class PainelAnimais extends JPanel {

	private static final long serialVersionUID = 1L;
	private AnimalController animalController = AnimalController.getInstance();
	private AdocaoController adocaoController = AdocaoController.getInstance();
	private JTextField txtBusca;
	private JComboBox<String> cmbStatus;
	private JComboBox<Object> cmbPorte;
	private JTable tblAnimais;
	private DefaultTableModel modelo;
	private List<Animal> animais = new ArrayList<>();
	private boolean somenteLeitura;

	public PainelAnimais() {
		this(false);
	}

	public PainelAnimais(boolean somenteLeitura) {
		this.somenteLeitura = somenteLeitura;
		setLayout(new BorderLayout(5, 5));
		setBorder(new EmptyBorder(8, 8, 8, 8));

		txtBusca = new JTextField(15);
		cmbStatus = new JComboBox<>(new String[] {"Todos", "Disponível", "Em teste", "Indisponível", "Adotado"});
		cmbPorte = new JComboBox<>();
		cmbPorte.addItem("Todos");
		for (Porte porte : Porte.values()) {
			cmbPorte.addItem(porte);
		}
		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.addActionListener(e -> atualizar());
		txtBusca.addActionListener(e -> atualizar());

		JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		painelFiltros.add(new JLabel("Nome:"));
		painelFiltros.add(txtBusca);
		painelFiltros.add(new JLabel("Status:"));
		painelFiltros.add(cmbStatus);
		painelFiltros.add(new JLabel("Porte:"));
		painelFiltros.add(cmbPorte);
		painelFiltros.add(btnBuscar);

		String[] colunas = {"ID", "Nome", "Espécie", "Raça", "Sexo", "Idade", "Porte / Temperamento", "Status"};
		modelo = new DefaultTableModel(colunas, 0);
		tblAnimais = new JTable(modelo);
		tblAnimais.setDefaultEditor(Object.class, null);
		tblAnimais.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tblAnimais.setRowHeight(22);

		JButton btnDetalhes = new JButton("Detalhes");
		JButton btnNovo = new JButton("Novo animal");
		JButton btnEditar = new JButton("Editar");
		JButton btnRemover = new JButton("Remover");
		JButton btnStatus = new JButton("Alterar status");
		JButton btnVacinas = new JButton("Vacinas");
		JButton btnAdotar = new JButton("Solicitar adoção");
		btnDetalhes.addActionListener(e -> detalhes());
		btnNovo.addActionListener(e -> novo());
		btnEditar.addActionListener(e -> editar());
		btnRemover.addActionListener(e -> remover());
		btnStatus.addActionListener(e -> alterarStatus());
		btnVacinas.addActionListener(e -> vacinas());
		btnAdotar.addActionListener(e -> solicitarAdocao());

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		painelBotoes.add(btnDetalhes);
		if (somenteLeitura) {
			painelBotoes.add(btnNovo);
		} else {
			painelBotoes.add(btnNovo);
			painelBotoes.add(btnEditar);
			painelBotoes.add(btnRemover);
			painelBotoes.add(btnStatus);
			painelBotoes.add(btnVacinas);
			painelBotoes.add(btnAdotar);
		}

		add(painelFiltros, BorderLayout.NORTH);
		add(new JScrollPane(tblAnimais), BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);
	}

	public void atualizar() {
		String status = null;
		if (!cmbStatus.getSelectedItem().equals("Todos")) {
			status = (String) cmbStatus.getSelectedItem();
		}
		Porte porte = null;
		if (cmbPorte.getSelectedItem() instanceof Porte) {
			porte = (Porte) cmbPorte.getSelectedItem();
		}
		animais = animalController.buscarAnimais(txtBusca.getText(), status, porte);
		modelo.setRowCount(0);
		for (Animal a : animais) {
			modelo.addRow(new Object[] {a.getIdAnimal(), a.getNome(), getEspecie(a), a.getRaca(), a.getSexo(),
					a.getIdade(), getCaracteristica(a), a.getStatus()});
		}
	}

	private String getEspecie(Animal animal) {
		if (animal instanceof Cao) {
			return "Cão";
		}
		return "Gato";
	}

	private String getCaracteristica(Animal animal) {
		if (animal instanceof Cao) {
			return ((Cao) animal).getPorte().toString();
		}
		return ((Gato) animal).getTemperamento().toString();
	}

	private Animal getSelecionado() {
		int linha = tblAnimais.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione um animal na tabela.");
			return null;
		}
		return animais.get(linha);
	}

	private Window getJanela() {
		return SwingUtilities.getWindowAncestor(this);
	}

	private void detalhes() {
		Animal animal = getSelecionado();
		if (animal == null) {
			return;
		}
		String texto = "Nome: " + animal.getNome()
				+ "\nEspécie: " + getEspecie(animal)
				+ "\nRaça: " + animal.getRaca()
				+ "\nSexo: " + animal.getSexo()
				+ "\nIdade: " + animal.getIdade()
				+ "\nPorte / Temperamento: " + getCaracteristica(animal)
				+ "\nStatus: " + animal.getStatus()
				+ "\nFoto: " + animal.getFoto()
				+ "\n\nDescrição:\n" + animal.getDescricao();
		JTextArea txaDetalhes = new JTextArea(texto);
		txaDetalhes.setEditable(false);
		txaDetalhes.setLineWrap(true);
		txaDetalhes.setWrapStyleWord(true);
		JScrollPane rolagem = new JScrollPane(txaDetalhes);
		rolagem.setPreferredSize(new Dimension(380, 280));
		JOptionPane.showMessageDialog(this, rolagem, "Detalhes", JOptionPane.PLAIN_MESSAGE);
	}

	private void novo() {
		TelaAnimal tela = new TelaAnimal(getJanela(), null, somenteLeitura);
		tela.setVisible(true);
		atualizar();
	}

	private void editar() {
		Animal animal = getSelecionado();
		if (animal == null) {
			return;
		}
		TelaAnimal tela = new TelaAnimal(getJanela(), animal);
		tela.setVisible(true);
		atualizar();
	}

	private void remover() {
		Animal animal = getSelecionado();
		if (animal == null) {
			return;
		}
		int opcao = JOptionPane.showConfirmDialog(this, "Remover " + animal.getNome() + "?", "Remover",
				JOptionPane.YES_NO_OPTION);
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			animalController.removerAnimal(animal);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void alterarStatus() {
		Animal animal = getSelecionado();
		if (animal == null) {
			return;
		}
		String[] opcoes = {"Disponível", "Em teste", "Indisponível", "Adotado"};
		Object status = JOptionPane.showInputDialog(this, "Novo status:", "Alterar status",
				JOptionPane.QUESTION_MESSAGE, null, opcoes, animal.getStatus());
		if (status == null) {
			return;
		}
		try {
			animalController.alterarStatus(animal, (String) status);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void vacinas() {
		Animal animal = getSelecionado();
		if (animal != null) {
			new TelaVacinas(getJanela(), animal).setVisible(true);
		}
	}

	private void solicitarAdocao() {
		Animal animal = getSelecionado();
		if (animal == null) {
			return;
		}
		int opcao = JOptionPane.showConfirmDialog(this, "Solicitar a adoção de " + animal.getNome() + "?",
				"Adoção", JOptionPane.YES_NO_OPTION);
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			adocaoController.solicitarAdocao(animal);
			JOptionPane.showMessageDialog(this, "Solicitação registrada.");
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
