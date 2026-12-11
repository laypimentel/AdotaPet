package model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import model.Unidade;
import model.conexao.Conexao;

public class UnidadeDAO {

	/**
	 * Devolve a primeira unidade do banco. Se a tabela estiver vazia, cria uma.
	 */
	public Unidade buscarOuCriar() throws SQLException {
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			String sql = "SELECT id_unidade, data_criacao FROM unidade ORDER BY id_unidade LIMIT 1";
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Date d = rs.getDate("data_criacao");
					return new Unidade(rs.getInt("id_unidade"), d == null ? LocalDate.now() : d.toLocalDate());
				}
			}
			Unidade nova = new Unidade();
			String insert = "INSERT INTO unidade (data_criacao) VALUES (?) RETURNING id_unidade";
			try (PreparedStatement ps = con.prepareStatement(insert)) {
				ps.setDate(1, Date.valueOf(nova.getDataCriacao()));
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					nova.setIdUnidade(rs.getInt(1));
				}
			}
			return nova;
		} finally {
			conexao.fecharConexao();
		}
	}

	private Connection obter(Conexao conexao) throws SQLException {
		Connection con = conexao.getConexao();
		if (con == null) {
			throw new SQLException("Não foi possível conectar ao banco de dados.");
		}
		return con;
	}
}
