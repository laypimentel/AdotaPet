package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Endereco;
import model.Endereco.TipoImovel;
import model.conexao.Conexao;

/**
 * A classe Endereco não tem id, então o DAO devolve o id_endereco no inserir()
 * e recebe esse id nos outros métodos. Guarde o id onde for ligar o endereço
 * (ex.: uma coluna id_endereco em pessoa, se um dia você criar essa ligação).
 */
public class EnderecoDAO {

	/** Insere e devolve o id_endereco gerado. */
	public int inserir(Endereco e) throws SQLException {
		String sql = "INSERT INTO endereco (cep, cidade, logradouro, bairro, tipo_imovel) "
				+ "VALUES (?, ?, ?, ?, ?) RETURNING id_endereco";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				preencher(ps, e);
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					return rs.getInt(1);
				}
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public void atualizar(int idEndereco, Endereco e) throws SQLException {
		String sql = "UPDATE endereco SET cep = ?, cidade = ?, logradouro = ?, bairro = ?, tipo_imovel = ? "
				+ "WHERE id_endereco = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				preencher(ps, e);
				ps.setInt(6, idEndereco);
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public void remover(int idEndereco) throws SQLException {
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM endereco WHERE id_endereco = ?")) {
				ps.setInt(1, idEndereco);
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/** Devolve null se não existir. */
	public Endereco buscar(int idEndereco) throws SQLException {
		String sql = "SELECT cep, cidade, logradouro, bairro, tipo_imovel FROM endereco WHERE id_endereco = ?";
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, idEndereco);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() ? montar(rs) : null;
				}
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	public List<Endereco> listar() throws SQLException {
		String sql = "SELECT cep, cidade, logradouro, bairro, tipo_imovel FROM endereco ORDER BY id_endereco";
		List<Endereco> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		} finally {
			conexao.fecharConexao();
		}
		return lista;
	}

	private void preencher(PreparedStatement ps, Endereco e) throws SQLException {
		ps.setString(1, e.getCep());
		ps.setString(2, e.getCidade());
		ps.setString(3, e.getLogradouro());
		ps.setString(4, e.getBairro());
		ps.setString(5, e.getTipoImovel() == null ? null : e.getTipoImovel().name());
	}

	private Endereco montar(ResultSet rs) throws SQLException {
		String tipo = rs.getString("tipo_imovel");
		return new Endereco(rs.getString("cep"), rs.getString("cidade"), rs.getString("logradouro"),
				rs.getString("bairro"), tipo == null ? null : TipoImovel.valueOf(tipo));
	}

	private Connection obter(Conexao conexao) throws SQLException {
		Connection con = conexao.getConexao();
		if (con == null) {
			throw new SQLException("Não foi possível conectar ao banco de dados.");
		}
		return con;
	}
}
