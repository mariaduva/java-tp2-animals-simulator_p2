package simulator.factories;

import org.json.JSONObject;

import simulator.model.DefaultRegion;
import simulator.model.Region;

public class DefaultRegionBuilder extends Builder<Region> {
	
	final static String DEFAULT_REGION_NAME = "default";
	final static String DEFAULT_REGION_DESC = "Infinite food supply";

	public DefaultRegionBuilder() {
		super("default", "Default region type");
	}

	@Override
	protected Region createInstance(JSONObject data) {
		return new DefaultRegion();
	}
}
