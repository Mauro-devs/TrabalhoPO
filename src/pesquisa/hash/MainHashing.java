package pesquisa.hash;


import ordenacao.Reserva;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MainHashing {
    public static void main(String[] args) {

        //Definição do diretório padrão
        String diretorioBase = "src/Arquivos de Teste/";

        //Lista para armazenar os nomes dos arquivos lido do caminho diretorioBase
        List<String> nomeArquivos = lerNomesArquivosTxt(diretorioBase);


        //Caso seja vazio encerra o programa
        if (nomeArquivos.isEmpty()) {
            System.out.println("Nenhum arquivo de reserva encontrado!");
            return;
        }


        //Caminho para os registros que serão utilizados na pesquisa
        String caminhoBusca = diretorioBase + "nome.txt";

        //Lista que armazena os nomes lidos do arquivo de pesquisa
        List<String> registrosBusca = new ArrayList<>();



        System.out.println("\nInício do Processamento de Arquivos - HASHING ENCADEADO");
        String diretorioSaida = "src/pesquisa/pesquisaHashing/";

        //Caso não exista o diretório de saída, é criado
        criarDiretorioSeNaoExistir(diretorioSaida);

        //Número de execuções para repetição
        int numExecucoes = 5;

        //Lê os arquivos com nome
        lerArquivoNomes(caminhoBusca, registrosBusca);
        //Loop para iterar sobre cada arquivo para formatação dos arquivos de saída
        for (String nomeArquivoEntrada : nomeArquivos) {

            String caminhoCompletoEntrada = diretorioBase + nomeArquivoEntrada;

            //Declaração da variável com nomeBase do arquivo de leitura
            String nomeBase = nomeArquivoEntrada
                    .replace("Reserva", "")
                    .replace(".txt", "");

            //Remove o prefixo numérico com esse regex
            String tipoOrd = nomeBase.replaceFirst("^\\d+", "");

            //Altera o número por string vazia\
            String numReg = nomeBase.replace(tipoOrd, "");

            //Cria o nome do arquivo de resultado da pesquisa de acordo com o regex
            String nomeArquivoPesquisa = "PESQUISA_HASHING" + numReg + "_" + tipoOrd + ".txt";


            System.out.println("\n----------------------------------------");
            System.out.println("Processando arquivo: " + nomeArquivoEntrada);


            double tempoTotal = 0;

            Map<String, List<Reserva>> resultadosUltimaExecucao = null;


            // Loop que le cada arquivo
            for(int i = 0; i < numExecucoes; i++){
                double tempoInicialProcessamento = System.currentTimeMillis();
                List<Reserva> listRegistros = new ArrayList<>();


                //Lê os arquivos com as reservas
                lerArquivo(caminhoCompletoEntrada, listRegistros);

                // Instancia a Tabela Hash Encadeada
                TabelaHashEncadeada tabelaHash = new TabelaHashEncadeada(listRegistros.size());

                // Loop para inserção de cada registro na Tabela Hash
                for (Reserva registro : listRegistros) {
                    tabelaHash.inserir(registro);
                }

                //Cria a estrutura para armazenar os resultados desta execução
                Map<String, List<Reserva>> resultadosDaExecucao = new HashMap<>();
                for (String registroBusca : registrosBusca) {
                    resultadosDaExecucao.put(registroBusca, new ArrayList<>());
                }


                //Inicia a pesquisa na TabelaHashEncadeada
                for(String nomeBusca: registrosBusca){
                    List<Reserva> resultado = tabelaHash.buscarTodasReservas(nomeBusca);

                    if(!resultado.isEmpty()){
                        resultadosDaExecucao.get(nomeBusca).addAll(resultado);
                    }
                }


                //Salva o resultado da última execução
                if (i == numExecucoes - 1) {
                    resultadosUltimaExecucao = resultadosDaExecucao;
                }

                double tempoFinal = System.currentTimeMillis();

                tempoTotal += (tempoFinal - tempoInicialProcessamento);
            }


            // Formata os arquivos de saída da pesquisa
            if (resultadosUltimaExecucao != null) {
                guardarResultadoFormatado(
                        resultadosUltimaExecucao,
                        diretorioSaida,
                        nomeArquivoPesquisa,
                        numExecucoes,
                        nomeArquivoEntrada
                );
            }


            double tempoMedioPesquisa = tempoTotal/5;

            System.out.printf("Tempo médio Pesquisa:%.2f ms\n",tempoMedioPesquisa);



        }
    }

    /*
    * Método para guardar o resultado da pesquisa em um arquivo txt
    *
    * @param resultados, Map simulando um dicionário para formatação do txt
    * @param caminhoPasta, Caminho final que o arquivo será gravado
    * @param nomeArquivo, Nome que o arquivo de saída irá receber
    * @param tempoMedio, Tempo médio da pesquisa
    * @param numExecucoes, Quantidade de execuções da pesquisa
    * @param arqEntrada, Arquivo referente a linha atual
    *
    * @return void
    * */
    public static void guardarResultadoFormatado(
            Map<String, List<Reserva>> resultados,
            String caminhoPasta,
            String nomeArquivo,
            int numExecucoes,
            String arqEntrada
    ) {

        String caminhoCompleto = caminhoPasta + nomeArquivo;
        try (
                FileWriter fw = new FileWriter(caminhoCompleto);
                BufferedWriter bw = new BufferedWriter(fw)
        ) {
            bw.write("Estrutura: HASHING ENACADEADO (Implementação Manual)");
            bw.newLine();
            bw.write("Arquivo de Entrada: " + arqEntrada);
            bw.newLine();
            bw.write("Número de execuções: " + numExecucoes);
            bw.newLine();
            bw.write("Resultados da Pesquisa:");
            bw.newLine();

            bw.newLine();

            //Separa as reservas encontradas e não encontradas da pesquisa
            List<String> encontrados = new ArrayList<>();
            List<String> naoEncontrados = new ArrayList<>();

            //Iteração para formatar a saída com os encontrados acima dos não encontrados no txt
            for (Map.Entry<String, List<Reserva>> entry : resultados.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    encontrados.add(entry.getKey());
                } else {
                    naoEncontrados.add(entry.getKey());
                }
            }

            //Concatena as listas (Encontrados + Não Encontrados)
            List<String> saidaOrdenada = new ArrayList<>();

            //Adiciona em saidaOrdenada as duas listas
            saidaOrdenada.addAll(encontrados);
            saidaOrdenada.addAll(naoEncontrados);

            //Variável apenas para formatação de espaço
            boolean primeiro = true;

            // Loop para escrita dos resultados
            for (String nomeBusca : saidaOrdenada) {
                if (!primeiro) {
                    //Espaço a partir da segunda iteração
                    bw.newLine();
                }
                primeiro = false;

                //Retorna as reservas que batem com o nome informado para lista
                List<Reserva> registrosEncontrados = resultados.get(nomeBusca);

                //Armazena a quantidade total de reservas da pessoa
                int totalReservas = registrosEncontrados.size();

                //Escreve o nome da pessoa
                bw.write("NOME: " + nomeBusca);
                bw.newLine();

                if (totalReservas > 0) {

                    // Loop que itera sobre cada registro para formatar a saída da(s) reservas da pessoa
                    for (int i = 0; i<totalReservas; i++) {

                        //Divide o registro da reserva em partes
                        Reserva r =  registrosEncontrados.get(i);

                            bw.newLine();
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
                    continue;
                }

                bw.newLine();
                bw.write("Total de reservas: " + totalReservas);
                bw.newLine();
                bw.write("------------------");
            }


            System.out.println(" -> Resultados da pesquisa salvos em: " + caminhoCompleto);
        } catch (IOException e) {
            System.err.println("Erro ao escrever o arquivo de resultados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*
    * Método que realiza a leitura do arquivo de nomes
    *
    * @param nomeArquivo: O nome do arquivo que terá os nomes
    * @param list: Lista que deverá ser preenchida com os nomes
    *
    * @return void
    * */
    public static void lerArquivo(String nomeArquivo, List<Reserva> list){
        try (
                FileReader fr = new FileReader(nomeArquivo);
                BufferedReader br = new BufferedReader(fr)
        ) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if(!linha.trim().isEmpty()){
                    list.add(new Reserva(linha));
                }

            }
        } catch (IOException e) {
            System.err.println("Erro de leitura para: " + nomeArquivo);
        }
    }

    /*
    * Método para caso o diretório não exista, criá-lo
    *
    * @param caminho: Caminho onde será verificado e caso necessário criado o diretório
    *
    * @return void
    * */
    public static void criarDiretorioSeNaoExistir(String caminho) {
        //Instancia um novo arquivo com o caminho fornecido
        File dir = new File(caminho);

        //Verifica a existência, caso retorne false, cria o diretório
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                System.out.println(" -> Diretório criado: " + caminho);
            } else {
                System.err.println(" -> FALHA ao criar o diretório: " + caminho);
            }
        }
    }


    /*
    * Método para ler os nomes dos arquivos das reservas txt
    *
    * @param diretorio, Diretório onde os arquivos de reserva se encontram
    *
    * @return List, Retorna uma lista com os nomes dos arquivos de reservas
    * */
    public static List<String> lerNomesArquivosTxt(String diretorio){
        List<String> nomesArquivos = new ArrayList<>();

        //Transforma o caminho passado em um objeto Path
        Path dirPath = Paths.get(diretorio);

        //Verifica se o diretório é válido
        if(!Files.isDirectory(dirPath)){
            System.err.println("Erro ao encontrar diretório");
            return nomesArquivos;
        }

        /*
         * Aqui é utilizado o DirectoryStream para fazer o carregamento dos arquivos txt somente quando o loop necessitar
         * tornando assim o processamento melhor.
         *
         * A segunda parte cria um diretório no sistema no caminho especificado e com terminação .txt
         * */
        try(DirectoryStream<Path> stream = Files.newDirectoryStream(dirPath, "*.txt")){

            //Itera sobre cada arquivo e adiciona o nome na lista de nomes
            for(Path entry : stream){

                //Verifica se o nome do arquivo começa com "Reserva" para que possa adicionar na lista de nomesArquivos
                if(entry.getFileName().toString().startsWith("Reserva")){
                    nomesArquivos.add(entry.getFileName().toString());
                }
            }
        }
        catch (IOException e){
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