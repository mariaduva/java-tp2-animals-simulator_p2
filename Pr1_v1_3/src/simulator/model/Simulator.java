package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.json.JSONObject;

import simulator.factories.Factory;

public class Simulator implements JSONable, Observable<EcoSysObserver> {

	private Factory<Animal> animalsFactory;
	private Factory<Region> regionsFactory;
	private RegionManager rgnManager;
	private List<Animal> listAnimals;
	private double time;
	
	private List<EcoSysObserver> observers = new ArrayList<>();

	public Simulator(int cols, int rows, int width, int height, Factory<Animal> animalsFactory,
			Factory<Region> regionsFactory) {
		
		if(cols <=0 || rows <=0 || width <=0 || height <=0)
			throw new IllegalArgumentException("Dimensiones deben ser positivas");
		
		if(animalsFactory ==null)
			throw new IllegalArgumentException("La factoria de animales no puede ser nula");
		
		if(regionsFactory ==null) 
			throw new IllegalArgumentException("La factoria de regiones no puede ser nula");
		
		
		this.animalsFactory = animalsFactory;
		this.regionsFactory = regionsFactory;

		this.time = 0.0;

		this.listAnimals = new ArrayList<>();

		this.rgnManager = new RegionManager(cols, rows, width, height);
	}

	private void setRegion(int row, int col, Region r) {
		this.rgnManager.setRegion(row, col, r);
	}

	public void setRegion(int row, int col, JSONObject rJson) {
		Region r = regionsFactory.createInstance(rJson);
		setRegion(row, col, r);
		
		notifyOnRegionSet(row, col, r);
	}

	private void notifyOnRegionSet(int row, int col, Region r) {
		List<AnimalInfo> animals = new ArrayList<>(this.listAnimals);
	    for (EcoSysObserver o : observers)
	        o.onRegionSet(row, col, rgnManager, r);
	}

	private void addAnimal(Animal a) {
		this.listAnimals.add(a);
		this.rgnManager.registerAnimal(a);
	}

	public void addAnimal(JSONObject aJson) {
		Animal newAnimal = animalsFactory.createInstance(aJson);
		addAnimal(newAnimal);
		
		notifyOnAddedAnimal(newAnimal);
	}

	private void notifyOnAddedAnimal(Animal newAnimal) {
		List<AnimalInfo> animals = new ArrayList<>(this.listAnimals);
	    for (EcoSysObserver o : observers)
	        o.onAnimalAdded(this.time, this.rgnManager, animals, newAnimal);
		
	}

	public MapInfo getMapInfo() {
		return this.rgnManager;
	}

	public List<? extends AnimalInfo> getAnimals() {
		return Collections.unmodifiableList(this.listAnimals);
	}

	public double getTime() {
		return this.time;
	}

	public void advance(double dt) {
		this.time += dt;

		Iterator<Animal> it = this.listAnimals.iterator();
		while (it.hasNext()) {
			Animal a = it.next();
			if (a.getState() == State.DEAD) {
				this.rgnManager.unregisterAnimal(a);
				it.remove();
			}
		}

		for (Animal a : this.listAnimals) {
			a.update(dt);
			this.rgnManager.updateAnimalRegion(a);
		}

		this.rgnManager.updateAllRegions(dt);

		// Creamos una lista temporal donde vamos añadiendo los bebes y solo al final
		// los añadimos para no modificar la lista og
		List<Animal> babies = new ArrayList<>();
		for (Animal animal : this.listAnimals) {
			if (animal.isPregnant())
				babies.add(animal.deliverBaby());
		}

		for (Animal baby : babies) {
			addAnimal(baby);
		}
		
		notifyOnAdvance(dt);
	}

	private void notifyOnAdvance(double dt) {
		List<AnimalInfo> animals = new ArrayList<>(this.listAnimals);
	    for (EcoSysObserver o : observers)
	        o.onAdvance(this.time, this.rgnManager, animals, dt);
	}

	public JSONObject asJSON() {
		JSONObject js = new JSONObject();

		js.put("time", this.time);
		js.put("state", this.rgnManager.asJSON());

		return js;
	}
	
	public void reset(int cols, int rows, int width, int height) {
		this.listAnimals.clear();
		this.rgnManager = new RegionManager(cols, rows, width, height);
		this.time = 0.0;
		
		notifyOnReset();
	}

	private void notifyOnReset() {
		List<AnimalInfo> animals = new ArrayList<>(this.listAnimals);
	    for (EcoSysObserver o : observers)
	        o.onReset(this.time, this.rgnManager, animals);
	}

	@Override
	public void addObserver(EcoSysObserver o) {
		if (!observers.contains(o))
	        observers.add(o);
	    
	    o.onRegister(this.time, this.rgnManager, new ArrayList<>(this.listAnimals));
		
	}

	@Override
	public void removeObserver(EcoSysObserver o) {
		observers.remove(o);
	}

}