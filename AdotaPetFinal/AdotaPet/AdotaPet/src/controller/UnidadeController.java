package controller;

import java.sql.SQLException;

import model.Adocao;
import model.Animal;
import model.Unidade;
import model.dao.UnidadeDAO;

public class UnidadeController {

	private static UnidadeController instancia;
	private Unidade unidade;

	private UnidadeController() {
		try {
			// pega a unidade que já existe no banco (ou cria a primeira)
			unidade = new UnidadeDAO().buscarOuCriar();
		} catch (SQLException e) {
			throw new IllegalStateException("Erro ao carregar a unidade: " + e.getMessage(), e);
		}
	}

	public static UnidadeController getInstance() {
		if (instancia == null) {
			instancia = new UnidadeController();
		}
		return instancia;
	}

	public Unidade getUnidade() {
		return unidade;
	}

	public String gerarRelatorio() {
		unidade.atualizarEstatisticas();
		int disponiveis = 0;
		int emTeste = 0;
		int indisponiveis = 0;
		int adotados = 0;
		for (Animal a : unidade.consultarAnimais()) {
			if (a.getStatus().equals("Disponível")) {
				disponiveis++;
			} else if (a.getStatus().equals("Em teste")) {
				emTeste++;
			} else if (a.getStatus().equals("Indisponível")) {
				indisponiveis++;
			} else {
				adotados++;
			}
		}
		int pendentes = 0;
		for (Adocao a : unidade.consultarAdocoes()) {
			if (a.getStatus().equals("Solicitada")) {
				pendentes++;
			}
		}
		return "Unidade " + unidade.getIdUnidade()
				+ "\nAnimais cadastrados: " + unidade.getTotalAnimais()
				+ "\nDisponíveis: " + disponiveis
				+ "\nEm teste: " + emTeste
				+ "\nIndisponíveis: " + indisponiveis
				+ "\nAdotados: " + adotados
				+ "\nAdoções finalizadas: " + unidade.getTotalAdocao()
				+ "\nSolicitações pendentes: " + pendentes;
	}
}
