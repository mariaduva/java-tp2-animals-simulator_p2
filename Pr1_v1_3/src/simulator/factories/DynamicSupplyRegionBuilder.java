package simulator.factories;

import org.json.JSONObject;
import simulator.model.DynamicSupplyRegion;
import simulator.model.Region;

public class DynamicSupplyRegionBuilder extends Builder<Region> {
	final static String DYNAMIC_REGION_NAME = "dynamic";
	final static String DYNAMIC_REGION_DESC = "Dynamic food supply";

	final static double DYNAMIC_REGION_FOOD_AMOUNT = 100.0;
	final static double DYNAMIC_REGION_FACTOR_NUM = 2.0;

	final static String DYNAMIC_REGION_FACTOR = "food increase factor (optional, default " + DYNAMIC_REGION_FACTOR_NUM
			+ ")";
	final static String DYNAMIC_REGION_FOOD = "initial amount of food (optional, default " + DYNAMIC_REGION_FOOD_AMOUNT
			+ ")";

	public DynamicSupplyRegionBuilder() {
		super(DYNAMIC_REGION_NAME, DYNAMIC_REGION_DESC);
	}

	@Override
	protected void fillInData(JSONObject o) {
		o.put("factor", DYNAMIC_REGION_FACTOR);
		o.put("food", DYNAMIC_REGION_FOOD);
	}

	@Override
	protected Region createInstance(JSONObject data) {
		double food = data.has("food") ? data.getDouble("food") : DYNAMIC_REGION_FOOD_AMOUNT;
		double factor = data.has("factor") ? data.getDouble("factor") : DYNAMIC_REGION_FACTOR_NUM;

		return new DynamicSupplyRegion(food, factor);
	}

}
