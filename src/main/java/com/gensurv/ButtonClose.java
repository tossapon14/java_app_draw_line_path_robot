package com.gensurv;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class ButtonClose extends JPanel {
    private int round = 20;
    private int size = 20;
    JLabel text;

    public ButtonClose(int round) {
        this();
        this.round = round;

    }

    public ButtonClose() {
        setPreferredSize(new Dimension(size, size));
        setLayout(new GridBagLayout());
        setBackground(new Color(0, 0, 0, 0));
        setOpaque(false);
        // text = new JLabel("x");
        text = new JLabel("x");
        add(text);
    }

    public void setForegroundC(Color color) {
        text.setForeground(color);
    }

    public ButtonClose(int size, int round) {
        this();
        this.round = round;
        this.size = size;
        setPreferredSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics grphcs) {
        Graphics2D g2 = (Graphics2D) grphcs.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        int width = getWidth();
        int height = getHeight();
        int roundX = Math.min(width, round);
        int roundY = Math.min(height, round);
        Area area = new Area(new RoundRectangle2D.Double(0, 0, width, height, roundX, roundY));
        g2.fill(area);
        g2.dispose();
        super.paintComponent(grphcs);
    }

}
