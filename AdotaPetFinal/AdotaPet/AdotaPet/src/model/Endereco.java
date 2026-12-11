package model;

public class Endereco {
    private String cep;
    private String cidade;
    private String logradouro;
    private String bairro;
    private TipoImovel tipoImovel;

    public enum TipoImovel{
    	CASATERREA,
    	APARTAMENTO,
    	AREARURAL;
    	
    }
    public Endereco() {
    }

    
    public Endereco(String cep, String cidade, String logradouro,
                    String bairro, TipoImovel tipoImovel) {
    	setCep(cep);
    	setCidade(cidade);
    	setLogradouro(logradouro);
    	setBairro(bairro);
    	setTipoImovel(tipoImovel);
    }

    public void cadastrarEndereco() {
        // Cadastro persistente será realizado pela camada de controle.
    }

    public void atualizarEndereco() {
        // Atualização realizada pelos setters.
    }

    public Endereco consultarEndereco() {
        return this;
    }

    public String consultarEnderecoCompleto() {
        return logradouro + ", " + bairro + ", " + cidade + " - CEP: " + cep
                + " ( " + tipoImovel + " )";
    }

    @Override
    public String toString() {
        return consultarEnderecoCompleto();
    }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    
    public TipoImovel getTipoImovel() { return tipoImovel; }
    public void setTipoImovel(TipoImovel tipoImovel) { this.tipoImovel = tipoImovel; }
}
