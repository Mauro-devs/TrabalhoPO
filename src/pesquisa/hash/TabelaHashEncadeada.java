package pesquisa.hash;

import ordenacao.Reserva;

import java.util.ArrayList;
import java.util.List;


public class TabelaHashEncadeada {

    //Tamanho da tabela Hash
    private final int M;

    // A tabela é um array onde cada posição contém uma lista de Strings
    private List<Reserva>[] tabela;


    public TabelaHashEncadeada(int size) {
        this.M = proximoPrim(size);
        // Inicializa o array de listas
        //O cast é necessário para que tabela possa receber o ArrayList
        this.tabela = (List<Reserva>[]) new ArrayList[M];
        for (int i = 0; i < M; i++) {
            this.tabela[i] = new ArrayList<>();
        }
    }

    /**
     * Função para mapear o nome para um índice válido na tabela
     *
     * @param chave, O nome da pessoa
     *
     * @return int, O índice do bucket na tabela
     */
    private int hashFunction(String chave) {
        int hash = 0;

        // Fator multiplicador primo
        int a = 31;

        for (int i = 0; i < chave.length(); i++) {
            // Usa o valor Unicode (ASCII) e a ponderação
            hash = (hash * a + chave.charAt(i)) % M;
        }

        if(hash < 0){
            return hash + M;
        }
        return hash;
    }

    /**
     * Insere um registro de reserva na tabela hash
     *
     * @param registro, O registro completo da reserva ("ID;NOME;VOO;DATA;ASSENTO")
     *
     * @return void
     */
    public void inserir(Reserva registro) {
        String nome = registro.getNome();
        int indice = hashFunction(nome);

        // Armazena o registro completo no endereço correspondente.
        this.tabela[indice].add(registro);
    }

    /*
    * Método para encontrar o próximo primo para o tamanho do hash
    *
    * @param size, Tamanho informado de acordo com o arquivo lido no main
    *
    * @return int: próximo primo encontrado
    * */
    private int proximoPrim(int size){
        int tamanhoFinal = size;
        if(tamanhoFinal % 2 == 0){
            tamanhoFinal++;
        }

        while(true){
            if(isPrime(tamanhoFinal)){
                return tamanhoFinal;
            }
            tamanhoFinal+=2;

        }
    }

    /**
     * Verifica se um número é primo
     *
     * @param n, O número a ser verificado
     *
     * @return true, false: True se o número for primo, false caso contrário.
     */
    private boolean isPrime(int n) {
        // Casos base:
        if (n <= 1) {
            return false;
        }
        if (n <= 3) {
            return true;
        }

        // Se for divisível por 2 ou 3, não é primo.
        if (n % 2 == 0 || n % 3 == 0) {
            return false;
        }

        for (int i = 5; i * i <= n; i = i + 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Busca todos os registros de reserva associados a um determinado nome
     *
     * @param nomeBusca, O nome a ser pesquisado
     *
     * @return List, Lista contendo todas as reservas
     */
    public List<Reserva> buscarTodasReservas(String nomeBusca) {
        String nomeChave = nomeBusca.trim();
        int indice = hashFunction(nomeChave);

        List<Reserva> bucket = this.tabela[indice];
        List<Reserva> resultados = new ArrayList<>();

        // Itera sobre todos os registros no endereço (encadeamento)
        for (Reserva registro : bucket) {
            String nomeDoRegistro = registro.getNome();

            // Verifica se o nome no registro corresponde ao nome de busca
            if (nomeDoRegistro.equals(nomeChave)) {
                resultados.add(registro);
            }
        }

        //Retorna o array contendo os resultado encontrados
        return resultados;
    }

}