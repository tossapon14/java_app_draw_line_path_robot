package com.gensurv;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

//*  canvas position point must p.x*zoom because dynamic position when zoom in zoom out */
public class MycanvasFocus extends JLabel {
    private final DecimalFormat df3 = new DecimalFormat("0.000");
    private BufferedImage myPicture;
    private int width;
    private int height;
    private WaypointModel modelWaypoint;
    private double zoom = 1;
    private boolean grid = false;
    private int[] rect;
    private boolean rectShow = false;
    private PointDouble[] pointEdit;
    private List<PointDouble> pointMark = new ArrayList<PointDouble>();
    Object[][] pointData;
    private int[] pointFocus;
    private double gridStartX = 0;
    private double gridStartY = 0;
    private double memoX, memoY;
    private double gridDistance = 20.0; // pixel
    private boolean showText = true;
    private boolean showOriginPoint = true;
    double pointsize = 8.0, pointsize2 = 10.0;

    public MycanvasFocus(BufferedImage image, int width, int height, WaypointModel model, PointDouble[] pointEdit,
            Object[][] pointData, int[] pointFocus, List<PointDouble> pointMark) {

        this.myPicture = image;
        this.width = width;
        this.height = height;
        this.modelWaypoint = model;
        this.pointEdit = pointEdit;
        this.pointData = pointData;
        this.pointFocus = pointFocus;
        this.pointMark = pointMark;
        setLayout(null);
        setAutoscrolls(true);
        setVisible(false);
    }

    public void initTanslateImage(int orx, int ory, int w, int h) {
        setBounds(orx, ory, w, h);
        setVisible(true);
    }

    public void setGridDistance(double d) {
        gridDistance = d / 5.0;
        repaint();
    }

    public void setPointsEdit(PointDouble[] p) {
        this.pointEdit = p;
        repaint();
    }


    public void moveGrid(String s) {
        if (this.grid) {
            switch (s) {
                case "a": // do <=
                    memoX = memoX - 1 / zoom;
                    break;
                case "d": // do =>
                    memoX = memoX + 1 / zoom;
                    break;
                case "w": // do .^
                    memoY = memoY - 1 / zoom;
                    break;
                case "s": // do .V
                    memoY = memoY + 1 / zoom;
                    break;

            }
            if (Math.abs(memoX) > gridDistance * zoom) {
                gridStartX = 0;
            }
            if (Math.abs(memoY) > gridDistance * zoom) {
                gridStartY = 0;
            }
            gridStartX = memoX * zoom;
            gridStartY = memoY * zoom;
            repaint();
        }

    }

    public void drawRect(int x1, int y1, int x2, int y2, boolean show) {
        rect = new int[] { x1, y1, x2, y2 };
        rectShow = show;
        repaint();
    }

    public void setGrid(boolean show) {
        this.grid = show;
        repaint();
    }

    public void setshowText(boolean d) {
        this.showText = d;
        repaint();
    }

    public void setOriginPoint(boolean d) {
        this.showOriginPoint = d;
        repaint();
    }

    public void reSize(int orx, int ory, int w, int h, double zoom) { // resize when it have points
        this.zoom = zoom;
        this.width = w;
        this.height = h;
        if (grid) {
            gridStartX = memoX * zoom;
            gridStartY = memoY * zoom;
            if (Math.abs(gridStartX) > gridDistance * zoom) {
                gridStartX = 0;
            }
            if (Math.abs(gridStartY) > gridDistance * zoom) {
                gridStartY = 0;
            }
        }

        pointsize2 = 10 * this.zoom;
        if (pointsize2 < 2) {
            pointsize2 = 2;
        }
        setBounds(orx, ory, width, height);

    }
    // * canvas position point must p.x*zoom because dynamic position when zoom in
    // zoom out */

    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawImage(myPicture, 0, 0, this.width, this.height, null);
        if (grid) {
            // grid X
            g2d.setColor(Color.BLUE);
            for (double i = gridStartX; i < this.width; i += gridDistance * zoom) {
                g2d.draw(new Line2D.Double(i, 0, i, this.height));
            }
            // grid Y
            for (double j = gridStartY; j < this.height; j += gridDistance * zoom) {
                g2d.draw(new Line2D.Double(0, j, this.width, j));
            }
        }
        if (!this.pointMark.isEmpty()) {
            g2d.setColor(Color.MAGENTA);
            for (PointDouble p : this.pointMark) {
                double px = p.x * zoom - pointsize2 / 2;
                double py = p.y * zoom - pointsize2 / 2;
                Rectangle2D rect = new Rectangle2D.Double(px, py, pointsize2, pointsize2);
                g2d.fill(rect);
            }
        }
        if (rectShow) {
            g2d.setColor(new Color(255, 0, 0, 50));
            g2d.fillRect(rect[0], rect[1], rect[2], rect[3]);
            g2d.setColor(new Color(255, 0, 0));
            g2d.drawRect(rect[0], rect[1], rect[2], rect[3]);
        }
        if (this.showOriginPoint) {
            g2d.setColor(new Color(39, 212, 241));
            PointDouble[] waypointOneFile = this.modelWaypoint.getWaypoint(); // original point
            for (int i = 0; i < waypointOneFile.length; i++) {
                PointDouble p = waypointOneFile[i];
                double px = p.x * zoom - pointsize / 2;
                double py = p.y * zoom - pointsize / 2;
                Ellipse2D.Double shape = new Ellipse2D.Double(px, py, pointsize, pointsize);
                g2d.fill(shape);
            }
        }

        for (int i = 0; i < pointEdit.length; i++) {
            PointDouble p = pointEdit[i];
            double px = p.x * zoom - pointsize / 2;
            double py = p.y * zoom - pointsize / 2;
            if (pointFocus[i] == 2) {
                g2d.setColor(new Color(0, 255, 0));
                g2d.fill(new Ellipse2D.Double(px - 6, py - 6, 20, 20));
            }
            Ellipse2D.Double shape = new Ellipse2D.Double(px, py, pointsize, pointsize);
            g2d.setColor(Color.RED);
            g2d.fill(shape);
            if (showText) {
                g2d.setColor(Color.blue);
                g2d.setFont(new Font("", Font.PLAIN, 10));
                g2d.drawString(df3.format(Double.parseDouble((String) this.pointData[i][2])), (int) px + 12,
                        (int) py - 6);

            }

        }
        g2d.dispose();

    }
}
