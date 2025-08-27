package com.gensurv;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class DemoCustomTab extends JPanel {

    Layout mainlayout;
    ButtonClose btn;
    String keyid;

    /** JPanel contain a JLabel and a JButton to close */
    public DemoCustomTab(Layout mainLayout, String keyid) {
        this.mainlayout = mainLayout;
        this.keyid = keyid;
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(
                2, // top
                2, // left
                2, // bottom
                2) // right
        );
        setOpaque(false);
        addLabel();
        addButton();
    }

    private void addButton() {
        btn = new ButtonClose();
        btn.addMouseListener(mouseListener);
        add(btn);
    }

    private void addLabel() {
        JLabel label = new JLabel() {
            /** set text for JLabel, it will title of tab */
            public String getText() {
                int index = mainlayout.tabbedPane.indexOfTabComponent(DemoCustomTab.this);
                if (index != -1) {
                    return mainlayout.tabbedPane.getTitleAt(index);
                }
                return null;
            }
        };
        /** add more space between the label and the button */
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setBorder(new EmptyBorder(0, 0, 0, 10));
        label.setFont(new Font("sans-serif", Font.PLAIN, 12));
        add(label);
    }

    MouseListener mouseListener = new MouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
            int index = mainlayout.tabbedPane
                    .indexOfTabComponent(DemoCustomTab.this);
            if (index != -1) {
                mainlayout.removeTab(index, keyid);
            }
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
            btn.setForegroundC(Color.RED);
            btn.setBackground(new Color(0, 0, 0, 50));
        }

        /** hide border when mouse not hover */
        @Override
        public void mouseExited(MouseEvent e) {
            btn.setForegroundC(Color.BLACK);
            btn.setBackground(new Color(0, 0, 0, 0));
        }
    };

}
