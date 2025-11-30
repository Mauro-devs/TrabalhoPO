package pesquisa.avl;

import ordenacao.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ArvoreAvl {
    private NoAvl raiz;
    private boolean balancear;
    private int quant;

    public ArvoreAvl(){
        this.raiz = null;
        this.quant = 0;
        this.balancear = false;
    }


    /*
    * Método público para inserir um registro na AVL
    *
    * @param nome, Nome se refere ao registro como um todo
    *
    * @return void
    * */
    public void inserir(Reserva reserva){
        this.raiz = this.inserir(reserva,this.raiz);
    }


    /*
    * Método para inserir dados na AVL
    *
    * @param nome, Refere-se ao registro
    * @param no, Refere-se ao nó raiz
    *
    * @return NoAvl, Retorna o nó referente a raiz da nova subárvore para o nó pai
    * */
    private NoAvl inserir(Reserva reserva, NoAvl no){

        //Se a raíz for null ele armazena na raíz o registro
        if(no == null){
            NoAvl novo = new NoAvl(reserva);
            this.balancear = true;
            this.quant++;
            return novo;
        }

        //Armazena o resultado inteiro da comparação dos dois registros
        int comparacao = reserva.comparar(no.getReserva());

        //Se for < 0 indica que o registro vem antes, ou seja, é menor e vai para a esquerda
        if (comparacao < 0){

            //Método para inserir na esquerda de um nó o resultado da chamada recursiva
            no.setEsq(this.inserir(reserva, no.getEsq()));

            //Verificação para validar se o balanceamento é necessário
            if (this.balancear) {

                no = this.balancearDir(no);
            }
        }

        //Se for > 0 indica que o registro vem depois, ou seja, é maior e vai para a direita
        else if (comparacao > 0){

            //Método para inserir na direita do nó o resultado da chamada recursiva
            no.setDir(this.inserir(reserva, no.getDir()));

            //Validação para caso seja necessário balanceamento
            if (this.balancear) {

                no = this.balancearEsq(no);
            }
        }
        else {

            //Nesse caso será false, pois não foi possível inserir o registro (duplicidade)
            this.balancear = false;
        }

        //Retorna o nó inserido
        return no;
    }


    /*
    * Método para buscar todas as reservas de um nome
    *
    * @param registroBusca, Representa o nome da pessoa passado no MainAVL
    *
    * @return List, Lista contendo todas as reservas referentes a um nome
    * */
    public List<Reserva> buscarTodasReservas(String registroBusca) {
        List<Reserva> resultados = new ArrayList<>();

        //Busca todas as reservas pertencentes ao parâmetro registroBusca
        this.buscarTodasReservas(registroBusca.trim(), this.raiz, resultados);
        return resultados;
    }

    /*
    * Método recursivo para percorrer a árvore em busca dos registro que se referem ao nome informado
    *
    * @param registroBusca, Nome passado na chamada pública
    * @param no, Raiz passada na chamada pública
    * @param resultados, Lista para preencher com os registros encontrados da pesquisa
    *
    * @return void
    * */
    private void buscarTodasReservas(String registroBusca, NoAvl no, List<Reserva> resultados) {

        if (no == null) {
            return;
        }

        //Armazena o nome do registro passado e o nome do no passado
        String nomeBusca = registroBusca;
        String nomeNo = no.getReserva().getNome();

        int comparacaoNome = nomeBusca.compareTo(nomeNo);

        if (comparacaoNome < 0) {
            //Recursividade para buscar nas subárvores à esquerda
            buscarTodasReservas(registroBusca, no.getEsq(), resultados);
        }
        else if (comparacaoNome > 0) {
            //Recursividade para buscar nas subárvores à direita
            buscarTodasReservas(registroBusca, no.getDir(), resultados);
        }
        //Significa que encontrou um registro com mesmo nome
        else {

            //Realiza no nó ou subárvore à esquerda uma busca para ver se existe mais algum registro com mesmo nome
            buscarNomesIguais(registroBusca, no.getEsq(), resultados);

            resultados.add(no.getReserva());

            //Realiza no nó ou subárvore à direita uma busca para ver se existe mais algum registro com mesmo nome
            buscarNomesIguais(registroBusca, no.getDir(), resultados);
        }
    }

    /*
    * Método para buscar nomes iguais na árvore
    *
    * @param registroBusca, Nome passado como parâmetro
    * @param no, No passado como parâmetro por um método chamador
    * @param resultados, Lista contendo todos os registros em que o nome encontrado foi igual ao registroBusca
    *
    * @return void
    * */
    private void buscarNomesIguais(String registroBusca, NoAvl no, List<Reserva> resultados) {
        if (no == null) {
            return;
        }

        String nomeBusca = registroBusca;
        String nomeNo = no.getReserva().getNome();

        //Retorna para caso o nomeNo venha antes do nomeBusca
        if (nomeNo.compareTo(nomeBusca) < 0) {
            return;
        }

        //Recursividade realizando um caminhamento para a esquerda
        buscarNomesIguais(registroBusca, no.getEsq(), resultados);

        //Caso o nomeNo seja igual ao nomeBusca adiciona na lista resultados
        if (nomeNo.equals(nomeBusca)) {
            resultados.add(no.getReserva());
        }

        //Recursividade realizando um caminhamento para a direita
        buscarNomesIguais(registroBusca, no.getDir(), resultados);
    }

    /*
    * Método para realizar o balanceamento à direita
    *
    * @param no, No que representa onde o desequilibrio foi detectado
    *
    * @return NoAvl, Retorna o no da raiz da nova subárvore balanceada para o pai
    * */
    private NoAvl balancearDir(NoAvl no){
        if(this.balancear){
            switch (no.getFatorBalanceamento()){
                case 1:

                    //Caso o FB seja 1, quer dizer que ao inserir o valor à esquerda o FB será 0
                    no.setFatorBalanceamento(0);

                    //Variável balancear é false pois não teve alteração na altura do nó pai após inserção
                    this.balancear = false;
                    break;
                case 0:

                    //Significa que ao inserir à esquerda, o FB irá para -1
                    no.setFatorBalanceamento(-1);
                    break;
                case -1:

                    //Caso o FB seja -1, ao adicionar mais um nó à esquerda, o FB do nó pai aumenta -1 e nesse caso é necessário rotação
                    no = this.rotacaoDireita(no);
            }
        }

        //Retorna o nó pai com a subárvore devidamente manipulada
        return no;
    }

    /*
    * Método para balancear à esquerda
    *
    * @param no, Representa o nó onde o desequilibrio foi detectado
    *
    *@return NoAvl, Retorna o no da raiz da nova subárvore balanceada para o pai
    * */
    private NoAvl balancearEsq (NoAvl no){
        if(this.balancear){
            switch (no.getFatorBalanceamento()){
                case -1:
                    no.setFatorBalanceamento(0);
                    this.balancear = false;
                    break;
                case 0:
                    no.setFatorBalanceamento(1);
                    break;
                case 1:
                    no = this.rotacaoEsquerda(no);
            }
        }
        return no;
    }

    /*
    * Método para realizar a rotação à direita
    *
    * @param no, Representa o no em desequilibrio
    *
    * @return NoAvl, Retorna a raiz da subárvore balanceada para o pai
    * */
    private NoAvl rotacaoDireita(NoAvl no){
        NoAvl temp1, temp2;
        temp1 = no.getEsq();

        //Caso o FB do nó que está a esquerda do no pai for -1, realiza uma rotação simples à direita
        if(temp1.getFatorBalanceamento() == -1){
            no.setEsq(temp1.getDir());
            temp1.setDir(no);
            no.setFatorBalanceamento(0);
            temp1.setFatorBalanceamento(0);
            no = temp1;
        }
        //Realiza uma rotação dupla a direita
        else {
            temp2 = temp1.getDir();

            temp1.setDir(temp2.getEsq());
            temp2.setEsq(temp1);

            no.setEsq(temp2.getDir());
            temp2.setDir(no);

            if(temp2.getFatorBalanceamento() == -1){
                no.setFatorBalanceamento(1);
                temp1.setFatorBalanceamento(0);
            } else if (temp2.getFatorBalanceamento() == 1){
                no.setFatorBalanceamento(0);
                temp1.setFatorBalanceamento(-1);
            } else {
                no.setFatorBalanceamento(0);
                temp1.setFatorBalanceamento(0);
            }

            temp2.setFatorBalanceamento(0);
            no = temp2;
        }

        this.balancear = false;
        return no;
    }

    /*
    * Método para realizar a rotação à esquerda
    *
    * @param no, Representa o nó com desequilibrio
    *
    * @return NoAvl, Retorna a raiz da subárvore balanceada
    * */
    private NoAvl rotacaoEsquerda(NoAvl no) {
        NoAvl temp1, temp2;
        temp1 = no.getDir();

        //Caso o FB do nó a diretia do nó pai seja +1, realiza uma rotação simples à esquerda
        if (temp1.getFatorBalanceamento() == 1) {
            no.setDir(temp1.getEsq());
            temp1.setEsq(no);

            no.setFatorBalanceamento(0);
            temp1.setFatorBalanceamento(0);
            no = temp1;
        }
        //Realiza a rotação dupla à esquerda
        else {
            temp2 = temp1.getEsq();

            temp1.setEsq(temp2.getDir());
            temp2.setDir(temp1);

            no.setDir(temp2.getEsq());
            temp2.setEsq(no);

            if (temp2.getFatorBalanceamento() == 1) {
                no.setFatorBalanceamento(-1);
                temp1.setFatorBalanceamento(0);
            } else if (temp2.getFatorBalanceamento() == -1) {
                no.setFatorBalanceamento(0);
                temp1.setFatorBalanceamento(1);
            } else {
                no.setFatorBalanceamento(0);
                temp1.setFatorBalanceamento(0);
            }

            temp2.setFatorBalanceamento(0);
            no = temp2;
        }

        this.balancear = false;
        return no;
    }
}