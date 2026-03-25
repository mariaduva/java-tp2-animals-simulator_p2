package simulator.view;

import java.awt.BorderLayout;

import java.awt.Color;


import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;

/*
public class InfoTable extends JPanel{
	
	private String title;
	private TableModel tableModel;
	
	InfoTable (String title, TableModel tableModel){
		this.title= title;
		this.tableModel=tableModel;
		initGUI();
	}
	
	private void initGUI() {
		//cambia el layout del panel a BorderLayout
		setLayout (new BorderLayout());
		
		//un borde con titulo al JPanel con el texto this.title
		setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),title));
		
		// un Jtable que use this.tableModel
		JTable table = new JTable(tableModel);
		JScrollPane scrollPane=new JScrollPane(table);
		add(scrollPane, BorderLayout.CENTER);
	}

}

*/

public class InfoTable extends JPanel {

	  private String title;  
	  private TableModel tableModel;
	  private JTable table;

	  InfoTable(String title, TableModel tableModel) {  
	    this.title = title;  
	    this.tableModel = tableModel;  
	    initGUI();  
	  }

	  private void initGUI() {  
		    setLayout(new BorderLayout());  
		    this.setBorder(BorderFactory.createTitledBorder(this.title));
		    
		    this.table = new JTable(this.tableModel);
		    JScrollPane scrollPane = new JScrollPane(this.table,
		        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
		        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		    
		    this.add(scrollPane, BorderLayout.CENTER);
		}
	}
