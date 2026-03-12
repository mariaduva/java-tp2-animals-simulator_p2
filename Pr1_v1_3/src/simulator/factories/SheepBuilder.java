package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.Animal;
import simulator.model.SelectFirst;
import simulator.model.SelectionStrategy;
import simulator.model.Sheep;

public class SheepBuilder extends Builder<Animal> {

	private Factory<SelectionStrategy> selectionFactory;

	public SheepBuilder(Factory<SelectionStrategy> selectionFactory) {
		super("sheep", "Creates type of animal sheep");
		if (selectionFactory == null)
			throw new IllegalArgumentException("selectionFactory no puede ser nula");
		this.selectionFactory = selectionFactory;
	}
	
	@Override
	protected void fillInData(JSONObject o) {
	    o.put("speed", "speed of the sheep (optional)");
	    o.put("sight_range", "sight range of the sheep (optional)");
	    o.put("initial_energy", "initial energy (optional)");
	}

	@Override
	protected Animal createInstance(JSONObject data) {
		try {
			SelectionStrategy mate;
			if (data.has("mate_strategy"))
				mate = this.selectionFactory.createInstance(data.getJSONObject("mate_strategy"));
			else
				mate = new SelectFirst();//this.selectionFactory.createInstance(new JSONObject().put("type", "first"));

			SelectionStrategy danger;

			if (data.has("danger_strategy"))
				danger = this.selectionFactory.createInstance(data.getJSONObject("danger_strategy"));
			else
				danger = this.selectionFactory.createInstance(new JSONObject().put("type", "first"));

			Vector2D pos = null;

			if (data.has("pos")) {
				JSONObject jsonPos = data.getJSONObject("pos");

				JSONArray xRange = jsonPos.getJSONArray("x_range");
				JSONArray yRange = jsonPos.getJSONArray("y_range");

				double xMin = xRange.getDouble(0);
				double xMax = xRange.getDouble(1);
				double yMin = yRange.getDouble(0);
				double yMax = yRange.getDouble(1);

				double randomX = Utils.RAND.nextDouble(xMin, xMax);
				double randomY = Utils.RAND.nextDouble(yMax - yMin);

				pos = new Vector2D(randomX, randomY);
			}

			return new Sheep(mate, danger, pos);

		} catch (Exception e) {
			throw new IllegalArgumentException("Not valid input for sheep", e);
		}
	}

}
