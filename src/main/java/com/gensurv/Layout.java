package com.gensurv;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.apache.commons.lang3.SystemUtils;
import org.yaml.snakeyaml.Yaml;

import com.button.NavIcon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;

public class Layout extends JFrame {
	private JLabel mode;
	private int numTabs;
	protected JTabbedPane tabbedPane;
	private JPanel panelnavbar;
	private JPanel emtryMap;
	private DataStorage dataStorage;
	protected List<String> fileActive = new ArrayList<>();

	/**
	 * Launch the application.
	 * /**
	 * Create the frame.
	 */
	public Layout() {

		UIManager.put("TabbedPane.contentAreaColor", new Color(240, 238, 232));
		UIManager.put("TabbedPane.selected", new Color(240, 238, 232));
		UIManager.put("TabbedPane.background", new Color(186, 212, 250));
		setTitle("GENSURV PLANNER 2.2"); // Add the title to frame
		try {
			setIconImage(getImage("images/planner.png"));
		} catch (IOException e) {
			System.out.println(e);
		}
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Terminate program on close button
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setMinimumSize(new Dimension(800, 500));
		getContentPane().setLayout(new BorderLayout(0, 0));
		pack();
		setLocationByPlatform(true);
		getContentPane().setBackground(new Color(186, 212, 250));
		try {
			emtryMap = EmtryMap();
			dataStorage = DataStorage.getInstance();
			final HashMap<String, String> mapStore = dataStorage.readStorage();
			if (!mapStore.isEmpty()) {
				boolean first = true;
				for (Map.Entry<String, String> set : mapStore.entrySet()) { // have map
					try {
						final MyMap map = new MyMap(set.getValue());
						final String window = map.<String>get("window");
						final String mapPath = map.<String>get("mapPath");
						final String name = map.<String>get("name");
						final List<Double> origin = new ArrayList<Double>(2);
						origin.add(Double.parseDouble(map.<String>get("origin_x")));
						origin.add(Double.parseDouble(map.<String>get("origin_y")));
						final String[] filecsv = map.<String[]>get("file");
						final String keyid = set.getKey();
						final BufferedImage myMap = ReadGPMImage.pixelToImage(mapPath);
						// System.out.println(window);
						if (window.equals("normal")) {
							BoxTool boxTool;
							if (filecsv != null) {
								boxTool = new BoxTool(keyid, myMap, mapPath, name, origin, filecsv, this);
							} else {
								boxTool = new BoxTool(keyid, myMap, mapPath, name, origin, this);
							}
							if (first) {
								/* add first tab */
								tabbedPane = new JTabbedPane(JTabbedPane.TOP,
										JTabbedPane.SCROLL_TAB_LAYOUT);
								tabbedPane.setUI(new OffsetTabbedPaneUI());
								tabbedPane.add(boxTool, name,
										numTabs++);
								tabbedPane.setTabComponentAt(0, new DemoCustomTab(this, keyid));
								tabbedPane.add(EmtryMap(), "+", numTabs++);
								first = false;
								continue;
							}
							int index = numTabs - 1;
							tabbedPane.add(boxTool, name, index);
							tabbedPane.setTabComponentAt(index, new DemoCustomTab(this, keyid));
							tabbedPane.setSelectedIndex(index); // show tab index 0,1,2.. tabbedPane have
							numTabs++;
						} else if (window.equals("focus")) {
							final WaypointModel waypointModel = readWayPoint(new File(filecsv[0]),
									myMap.getHeight(),
									origin);
							final PathFocus pathfocus = new PathFocus(keyid, myMap, name, filecsv[0], origin,
									waypointModel,new ArrayList<PointDouble>(), this);
							if (first) {
								/* add first tab */
								tabbedPane = new JTabbedPane(JTabbedPane.TOP,
										JTabbedPane.SCROLL_TAB_LAYOUT);
								tabbedPane.setUI(new OffsetTabbedPaneUI());
								tabbedPane.add(pathfocus, name,
										numTabs++);
								tabbedPane.setTabComponentAt(0, new DemoCustomTab(this, keyid));
								tabbedPane.add(EmtryMap(), "+", numTabs++);
								first = false;
								continue;
							}
							int index = numTabs - 1;
							tabbedPane.add(pathfocus, name, index);
							tabbedPane.setTabComponentAt(index, new DemoCustomTab(this, keyid));
							tabbedPane.setSelectedIndex(index); // show tab index 0,1,2.. tabbedPane have
							numTabs++;
						}
					} catch (Exception ex) {
						dataStorage.deleteKey(set.getKey());
						continue;
					}

				}
				if (tabbedPane == null)
					throw new Exception("config.properties is problem with recording.");
				tabbedPane.addChangeListener(changeListener);
				getContentPane().add(BoxToolBar(), BorderLayout.NORTH); // appbar
				getContentPane().add(tabbedPane, BorderLayout.CENTER);
			} else {
				tabbedPane = null;
				numTabs = 0;
				getContentPane().add(BoxToolBar(), BorderLayout.NORTH); // appbar
				getContentPane().add(emtryMap, BorderLayout.CENTER); // body
			}
		} catch (Exception ex) {
			System.err.println(ex);
			// ex.printStackTrace();
			tabbedPane = null;
			numTabs = 0;
			getContentPane().add(BoxToolBar(), BorderLayout.NORTH); // appbar
			getContentPane().add(emtryMap, BorderLayout.CENTER); // body
		}
		setVisible(true);
	}

