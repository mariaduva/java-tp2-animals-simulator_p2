package simulator.view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;



public class StatusBar extends JPanel implements EcoSysObserver {
	
	//Atributos para mostrar informacion
	private JLabel timeLabel;
	private JLabel animalsLabel;
	private JLabel dimensionsLabel;
	private JLabel regionsLabel;
	
	StatusBar(Controller ctrl){
		initGUI();
		//registrar this como observador 
		ctrl.addObserver(this);
	}
	
	private void initGUI() {
		this.setLayout(new FlowLayout(FlowLayout.LEFT));
		this.setBorder(BorderFactory.createBevelBorder(1));
		
		//Crear labels
		timeLabel = new JLabel("Time: 0.00");
		animalsLabel = new JLabel("Animals: 0");
		dimensionsLabel = new JLabel("Dimensions: 0x0");
		regionsLabel = new JLabel("Regions: 0x0");
		
		//Añadir primer label
		this.add(timeLabel);
		
		//Separador vertical
		this.add(createVerticalSeparator());
		this.add(animalsLabel);
		
		this.add(createVerticalSeparator());
		this.add(dimensionsLabel);
		
		this.add(createVerticalSeparator());
		this.add(regionsLabel);
	}
	
	private JSeparator createVerticalSeparator() {
		JSeparator s= new JSeparator (JSeparator.VERTICAL);
		s.setPreferredSize(new Dimension(10,20));
		return s;
	}
	
	//Metodos para actualizar la informacion
	
	private void updateTime (double time) {
		timeLabel.setText(String.format("Time: ", time));
	}
	
	private void updateAnimals (int count) {
		animalsLabel.setText("Animals: " + count);
	}
	
	private void updateDimensions(int width, int height) {
		dimensionsLabel.setText(String.format("Dimensions: ", width,height));
	}
	
	private void updateRegions(int cols, int rows) {
		regionsLabel.setText(String.format("Regions: ", cols,rows));
	}
	
	//Implementacion de ECOSYSOBSERVER
	
	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo>animals) {
		updateTime(time);
		updateAnimals(animals.size());
		updateDimensions(map.getWidth(),map.getHeight());
		updateRegions(map.getCols(),map.getRows());
	}
	
	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo>animals) {
		updateTime(time);
		updateAnimals(animals.size());
		updateDimensions(map.getWidth(),map.getHeight());
		updateRegions(map.getCols(),map.getRows());
		
	}
	
	@Override 
	public void onAnimalAdded(double time, MapInfo map,List<AnimalInfo>animals, AnimalInfo a) {
		updateTime(time);
		updateAnimals(animals.size());
	}
	
	@Override
	public void onRegionSet(int row, int col, MapInfo mao, RegionInfo r) {
		
	}

	@Override 
	public void onAdvance(double time, MapInfo map, List <AnimalInfo>animals, double dt) {
		updateTime(time);
		updateAnimals(animals.size());
	}
}
