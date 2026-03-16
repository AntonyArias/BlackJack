package GUI2;

import java.awt.BorderLayout;
import javax.swing.JOptionPane;
import logica.*;

public class GUIBlackJack extends javax.swing.JFrame {

    private Jugador jugador;
    private Casa casa;
    private BlackJack juego;
    private GUIJugador guiJugador;
    private GUICasa guiCasa;
    private boolean juegoEnCurso;
    private int xMouse, yMouse;

    public GUIBlackJack() {
        initComponents();
        
        setLocationRelativeTo(null);
        configurarEstadoInicial();
    }

    private void terminarRonda() {
        btnPedir.setEnabled(false);
        btnPlantarse.setEnabled(false);
        btnApostar.setEnabled(true);
        btnJugar.setText("Jugar de nuevo");
        btnJugar.setEnabled(false);
        monto.setEnabled(true);
        monto.setText("");
        juegoEnCurso = false;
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
        mostrarCartasIniciales();
        actualizarPuntos();
        btnPedir.setEnabled(true);
        btnPlantarse.setEnabled(true);
        btnApostar.setEnabled(false);
        btnJugar.setEnabled(false);
        juegoEnCurso = true;
    }

    private void configurarEstadoInicial() {
        btnPedir.setEnabled(false);
        btnPlantarse.setEnabled(false);
        btnApostar.setEnabled(true);
        btnJugar.setEnabled(false);
        juegoEnCurso = false;
        monto.setText("");
    }

