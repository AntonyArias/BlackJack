package GUI;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

public class PanelFondoMesa extends JPanel {
    private final Color colorBorde;
    
    public PanelFondoMesa(Color colorBorde) {
        this.colorBorde = colorBorde;
        setOpaque(false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        GradientPaint gradiente = new GradientPaint(
            0, 0, new Color(0, 100, 0), 
            getWidth(), getHeight(), new Color(0, 60, 0)
        );
        g2d.setPaint(gradiente);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(colorBorde);
        g2d.setStroke(new java.awt.BasicStroke(8));
        g2d.drawRoundRect(4, 4, getWidth()-8, getHeight()-8, 20, 20);
        
        g2d.setColor(new Color(212, 175, 55, 50));
        int diametro = Math.min(getWidth(), getHeight()) - 100;
        g2d.fillOval(
            (getWidth() - diametro)/2, 
            (getHeight() - diametro)/2, 
            diametro, diametro
        );
    }
}