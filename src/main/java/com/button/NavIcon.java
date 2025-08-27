package com.button;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class NavIcon extends JButton {
    private String mode;
    private String currentMode = "";
    public NavIcon(String text, Image icon) {
        super(text);
        mode = text;
        Image newimg = icon.getScaledInstance(22, 22, java.awt.Image.SCALE_SMOOTH);
        ImageIcon imageIcon = new ImageIcon(newimg);
        setIcon(imageIcon);
        setPreferredSize(new Dimension(80, 25));
        setFont(new Font("Arial", Font.PLAIN, 14));
        setBorder(null);
        setBackground(Color.white);
        setBorderPainted(false);
        setFocusPainted(false);
        // setContentAreaFilled(false);
        addMouseListener(this.mouseListener);
    }

    public String getMode() {
        return this.mode;
    }

    public void setcurrentMode(String str) {

        this.currentMode = str;
        if (str == this.mode) {
            setBorderPainted(true);
            setBorder(BorderFactory.createLoweredBevelBorder());
                setBackground(new Color(224,224,224));
        } else {
            setBorderPainted(false);
            setBackground(Color.white);
        }
    }

    MouseListener mouseListener = new MouseListener() {
        @Override
        public void mouseEntered(MouseEvent e) {
            setBackground(new Color(203,199,255));

        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (currentMode == mode) {
                setBackground(new Color(224,224,224));
            } else {
                setBackground(Color.white);}

        }

        @Override
        public void mouseClicked(MouseEvent arg0) {
        }

        @Override
        public void mousePressed(MouseEvent arg0) {
        }

        @Override
        public void mouseReleased(MouseEvent arg0) {
        }
    };
}
