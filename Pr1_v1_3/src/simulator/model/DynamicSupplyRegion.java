package simulator.model;

import simulator.misc.Utils;

public class DynamicSupplyRegion extends Region {
	final static String DYNAMIC_REGION_NAME = "Dynamic";


	private double food;
	private double growFactor;

	public DynamicSupplyRegion(double food, double growFactor) {
		super();
		if (food <= 0)
			throw new IllegalArgumentException("food no puede ser negativa");
		if (growFactor < 0)
			throw new IllegalArgumentException("grow factor no puede ser negativo");
		this.food = food;
		this.growFactor = growFactor;
	}

	@Override

	public double getFood(AnimalInfo a, double dt) {
		if (a.getDiet() == Diet.CARNIVORE) {
			return 0.0;
		}

		int n = (int) this.animalsRegion.stream().filter((animal)-> animal.getDiet()== Diet.HERBIVORE).count();

		double rgFood = Math.min(this.food, 60.0 * Math.exp(-Math.max(0, n - 5.0) * 2.0) * dt);

		this.food -= rgFood;
		this.food = Math.max(0.0, this.food);

		return rgFood;
	}

	@Override

	public void update(double dt) {
		if (Utils.RAND.nextDouble() < 0.5) {
			this.food += dt * growFactor;
		}
	}
	
	@Override
	public String toString() {
		return DYNAMIC_REGION_NAME; 
	}


}
