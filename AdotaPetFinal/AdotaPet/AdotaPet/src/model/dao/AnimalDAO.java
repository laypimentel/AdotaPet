package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Animal;
import model.Cao;
import model.Gato;
import model.Porte;
import model.Temperamento;
import model.conexao.Conexao;

/**
 * Funciona com as tabelas: animal (dados comuns) + cao (porte) + gato (temperamento).
 * Cada operação que mexe em mais de uma tabela roda numa transação (tudo ou nada).
 */
public class AnimalDAO {

	/** Insere em animal e depois em cao/gato. Preenche o id gerado no objeto. */
	public void inserir(Animal a, int idUnidade) throws SQLException {
		String sqlAnimal = "INSERT INTO animal (nome, descricao, foto, sexo, raca, idade, status, id_unidade) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_animal";
		Conexao conexao = new Conexao();
		Connection con = obter(conexao);
		try {
			con.setAutoCommit(false);
			try (PreparedStatement ps = con.prepareStatement(sqlAnimal)) {
				ps.setString(1, a.getNome());
				ps.setString(2, a.getDescricao());
				ps.setString(3, a.getFoto());
				ps.setString(4, a.getSexo());
				ps.setString(5, a.getRaca());
				ps.setInt(6, a.getIdade());
				ps.setString(7, a.getStatus());
				ps.setInt(8, idUnidade);
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					a.setIdAnimal(rs.getInt(1));
				}
			}
			salvarEspecie(con, a, true);
			con.commit();
		} catch (SQLException e) {
			con.rollback();
			throw e;
		} finally {
			conexao.fecharConexao();
		}
	}

	public void atualizar(Animal a) throws SQLException {
		String sql = "UPDATE animal SET nome = ?, descricao = ?, foto = ?, sexo = ?, raca = ?, "
				+ "idade = ?, status = ? WHERE id_animal = ?";
		Conexao conexao = new Conexao();
		Connection con = obter(conexao);
		try {
			con.setAutoCommit(false);
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, a.getNome());
				ps.setString(2, a.getDescricao());
				ps.setString(3, a.getFoto());
				ps.setString(4, a.getSexo());
				ps.setString(5, a.getRaca());
				ps.setInt(6, a.getIdade());
				ps.setString(7, a.getStatus());
				ps.setInt(8, a.getIdAnimal());
				ps.executeUpdate();
			}
			salvarEspecie(con, a, false);
			con.commit();
		} catch (SQLException e) {
			con.rollback();
			throw e;
		} finally {
			conexao.fecharConexao();
		}
	}

	/** Só o status (usado em alterarStatus, aprovar adoção etc.). */
	public void atualizarStatus(int idAnimal, String status) throws SQLException {
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement("UPDATE animal SET status = ? WHERE id_animal = ?")) {
				ps.setString(1, status);
				ps.setInt(2, idAnimal);
				ps.executeUpdate();
			}
		} finally {
			conexao.fecharConexao();
		}
	}

	/**
	 * adocao e aplicacao_vacina não têm ON DELETE CASCADE no seu SQL, então
	 * apago elas primeiro. cao/gato caem sozinhas pelo CASCADE.
	 */
	public void remover(int idAnimal) throws SQLException {
		Conexao conexao = new Conexao();
		Connection con = obter(conexao);
		try {
			con.setAutoCommit(false);
			String[] sqls = {
				"DELETE FROM adocao WHERE id_animal = ?",
				"DELETE FROM aplicacao_vacina WHERE id_animal = ?",
				"DELETE FROM animal WHERE id_animal = ?"
			};
			for (String sql : sqls) {
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setInt(1, idAnimal);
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

	public List<Animal> listar() throws SQLException {
		String sql = "SELECT a.id_animal, a.nome, a.descricao, a.foto, a.sexo, a.raca, a.idade, a.status, "
				+ "c.porte, g.temperamento "
				+ "FROM animal a "
				+ "LEFT JOIN cao c ON c.id_animal = a.id_animal "
				+ "LEFT JOIN gato g ON g.id_animal = a.id_animal "
				+ "ORDER BY a.id_animal";
		List<Animal> lista = new ArrayList<>();
		Conexao conexao = new Conexao();
		try {
			Connection con = obter(conexao);
			try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Animal a;
					String porte = rs.getString("porte");
					if (porte != null) {
						a = new Cao(rs.getInt("id_animal"), rs.getString("nome"), rs.getString("descricao"),
								rs.getString("foto"), rs.getString("sexo"), rs.getString("raca"),
								rs.getInt("idade"), Porte.valueOf(porte));
					} else {
						String temp = rs.getString("temperamento");
						a = new Gato(rs.getInt("id_animal"), rs.getString("nome"), rs.getString("descricao"),
								rs.getString("foto"), rs.getString("sexo"), rs.getString("raca"),
								rs.getInt("idade"), temp == null ? null : Temperamento.valueOf(temp));
					}
					a.setStatus(rs.getString("status"));
					lista.add(a);
				}
			}
		} finally {
			conexao.fecharConexao();
		}
		return lista;
	}

	// INSERT (novo) ou UPDATE na tabela cao/gato conforme o tipo do animal.
	private void salvarEspecie(Connection con, Animal a, boolean novo) throws SQLException {
		String sql;
		String valor;
		if (a instanceof Cao) {
			sql = novo ? "INSERT INTO cao (porte, id_animal) VALUES (?, ?)"
					: "UPDATE cao SET porte = ? WHERE id_animal = ?";
			Porte p = ((Cao) a).getPorte();
			valor = p == null ? null : p.name();
		} else {
			sql = novo ? "INSERT INTO gato (temperamento, id_animal) VALUES (?, ?)"
					: "UPDATE gato SET temperamento = ? WHERE id_animal = ?";
			Temperamento t = ((Gato) a).getTemperamento();
			valor = t == null ? null : t.name();
		}
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, valor);
			ps.setInt(2, a.getIdAnimal());
			ps.executeUpdate();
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
