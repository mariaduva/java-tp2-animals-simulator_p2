package simulator.model;

import java.util.List;

public class SelectClosest implements SelectionStrategy {

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty())
			return null;

		Animal closest = as.getFirst();
		double distanceClosest = closest.getPosition().distanceTo(a.getPosition());

		for (Animal animal : as) {
			double d = animal.getPosition().distanceTo(a.getPosition());
			if (d < distanceClosest) {
				closest = animal;
				distanceClosest = d;
			}
		}
		return closest;
	}
}