	public void saveStoreFile(String[] fileCSV) {
		String tab_id = null;
		if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
			BoxTool component = (BoxTool) tabbedPane.getSelectedComponent();
			tab_id = component.getTabID();
		} else if (tabbedPane.getSelectedComponent() instanceof PathFocus) {
			PathFocus component = (PathFocus) tabbedPane.getSelectedComponent();
			tab_id = component.getTabID();
		}
		if (tab_id != null) {
			try {
				String file = "";
				String[] store = (String[]) ((String) dataStorage.readStorage().get(tab_id)).split(",");
				for (String f : fileCSV) {
					file += f + ",";
				}
				String storeTabData = store[0] + "," + store[1] + "," + store[2] + "," + store[3] + "," + store[4] + ","
						+ file;
				dataStorage.saveStorage(tab_id, storeTabData);
			} catch (Exception e) {
				System.err.println(e);
				;
			}

		}

	}

	public void saveStoreFileNotOriginalPath(String oldname, String newname, String fileCSV) {
		String tab_id = null;
		if (tabbedPane.getSelectedComponent() instanceof PathFocus) {
			try {
				int index_tap = tabbedPane.indexOfTab(oldname);
				if (index_tap != -1) {
					tabbedPane.setTitleAt(index_tap, newname);
				}
				PathFocus component = (PathFocus) tabbedPane.getSelectedComponent();
				tab_id = component.getTabID();
				String[] store = (String[]) ((String) dataStorage.readStorage().get(tab_id)).split(",");
				String storeTabData = store[0] + "," + newname + "," + store[2] + "," + store[3] + "," + store[4] + ","
						+ fileCSV;
				dataStorage.saveStorage(tab_id, storeTabData);
			} catch (Exception e) {
				System.err.println(e);
				// e.printStackTrace();
			}
		}
	}

	private final PointDouble[] arrayAdd(PointDouble arr[], PointDouble value) {
		if (value == null)
			return arr;
		int size = arr.length;
		PointDouble[] newArray = Arrays.copyOf(arr, size + 1);
		newArray[size] = value;
		return newArray;
	}

	private final WaypointModel readWayPoint(File file, int height, List<Double> originMap)
			throws Exception {
		BufferedReader r = new BufferedReader(new FileReader(file));
		String s = "";
		PointDouble[] wayPointOneFlie = new PointDouble[0];
		ArrayList<String[]> dataInfile = new ArrayList<String[]>(0);
		while ((s = r.readLine()) != null) {
			String[] data = s.split(",");
			dataInfile.add(data);
			double x = ((Double.parseDouble(data[0]) - (double) originMap.get(0)) / (0.05));
			double y = ((height)
					- (Double.parseDouble(data[1]) - (double) originMap.get(1)) / (0.05));
			PointDouble pointDouble = new PointDouble(x, y);
			wayPointOneFlie = arrayAdd(wayPointOneFlie, pointDouble);

		}
		r.close();
		return new WaypointModel(wayPointOneFlie, dataInfile);
	}

	private ActionListener openFile = new ActionListener() {
		@Override
		public void actionPerformed(ActionEvent e) {
			JFileChooser j = new JFileChooser();
			FileNameExtensionFilter filter = new FileNameExtensionFilter("YAML files (*.yaml)", "yaml");
			j.setFileFilter(filter);

			// invoke the showsOpenDialog function to show the save dialog
			int r = j.showOpenDialog(Layout.this);

			// if the user selects a file
			if (r == JFileChooser.APPROVE_OPTION)

			{
				// set the label to the path of the selected file

				try {
					String fileName = j.getSelectedFile().getAbsolutePath(); // filename is .YAML
					// Load YAML file using FileInputStream
					File f = new File(fileName);
					InputStream inputStream = new FileInputStream(f);

					// Create a Yaml instance
					Yaml yaml = new Yaml();

					// Parse YAML file into a Map
					@SuppressWarnings("unchecked")
					final Map<String, Object> data = (Map<String, Object>) yaml.load(inputStream);

					if (data.get("image") != null && data.get("origin") != null) {
						String image = (String) data.get("image");
						@SuppressWarnings("unchecked")
						List<Double> origin = (ArrayList<Double>) data.get("origin");
						String mapPath = "";
						if (SystemUtils.IS_OS_WINDOWS) {
							mapPath = f.getParentFile() + "\\" + image;
						} else if (SystemUtils.IS_OS_LINUX) {
							mapPath = f.getParentFile() + "/" + image;
						} else {
							mapPath = f.getParentFile() + "/" + image;
						}
						if (!new File(mapPath).exists()) { // use when String data of image not correct. i will use name
															// of YAML
							String imageNameFromYAML = f.getPath().replace(".yaml", ".pgm");
							mapPath = imageNameFromYAML;
						}
						MyMap map = new MyMap(5);
						map.add("window", "normal");
						map.add("name", f.getName());
						map.add("mapPath", mapPath);
						map.add("origin_x", Double.toString(origin.get(0)));
						map.add("origin_y", Double.toString(origin.get(1)));
						Random rand = new Random();
						String keyId = "tab_" + String.valueOf(rand.nextInt(1000000));
						if (numTabs == 0) {
							createJTabbedPane(keyId, mapPath, f.getName(), origin);
						} else {
							addNewTab(keyId, mapPath, f.getName(), origin);

						}
						dataStorage.saveStorage(keyId, map.getToString());

					}

				} catch (Exception exp) {
					System.err.println(exp);
					// exp.printStackTrace();
				}

			}
			// if the user cancelled the operation
			else
				System.out.println("the user cancelled the operation");
		}
	};

	private Image getImage(String str) throws IOException {
		// System.out.println(getClass().getClassLoader().getResource("images/folder.png").getPath());
		Image image = ImageIO.read(getClass().getClassLoader().getResourceAsStream(str));
		return image;
	}

	private JPanel BoxToolBar() {
		JPanel panel = new JPanel(new GridLayout(1, 2, 0, 0));
		panel.setBackground(Color.WHITE);
		JButton btnFile;
		JButton btnSave;
		JButton btnMove;
		JButton btnPath;
		JButton btnMark;
		try {
			btnFile = new NavIcon("file", getImage("images/folder.png"));
			btnSave = new NavIcon("save", getImage("images/savecolor.png"));
			btnMove = new NavIcon("move", getImage("images/move.png"));
			btnPath = new NavIcon("path", getImage("images/route.png"));
			btnMark = new NavIcon("mark", getImage("images/location-pin.png"));
		} catch (IOException e) {
			return panel;
		}

		btnFile.addActionListener(openFile);
		btnSave.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (numTabs > 0) {
					try {
						if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
							BoxTool component = (BoxTool) tabbedPane.getSelectedComponent();
							component.savePointsFinal();
						} else if (tabbedPane.getSelectedComponent() instanceof PathFocus) {
							PathFocus component = (PathFocus) tabbedPane.getSelectedComponent();
							component.savePointsFinal();
						}

					} catch (Exception ex) {
						// ex.printStackTrace();
						System.err.println(ex);
					}

				}

			}
		});
		btnMove.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				if (numTabs > 0) {
					try {
						if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
							BoxTool com = (BoxTool) tabbedPane.getSelectedComponent();
							com.setModeClick(2);
							setModeNavBar(2);
						}

					} catch (Exception ex) {
						// ex.printStackTrace();
						System.err.println(ex);
					}

				}

			}
		});
		btnPath.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (numTabs > 0) {
					try {
						if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
							BoxTool com = (BoxTool) tabbedPane.getSelectedComponent();
							com.setModeClick(3);
							setModeNavBar(3);
						}

					} catch (Exception ex) {
						System.err.println(ex);

					}

				}

			}
		});
		btnMark.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (numTabs > 0) {
					try {
						if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
							BoxTool com = (BoxTool) tabbedPane.getSelectedComponent();
							com.setModeClick(4);
							setModeNavBar(4);
						}

					} catch (Exception ex) {
						System.err.println(ex);

					}

				}

			}

		});

		panelnavbar = new JPanel();
		panelnavbar.setLayout(new FlowLayout(0, 0, 0));
		panelnavbar.setBackground(Color.white);
		panelnavbar.add(btnFile);
		panelnavbar.add(btnSave);
		panelnavbar.add(btnMove);
		panelnavbar.add(btnPath);
		panelnavbar.add(btnMark);

		mode = new JLabel("");
		mode.setFont(new Font("Arial", Font.PLAIN, 14));
		mode.setForeground(Color.BLACK);
		panel.add(panelnavbar);
		panel.add(this.mode);
		return panel;
	}

	private void setModeNavBar(int mode) {
		String strMode;
		switch (mode) {
			case 2:
				this.mode.setText("mode : Move map");
				strMode = "move";
				break;
			case 3:
				this.mode.setText("mode : Draw Path");
				strMode = "path";
				break;
			case 4:
				this.mode.setText("mode : Mark position");
				strMode = "mark";
				break;
			default:
				this.mode.setText("");
				strMode = "";
				break;
		}
		Component[] components = panelnavbar.getComponents();
		for (Component btn : components) {
			if (btn instanceof NavIcon) {
				((NavIcon) btn).setcurrentMode(strMode);
			}
		}
	}

	ChangeListener changeListener = new ChangeListener() {
		public void stateChanged(ChangeEvent changeEvent) {
			int index = tabbedPane.getSelectedIndex();
			if (index > -1 && index < numTabs - 1) {
				try {
					if (tabbedPane.getSelectedComponent() instanceof BoxTool) {
						BoxTool component = (BoxTool) tabbedPane.getSelectedComponent();

						setModeNavBar(component.getModeClick());
						if (!fileActive.isEmpty()) {
							component.updateWaypoint();
						}

					} else {
						setModeNavBar(8);
					}
				} catch (ClassCastException ce) {
					setModeNavBar(8);
					ce.printStackTrace();
				}

			} else {
				setModeNavBar(8);

			}
		}
	};

	public void newTabFocus(BufferedImage myPicture, String name, List<Double> origin,
			WaypointModel waypointModel, String mapPath, String csvPath,List<PointDouble> pointAdd) {
		int index = numTabs - 1;
		/* add new tab */
		Random rand = new Random();
		String keyid = "tab_" + String.valueOf(rand.nextInt(1000000));
		MyMap map = new MyMap(6);
		map.add("window", "focus");
		map.add("name", name);
		map.add("mapPath", mapPath);
		map.add("origin_x", Double.toString(origin.get(0)));
		map.add("origin_y", Double.toString(origin.get(1)));
		map.add("file", csvPath);
		try {
			PathFocus comp = new PathFocus(keyid, myPicture, name, csvPath, origin, waypointModel,pointAdd, this);
			tabbedPane.add(comp, name, index);
			tabbedPane.setTabComponentAt(index, new DemoCustomTab(this, keyid));
			tabbedPane.setSelectedIndex(index); // show tab index 0,1,2.. tabbedPane have
			numTabs++;
			dataStorage.saveStorage(keyid, map.getToString());
		} catch (Exception ex) {
			System.err.println(ex);

		}

	}

	private void createJTabbedPane(String keyid, String mapPath, String name, List<Double> origin) throws IOException {
		tabbedPane = new JTabbedPane(JTabbedPane.TOP,
				JTabbedPane.SCROLL_TAB_LAYOUT);
		tabbedPane.setUI(new OffsetTabbedPaneUI());
		final BufferedImage myMap = ReadGPMImage.pixelToImage(mapPath);
		BoxTool boxTool = new BoxTool(keyid, myMap, mapPath, name, origin, this);
		/* add first tab */
		tabbedPane.add(boxTool, name,
				numTabs++);
		tabbedPane.setTabComponentAt(0, new DemoCustomTab(this, keyid));

		/* add tab to add new tab when click */
		tabbedPane.add(emtryMap, "+", numTabs++);
		tabbedPane.addChangeListener(changeListener);
		getContentPane().remove(emtryMap);
		getContentPane().add(tabbedPane, BorderLayout.CENTER);
		getContentPane().revalidate();
		getContentPane().repaint();
	}

	private void addNewTab(String keyid, String mapPath, String name, List<Double> origin) throws IOException {
		int index = numTabs - 1;
		final BufferedImage myMap = ReadGPMImage.pixelToImage(mapPath);
		BoxTool boxTool = new BoxTool(keyid, myMap, mapPath, name, origin, this);
		tabbedPane.add(boxTool, name, index);
		/* set tab is custom tab */
		tabbedPane.setTabComponentAt(index, new DemoCustomTab(this, keyid));
		tabbedPane.setSelectedIndex(index); // show tab index 0,1,2.. tabbedPane have
		numTabs++;

	}

	public void removeTab(int index, String tab_id) {
		tabbedPane.remove(index);
		dataStorage.deleteKey(tab_id);
		numTabs--;
		if (index == numTabs - 1 && index > 0) { // if close tab closed emtrymap tab
			tabbedPane.setSelectedIndex(numTabs - 2);
		} else if (numTabs == 1 && index == 0) { // tab have one and repage to emtrymap()
			numTabs = 0;
			tabbedPane.removeChangeListener(changeListener);
			tabbedPane.remove(0);
			getContentPane().remove(tabbedPane);
			getContentPane().add(emtryMap, BorderLayout.CENTER);
			getContentPane().revalidate();
			getContentPane().repaint();
		} else { // if close between tab and tab such as close 2 tab 2 is position between 1---3
			tabbedPane.setSelectedIndex(index);
		}
	}

	private JPanel EmtryMap() {
		JPanel pane0 = new JPanel();
		pane0.setBackground(new Color(231, 240, 253));
		RoundedPane paneImport = new RoundedPane();
		paneImport.background = new Color(255, 255, 255);
		paneImport.setPreferredSize(new Dimension(80, 80));
		paneImport.setLayout(new BoxLayout(paneImport, BoxLayout.Y_AXIS));
		paneImport.setBorder(new EmptyBorder(20, 0, 0, 0));
		ImageIcon imageicon = new ImageIcon();
		try {
			imageicon = new ImageIcon(getImage("images/folder.png")); // transform it
		} catch (IOException e) {
		}
		JLabel icon = new JLabel(imageicon);
		icon.setAlignmentX(Component.CENTER_ALIGNMENT);
		JLabel desc = new JLabel("open file");
		desc.setForeground(Color.blue);
		desc.setAlignmentX(Component.CENTER_ALIGNMENT);
		paneImport.addActionListener(openFile);
		pane0.setLayout(new GridBagLayout());
		paneImport.add(icon);
		paneImport.add(desc);
		pane0.add(paneImport);

		return pane0;
	}

}
