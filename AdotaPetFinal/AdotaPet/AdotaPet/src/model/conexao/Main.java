package model.conexao;

public class Main {

    public static void main(String[] args) {

        Conexao conexao = new Conexao();

        if (conexao != null) {
            System.out.println("AdotaPet conectado ao PostgreSQL!");
        }
    }
}
