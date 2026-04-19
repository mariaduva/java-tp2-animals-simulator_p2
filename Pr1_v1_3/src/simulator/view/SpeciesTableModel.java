package simulator.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;
import simulator.model.State;

class SpeciesTableModel extends AbstractTableModel implements EcoSysObserver {

	private static final long serialVersionUID = 1L;

	private List<Object[]> data = new ArrayList<>();
	private String[] colNames;

	SpeciesTableModel(Controller ctrl) {
		State[] states = State.values();
		colNames = new String[states.length + 1];
		colNames[0] = "Species";
		for (int i = 0; i < states.length; i++)
			colNames[i + 1] = states[i].toString();
		ctrl.addObserver(this);
	}

	@Override
	public int getRowCount() {
		return data.size();
	}

	@Override
	public int getColumnCount() {
		return colNames.length;
	}

	@Override
	public String getColumnName(int col) {
		return colNames[col];
	}

	@Override
	public Object getValueAt(int row, int col) {
		return data.get(row)[col];
	}

	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		SwingUtilities.invokeLater(() -> {
			updateData(animals);
			fireTableDataChanged();
		});
	}

	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			updateData(animals);
			fireTableDataChanged();
		});
	}

	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			data.clear();
			fireTableDataChanged();
		});
	}

	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
		SwingUtilities.invokeLater(() -> {
			updateData(animals);
			fireTableDataChanged();
		});
	}

	// No hace falta implentar, solo gestionamos los animales
	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
	}

	private void updateData(List<AnimalInfo> animals) {
		Map<String, Object[]> temp = new HashMap<>();

		// metodo ordinal
		for (AnimalInfo a : animals) {
			String code = a.getGeneticCode();

			if (!temp.containsKey(code)) {
				Object[] row = new Object[State.values().length + 1];
				row[0] = code;
				for (int i = 1; i < row.length; i++)
					row[i] = 0;
				temp.put(code, row);
			}

			Object[] row = temp.get(code);
			int col = a.getState().ordinal() + 1;
			row[col] = (int) row[col] + 1;
		}

		data.clear();
		data.addAll(temp.values());
	}

}
