package com.gensurv;

import java.awt.*;
import java.awt.geom.Ellipse2D;

import javax.swing.JPanel;

public class Dot extends JPanel {
    public Dot(){
        setOpaque(false);
        setBackground(Color.GREEN);
    }
    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Create a graphics2d object.
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Set the color to black.
        g2.setColor(getBackground());

        // Create an ellipse object.
        Ellipse2D circle = new Ellipse2D.Double(0, 0, 8, 8);

        // Draw the circle.
        g2.fill(circle);
        g2.dispose();
    }
}
