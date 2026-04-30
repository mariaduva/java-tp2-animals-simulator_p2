package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.control.Controller;
import simulator.launcher.Main;

class ControlPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private Controller ctrl;  
	private ChangeRegionsDialog changeRegionsDialog;

	private JToolBar toolaBar;  
	private JFileChooser fc;  
	// Eliminada la variable stopped
	private JButton quitButton;
	private JButton loadDataButton;
	private JButton newVisorButton;
	private JButton regionsTableButton;
	private JButton runButton;
	private JButton stopButton;
	private JSpinner spinner;
	private JSpinner spinnerDelay;
	private JTextField timeField;
	  
	private volatile Thread th;
	  
	private List<JButton> buttons = new ArrayList<>();

	ControlPanel(Controller ctrl) {  
		this.ctrl = ctrl;  
		initGUI();  
	}

	private void initGUI() {  
		setLayout(new BorderLayout());  
		toolaBar = new JToolBar();  
		add(toolaBar, BorderLayout.PAGE_START);
	    
		this.buttons = new ArrayList<JButton>(); 
		this.changeRegionsDialog = new ChangeRegionsDialog(ctrl);
	    
		this.fc = new JFileChooser();
		this.fc.setCurrentDirectory(new File(System.getProperty("user.dir") + "/resources/examples"));
	    
		//Open Button
		this.loadDataButton = new JButton();  
		this.loadDataButton.setToolTipText("Load an input file into the simulator");  
		this.loadDataButton.setIcon(new ImageIcon("resources/icons/open.png"));  
		this.loadDataButton.addActionListener((e) -> {
			int result = this.fc.showOpenDialog(ViewUtils.getWindow(this));
			if (result == JFileChooser.APPROVE_OPTION) {
				try {
					File file = this.fc.getSelectedFile();
					JSONObject conf = new JSONObject(new JSONTokener(new FileInputStream(file)));
					this.ctrl.loadData(conf);
				} catch (Exception ex) {
					ViewUtils.showErrorMsg(ex.getMessage());
				}
			}
		}); 
		this.toolaBar.add(loadDataButton);
		this.toolaBar.addSeparator();  
	    
		//Visor Button
		this.newVisorButton = new JButton();  
		this.newVisorButton.setToolTipText("Map Viewer");  
		this.newVisorButton.setIcon(new ImageIcon("resources/icons/viewer.png"));  
		this.newVisorButton.addActionListener((e) -> new MapWindow(ViewUtils.getWindow(this), ctrl));  
		this.toolaBar.add(newVisorButton);
	    
		//Regions Button
		this.regionsTableButton = new JButton();  
		this.regionsTableButton.setToolTipText("Change Regions");  
		this.regionsTableButton.setIcon(new ImageIcon("resources/icons/regions.png"));  
		this.regionsTableButton.addActionListener((e) -> this.changeRegionsDialog.open(ViewUtils.getWindow(this)));  
		this.toolaBar.add(regionsTableButton);
		this.toolaBar.addSeparator();  
	    
		//Run Button
		this.runButton = new JButton();  
		this.runButton.setToolTipText("Run the simulator");  
		this.runButton.setIcon(new ImageIcon("resources/icons/run.png"));  
		this.runButton.addActionListener((e) -> {
			try {
				enableButtons(false);
				double dt = Double.parseDouble(timeField.getText());
				int steps = (int) spinner.getValue();
				int dl = (int) spinnerDelay.getValue();
				runSim(steps, dt, dl);
			} catch (Exception ex) {
				ViewUtils.showErrorMsg(ex.getMessage());
				enableButtons(true);
			}
		});
		this.toolaBar.add(runButton);
	    
		//Stop Button
		this.stopButton = new JButton();  
		this.stopButton.setToolTipText("Stop the simulator");  
		this.stopButton.setIcon(new ImageIcon("resources/icons/stop.png"));  
		this.stopButton.addActionListener((e) -> {
			if (this.th != null) {
				this.th.interrupt();
			}
		});  
		this.toolaBar.add(stopButton);
	    
		//Spinner
		JLabel stepsLb = new JLabel("Steps:");
		this.toolaBar.add(stepsLb);
		this.spinner = new JSpinner(new SpinnerNumberModel(10000, 1, 100000, 100));
		this.spinner.setPreferredSize(new Dimension(100, 50));
		this.spinner.setMaximumSize(new Dimension(100, 50));
		this.spinner.setToolTipText("Simulation steps to run: 1-100000");  
		this.toolaBar.add(spinner);
	    
		//Time Field
		JLabel timeLb = new JLabel("Delta-Time:");
		this.toolaBar.add(timeLb);
		this.timeField = new JTextField(Main.deltaTime.toString());
		this.timeField.setPreferredSize(new Dimension(100, 50));
		this.timeField.setMaximumSize(new Dimension(100, 50));
		this.timeField.setToolTipText("Real time (seconds) correspondin to a step");  
		this.toolaBar.add(timeField);
		this.toolaBar.addSeparator();
		
		//Delay
		JLabel delayLb = new JLabel("Delay:");
		this.toolaBar.add(delayLb);
		this.spinnerDelay = new JSpinner(new SpinnerNumberModel(10, 0, 1000, 1));
		this.spinnerDelay.setPreferredSize(new Dimension(100, 50));
		this.spinnerDelay.setMaximumSize(new Dimension(100, 50));
		this.spinnerDelay.setToolTipText("Simulation delay to run: 0-1000");  
		this.toolaBar.add(spinnerDelay);
		this.toolaBar.addSeparator();  
	    
		// Quit Button  
		this.toolaBar.add(Box.createGlue());
		this.toolaBar.addSeparator();  
		this.quitButton = new JButton();  
		this.quitButton.setToolTipText("Quit");  
		this.quitButton.setIcon(new ImageIcon("resources/icons/exit.png"));  
		this.quitButton.addActionListener((e) -> ViewUtils.quit(this));  
		this.toolaBar.add(quitButton);

		this.buttons.add(loadDataButton);
		this.buttons.add(newVisorButton);
		this.buttons.add(regionsTableButton);
		this.buttons.add(runButton);
		this.buttons.add(quitButton);
		
		this.stopButton.setEnabled(false);
	}   
	  
	private void runSim(int n, double dt, int dl) {  		  
		this.th = new Thread(() -> {
			int steps = n;
			try {
				while (steps > 0 && !Thread.currentThread().isInterrupted()) {
					ctrl.advance(dt);
					Thread.sleep(dl);
					steps--;
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} catch (Exception e) {
				SwingUtilities.invokeLater(() -> ViewUtils.showErrorMsg(e.getMessage()));
			} finally {
				SwingUtilities.invokeLater(() -> {
					enableButtons(true);
					th = null;
				});
			}
		});
		
		this.th.start();
	}

	private void enableButtons(boolean enable) {
		for (JButton b : buttons)
			b.setEnabled(enable);
		stopButton.setEnabled(!enable); // stop es siempre al revés
	}
}