    private void apostar() {
        try {
            int montoApuesta = Integer.parseInt(monto.getText());
            if (montoApuesta <= 0) {
                JOptionPane.showMessageDialog(this, "La apuesta debe ser mayor a cero", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (jugador == null) {
                jugador = new Jugador();
            }
            if (jugador.apostar(montoApuesta)) {
                JOptionPane.showMessageDialog(this, "Apuesta realizada: $" + montoApuesta);
                btnJugar.setEnabled(true);
                btnApostar.setEnabled(false);
                monto.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Saldo insuficiente", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarCartasIniciales() {
        guiJugador.mostrarMano();
        guiCasa.mostrarCartas(casa.getMano(), true);
    }

    private void actualizarPuntos() {
        lblPuntosJugador.setText("Puntos: " + jugador.puntaje());
        lblPuntosCasa.setText(casa.getMano().size() > 0 ? "Puntos: ?" : "Puntos: 0");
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
        juego.turnoDealer();
        guiCasa.revelarCartas(casa.getMano());
        actualizarPuntosFinales();
        determinarResultado();
        terminarRonda();
    }

    private void actualizarPuntosFinales() {
        lblPuntosJugador.setText("Puntos: " + jugador.puntaje());
        lblPuntosCasa.setText("Puntos: " + casa.puntaje());
    }

    private void determinarResultado() {
        int puntosJugador = jugador.puntaje();
        int puntosCasa = casa.puntaje();
        int apuestaActual = jugador.getApuestaActual();
        int saldoAnterior = jugador.getSaldo() + apuestaActual; // Saldo antes de resolver apuesta
        String mensaje = "";
        
     
        if (puntosJugador > 21) {
            jugador.perderApuesta();
            mensaje = String.format("Te pasaste de 21. Pierdes $%d\nSaldo anterior: $%d\nSaldo actual: $%d",
                    apuestaActual, saldoAnterior, jugador.getSaldo());
        } else if (puntosCasa > 21) {
            jugador.ganarApuesta();
            mensaje = String.format("La casa se pasó de 21. ¡Ganas $%d!\nSaldo anterior: $%d\nSaldo actual: $%d",
                    apuestaActual * 2, saldoAnterior, jugador.getSaldo());
        } else if (puntosJugador > puntosCasa) {
            jugador.ganarApuesta();
            mensaje = String.format("¡Ganaste! %d vs %d. Ganas $%d!\nSaldo anterior: $%d\nSaldo actual: $%d",
                    puntosJugador, puntosCasa, apuestaActual * 2, saldoAnterior, jugador.getSaldo());
        } else if (puntosJugador < puntosCasa) {
            jugador.perderApuesta();
            mensaje = String.format("Perdiste. %d vs %d. Pierdes $%d\nSaldo anterior: $%d\nSaldo actual: $%d",
                    puntosJugador, puntosCasa, apuestaActual, saldoAnterior, jugador.getSaldo());
        } else {
            jugador.empatarApuesta();
            mensaje = String.format("Empate. %d vs %d. Recuperas tu apuesta de $%d\nSaldo anterior: $%d\nSaldo actual: $%d",
                    puntosJugador, puntosCasa, apuestaActual, saldoAnterior, jugador.getSaldo());
        }

        JOptionPane.showMessageDialog(this, mensaje, "Resultado", JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    public void salir(){
        System.exit(0);
    }
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPasswordField1 = new javax.swing.JPasswordField();
        panelJuego = new javax.swing.JPanel();
        panelFondo = new javax.swing.JPanel();
        panelUi = new javax.swing.JPanel();
        panelInfo = new javax.swing.JPanel();
        btnSalir = new javax.swing.JButton();
        lblMonto = new javax.swing.JLabel();
        monto = new javax.swing.JTextField();
        panelFondoCasa = new javax.swing.JPanel();
        lblPuntosJugador = new javax.swing.JLabel();
        panelFondoJugador = new javax.swing.JPanel();
        lblPuntosCasa = new javax.swing.JLabel();
        lblMonto1 = new javax.swing.JLabel();
        lblMonto2 = new javax.swing.JLabel();
        panelCasa = new javax.swing.JPanel();
        panelControles = new javax.swing.JPanel();
        panelJugador = new javax.swing.JPanel();
        panelBotones = new javax.swing.JPanel();
        panelBotoncitos = new javax.swing.JPanel();
        btnJugar = new javax.swing.JButton();
        btnPedir = new javax.swing.JButton();
        btnPlantarse = new javax.swing.JButton();
        btnApostar = new javax.swing.JButton();
        jlbCreditos = new javax.swing.JLabel();

        jPasswordField1.setText("jPasswordField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        panelJuego.setBackground(new java.awt.Color(35, 0, 27));

        panelFondo.setBackground(new java.awt.Color(115, 23, 71));

        panelUi.setBackground(new java.awt.Color(152, 56, 67));

        panelInfo.setBackground(new java.awt.Color(213, 91, 105));
        panelInfo.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                panelInfoMouseDragged(evt);
            }
        });
        panelInfo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelInfoMouseEntered(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                panelInfoMousePressed(evt);
            }
        });

        btnSalir.setBackground(new java.awt.Color(204, 0, 51));
        btnSalir.setFont(new java.awt.Font("Rockwell Condensed", 1, 18)); // NOI18N
        btnSalir.setForeground(new java.awt.Color(255, 255, 51));
        btnSalir.setText("SALIR");
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        lblMonto.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblMonto.setForeground(new java.awt.Color(255, 204, 255));
        lblMonto.setText("MONTO A APOSTAR");

        monto.setBackground(new java.awt.Color(51, 0, 39));
        monto.setFont(new java.awt.Font("Segoe UI Symbol", 1, 18)); // NOI18N
        monto.setForeground(new java.awt.Color(255, 255, 0));
        monto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                montoActionPerformed(evt);
            }
        });

        panelFondoCasa.setBackground(new java.awt.Color(51, 0, 39));
        panelFondoCasa.setForeground(new java.awt.Color(51, 204, 0));

        lblPuntosJugador.setFont(new java.awt.Font("Segoe UI Symbol", 1, 18)); // NOI18N
        lblPuntosJugador.setForeground(new java.awt.Color(255, 255, 0));

        javax.swing.GroupLayout panelFondoCasaLayout = new javax.swing.GroupLayout(panelFondoCasa);
        panelFondoCasa.setLayout(panelFondoCasaLayout);
        panelFondoCasaLayout.setHorizontalGroup(
            panelFondoCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFondoCasaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPuntosJugador, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelFondoCasaLayout.setVerticalGroup(
            panelFondoCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFondoCasaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPuntosJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelFondoJugador.setBackground(new java.awt.Color(51, 0, 39));
        panelFondoJugador.setForeground(new java.awt.Color(0, 0, 0));

        lblPuntosCasa.setFont(new java.awt.Font("Segoe UI Symbol", 1, 18)); // NOI18N
        lblPuntosCasa.setForeground(new java.awt.Color(255, 255, 0));

        javax.swing.GroupLayout panelFondoJugadorLayout = new javax.swing.GroupLayout(panelFondoJugador);
        panelFondoJugador.setLayout(panelFondoJugadorLayout);
        panelFondoJugadorLayout.setHorizontalGroup(
            panelFondoJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFondoJugadorLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPuntosCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelFondoJugadorLayout.setVerticalGroup(
            panelFondoJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFondoJugadorLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPuntosCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        lblMonto1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblMonto1.setForeground(new java.awt.Color(255, 204, 255));
        lblMonto1.setText("PUNTOS CASA");

        lblMonto2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblMonto2.setForeground(new java.awt.Color(255, 204, 255));
        lblMonto2.setText("PUNTOS JUGADOR");

        javax.swing.GroupLayout panelInfoLayout = new javax.swing.GroupLayout(panelInfo);
        panelInfo.setLayout(panelInfoLayout);
        panelInfoLayout.setHorizontalGroup(
            panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMonto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(monto))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelInfoLayout.createSequentialGroup()
                        .addComponent(panelFondoCasa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelFondoJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                    .addGroup(panelInfoLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(lblMonto1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(52, 52, 52)
                        .addComponent(lblMonto2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(43, 43, 43)))
                .addComponent(btnSalir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelInfoLayout.setVerticalGroup(
            panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnSalir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelInfoLayout.createSequentialGroup()
                        .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblMonto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblMonto1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblMonto2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(monto)
                            .addComponent(panelFondoCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelFondoJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );

        javax.swing.GroupLayout panelUiLayout = new javax.swing.GroupLayout(panelUi);
        panelUi.setLayout(panelUiLayout);
        panelUiLayout.setHorizontalGroup(
            panelUiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelUiLayout.setVerticalGroup(
            panelUiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCasa.setBackground(new java.awt.Color(51, 0, 39));

        javax.swing.GroupLayout panelCasaLayout = new javax.swing.GroupLayout(panelCasa);
        panelCasa.setLayout(panelCasaLayout);
        panelCasaLayout.setHorizontalGroup(
            panelCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelCasaLayout.setVerticalGroup(
            panelCasaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 195, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelFondoLayout = new javax.swing.GroupLayout(panelFondo);
        panelFondo.setLayout(panelFondoLayout);
        panelFondoLayout.setHorizontalGroup(
            panelFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFondoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelCasa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(panelUi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelFondoLayout.setVerticalGroup(
            panelFondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFondoLayout.createSequentialGroup()
                .addComponent(panelUi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCasa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelControles.setBackground(new java.awt.Color(115, 23, 71));

        panelJugador.setBackground(new java.awt.Color(51, 0, 39));

        javax.swing.GroupLayout panelJugadorLayout = new javax.swing.GroupLayout(panelJugador);
        panelJugador.setLayout(panelJugadorLayout);
        panelJugadorLayout.setHorizontalGroup(
            panelJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelJugadorLayout.setVerticalGroup(
            panelJugadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 250, Short.MAX_VALUE)
        );

        panelBotones.setBackground(new java.awt.Color(152, 56, 67));

        panelBotoncitos.setBackground(new java.awt.Color(213, 91, 105));

        btnJugar.setBackground(new java.awt.Color(153, 0, 153));
        btnJugar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnJugar.setForeground(new java.awt.Color(153, 255, 255));
        btnJugar.setText("Jugar");
        btnJugar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnJugar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJugarActionPerformed(evt);
            }
        });

        btnPedir.setBackground(new java.awt.Color(153, 0, 51));
        btnPedir.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        btnPedir.setForeground(new java.awt.Color(204, 153, 255));
        btnPedir.setText("Pedir");
        btnPedir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPedirActionPerformed(evt);
            }
        });

        btnPlantarse.setBackground(new java.awt.Color(153, 0, 0));
        btnPlantarse.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        btnPlantarse.setForeground(new java.awt.Color(255, 102, 102));
        btnPlantarse.setText("Plantarse");
        btnPlantarse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlantarseActionPerformed(evt);
            }
        });

        btnApostar.setBackground(new java.awt.Color(102, 255, 0));
        btnApostar.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        btnApostar.setForeground(new java.awt.Color(255, 255, 204));
        btnApostar.setText("Apostar");
        btnApostar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApostarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelBotoncitosLayout = new javax.swing.GroupLayout(panelBotoncitos);
        panelBotoncitos.setLayout(panelBotoncitosLayout);
        panelBotoncitosLayout.setHorizontalGroup(
            panelBotoncitosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBotoncitosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnJugar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPedir, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPlantarse, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnApostar, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        panelBotoncitosLayout.setVerticalGroup(
            panelBotoncitosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBotoncitosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelBotoncitosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnJugar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPedir, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPlantarse, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnApostar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout panelBotonesLayout = new javax.swing.GroupLayout(panelBotones);
        panelBotones.setLayout(panelBotonesLayout);
        panelBotonesLayout.setHorizontalGroup(
            panelBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBotonesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelBotoncitos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelBotonesLayout.setVerticalGroup(
            panelBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBotonesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelBotoncitos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout panelControlesLayout = new javax.swing.GroupLayout(panelControles);
        panelControles.setLayout(panelControlesLayout);
        panelControlesLayout.setHorizontalGroup(
            panelControlesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelControlesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelJugador, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(panelBotones, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelControlesLayout.setVerticalGroup(
            panelControlesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelControlesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelJugador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jlbCreditos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jlbCreditos.setForeground(new java.awt.Color(255, 102, 102));
        jlbCreditos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jlbCreditos.setText("G R U P O       R O S A D O");

        javax.swing.GroupLayout panelJuegoLayout = new javax.swing.GroupLayout(panelJuego);
        panelJuego.setLayout(panelJuegoLayout);
        panelJuegoLayout.setHorizontalGroup(
            panelJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelFondo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelControles, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(panelJuegoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jlbCreditos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelJuegoLayout.setVerticalGroup(
            panelJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJuegoLayout.createSequentialGroup()
                .addComponent(panelFondo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelControles, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jlbCreditos)
                .addGap(11, 11, 11))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelJuego, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelJuego, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        salir();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void panelInfoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelInfoMouseEntered
        
         
    }//GEN-LAST:event_panelInfoMouseEntered

    private void panelInfoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelInfoMousePressed
         xMouse = evt.getX();   
         yMouse = evt.getY(); 
    }//GEN-LAST:event_panelInfoMousePressed

    private void panelInfoMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelInfoMouseDragged
        int x = evt.getXOnScreen(); 
        int y = evt.getYOnScreen(); 
        this.setLocation( x - xMouse, y - yMouse);
    }//GEN-LAST:event_panelInfoMouseDragged

    private void montoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_montoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_montoActionPerformed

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
            java.util.logging.Logger.getLogger(GUIBlackJack.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJack.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJack.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GUIBlackJack.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GUIBlackJack().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApostar;
    private javax.swing.JButton btnJugar;
    private javax.swing.JButton btnPedir;
    private javax.swing.JButton btnPlantarse;
    private javax.swing.JButton btnSalir;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JLabel jlbCreditos;
    private javax.swing.JLabel lblMonto;
    private javax.swing.JLabel lblMonto1;
    private javax.swing.JLabel lblMonto2;
    private javax.swing.JLabel lblPuntosCasa;
    private javax.swing.JLabel lblPuntosJugador;
    private javax.swing.JTextField monto;
    private javax.swing.JPanel panelBotoncitos;
    private javax.swing.JPanel panelBotones;
    private javax.swing.JPanel panelCasa;
    private javax.swing.JPanel panelControles;
    private javax.swing.JPanel panelFondo;
    private javax.swing.JPanel panelFondoCasa;
    private javax.swing.JPanel panelFondoJugador;
    private javax.swing.JPanel panelInfo;
    private javax.swing.JPanel panelJuego;
    private javax.swing.JPanel panelJugador;
    private javax.swing.JPanel panelUi;
    // End of variables declaration//GEN-END:variables
}
