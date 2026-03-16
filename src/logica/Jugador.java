package logica;

import java.util.ArrayList;

/**
 *
 * @author Grupo Rosado
 *
 */
public class Jugador {
    
    private int saldo = 1000;
    private int apuestaActual = 0;
    private ArrayList<Carta> mano;

    public Jugador() {
        this.mano = new ArrayList<>();
    }


    public ArrayList<Carta> getMano() {
        return mano;
    }

    public void setMano(ArrayList<Carta> mano) {
        this.mano = mano;
    }

    public void agregarCarta(Carta carta) {
        mano.add(carta);
    }

    public int puntajePreliminar() {
        int puntos = 0;
        for (int i = 0; i < mano.size(); i++) {

            if (mano.get(i).getNumero() > 10) {
                puntos += 10;
            } else if (mano.get(i).getNumero() == 1) {
                if ((puntos + 11) > 21) {
                    puntos += 1;
                } else {
                    puntos += 11;
                }
            } else {
                puntos += mano.get(i).getNumero();
            }
        }
        return puntos;
    }

    public int cuentaAs() {

        int contAs = 0;

        for (int i = 0; i < mano.size(); i++) {
            if (mano.get(i).getNumero() == 1) {
                contAs++;
            }

        }
        return contAs;
    }

    public int puntaje() {

        int contAs = cuentaAs();

        int contPuntaje = puntajePreliminar();

        if (contAs > 0 && contPuntaje > 21) {
            contPuntaje -= 10;
        }

        return contPuntaje;

    }

    public boolean estallar() {
        boolean revento = false;
        if (puntaje() > 21) {
            revento = true;
        }
        return revento;
    }

    // GETTERS Y SETTERS
    public int getSaldo() {
        return saldo;
    }

    public void setSaldo(int saldo) {
        this.saldo = saldo;
    }

    public int getApuestaActual() {
        return apuestaActual;
    }

    public void setApuestaActual(int apuestaActual) {
        this.apuestaActual = apuestaActual;
    }

    public boolean apostar(int monto) {
        if (monto > 0 && monto <= saldo) {
            apuestaActual = monto;
            saldo -= monto;
            return true;
        }
        return false;
    }

    public void ganarApuesta() {
        saldo += apuestaActual * 2;
        apuestaActual = 0;
    }

    public void empatarApuesta() {
        saldo += apuestaActual;
        apuestaActual = 0;
    }

    public void perderApuesta() {
        apuestaActual = 0;
    }
}
