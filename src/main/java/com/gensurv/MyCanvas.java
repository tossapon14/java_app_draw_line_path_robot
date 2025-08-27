package com.gensurv;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.*;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class MyCanvas extends JLabel {
    private PointDouble[] pointsDot = {};
    private List<PointDouble> pointMarker = new ArrayList<>();
    private PointDouble[] pointLine = {};
    private ArrayList<WaypointModel> modelWaypoint = new ArrayList<WaypointModel>();
    private BufferedImage myPicture;
    private int width;
    private int height;
    private double zoom = 1;
    private double gridStartX = 0;
    private double gridStartY = 0;
    private double memoX, memoY;
    private double gridDistance = 20.0; // pixel
    private String[] nodeName = { "", "" };
    private PointDouble[] arrow = new PointDouble[0];
    private double pointsize = 10.0, pointsize2 = 10.0, lineSize = 3.0, lineSizeFirs = 15.0, lineSizeLast = 15.0; // pointsize = click dot
                                                                                         // (Color.GREEN)
    // pointsize2 = marker rectangle (Color.MAGENTA)
    // lineSize = red dot (Color.RED)
    private boolean showNode = true;
    private boolean showArrow = true;
    private boolean grid = false;
    private boolean rainbow = false;
    private ArrayList<String> checkNode = new ArrayList<String>();


    public MyCanvas(BufferedImage image, int width, int height) {
        this.myPicture = image;
        this.width = width;
        this.height = height;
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

    public void setRainbow(boolean rainbow) {
        this.rainbow = rainbow;
        repaint();
    }

    public void setShowNode(boolean n) {
        showNode = n;
        repaint();
    }

    public void setShowArrow(boolean n) {
        showArrow = n;
        repaint();
    }

    public void setGrid(boolean show) {
        this.grid = show;
        repaint();
    }

    public void setPointFile(ArrayList<WaypointModel> modelWaypoint) {
        this.modelWaypoint = modelWaypoint;
        repaint();
    }

    public void clearPointFile() {
        this.modelWaypoint = new ArrayList<WaypointModel>();
        repaint();
    }

    public void setPoints(PointDouble[] pointsDot) { // setPoint when one dot
        this.pointsDot = pointsDot;
        this.pointLine = new PointDouble[0];
        this.arrow = new PointDouble[0];
        repaint();
    }

    public void setNodeName(String[] nodeName) {
        this.nodeName = nodeName;
        repaint();
    }

    public void setPoints(PointDouble[] pointsDot, PointDouble[] pointLine) {// setPoint when more dot and make line
        this.pointsDot = pointsDot;
        this.pointLine = pointLine;
        repaint();
    }

    public void setPoints(PointDouble[] pointsDot, PointDouble[] pointLine, PointDouble[] arrow) {// setPoint when more
                                                                                                  // dot and make line
        this.pointsDot = pointsDot;
        this.pointLine = pointLine;
        this.arrow = arrow;
        repaint();
    }

    public void setPointsMarkMode(List<PointDouble> points) {
        this.pointMarker = points;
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
        pointsize = 6 * this.zoom;
        if (pointsize < 1) {
            pointsize = 1;
        }
        pointsize2 = 10 * this.zoom;
        if (pointsize2 < 2) {
            pointsize2 = 2;
        }
        setBounds(orx, ory, w, h);
    }

    public void paint(Graphics g) {
        // super.paint(g);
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
        if (!this.pointMarker.isEmpty()) {
            g2d.setColor(Color.MAGENTA);
            for (PointDouble p : this.pointMarker) {
                double px = p.x * zoom - pointsize2 / 2;
                double py = p.y * zoom - pointsize2 / 2;
                Rectangle2D rect = new Rectangle2D.Double(px, py, pointsize2, pointsize2);
                g2d.fill(rect);
            }
        }
        if (!this.modelWaypoint.isEmpty()) {
            checkNode.clear();
            for (int i = 0; i < this.modelWaypoint.size(); i++) {
                PointDouble[] waypointOneFile = this.modelWaypoint.get(i).getWaypoint();
                switch (this.modelWaypoint.get(i).modeAction) {
                    case 0:
                    case 4:
                        break ;
                    case 1: // nolmal mode
                       
                        if (!checkNode.contains(this.modelWaypoint.get(i).firstPointLabel)||this.modelWaypoint.get(i).firstPointLabel.equals("")) {
                            double pointXfirst = (waypointOneFile[0].x) * zoom - lineSizeFirs / 2;
                            double pointYfirst = (waypointOneFile[0].y) * zoom - lineSizeFirs / 2;
                            g2d.setColor(Color.red);
                            g2d.setFont(new Font("", Font.PLAIN, (int) (8 * zoom)));
                            g2d.drawString(this.modelWaypoint.get(i).firstPointLabel,
                                    (int) ((waypointOneFile[0].x - 5) * zoom),
                                    (int) ((waypointOneFile[0].y - 5) * zoom));
                            checkNode.add(this.modelWaypoint.get(i).firstPointLabel.toString());
                            Ellipse2D.Double shape2 = new Ellipse2D.Double(pointXfirst, pointYfirst, lineSizeFirs, lineSizeFirs);
                            g2d.fill(shape2);

                        }
                       
                        if (!checkNode.contains(this.modelWaypoint.get(i).lastPointLabel)||this.modelWaypoint.get(i).lastPointLabel.equals("")) {
                            double pointXlast = (waypointOneFile[waypointOneFile.length-1].x) * zoom - lineSizeLast / 2;
                            double pointYlast = (waypointOneFile[waypointOneFile.length-1].y) * zoom - lineSizeLast / 2;
                            g2d.setColor(Color.green);
                            g2d.setFont(new Font("", Font.PLAIN, (int) (8 * zoom)));
                            g2d.drawString(this.modelWaypoint.get(i).lastPointLabel,
                                    (int) ((waypointOneFile[waypointOneFile.length - 1].x - 10) * zoom),
                                    (int) ((waypointOneFile[waypointOneFile.length - 1].y - 10) * zoom));
                            checkNode.add(this.modelWaypoint.get(i).lastPointLabel.toString());

                            Ellipse2D.Double shape3 = new Ellipse2D.Double(pointXlast, pointYlast, lineSizeLast, lineSizeLast);
                            g2d.fill(shape3);

                        }
                        g2d.setColor(Color.BLUE);
                        for (PointDouble p : waypointOneFile) {
                            double px = p.x * zoom - lineSize / 2;
                            double py = p.y * zoom - lineSize / 2;
                            Ellipse2D.Double shape = new Ellipse2D.Double(px, py, lineSize, lineSize);
                            g2d.fill(shape);
                        }
                        break;
                    case 2: // glowing light mode


                        if (!checkNode.contains(this.modelWaypoint.get(i).firstPointLabel)) {
                            g2d.setColor(Color.red);
                            g2d.setFont(new Font("", Font.PLAIN, (int) (8 * zoom)));
                            g2d.drawString(this.modelWaypoint.get(i).firstPointLabel,
                                    (int) ((waypointOneFile[0].x - 5) * zoom),
                                    (int) ((waypointOneFile[0].y - 5) * zoom));
                            checkNode.add(this.modelWaypoint.get(i).firstPointLabel.toString());
                            // System.err.print("first ");
                            // System.err.println(checkNode);

                        }
                        if (!checkNode.contains(this.modelWaypoint.get(i).lastPointLabel)||this.modelWaypoint.get(i).lastPointLabel.equals("")) {
                            g2d.setColor(Color.green);
                            g2d.setFont(new Font("", Font.PLAIN, (int) (8 * zoom)));
                            g2d.drawString(this.modelWaypoint.get(i).lastPointLabel,
                                    (int) ((waypointOneFile[waypointOneFile.length - 1].x - 10) * zoom),
                                    (int) ((waypointOneFile[waypointOneFile.length - 1].y - 10) * zoom));
                            checkNode.add(this.modelWaypoint.get(i).lastPointLabel.toString());
                            // System.err.print("last ");
                            // System.err.println(checkNode);

                        }
                        for (PointDouble p : waypointOneFile) {
                            double px = p.x * zoom - pointsize / 2;
                            double py = p.y * zoom - pointsize / 2;
                            g2d.setColor(Color.BLUE);
                            Ellipse2D.Double shape = new Ellipse2D.Double(px, py, pointsize, pointsize);
                            g2d.fill(shape);
                            g2d.setColor(new Color(0, 0, 255, 20));
                            g2d.fill(new Ellipse2D.Double(px - 10, py - 10, pointsize + 20, pointsize + 20));
                        }
                        break;
                }

            }
        }

        if (this.pointsDot.length != 0) {
            if (showNode) {
                if (!nodeName[0].equals("")) {
                    g2d.setColor(Color.BLUE);
                    double px = this.pointsDot[0].x * zoom;
                    double py = this.pointsDot[0].y * zoom;
                    double pxStr = (this.pointsDot[0].x + 14) * zoom;
                    double pyStr = (this.pointsDot[0].y + 14) * zoom;
                    int charCount = nodeName[0].length();
                    int width = (int) Math.max(40, charCount * 8.0 + 14);
                    final RoundRectangle2D r = new RoundRectangle2D.Double(px, py, width * zoom, 24 * zoom, 8, 8);
                    g2d.fill(r);
                    g2d.setFont(new Font("", Font.PLAIN, (int) (10 * zoom)));
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(nodeName[0], (int) pxStr, (int) (pyStr));
                }
                if (this.pointsDot.length > 1 && !nodeName[1].equals("")) {

                    double px = (this.pointsDot[this.pointsDot.length - 1].x * zoom);
                    double py = (this.pointsDot[this.pointsDot.length - 1].y * zoom);
                    double pxStr = (this.pointsDot[this.pointsDot.length - 1].x + 14) * zoom;
                    double pyStr = (this.pointsDot[this.pointsDot.length - 1].y + 14) * zoom;
                    int charCount = nodeName[1].length();
                    int width = (int) Math.max(40, charCount * 8.0 + 14);
                    final RoundRectangle2D r = new RoundRectangle2D.Double(px, py, width * zoom, 24 * zoom, 8, 8);
                    g2d.setColor(new Color(0, 172, 126));
                    g2d.fill(r);
                    g2d.setFont(new Font("", Font.PLAIN, (int) (10 * zoom)));
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(nodeName[1], (int) pxStr, (int) (pyStr));

                }
            }
            for (int i = 0; i < this.pointsDot.length; i++) {
                PointDouble p = this.pointsDot[i];
                double px = p.x * zoom - pointsize / 2;
                double py = p.y * zoom - pointsize / 2;
                g2d.setColor(Color.GREEN);
                Ellipse2D.Double shape1 = new Ellipse2D.Double(px, py, pointsize, pointsize);
                g2d.fill(shape1);
            }

        }
        if (showArrow && arrow.length != 0) {
            for (int i = 0; i < arrow.length;) {
                PointDouble head = arrow[i++];
                PointDouble tail = arrow[i++];
                PointDouble arrowHead1 = arrow[i++];
                PointDouble arrowHead2 = arrow[i++];
                int[] x = { (int) (head.x * zoom), (int) (arrowHead1.x * zoom), (int) (arrowHead2.x * zoom) };
                int[] y = { (int) (head.y * zoom), (int) (arrowHead1.y * zoom), (int) (arrowHead2.y * zoom) };
                Line2D lineArrow = new Line2D.Double(tail.x * zoom, tail.y * zoom, head.x * zoom, head.y * zoom);
                g2d.setColor(Color.BLUE);
                g2d.draw(lineArrow);
                g2d.fillPolygon(x, y, 3);
            }
        }
        int size = this.pointLine.length;
        if (size != 0) {
            // System.out.println("size " +String.valueOf(size));
            double m = 255.0 / (size - 1);
            double m2 = 510.0 / (size - 1);
            for (int i = 0; i < size; i++) {
                PointDouble p = this.pointLine[i];
                double px = p.x * zoom - lineSize / 2;
                double py = p.y * zoom - lineSize / 2;
                Ellipse2D.Double shape = new Ellipse2D.Double(px, py, lineSize, lineSize);
                if (this.rainbow) {
                    int R = (int) (m * i);
                    int G = (int) (Math.abs(m2 * (i - (size - 1) / 2.0)) * -1 + 255);
                    int B = (int) (-m * i + 255);
                    // System.err.println("index "+String.valueOf(i));
                    // System.out.println(G);
                    g2d.setColor(new Color(R, G, B));
                } else {
                    g2d.setColor(Color.RED);
                }
                g2d.fill(shape);
            }
        }

        g2d.dispose();

    }

}
