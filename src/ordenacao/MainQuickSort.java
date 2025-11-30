package ordenacao;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MainQuickSort {
    public static void main(String[] args) {
        List<Reserva> list = new ArrayList<>();

        String diretorioBase = "src/Arquivos de Teste/";

        //Armazena em uma lista o nome dos arquivos de teste
        List<String> nomeArquivos = lerNomesArquivosTxt(diretorioBase);

        //Caso não encontre nenhum arquivo .txt no diretório passado
        if (nomeArquivos.isEmpty()) {
            System.out.println("Nenhum arquivo .txt encontrado!");
            return;
        }

        System.out.println("Início do Processamento de Arquivos");

        //Iteração sobre cada nome de arquivo
        for (String nomeArquivo : nomeArquivos) {

            //Monta o caminho completo para o arquivo atual da iteração
            String caminhoCompletoEntrada = diretorioBase + nomeArquivo;

            String nomeBase = nomeArquivo
                    .replace("Reserva", "")
                    .replace(".txt", "");

            String diretorioSaida = "src/ordenacao/quickOrdenado/";
            String nomeArquivoSaida = "Quick" + nomeBase + "_ord.txt";

            System.out.println("\n----------------------------------------");
            System.out.println("Processando arquivo: " + nomeArquivo);
            System.out.println("Destino: " + diretorioSaida);

            //Cria o diretório para armazenar a ordenação caso não exista
            criarDiretorioSeNaoExistir(diretorioSaida);

            int numExecucoes = 5;
            double tempoTotal = 0;

            //Usamos uma lista temporária para armazenar a última ordenação completa
            List<Reserva> listaOrdenadaFinal = new ArrayList<>();

            //Interação para realizar a ordenação por 5 vezes
            for(int i = 0; i < 5; i++){

                //Limpa a lista para cada iteração para não concatenar arquivos
                list.clear();

                //Inicia a contagem de tempo para ordenação
                double tempoInicial = System.currentTimeMillis();

                //Chamada de método para realizar a leitura do arquivo e armazenar na list
                lerArquivo(caminhoCompletoEntrada, list);

                //Chamada do método de ordenação
                quickSort(list);

                //Finaliza a contagem do tempo
                double tempoFim = System.currentTimeMillis();

                //Realiza o acumulo do resultado das 5 iterações
                tempoTotal += (tempoFim - tempoInicial);

                if (i == numExecucoes - 1) {
                    listaOrdenadaFinal.addAll(list);
                }
            }

            //Realiza o cálculo do tempo médio da ordenação
            double tempoMedio = tempoTotal / numExecucoes;
            System.out.printf("Tempo médio: %.2f ms\n", tempoMedio);

            //Guarda o resultado da pesquisa em um txt para cada arquivo
            guardarResultado(listaOrdenadaFinal, diretorioSaida, nomeArquivoSaida);

        }
    }

    /*
     * Método publico para ordenação por meio do método Quick
     *
     * @param list: Lista com os registros para ordenação
     *
     * @return void
     * */
    public static void quickSort(List<Reserva> list) {
        if (list.isEmpty()) {
            return;
        }

        //Chamada da função para ordenação da lista
        ordena(0, list.size() - 1, list);
    }

    /*
     * Método privado que realiza a ordenação da lista
     *
     * @param esq: Limite da lista para a esquerda
     * @param dir: Limite da lista para a direita
     * @param list: Lista para realizar a ordenação
     *
     * @return void
     * */
    private static void ordena(int esq, int dir, List<Reserva> list) {
        int i = esq, j = dir;
        Reserva temp;
        Reserva elementoPivo;

        elementoPivo = list.get((i + j) / 2);

        do {

            //Enquanto o elemento na posição i for menor que o pivo, i++
            while(list.get(i).comparar(elementoPivo) < 0) {
                i++;
            }

            //Enquanto o elemento na posição j for maior que o pivo decrementa, j--
            while (list.get(j).comparar(elementoPivo) > 0) {
                j--;
            }

            //Caso i e j não se cruzaram ainda, que seria i <= j, significa que o elemento na posição i
            //tem que ir para a posição j
            if (i <= j) {
                temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
                i++;
                j--;
            }
        } while (i <= j);

        if (esq < j) {
            //Chamada recursiva para continuar ordenando o subvetor gerado
            ordena(esq, j, list);
        }
        if (dir > i) {
            //Chamada recursiva para continuar ordenando o subvetor gerado
            ordena(i, dir, list);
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
                list.add(new Reserva(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro de leitura para: " + nomeArquivo);
            e.printStackTrace();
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
     * Método para ler o nome dos arquivos de um diretório
     *
     * @param diretorio: Referente ao caminho do diretório
     *
     * @return List: Retorna uma lista contendo os nomes encontrados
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
         * A segunda parte lê os arquivos .txt e retorna eles
         * */
        try(DirectoryStream<Path> stream = Files.newDirectoryStream(dirPath, "*.txt")){

            //Itera sobre cada arquivo e adicionar o nome na lista de nomes
            for(Path entry : stream){
                nomesArquivos.add(entry.getFileName().toString());
            }
        }
        catch (IOException e){
            System.err.println("Erro ao ler os arquivos do diretório");
            e.printStackTrace();
        }

        //Retorna a lista devidamente preenchida
        return nomesArquivos;
    }

    /*
     * Armazena a lista devidamente ordenada pelo método de ordenação
     *
     * @param ordenada: Lista resultante da ordenação
     * @param caminhoPasta: Caminho para pasta onde irá ser colocado o resultado
     * @param nomeArquivo: Nome do arquivo para armazenar o resultado
     *
     * @return void
     * */
    public static void guardarResultado(List<Reserva> ordenada, String caminhoPasta, String nomeArquivo) {
        //Concatena caminhoPasta com nomeArquivo para gerar o caminho completo de saída
        String caminhoCompleto = caminhoPasta + nomeArquivo;
        try (
                FileWriter fw = new FileWriter(caminhoCompleto);
                BufferedWriter bw = new BufferedWriter(fw)
        ) {

            //Iteração sobre cada elemento da lista para escrita no .txt
            for (Reserva r : ordenada) {
                bw.write(r.getLinha());
                bw.newLine();
            }
            System.out.println(" -> Lista ordenada salva em: " + caminhoCompleto);
        } catch (IOException e) {
            System.err.println("Erro ao escrever o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }
}