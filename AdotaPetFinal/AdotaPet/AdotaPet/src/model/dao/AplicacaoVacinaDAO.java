package model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Animal;
import model.AplicacaoVacina;
import model.Vacina;
import model.conexao.Conexao;

/**
 * Precisa do campo idAplicacao em AplicacaoVacina (veja o arquivo model/AplicacaoVacina.java
 * que vai junto), porque a tabela tem id_aplicacao e é por ele que se atualiza/remove.
 */
public class AplicacaoVacinaDAO {

	/** O animal e a vacina da aplicação já precisam ter id (ou seja, já estar no banco). */
	public void inserir(AplicacaoVacina ap) throws SQLException {
		String sql = "INSERT INTO aplicacao_vacina (data, dose, id_animal, id_vacina) "
				+ "VALUES (?, ?, ?, ?) RETURNING id_aplicacao";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setDate(1, Date.valueOf(ap.getData()));
				ps.setString(2, ap.getDose());
				ps.setInt(3, ap.getAnimal().getIdAnimal());
				ps.setInt(4, ap.getVacina().getIdVacina());
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					ap.setIdAplicacao(rs.getInt(1));
				}
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public void atualizar(AplicacaoVacina ap) throws SQLException {
		String sql = "UPDATE aplicacao_vacina SET data = ?, dose = ? WHERE id_aplicacao = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setDate(1, Date.valueOf(ap.getData()));
				ps.setString(2, ap.getDose());
				ps.setInt(3, ap.getIdAplicacao());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public void remover(AplicacaoVacina ap) throws SQLException {
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM aplicacao_vacina WHERE id_aplicacao = ?")) {
				ps.setInt(1, ap.getIdAplicacao());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/**
	 * Carregue ANTES os animais e as vacinas. O construtor de AplicacaoVacina já
	 * liga a aplicação ao animal e à vacina, então depois disso
	 * animal.getAplicacoesVacina() e vacina.getAplicacoes() ficam preenchidos.
	 */
	public List<AplicacaoVacina> listar(List<Animal> animais, List<Vacina> vacinas) throws SQLException {
		Map<Integer, Animal> animaisPorId = new HashMap<>();
		for (Animal a : animais) animaisPorId.put(a.getIdAnimal(), a);
		Map<Integer, Vacina> vacinasPorId = new HashMap<>();
		for (Vacina v : vacinas) vacinasPorId.put(v.getIdVacina(), v);

		String sql = "SELECT id_aplicacao, data, dose, id_animal, id_vacina FROM aplicacao_vacina ORDER BY id_aplicacao";
		List<AplicacaoVacina> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Animal animal = animaisPorId.get(rs.getInt("id_animal"));
					Vacina vacina = vacinasPorId.get(rs.getInt("id_vacina"));
					if (animal == null || vacina == null) continue; // dado órfão: ignora
					AplicacaoVacina ap = new AplicacaoVacina(rs.getDate("data").toLocalDate(),
							rs.getString("dose"), animal, vacina);
					ap.setIdAplicacao(rs.getInt("id_aplicacao"));
					lista.add(ap);
				}
			}
		} finally {
			conexao.fecharConexao();
		}
		return lista;
	}

	private Connection obter(Conexao conexao) throws SQLException {
		Connection con = conexao.getConexao();
		if (con == null) {
			throw new SQLException("Não foi possível conectar ao banco de dados.");
		}
		return con;
	}
}
