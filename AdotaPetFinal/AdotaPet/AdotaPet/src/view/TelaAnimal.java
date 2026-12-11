package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import controller.AnimalController;
import controller.ControllerException;
import model.Animal;
import model.Cao;
import model.Gato;
import model.Porte;
import model.Temperamento;

public class TelaAnimal extends JDialog {

	private static final long serialVersionUID = 1L;
	private AnimalController animalController = AnimalController.getInstance();
	private Animal animal;
	private JComboBox<String> cmbEspecie;
	private JTextField txtNome;
	private JTextField txtRaca;
	private JComboBox<String> cmbSexo;
	private JSpinner spnIdade;
	private JComboBox<Porte> cmbPorte;
	private JComboBox<Temperamento> cmbTemperamento;
	private JTextField txtFoto;
	private JTextArea txaDescricao;

	public TelaAnimal(Window dono, Animal animal) {
		this(dono, animal, false);
	}

	public TelaAnimal(Window dono, Animal animal, boolean somenteVisualizacao) {
		super(dono, animal == null ? "Novo animal" : "Editar animal", ModalityType.APPLICATION_MODAL);
		this.animal = animal;
		setSize(420, 480);
		setLocationRelativeTo(dono);

		cmbEspecie = new JComboBox<>(new String[] {"Cão", "Gato"});
		txtNome = new JTextField();
		txtRaca = new JTextField();
		cmbSexo = new JComboBox<>(new String[] {"Macho", "Fêmea"});
		spnIdade = new JSpinner(new SpinnerNumberModel(1, 0, 40, 1));
		cmbPorte = new JComboBox<>(Porte.values());
		cmbTemperamento = new JComboBox<>(Temperamento.values());
		txtFoto = new JTextField();
		txaDescricao = new JTextArea(5, 20);
		txaDescricao.setLineWrap(true);
		txaDescricao.setWrapStyleWord(true);
		cmbEspecie.addActionListener(e -> trocarEspecie());

		JButton btnFoto = new JButton("...");
		btnFoto.addActionListener(e -> escolherFoto());
		JPanel painelFoto = new JPanel(new BorderLayout(3, 0));
		painelFoto.add(txtFoto, BorderLayout.CENTER);
		painelFoto.add(btnFoto, BorderLayout.EAST);

		JPanel painelCampos = new JPanel(new GridLayout(7, 2, 5, 8));
		painelCampos.add(new JLabel("Espécie:"));
		painelCampos.add(cmbEspecie);
		painelCampos.add(new JLabel("Nome:"));
		painelCampos.add(txtNome);
		painelCampos.add(new JLabel("Raça:"));
		painelCampos.add(txtRaca);
		painelCampos.add(new JLabel("Sexo:"));
		painelCampos.add(cmbSexo);
		painelCampos.add(new JLabel("Idade:"));
		painelCampos.add(spnIdade);
		painelCampos.add(new JLabel("Porte:"));
		painelCampos.add(cmbPorte);
		painelCampos.add(new JLabel("Temperamento:"));
		painelCampos.add(cmbTemperamento);

		JPanel painelInferior = new JPanel(new BorderLayout(5, 8));
		painelInferior.add(painelFoto, BorderLayout.NORTH);
		painelInferior.add(new JScrollPane(txaDescricao), BorderLayout.CENTER);
		painelInferior.add(new JLabel("Foto e descrição"), BorderLayout.SOUTH);

		JPanel painelCentro = new JPanel(new BorderLayout(5, 10));
		painelCentro.setBorder(new EmptyBorder(15, 20, 5, 20));
		painelCentro.add(painelCampos, BorderLayout.NORTH);
		painelCentro.add(painelInferior, BorderLayout.CENTER);

		JButton btnSalvar = new JButton("Salvar");
		JButton btnCancelar = new JButton("Fechar");
		btnSalvar.addActionListener(e -> salvar());
		btnCancelar.addActionListener(e -> dispose());
		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		if (somenteVisualizacao) {
			btnSalvar.setEnabled(false);
			painelBotoes.add(new JLabel("Somente visualização"));
		}
		painelBotoes.add(btnCancelar);
		painelBotoes.add(btnSalvar);

		add(painelCentro, BorderLayout.CENTER);
		add(painelBotoes, BorderLayout.SOUTH);

		if (animal != null) {
			preencher();
		}
		trocarEspecie();
	}

	private void preencher() {
		txtNome.setText(animal.getNome());
		txtRaca.setText(animal.getRaca());
		cmbSexo.setSelectedItem(animal.getSexo());
		spnIdade.setValue(animal.getIdade());
		txtFoto.setText(animal.getFoto());
		txaDescricao.setText(animal.getDescricao());
		cmbEspecie.setEnabled(false);
		if (animal instanceof Cao) {
			cmbEspecie.setSelectedIndex(0);
			cmbPorte.setSelectedItem(((Cao) animal).getPorte());
		} else {
			cmbEspecie.setSelectedIndex(1);
			cmbTemperamento.setSelectedItem(((Gato) animal).getTemperamento());
		}
	}

	private void trocarEspecie() {
		boolean cao = cmbEspecie.getSelectedIndex() == 0;
		cmbPorte.setEnabled(cao);
		cmbTemperamento.setEnabled(!cao);
	}

	private void escolherFoto() {
		JFileChooser seletor = new JFileChooser();
		if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			txtFoto.setText(seletor.getSelectedFile().getAbsolutePath());
		}
	}

	private void salvar() {
		String nome = txtNome.getText();
		String raca = txtRaca.getText();
		String sexo = (String) cmbSexo.getSelectedItem();
		int idade = (Integer) spnIdade.getValue();
		String foto = txtFoto.getText();
		String descricao = txaDescricao.getText();
		Porte porte = (Porte) cmbPorte.getSelectedItem();
		Temperamento temperamento = (Temperamento) cmbTemperamento.getSelectedItem();
		try {
			if (animal != null) {
				animalController.editarAnimal(animal, nome, descricao, foto, sexo, raca, idade, porte, temperamento);
			} else if (cmbEspecie.getSelectedIndex() == 0) {
				animalController.cadastrarCao(nome, descricao, foto, sexo, raca, idade, porte);
			} else {
				animalController.cadastrarGato(nome, descricao, foto, sexo, raca, idade, temperamento);
			}
			dispose();
		} catch (ControllerException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
