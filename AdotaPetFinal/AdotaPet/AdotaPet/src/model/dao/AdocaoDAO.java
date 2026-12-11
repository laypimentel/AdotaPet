package model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Adocao;
import model.Animal;
import model.Pessoa;
import model.conexao.Conexao;

public class AdocaoDAO {

	/** O animal e a pessoa já precisam estar no banco. Preenche o id gerado no objeto. */
	public void inserir(Adocao a) throws SQLException {
		String sql = "INSERT INTO adocao (data, status, pm_avaliacao, id_animal, cpf_pessoa) "
				+ "VALUES (?, ?, ?, ?, ?) RETURNING id_adocao";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				if (a.getData() == null) {
					ps.setNull(1, Types.DATE);
				} else {
					ps.setDate(1, Date.valueOf(a.getData()));
				}
				ps.setString(2, a.getStatus());
				ps.setFloat(3, a.getPmAvaliacao());
				ps.setInt(4, a.getAnimal().getIdAnimal());
				ps.setString(5, a.getPessoa().getCpf());
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					a.setIdAdocao(rs.getInt(1));
				}
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/**
	 * Use depois de aprovar, recusar, cancelar, finalizar ou avaliar.
	 * Lembre: aprovar/finalizar/cancelar também mudam o status do ANIMAL, então
	 * chame animalDAO.atualizarStatus(...) junto.
	 */
	public void atualizar(Adocao a) throws SQLException {
		String sql = "UPDATE adocao SET status = ?, pm_avaliacao = ? WHERE id_adocao = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, a.getStatus());
				ps.setFloat(2, a.getPmAvaliacao());
				ps.setInt(3, a.getIdAdocao());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/** Útil quando uma aprovação recusa automaticamente as outras solicitações (várias de uma vez, numa transação). */
	public void atualizarVarias(List<Adocao> adocoes) throws SQLException {
		Conexao conexao = new Conexao();
		Connection con = obter(conexao);
		try {
			con.setAutoCommit(false);
			try (PreparedStatement ps = con
					.prepareStatement("UPDATE adocao SET status = ?, pm_avaliacao = ? WHERE id_adocao = ?")) {
				for (Adocao a : adocoes) {
					ps.setString(1, a.getStatus());
					ps.setFloat(2, a.getPmAvaliacao());
					ps.setInt(3, a.getIdAdocao());
					ps.addBatch();
				}
				ps.executeBatch();
			}
			con.commit();
		} catch (SQLException e) {
			con.rollback();
			throw e;
		} finally {
			conexao.fecharConexao();
		}
	}

	public void remover(int idAdocao) throws SQLException {
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM adocao WHERE id_adocao = ?")) {
				ps.setInt(1, idAdocao);
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/**
	 * Carregue ANTES as pessoas e os animais. Cada adoção é ligada ao animal e à
	 * pessoa (animal.getAdocoes() e pessoa.getAdocoes() ficam preenchidos).
	 */
	public List<Adocao> listar(List<Animal> animais, List<Pessoa> pessoas) throws SQLException {
		Map<Integer, Animal> animaisPorId = new HashMap<>();
		for (Animal a : animais) animaisPorId.put(a.getIdAnimal(), a);
		Map<String, Pessoa> pessoasPorCpf = new HashMap<>();
		for (Pessoa p : pessoas) pessoasPorCpf.put(p.getCpf(), p);

		String sql = "SELECT id_adocao, data, status, pm_avaliacao, id_animal, cpf_pessoa "
				+ "FROM adocao ORDER BY id_adocao";
		List<Adocao> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Animal animal = animaisPorId.get(rs.getInt("id_animal"));
					Pessoa pessoa = pessoasPorCpf.get(rs.getString("cpf_pessoa"));
					if (animal == null || pessoa == null) continue; // dado órfão: ignora
					Date d = rs.getDate("data");
					Adocao adocao = new Adocao(rs.getInt("id_adocao"), d == null ? null : d.toLocalDate(),
							rs.getString("status"), rs.getFloat("pm_avaliacao"), animal, pessoa);
					animal.adicionarAdocao(adocao);
					pessoa.adicionarAdocao(adocao);
					lista.add(adocao);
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
