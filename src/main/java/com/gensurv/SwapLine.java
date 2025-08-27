package com.gensurv;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

public class SwapLine extends JComponent {
    /**
     * 
     */
    public SwapLine(){};

    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(121,125,125) );
        g2.setStroke(new BasicStroke(6));
        g2.drawLine(0, 0, getWidth(),0);
        g2.drawLine(getWidth(),0, getWidth(),getHeight());
        g2.drawLine(0, getHeight(),getWidth(),getHeight());
        g2.dispose();
    }
}
