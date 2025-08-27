package com.gensurv;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

public class FileNamePane extends JButton implements MouseListener {
    private Color bg;
    private boolean show = false;
    private boolean effaceEye = true;

    public FileNamePane() {
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        setBorder(new EmptyBorder(5, 0, 0, 0));
        setBackground(new Color(0, 0, 0, 0));
        bg = new Color(0, 0, 0, 0);
        addMouseListener(this);
    }

    public boolean getShow() {
        return show;
    }
    public void setBg(boolean bg){
        setBackground( bg?new Color(131, 254, 245):new Color(0, 0, 0, 0));
        this.show =bg;
    }

    public void setVisible(boolean s) {
        if (s) {
            setBackground(new Color(0, 0, 0, 0));
         } else {
            setBackground(Color.GRAY);
         }
         this.show = false;
         effaceEye = s;
    }

    public boolean switchShow() {
        show = !show;
        if (show) {
            bg=new Color(131, 254, 245);
        } else {
            bg = new Color(0, 0, 0, 0);
        }
        setBackground(bg);
        return show;
    }

    @Override
    public String toString() {
        return "filename o o o o o";
    }

    @Override
    protected void paintComponent(Graphics grphcs) {
        Graphics2D g2 = (Graphics2D) grphcs.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        g2.setColor(getBackground());
        Area area = new Area(new Rectangle2D.Double(0, 0, width, height));
        g2.fill(area);
        // g2.setColor(show ? Color.blue : Color.gray);
        // g2.drawRect(0, 0, width - 1, height - 1);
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
        if (!show&&effaceEye) {
            setBackground(new Color(205,254,251));
        }

    }

    /** hide border when mouse not hover */
    @Override
    public void mouseExited(MouseEvent e) {
        if (!show&&effaceEye) {
            setBackground(new Color(0, 0, 0, 0));
        }

    }

}
