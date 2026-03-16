package GUI;

import logica.Carta;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import java.io.InputStream;

public class GUICasa extends JPanel {

    private ArrayList<Component> cartasGraficas;
    private boolean cartasOcultas;
    private static final Dimension TAMANO_CARTA = new Dimension(110, 185);
    private ImageIcon cartaOcultaIcon;
    private List<Carta> cartasActuales;

    public GUICasa() {
        inicializarComponentes();
        cargarImagenCartaOculta();
        cartasActuales = new ArrayList<>();
    }

    private void inicializarComponentes() {
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        this.setOpaque(false);
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cartasGraficas = new ArrayList<>();
        cartasOcultas = true;
    }

    public void mostrarCartasParcial(List<Carta> cartas, int hastaIndice, boolean ocultarPrimera) {
        this.removeAll();
        cartasGraficas.clear();
        this.cartasActuales = cartas;

        for (int i = 0; i <= hastaIndice && i < cartas.size(); i++) {
            if (ocultarPrimera && i == 0) {
                JLabel cartaOculta = crearCartaOculta();
                cartasGraficas.add(cartaOculta);
                this.add(cartaOculta);
            } else {
                GUICarta guiCarta = new GUICarta(cartas.get(i));
                guiCarta.setPreferredSize(TAMANO_CARTA);
                cartasGraficas.add(guiCarta);
                this.add(guiCarta);
            }
        }

        actualizarUI();
    }

    public void mostrarCartas(List<Carta> cartas, boolean ocultarPrimera) {
        mostrarCartasParcial(cartas, cartas.size() - 1, ocultarPrimera);
    }

    public void revelarCartas(List<Carta> cartas) {
        mostrarCartasParcial(cartas, cartas.size() - 1, false);
        cartasOcultas = false;
    }

    public void mostrarPrimeraCarta(boolean oculta) {
        if (!cartasActuales.isEmpty()) {
            mostrarCartasParcial(cartasActuales, 0, oculta);
        }
    }

    private void cargarImagenCartaOculta() {
        try (InputStream is = getClass().getResourceAsStream("img/carta.png")) {
            if (is != null) {
                Image img = ImageIO.read(is);
                img = img.getScaledInstance(TAMANO_CARTA.width, TAMANO_CARTA.height, Image.SCALE_SMOOTH);
                cartaOcultaIcon = new ImageIcon(img);
            } else {
                cartaOcultaIcon = crearIconoAlternativo();
                System.out.println("No se encontró la imagen, usando alternativa");
            }
        } catch (Exception e) {
            cartaOcultaIcon = crearIconoAlternativo();
            System.out.println("Error cargando imagen: " + e.getMessage());
        }
    }

    private ImageIcon crearIconoAlternativo() {
        BufferedImage img = new BufferedImage(TAMANO_CARTA.width, TAMANO_CARTA.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        g.setColor(new Color(200, 50, 50));
        g.fillRect(0, 0, TAMANO_CARTA.width, TAMANO_CARTA.height);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("BJ", TAMANO_CARTA.width / 2 - 15, TAMANO_CARTA.height / 2 + 8);

        g.dispose();
        return new ImageIcon(img);
    }

    public void agregarCarta(Carta carta, boolean ocultar) {
        Component cartaComponent = ocultar && cartasOcultas
                ? crearCartaOculta()
                : new GUICarta(carta);

        cartaComponent.setPreferredSize(TAMANO_CARTA);
        cartasGraficas.add(cartaComponent);
        this.add(cartaComponent);
        actualizarUI();
    }

    public void mostrarCartas(ArrayList<Carta> cartas, boolean primeraVisible) {
        this.removeAll();
        cartasGraficas.clear();

        for (int i = 0; i < cartas.size(); i++) {
            if (i == 0 || !primeraVisible) {
                GUICarta guiCarta = new GUICarta(cartas.get(i));
                guiCarta.setPreferredSize(TAMANO_CARTA);
                cartasGraficas.add(guiCarta);
                this.add(guiCarta);
            } else {
                JLabel cartaOculta = crearCartaOculta();
                cartasGraficas.add(cartaOculta);
                this.add(cartaOculta);
            }
        }

        actualizarUI();
    }

    public void revelarCartas(ArrayList<Carta> cartasReales) {
        this.removeAll();
        cartasGraficas.clear();

        for (Carta carta : cartasReales) {
            GUICarta guiCarta = new GUICarta(carta);
            guiCarta.setPreferredSize(TAMANO_CARTA);
            cartasGraficas.add(guiCarta);
            this.add(guiCarta);
        }

        cartasOcultas = false;
        actualizarUI();
    }

    private JLabel crearCartaOculta() {
        JLabel label = new JLabel(cartaOcultaIcon);
        label.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 1));
        return label;
    }

    private void actualizarUI() {
        this.revalidate();
        this.repaint();
    }

    public void reiniciar() {
        this.removeAll();
        cartasGraficas.clear();
        cartasOcultas = true;
        actualizarUI();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();

        jPanel1.setBackground(new java.awt.Color(153, 0, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
