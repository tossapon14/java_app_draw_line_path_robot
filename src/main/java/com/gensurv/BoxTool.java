package com.gensurv;

/*
pixel = e.getX()/zoom is PIXEL
e.getX()/zoom*resulution is Position
point on canvas is e.getX()/zoom,e.getY()/zoom
waypointEdit is pixel can use diractly on canvas
real poseX = pixelx * 0.05 + originMap.get(0);
real poseY = (height - pixely) * 0.05 + originMap.get(1);
*** real position in CSV to pixel
double x = ((Double.parseDouble(data[0]) - (double) originMap.get(0)) / 0.05);
double y = ((height)
                    - (Double.parseDouble(data[1]) - (double) originMap.get(1)) / 0.05);
*/
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.ArrayIndexOutOfBoundsException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import com.opencsv.CSVWriter;
import com.button.ButtonCustom;
import com.button.ButtonRenderer;
import com.button.Toggle;
import com.button.ButtonCustom.ButtonStyle;
import java.awt.image.BufferedImage;

public class BoxTool extends JPanel {

    private static enum toolMode {
        FILE, SAVE, MOVE, POINTER, MARK
    }

    private boolean smooth = true;
    private double pointbetween = 10.0; // cm`
    private int smoothvalue = 50;
    private double gridBetween = 100.0; // cm
    private double velocity = 1.25;
    private final double minZoom = 0.2;
    private final double maxZoom = 15.0;
    private DefaultTableModel model;
    JTable table;
    private final DecimalFormat df4 = new DecimalFormat("0.0000");
    private final DecimalFormat df2 = new DecimalFormat("0.00");
    private final DecimalFormat df1 = new DecimalFormat("0.0");
    private final String headerAddpoint[] = { "X", "Y", "delete" };
    private int curMode = 10;
    private String map;
    private String mapPathName;
    private int height;
    private int width;
    private JLabel tfx;
    private JLabel tfy;
    private JLabel tposex;
    private JLabel tposey;
    private BufferedImage myMapImage;
    private JPanel markBox;
    private JPanel newNodeBox;
    private JPanel pointBox;
    private JLabel zoomImfor;
    private JScrollPane scrollPane;
    private MyCanvas canvas;
    private PointDouble[] pointDot = {};
    private final List<PointDouble> pointAdd = new ArrayList<PointDouble>();
    private PointDouble[] pointLine;
    private PointDouble[] curvePoint;
    private double zoom = 1.0;
    private double prevZoom = 1.0;
    PointDouble OriginMap;
    private JPanel panelCanvas;
    JPanel paneInsideScroll;
    private ArrayList<WaypointModel> listWayPoint = new ArrayList<WaypointModel>(0);
    private ArrayList<WaypointModel> listWayPointMemo = new ArrayList<WaypointModel>(0);
    private JTextField gridTF;
    private JTextField betweenTF, velocityTf;

    private List<Double> originMap;
    private Layout layoutMain;
    private String key_id;
    private String[] fullPath = new String[0];
    private JTextField tfnode1, tfnode2, searchBar;
    PointDouble[] arrow = {};
    boolean swapNode = false;

    private List<String> undo = new ArrayList<String>();

