package com.gensurv;

/*
pixel = e.getX()/zoom is PIXEL
e.getX()/zoom*resulution is Position
point on canvas is e.getX()/zoom,e.getY()/zoom
waypointEdit is pixel can use diractly on canvas
real poseX = pixelx * 0.05 + originMap.get(0);
real poseY = (height - pixely) * 0.05 + originMap.get(1);
*** real position in CSV to pixel *****
double x = ((Double.parseDouble(data[0]) - (double) originMap.get(0)) / 0.05);
double y = ((height)
                    - (Double.parseDouble(data[1]) - (double) originMap.get(1)) / 0.05);
*/
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.ChangeListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import com.button.ButtonRenderer;
import com.button.Toggle;
import com.opencsv.CSVWriter;

public class PathFocus extends JPanel {
    // final private double closedpoint = 5; // pixel
    private final String[] columnName = { "x", "y", "v", "inx", "-" };
    private final double minZoom = 0.2;
    private final double maxZoom = 15;
    private final DecimalFormat df1 = new DecimalFormat("0.0");
    private final DecimalFormat df2 = new DecimalFormat("0.00");
    private final DecimalFormat df4 = new DecimalFormat("0.0000");

    public int height;
    public int width;
    private JLabel zoomImfor;
    private JLabel tfx;
    private JLabel tfy;
    private JLabel tposex;
    private JLabel tposey;
    private BufferedImage myPicture;
    private JScrollPane scrollPane;
    private MycanvasFocus canvas;
    JLabel mapname;
    private double zoom = 1.0;
    private double prevZoom = 1.0;
    PointDouble OriginMap;
    private JPanel panelCanvas;
    JPanel paneInsideScroll;
    private List<Double> originMap;
    private WaypointModel staticwaypointModel;
    private PointDouble[] memoPointForAreaMode;
    private PointDouble[] waypointEdit;
    private int[] pointFocus;
    private String fileName;
    private String csvPath;
    private ButtonGroup group;
    private List<PointDouble> pointMark = new ArrayList<PointDouble>();
    private String mode = "";
    private Object[][] dataSetTable;
    private JTable table;
    private List<String[]> undo = new ArrayList<String[]>();
    private int[] indexGroup = new int[0]; // for mode Area
    private int indexFocus = -1;
    private JTextField gridTF;
    private double gridBetween = 100; // cm
    private String key_id;
    private Layout main_layout;

    private boolean smooth = false;
    private int smoothvalue = 50;
    private PointDouble[] curvePoint;

    /**
     * @param key_id
     * @param myPicture
     * @param fileName
     * @param csvPath
     * @param origin
     * @param waypointModel
     * @param main_layout
     */
    public PathFocus(String key_id, BufferedImage myPicture, String fileName, String csvPath, List<Double> origin,
            WaypointModel waypointModel,List<PointDouble> pointMark, Layout main_layout) {
        this.key_id = key_id;
        this.main_layout = main_layout;
        this.csvPath = csvPath;
        this.fileName = fileName;
        this.originMap = origin;
        this.myPicture = myPicture;
        this.width = myPicture.getWidth();
        this.pointMark = pointMark;
        ExecutorService executor2 = Executors.newSingleThreadExecutor();
        try {
            this.height = myPicture.getHeight();
            this.staticwaypointModel = waypointModel;
            dataSetTable = setDataModel(waypointModel.getData());
            setWayPointEdit(waypointModel);
            requestFocus();
            setFocusable(true);
            addKeyboard();
            setLayout(new BorderLayout(0, 0));
            add(MapImage(), BorderLayout.CENTER);
            add(BoxDataValue(), BorderLayout.EAST);
            executor2.submit(() -> {
                try {
                    Thread.sleep(1000);
                    Dimension viewPanel = scrollPane.getViewport().getSize();
                    int orx = 0;
                    int ory = 0;
                    if (this.width < viewPanel.width) {
                        orx = (viewPanel.width - this.width) / 2;
                    }
                    if (this.height < viewPanel.height) {
                        ory = (int) (viewPanel.height - this.height) / 2;
                    }
                    canvas.initTanslateImage(orx, ory, this.width, this.height);
                } catch (InterruptedException e) {
                    System.err.println(e);
                } finally {
                    executor2.shutdown();
                }
            });
        } catch (IOException e) {
            removeAll();
            setLayout(new GridBagLayout());
            JLabel label = new JLabel("Can't open file");
            add(label);
            revalidate();
            System.err.println(e);
            if (!executor2.isShutdown()) {
                executor2.shutdown();
            }

        }

    }

