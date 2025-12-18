import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConversorDeMoedas {

    // !! IMPORTANTE: Substitua pela sua chave de API real da ExchangeRate-API.com !!
    private static final String API_KEY = "SUA_CHAVE_DE_API_AQUI";
    private static final String API_BASE_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/pair/";
    private static final Path CAMINHO_LOG = Paths.get("historico_de_conversoes.log");

    // Recurso 1: Histórico de Conversões
    private static final List<Conversao> historicoDeConversoes = new ArrayList<>();

    // Recurso 2: Mapa para opções de conversão (mais flexível que um switch)
    private static final Map<Integer, String[]> opcoesDeConversao = new LinkedHashMap<>();

    // Record para estruturar os dados da conversão
    public record Conversao(double valorOriginal, String moedaOrigem, double valorConvertido, String moedaDestino, String dataHora) {}

    public static void main(String[] args) {
        // Inicializa as opções de conversão
        inicializarOpcoesDeConversao();

        Scanner scanner = new Scanner(System.in);
        boolean continuar = true;

        System.out.println("****************************************************");
        System.out.println("*     Bem-vindo ao Conversor de Moedas em Java     *");
        System.out.println("****************************************************");

        while (continuar) {
            exibirMenu();
            try {
                System.out.print("Escolha uma opção: ");
                int escolha = scanner.nextInt();

                if (escolha == opcoesDeConversao.size() + 1) {
                    System.out.println("Saindo do conversor. Obrigado por usar!");
                    continuar = false;
                    continue;
                }

                // Recurso 2: Busca as moedas no mapa em vez de usar um switch
                String[] moedas = opcoesDeConversao.get(escolha);
                if (moedas == null) {
                    System.out.println("Opção inválida! Por favor, escolha uma opção do menu.");
                    continue;
                }

                System.out.print("Digite o valor que deseja converter: ");
                double valor = scanner.nextDouble();

                String moedaOrigem = moedas[0];
                String moedaDestino = moedas[1];

                // Chama o método para buscar a taxa de câmbio e converter o valor
                converterMoeda(valor, moedaOrigem, moedaDestino);

            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida! Por favor, digite apenas números.");
                scanner.nextLine(); // Limpa o buffer do scanner
            } catch (Exception e) {
                System.err.println("Ocorreu um erro inesperado: " + e.getMessage());
            }
        }

        scanner.close();
    }

    /**
     * Inicializa o mapa com as opções de conversão.
     */
    private static void inicializarOpcoesDeConversao() {
        opcoesDeConversao.put(1, new String[]{"USD", "BRL"}); // Dólar -> Real
        opcoesDeConversao.put(2, new String[]{"BRL", "USD"}); // Real -> Dólar
        opcoesDeConversao.put(3, new String[]{"USD", "ARS"}); // Dólar -> Peso Argentino
        opcoesDeConversao.put(4, new String[]{"ARS", "USD"}); // Peso Argentino -> Dólar
        opcoesDeConversao.put(5, new String[]{"BRL", "COP"}); // Real -> Peso Colombiano
        opcoesDeConversao.put(6, new String[]{"COP", "BRL"}); // Peso Colombiano -> Real
        // Adicionando mais moedas
        opcoesDeConversao.put(7, new String[]{"EUR", "BRL"}); // Euro -> Real
        opcoesDeConversao.put(8, new String[]{"BRL", "EUR"}); // Real -> Euro
        opcoesDeConversao.put(9, new String[]{"USD", "JPY"}); // Dólar -> Iene Japonês
    }

    /**
     * Exibe o menu de opções para o usuário, lendo do mapa de opções.
     */
    public static void exibirMenu() {
        System.out.println("\n--- Menu de Conversão ---");
        opcoesDeConversao.forEach((opcao, moedas) ->
                System.out.printf("%d. %s (%s) -> %s (%s)%n", opcao, getNomeMoeda(moedas[0]), moedas[0], getNomeMoeda(moedas[1]), moedas[1])
        );
        System.out.printf("%d. Ver Histórico de Conversões%n", opcoesDeConversao.size() + 1);
        System.out.printf("%d. Sair%n", opcoesDeConversao.size() + 2);
        System.out.println("-------------------------");
    }

    /**
     * Retorna o nome completo da moeda baseado no código.
     */
    private static String getNomeMoeda(String codigo) {
        return switch (codigo) {
            case "USD" -> "Dólar Americano";
            case "BRL" -> "Real Brasileiro";
            case "ARS" -> "Peso Argentino";
            case "COP" -> "Peso Colombiano";
            case "EUR" -> "Euro";
            case "JPY" -> "Iene Japonês";
            default -> codigo;
        };
    }

    /**
     * Exibe o histórico de conversões realizadas na sessão atual.
     */
    private static void exibirHistorico() {
        if (historicoDeConversoes.isEmpty()) {
            System.out.println("\nNenhuma conversão realizada ainda.");
            return;
        }

        System.out.println("\n--- Histórico de Conversões ---");
        for (Conversao c : historicoDeConversoes) {
            System.out.printf("[%s] %.2f %s -> %.2f %s%n",
                    c.dataHora(), c.valorOriginal(), c.moedaOrigem(),
                    c.valorConvertido(), c.moedaDestino());
        }
        System.out.println("-----------------------------");
    }

    /**
     * Registra uma conversão em um arquivo de log.
     * @param conversao A conversão a ser registrada.
     */
    private static void registrarConversaoEmArquivo(Conversao conversao) {
        try {
            String logEntry = String.format("[%s] %s,%s,%.4f,%.2f,%.2f%n",
                    conversao.dataHora(),
                    conversao.moedaOrigem(),
                    conversao.moedaDestino(),
                    conversao.valorConvertido() / conversao.valorOriginal(), // Taxa
                    conversao.valorOriginal(),
                    conversao.valorConvertido());

            Files.writeString(CAMINHO_LOG, logEntry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Não foi possível escrever no arquivo de log: " + e.getMessage());
        }
    }

    /**
     * Busca a taxa de câmbio na API, realiza o cálculo, exibe o resultado e atualiza o histórico.
     */
    public static void converterMoeda(double valor, String moedaOrigem, String moedaDestino) {
        try {
            String url = API_BASE_URL + moedaOrigem + "/" + moedaDestino;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("Erro: A requisição à API falhou com o código: " + response.statusCode());
                return;
            }

            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(response.body(), JsonObject.class);

            if (jsonObject.get("result").getAsString().equals("success")) {
                double taxaConversao = jsonObject.get("conversion_rate").getAsDouble();
                double valorConvertido = valor * taxaConversao;

                System.out.printf("Valor %.2f [%s] equivale a %.2f [%s]%n",
                        valor, moedaOrigem, valorConvertido, moedaDestino);

                // Recurso 1 & 3: Adiciona ao histórico e registra no log
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                Conversao novaConversao = new Conversao(valor, moedaOrigem, valorConvertido, moedaDestino, timestamp);
                historicoDeConversoes.add(novaConversao);
                registrarConversaoEmArquivo(novaConversao);

            } else {
                String tipoErro = jsonObject.get("error-type").getAsString();
                System.err.println("Erro ao buscar taxa de câmbio: " + tipoErro);
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("Erro ao se comunicar com a API: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Ocorreu um erro ao processar a conversão: " + e.getMessage());
        }
    }
}