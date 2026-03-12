package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Region implements Entity, FoodSupplier, RegionInfo {

	protected List<Animal> animalsRegion = new ArrayList<Animal>();

	public Region() {
		this.animalsRegion = new ArrayList<>();
	}

	final void addAnimal(Animal a) {
		animalsRegion.add(a);
	}

	final void removeAnimal(Animal a) {
		animalsRegion.remove(a);
	}

	final List<Animal> getAnimals() {
		return Collections.unmodifiableList(animalsRegion);
	}
	
	@Override
	
	public List<AnimalInfo> getAnimalsInfo(){
		//una nueva ArrayList
		
		return new ArrayList<>(animalsRegion);
	}

	public JSONObject asJSON() {
		JSONArray ja = new JSONArray();
		JSONObject js = new JSONObject();

		for (Animal a : animalsRegion) {
			ja.put(a.asJSON());
		}

		js.put("animals", ja);

		return js;
	}

}