    public String getTabID() {
        return this.key_id;
    }

    private void setWayPointEdit(WaypointModel w) {
        int w_length = w.getWaypoint().length;
        pointFocus = new int[w_length]; // light
        PointDouble[] pd = Arrays.copyOf(w.getWaypoint(), w_length);
        waypointEdit = pd;

    }

    private void addKeyboard() {
        int condition = JComponent.WHEN_IN_FOCUSED_WINDOW;
        InputMap inMap = getInputMap(condition);
        ActionMap actMap = getActionMap();

        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "right");
        actMap.put("right", new MoveGridAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "left");
        actMap.put("left", new MoveGridAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "up");
        actMap.put("up", new MoveGridAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "down");
        actMap.put("down", new MoveGridAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter");
        actMap.put("enter", new EnterAction());

        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        actMap.put("undo", new undoAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");
        actMap.put("save", new saveAction());
    }

    private class EnterAction extends AbstractAction {

        public void actionPerformed(ActionEvent e) {
            try {
                for (int i = 0; i < pointFocus.length; i++) {
                    pointFocus[i] = 0;
                }
                canvas.repaint();
                indexGroup = new int[0];
                indexFocus = -1;
                group.clearSelection();
                mode = "";

            } catch (Exception exp) {
                System.err.println(exp);
            }
        }
    }

    private class MoveGridAction extends AbstractAction {

        public void actionPerformed(ActionEvent e) {
            canvas.moveGrid(e.getActionCommand().toLowerCase());
        }
    }

    private class saveAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            savePointsFinal();
        }
    }

    private class undoAction extends AbstractAction {
        // Save undo action
        /*
         * mode "mp" ==> is move waypoint one
         * data = {"mp",row,data column0,data column 1}
         */
        public void actionPerformed(ActionEvent e) {
            try {
                String[] _action = undo.remove(undo.size() - 1);
                if (_action[0] == "mp") {
                    int row = Integer.parseInt(_action[1]);
                    table.getModel().setValueAt(_action[2], row, 0); // x
                    table.getModel().setValueAt(_action[3], row, 1); // y
                    double pixelX = (Double.valueOf(_action[2]) - originMap.get(0)) / 0.05;
                    double pixelY = height - ((Double.valueOf(_action[3]) - originMap.get(1)) / 0.05);
                    waypointEdit[row] = new PointDouble(pixelX, pixelY);
                    canvas.repaint();

                } else if (_action[0] == "ar") {
                    String[] indexGroup = _action[1].split(",");
                    // System.out.println("2=> " +Arrays.toString(indexGroup));
                    for (String i : indexGroup) {
                        int index = Integer.parseInt(i);
                        waypointEdit[index] = new PointDouble(
                                memoPointForAreaMode[index].x - Double.parseDouble(_action[2]),
                                memoPointForAreaMode[index].y - Double.parseDouble(_action[3]));
                        String strposeX = df4.format(waypointEdit[index].x * 0.05 + originMap.get(0));
                        String strposeY = df4.format((height - (waypointEdit[index].y)) * 0.05 + originMap.get(1));
                        table.getModel().setValueAt(strposeX, index, 0); // x
                        table.getModel().setValueAt(strposeY, index, 1); // y
                    }
                    canvas.repaint();
                    memoPointForAreaMode = Arrays.copyOf(waypointEdit, waypointEdit.length);
                }

            } catch (Exception exc) {
                System.err.println(exc);
            }

        }
    }

    private Object[][] setDataModel(ArrayList<String[]> _dataWaypoint) {
        Object[][] dataModel = new Object[_dataWaypoint.size()][5];
        for (int i = 0; i < _dataWaypoint.size(); i++) {
            dataModel[i] = new String[] { _dataWaypoint.get(i)[0], _dataWaypoint.get(i)[1], _dataWaypoint.get(i)[2],
                    _dataWaypoint.get(i)[4], null };
        }
        return dataModel;
    }

    private String listtoString(int[] intList) {
        String s = "";
        for (int data : intList) {
            s += data + ",";
        }
        return s;
    }

    public void savePointsFinal() {
        SaveConfig saveCurrent = SaveConfig.getInstance();
        JFileChooser j = new JFileChooser(saveCurrent.pathCurrent());
        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV files (*.csv)", "csv");
        j.setFileFilter(filter);
        j.setSelectedFile(new File(fileName));
        // set the selection mode to directories only
        int r = j.showSaveDialog(this);

        if (r == JFileChooser.APPROVE_OPTION) {
            // set the label to the path of the selected directory
            String directoryPath = j.getSelectedFile().getAbsolutePath();
            try {
                File file = new File(directoryPath);
                if (!file.getName().toLowerCase().endsWith(".csv")) {
                    file = new File(directoryPath + ".csv");
                }
                File directory = file.getParentFile();
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                PointDouble[] setPoint = waypointEdit;
                if (smooth) {
                    setPoint = curvePoint;
                }
                List<String[]> data = new ArrayList<String[]>();
                for (int i = 0; i < setPoint.length; i++) {
                    final String poseX = String.valueOf(setPoint[i].x * 0.05 + originMap.get(0));
                    final String poseY = String.valueOf((height - setPoint[i].y) * 0.05 + originMap.get(1));
                    String theta = "0.0";
                    if (i < setPoint.length - 1) {
                        if (setPoint[i].x - setPoint[i + 1].x != 0) {
                            theta = String.valueOf(
                                    Math.atan2(setPoint[i].y - setPoint[i + 1].y, setPoint[i + 1].x - setPoint[i].x));
                        } else {
                            theta = String.valueOf(Math.copySign(Math.PI / 2.0, setPoint[i].y - setPoint[i + 1].y));
                        }
                    }

                    String[] row = { poseX, poseY, dataSetTable[i][2].toString(), theta, String.valueOf(i + 1) };
                    data.add(row);
                }
                FileWriter outputfile = new FileWriter(file);
                CSVWriter writer = new CSVWriter(outputfile, ',', CSVWriter.NO_QUOTE_CHARACTER,
                        CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                        CSVWriter.DEFAULT_LINE_END);
                writer.writeAll(data);
                writer.close();
                saveCurrent.saveCurrent(directory.toString());
                if (!file.getAbsolutePath().equals(this.csvPath)) { // if save new file not original file this window
                                                                    // must show this FILE.
                    String newFile = file.getName();
                    this.main_layout.saveStoreFileNotOriginalPath(this.fileName, newFile, file.getAbsolutePath());
                    mapname.setText(newFile);
                }
                main_layout.fileActive.add(file.getAbsolutePath());

                JOptionPane.showMessageDialog(PathFocus.this,
                        "Save : success",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException error) {
                System.err.println(error);
                JOptionPane.showMessageDialog(PathFocus.this,
                        "Can not save.",
                        "Fail",
                        JOptionPane.OK_OPTION);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        // if the user cancelled the operation
        else
            System.out.println("the user cancelled the operation");

    }

    private void smooth_point() {
        final PointDouble[] point = waypointEdit;
        curvePoint = new PointDouble[waypointEdit.length];
        for (int i = 0; i < point.length; i++) {
            curvePoint[i] = new PointDouble(point[i].x, point[i].y);
        }
        final float tolerance = 20;
        final double _smoothValue = (double) smoothvalue / 100.0;
        final double _smoothControll = (double) (1 - _smoothValue);
        double change;
        do {
            change = 0.0;
            for (int i = 1; i < curvePoint.length - 1; i++) {
                double aux = curvePoint[i].x + curvePoint[i].y;

                curvePoint[i].x += _smoothControll * (point[i].x - curvePoint[i].x)
                        + _smoothValue * (curvePoint[i - 1].x - 2 * curvePoint[i].x + curvePoint[i + 1].x);
                curvePoint[i].y += _smoothControll * (point[i].y - curvePoint[i].y)
                        + _smoothValue * (curvePoint[i - 1].y - 2 * curvePoint[i].y + curvePoint[i + 1].y);
                change += Math.abs(aux - curvePoint[i].x - curvePoint[i].y);
            }
        } while (change >= tolerance);
        canvas.setPointsEdit(curvePoint);
    }

    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(false);
            button.setContentAreaFilled(false);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        fireEditingStopped();
                        int selectedRow = table.getSelectedRow();
                        if (selectedRow != -1) {
                            waypointEdit = MyArray.removeAt(waypointEdit, selectedRow);
                            canvas.setPointsEdit(waypointEdit);
                             ((DefaultTableModel) table.getModel()).removeRow(selectedRow);
                            table.getSelectionModel().clearSelection();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            return button;
        }
    }

    private MouseWheelListener mousewheel = new MouseWheelListener() {

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {

            try {
                int notches = e.getWheelRotation();

                prevZoom = zoom;
                if (notches == -1) {
                    zoom = Math.floor(zoom) + 1;

                } else {
                    if (zoom <= 1) {
                        zoom = zoom - 0.2;
                    } else {
                        zoom = zoom - 1;
                    }

                }
                if (zoom >= maxZoom) {
                    zoom = maxZoom;

                } else if (zoom <= minZoom) {
                    zoom = minZoom;
                }
                int viewX = scrollPane.getViewport().getSize().width;
                int viewY = scrollPane.getViewport().getSize().height;
                int w = (int) (width * zoom);
                int h = (int) (height * zoom);
                int orx = 0;
                int ory = 0;
                if (w < viewX) {
                    orx = (viewX - w) / 2;

                }
                if (h < viewY) {
                    ory = (viewY - h) / 2;
                }
                if (zoom == 1) {
                    zoomImfor.setBorder(new LineBorder(Color.WHITE));
                } else {
                    zoomImfor.setBorder(new LineBorder(Color.RED, 2, true));
                }
                zoomImfor.setText(" Scale :" + df1.format(zoom) + "  ");
                panelCanvas.setPreferredSize(new Dimension(w + 50, h + 50));
                canvas.reSize(orx, ory, w, h, zoom);

                if (w > viewX || h > viewY) {
                    Point origin = new Point(e.getPoint());
                    JViewport viewPort = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, panelCanvas);
                    if (viewPort != null) {
                        // (int) (((origin.x/prevZoom*zoom)-(origin.x / zoom))*zoom); //calulate
                        // corracted
                        int deltaX = (int) ((origin.x / prevZoom * zoom) - origin.x);
                        int deltaY = (int) ((origin.y / prevZoom * zoom) - origin.y);

                        Rectangle view = viewPort.getViewRect();
                        view.x += deltaX;
                        view.y += deltaY;
                        panelCanvas.scrollRectToVisible(view);
                    }
                }

            } catch (UnsupportedOperationException error) {
                System.err.println(error);
            }

        }

    };
    // =================================================================//=============
    private MouseAdapter mouseAdapter = new MouseAdapter() {
        private Point origin = null;
        int px;
        int py;
        int pw;
        int ph;
        double dx = 0.0;
        double dy = 0.0;

        @Override
        public void mouseMoved(MouseEvent e) {
            final double _pixelX = (e.getX() - 1) / zoom;
            final double _pixelY = (e.getY() - 1) / zoom;
            final double poseX = _pixelX * 0.05 + originMap.get(0);
            final double poseY = (height - _pixelY) * 0.05 + originMap.get(1);

            if (mode == "One-point-start") {
                // * run for loop find closest point i want index(int) in data table*/
                // waypointEdit is list pixel
                double closedpoint = 4.0;
                indexFocus = -1;
                for (int i = 0; i < waypointEdit.length; i++) {
                    pointFocus[i] = 0;
                    double cal = Math.sqrt((_pixelY - waypointEdit[i].y) * (_pixelY - waypointEdit[i].y)
                            + (_pixelX - waypointEdit[i].x) * (_pixelX - waypointEdit[i].x));
                    if (closedpoint > cal) {
                        indexFocus = i;
                        closedpoint = cal;
                    }
                }
                if (indexFocus != -1) {
                    pointFocus[indexFocus] = 2;
                }
                canvas.repaint();
            }

            tposex.setText(df2.format(poseX));
            tposey.setText(df2.format(poseY));
            tfx.setText(df2.format(_pixelX));
            tfy.setText(df2.format(height - _pixelY));

        }

        @Override
        public void mousePressed(MouseEvent e) {
            origin = new Point(e.getX() - 1, e.getY() - 1);
            dx = 0.0;
            dy = 0.0;
            gridTF.setFocusable(false);
            if (e.getButton() == MouseEvent.BUTTON1) {
                if (mode == "One point") {
                    mode = "One-point-start";
                } else if (mode == "Area") {
                    mode = "Area-start";
                }
            }

        }

        @Override
        public void mouseReleased(MouseEvent e) {
            int modifiers = e.getModifiersEx();
            // System.out.println(modifiers);
            if (mode == "One-point-start" && modifiers == 0 && indexFocus != -1 && dx != 0 && dx != 0) {
                dx = 0;
                dy = 0;
                double poseX = waypointEdit[indexFocus].x * 0.05 + originMap.get(0);
                double poseY = (height - (waypointEdit[indexFocus].y)) * 0.05 + originMap.get(1);

                /*
                 * 
                 * mode "mp" ==> is move waypoint one
                 * data = {"mp",row,data column0,data column 1}
                 */
                if (table.getModel() != null) {
                    String[] action = new String[] { "mp", String.valueOf(indexFocus),
                            table.getValueAt(indexFocus, 0).toString(),
                            table.getValueAt(indexFocus, 1).toString(),
                    };
                    undo.add(action);
                    // setValueAt(Object value, int row, int col)
                    table.getModel().setValueAt(df4.format(poseX), indexFocus, 0);
                    table.getModel().setValueAt(df4.format(poseY), indexFocus, 1);
                }
            }
            if (mode == "Area-start" && modifiers == 0) { // left click
                try {
                    // waypointEdit is list pixel
                    if (indexGroup.length == 0) {
                        double topLeftX = px / zoom;
                        double topLeftY = py / zoom;
                        double bottomRigthX = (px + pw) / zoom;
                        double bottomRigthY = (py + ph) / zoom;
                        for (int i = 0; i < waypointEdit.length; i++) {
                            if (topLeftX < waypointEdit[i].x && waypointEdit[i].x < bottomRigthX) {
                                if (topLeftY < waypointEdit[i].y && waypointEdit[i].y < bottomRigthY) {
                                    indexGroup = MyArray.arrayAdd(indexGroup, i);
                                    pointFocus[i] = 2;
                                }
                            }
                        }
                        memoPointForAreaMode = Arrays.copyOf(waypointEdit, waypointEdit.length);
                        px = 0;
                        py = 0;
                        pw = 0;
                        ph = 0;
                        canvas.drawRect(0, 0, 0, 0, false);
                        return;
                    } else if (dx == 0 && dy == 0) {
                        return;
                    }

                    // dx and dy is delta pixel mouse move

                    if (table.getModel() != null) {
                        String[] action = new String[] { "ar", listtoString(indexGroup),
                                String.valueOf(dx), String.valueOf(dy)
                        };
                        dx = 0;
                        dy = 0;
                        undo.add(action);

                        memoPointForAreaMode = Arrays.copyOf(waypointEdit, waypointEdit.length);
                        for (int i : indexGroup) {
                            double poseX = memoPointForAreaMode[i].x * 0.05 + originMap.get(0);
                            double poseY = (height - (memoPointForAreaMode[i].y)) * 0.05 + originMap.get(1);
                            table.getModel().setValueAt(df4.format(poseX), i, 0);
                            table.getModel().setValueAt(df4.format(poseY), i, 1);
                        }
                    }

                } catch (Exception ep) {
                    System.err.println(ep);
                }

            } else if (modifiers == 256 && mode == "Area-start") { // right click cancel focus

                for (int i = 0; i < pointFocus.length; i++) {
                    pointFocus[i] = 0;
                }
                indexGroup = new int[0];
                canvas.repaint();

            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            int modifiers = e.getModifiersEx();
            if (origin != null && (modifiers & InputEvent.BUTTON2_DOWN_MASK) == InputEvent.BUTTON2_DOWN_MASK) {
                JViewport viewPort = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, canvas);
                if (viewPort != null) {
                    int deltaX = origin.x - e.getX() - 1;
                    int deltaY = origin.y - e.getY() - 1;
                    Rectangle view = viewPort.getViewRect();
                    view.x += deltaX;
                    view.y += deltaY;
                    canvas.scrollRectToVisible(view);
                }
            } else if (origin != null
                    && (modifiers & InputEvent.BUTTON1_DOWN_MASK) == InputEvent.BUTTON1_DOWN_MASK) {
                try {
                    if (mode == "Area-start" && indexGroup.length == 0) {
                        px = Math.min(origin.x, e.getX() - 1);
                        py = Math.min(origin.y, e.getY() - 1);
                        pw = Math.abs(origin.x - (e.getX() - 1));
                        ph = Math.abs(origin.y - (e.getY() - 1));
                        canvas.drawRect(px, py, pw, ph, true);
                    } else if (mode == "Area-start") {
                        dx = ((e.getX() - 1) - origin.x) / zoom;
                        dy = ((e.getY() - 1) - origin.y) / zoom;
                        for (int i : indexGroup) {
                            waypointEdit[i] = new PointDouble(memoPointForAreaMode[i].x + dx,
                                    memoPointForAreaMode[i].y + dy);
                        }
                        canvas.repaint();

                    } else if (indexFocus != -1 && mode == "One-point-start") {
                        waypointEdit[indexFocus] = new PointDouble((e.getX() - 1) / zoom, (e.getY() - 1) / zoom);
                        dx = ((e.getX() - 1) - origin.x);
                        dy = ((e.getY() - 1) - origin.y);
                        canvas.repaint();
                    }
                } catch (Exception ep) {
                    System.err.println(ep);
                }

            }
        }

    };

    public JScrollPane MapImage() {
        // =========================================================================//=
        // JPanel AllPane = new JPanel();
        panelCanvas = new JPanel();
        panelCanvas.setLayout(null);
        panelCanvas.setBackground(Color.WHITE);
        panelCanvas.setPreferredSize(new Dimension(this.width + 50, this.height + 50));
        scrollPane = new JScrollPane(panelCanvas);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        canvas = new MycanvasFocus(myPicture, this.width, this.height, this.staticwaypointModel, this.waypointEdit,
                dataSetTable, pointFocus,pointMark);
        canvas.addMouseListener(mouseAdapter);
        canvas.addMouseMotionListener(mouseAdapter);
        canvas.addMouseWheelListener(mousewheel);
        panelCanvas.add(canvas);
        return scrollPane;
    }

    public JPanel BoxDataValue() throws IOException {

        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(320, getHeight()));
        // panel.setBackground(Color.WHITE);
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                gridTF.setFocusable(false);
                group.clearSelection();
                mode = "";
            }
        });
        // **************************************************************************************
        // */
        JPanel paneDataMap = new JPanel();
        paneDataMap.setPreferredSize(new Dimension(300, 40));
        // paneDataMap.setBounds(0, 0, 330, 120);
        paneDataMap.setOpaque(false);
        paneDataMap.setLayout(new FlowLayout(FlowLayout.LEFT));
        mapname = new JLabel(this.fileName);
        mapname.setFont(new Font("", Font.BOLD, 12)); // imageIcon
        Image icon2 = ImageIO.read(getClass().getClassLoader().getResourceAsStream("images/path2.png"))
                .getScaledInstance(32, 32, java.awt.Image.SCALE_SMOOTH);
        JLabel picLabel = new JLabel(new ImageIcon(icon2));
        paneDataMap.add(picLabel);
        paneDataMap.add(mapname);

        // **************************************************************************************
        // */
        JPanel paneGrid = new JPanel(null);
        paneGrid.setPreferredSize(new Dimension(320, 60));
        paneGrid.setOpaque(false);
        TitlePaint Hgrid = new TitlePaint("Grid setting");
        Hgrid.setBounds(0, 0, 320, 20);
        JPanel paneboxgrid = new JPanel();
        paneboxgrid.setOpaque(false);
        paneboxgrid.setLayout(new FlowLayout(FlowLayout.LEFT));
        paneboxgrid.setBounds(0, 20, 320, 40);
        final Gridbtn gridIcon = new Gridbtn();
        gridIcon.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.setGrid(gridIcon.setGrid());
            }
        });
        JLabel textset = new JLabel("set");
        JLabel textcm = new JLabel("cm");
        textcm.setFont(new Font("", Font.PLAIN, 12));
        textset.setFont(new Font("", Font.PLAIN, 12));
        gridTF = new JTextField(String.valueOf(gridBetween), 5);
        gridTF.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                gridTF.setFocusable(true); // Set focusable to true on mouse click
            }
        });
        gridTF.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    try {
                        double variable = Double.parseDouble(gridTF.getText());
                        if (variable >= 5 && variable != gridBetween) {
                            canvas.setGridDistance(variable);
                            gridBetween = variable;
                        } else {
                            gridTF.setText(String.valueOf(gridBetween));
                        }
                    } catch (Exception nfe) {
                        gridTF.setText(String.valueOf(gridBetween));
                    }
                    gridTF.setFocusable(false);
                }
            }
        });
        zoomImfor = new JLabel("Scale :" + df1.format(zoom));
        zoomImfor.setFont(new Font("", Font.PLAIN, 10));

        paneboxgrid.add(gridIcon);
        paneboxgrid.add(textset);
        paneboxgrid.add(gridTF);
        paneboxgrid.add(textcm);
        paneboxgrid.add(zoomImfor);

        paneGrid.add(Hgrid);
        paneGrid.add(paneboxgrid);

        // *************************************************************************************
        // */
        JPanel panePointer = new JPanel(null);
        panePointer.setPreferredSize(new Dimension(320, 90));
        // panePointer.setBorder(new LineBorder(Color.BLUE));
        panePointer.setOpaque(false);
        TitlePaint Hpointer = new TitlePaint("Pointer");
        Hpointer.setBounds(0, 0, 320, 20);
        tfx = new JLabel("0");
        tfx.setMaximumSize(new Dimension(80, 25));
        tfx.setBorder(new MatteBorder(0, 0, 1, 0, Color.BLACK));
        JLabel lbx = new JLabel("pixel x ");
        lbx.setFont(new Font("", Font.PLAIN, 10));
        tfy = new JLabel("0");
        tfy.setMaximumSize(new Dimension(80, 25));
        tfy.setBorder(new MatteBorder(0, 0, 1, 0, Color.BLACK));
        JLabel lby = new JLabel("  pixel y ");
        lby.setFont(new Font("", Font.PLAIN, 10));
        JPanel panel1 = new JPanel();
        panel1.setLayout(new BoxLayout(panel1, 2));
        panel1.setBounds(8, 32, 280, 20);
        panel1.setOpaque(false);
        panel1.add(lbx);
        panel1.add(tfx);
        panel1.add(lby);
        panel1.add(tfy);

        JPanel panel2 = new JPanel();
        panel2.setBounds(8, 64, 280, 20);
        panel2.setOpaque(false);
        panel2.setLayout(new BoxLayout(panel2, 2));
        JLabel poseX = new JLabel("pose x ");
        poseX.setFont(new Font("", Font.PLAIN, 10));
        JLabel poseY = new JLabel("  pose y ");
        poseY.setFont(new Font("", Font.PLAIN, 10));
        tposex = new JLabel("0");
        tposex.setMaximumSize(new Dimension(80, 25));
        tposex.setBorder(new MatteBorder(0, 0, 1, 0, Color.BLACK));
        tposey = new JLabel("0");
        tposey.setMaximumSize(new Dimension(80, 25));
        tposey.setBorder(new MatteBorder(0, 0, 1, 0, Color.BLACK));
        panel2.add(poseX);
        panel2.add(tposex);
        panel2.add(poseY);
        panel2.add(tposey);

        panePointer.add(Hpointer);
        panePointer.add(panel1);
        panePointer.add(panel2);
        // **************************************************************************************
        // */
        JPanel paneDataTable = new JPanel(null);
        paneDataTable.setOpaque(false);
        paneDataTable.setPreferredSize(new Dimension(320, 352));
        TitlePaint pathDataHead = new TitlePaint("Path data");
        pathDataHead.setBounds(0, 0, 320, 20);
        JPanel panelRefresh = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        panelRefresh.setOpaque(false);
        JLabel editData = new JLabel("* You can edit Data");
        editData.setFont(new Font("", Font.PLAIN, 12));
        editData.setForeground(Color.RED);
        panelRefresh.setBounds(8, 32, 320, 30);
        panelRefresh.add(editData);

        table = new JTable(new DefaultTableModel(dataSetTable, columnName));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(new Color(250, 172, 172));
        table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() { // event when click selected in
                                                                                         // row => point light******
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) { // Check if the selection is not in the process of changing
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow != -1) { // Check if a row is selected
                        mode = "";
                        group.clearSelection();
                        indexFocus = -1;
                        indexGroup = new int[0];
                        for (int i = 0; i < pointFocus.length; i++) {
                            pointFocus[i] = 0;
                        }
                        pointFocus[selectedRow] = 2;
                        canvas.repaint();

                    }
                }
            }
        });
        table.getModel().addTableModelListener(new TableModelListener() { // event when update data//
            @Override
            public void tableChanged(TableModelEvent e) {
                // System.out.println(e.getType());
                if (e.getType() == TableModelEvent.UPDATE) {
                    int row = table.getSelectedRow();
                    int column = e.getColumn();
                    if (row != -1 && column != 4) {
                        System.out.println(column);

                        if (column == 0) {
                            double x = ((Double.parseDouble((String) table.getValueAt(row, column))
                                    - (double) originMap.get(0))
                                    / 0.05);
                            waypointEdit[row].x = x;
                            canvas.repaint();

                        } else if (column == 1) {
                            double y = ((height)
                                    - (Double.parseDouble((String) table.getValueAt(row, column))
                                            - (double) originMap.get(1))
                                            / 0.05);
                            waypointEdit[row].y = y;
                            canvas.repaint();

                        } else if (column == 2) {
                            dataSetTable[row][2] = table.getValueAt(row, 2);
                            canvas.repaint();
                        }
                    }

                }
            }
        });

        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.setBounds(4, 56, 312, 280);
        scrollTable.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));

        paneDataTable.add(pathDataHead);
        paneDataTable.add(panelRefresh);
        paneDataTable.add(scrollTable);

        // *************************************************************************************
        // */
        TitlePaint SelectMode = new TitlePaint("Select mode");
        SelectMode.setBounds(0, 0, 320, 20);

        final JCheckBox chkBox1 = new JCheckBox();
        chkBox1.setSelected(false);
        JPanel paneMode = new JPanel(null);
        paneMode.setOpaque(false);
        paneMode.setPreferredSize(new Dimension(320, 270));

        JPanel boxindex = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boxindex.setOpaque(false);
        boxindex.setBounds(16, 32, 300, 24);
        JLabel indexStr = new JLabel("*Choose mode to Edit point");
        indexStr.setForeground(Color.RED);
        indexStr.setFont(new Font("", Font.PLAIN, 12));
        boxindex.add(indexStr);
        ActionListener actionEvent = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // System.out.println(e.getActionCommand());
                for (int i = 0; i < pointFocus.length; i++) {
                    pointFocus[i] = 0;
                }
                canvas.repaint();
                mode = e.getActionCommand();
                indexFocus = -1;
                indexGroup = new int[0];
                chkBox1.setSelected(false);
            }
        };
        JRadioButton onePointButton = new JRadioButton("one point");
        onePointButton.setBounds(16, 56, 100, 30);
        onePointButton.setOpaque(false);
        onePointButton.setFocusPainted(false);
        onePointButton.setMnemonic(KeyEvent.VK_R);
        onePointButton.setActionCommand("One point");
        onePointButton.addActionListener(actionEvent);
        JRadioButton areaButton = new JRadioButton("Area");
        areaButton.setBounds(16, 88, 100, 30);
        areaButton.setOpaque(false);
        areaButton.setFocusPainted(false);
        areaButton.setMnemonic(KeyEvent.VK_P);
        areaButton.setActionCommand("Area");
        areaButton.addActionListener(actionEvent);
        final Toggle chkBoxTextShow = new Toggle("Show Velocity", true);
        chkBoxTextShow.setBounds(16, 125, 300, 20);
        chkBoxTextShow.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                canvas.setshowText(chkBoxTextShow.isSelected());
            }
        });
        final Toggle chkOriginalPoint = new Toggle("Show Original Point", true);
        chkOriginalPoint.setSelectedColor(new Color(180, 248, 245), new Color(8, 232, 222));
        chkOriginalPoint.setBounds(16, 160, 300, 20);
        chkOriginalPoint.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                canvas.setOriginPoint(chkOriginalPoint.isSelected());
            }
        });

        JPanel smoothJPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        smoothJPanel.setOpaque(false);
        smoothJPanel.setBounds(10, 190, 290, 30);
        JLabel l2 = new JLabel("Smooth");
        l2.setPreferredSize(new Dimension(90, 25));
        final JLabel smoothShow = new JLabel(String.valueOf(smoothvalue));
        smoothShow.setPreferredSize(new Dimension(58, 24));
        smoothShow.setOpaque(true);
        smoothShow.setBorder(BorderFactory.createLoweredBevelBorder());
        chkBox1.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                mode = "";
                indexFocus = -1;
                indexGroup = new int[0];
                smooth = e.getStateChange() == 1;
                if (smooth) {
                    group.clearSelection();
                    smooth_point();
                } else {
                    canvas.setPointsEdit(waypointEdit);
                }
            }
        });
        JLabel si = new JLabel("%");
        smoothJPanel.add(chkBox1);
        smoothJPanel.add(l2);
        smoothJPanel.add(smoothShow);
        smoothJPanel.add(si);

        final JSlider slider = new JSlider(0, 99, smoothvalue);
        slider.setOpaque(false);
        slider.setBounds(8, 230, 290, 30);
        slider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                smoothvalue = slider.getValue();
                smoothShow.setText(String.valueOf(slider.getValue()));
                if (smooth) {
                    smooth_point();
                }

            }
        });

        paneMode.add(SelectMode);
        paneMode.add(boxindex);
        paneMode.add(onePointButton);
        paneMode.add(areaButton);
        paneMode.add(chkBoxTextShow);
        paneMode.add(chkOriginalPoint);
        paneMode.add(smoothJPanel);
        paneMode.add(slider);

        // Group the radio buttons.
        group = new ButtonGroup();
        group.add(onePointButton);
        group.add(areaButton);
        panel.add(paneDataMap);
        panel.add(paneGrid);
        panel.add(panePointer);
        panel.add(paneDataTable);
        panel.add(paneMode);
        return panel;
    }
}