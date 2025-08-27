package com.gensurv;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.GradientPaint;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JComponent;

public class TitlePaint extends JComponent {
    String text = "";

    public TitlePaint(String text) {
        this.text = text;
    } 

    public void paintComponent(Graphics g){
        if (g instanceof Graphics2D) {
            Paint p = new GradientPaint(0.0f, 0.0f, new Color(0,0,255),
                    getWidth(), getHeight(), new Color(224,102,102), true);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setPaint(p);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("", Font.PLAIN, 12));
            g2d.drawString(this.text, 10, 15);
            super.paintComponent(g);
        } else {
            super.paintComponent(g);
        }
    }
}
