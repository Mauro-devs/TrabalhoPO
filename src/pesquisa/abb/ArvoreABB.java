package pesquisa.abb;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import ordenacao.Reserva;

public class ArvoreABB {
    private NoABB raiz;
    private int quantidade;

    public ArvoreABB() {
        this.raiz = null;
        this.quantidade = 0;
    }

    public NoABB getRaiz() {
        return raiz;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void inserir(Reserva reserva) {
        if (this.raiz == null) {
            this.raiz = new NoABB(reserva);
            this.quantidade++;
        } else {
            inserir(reserva, this.raiz);
        }
    }

    private void inserir (Reserva reserva, NoABB atual) {
        while (true) {
            int comparacao = reserva.comparar(atual.getReserva());

            // < 0 ele é menor, esq
            if (comparacao < 0) {
                if (atual.getEsq() == null) {
                    atual.setEsq(new NoABB(reserva));
                    this.quantidade++;
                    return;
                }
                atual = atual.getEsq();

                // maior, dir
            } else {
                if (atual.getDir() == null) {
                    atual.setDir(new NoABB(reserva));
                    this.quantidade++;
                    return;
                }
                atual = atual.getDir();
            }
        }
    }

    public void balancear() {
        List<Reserva> registrosOrdenados = new ArrayList<>();
        coletarInOrder(this.raiz, registrosOrdenados);

        // O método de construir balanceada PODE ser recursivo, pois a altura será pequena (log n)
        this.raiz = construirArvoreBalanceada(registrosOrdenados, 0, registrosOrdenados.size() - 1);
    }

    private void coletarInOrder(NoABB no, List<Reserva> list) {
        if (no == null) {
            return;
        }

        //Desce recursivamente para a esquerda
        coletarInOrder(no.getEsq(), list);

        //Adiciona o elemento atual na lista
        list.add(no.getReserva());

        //Desce recursivamente para a direita
        coletarInOrder(no.getDir(), list);
    }

    private NoABB construirArvoreBalanceada(List<Reserva> list, int inicio, int fim) {
        if (inicio > fim) {
            return null;
        }

        int meio = (inicio + fim) / 2;
        NoABB no = new NoABB(list.get(meio));

        no.setEsq(construirArvoreBalanceada(list, inicio, meio - 1));
        no.setDir(construirArvoreBalanceada(list, meio + 1, fim));

        return no;
    }

    public List<Reserva> buscar(String nomeBusca) {
        List<Reserva> resultados = new ArrayList<>();
        if (nomeBusca != null) {
            buscaRecursiva(this.raiz, nomeBusca.trim(), resultados);
        }
        return resultados;
    }

    private void buscaRecursiva(NoABB no, String nomeBusca, List<Reserva> resultados) {
        if (no == null) {
            return;
        }
        String nomeNo = no.getReserva().getNome();
        int comparacao = nomeBusca.compareTo(nomeNo);

        if (comparacao < 0) {
            buscaRecursiva(no.getEsq(), nomeBusca, resultados);
        } else if (comparacao > 0) {
            buscaRecursiva(no.getDir(), nomeBusca, resultados);
        } else {
            resultados.add(no.getReserva());
            buscaRecursiva(no.getDir(), nomeBusca, resultados);
        }
    }
}