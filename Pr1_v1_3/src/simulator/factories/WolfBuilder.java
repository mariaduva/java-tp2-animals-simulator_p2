package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.Animal;
import simulator.model.SelectionStrategy;
import simulator.model.Wolf;

public class WolfBuilder extends Builder<Animal> {

	private Factory<SelectionStrategy> strategyFactory;

	public WolfBuilder(Factory<SelectionStrategy> strategyFactory) {
		super("wolf", "Creates type of animal wolf");
		if (strategyFactory == null)
			throw new IllegalArgumentException("selectionFactory no puede ser nula");
		this.strategyFactory = strategyFactory;
	}

	@Override
	protected void fillInData(JSONObject o) {
		o.put("speed", "speed of the wolf (optional)");
		o.put("sight_range", "sight range of the wolf (optional)");
		o.put("initial_energy", "initial energy (optional)");
	}

	@Override
	protected Animal createInstance(JSONObject data) {
		try {
			SelectionStrategy mate;
			if (data.has("mate_strategy"))
				mate = this.strategyFactory.createInstance(data.getJSONObject("mate_strategy"));
			else
				mate = this.strategyFactory.createInstance(new JSONObject().put("type", "first"));

			SelectionStrategy hunt;

			if (data.has("hunt_strategy"))
				hunt = this.strategyFactory.createInstance(data.getJSONObject("hunt_strategy"));
			else
				hunt = this.strategyFactory.createInstance(new JSONObject().put("type", "first"));

			Vector2D pos = null;

			if (data.has("pos")) {
				JSONObject jsonPos = data.getJSONObject("pos");

				JSONArray xRange = jsonPos.getJSONArray("x_range");
				JSONArray yRange = jsonPos.getJSONArray("y_range");

				double xMin = xRange.getDouble(0);
				double xMax = xRange.getDouble(1);
				double yMin = yRange.getDouble(0);
				double yMax = yRange.getDouble(1);

				double randomX = xMin + Utils.RAND.nextDouble(xMax - xMin);
				double randomY = yMin + Utils.RAND.nextDouble(yMax - yMin);

				pos = new Vector2D(randomX, randomY);
			}

			return new Wolf(mate, hunt, pos);

		} catch (Exception e) {
			throw new IllegalArgumentException("Not valid input for wolf", e);
		}
	}

}
