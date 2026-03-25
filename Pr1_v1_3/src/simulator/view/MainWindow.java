package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

import simulator.control.Controller;

public class MainWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	
	private Controller ctrl;

	  public MainWindow(Controller ctrl) {  
	    super("[ECOSYSTEM SIMULATOR]");  
	    this.ctrl = ctrl;  
	    initGUI();  
	  }

	  private void initGUI() {  
		  
		  
	    JPanel mainPanel = new JPanel(new BorderLayout());  
	    setContentPane(mainPanel);

	    ControlPanel controlPanel = new ControlPanel(ctrl);
	    mainPanel.add(controlPanel, BorderLayout.PAGE_START);

	    //Definición del panel de tablas (usa un BoxLayout vertical)

	    StatusBar statusBar= new StatusBar(ctrl);
	    mainPanel.add(statusBar,BorderLayout.PAGE_END);
	    
	   

	     
	   
	    // Definición del panel de tablas (usa un BoxLayout vertical)  


	    JPanel contentPanel = new JPanel();  
	    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));  
	    mainPanel.add(contentPanel, BorderLayout.CENTER);
	   
	     
	    // Tabla de especies y añadirla a contentPanel
	    InfoTable speciesTable = new InfoTable("Species", new SpeciesTableModel(this.ctrl));
	    speciesTable.setPreferredSize(new Dimension(500, 250));
	    contentPanel.add(speciesTable);
	   
	    // Tabla de regiones y añadirla a contentPanel
	    InfoTable regionsTable= new InfoTable("Regions", new RegionsTableModel(ctrl));
	    regionsTable.setPreferredSize(new Dimension(500,250));   
	    contentPanel.add(regionsTable);

	
	    addWindowListener(new WindowAdapter() {

	        @Override
	        public void windowClosing(WindowEvent e) {
	            ViewUtils.quit(MainWindow.this);
	        }
	    });

	    
	    setMinimumSize(new Dimension(600, 600));
	    setLocationRelativeTo(null);
	    
	    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);  
	    pack();  
	    setVisible(true);  
	   }  
	}
