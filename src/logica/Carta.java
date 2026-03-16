
package logica;

/**
 *
 * @author Grupo Rosado
 * 
 */
public class Carta {

    private int id;
    private int figura;
    private int numero;

    public Carta(int id, int figura, int numero) {
        this.id = id;
        this.figura = figura;
        this.numero = numero;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFigura() {
        return figura;
    }

    public void setFigura(int figura) {
        this.figura = figura;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String cambiarNumero() {
        String salida = numero + "";
        if (numero == 11) {
            salida = "J";
        } else if (numero == 12) {
            salida = "Q";
        } else if (numero == 13) {
            salida = "K";
        } else if (numero == 1) {
            salida = "A";
        }
        return salida;
    }

    public String cambiarFigura() {
        String salida = figura + "";
        if (figura == 1) {
            salida = "♥";
        } else if (figura == 2) {
            salida = "♦";
        } else if (figura == 3) {
            salida = "♣";
        } else if (figura == 4) {
            salida = "♠";
        }
        return salida;
    }

    @Override
    public String toString() {
        return "C" + id + ":" + figura + "|" + numero;
    }

    public static void main(String[] args) {
        System.out.println(new Carta(0, 0, 0));
    }

}
