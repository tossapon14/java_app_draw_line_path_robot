package com.gensurv;

import java.awt.Color;
import java.awt.Dimension;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import java.awt.Image;

public class EyeButton extends JButton {
    private int size = 14;
    Image visible2;
    Image hidden2;
    private Dot dot;
    private boolean show = true;

    public EyeButton(Dot dot) {
        try {
            Image image = ImageIO.read( getClass().getClassLoader().getResourceAsStream("images/view.png")); // transform it
            visible2 = image.getScaledInstance(12, 12, java.awt.Image.SCALE_SMOOTH); // scale it the smooth way
            Image image2 =ImageIO.read( getClass().getClassLoader().getResourceAsStream("images/invisible.png"));// transform it
            hidden2 = image2.getScaledInstance(12, 12, java.awt.Image.SCALE_SMOOTH); // scale it the smooth way
            this.dot=dot;
            setIcon(new ImageIcon(visible2));
            setPreferredSize(new Dimension(size, size));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
    public boolean getVisible(){return show;};

    public boolean setSwichShow() {
        show =!show;
        if (show) {
            setIcon(new ImageIcon(visible2));
            dot.setBackground(Color.GREEN);
        } else {
            setIcon(new ImageIcon(hidden2));
            dot.setBackground(new Color(245,245,245));
        }
        return show;
    }
}
