package model;

import java.time.LocalDate;

import model.Endereco.TipoImovel;
import model.Pessoa.QuantEstrelas;




public class App {
    public static void main(String[] args) {

        // 1. Criar uma unidade
        Unidade unidade = new Unidade(1, LocalDate.now());

        // 2. Criar endereço e pessoa
        Endereco endereco = new Endereco(
            "75000-000",
            "Anápolis",
            "Rua das Flores, 123",
            "Centro",
            TipoImovel.CASATERREA
        );

        Pessoa pessoa = new Pessoa(
            "123.456.789-00",
            "maria@email.com",
            "(62) 99999-9999",
            "123456",
            "Maria",
            QuantEstrelas.OTIMO
        );

        // 3. Cadastrar animais
        Cao cao = new Cao(
            1, "Rex", "Cachorro dócil",
            "rex.jpg", "Macho", "Vira-lata", 2, Porte.MEDIO
        );

        Gato gato = new Gato(
            2, "Luna", "Gata tranquila",
            "luna.jpg", "Fêmea", "Siamês", 1, Temperamento.AGRADAVEL
        );

        unidade.cadastrarAnimal(cao);
        unidade.cadastrarAnimal(gato);

        // 4. Cadastrar vacina
        Vacina vacina = new Vacina(
            1, "Antirrábica", "Raiva"
        );

        AplicacaoVacina aplicacao = new AplicacaoVacina(
            LocalDate.now(), "1ª dose", cao, vacina
        );

        aplicacao.registrarAplicacao();

        // 5. Consultar animais
        System.out.println("=== ANIMAIS CADASTRADOS ===");

        for (Animal animal : unidade.consultarAnimais()) {
            System.out.println(animal);
        }

        // 6. Fazer login
        System.out.println("\n=== LOGIN ===");

        boolean login = pessoa.fazerLogin(
            "maria@email.com", "123456"
        );

        System.out.println("Login realizado? " + login);

        // 7. Solicitar adoção
        System.out.println("\n=== ADOÇÃO ===");

        pessoa.solicitarAdocao(cao);

        Adocao adocao = pessoa.consultarAdocoes().get(0);
        adocao.setIdAdocao(1);

        System.out.println("Status: " + adocao.consultarStatus());

        // 8. Aprovar adoção
        unidade.aprovarAdocao(1);

        System.out.println("Após aprovação: " + adocao.consultarStatus());

        // 9. Finalizar adoção
        adocao.finalizarAdocao();

        unidade.atualizarEstatisticas();

        System.out.println("Após finalização: " + adocao.consultarStatus());
        System.out.println("Status do animal: " + cao.getStatus());

        // 10. Consultar histórico de vacinação
        System.out.println("\n=== VACINAS ===");

        for (AplicacaoVacina item : cao.getAplicacoesVacina()) {
            System.out.println(item);
            System.out.println("Vacina: " + item.getVacina().getNomeVacina());
        }

        // 11. Gerar relatório
        System.out.println("\n=== RELATÓRIO ===");

        unidade.gerarRelatorio();

        // 12. Consultar pessoa
        System.out.println("\n=== PESSOA ===");

        System.out.println(pessoa);
        System.out.println(endereco.consultarEnderecoCompleto());
    }
}
