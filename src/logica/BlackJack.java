package logica;

import java.util.ArrayList;
import java.util.List;

public class BlackJack {
    private Deck deck;
    private Jugador jugador;
    private Casa casa;
    private List<Carta> cartasTomadasPorDealer; 

    public BlackJack(int cantidadMazos) {
        this.deck = new Deck(cantidadMazos);
        this.deck.generarDeck();
        this.jugador = new Jugador();
        this.casa = new Casa();
        this.cartasTomadasPorDealer = new ArrayList<>(); 
    }

    public void repartir() {
        for (int i = 0; i < 2; i++) {
            jugador.agregarCarta(deck.getBaraja().remove(0));
            casa.agregarCarta(deck.getBaraja().remove(0));
        }
    }

    public String turnoDealer() {
        cartasTomadasPorDealer.clear(); 
        
        while (casa.puntaje() < 17) {
            Carta nuevaCarta = deck.repartir();
            casa.agregarCarta(nuevaCarta);
            cartasTomadasPorDealer.add(nuevaCarta);
        }

        int puntosDealer = casa.puntaje();
        int puntosJugador = jugador.puntaje();

        if (puntosDealer > 21 && puntosJugador > 21) {
            return "Ambos se pasaron. ¡Empate!";
        } else if (puntosJugador > 21) {
            return "Te pasaste de 21. Gana el dealer.";
        } else if (puntosDealer > 21) {
            return "El dealer se pasó de 21. ¡Ganaste!";
        } else if (puntosDealer > puntosJugador) {
            return "El dealer tiene " + puntosDealer + " y tú " + puntosJugador + ". Gana el dealer.";
        } else if (puntosDealer < puntosJugador) {
            return "Tienes " + puntosJugador + " y el dealer " + puntosDealer + ". ¡Ganaste!";
        } else {
            return "Empate a " + puntosJugador + " puntos.";
        }
    }
    
    public List<Carta> getCartasTomadasPorDealer() {
        return new ArrayList<>(cartasTomadasPorDealer); 
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    // Getters existentes
    public Deck getDeck() {
        return deck;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public Casa getCasa() {
        return casa;
    }
}