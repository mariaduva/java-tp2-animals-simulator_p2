package simulator.control;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.Simulator;
import simulator.view.SimpleObjectViewer;
import simulator.view.SimpleObjectViewer.ObjInfo;

public class Controller {

	private Simulator sim;

	public Controller(Simulator sim) {
		if (sim == null)
			throw new IllegalArgumentException("simulador no puede ser nulo");
		this.sim = sim;
	}

	/*public void loadData(JSONObject data) {
		if (data.has("regions")) {

			JSONArray regionsArray = data.getJSONArray("regions");

			// Recorrer cada especificacion de region
			for (int i = 0; i < regionsArray.length(); i++) {
				JSONObject regionData = regionsArray.getJSONObject(i);

				// Extraer rango de filas [rf,rt]
				JSONArray rowRange = regionData.getJSONArray("row");
				int rf = rowRange.getInt(0);
				int rt = rowRange.getInt(1);

				// Extraer rango de columnas [cf,ct]
				JSONArray colRange = regionData.getJSONArray("col");
				int cf = colRange.getInt(0);
				int ct = colRange.getInt(1);

				// Extraer especificacion de la region
				JSONObject spec = regionData.getJSONObject("spec");

				// Bucle anidado para cubrir todo el rango
				for (int r = rf; r <= rt; r++) {
					for (int c = cf; c <= ct; c++) {
						this.sim.setRegion(r, c, spec);
					}
				}
			}
		}

		JSONArray animalsArray = data.getJSONArray("animals");

		for (int i = 0; i < animalsArray.length(); i++) {
			JSONObject animalData = animalsArray.getJSONObject(i);

			// Numero de animales a crear
			int cantidad = animalData.getInt("amount");

			// Especificacion del animal
			JSONObject spec = animalData.getJSONObject("spec");

			// Añadir N animales del mismo tipo
			for (int j = 0; j < cantidad; j++) {
				this.sim.addAnimal(spec);
			}
		}

	}*/
	
	public void loadData (JSONObject data) {
		//Reseteo el simulador con las dimensiones del JSON
		
		int width=data.getInt("width");
		int height = data.getInt("height");
		int cols = data.getInt("cols");
		int rows =data.getInt("rows");
		
		reset (cols, rows,width, height);
		
		//cargar regiones 
		if(data.has("regions")) {
			setRegions(data);
		}
		
		//cargar animales 
		
		JSONArray animalsArray = data.getJSONArray("animals");
		
		for(int i=0; i <animalsArray.length(); i++) {
			JSONObject animalData= animalsArray.getJSONObject(i);
			
			int cantidad =animalData.getInt("amount");
			JSONObject spec=animalData.getJSONObject("spec");
			
			for(int j=0; j<cantidad; j++) {
				this.sim.addAnimal(spec);
			}
		}
	}
	
	

	public void run(double t, double dt, boolean sv, OutputStream out) {

		PrintStream p = new PrintStream(out);
		JSONObject initState = this.sim.asJSON();

		// Crea visor si sv== true
		SimpleObjectViewer view = null;

		if (sv) {
			MapInfo map = this.sim.getMapInfo();
			view = new SimpleObjectViewer("[ECOSYSTEM]", map.getWidth(), map.getHeight(), map.getCols(), map.getRows());
			view.update(toAnimalsInfo(this.sim.getAnimals()), this.sim.getTime(), dt);
		}

		while (this.sim.getTime() < t) {
			this.sim.advance(dt);

			if (sv) {
				view.update(toAnimalsInfo(this.sim.getAnimals()), this.sim.getTime(), dt);
			}
		}
		JSONObject finalState = this.sim.asJSON();

		JSONObject result = new JSONObject();
		result.put("in", initState);
		result.put("out", finalState);

		p.println(result.toString(2));

		if (sv && view != null) {
			view.close();
		}
	}

	private List<ObjInfo> toAnimalsInfo(List<? extends AnimalInfo> animals) {
		List<ObjInfo> ol = new ArrayList<>(animals.size());
		for (AnimalInfo a : animals)
			ol.add(new ObjInfo(a.getGeneticCode(), (int) a.getPosition().getX(), (int) a.getPosition().getY(),
					(int) Math.round(a.getAge()) + 2));
		return ol;
	}
	
	public void reset(int cols, int rows, int width, int height) {
		this.sim.reset(cols, rows, width, height);
	}
	
	public void advance(double dt){
		sim.advance(dt);
	}
	
	public void addObserver(EcoSysObserver o) {
		sim.addObserver(o);
	}
	
	public void removeObserver(EcoSysObserver o) {
		sim.removeObserver(o);
	}
	
	public void setRegions(JSONObject rs) {
		if(rs.has("regions")) {
			JSONArray regionsArray = rs.getJSONArray("regions");
			
			for(int i=0; i< regionsArray.length(); i++) {
				JSONObject regionData= regionsArray.getJSONObject(i);
				
				JSONArray rowRange= regionData.getJSONArray("row");
				int rf= rowRange.getInt(0);
				int rt= rowRange.getInt(1);
				
				JSONArray colRange= regionData.getJSONArray("col");
				int cf= colRange.getInt(0);
				int ct=colRange.getInt(1);
				
				JSONObject spec= regionData.getJSONObject("spec");
				
				for (int r= rf; r<= rt; r++) {
					for(int c=cf; c<=ct; c++) {
						this.sim.setRegion(r, c, spec);
					}
				}
			}
		}
		
	}

}
