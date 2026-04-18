package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.control.Controller;
import simulator.launcher.Main;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

class ChangeRegionsDialog extends JDialog implements EcoSysObserver {

    final static String HLP_TEXT = "<html>Select a region type, the rows/cols range, and provide values for the parameters in the <b>Value column</b> (default values are used for parameters with no value).</html>";
    private static final long serialVersionUID = 1L;

    private DefaultComboBoxModel<String> regionsModel;
    private DefaultComboBoxModel<String> fromRowModel;
    private DefaultComboBoxModel<String> toRowModel;
    private DefaultComboBoxModel<String> fromColModel;
    private DefaultComboBoxModel<String> toColModel;

    private DefaultTableModel dataTableModel;
    private Controller ctrl;
    private List<JSONObject> regionsInfo;

    private String[] headers = { "Key", "Value", "Description" };

    private JLabel helpText;
    private JComboBox<String> regionsCombo;

    ChangeRegionsDialog(Controller ctrl) {
        super((Frame) null, true);
        this.ctrl = ctrl;
        initGUI();
        this.ctrl.addObserver(this);
    }

    private void initGUI() {
        setTitle("Change Regions");
        setLayout(new BorderLayout());

        // Panel de texto de ayuda - NORTE
        JPanel helpTextPanel = new JPanel(new BorderLayout());
        this.helpText = new JLabel(HLP_TEXT);
        this.helpText.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        helpTextPanel.add(this.helpText);
        add(helpTextPanel, BorderLayout.NORTH);

        // Tabla - CENTRO (se expande)
        this.dataTableModel = new DefaultTableModel() {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };
        
        this.dataTableModel.setColumnIdentifiers(this.headers);
        JTable table = new JTable(dataTableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(100); 
        table.getColumnModel().getColumn(1).setPreferredWidth(100); 
        table.getColumnModel().getColumn(2).setPreferredWidth(380);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scroll, BorderLayout.CENTER);

        // Panel inferior - SUR
        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));

        // Panel de comboboxes
        JPanel spinnersPanel = new JPanel();
        this.regionsModel = new DefaultComboBoxModel<>();
        this.regionsInfo = Main.regionsFactory.getInfo();
        for (JSONObject info : regionsInfo)
            regionsModel.addElement(info.getString("type"));

        this.regionsCombo = new JComboBox<>(regionsModel);
        this.regionsCombo.addActionListener(e -> updateTable(regionsCombo.getSelectedIndex()));
        spinnersPanel.add(new JLabel("Region type:"));
        spinnersPanel.add(regionsCombo);

        fromRowModel = new DefaultComboBoxModel<>();
        toRowModel = new DefaultComboBoxModel<>();
        fromColModel = new DefaultComboBoxModel<>();
        toColModel = new DefaultComboBoxModel<>();

        spinnersPanel.add(new JLabel("Row from/to:"));
        spinnersPanel.add(new JComboBox<>(fromRowModel));
        spinnersPanel.add(new JComboBox<>(toRowModel));
        spinnersPanel.add(new JLabel("Column from/to:"));
        spinnersPanel.add(new JComboBox<>(fromColModel));
        spinnersPanel.add(new JComboBox<>(toColModel));
        southPanel.add(spinnersPanel);

        // Panel de botones
        JPanel buttonsPanel = new JPanel();
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> setVisible(false));
        okButton.addActionListener(e -> onOK());
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(okButton);
        southPanel.add(buttonsPanel);

        add(southPanel, BorderLayout.SOUTH);

        updateTable(0);

        setPreferredSize(new Dimension(700, 400));
        pack();
        setResizable(false);
        setVisible(false);
    }
    
    
    private void onOK() {
        try {
            JSONObject regionData = new JSONObject();
            for (int i = 0; i < dataTableModel.getRowCount(); i++) {
                String key   = (String) dataTableModel.getValueAt(i, 0);
                String value = (String) dataTableModel.getValueAt(i, 1);
                if (value != null && !value.isEmpty())
                    regionData.put(key, value);
            }

            int idx        = regionsCombo.getSelectedIndex();
            String regType = regionsInfo.get(idx).getString("type");

            int rowFrom = Integer.parseInt((String) fromRowModel.getSelectedItem());
            int rowTo   = Integer.parseInt((String) toRowModel.getSelectedItem());
            int colFrom = Integer.parseInt((String) fromColModel.getSelectedItem());
            int colTo   = Integer.parseInt((String) toColModel.getSelectedItem());

            JSONObject spec = new JSONObject();
            spec.put("type", regType);
            spec.put("data", regionData);

            JSONObject region = new JSONObject();
            region.put("row",  new JSONArray(new int[]{rowFrom, rowTo}));
            region.put("col",  new JSONArray(new int[]{colFrom, colTo}));
            region.put("spec", spec);

            JSONObject json = new JSONObject();
            json.put("regions", new JSONArray().put(region));

            ctrl.setRegions(json);
            setVisible(false);
        } catch (Exception ex) {
            ViewUtils.showErrorMsg(ex.getMessage());
        }
    }

    private void updateTable(int idx) {
        dataTableModel.setRowCount(0);
        if (idx < 0 || idx >= regionsInfo.size()) return;

        JSONObject info = regionsInfo.get(idx);
        JSONObject data = info.getJSONObject("data");

        for (String key : data.keySet())
            dataTableModel.addRow(new Object[]{key, "", data.getString(key)});
    }

    private void updateCoords(MapInfo map) {
        fromRowModel.removeAllElements();
        toRowModel.removeAllElements();
        fromColModel.removeAllElements();
        toColModel.removeAllElements();

        for (int i = 0; i < map.getRows(); i++) {
            fromRowModel.addElement(String.valueOf(i));
            toRowModel.addElement(String.valueOf(i));
        }
        for (int j = 0; j < map.getCols(); j++) {
            fromColModel.addElement(String.valueOf(j));
            toColModel.addElement(String.valueOf(j));
        }
    }

    public void open(Frame parent) {
        setLocation(
            parent.getLocation().x + parent.getWidth() / 2 - getWidth() / 2,
            parent.getLocation().y + parent.getHeight() / 2 - getHeight() / 2);
        pack();
        setVisible(true);
    }

    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        updateCoords(map);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        updateCoords(map);
    }

    @Override
    public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {}

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {}

    @Override
    public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {}
}