package simulator.model;

import java.util.List;
import java.util.function.Predicate;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.json.JSONArray;
import org.json.JSONObject;

public class RegionManager implements AnimalMapView {

	private int cols;
	private int rows;
	private int width;
	private int height;
	private int regionWidth;
	private int regionHeight;

	private Region[][] regions;
	private Map<Animal, Region> animalRegion;

	public RegionManager(int cols, int rows, int width, int height) {
		if (cols <= 0 || rows <= 0 || width <= 0 || height <= 0) {
			throw new IllegalArgumentException("Dimensiones deben ser positvas");
		}

		this.cols = cols;
		this.rows = rows;
		this.width = width;
		this.height = height;

		this.regionWidth = width / cols;
		this.regionHeight = height / rows;

		this.regions = new Region[rows][cols];
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				this.regions[i][j] = new DefaultRegion();
			}
		}

		this.animalRegion = new HashMap<>();
	}

	@Override
	public Iterator<MapInfo.RegionData> iterator() {
		return new RegionIterator();
	}

	// Clase interna para el iterator
	private class RegionIterator implements Iterator<MapInfo.RegionData> {
		private int currentRow = 0;
		private int currentCol = 0;

		@Override
		public boolean hasNext() {
			return currentRow < rows;
		}

		@Override
		public MapInfo.RegionData next() {
			if (!hasNext()) {
				throw new NoSuchElementException("No hay mas regiones");
			}

			// Obtener la region actual
			Region region = regions[currentRow][currentCol];

			// Crear el RegionData con la pos y la region
			MapInfo.RegionData data = new MapInfo.RegionData(currentRow, currentCol, region);

			// Avanzar al siguiente elemento
			currentCol++;
			if (currentCol >= cols) {
				currentCol = 0;
				currentRow++;
			}
			return data;
		}
	}

	public void setRegion(int row, int col, Region r) {
		Region old = this.regions[row][col];
		this.regions[row][col] = r;

		List<Animal> animalsToTransfer = new ArrayList<>(old.getAnimals());
		for (Animal a : animalsToTransfer) {
			old.removeAnimal(a);
			r.addAnimal(a);
			this.animalRegion.put(a, r);
		}
	}

	public void registerAnimal(Animal a) {
		a.init(this);

		int row = Math.min((int) (a.getPosition().getY() / regionHeight), rows - 1);
		int col = Math.min((int) (a.getPosition().getX() / regionWidth), cols - 1);

		Region r = this.regions[row][col];
		r.addAnimal(a);
		this.animalRegion.put(a, r);
	}

	public void unregisterAnimal(Animal a) {
		Region r = this.animalRegion.get(a);

		if (r != null) {
			r.removeAnimal(a);
			this.animalRegion.remove(a);
		}
	}

	public void updateAnimalRegion(Animal a) {
		if (a.getState() == State.DEAD)
			return;

		Region regionActual = this.animalRegion.get(a);

		int row = Math.min((int) (a.getPosition().getY() / this.regionHeight), this.rows - 1);
		int col = Math.min((int) (a.getPosition().getX() / this.regionWidth), this.cols - 1);

		Region regionNuevo = this.regions[row][col];

		if (regionActual != regionNuevo) {
			regionActual.removeAnimal(a);
			regionNuevo.addAnimal(a);
			this.animalRegion.put(a, regionNuevo);
		}
	}

	@Override
	public double getFood(AnimalInfo a, double dt) {
		Region r = this.animalRegion.get(a);
		return r.getFood(a, dt);
	}

	public void updateAllRegions(double dt) {
		for (int i = 0; i < this.rows; i++) {
			for (int j = 0; j < this.cols; j++) {
				this.regions[i][j].update(dt);
			}
		}
	}

	// devuelve los animales dentro del campo visual de a que cumplen el filtro,
	// buscando solo en las regiones dentro del rango de visión.
	@Override
	public List<Animal> getAnimalsInRange(Animal a, Predicate<Animal> filter) {
		List<Animal> result = new ArrayList<>();
		double range = a.getSightRange();

		// max y min para no salirnos del mapa
		// restamos de la coordenada el rango y luego la dividimos por la altura para
		// sacar el circulo de visión
		int minRow = Math.max(0, (int) ((a.getPosition().getY() - range) / this.regionHeight));
		int maxRow = Math.min(rows - 1, (int) ((a.getPosition().getY() + range) / this.regionHeight));
		int minCol = Math.max(0, (int) ((a.getPosition().getX() - range) / this.regionWidth));
		int maxCol = Math.min(cols - 1, (int) ((a.getPosition().getX() + range) / this.regionWidth));

		for (int i = minRow; i <= maxRow; i++) {
			for (int j = minCol; j <= maxCol; j++) {
				for (Animal other : this.regions[i][j].getAnimals()) {
					if (other != a && a.getPosition().distanceTo(other.getPosition()) <= range && filter.test(other)) {
						result.add(other);
					}
				}
			}
		}
		return result;
	}

	@Override
	public JSONObject asJSON() {
		JSONObject o = new JSONObject();
		JSONArray array = new JSONArray();

		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				JSONObject regionObj = new JSONObject();
				regionObj.put("row", i);
				regionObj.put("col", j);
				regionObj.put("data", this.regions[i][j].asJSON());
				array.put(regionObj);
			}
		}
		o.put("regions", array);
		return o;
	}

	@Override
	public int getCols() {
		return this.cols;
	}

	@Override
	public int getRows() {
		return this.rows;
	}

	@Override
	public int getWidth() {
		return this.width;
	}

	@Override
	public int getHeight() {
		return this.height;
	}

	@Override
	public int getRegionWidth() {
		return this.regionWidth;
	}

	@Override
	public int getRegionHeight() {
		return this.regionHeight;
	}

}