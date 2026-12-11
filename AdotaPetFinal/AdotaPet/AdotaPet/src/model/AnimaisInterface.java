package model;


public interface AnimaisInterface {
	
    public void atualizarDados(String nome, String descricao, String sexo, String raca, int idade) ;
    
    public void alterarStatus(String status) ;

    public boolean consultarDisponibilidade() ;

    public void atualizarFoto(String foto) ;

    public void adicionarAplicacaoVacina(AplicacaoVacina aplicacao);

    public void adicionarAdocao(Adocao adocao);

}