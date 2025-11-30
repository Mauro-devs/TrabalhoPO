package pesquisa.abb;

import ordenacao.Reserva;

public class NoABB {
    private Reserva reserva;
    private NoABB esq;
    private NoABB dir;

    public NoABB(Reserva reserva) {
        this.reserva = reserva;
        this.esq = null;
        this.dir = null;
    }

    public Reserva getReserva() { return reserva;}

    public void setRegistro(Reserva reserva) {
        this.reserva = reserva;
    }

    public NoABB getEsq() {
        return esq;
    }

    public void setEsq(NoABB esq) {
        this.esq = esq;
    }

    public NoABB getDir() {
        return dir;
    }

    public void setDir(NoABB dir) {
        this.dir = dir;
    }

    @Override
    public String toString() {
        return "NoABB{" +
                "reserva='" + reserva + '\'' +
                ", esq=" + esq +
                ", dir=" + dir +
                '}';
    }
}