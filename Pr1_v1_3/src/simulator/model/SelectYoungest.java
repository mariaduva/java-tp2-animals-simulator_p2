package simulator.model;

import java.util.Collections;
import java.util.List;

public class SelectYoungest implements SelectionStrategy {

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty())
			return null;

		return Collections.min(as, (a1, a2) -> Double.compare(a1.getAge(), a2.getAge()));
	}
}
