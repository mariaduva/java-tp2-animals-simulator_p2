package simulator.model;

import java.util.List;

import org.json.JSONObject;
import simulator.misc.Utils;
import simulator.misc.Vector2D;

public abstract class Animal implements Entity, AnimalInfo {

	final static double INIT_ENERGY = 100.0;
	final static double INIT_DESIRE = 0.0;
	final static double MUTATION_TOLERANCE = 0.2;
	final static double NEARBY_FACTOR = 60.0;
	final static double COLLISION_RANGE = 8;
	final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
	final static double MAX_ENERGY = 100.0;
	final static double MAX_DESIRE = 100.0;

	protected String geneticCode;
	protected Diet diet;
	protected State state;
	protected Vector2D pos;
	protected Vector2D dest;
	protected double energy;
	protected double speed;
	protected double age;
	protected double desire;
	protected double sightRange;
	protected Animal mateTarget;
	protected Animal baby;
	protected AnimalMapView regionMngr;
	protected SelectionStrategy mateStrategy;

	protected Animal(String geneticCode, Diet diet, double sightRange, double initSpeed, SelectionStrategy mateStrategy,
			Vector2D pos) {
		if (geneticCode == null || geneticCode.isBlank())
			throw new IllegalArgumentException("geneticCode no puede ser nulo o vacío");
		if (diet == null)
			throw new IllegalArgumentException("diet no puede ser nulo");
		if (sightRange <= 0)
			throw new IllegalArgumentException("sightRange debe ser positivo");
		if (initSpeed <= 0)
			throw new IllegalArgumentException("initSpeed debe ser positivo");
		if (mateStrategy == null)
			throw new IllegalArgumentException("mateStrategy no puede ser nula");

		this.geneticCode = geneticCode;
		this.diet = diet;
		this.sightRange = sightRange;
		this.speed = Utils.getRandomizedParameter(initSpeed, 0.1);
		this.mateStrategy = mateStrategy;
		this.pos = pos;
		this.state = State.NORMAL;
		this.energy = INIT_ENERGY;
		this.desire = INIT_DESIRE;
		this.dest = null;
		this.mateTarget = null;
		this.baby = null;
		this.regionMngr = null;
		this.age = 0.0;
	}

	protected Animal(Animal p1, Animal p2) {
		if (p1 == null || p2 == null)
			throw new IllegalArgumentException("ni p1 ni p2 no puede ser nula");

		this.dest = null;
		this.mateTarget = null;
		this.baby = null;
		this.regionMngr = null;
		this.state = State.NORMAL;
		this.desire = INIT_DESIRE;
		this.geneticCode = p1.getGeneticCode();
		this.diet = p1.getDiet();
		this.mateStrategy = p2.getMateStrategy();
		this.energy = (p1.getEnergy() + p2.getEnergy()) / 2;
		this.pos = p1.getPosition()
				.plus(Vector2D.get_random_vector(-1, 1).scale(NEARBY_FACTOR * (Utils.RAND.nextGaussian() + 1)));
		this.sightRange = Utils.getRandomizedParameter((p1.getSightRange() + p2.getSightRange()) / 2,
				MUTATION_TOLERANCE);
		this.speed = Utils.getRandomizedParameter((p1.getSpeed() + p2.getSpeed()) / 2, MUTATION_TOLERANCE);
		this.age = 0.0;
	}

	void init(AnimalMapView regMngr) {
		this.regionMngr = regMngr;
		if (this.pos == null)
			this.pos = new Vector2D(Utils.RAND.nextDouble(regMngr.getWidth() - 1),
					Utils.RAND.nextDouble() * (regMngr.getHeight() - 1));
		else
			this.pos = adjustPos(this.pos.getX(), this.pos.getY(), regMngr.getWidth(), regMngr.getHeight());

		this.dest = new Vector2D(Utils.RAND.nextDouble() * (regMngr.getWidth() - 1),
				Utils.RAND.nextDouble() * (regMngr.getHeight() - 1));

	}

	Animal deliverBaby() {
		Animal newBorn = this.baby;
		this.baby = null;
		return newBorn;
	}

	protected void move(double speed) {
		pos = pos.plus(dest.minus(pos).direction().scale(speed));
	}

	protected void setState(State state) {
		this.state = state;
		switch (state) {
		case NORMAL:
			setNormalStateAction();
			break;
		case HUNGER:
			setHungerStateAction();
			break;
		case DANGER:
			setDangerStateAction();
			break;
		case DEAD:
			setDeadStateAction();
			break;
		case MATE:
			setMateStateAction();
			break;
		default:
			setNormalStateAction();
			break;
		}
	}

	public JSONObject asJSON() {
		JSONObject js = new JSONObject();

		js.put("pos", this.pos.asJSONArray());

		js.put("gcode", this.geneticCode);

		js.put("diet", this.diet.toString());

		js.put("state", this.state.toString());

		return js;
	}

	abstract protected void setNormalStateAction();

	abstract protected void setHungerStateAction();

	abstract protected void setDangerStateAction();

	abstract protected void setDeadStateAction();

	abstract protected void setMateStateAction();

	// Getters
	@Override
	public State getState() {
		return this.state;
	}

	@Override
	public Vector2D getPosition() {
		return this.pos;
	}

	@Override
	public String getGeneticCode() {
		return this.geneticCode;
	}

	@Override
	public Diet getDiet() {
		return this.diet;
	}

	@Override
	public double getSpeed() {
		return this.speed;
	}

	@Override
	public double getSightRange() {
		return this.sightRange;
	}

	@Override
	public double getEnergy() {
		return this.energy;
	}

	@Override
	public double getAge() {
		return this.age;
	}

	@Override
	public Vector2D getDestination() {
		return this.dest;
	}

	@Override
	public boolean isPregnant() {
		return this.baby != null;
	}

	@Override
	public SelectionStrategy getMateStrategy() {
		return this.mateStrategy;
	}

	@Override
	public boolean hasMateTarget() {
		return this.mateTarget != null;
	}

	// Para ajustar la posición
	protected Vector2D adjustPos(double x, double y, int width, int height) {
		while (x >= width)
			x = (x - width);
		while (x < 0)
			x = (x + width);
		while (y >= height)
			y = (y - height);
		while (y < 0)
			y = (y + height);

		return new Vector2D(x, y);
	}

	void resetDesire() {
		this.desire = 0.0;
	}

	protected void limitEnergyDesire() {
		if (this.energy > MAX_ENERGY)
			this.energy = MAX_ENERGY;
		if (this.energy < 0.0)
			this.energy = 0.0;
		if (this.desire > MAX_DESIRE)
			this.desire = MAX_DESIRE;
		if (this.desire < 0.0)
			this.desire = 0.0;
	}

	protected void moveToDest(double dt) {
		if (this.pos.distanceTo(this.dest) < COLLISION_RANGE)
			this.dest = new Vector2D(Utils.RAND.nextDouble() * this.regionMngr.getWidth(),
					Utils.RAND.nextDouble() * this.regionMngr.getHeight());

		move(this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));

		this.age += dt;
	}

	protected void searchMate() {
		List<Animal> mates = this.regionMngr.getAnimalsInRange(this,
				a -> a.getGeneticCode().equals(this.getGeneticCode()));
		this.mateTarget = this.mateStrategy.select(this, mates);
	}

	protected boolean outOfRange(Vector2D pos) {
		return pos.getX() < 0 || pos.getX() >= this.regionMngr.getWidth() || pos.getY() < 0
				|| pos.getY() >= this.regionMngr.getHeight();
	}
}