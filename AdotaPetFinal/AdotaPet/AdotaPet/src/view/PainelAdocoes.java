package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.AdocaoController;
import controller.ControllerException;
import model.Adocao;

public class PainelAdocoes extends JPanel {

	private static final long serialVersionUID = 1L;
	private AdocaoController adocaoController = AdocaoController.getInstance();
	private JCheckBox chkMinhas;
	private JTable tblAdocoes;
	private DefaultTableModel modelo;
	private List<Adocao> adocoes = new ArrayList<>();
	private DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public PainelAdocoes() {
		this(false);
	}

	public PainelAdocoes(boolean somenteLeitura) {
		setLayout(new BorderLayout(5, 5));
		setBorder(new EmptyBorder(8, 8, 8, 8));

		chkMinhas = new JCheckBox("Somente minhas solicitações");
		chkMinhas.addActionListener(e -> atualizar());
		JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		if (!somenteLeitura) painelFiltro.add(chkMinhas);

		String[] colunas = {"ID", "Animal", "Solicitante", "Data", "Status", "Nota"};
		modelo = new DefaultTableModel(colunas, 0);
		tblAdocoes = new JTable(modelo);
		tblAdocoes.setDefaultEditor(Object.class, null);
		tblAdocoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tblAdocoes.setRowHeight(22);

		JButton btnAprovar = new JButton("Aprovar");
		JButton btnRecusar = new JButton("Recusar");
		JButton btnFinalizar = new JButton("Finalizar");
		JButton btnCancelar = new JButton("Cancelar");
		JButton btnAvaliar = new JButton("Avaliar");
		btnAprovar.addActionListener(e -> aprovar());
		btnRecusar.addActionListener(e -> recusar());
		btnFinalizar.addActionListener(e -> finalizar());
		btnCancelar.addActionListener(e -> cancelar());
		btnAvaliar.addActionListener(e -> avaliar());

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		if (!somenteLeitura) {
			painelBotoes.add(btnAprovar);
			painelBotoes.add(btnRecusar);
			painelBotoes.add(btnFinalizar);
			painelBotoes.add(btnCancelar);
			painelBotoes.add(btnAvaliar);
		}

		add(painelFiltro, BorderLayout.NORTH);
		add(new JScrollPane(tblAdocoes), BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);
	}

	public void atualizar() {
		adocoes = adocaoController.listarAdocoes(chkMinhas.isSelected());
		modelo.setRowCount(0);
		for (Adocao a : adocoes) {
			String nota = "-";
			if (a.getPmAvaliacao() > 0) {
				nota = String.valueOf(a.getPmAvaliacao());
			}
			modelo.addRow(new Object[] {a.getIdAdocao(), a.getAnimal().getNome(), a.getPessoa().getNome(),
					a.getData().format(formato), a.getStatus(), nota});
		}
	}

	private Adocao getSelecionada() {
		int linha = tblAdocoes.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma adoção na tabela.");
			return null;
		}
		return adocoes.get(linha);
	}

	private void aprovar() {
		Adocao adocao = getSelecionada();
		if (adocao == null) {
			return;
		}
		try {
			adocaoController.aprovarAdocao(adocao);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void recusar() {
		Adocao adocao = getSelecionada();
		if (adocao == null) {
			return;
		}
		try {
			adocaoController.recusarAdocao(adocao);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void finalizar() {
		Adocao adocao = getSelecionada();
		if (adocao == null) {
			return;
		}
		int opcao = JOptionPane.showConfirmDialog(this, "Finalizar a adoção de " + adocao.getAnimal().getNome() + "?",
				"Finalizar", JOptionPane.YES_NO_OPTION);
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			adocaoController.finalizarAdocao(adocao);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cancelar() {
		Adocao adocao = getSelecionada();
		if (adocao == null) {
			return;
		}
		int opcao = JOptionPane.showConfirmDialog(this, "Cancelar a adoção selecionada?", "Cancelar",
				JOptionPane.YES_NO_OPTION);
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			adocaoController.cancelarAdocao(adocao);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void avaliar() {
		Adocao adocao = getSelecionada();
		if (adocao == null) {
			return;
		}
		JSpinner spnNota = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 5.0, 0.5));
		JPanel painel = new JPanel(new GridLayout(1, 2, 5, 5));
		painel.add(new JLabel("Nota (0 a 5):"));
		painel.add(spnNota);
		int opcao = JOptionPane.showConfirmDialog(this, painel, "Avaliar adoção", JOptionPane.OK_CANCEL_OPTION);
		if (opcao != JOptionPane.OK_OPTION) {
			return;
		}
		try {
			float nota = ((Number) spnNota.getValue()).floatValue();
			adocaoController.avaliarAdocao(adocao, nota);
			atualizar();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
