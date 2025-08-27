package com.gensurv;

import java.awt.Image;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class Gridbtn extends JButton {
 private Image grid2, disgrid2;
 private boolean show = false;

 public boolean setGrid(){
     show = !show;
     setIcon(show?new ImageIcon(disgrid2):new ImageIcon(grid2));
     return show;
 }
 public Gridbtn() throws IOException{
    Image image = ImageIO.read( getClass().getClassLoader().getResourceAsStream("images/pixels.png"));// transform it
    grid2 = image.getScaledInstance(24, 24, java.awt.Image.SCALE_SMOOTH); // scale it the smooth way
    Image image2 = ImageIO.read( getClass().getClassLoader().getResourceAsStream("images/dispixels.png")); // transform it
    disgrid2 = image2.getScaledInstance(24, 24, java.awt.Image.SCALE_SMOOTH); // scale it the smooth way
    setIcon(new ImageIcon(grid2));
    setFocusPainted(false);
    setContentAreaFilled(false);
    setBorderPainted(false);
 }
  
}