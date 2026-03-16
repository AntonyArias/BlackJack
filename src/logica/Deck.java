
package logica;

import java.util.ArrayList;
import java.util.Collections;

/**
 *
 * @author Grupo Rosado
 * 
 */
public class Deck {

    private int cantidadMazos;
    private ArrayList<Carta> baraja;

    public Deck(int cantidadMazos) {
        this.cantidadMazos = cantidadMazos;
        this.baraja = new ArrayList<>();
    }

    public int getCantidadMazos() {
        return cantidadMazos;
    }

    public void setCantidadMazos(int cantidadMazos) {
        this.cantidadMazos = cantidadMazos;
    }

    public ArrayList<Carta> getBaraja() {
        return baraja;
    }

    public void setBaraja(ArrayList<Carta> baraja) {
        this.baraja = baraja;
    }

    public void generarMazo() {
        int c = 0;
        for (int i = 1; i <= 4; i++) {//figuras
            for (int j = 1; j <= 13; j++) {//numeros
                baraja.add(new Carta(c++, i, j));
            }
        }
    }
    
    public void generarDeck(){
        for (int i = 0; i < cantidadMazos; i++) {
            generarMazo();
        }
        Collections.shuffle(baraja);
    }

    public static void main(String[] args) {
        Deck d = new Deck(2);
        d.generarDeck();
        System.out.println(d.getBaraja());
        System.out.println(d.getBaraja().size());
    }
    
    public Carta repartir() {
    if (!baraja.isEmpty()) {
        return baraja.remove(0);
    }
    return null; // Si no hay cartas, se retorna null
}

    
}
