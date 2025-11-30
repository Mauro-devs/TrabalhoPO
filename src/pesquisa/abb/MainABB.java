package pesquisa.abb;

import ordenacao.Reserva;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class MainABB {
    public static void main(String[] args) {
        //Diretorio base
        String diretorioBase = "src/Arquivos de Teste/";

        //Armazena o nome completo de todos os arquivos que encontrar no diretorioBase
        List<String> nomeArquivos = lerNomesArquivosTxt(diretorioBase);

        String caminhoBusca = diretorioBase + "nome.txt";

        List<String> registrosBusca = new ArrayList<>();

        if (nomeArquivos.isEmpty()) {
            System.out.println("Nenhum arquivo de reserva encontrado!");
            return;
        }

        System.out.println("Início do Processamento de Arquivos - ABB");

        lerArquivoNomes(caminhoBusca, registrosBusca);
        if (registrosBusca.isEmpty()) {
            System.err.println("ERRO: Arquivo de busca não encontrado ou vazio em: " + caminhoBusca);
            return;
        }

        // Cria o caminho para o diretório de saida
        String diretorioSaida = "src/pesquisa/pesquisaAbb/";
        criarDiretorioSeNaoExistir(diretorioSaida);

        int numExecucoes = 5;

        for (String nomeArquivoEntrada : nomeArquivos) {
            String caminhoCompletoEntrada = diretorioBase + nomeArquivoEntrada;
            //Remove a palavra "Reserva" e a extensao ".txt"
            String nomeBase = nomeArquivoEntrada
                    .replace("Reserva", "")
                    .replace(".txt", "");

            String tipoOrd = nomeBase.replaceFirst("^\\d+", "");
            String numReg = nomeBase.replace(tipoOrd, "");

            //Formata o titulo do arquivo txt
            String nomeArquivoPesquisa = "PESQUISA_ABB" + numReg + "_" + tipoOrd + ".txt";

            System.out.println("\n------------------------------------------");
            System.out.println("Processando arquivo: " + nomeArquivoEntrada);

            double tempoTotal = 0;
            //Map para formatação de saída
            Map<String, List<Reserva>> resultadosUltimaExecucao = null;

            //Executa 5x seguidas
            for (int i = 0; i < numExecucoes; i++) {
                List<Reserva> listRegistros = new ArrayList<>();

                //Lê o arquivo de reservas
                lerArquivo(caminhoCompletoEntrada, listRegistros);

                ArvoreABB arvore = new ArvoreABB();

                //Inicia o temporizador
                double tempoInicial = System.currentTimeMillis();

                //Loop para inserção de cada registro na ABB
                for (Reserva r : listRegistros) {
                    arvore.inserir(r);
                }

                //Balanciar a árvore
                arvore.balancear();

                //Criação do Map para formatar a saída do txt
                Map<String, List<Reserva>> resultadosDaExecucao = new HashMap<>();

                //Loop para inserir no Map cada registro de reserva
                for (String registroBusca : registrosBusca) {
                    resultadosDaExecucao.put(registroBusca, new ArrayList<>());
                }

                //Itera no Map para armazenar na list do resultado, o resultado da pesquisa
                for (String nomeBusca: registrosBusca) {
                    List<Reserva> resultado = arvore.buscar(nomeBusca);

                    if (!resultado.isEmpty()){
                        resultadosDaExecucao.get(nomeBusca).addAll(resultado);
                    }
                }

                double tempoFinal = System.currentTimeMillis();
                tempoTotal += (tempoFinal - tempoInicial);

                if (i == numExecucoes - 1) {
                    resultadosUltimaExecucao = resultadosDaExecucao;
                }
            }

            //Guarda o resultado no arquivo txt formatado pelo Map
            if (resultadosUltimaExecucao != null) {
                guardarResultadoFormatado(
                        resultadosUltimaExecucao,
                        diretorioSaida,
                        nomeArquivoPesquisa,
                        nomeArquivoEntrada
                );
            }
            double tempoMedio = tempoTotal/numExecucoes;

            System.out.printf("Tempo médio processamento: %.2f ms\n", tempoMedio);
        }
    }

    public static void guardarResultadoFormatado(
            Map<String, List<Reserva>> resultados,
            String caminhoPasta,
            String nomeArquivo,
            String arqEntrada
    ) {
        String caminhoCompleto = caminhoPasta + nomeArquivo;
        try (
                FileWriter fw = new FileWriter(caminhoCompleto);
                BufferedWriter bw = new BufferedWriter(fw)
        ) {
            bw.write("Arquivo de Entrada: " + arqEntrada);
            bw.newLine();
            bw.write("Resultados da Pesquisa:");
            bw.newLine();
            bw.newLine();

            //Separa as reservas encontradas e não encontradas da pesquisa
            List<String> encontrados = new ArrayList<>();
            List<String> naoEncontrados = new ArrayList<>();

            for (Map.Entry<String, List<Reserva>> entry : resultados.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    encontrados.add(entry.getKey());
                } else {
                    naoEncontrados.add(entry.getKey());
                }
            }

            // Concatena as listas (Encontrados + Não Encontrados)
            List<String> saidaOrdenada = new ArrayList<>();
            saidaOrdenada.addAll(encontrados);
            saidaOrdenada.addAll(naoEncontrados);

            boolean primeiro = true;

            // Loop para escrita dos resultados
            for (String nomeBusca : saidaOrdenada) {
                if (!primeiro) {
                    bw.newLine();
                }
                primeiro = false;

                List<Reserva> listaReservas = resultados.get(nomeBusca);
                int totalReservas = listaReservas.size();

                bw.write("NOME " + nomeBusca + ":");
                bw.newLine();
                bw.newLine();

                if (totalReservas > 0) {
                    // Loop que itera sobre cada registro para formatar a saída da pessoa
                    for (int i = 0; i < totalReservas; i++) {
                        Reserva r = listaReservas.get(i);
                        bw.write("Reserva: " + r.getReserva());
                        bw.newLine();
                        bw.write("Voo: " + r.getVoo());
                        bw.newLine();
                        bw.write("Data: " + r.getData());
                        bw.newLine();
                        bw.write("Assento: " + r.getAssento());
                        bw.newLine();
                    }
                } else {
                    bw.write("NÃO TEM RESERVA");
                    bw.newLine();
                    bw.write("-------------------------------");
                    bw.newLine();
                }

                bw.newLine();
                bw.write("TOTAL: " + totalReservas + " reservas");
                bw.newLine();
                bw.write("------------------");
            }

            bw.newLine();

            System.out.println(" -> Resultados da pesquisa salvos em: " + caminhoCompleto);
        } catch (IOException e) {
            System.err.println("Erro ao escrever o arquivo de resultados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lê um arquivo de texto e adiciona cada linha à lista fornecida.
     */
    public static void lerArquivo(String nomeArquivo, List<Reserva> list) {
        try (
                FileReader fr = new FileReader(nomeArquivo);
                BufferedReader br = new BufferedReader(fr)
        ) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    list.add(new Reserva(linha));
                }
            }
        } catch (IOException e) {
            System.err.println("Erro de leitura para: " + nomeArquivo);
        }
    }

    /**
     * Cria um diretório se ele não existir.
     */
    public static void criarDiretorioSeNaoExistir(String caminho) {
        File dir = new File(caminho);
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                System.out.println("Diretório criado: " + caminho);
            } else {
                System.err.println("FALHA ao criar o diretório: " + caminho);
            }
        }
    }

    /**
     * Lê nomes de arquivos .txt que começam com "Reserva" no diretório especificado.
     */
    public static List<String> lerNomesArquivosTxt(String diretorio) {
        List<String> nomesArquivos = new ArrayList<>();
        Path dirPath = Paths.get(diretorio);

        if (!Files.isDirectory(dirPath)) {
            System.err.println("Erro ao encontrar diretório");
            return nomesArquivos;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dirPath, "*.txt")) {
            for (Path entry : stream) {
                if (entry.getFileName().toString().startsWith("Reserva")) {
                    nomesArquivos.add(entry.getFileName().toString());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler os arquivos do diretório");
            e.printStackTrace();
        }

        return nomesArquivos;
    }

    public static void lerArquivoNomes(String nomeArquivo, List<String> list) {
        try (
                FileReader fr = new FileReader(nomeArquivo);
                BufferedReader br = new BufferedReader(fr)
        ) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    list.add(linha.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro de leitura para: " + nomeArquivo);
        }
    }
}