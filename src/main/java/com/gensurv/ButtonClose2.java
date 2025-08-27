package com.gensurv;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class ButtonClose2 extends JButton implements MouseListener {
    private int round = 14;
    private int size = 14;
    JLabel text;

    public ButtonClose2(String _text, int round) {
        this(_text);
        this.round = round;

    }

    public ButtonClose2(String _text) {
        text = new JLabel(_text);
        text.setOpaque(false);
        text.setForeground(Color.BLACK);
        text.setFont(new Font("sans-serif", Font.PLAIN, 10));
        setPreferredSize(new Dimension(size, size));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setBackground(new Color(0, 0, 0, 0));
        setBorder(new EmptyBorder(0, 0, 1, 0));
        setLayout(new GridBagLayout());
        setOpaque(false);
        add(text);
        addMouseListener(this);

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

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    /** show border button when mouse hover */
    @Override
    public void mouseEntered(MouseEvent e) {
        setBackground(new Color(0, 0, 0, 25));
        text.setForeground(Color.RED);
    }

    /** hide border when mouse not hover */
    @Override
    public void mouseExited(MouseEvent e) {
        setBackground(new Color(0, 0, 0, 0));
        text.setForeground(Color.BLACK);
    }
}
