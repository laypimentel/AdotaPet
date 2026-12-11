package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Vacina;
import model.conexao.Conexao;

public class VacinaDAO {

	/** Insere a vacina e preenche o id gerado no objeto. */
	public void inserir(Vacina v) throws SQLException {
		String sql = "INSERT INTO vacina (nome_vacina, doencas_prevenidas) VALUES (?, ?) RETURNING id_vacina";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, v.getNomeVacina());
				ps.setString(2, v.getDoencasPrevenidas());
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					v.setIdVacina(rs.getInt(1));
				}
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public void atualizar(Vacina v) throws SQLException {
		String sql = "UPDATE vacina SET nome_vacina = ?, doencas_prevenidas = ? WHERE id_vacina = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, v.getNomeVacina());
				ps.setString(2, v.getDoencasPrevenidas());
				ps.setInt(3, v.getIdVacina());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/** aplicacao_vacina não tem CASCADE no seu SQL, então apago as aplicações primeiro. */
	public void remover(int idVacina) throws SQLException {
		Conexao conexao = new Conexao();
		Connection con = obter(conexao);
		try {
			con.setAutoCommit(false);
			String[] sqls = {
				"DELETE FROM aplicacao_vacina WHERE id_vacina = ?",
				"DELETE FROM vacina WHERE id_vacina = ?"
			};
			for (String sql : sqls) {
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setInt(1, idVacina);
					ps.executeUpdate();
				}
			}
			con.commit();
		} catch (SQLException e) {
			con.rollback();
			throw e;
		} finally {
			conexao.fecharConexao();
		}
	}

	public List<Vacina> listar() throws SQLException {
		String sql = "SELECT id_vacina, nome_vacina, doencas_prevenidas FROM vacina ORDER BY id_vacina";
		List<Vacina> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(new Vacina(rs.getInt("id_vacina"), rs.getString("nome_vacina"),
							rs.getString("doencas_prevenidas")));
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