    /**
     * @param key_id
     * @param myMapImage
     * @param pathFile
     * @param name
     * @param origin
     * @param layoutMain
     */
    public BoxTool(String key_id, BufferedImage myMapImage, String pathFile, String name, List<Double> origin,
            Layout layoutMain) {
        this.mapPathName = pathFile;
        this.map = name;
        this.key_id = key_id;
        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            this.layoutMain = layoutMain;
            this.originMap = origin;
            this.width = myMapImage.getWidth();
            this.height = myMapImage.getHeight();
            this.myMapImage = myMapImage;
            setLayout(new BorderLayout(0, 0));
            add(MapImage(), BorderLayout.CENTER);
            add(BoxDataValue(), BorderLayout.EAST);
            requestFocus();
            setFocusable(true);
            addKeyboard();
            executor.submit(() -> {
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
                    e.printStackTrace();
                } finally {
                    executor.shutdown();
                }
            });

        } catch (Exception e) {
            removeAll();
            setLayout(new GridBagLayout());
            JLabel label = new JLabel("Can't open file");
            add(label);
            revalidate();
            if (!executor.isShutdown()) {
                executor.shutdown();
            }
            e.printStackTrace();
        }
    }

    public BoxTool(String key_id, BufferedImage myMapImage, String pathFile, String name, List<Double> origin,
            String[] filename, Layout layoutMain) {
        this(key_id, myMapImage, pathFile, name, origin, layoutMain);
        final List<File> droppedFiles = new ArrayList<File>();
        for (String file : filename) {
            droppedFiles.add(new File(file));
        }
        runChoosserFile(droppedFiles);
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

        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        actMap.put("undo", new undoAction());
        inMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");
        actMap.put("save", new saveAction());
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

        public void actionPerformed(ActionEvent e) {
            try {
                String _action = undo.remove(undo.size() - 1);
                String[] list_action = _action.split(",");
                // System.out.println(Arrays.toString(list_action));
                if (list_action[0].equals("dot")) {
                    pointDot = MyArray.arrayPop(pointDot);
                    makeLine();
                } else if (list_action[0].equals("deleteAdd")) {
                    int index = Integer.parseInt(list_action[1]);
                    String col2 = list_action[2];
                    String col3 = list_action[3];
                    model.insertRow(index, new Object[] { col2, col3, "" });
                    final double x = (Double.parseDouble(col2) - originMap.get(0)) / 0.05;
                    final double y = (originMap.get(1) - Double.parseDouble(col3)) / 0.05
                            + height;
                    pointAdd.add(new PointDouble(x, y));
                    canvas.repaint();
                }

            } catch (Exception exc) {
                System.err.println(exc);
            }

        }
    }

    private void searchEngine(String searchName) {

        if (searchName.equals("")) {
            listWayPoint = listWayPointMemo;
        } else {
            listWayPoint = new ArrayList<WaypointModel>(0);
            for (WaypointModel model : listWayPointMemo) {
                if (model.getName().contains(searchName)) {
                    model.modeAction = 1;
                    listWayPoint.add(model);
                }
            }
        }
        setBarFileName();
        canvas.setPointFile(listWayPoint);
    }

    private Image getResource(String str) throws IOException {
        Image image = ImageIO.read(getClass().getClassLoader().getResourceAsStream(str));

        return image;
    }

    public String getTabID() {
        return this.key_id;
    }

    public void updateWaypoint() {
        for (int i = 0; i < listWayPointMemo.size(); i++) {
            boolean _have = layoutMain.fileActive.contains(listWayPointMemo.get(i).getFullPath());
            if (_have) {
                try {
                    File fileupdate = new File(listWayPointMemo.get(i).getFullPath());
                    listWayPointMemo.set(i, readWayPoint(fileupdate));
                    layoutMain.fileActive.remove(listWayPointMemo.get(i).getFullPath());
                    canvas.setPointFile(listWayPointMemo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private final WaypointModel readWayPoint(File file) throws Exception {
        BufferedReader r = new BufferedReader(new FileReader(file));
        String s = "";
        PointDouble[] wayPointOneFlie = new PointDouble[0];
        ArrayList<String[]> dataInfile = new ArrayList<String[]>(0);
        while ((s = r.readLine()) != null) {
            String[] data = s.split(",");
            dataInfile.add(data);
            double x = ((Double.parseDouble(data[0]) - (double) originMap.get(0)) / 0.05);
            double y = ((height)
                    - (Double.parseDouble(data[1]) - (double) originMap.get(1)) / 0.05);
            PointDouble pointDouble = new PointDouble(x, y);
            wayPointOneFlie = MyArray.arrayAdd(wayPointOneFlie, pointDouble);

        }
        r.close();
        String firstNode = "";
        String lastNode = "";
        try {
            String nameWithoucsv = file.getName().substring(0, file.getName().length() - 4);
            String[] listNodename = nameWithoucsv.split("-");
            firstNode = listNodename[0];
            lastNode = listNodename[1];
        } catch (Exception e) {
            System.err.println("can't read nodeName");
        }
        String makeKey = String.valueOf(new Random().nextInt(1000)) + file.getName();
        WaypointModel modelWaypointOneFile = new WaypointModel(makeKey, file.getName(), file.getAbsolutePath(),
                wayPointOneFlie,
                dataInfile, firstNode, lastNode);

        return modelWaypointOneFile;
    }

    private int checkCsvExist(String filePath) {
        for (int i = 0; i < listWayPointMemo.size(); i++) {
            if (listWayPointMemo.get(i).getFullPath().equals(filePath)) {
                return i;
            }
        }
        return -1;
    }

    private void runChoosserFile(List<File> droppedFiles) {
       
            for (File file : droppedFiles) {
                // System.out.println(file.toString());
                if (file.isDirectory() || file.getName().toUpperCase().endsWith(".PROPERTIES")) {
                    // System.out.println("Directoty");
                    File filesList[] = file.listFiles();
                    for (int i = 0; i < filesList.length; i++) {
                        if (filesList[i].isFile() && filesList[i].getName().toLowerCase().endsWith(".csv")) {
                            // WaypointModel model = readWayPoint(fileInside);
                            
                            try {
                                int indexUpdate = checkCsvExist(filesList[i].getAbsolutePath());
                                if (indexUpdate > -1) {
                                    listWayPointMemo.set(indexUpdate, readWayPoint(filesList[i]));
                                } else {
                                    listWayPointMemo.add(readWayPoint(filesList[i]));
                                    fullPath = MyArray.arrayAddString(fullPath, filesList[i].getAbsolutePath());
                                }
                            } catch (Exception e) {
                                 System.err.println("read csv file Error");
                            }

                        }
                    }
                } else if (file.isFile() && file.getName().toLowerCase().endsWith(".csv")) {
                    // WaypointModel model = readWayPoint(file);
                    // System.out.println("CSV");
                    try {
                        int indexUpdate = checkCsvExist(file.getAbsolutePath());
                    if (indexUpdate > -1) {
                        listWayPointMemo.set(indexUpdate, readWayPoint(file));
                    } else {
                        listWayPointMemo.add(readWayPoint(file));
                        fullPath = MyArray.arrayAddString(fullPath, file.getAbsolutePath());
                    }
                    } catch (Exception e) {
                        System.err.println("read csv file Error");
                    }
                    
                }

            }
            listWayPoint = listWayPointMemo;
            setBarFileName();
            canvas.setPointFile(listWayPoint);
    }

    private void buildPanelInsideScrollNoFile() {
        if (paneInsideScroll.getLayout() instanceof FlowLayout) {
            paneInsideScroll.removeAll();
            paneInsideScroll.setLayout(new BoxLayout(paneInsideScroll, BoxLayout.Y_AXIS));
            paneInsideScroll.setBorder(new EmptyBorder(50, 0, 0, 0));
            paneInsideScroll.setPreferredSize(new Dimension(272, 50));
            paneInsideScroll.setBackground(new Color(237, 247, 255));
            JPanel sizeBox = new JPanel();
            // sizeBox.setPreferredSize(new Dimension(10, 10));
            sizeBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            ImageIcon upIcon = new ImageIcon();
            try {
                upIcon = new ImageIcon(
                        getResource("images/upload.png").getScaledInstance(40, 40, java.awt.Image.SCALE_SMOOTH)); // scale
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            JLabel uploadLabel = new JLabel(upIcon);
            uploadLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel drag = new JLabel("Drag & Drop");
            drag.setAlignmentX(Component.CENTER_ALIGNMENT);
            drag.setPreferredSize(new Dimension(100, 25));
            drag.setFont(new Font("sans-serif", Font.PLAIN, 14));

            JButton btnBrowse = new JButton("or Browse");
            btnBrowse.setFont(new Font("sans-serif", Font.PLAIN, 12));
            btnBrowse.setContentAreaFilled(false);
            btnBrowse.setBorderPainted(false);
            btnBrowse.setFocusPainted(false);
            btnBrowse.setForeground(Color.BLUE);
            btnBrowse.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnBrowse.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openFileCSV();
                }
            });
            listWayPoint = new ArrayList<WaypointModel>(0);
            canvas.clearPointFile();
            paneInsideScroll.add(uploadLabel);
            paneInsideScroll.add(drag);
            paneInsideScroll.add(btnBrowse);
            paneInsideScroll.revalidate();
            paneInsideScroll.repaint();
        }
    }

    public void removeWayPoint(String keyremove) {
        try {
            int indexRemove = -1;
            String[] newfullPath = new String[0];
            for (int i = 0; i < listWayPointMemo.size(); i++) {
                if (listWayPointMemo.get(i).getKey().equals(keyremove)) {
                    indexRemove = i;
                    continue;
                }
                newfullPath = MyArray.arrayAddString(newfullPath, listWayPointMemo.get(i).getFullPath());
            }
            if (indexRemove == -1)
                return;
            // Update the fileName array with the new array
            listWayPointMemo.remove(indexRemove);

            fullPath = newfullPath;
            layoutMain.saveStoreFile(newfullPath);
            if (searchBar.getText().equals("")) {
                listWayPoint = listWayPointMemo;
                setBarFileName();
                canvas.setPointFile(listWayPoint);
            } else {
                searchEngine(searchBar.getText());
            }
        } catch (Exception ex) {
           System.err.println("removeWayPoint error"+ex.toString());
        }

    }

    protected void setModeClick(int mode) {
        this.curMode = mode;
        switch (mode) {
            case 3:
                markBox.setVisible(false);
                newNodeBox.setVisible(true);
                pointBox.setVisible(true);
                break; // pointer
            case 4:
                markBox.setVisible(true);
                pointBox.setVisible(false);
                newNodeBox.setVisible(false);
                break; // add
        }
    }

    protected int getModeClick() {
        return this.curMode;
    }

    private void setBarFileName() {
        if (listWayPointMemo.isEmpty()) {
            buildPanelInsideScrollNoFile();
            return;
        }
        paneInsideScroll.removeAll();
        paneInsideScroll.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        paneInsideScroll.setBorder(null);
        // System.out.println(fileName.length);
        paneInsideScroll.setPreferredSize(new Dimension(272, 20 + 25 * listWayPoint.size()));

        for (WaypointModel model : listWayPoint) {
            final Dot dot = new Dot();
            final EyeButton eye = new EyeButton(dot);
            final FileNamePane fileNameBox = new FileNamePane();
            fileNameBox.setPreferredSize(new Dimension(302, 25));
            fileNameBox.addActionListener(new ActionListener() { // click file box focus
                public void actionPerformed(ActionEvent e) {
                    if (eye.getVisible()) {
                        boolean show = fileNameBox.switchShow();
                        if (show) {
                            model.modeAction = 2;// 2=> waypoint focus
                            canvas.setPointFile(listWayPoint);
                        } else {
                            model.modeAction = 1;// 2=> waypoint show nolmal
                            canvas.setPointFile(listWayPoint);
                        }

                    }
                }
            });

            eye.addActionListener(new ActionListener() { // click hidden file
                public void actionPerformed(ActionEvent e1) {
                    boolean show = eye.setSwichShow();
                    if (show) {
                        fileNameBox.setVisible(true);
                        model.modeAction = 1;// 1 => waypoint show nolmal
                    } else {
                        fileNameBox.setVisible(false);
                        model.modeAction = 0;// 0 => waypoint hide
                    }
                    canvas.setPointFile(listWayPoint);
                }
            });

            ImageIcon arrorIcon = new ImageIcon();
            try {
                arrorIcon = new ImageIcon(
                        getResource("images/pencil.png").getScaledInstance(18, 18, java.awt.Image.SCALE_SMOOTH)); // scale

            } catch (IOException e2) {
                e2.printStackTrace();
            }
            JButton navigateEdit = new JButton(arrorIcon);
            navigateEdit.setPreferredSize(new Dimension(20, 20));
            navigateEdit.setFocusPainted(false);
            navigateEdit.setContentAreaFilled(false);
            navigateEdit.setBorderPainted(false);
            navigateEdit.addActionListener(new ActionListener() { // click hidden file
                public void actionPerformed(ActionEvent e1) {
                    layoutMain.newTabFocus(myMapImage, model.getName(), originMap, model, mapPathName,
                            model.getFullPath(), pointAdd);
                }
            });
            JLabel strFile = new JLabel(model.getName());
            strFile.setFont(new Font("sans-serif", Font.PLAIN, 10));
            ButtonClose2 btnClose = new ButtonClose2("x");
            btnClose.addActionListener(new ActionListener() { // click Close File
                public void actionPerformed(ActionEvent e) {
                    removeWayPoint(model.getKey());
                }
            });
            switch (model.modeAction) {
                case 0:
                    fileNameBox.setVisible(eye.setSwichShow());
                    break;
                case 1:
                    fileNameBox.setBg(false);
                    break;
                case 2:
                    fileNameBox.setBg(true);
                    break;
            }
            fileNameBox.add(dot);
            fileNameBox.add(strFile);
            fileNameBox.add(eye);
            fileNameBox.add(navigateEdit);
            fileNameBox.add(btnClose);

            paneInsideScroll.add(fileNameBox);
        }
        paneInsideScroll.revalidate();
        paneInsideScroll.repaint();
    }

    private final boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            @SuppressWarnings("unused")
            final double d = Double.parseDouble(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    // ************************************************************************************************************************
    // */

    private void openFileCSV() {
            SaveConfig saveCurrent = SaveConfig.getInstance();
            JFileChooser fileChooser = new JFileChooser(saveCurrent.pathCurrent());
            FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV files (*.csv)", "csv");
            fileChooser.setFileFilter(filter);
            int result = fileChooser.showOpenDialog(BoxTool.this);

            if (result == JFileChooser.APPROVE_OPTION) {
                String _fileName = fileChooser.getSelectedFile().getAbsolutePath();

                final List<File> droppedFiles = new ArrayList<File>();
                droppedFiles.add(new File(_fileName));
                runChoosserFile(droppedFiles);
                layoutMain.saveStoreFile(fullPath);
            }
    }

    private boolean saveFileAndUpdate(String myfile) {
        for (int i = 0; i < listWayPointMemo.size(); i++) {
            if (listWayPointMemo.get(i).getFullPath().equals(myfile)) {
                try {
                    WaypointModel model = readWayPoint(new File(myfile));
                    listWayPointMemo.set(i, model);
                    if (!searchBar.getText().equals("")) {
                        for (int j = 0; j < listWayPoint.size(); j++) {
                            if (listWayPoint.get(j).getFullPath().equals(myfile)) {
                                listWayPoint.set(j, model);
                                break;
                            }
                        }
                        canvas.setPointFile(listWayPoint);
                    } else {
                        canvas.setPointFile(listWayPointMemo);
                    }

                    JOptionPane.showMessageDialog(this,
                            "This File have been updated",
                            "Success",
                            JOptionPane.WARNING_MESSAGE);
                    return true;
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                            "This File Save ready but Can not update",
                            "Success",
                            JOptionPane.WARNING_MESSAGE);
                    return false;
                }
            }
        }
        return false;
    }

    public void savePointsFinal() { // save to csv file
        if (this.pointDot.length < 2)
            return;
        SaveConfig saveCurrent = SaveConfig.getInstance();
        JFileChooser j = new JFileChooser(saveCurrent.pathCurrent());
        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV files (*.csv)", "csv");
        j.setFileFilter(filter);
        if (!tfnode1.getText().equals("") && !tfnode2.getText().equals("")) {
            String name = tfnode1.getText() + "-" + tfnode2.getText() + ".csv";
            j.setSelectedFile(new File(name));
        }
        int r = j.showSaveDialog(this);

        if (r == JFileChooser.APPROVE_OPTION) {
            // set the label to the path of the selected directory
            String directoryPath = j.getSelectedFile().getAbsolutePath();
            try {
                File file = new File(directoryPath);
                File directory = file.getParentFile();
                if (!file.getName().toLowerCase().endsWith(".csv")) {
                    file = new File(directoryPath + ".csv");
                }
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                PointDouble[] setPoint = curvePoint;
                if (!smooth) {
                    setPoint = pointLine;
                }
                List<String[]> data = new ArrayList<String[]>();
                // System.out.println(setPoint.length);
                for (int i = 0; i < setPoint.length; i++) {
                    final String poseX = String.valueOf(setPoint[i].x * 0.05 + originMap.get(0));
                    final String poseY = String.valueOf((height - setPoint[i].y) * 0.05 + originMap.get(1));
                    String theta = "0.0";
                    if (i < setPoint.length - 1) {
                        if (setPoint[i].x - setPoint[i + 1].x != 0) {
                            theta = String.valueOf(
                                    Math.atan2(setPoint[i].y - setPoint[i + 1].y, setPoint[i + 1].x - setPoint[i].x));
                            // System.out.println("---------------------------");
                            // System.out.println(setPoint.length-1);
                            // System.out.println("---------------------------");
                        } else {
                            theta = String.valueOf(Math.copySign(Math.PI / 2.0, setPoint[i].y - setPoint[i + 1].y));
                        }
                    }

                    String[] row = { poseX, poseY, String.valueOf(velocity), theta, String.valueOf(i + 1) };
                    data.add(row);
                }
                data.get(setPoint.length - 1)[3] = data.get(setPoint.length - 2)[3];
                
                FileWriter outputfile = new FileWriter(file);
                CSVWriter writer = new CSVWriter(outputfile, ',', CSVWriter.NO_QUOTE_CHARACTER,
                        CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
                writer.writeAll(data);
                writer.close();
                saveCurrent.saveCurrent(directory.toString());
                // System.out.println("File seved successfully to " + file.getAbsolutePath());
                boolean csv_exist = saveFileAndUpdate(file.getAbsolutePath());
                if (!csv_exist) {
                    int selected = JOptionPane.showConfirmDialog(this,
                            "Do you want show this path?",
                            "Success",
                            JOptionPane.YES_NO_OPTION);
                    if (selected == JOptionPane.YES_OPTION) {
                        List<File> fileSave = new ArrayList<File>();
                        fileSave.add(file);
                        runChoosserFile(fileSave);
                        layoutMain.saveStoreFile(fullPath);
                    }
                }

            } catch (IOException error) {
                System.err.println(error);
                JOptionPane.showMessageDialog(this,
                        "Can not save",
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
        final PointDouble[] point = pointLine;
        curvePoint = new PointDouble[pointLine.length];
        for (int i = 0; i < point.length; i++) {
            curvePoint[i] = new PointDouble(point[i].x, point[i].y);
        }
        final double tolerance = 10.0;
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
        canvas.setPoints(pointDot, curvePoint, arrow);
    }

    // pixel = e.getX()/zoom is PIXEL
    // point on canvas is e.getX()/zoom,e.getY()/zoom
    // waypointEdit is pixel can use diractly on canvas
    // real poseX = pixel * 0.05 + originMap.get(0);
    // real poseY = height - pixel * 0.05 + originMap.get(1);
    private final void makeLine() {
        if (pointDot.length > 1) {
            pointLine = new PointDouble[0];
            arrow = new PointDouble[0];

            for (int i = 0; i < pointDot.length - 1; i++) {
                final double deltaX = (pointDot[i + 1].x - pointDot[i].x); // pixel
                final double deltaY = (pointDot[i + 1].y - pointDot[i].y); // pixel

                final double distance = Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));// pixel
                final double cos = deltaX / distance;
                final double sin = deltaY / distance;
                // pixel I converse pointbetween to pixel becaruse distanse is pixel
                int allPointBetween = (int) Math.floor(distance * 0.05 * 100 / pointbetween);
                int counter = 0;
                while (counter < allPointBetween) {
                    double pX = pointDot[i].x + counter * pointbetween * cos / 5.0;// <=(100 * 0.05);
                    double pY = pointDot[i].y + counter * pointbetween * sin / 5.0;// <=(100 * 0.05);

                    pointLine = MyArray.arrayAdd(pointLine, new PointDouble(pX, pY));
                    counter++;
                }
                PointDouble center = new PointDouble(pointDot[i].x + deltaX / 2,
                        pointDot[i].y + deltaY / 2);

                PointDouble perpendicular = new PointDouble(center.x - (deltaY * 20 / distance),
                        center.y + (deltaX * 20 / distance));

                PointDouble head = new PointDouble((int) (perpendicular.x + deltaX / 10),
                        (int) (perpendicular.y + deltaY / 10));
                PointDouble tail = new PointDouble((int) (perpendicular.x - deltaX / 10),
                        (int) (perpendicular.y - deltaY / 10));

                double arrowWidthX = (head.x - tail.x) / 6;
                double arrowWidthY = (head.y - tail.y) / 6;
                PointDouble arrowHead1 = new PointDouble(
                        head.x - (arrowWidthX * Math.cos(0.349) - arrowWidthY * Math.sin(0.349)),
                        head.y - (arrowWidthY * Math.cos(0.349) + arrowWidthX * Math.sin(0.349)));
                PointDouble arrowHead2 = new PointDouble(
                        head.x - (arrowWidthX * Math.cos(-0.349) - arrowWidthY * Math.sin(-0.349)),
                        head.y - (arrowWidthY * Math.cos(-0.349) + arrowWidthX * Math.sin(-0.349)));
                arrow = MyArray.ArrowAdd(arrow, head, tail, arrowHead1, arrowHead2);
            }

            pointLine = MyArray.arrayAdd(pointLine, pointDot[pointDot.length - 1]);
            if (smooth) {
                smooth_point();
            } else {
                canvas.setPoints(pointDot, pointLine, arrow);
            }
        } else {
            canvas.setPoints(pointDot);
        }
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
                            String index = String.valueOf(selectedRow);
                            String col1 = table.getModel().getValueAt(selectedRow, 0).toString();
                            String col2 = table.getModel().getValueAt(selectedRow, 1).toString();
                            String action = "deleteAdd" + "," + index + "," + col1 + "," + col2;
                            undo.add(action);
                            model.removeRow(selectedRow);
                            table.getSelectionModel().clearSelection();
                            pointAdd.remove(selectedRow);
                            canvas.repaint();
                        }
                    } catch (Exception ex) {
                        System.err.println(ex);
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
                    zoom = Math.floor(zoom) + 1.0;

                } else {
                    if (zoom <= 1) {
                        zoom = zoom - 0.2;
                    } else {
                        zoom = zoom - 1.0;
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
                    orx = (int) ((viewX - w) / 2.0);

                }
                if (h < viewY) {
                    ory = (int) ((viewY - h) / 2.0);
                }

                // System.out.println("preZoom "+df1.format(prevZoom)+" zoom " +
                // df1.format(zoom));

                if (zoom == 1) {
                    zoomImfor.setBorder(new LineBorder(Color.WHITE));
                } else {
                    zoomImfor.setBorder(new LineBorder(Color.RED, 2, true));
                }
                zoomImfor.setText(" Scale :" + df1.format(zoom) + "  ");
                panelCanvas.setPreferredSize(new Dimension(w + 50, h + 50));
                canvas.reSize(orx, ory, w, h, zoom);
                // System.out.println("----- "+String.valueOf(width)+"
                // "+String.valueOf(height));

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
                throw new UnsupportedOperationException("Unimplemented method 'mouseWheelMoved'");
            }

        }

    };
    // =================================================================//=============
    private MouseAdapter mouseAdapter = new MouseAdapter() {
        private Point origin = null;

        @Override
        public void mouseMoved(MouseEvent e) {
            // System.out.println(originMap);
            final double _pixelX = (e.getX() - 1) / zoom;
            final double _pixelY = (e.getY() - 1) / zoom;
            final double poseX = _pixelX * 0.05 + originMap.get(0);
            final double poseY = (height - _pixelY) * 0.05 + originMap.get(1);
            tposex.setText(df2.format(poseX));
            tposey.setText(df2.format(poseY));
            tfx.setText(df2.format(_pixelX));
            tfy.setText(df2.format(height - _pixelY));

        }

        @Override
        public void mousePressed(MouseEvent e) {
            origin = new Point(e.getPoint());
            gridTF.setFocusable(false);
            betweenTF.setFocusable(false);
            velocityTf.setFocusable(false);
            searchBar.setFocusable(false);
            if (curMode == toolMode.POINTER.ordinal()) {
                if (e.getButton() == MouseEvent.BUTTON1) { // add
                                                           // point
                    undo.add("dot");
                    PointDouble point = new PointDouble((e.getX() - 1) / zoom, (e.getY() - 1) / zoom);
                    pointDot = MyArray.arrayAdd(pointDot, point);
                    makeLine();
                } else if (e.getButton() == MouseEvent.BUTTON3) { // back
                    if (!undo.isEmpty()) {
                        undo.remove(undo.size() - 1);
                        pointDot = MyArray.arrayPop(pointDot);
                        makeLine();
                    }

                }

            }
            if (curMode == toolMode.MARK.ordinal()) {
                if (e.getButton() == MouseEvent.BUTTON1) { // add // point
                    final double _pixelX = (e.getX() - 1) / zoom;
                    final double _pixelY = (e.getY() - 1) / zoom;
                    final String strPoseX = df4.format(_pixelX * 0.05 + originMap.get(0));
                    final String strPoseY = df4.format((height - _pixelY) * 0.05 + originMap.get(1));

                    PointDouble point = new PointDouble(_pixelX, _pixelY);
                    pointAdd.add(point);
                    model.addRow(new Object[] { strPoseX,
                            strPoseY, "" });
                    canvas.setPointsMarkMode(pointAdd);
                } else if (e.getButton() == MouseEvent.BUTTON3) { // back
                    if (!pointAdd.isEmpty()) {
                        model.removeRow(model.getRowCount() - 1);
                        table.getSelectionModel().clearSelection();
                        pointAdd.remove(pointAdd.size() - 1);
                        canvas.repaint();
                    }

                }

            }

        }

        @Override
        public void mouseDragged(MouseEvent e) {
            int modifiers = e.getModifiersEx();
            if (origin != null && (curMode == toolMode.MOVE.ordinal()
                    || (modifiers & InputEvent.BUTTON2_DOWN_MASK) == InputEvent.BUTTON2_DOWN_MASK)) {
                JViewport viewPort = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, canvas);
                if (viewPort != null) {
                    int deltaX = origin.x - e.getX();
                    int deltaY = origin.y - e.getY();
                    Rectangle view = viewPort.getViewRect();
                    view.x += deltaX;
                    view.y += deltaY;
                    canvas.scrollRectToVisible(view);
                }
            }
        }
    };

    private JScrollPane MapImage() {
        // =========================================================================//=
        // JPanel AllPane = new JPanel();
        panelCanvas = new JPanel();
        panelCanvas.setLayout(null);
        panelCanvas.setBackground(Color.WHITE);
        panelCanvas.setPreferredSize(new Dimension(this.width + 50, this.height + 50));
        scrollPane = new JScrollPane(panelCanvas);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        canvas = new MyCanvas(myMapImage, this.width, this.height);
        canvas.addMouseListener(mouseAdapter);
        canvas.addMouseMotionListener(mouseAdapter);
        canvas.addMouseWheelListener(mousewheel);
        panelCanvas.add(canvas);
        panelCanvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    gridTF.setFocusable(false);
                    betweenTF.setFocusable(false);
                    velocityTf.setFocusable(false);
                    searchBar.setFocusable(false);
                } catch (Exception e1) {
                    e1.printStackTrace();
                }

            }
        });
        return scrollPane;
    }

    public JPanel BoxDataValue() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(320, 500));
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    gridTF.setFocusable(false);
                    betweenTF.setFocusable(false);
                    velocityTf.setFocusable(false);
                    searchBar.setFocusable(false);
                } catch (Exception e1) {
                    e1.printStackTrace();
                }

            }
        });

        // panel.setBackground(Color.WHITE);
        // panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        JPanel paneDataMap = new JPanel();
        paneDataMap.setPreferredSize(new Dimension(300, 54));
        // paneDataMap.setBounds(0, 0, 330, 120);
        paneDataMap.setOpaque(false);
        paneDataMap.setLayout(new BoxLayout(paneDataMap, 1));
        JPanel mapNameBox = new JPanel();
        mapNameBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        mapNameBox.setPreferredSize(new Dimension(100, 30));
        mapNameBox.setLayout(new BoxLayout(mapNameBox, 2));
        mapNameBox.setOpaque(false);
        JLabel mapname = new JLabel(this.map);
        mapname.setFont(new Font("", Font.BOLD, 12));
        ImageIcon icon = new ImageIcon();
        try {
            icon = new ImageIcon(getResource("images/mapname.png"));
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        JLabel mapIcon = new JLabel(icon);
        mapIcon.setBorder(new EmptyBorder(0, 0, 0, 12));
        mapNameBox.add(mapIcon);
        mapNameBox.add(mapname);

        JLabel mapWidth = new JLabel();
        mapWidth.setText("Width : " + String.valueOf(this.width));
        mapWidth.setFont(new Font("", Font.PLAIN, 10));
        JLabel mapHeight = new JLabel();
        mapHeight.setText(" Height : " + String.valueOf(this.height) + "  ");
        mapHeight.setFont(new Font("", Font.PLAIN, 10));
        zoomImfor = new JLabel("Scale :" + df1.format(zoom));
        zoomImfor.setFont(new Font("", Font.PLAIN, 10));
        JPanel paneWH = new JPanel();
        paneWH.setOpaque(false);
        paneWH.setPreferredSize(new Dimension(300, 100));
        paneWH.setAlignmentX(Component.LEFT_ALIGNMENT);
        paneWH.setLayout(new BoxLayout(paneWH, 2));
        paneWH.add(mapWidth);
        paneWH.add(mapHeight);
        paneWH.add(zoomImfor);

        paneDataMap.add(mapNameBox);
        paneDataMap.add(paneWH);
        // ===================================================================//
        JPanel paneGrid = new JPanel(null);
        paneGrid.setPreferredSize(new Dimension(320, 60));
        paneGrid.setOpaque(false);
        TitlePaint Hgrid = new TitlePaint("Grid setting");
        Hgrid.setBounds(0, 0, 320, 20);
        JPanel paneboxgrid = new JPanel();
        paneboxgrid.setOpaque(false);
        paneboxgrid.setLayout(new FlowLayout(FlowLayout.LEFT));
        paneboxgrid.setBounds(0, 20, 320, 40);

        try {
            final Gridbtn gridIcon;
            gridIcon = new Gridbtn();
            gridIcon.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    canvas.setGrid(gridIcon.setGrid());
                }
            });
            paneboxgrid.add(gridIcon);
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        JLabel textset = new JLabel("grid");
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
        paneboxgrid.add(textset);
        paneboxgrid.add(gridTF);
        paneboxgrid.add(textcm);
        paneGrid.add(Hgrid);
        paneGrid.add(paneboxgrid);

        // -----------------------------------------------------------------------//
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
        panel1.setBounds(8, 32, 320, 20);
        panel1.setOpaque(false);
        panel1.add(lbx);
        panel1.add(tfx);
        panel1.add(lby);
        panel1.add(tfy);

        JPanel panel2 = new JPanel();
        panel2.setBounds(8, 64, 320, 20);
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

        // ================================================================================
        final JPanel loadFilePane = new JPanel(null);
        loadFilePane.setPreferredSize(new Dimension(320, 260));
        loadFilePane.setOpaque(false);
        TitlePaint loadLabel = new TitlePaint("Upload point file");
        loadLabel.setBounds(0, 0, 320, 20);
        searchBar = new JTextField(10);
        searchBar.setBounds(170, 30, 130, 24); // x,y,w,h
        searchBar.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                warn();
            }

            public void removeUpdate(DocumentEvent e) {
                warn();
            }

            public void insertUpdate(DocumentEvent e) {
                warn();
            }

            public void warn() {
                // System.out.println("Text changed in JTextField: " + searchBar.getText());
                searchEngine(searchBar.getText());
            }
        });
        searchBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                searchBar.setFocusable(true); // Set focusable to true on mouse click
            }
        });
        ButtonCustom btnClear = new ButtonCustom();
        btnClear.setText("Clear");
        btnClear.setStyle(ButtonStyle.SECONDARY);
        btnClear.setBounds(90, 30, 64, 24);
        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchBar.setText("");
                listWayPointMemo.clear();
                fullPath = new String[0];
                buildPanelInsideScrollNoFile();
                layoutMain.saveStoreFile(fullPath);

            }
        });
        ButtonCustom btnFile = new ButtonCustom();
        btnFile.setText("File");
        btnFile.setStyle(ButtonStyle.DESTRUCTIVE);
        btnFile.setBounds(10, 30, 64, 24);
        btnFile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openFileCSV();
            }
        });

        paneInsideScroll = new JPanel();
        buildPanelInsideScrollNoFile();
        JScrollPane scrollFile = new JScrollPane(paneInsideScroll);
        scrollFile.setBorder(new EmptyBorder(8, 5, 8, 0));
        scrollFile.setBorder(new LineBorder(Color.BLUE, 1, true));
        scrollFile.setBounds(18, 64, 280, 180);
        scrollFile.setDropTarget(new DropTarget() {
            public synchronized void drop(DropTargetDropEvent evt) {
                try {
                    evt.acceptDrop(DnDConstants.ACTION_COPY);
                    @SuppressWarnings("unchecked")
                    final List<File> droppedFiles = (ArrayList<File>) evt.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    runChoosserFile(droppedFiles);
                    layoutMain.saveStoreFile(fullPath);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        scrollFile.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollFile.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        loadFilePane.add(loadLabel);
        loadFilePane.add(btnFile);
        loadFilePane.add(btnClear);
        loadFilePane.add(scrollFile);
        loadFilePane.add(searchBar);

        // ================================================================================
        markBox = new JPanel(null);
        markBox.setVisible(false);
        markBox.setPreferredSize(new Dimension(320, 280));
        // markBox.setBackground(Color.WHITE);
        markBox.setOpaque(false);
        table = new JTable();

        TitlePaint addLabel = new TitlePaint("Mark position by point");
        addLabel.setBounds(0, 0, 320, 20);

        model = (DefaultTableModel) table.getModel();
        model.addColumn(headerAddpoint[0]);
        model.addColumn(headerAddpoint[1]);
        model.addColumn(headerAddpoint[2]);
        JScrollPane scrollTable = new JScrollPane();
        table.getColumnModel().getColumn(2).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(2).setCellEditor(new ButtonEditor(new JCheckBox()));
        scrollTable.setBorder(new LineBorder(Color.gray, 2, true));
        scrollTable.setViewportView(table);
        scrollTable.setBounds(8, 80, 304, 140);

        final JTextField addPointX = new JTextField(null, 10);
        final JTextField addPointY = new JTextField(null, 10);
        addPointX.setOpaque(false);
        addPointY.setOpaque(false);
        addPointX.setMaximumSize(addPointX.getPreferredSize());
        addPointY.setMaximumSize(addPointY.getPreferredSize());
        addPointX.setBorder(
                new CompoundBorder(BorderFactory.createTitledBorder("position x (m)"), addPointX.getBorder()));
        addPointY.setBorder(
                new CompoundBorder(BorderFactory.createTitledBorder("position y (m)"), addPointY.getBorder()));
        addPointY.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && isNumeric(addPointY.getText())) {
                    if (addPointX.getText().equals("")) {
                        addPointX.requestFocus();
                    } else {
                        try {
                            if (isNumeric(addPointX.getText())) {
                                final double x = (Double.parseDouble(addPointX.getText()) - originMap.get(0)) / 0.05;
                                final double y = (originMap.get(1) - Double.parseDouble(addPointY.getText())) / 0.05
                                        + height;
                                pointAdd.add(new PointDouble(x, y));
                                model.addRow(new Object[] { addPointX.getText(),
                                        addPointY.getText(), "" });
                                addPointX.setText(null);
                                addPointY.setText(null);
                                addPointX.requestFocus();
                                canvas.setPointsMarkMode(pointAdd);
                            }
                        } catch (ArrayIndexOutOfBoundsException ae) {
                            ae.printStackTrace();
                        }
                    }

                }

            }
        });
        addPointX.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && isNumeric(addPointX.getText())) {
                    if (addPointY.getText().equals("")) {
                        addPointY.requestFocus();
                    } else {
                        try {
                            if (isNumeric(addPointY.getText())) {
                                final double x = (Double.parseDouble(addPointX.getText()) - originMap.get(0)) / 0.05;
                                final double y = (originMap.get(1) - Double.parseDouble(addPointY.getText())) / 0.05
                                        + height;
                                pointAdd.add(new PointDouble(x, y));
                                model.addRow(new Object[] { addPointX.getText(),
                                        addPointY.getText(), "" });
                                addPointX.setText(null);
                                addPointY.setText(null);
                                addPointX.requestFocus();
                                canvas.setPointsMarkMode(pointAdd);
                            }
                        } catch (Exception ae) {
                            ae.printStackTrace();
                        }
                    }

                }
            }
        });
        JPanel panelAddPosition = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAddPosition.setOpaque(false);
        panelAddPosition.setBounds(8, 25, 300, 50);
        panelAddPosition.add(addPointX);
        panelAddPosition.add(addPointY);
        ButtonCustom btnDelete = new ButtonCustom("delete");
        btnDelete.setStyle(ButtonStyle.RED);
        btnDelete.setBounds(8, 230, 304, 30);
        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (model.getRowCount() > 0) {
                    int last = model.getRowCount() - 1;
                    String col1 = table.getModel().getValueAt(last, 0).toString();
                    String col2 = table.getModel().getValueAt(last, 1).toString();
                    pointAdd.remove(pointAdd.size() - 1);
                    model.removeRow(last);
                    table.getSelectionModel().clearSelection();
                    String action = "deleteAdd," + last + "," + col1 + "," + col2;
                    undo.add(action);
                    canvas.repaint();
                }
            }
        });
        markBox.add(addLabel);
        markBox.add(panelAddPosition);
        markBox.add(scrollTable);
        markBox.add(btnDelete);

        // ================================================================================
        pointBox = new JPanel(null);
        pointBox.setVisible(false);
        pointBox.setPreferredSize(new Dimension(320, 250));
        pointBox.setOpaque(false);
        TitlePaint labelPoint = new TitlePaint("Set property of Path");
        labelPoint.setBounds(0, 0, 320, 20);
        JPanel showNodePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        showNodePane.setOpaque(false);
        showNodePane.setBounds(2, 32, 320, 30);
        final Toggle chkBox5 = new Toggle("Node", true);
        chkBox5.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                canvas.setShowNode(e.getStateChange() == 1);
            }
        });
        final Toggle chkBox6 = new Toggle("Direction", true);
        chkBox6.setSelectedColor(new Color(180, 248, 245), new Color(8, 232, 222));
        chkBox6.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                canvas.setShowArrow(e.getStateChange() == 1);
            }
        });
        final Toggle chkRainBow = new Toggle("Rainbow", false);
        chkRainBow.setSelectedColor(new Color(245, 209, 209), Color.RED);
        chkRainBow.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                canvas.setRainbow(e.getStateChange() == 1);
            }
        });
        showNodePane.add(chkBox5);
        showNodePane.add(chkBox6);
        showNodePane.add(chkRainBow);

        JPanel velocityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // velocityPanel.setBackground(Color.WHITE);
        velocityPanel.setOpaque(false);
        velocityPanel.setBounds(6, 64, 290, 30);
        JLabel v = new JLabel("Velocity");
        v.setPreferredSize(new Dimension(112, 25));
        velocityTf = new JTextField(String.valueOf(velocity), 5);
        velocityTf.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
        velocityTf.setPreferredSize(new Dimension(58, 24));
        velocityTf.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                velocityTf.setFocusable(true); // Set focusable to true on mouse click
            }
        });
        velocityTf.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    velocityTf.setFocusable(false);
                    try {
                        double variable = Double.parseDouble(velocityTf.getText());
                        if (variable != velocity) {
                            velocity = variable;
                        } else {
                            velocityTf.setText(String.valueOf(velocity));
                        }

                    } catch (Exception ex) {
                        velocityTf.setText(String.valueOf(velocity));
                        ex.printStackTrace();
                    }
                }
            }
        });
        // tf.setBorder();
        JLabel M = new JLabel("m/s");
        M.setFont(new Font("", Font.PLAIN, 12));
        velocityPanel.add(v);
        velocityPanel.add(velocityTf);
        velocityPanel.add(M);

        JPanel betweenJPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // betweenJPanel.setBackground(Color.WHITE);
        betweenJPanel.setOpaque(false);
        betweenJPanel.setBounds(6, 94, 290, 30);
        JLabel l = new JLabel("Between");
        l.setPreferredSize(new Dimension(112, 25));
        betweenTF = new JTextField(String.valueOf(pointbetween), 5);
        betweenTF.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
        betweenTF.setPreferredSize(new Dimension(58, 24));
        betweenTF.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                betweenTF.setFocusable(true); // Set focusable to true on mouse click
            }
        });

        betweenTF.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    betweenTF.setFocusable(false);
                    try {
                        double variable = Double.parseDouble(betweenTF.getText());
                        if (variable >= 10 && variable != pointbetween) {
                            pointbetween = variable;
                            makeLine();
                        } else {
                            betweenTF.setText(String.valueOf(pointbetween));
                        }

                    } catch (Exception ex) {
                        betweenTF.setText(String.valueOf(pointbetween));
                        ex.printStackTrace();
                    }
                }
            }
        });
        // tf.setBorder();
        JLabel SI = new JLabel("cm");
        SI.setFont(new Font("", Font.PLAIN, 12));
        betweenJPanel.add(l);
        betweenJPanel.add(betweenTF);
        betweenJPanel.add(SI);

        JPanel smoothJPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // smoothJPanel.setBackground(Color.WHITE);
        smoothJPanel.setOpaque(false);
        smoothJPanel.setBounds(2, 134, 290, 30);
        JLabel l2 = new JLabel("Smooth");
        l2.setPreferredSize(new Dimension(90, 25));
        final JLabel smoothShow = new JLabel(String.valueOf(smoothvalue));
        smoothShow.setOpaque(true);
        smoothShow.setBackground(Color.WHITE);
        smoothShow.setPreferredSize(new Dimension(58, 24));
        smoothShow.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
        final JCheckBox chkBox1 = new JCheckBox();
        chkBox1.setSelected(true);
        chkBox1.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                smooth = e.getStateChange() == 1;
                makeLine();
            }
        });
        JLabel si = new JLabel("%");
        smoothJPanel.add(chkBox1);
        smoothJPanel.add(l2);
        smoothJPanel.add(smoothShow);
        smoothJPanel.add(si);

        final JSlider slider = new JSlider(0, 99, smoothvalue);
        slider.setOpaque(false);
        slider.setBounds(8, 170, 300, 30);
        slider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                smoothvalue = slider.getValue();
                smoothShow.setText(String.valueOf(slider.getValue()));
                if (smooth && pointDot.length > 1) {
                    smooth_point();
                }

            }
        });

        ButtonCustom clearPoint = new ButtonCustom();
        clearPoint.setStyle(ButtonStyle.RED);
        clearPoint.setText("CLEAR");
        clearPoint.setPreferredSize(new Dimension(150, 28));
        clearPoint.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pointDot = new PointDouble[0];
                pointLine = new PointDouble[0];
                canvas.setPoints(pointDot);
            }
        });
        ButtonCustom savePoint = new ButtonCustom();
        savePoint.setStyle(ButtonStyle.PRIMARY);
        savePoint.setPreferredSize(new Dimension(150, 28));

        savePoint.setText("SAVE");
        savePoint.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                savePointsFinal();
            }
        });
        JPanel buttonBar = new JPanel(new FlowLayout());
        buttonBar.setOpaque(false);
        buttonBar.setBounds(0, 196, 320, 40);
        buttonBar.add(savePoint);
        buttonBar.add(clearPoint);

        pointBox.add(showNodePane);
        pointBox.add(labelPoint);
        pointBox.add(velocityPanel);
        pointBox.add(betweenJPanel);
        pointBox.add(smoothJPanel);
        pointBox.add(buttonBar);
        pointBox.add(slider);

        // ================================================================================
        newNodeBox = new JPanel(null);
        newNodeBox.setVisible(false);
        newNodeBox.setPreferredSize(new Dimension(320, 142));
        newNodeBox.setOpaque(false);
        TitlePaint addNewNode = new TitlePaint("Add new node");
        addNewNode.setBounds(0, 0, 320, 20);

        JPanel node1Pane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        node1Pane.setOpaque(false);
        node1Pane.setBounds(0, 32, 300, 32);
        JLabel node1 = new JLabel("node 1");
        node1.setFont(new Font("", Font.PLAIN, 12));
        tfnode1 = new JTextField();
        tfnode1.setPreferredSize(new Dimension(120, 20));
        tfnode1.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED, Color.BLUE, Color.PINK));
        node1Pane.add(node1);
        node1Pane.add(tfnode1);

        JPanel node2Pane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        node2Pane.setBounds(0, 72, 300, 32);
        node2Pane.setOpaque(false);
        JLabel node2 = new JLabel("node 2");
        node2.setFont(new Font("", Font.PLAIN, 12));
        tfnode2 = new JTextField();
        tfnode2.setPreferredSize(new Dimension(120, 20));
        tfnode2.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED, Color.GREEN, Color.CYAN));
        node2Pane.add(node2);
        node2Pane.add(tfnode2);
        SwapLine swapLine = new SwapLine();
        swapLine.setBounds(168, 44, 32, 44);
        ImageIcon iconSwap = new ImageIcon();
        try {
            iconSwap = new ImageIcon(getResource("images/swap.png"));
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        JButton btnSwapIcon = new JButton(iconSwap);
        btnSwapIcon.setBorderPainted(false);
        btnSwapIcon.setBackground(Color.WHITE);
        btnSwapIcon.setFocusPainted(false);
        btnSwapIcon.setBounds(188, 54, 24, 24);
        btnSwapIcon.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                swapNode = !swapNode;
                pointDot = MyArray.reverse(pointDot, pointDot.length);
                makeLine();
            }
        });

        ButtonCustom clearNodeName = new ButtonCustom();
        clearNodeName.setStyle(ButtonStyle.RED);
        clearNodeName.setText("CLEAR");
        clearNodeName.setPreferredSize(new Dimension(150, 28));
        clearNodeName.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] nodeName = { "", "" };
                tfnode1.setText("");
                tfnode2.setText("");
                canvas.setNodeName(nodeName);
            }
        });
        ButtonCustom setNode = new ButtonCustom();
        setNode.setStyle(ButtonStyle.PRIMARY);
        setNode.setPreferredSize(new Dimension(150, 28));

        setNode.setText("Set Node");
        setNode.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] nodeName = { "", "" };
                if (!tfnode1.getText().equals("")) {
                    nodeName[0] = tfnode1.getText();
                }
                if (!tfnode2.getText().equals("")) {
                    nodeName[1] = tfnode2.getText();
                }
                canvas.setNodeName(nodeName);
            }
        });
        JPanel buttonBar2 = new JPanel(new FlowLayout());
        buttonBar2.setOpaque(false);
        buttonBar2.setBounds(4, 104, 312, 40);
        buttonBar2.add(setNode);
        buttonBar2.add(clearNodeName);

        newNodeBox.add(addNewNode);
        newNodeBox.add(node1Pane);
        newNodeBox.add(node2Pane);
        newNodeBox.add(btnSwapIcon);
        newNodeBox.add(swapLine);
        newNodeBox.add(buttonBar2);
        // ==========================================================================//
        panel.add(paneDataMap);
        panel.add(paneGrid);
        panel.add(panePointer);
        panel.add(loadFilePane);
        panel.add(markBox);
        panel.add(newNodeBox);
        panel.add(pointBox);

        return panel;
    }
}
