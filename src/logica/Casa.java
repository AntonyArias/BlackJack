package logica;


/**
 * Representa al dealer o la casa. No realiza apuestas.
 */
public class Casa extends Jugador {

    public Casa() {
    }

    @Override
    public boolean apostar(int monto) {
        // La casa no apuesta
        return false;
    }

    @Override
    public void ganarApuesta() {
        // La casa no necesita esta lógica
    }

    @Override
    public void empatarApuesta() {
        // La casa no necesita esta lógica
    }

    @Override
    public void perderApuesta() {
        // La casa no necesita esta lógica
    }
}

