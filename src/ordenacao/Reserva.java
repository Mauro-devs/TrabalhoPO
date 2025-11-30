package ordenacao;

public class Reserva {
    private String nome, voo, assento, reserva, data;
    private String linha;

    public Reserva(String linha){
        this.linha = linha;

        // iniciar com dados vazios, evitar nullpointer
        this.reserva = "";
        this.nome = "";
        this.voo = "";
        this.data = "";
        this.assento = "";

        String[] partes = linha.split(";");
        if(partes.length >= 5) {
            this.reserva = partes[0].trim();
            this.nome = partes[1].trim();
            this.voo = partes[2].trim();
            this.data = partes[3].trim();
            this.assento = partes[4].trim();
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLinha() {
        return linha;
    }

    public void setLinha(String linha) {
        this.linha = linha;
    }

    public String getReserva() {
        return reserva;
    }

    public void setReserva(String reserva) {
        this.reserva = reserva;
    }

    public String getVoo() {
        return voo;
    }

    public void setVoo(String voo) {
        this.voo = voo;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getAssento() {
        return assento;
    }

    public void setAssento(String assento) {
        this.assento = assento;
    }

    public int comparar(Reserva reservaNova){
        // compara pelo nome
        int compararNome = this.nome.compareTo(reservaNova.nome);

        // < 0 vem antes, > 0 vai depois
        if (compararNome != 0) {
            return compararNome;
        }

        // se o resultado for == 0, são iguais! compara pelo codigo da reserva
        return this.reserva.compareTo(reservaNova.reserva);
    }
}
