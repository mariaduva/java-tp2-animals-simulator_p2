package simulator.view;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.Diet;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

public class RegionsTableModel extends AbstractTableModel implements EcoSysObserver{
	
	private List<RegionData> regionDataList;
	private List<Diet> diets;
	private Controller ctrl;
	private static class RegionData{
		int row;
		int col;
		String regionDesc;
		MapInfo map;
		RegionData(int row, int col,RegionInfo r, MapInfo map){
			this.row=row;
			this.col=col;
			this.regionDesc= r.toString();
			this.map=map;
		}
	}
	
	RegionsTableModel(Controller ctrl){
		this.ctrl= ctrl;
		this.regionDataList=new ArrayList<>();
		this.diets=List.of(Diet.values());
		ctrl.addObserver(this);
	}
	
	@Override 
	public int getRowCount() {
		return regionDataList.size();
	}
	
	@Override 
	public int getColumnCount() {
		//columnas : row, col, type y una columna por cada dieta
		return 3 + diets.size();
	}
	
	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		RegionData rd= regionDataList.get(rowIndex);
		
		switch(columnIndex) {
		case 0:
			return  rd.row;
		case 1:
			return rd.col;
		case 2:
			return rd.regionDesc;
		default:
			int dietIndex= columnIndex-3;
			Diet diet= diets.get(dietIndex);
			return countAnimalsByDiet(rd,diet);
		}
	}
	
	@Override
	public String getColumnName(int column) {
		switch(column) {
		case 0:
			return "Row";
		case 1:
			return "Col";
		case 2:
			return "Desc.";
		default:
			int dietIndex= column - 3;
			return diets.get(dietIndex).toString();
		}
	}
	
	@Override
	public Class<?> getColumnClass(int columnIndex){
		
		return String.class;
	}
	
	private int countAnimalsByDiet(RegionData rd, Diet diet) {
		return 0;
	}
	
	private void updateData(MapInfo map) {
		regionDataList.clear();
		
		//iterar sobre todas las regiones usando el iterador de mapinfo
		for(MapInfo.RegionData rd:map) {
			regionDataList.add(new RegionData(
				rd.row(),
				rd.col(),
				rd.r(),
				map
			));
		}
		fireTableDataChanged();
	}
	
	@Override 
	public void onRegister(double time, MapInfo map, List<AnimalInfo>animals) {
		updateData(map);
	}
	
	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo>animals) {
		updateData(map);
	}
	
	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo>animals, AnimalInfo a) {
		updateData(map);
	}
	
	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
		updateData(map);
	}
	
	@Override
	public void onAdvance(double time,MapInfo map, List<AnimalInfo>animals, double dt) {
		updateData(map);
	}

}
