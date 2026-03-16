package GUI;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

public class Estilos {
    public static final Color COLOR_BORDE = new Color(212, 175, 55);
    public static final Color COLOR_TEXTO = new Color(240, 240, 240);
    public static final Font FUENTE_TITULO = new Font("Dialog", Font.BOLD, 14);
    
    public static void aplicarEstiloBoton(JButton boton) {
        boton.setFont(FUENTE_TITULO);
        boton.setBackground(new Color(70, 70, 70));
        boton.setForeground(COLOR_TEXTO);
        boton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 2),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        boton.setFocusPainted(false);
    }
    
    public static void aplicarEstiloEtiqueta(JLabel etiqueta) {
        etiqueta.setFont(FUENTE_TITULO);
        etiqueta.setForeground(COLOR_TEXTO);
    }
}