package simulator.view;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

public class StatusBar extends JPanel implements EcoSysObserver {

	private static final long serialVersionUID = 1L;
	// Atributos para mostrar informacion
	private JLabel timeLabel;
	private JLabel animalsLabel;
	private JLabel dimensionsLabel;

	StatusBar(Controller ctrl) {
		initGUI();
		ctrl.addObserver(this);
	}

	private void initGUI() {
		this.setLayout(new FlowLayout(FlowLayout.LEFT));
		this.setBorder(BorderFactory.createBevelBorder(1));

		// Crear labels
		timeLabel = new JLabel("Time: 0.00");
		animalsLabel = new JLabel("Total Animals: 0");
		dimensionsLabel = new JLabel("Dimension: 0x0  0x0");

		// Añadir primer label
		this.add(timeLabel);

		// Separador vertical
		this.add(createVerticalSeparator());
		this.add(animalsLabel);

		this.add(createVerticalSeparator());
		this.add(dimensionsLabel);

	}

	private JSeparator createVerticalSeparator() {
		JSeparator s = new JSeparator(JSeparator.VERTICAL);
		s.setPreferredSize(new Dimension(10, 20));
		return s;
	}

	// Metodos para actualizar la informacion

	private void updateTime(double time) {
		timeLabel.setText(String.format("Time: %.3f", time));
	}

	private void updateAnimals(int count) {
		animalsLabel.setText("Animals: " + count);
	}

	private void updateDimensions(int width, int height, int cols, int rows) {
		dimensionsLabel.setText(String.format("Dimension: %dx%d  %dx%d ", width, height, cols, rows));
	}

	// Implementacion de ECOSYSOBSERVER

	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			updateTime(time);
			updateAnimals(animals.size());
			updateDimensions(map.getWidth(), map.getHeight(), map.getCols(), map.getRows());
		});
	}

	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			updateTime(time);
			updateAnimals(animals.size());
			updateDimensions(map.getWidth(), map.getHeight(), map.getCols(), map.getRows());
		});

	}

	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
		SwingUtilities.invokeLater(() -> {
			updateTime(time);
			updateAnimals(animals.size());
		});
	}

	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		SwingUtilities.invokeLater(() -> {
			updateTime(time);
			updateAnimals(animals.size());
		});
	}

	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
	}
}
