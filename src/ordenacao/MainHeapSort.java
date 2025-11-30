package ordenacao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MainHeapSort {
    public static void main(String[] args) {
        List<Reserva> list = new ArrayList<>();

        String diretorioBase = "src/Arquivos de Teste/";

        //Armazena em uma lista o nome dos arquivos de teste
        List<String> nomeArquivos = lerNomesArquivosTxt(diretorioBase);

        //Caso não encontre nenhum arquivo .txt no diretório passado
        if(nomeArquivos.isEmpty()){
            System.out.println("Nenhum arquivo .txt encontrado!");
            return;
        }

        System.out.println("Início do Processamento de Arquivos");

        int numExecucoes = 5;

        //Iteração sobre cada nome de arquivo
        for(String nomeArquivo : nomeArquivos){

            //Monta o caminho completoo para o arquivo atual da iteração
            String caminhoCompletoEntrada = diretorioBase + nomeArquivo;

            String nomeBase = nomeArquivo
                    .replace("Reserva", "")
                    .replace(".txt", "");

            String diretorioSaida = "src/ordenacao/" + "heapOrdenado/";

            String nomeArquivoSaida = "Heap" + nomeBase + "_ord.txt";

            System.out.println("\n----------------------------------------");
            System.out.println("Processando arquivo: " + nomeArquivo);
            System.out.println("Destino: " + diretorioSaida);

            //Cria o diretório para armazenar a ordenação caso não exista
            criarDiretorio(diretorioSaida);

            double tempoTotal = 0;

            List<Reserva> listaOrdenadaFinal = new ArrayList<>();

            //Iteração para realizar a ordenação por 5 vezes
            for(int i = 0; i < 5; i++){

                //Limpa a lista para cada iteração para não concatenar arquivos
                list.clear();

                //Inicia a contagem de tempo para ordenação
                double tempoInicial = System.currentTimeMillis();

                //Chamada de método para realizar a leitura do arquivo e armazenar na list
                lerArquivo(caminhoCompletoEntrada, list);

                //Chamada do método de ordenação
                heapSort(list);

                //Finaliza a contagem do tempo
                double tempoFim = System.currentTimeMillis();

                //Realiza o acumulo do resultado das 5 iterações
                tempoTotal += (tempoFim - tempoInicial);

                if (i == numExecucoes - 1) {
                    listaOrdenadaFinal.addAll(list);
                }
            }

            //Realiza o calculo do tempo medio da ordenação
            double tempoMedio = tempoTotal / numExecucoes;
            System.out.printf("Tempo médio: %.2f ms\n",tempoMedio);

            //Guarda o resultado da pesquisa em um txt para cada arquivo
            guardarResultado(listaOrdenadaFinal, diretorioSaida, nomeArquivoSaida);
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
     * Método para caso o diretório não exista, criá-lo
     *
     * @param caminho: Caminho onde será verificado e caso necessário criado o diretório
     *
     * @return void
     * */
    public static void criarDiretorio(String caminho) {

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
    * Método que realiza a ordenação
    *
    * @param list: Lista contendo os registros para ordenação
    *
    * */
    public static void heapSort(List<Reserva> list){
        int dir = list.size()-1, esq = (dir-1)/2;
        Reserva temp;

        while(esq>=0){

            //Realiza a chamada do método refazHeap para que o mesmo restaure a estrutura do heap máximo no subvetor com o limite a esquerda sendo esq
            //até o fim do vetor
            refazHeap(esq,list.size()-1, list);

            //esq-- simboliza que a cada iteração pega o elemento anterior ao nó pai processado
            esq--;
        }

        //Realiza o heap máximo da lista
        while(dir>0){
            temp = list.getFirst();
            list.set(0, list.get(dir));
            list.set(dir, temp);
            dir--;
            refazHeap(0, dir, list);
        }
    }

    public static void refazHeap(int esq, int dir, List<Reserva> list){
        int i = esq, mF= 2*i+1;
        Reserva raiz = list.get(i);
        boolean heap = false;


        while((mF<=dir) && (!heap)){
            if(mF < dir){
                //Compara os registros por nome ou código para saber se list.get(mF) vem antes de list.get(mF+1)
                if(list.get(mF).comparar(list.get(mF+1)) < 0){
                    mF++;
                }
            }

            //Compara os registros por nome ou código para saber se a raíz vem antes do list.get(mF)
            if(raiz.comparar(list.get(mF)) < 0){

                //Se a raiz for menor que o filho, o filho sobe
                list.set(i, list.get(mF));
                i = mF;
                mF = 2 * i + 1;
            } else {
                heap = true;
            }
        }
        list.set(i, raiz);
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