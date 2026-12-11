package view;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.PessoaController;
import model.Pessoa;

public class PainelPessoas extends JPanel {
	private static final long serialVersionUID = 1L;
	private PessoaController pessoaController = PessoaController.getInstance();
	private DefaultTableModel modelo;

	public PainelPessoas() {
		setLayout(new BorderLayout(5, 5));
		setBorder(new EmptyBorder(8, 8, 8, 8));
		modelo = new DefaultTableModel(new String[] {"Nome", "CPF", "E-mail", "Telefone", "Avaliação"}, 0) {
			private static final long serialVersionUID = 1L;
			@Override public boolean isCellEditable(int row, int column) { return false; }
		};
		add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
		atualizar();
	}

	public void atualizar() {
		modelo.setRowCount(0);
		List<Pessoa> pessoas = pessoaController.listarPessoas();
		for (Pessoa pessoa : pessoas) {
			modelo.addRow(new Object[] {pessoa.getNome(), pessoa.getCpf(), pessoa.getEmail(),
					pessoa.getTelefone(), pessoa.getQuant_estrelas()});
		}
	}
}
