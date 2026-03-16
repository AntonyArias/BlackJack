package GUI;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import logica.*;

/**
 *
 * @author Grupo Rosado
 *
 */
public class GUIBlackJacK extends javax.swing.JFrame {

    private Jugador jugador;
    private Casa casa;
    private BlackJack juego;
    private GUIJugador guiJugador;
    private GUICasa guiCasa;
    private boolean juegoEnCurso;
    private PanelFondoMesa fondoMesa;
    private Timer timerAnimacion;

    public GUIBlackJacK() {
        initComponents();
        setLocationRelativeTo(null);
        inicializarEstilos();
        configurarEstadoInicial();
        configurarFondo();
    }

    private void inicializarEstilos() {
        panelJugador.setOpaque(false);
        panelCasa.setOpaque(false);
        panelMesa.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void configurarFondo() {
        fondoMesa = new PanelFondoMesa(Estilos.COLOR_BORDE);
        fondoMesa.setBounds(0, 0, panelMesa.getWidth(), panelMesa.getHeight());
        panelMesa.add(fondoMesa, Integer.valueOf(0));
        panelMesa.setComponentZOrder(fondoMesa, panelMesa.getComponentCount() - 1);
    }

    private void terminarRonda() {
        btnPedir.setEnabled(false);
        btnPlantarse.setEnabled(false);
        btnApostar.setEnabled(true);
        btnJugar.setEnabled(false);
        juegoEnCurso = false;

        if (timerAnimacion != null && timerAnimacion.isRunning()) {
            timerAnimacion.stop();
        }
    }

    private void jugarNuevamente() {
        if (jugador != null) {
            jugador.getMano().clear();
        }
        if (casa != null) {
            casa.getMano().clear();
        }
        panelJugador.removeAll();
        panelCasa.removeAll();
        panelJugador.revalidate();
        panelJugador.repaint();
        panelCasa.revalidate();
        panelCasa.repaint();
        iniciarJuego();
        actualizarPuntos();
    }

    private void iniciarJuego() {
        panelJugador.setLayout(new BorderLayout());
        panelCasa.setLayout(new BorderLayout());
        juego = new BlackJack(2);
        juego.setJugador(jugador);
        juego.repartir();
        this.casa = juego.getCasa();
        guiJugador = new GUIJugador(jugador);
        guiCasa = new GUICasa();
        panelJugador.removeAll();
        panelJugador.add(guiJugador, BorderLayout.CENTER);
        panelCasa.removeAll();
        panelCasa.add(guiCasa, BorderLayout.CENTER);
        btnPedir.setEnabled(false);
        btnPlantarse.setEnabled(false);
        btnApostar.setEnabled(false);
        btnJugar.setEnabled(false);
        animarRepartoCartas();
        juegoEnCurso = true;
    }

    private void configurarEstadoInicial() {
        btnPedir.setEnabled(false);
        btnPlantarse.setEnabled(false);
        btnApostar.setEnabled(true);
        btnJugar.setEnabled(false);
        juegoEnCurso = false;
    }

    private void apostar() {
        GUIApuesta dialog = new GUIApuesta(this, true);

        if (jugador == null) {
            jugador = new Jugador();
            jugador.setSaldo(1000);
        }
        dialog.configurarJugador(jugador);
        dialog.setVisible(true);

        if (dialog.isApuestaRealizada()) {
            int monto = dialog.getMonto();
            if (jugador.apostar(monto)) {
                btnJugar.setEnabled(true);
                btnApostar.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Saldo insuficiente", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarPuntos() {
        lblPuntosJugador.setText(" " + jugador.puntaje());

        if (juegoEnCurso && !casa.getMano().isEmpty()) {
            lblPuntosCasa.setText("?");
        } else {
            lblPuntosCasa.setText("" + casa.puntaje());
        }
    }

    private void pedirCarta() {
        jugador.agregarCarta(juego.getDeck().repartir());
        guiJugador.mostrarMano();
        actualizarPuntos();

        if (jugador.estallar()) {
            determinarResultado();
            terminarRonda();
        }
    }

    private void plantarse() {
        realizarTurnoDealer();
    }

    private void realizarTurnoDealer() {
        Timer revelarTimer = new Timer(500, new ActionListener() {
            int cartaActual = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (cartaActual < casa.getMano().size()) {
                    guiCasa.mostrarCartasParcial(casa.getMano(), cartaActual, false);
                    cartaActual++;
                    actualizarPuntos();
                } else {
                    ((Timer) e.getSource()).stop();
                    pedirCartasDealer();
                }
            }
        });
        revelarTimer.setInitialDelay(0);
        revelarTimer.start();
    }

    private void pedirCartasDealer() {
        juego.turnoDealer();

        Timer pedirTimer = new Timer(500, new ActionListener() {
            int cartasIniciales = casa.getMano().size() - juego.getCartasTomadasPorDealer().size();
            int cartaActual = cartasIniciales;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (cartaActual < casa.getMano().size()) {
                    guiCasa.mostrarCartasParcial(casa.getMano(), cartaActual, false);
                    cartaActual++;
                    actualizarPuntos();
                } else {
                    ((Timer) e.getSource()).stop();
                    determinarResultado();
                    terminarRonda();
                }
            }
        });
        pedirTimer.setInitialDelay(0);
        pedirTimer.start();
    }

    private void determinarResultado() {
        int puntosJugador = jugador.puntaje();
        int puntosCasa = casa.puntaje();
        int apuestaActual = jugador.getApuestaActual();
        int saldoAnterior = jugador.getSaldo() + apuestaActual;
        int montoResultado = 0;
        if (puntosJugador > 21) {
            montoResultado = -apuestaActual;
            jugador.perderApuesta();
        } else if (puntosCasa > 21) {
            montoResultado = apuestaActual * 2;
            jugador.ganarApuesta();
        } else if (puntosJugador > puntosCasa) {
            montoResultado = apuestaActual * 2;
            jugador.ganarApuesta();
        } else if (puntosJugador < puntosCasa) {
            montoResultado = -apuestaActual;
            jugador.perderApuesta();
        } else {
            montoResultado = apuestaActual;
            jugador.empatarApuesta();
        }

        GUIResultado dialog = new GUIResultado(this, true);
        dialog.mostrarResultado(
                puntosJugador,
                puntosCasa,
                Math.abs(montoResultado),
                saldoAnterior,
                jugador.getSaldo(),
                montoResultado > 0
        );
        dialog.setVisible(true);
    }

    private void animarRepartoCartas() {
        timerAnimacion = new Timer(800, new ActionListener() {
            int paso = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                SwingUtilities.invokeLater(() -> {
                    switch (paso) {
                        case 0:
                            guiJugador.mostrarManoParcial(0);
                            actualizarPuntos();
                            break;
                        case 1:
                            guiJugador.mostrarMano();
                            actualizarPuntos();
                            break;
                        case 2:
                            guiCasa.mostrarPrimeraCarta(true);
                            break;
                        case 3:
                            guiCasa.mostrarCartas(casa.getMano(), true);
                            timerAnimacion.stop();
                            btnPedir.setEnabled(true);
                            btnPlantarse.setEnabled(true);
                            break;
                    }
                    paso++;
                });
            }
        });
        timerAnimacion.setInitialDelay(0);
        timerAnimacion.setRepeats(true);
        timerAnimacion.start();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelMesa = new javax.swing.JPanel();
        panelJugador = new javax.swing.JPanel();
        btnPedir = new javax.swing.JButton();
        btnPlantarse = new javax.swing.JButton();
        btnApostar = new javax.swing.JButton();
        lblPuntosCasa = new javax.swing.JLabel();
        btnJugar = new javax.swing.JButton();
        panelCasa = new javax.swing.JPanel();
        lblPuntosJugador = new javax.swing.JLabel();
        lblPuntosJugador1 = new javax.swing.JLabel();
        lblPuntosJugador2 = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        panelMesa.setBackground(new java.awt.Color(0, 102, 0));
        panelMesa.setBorder(javax.swing.BorderFactory.createMatteBorder(3, 3, 3, 3, new java.awt.Color(102, 102, 0)));

        panelJugador.setBackground(new java.awt.Color(153, 0, 0));

        javax.swing.GroupLayout panelJugadorLayout = new javax.swing.GroupLayout(panelJugador);
        panelJugador.setLayout(panelJugadorLayout);
        panelJugadorLayout.setHorizontalGroup(
            panelJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelJugadorLayout.setVerticalGroup(
            panelJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 261, Short.MAX_VALUE)
        );

        btnPedir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/Pedir.png"))); // NOI18N
        btnPedir.setBorder(null);
        btnPedir.setContentAreaFilled(false);
        btnPedir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPedirActionPerformed(evt);
            }
        });

        btnPlantarse.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/Plantarse.png"))); // NOI18N
        btnPlantarse.setBorderPainted(false);
        btnPlantarse.setContentAreaFilled(false);
        btnPlantarse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlantarseActionPerformed(evt);
            }
        });

        btnApostar.setBackground(new java.awt.Color(153, 102, 0));
        btnApostar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/Apostar.png"))); // NOI18N
        btnApostar.setBorder(null);
        btnApostar.setBorderPainted(false);
        btnApostar.setContentAreaFilled(false);
        btnApostar.setFocusPainted(false);
        btnApostar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApostarActionPerformed(evt);
            }
        });

        lblPuntosCasa.setBackground(new java.awt.Color(255, 255, 255));
        lblPuntosCasa.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 24)); // NOI18N
        lblPuntosCasa.setForeground(new java.awt.Color(255, 255, 255));
        lblPuntosCasa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPuntosCasa.setText("0");
        lblPuntosCasa.setBorder(javax.swing.BorderFactory.createMatteBorder(3, 3, 3, 3, new java.awt.Color(212, 175, 55)));

        btnJugar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/Jugar.png"))); // NOI18N
        btnJugar.setBorder(null);
        btnJugar.setContentAreaFilled(false);
        btnJugar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJugarActionPerformed(evt);
            }
        });

        panelCasa.setBackground(new java.awt.Color(153, 0, 0));

        javax.swing.GroupLayout panelCasaLayout = new javax.swing.GroupLayout(panelCasa);
        panelCasa.setLayout(panelCasaLayout);
        panelCasaLayout.setHorizontalGroup(
            panelCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelCasaLayout.setVerticalGroup(
            panelCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 201, Short.MAX_VALUE)
        );

        lblPuntosJugador.setBackground(new java.awt.Color(255, 255, 255));
        lblPuntosJugador.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 24)); // NOI18N
        lblPuntosJugador.setForeground(new java.awt.Color(255, 255, 255));
        lblPuntosJugador.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPuntosJugador.setText("0");
        lblPuntosJugador.setBorder(javax.swing.BorderFactory.createMatteBorder(3, 3, 3, 3, new java.awt.Color(212, 175, 55)));

        lblPuntosJugador1.setBackground(new java.awt.Color(255, 255, 255));
        lblPuntosJugador1.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 14)); // NOI18N
        lblPuntosJugador1.setForeground(new java.awt.Color(153, 153, 153));
        lblPuntosJugador1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPuntosJugador1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/ptsCasa.png"))); // NOI18N

        lblPuntosJugador2.setBackground(new java.awt.Color(255, 255, 255));
        lblPuntosJugador2.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 14)); // NOI18N
        lblPuntosJugador2.setForeground(new java.awt.Color(153, 153, 153));
        lblPuntosJugador2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPuntosJugador2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/ptsJugador.png"))); // NOI18N

        btnSalir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/GUI/img/x.png"))); // NOI18N
        btnSalir.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(212, 175, 55)));
        btnSalir.setContentAreaFilled(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelMesaLayout = new javax.swing.GroupLayout(panelMesa);
        panelMesa.setLayout(panelMesaLayout);
        panelMesaLayout.setHorizontalGroup(
            panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMesaLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(btnApostar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnJugar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 321, Short.MAX_VALUE)
                .addComponent(btnPedir, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnPlantarse, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
            .addGroup(panelMesaLayout.createSequentialGroup()
                .addGap(79, 79, 79)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(90, 90, 90))
            .addGroup(panelMesaLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblPuntosJugador2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblPuntosJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblPuntosJugador1, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPuntosCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(44, 44, 44))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelMesaLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelMesaLayout.setVerticalGroup(
            panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelMesaLayout.createSequentialGroup()
                .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPuntosJugador1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPuntosJugador2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPuntosJugador)
                    .addComponent(lblPuntosCasa))
                .addGap(18, 18, 18)
                .addComponent(panelCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnPlantarse, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelMesaLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(panelMesaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnJugar, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnApostar, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(btnPedir, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelMesa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelMesa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnJugarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJugarActionPerformed
        // TODO add your handling code here:
        jugarNuevamente();
    }//GEN-LAST:event_btnJugarActionPerformed

    private void btnApostarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApostarActionPerformed
        // TODO add your handling code here:
        apostar();
    }//GEN-LAST:event_btnApostarActionPerformed

    private void btnPlantarseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlantarseActionPerformed
        // TODO add your handling code here:
        plantarse();
    }//GEN-LAST:event_btnPlantarseActionPerformed

    private void btnPedirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPedirActionPerformed
        // TODO add your handling code here:
        pedirCarta();
    }//GEN-LAST:event_btnPedirActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnSalirActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJacK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJacK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJacK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJacK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GUIBlackJacK().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApostar;
    private javax.swing.JButton btnJugar;
    private javax.swing.JButton btnPedir;
    private javax.swing.JButton btnPlantarse;
    private javax.swing.JButton btnSalir;
    private javax.swing.JLabel lblPuntosCasa;
    private javax.swing.JLabel lblPuntosJugador;
    private javax.swing.JLabel lblPuntosJugador1;
    private javax.swing.JLabel lblPuntosJugador2;
    private javax.swing.JPanel panelCasa;
    private javax.swing.JPanel panelJugador;
    private javax.swing.JPanel panelMesa;
    // End of variables declaration//GEN-END:variables
}
