package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pessoa;
import model.Pessoa.QuantEstrelas;
import model.conexao.Conexao;

public class PessoaDAO {

	/** Grava uma pessoa nova (INSERT). */
	public void inserir(Pessoa p) throws SQLException {
		String sql = "INSERT INTO pessoa (cpf, email, telefone, senha, nome, quant_estrelas) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, p.getCpf());
				ps.setString(2, p.getEmail());
				ps.setString(3, p.getTelefone());
				ps.setString(4, p.getSenha()); // já é o hash "salt:hash"
				ps.setString(5, p.getNome());
				ps.setString(6, p.getQuant_estrelas().name());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/** Atualiza as estrelas (ou outros campos que você quiser) de uma pessoa. */
	public void atualizar(Pessoa p) throws SQLException {
		String sql = "UPDATE pessoa SET email = ?, telefone = ?, nome = ?, quant_estrelas = ? WHERE cpf = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, p.getEmail());
				ps.setString(2, p.getTelefone());
				ps.setString(3, p.getNome());
				ps.setString(4, p.getQuant_estrelas().name());
				ps.setString(5, p.getCpf());
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/** Lê todas as pessoas do banco (SELECT). */
	public List<Pessoa> listar() throws SQLException {
		String sql = "SELECT cpf, email, telefone, senha, nome, quant_estrelas FROM pessoa";
		List<Pessoa> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(new Pessoa(
							rs.getString("cpf"),
							rs.getString("email"),
							rs.getString("telefone"),
							rs.getString("senha"),
							rs.getString("nome"),
							QuantEstrelas.valueOf(rs.getString("quant_estrelas"))));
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
