package simulator.factories;

import org.json.JSONObject;
import simulator.model.DynamicSupplyRegion;
import simulator.model.Region;

public class DynamicSupplyRegionBuilder extends Builder<Region> {

	public DynamicSupplyRegionBuilder() {
		super("dynamic", "Dynamic supply region");
	}

	@Override
	protected Region createInstance(JSONObject data) {
		double food = data.has("food") ? data.getDouble("food") : 100.0;
		double factor = data.has("factor") ? data.getDouble("factor") : 2.0;

		return new DynamicSupplyRegion(food, factor);
	}

}
