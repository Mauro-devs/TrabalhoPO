package pesquisa.avl;

import ordenacao.Reserva;

public class NoAvl {

    private Reserva reserva;
    private NoAvl esq, dir;
    private int fatorBalanceamento;


    public NoAvl(Reserva reserva){
        this.reserva = reserva;
        this.fatorBalanceamento = 0;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public NoAvl getEsq() {
        return esq;
    }

    public void setEsq(NoAvl esq) {
        this.esq = esq;
    }

    public NoAvl getDir() {
        return dir;
    }

    public void setDir(NoAvl dir) {
        this.dir = dir;
    }

    public int getFatorBalanceamento() {
        return fatorBalanceamento;
    }

    public void setFatorBalanceamento(int fatorBalanceamento) {
        this.fatorBalanceamento = fatorBalanceamento;

    }

    @Override
    public String toString() {
        return "NoAvl{" +
                "reserva=" + reserva +
                ", esq=" + esq +
                ", dir=" + dir +
                ", fatorBalanceamento=" + fatorBalanceamento +
                '}';
    }
}