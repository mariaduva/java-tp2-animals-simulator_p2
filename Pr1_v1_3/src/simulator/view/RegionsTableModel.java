package simulator.view;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.Diet;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

public class RegionsTableModel extends AbstractTableModel implements EcoSysObserver {

	private static final long serialVersionUID = 1L;
	private List<RegionData> regionDataList;
	private List<Diet> diets;

	// Estructura interna para representar una fila de la tabla
	private static class RegionData {
		final int row;
		final int col;
		final String regionDesc;
		final List<Integer> diets;

		RegionData(int row, int col, RegionInfo r) {
			this.row = row;
			this.col = col;
			this.regionDesc = r.toString();
		
			this.diets= new ArrayList<>();
			for(int i = 0; i<Diet.values().length;i++) {
				this.diets.add(0);
			}
			
			
			for(AnimalInfo a: r.getAnimalsInfo()) {
				int dietIndex=a.getDiet().ordinal();
				int currentCount=this.diets.get(dietIndex);
				this.diets.set(dietIndex, currentCount+1);
			
			}
		}
	}

	public RegionsTableModel(Controller ctrl) {
		// extraemos todas las dietas posibles dinamicamente del enum
		this.regionDataList = new ArrayList<>();
		this.diets = List.of(Diet.values());

		ctrl.addObserver(this);
	}

	@Override
	public int getRowCount() {
		return regionDataList.size();
	}

	@Override
	public int getColumnCount() {
		// columnas : row, col, type y una columna por cada dieta
		return 3 + diets.size();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		RegionData rd = regionDataList.get(rowIndex);

		switch (columnIndex) {
		case 0:
			return rd.row;
		case 1:
			return rd.col;
		case 2:
			return rd.regionDesc;
		default:

			Diet diet = diets.get(columnIndex - 3);
			return rd.diets.get(diet.ordinal());
		}
	}

	@Override
	public String getColumnName(int column) {
		switch (column) {
		case 0:
			return "Row";
		case 1:
			return "Col";
		case 2:
			return "Desc.";
		default:
			// el nombre de la columna será el nombre de la dieta
			return diets.get(column - 3).toString();
		}
	}

	@Override
	public Class<?> getColumnClass(int columnIndex) {
		// las primeras 3 son descriptivas, el resto son contadores numericos
		if (columnIndex == 2)
			return String.class;
		return Integer.class;
	}


	private void updateData(MapInfo map) {
		regionDataList.clear();

		// iterar sobre el MapInfo usando su propio iterador (que devuelve
		// MapInfo.RegionData)
		for (MapInfo.RegionData rd : map) {
			regionDataList.add(new RegionData(rd.row(), rd.col(), rd.r()

			));

		}
		// notificamos a la JTable que los datos han cambiado para que se refresque
		fireTableDataChanged();
	}

	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			updateData(map);
		});
	}

	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		SwingUtilities.invokeLater(() -> {
			updateData(map);
		});
	}

	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
		SwingUtilities.invokeLater(() -> {
			updateData(map);
		});
	}

	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
		SwingUtilities.invokeLater(() -> {
			updateData(map);
		});
	}

	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		SwingUtilities.invokeLater(() -> {
			updateData(map);
		});
	}

}
