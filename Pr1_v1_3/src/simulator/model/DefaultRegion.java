package simulator.model;

public class DefaultRegion extends Region {
	
	final static String DEFAULT_REGION_NAME = "Default";

	@Override
	public double getFood(AnimalInfo a, double dt) {
		if (a.getDiet() == Diet.CARNIVORE)
			return 0.0;
	
		int n = (int) this.animalsRegion.stream().filter((animal)-> animal.getDiet()== Diet.HERBIVORE).count();
		
		return 60.0 * Math.exp(-Math.max(0, n - 5.0) * 2.0) * dt;
	}

	@Override
	public void update(double dt) {
	}
	
	@Override
	public String toString() {
		return DEFAULT_REGION_NAME; 
	}

}
