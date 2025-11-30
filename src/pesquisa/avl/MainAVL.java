package pesquisa.avl;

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

public class MainAVL {
    public static void main(String[] args) {

        //Diretorio base
        String diretorioBase = "src/Arquivos de Teste/";

        //Armazena o nome completo de todos os arquivos que encontrar no diretorioBase
        List<String> nomeArquivos = lerNomesArquivosTxt(diretorioBase);

        //Armazena apenas o caminho para o arquivo de nomes utilizados na pesquisa
        String caminhoBusca = diretorioBase + "nome.txt";

        List<String> registrosBusca = new ArrayList<>();

        if(nomeArquivos.isEmpty()){
            System.out.println("Nenhum arquivo de reserva encontrado!");
            return;
        }

        System.out.println("Início do Processamento de Arquivos - AVL");

        // Cria o caminho para o diretório de saída
        String diretorioSaida = "src/pesquisa/pesquisaAvl/";

        //Chamada para criação de um diretório de saída personalizado caso não tenha
        criarDiretorioSeNaoExistir(diretorioSaida);

        int numExecucoes = 5;

        //Lê o arquivo de nomes disponibilizados
        lerArquivoNomes(caminhoBusca, registrosBusca);

        //Loop para iterar em cada registro
        for (String nomeArquivoEntrada : nomeArquivos) {

            //Armazena o caminho completo para o arquivo de entrada
            String caminhoCompletoEntrada = diretorioBase + nomeArquivoEntrada;

            //Esse trecho remove a palavra 'Reserva' do arquivo e a extensão '.txt'
            String nomeBase = nomeArquivoEntrada
                    .replace("Reserva", "")
                    .replace(".txt", "");

            //Armazena apenas o nome do arquivo
            //Utiliza esse regex para retirar os número da String nomeBase e retornar apenas o nome
            String tipoOrd = nomeBase.replaceFirst("^\\d+", "");

            //Utiliza o resultado da operação acima para retornar apenas o número do arquivo
            String numReg = nomeBase.replace(tipoOrd, "");


            //Formata o título do arquivo txt
            String nomeArquivoPesquisa = "PESQUISA_AVL" + numReg + "_" + tipoOrd + ".txt";

            System.out.println("\n----------------------------------------");
            System.out.println("Processando arquivo: " + nomeArquivoEntrada);

            //Adicionar no Map para formatação da saída
            Map<String, List<Reserva>> resultadosUltimaExecucao = null;

            double tempoTotal = 0;
            //Loop para executar 5 vezes seguidas
            for(int i = 0; i < numExecucoes; i++) {
                List<Reserva> listRegistros = new ArrayList<>();

                //Inicia a contagem do tempo de execução para cada iteracao
                double tempoInicial = System.currentTimeMillis();

                //Lê o arquivo de reservas
                lerArquivo(caminhoCompletoEntrada, listRegistros);

                ArvoreAvl arvore = new ArvoreAvl();

                //Insere cada registro na árvore AVL
                for (Reserva registro : listRegistros) {
                    arvore.inserir(registro);
                }

                //Criação do Map para formatar a saída do txt
                Map<String, List<Reserva>> resultadosDaExecucao = new HashMap<>();

                //Loop para inserir no Map cada registro de reserva
                for (String registroBusca : registrosBusca) {
                    resultadosDaExecucao.put(registroBusca, new ArrayList<>());
                }

                //Iteração no Map para armazenar na list de resultado o resultado da pesquisa por meio da AVL de todas as reservas
                for(String nomeBusca: registrosBusca){
                    List<Reserva> resultado = arvore.buscarTodasReservas(nomeBusca);

                    if (!resultado.isEmpty()) {
                        resultadosDaExecucao.get(nomeBusca).addAll(resultado);
                    }
                }

                double tempoFinal = System.currentTimeMillis();

                tempoTotal +=(tempoFinal-tempoInicial);



                if (i == numExecucoes - 1) {
                    resultadosUltimaExecucao = resultadosDaExecucao;
                }
            }

            //Guarda o resultado no arquivo txt devidamente formatado pelo Map
            if (resultadosUltimaExecucao != null) {
                guardarResultadoFormatado(
                        resultadosUltimaExecucao,
                        diretorioSaida,
                        nomeArquivoPesquisa,
                        nomeArquivoEntrada
                );
            }

            double tempoMedio = tempoTotal/5;

            System.out.printf("Tempo médio processamento: %.2f ms", tempoMedio);
        }
    }


