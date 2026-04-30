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

    private List<String> species = new ArrayList<>();
    private List<int[]> data = new ArrayList<>();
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
        if (col == 0) return species.get(row);
        return data.get(row)[col - 1];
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
            species.clear();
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

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
    }

    private void updateData(List<AnimalInfo> animals) {
        Map<String, int[]> temp = new HashMap<>();

        for (AnimalInfo a : animals) {
            String code = a.getGeneticCode();
            if (!temp.containsKey(code))
                temp.put(code, new int[State.values().length]);
            temp.get(code)[a.getState().ordinal()]++;
        }

        data.clear();
        species.clear();
        for (Map.Entry<String, int[]> entry : temp.entrySet()) {
            species.add(entry.getKey());
            data.add(entry.getValue());
        }
    }
}