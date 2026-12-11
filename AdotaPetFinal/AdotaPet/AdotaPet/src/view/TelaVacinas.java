package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.VacinaController;
import controller.ControllerException;
import model.Animal;
import model.AplicacaoVacina;
import model.Vacina;

public class TelaVacinas extends JDialog {

	private static final long serialVersionUID = 1L;
	private VacinaController vacinaController = VacinaController.getInstance();
	private Animal animal;
	private JTable tblAplicacoes;
	private DefaultTableModel modelo;
	private List<AplicacaoVacina> aplicacoes = new ArrayList<>();
	private DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public TelaVacinas(Window dono, Animal animal) {
		super(dono, "Vacinas de " + animal.getNome(), ModalityType.APPLICATION_MODAL);
		this.animal = animal;
		setSize(640, 360);
		setLocationRelativeTo(dono);

		String[] colunas = {"Vacina", "Doenças prevenidas", "Data", "Dose"};
		modelo = new DefaultTableModel(colunas, 0);
		tblAplicacoes = new JTable(modelo);
		tblAplicacoes.setDefaultEditor(Object.class, null);
		tblAplicacoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tblAplicacoes.setRowHeight(22);

		JButton btnRegistrar = new JButton("Registrar aplicação");
		JButton btnExcluir = new JButton("Excluir aplicação");
		JButton btnFechar = new JButton("Fechar");
		btnRegistrar.addActionListener(e -> registrar());
		btnExcluir.addActionListener(e -> excluir());
		btnFechar.addActionListener(e -> dispose());

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		painelBotoes.add(btnRegistrar);
		painelBotoes.add(btnExcluir);
		painelBotoes.add(btnFechar);

		JPanel painelTabela = new JPanel(new BorderLayout());
		painelTabela.setBorder(new EmptyBorder(10, 10, 0, 10));
		painelTabela.add(new JScrollPane(tblAplicacoes));

		add(painelTabela, BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);
		atualizar();
	}

	private void atualizar() {
		aplicacoes = vacinaController.listarAplicacoes(animal);
		modelo.setRowCount(0);
		for (AplicacaoVacina a : aplicacoes) {
			modelo.addRow(new Object[] {a.getVacina().getNomeVacina(), a.getVacina().getDoencasPrevenidas(),
					a.getData().format(formato), a.getDose()});
		}
	}

	private void registrar() {
		List<Vacina> vacinas = vacinaController.listarVacinas();
		JComboBox<String> cmbVacina = new JComboBox<>();
		for (Vacina v : vacinas) {
			cmbVacina.addItem(v.getNomeVacina());
		}
		JButton btnNova = new JButton("Nova vacina");
		btnNova.addActionListener(e -> novaVacina(vacinas, cmbVacina));
		JPanel painelVacina = new JPanel(new BorderLayout(5, 0));
		painelVacina.add(cmbVacina, BorderLayout.CENTER);
		painelVacina.add(btnNova, BorderLayout.EAST);

		JTextField txtData = new JTextField(LocalDate.now().format(formato));
		JTextField txtDose = new JTextField();

		JPanel painel = new JPanel(new GridLayout(3, 2, 5, 8));
		painel.add(new JLabel("Vacina:"));
		painel.add(painelVacina);
		painel.add(new JLabel("Data (dd/mm/aaaa):"));
		painel.add(txtData);
		painel.add(new JLabel("Dose:"));
		painel.add(txtDose);

		int opcao = JOptionPane.showConfirmDialog(this, painel, "Registrar aplicação", JOptionPane.OK_CANCEL_OPTION);
		if (opcao != JOptionPane.OK_OPTION) {
			return;
		}
		if (cmbVacina.getSelectedIndex() == -1) {
			JOptionPane.showMessageDialog(this, "Selecione ou cadastre uma vacina.");
			return;
		}
		try {
			LocalDate data = LocalDate.parse(txtData.getText().trim(), formato);
			vacinaController.aplicarVacina(animal, vacinas.get(cmbVacina.getSelectedIndex()), data, txtDose.getText());
			atualizar();
		} catch (DateTimeParseException e) {
			JOptionPane.showMessageDialog(this, "Data inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void novaVacina(List<Vacina> vacinas, JComboBox<String> cmbVacina) {
		String nome = JOptionPane.showInputDialog(this, "Nome da vacina:");
		if (nome == null) {
			return;
		}
		String doencas = JOptionPane.showInputDialog(this, "Doenças prevenidas:");
		if (doencas == null) {
			return;
		}
		try {
			Vacina vacina = vacinaController.cadastrarVacina(nome, doencas);
			vacinas.add(vacina);
			cmbVacina.addItem(vacina.getNomeVacina());
			cmbVacina.setSelectedIndex(vacinas.size() - 1);
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void excluir() {
		int linha = tblAplicacoes.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma aplicação na tabela.");
			return;
		}
		int opcao = JOptionPane.showConfirmDialog(this, "Excluir a aplicação selecionada?", "Excluir",
				JOptionPane.YES_NO_OPTION);
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			vacinaController.removerAplicacao(aplicacoes.get(linha));
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