    /*
    * Método para guardar o resultado da pesquisa devidamente formatado
    *
    * @param resultados, Map para guardar os resultados formatados no txt
    * @param caminhoPasta, Caminho da pasta que será gerada o arquivo de saída
    * @param nomeArquivo, Nome do arquivo formatado para gerar o arquivo de saída
    * @param arqEntrada, Arquivo de onde foi retirado as reservas para pesquisa
    *
    * @return void
    * */
    public static void guardarResultadoFormatado(
            Map<String, List<Reserva>> resultados,
            String caminhoPasta,
            String nomeArquivo,
            String arqEntrada
    ) {

        //Forma o caminho completo para guardar o resultado da pesquisa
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

            List<String> encontrados = new ArrayList<>();
            List<String> naoEncontrados = new ArrayList<>();

            //Iteração sobre o Map para colocar os que foram encontrados no topo
            for (Map.Entry<String, List<Reserva>> entry : resultados.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    encontrados.add(entry.getKey());
                } else {
                    naoEncontrados.add(entry.getKey());
                }
            }

            //Declaração de um Array para armazenar na ordem de encontrados primeiro os registros que foram encontrados na pesquisa
            List<String> saidaOrdenada = new ArrayList<>();
            saidaOrdenada.addAll(encontrados);
            saidaOrdenada.addAll(naoEncontrados);

            boolean primeiro = true;

            //Iteração sobre cada nome que foi adicionado no Array
            for (String nomeBusca : saidaOrdenada) {
                if (!primeiro) {
                    bw.newLine();
                }
                primeiro = false;

                //Armazena os registros de reserva encontrados para o nome atual do loop
                List<Reserva> registrosEncontrados = resultados.get(nomeBusca);
                int totalReservas = registrosEncontrados.size();

                bw.write("NOME: " + nomeBusca);
                bw.newLine();

                //Caso o total de reservas seja maior que 0, escreve no txt de saída cada dado da reserva
                if (totalReservas > 0) {
                    for (int i = 0; i<totalReservas; i++) {
                        Reserva r = registrosEncontrados.get(i);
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

                    //Caso não tenha reserva, é escrito que não possui reserva
                } else {
                    bw.write("NÃO TEM RESERVA");
                    bw.newLine();
                    bw.write("-------------------------------");
                    bw.newLine();
                    continue;
                }

                //Formatação para o final de um nome caso tenha mais de 0 reservas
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


    /*
    * Método para ler o arquivo passado como parâmetro e armazenar na lista o que encontrar
    *
    * @param nomeArquivo, Recebe o caminho completo do arquivo que quer ler
    * @param list, Lista onde os dados resultantes da leitura serão armazenados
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
                list.add(new Reserva(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro de leitura para: " + nomeArquivo);
        }
    }


    /*
    * Método para criar o diretorio no caminho informado caso ele não exista
    *
    * @param caminho, Caminho para procurar e caso não encontre, criar um diretório
    *
    * @return void
    * */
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


    /*
    * Método para ler e retornar os nomes dos arquivos encontrados no diretório passado como parâmetro
    *
    * @param diretorio, Diretorio que o método irá realizar a busca dos arquivos txt
    *
    * @return List, Retorna uma lista dos nomes dos arquivos que irão ser utilizados pelo programa
    * */
    public static List<String> lerNomesArquivosTxt(String diretorio){
        List<String> nomesArquivos = new ArrayList<>();
        Path dirPath = Paths.get(diretorio);
        if(!Files.isDirectory(dirPath)){
            System.err.println("Erro ao encontrar diretório");
            return nomesArquivos;
        }
        try(DirectoryStream<Path> stream = Files.newDirectoryStream(dirPath, "*.txt")){
            for(Path entry : stream){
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