package simulator.model;

import java.util.List;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Sheep extends Animal {

	final static String SHEEP_GENETIC_CODE = "Sheep";
	final static double INIT_SIGHT_SHEEP = 40.0;
	final static double INIT_SPEED_SHEEP = 35.0;
	final static double BOOST_FACTOR_SHEEP = 2.0;
	final static double MAX_AGE_SHEEP = 8;
	final static double FOOD_DROP_BOOST_FACTOR_SHEEP = 1.2;
	final static double FOOD_DROP_RATE_SHEEP = 20.0;
	final static double DESIRE_THRESHOLD_SHEEP = 65.0;
	final static double DESIRE_INCREASE_RATE_SHEEP = 40.0;
	final static double PREGNANT_PROBABILITY_SHEEP = 0.9;

	private Animal dangerSource;
	private SelectionStrategy dangerStrategy;

	public Sheep(SelectionStrategy mateStrategy, SelectionStrategy dangerStrategy, Vector2D pos) {
		super(SHEEP_GENETIC_CODE, Diet.HERBIVORE, INIT_SIGHT_SHEEP, INIT_SPEED_SHEEP, mateStrategy, pos);
		if (dangerStrategy == null)
			throw new IllegalArgumentException("La estrategia de caza no puede ser nula");

		this.dangerStrategy = dangerStrategy;
		this.dangerSource = null;
	}

	protected Sheep(Sheep p1, Animal p2) {
		super(p1, p2);
		this.dangerStrategy = p1.dangerStrategy;
		this.dangerSource = null;
	}

	@Override
	public void update(double dt) {
		if (this.state == State.DEAD)
			return;

		switch (state) {
		case NORMAL:
			updateNormal(dt);
			break;
		case DANGER:
			updateDanger(dt);
			break;
		case MATE:
			updateMate(dt);
			break;
		case HUNGER:
			break;
		case DEAD:
			break;
		default:
			break;
		}

		if (outOfRange(this.pos)) {
			this.pos = adjustPos(this.pos.getX(), this.pos.getY(), this.regionMngr.getWidth(),
					this.regionMngr.getHeight());
			setState(State.NORMAL);
		}

		if (this.energy <= 0.0 || this.age > MAX_AGE_SHEEP) {
			setState(State.DEAD);
			return;
		}

		if (this.state != State.DEAD && this.regionMngr != null) {
			double food = this.regionMngr.getFood(this, dt);
			this.energy += food;
			this.energy = Math.min(Math.max(this.energy, 0.0), MAX_ENERGY);
		}
	}

	private void updateMate(double dt) {
		if (this.mateTarget != null && (this.mateTarget.getState() == State.DEAD
				|| this.pos.distanceTo(this.mateTarget.getPosition()) > this.sightRange))
			this.mateTarget = null;

		if (this.mateTarget == null)
			searchMate();

		if (this.mateTarget == null)
			moveToDest(dt);
		else {
			this.dest = this.mateTarget.getPosition();
			move(BOOST_FACTOR_SHEEP * this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));

			this.age += dt;
			this.energy -= FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP * dt;
			this.desire += DESIRE_INCREASE_RATE_SHEEP * dt;

			limitEnergyDesire();

			if (this.pos.distanceTo(this.mateTarget.getPosition()) < COLLISION_RANGE) {
				this.desire = 0.0;
				this.mateTarget.resetDesire();

				if (this.baby == null) {
					if (Utils.RAND.nextDouble() < PREGNANT_PROBABILITY_SHEEP)
						this.baby = new Sheep(this, this.mateTarget);
				}
				this.mateTarget = null;
			}
		}

		if (this.dangerSource == null) {
			searchDanger();
		}

		if (this.dangerSource != null) {
			setState(State.DANGER);
		} else if (this.desire < DESIRE_THRESHOLD_SHEEP) {
			setState(State.NORMAL);
		}
	}

	private void updateDanger(double dt) {
		if (this.dangerSource != null && this.dangerSource.getState() == State.DEAD) {
			this.dangerSource = null;
		}

		if (this.dangerSource == null)
			moveToDest(dt);
		else {
			this.dest = this.pos.plus(this.pos.minus(this.dangerSource.getPosition()).direction());
			move(BOOST_FACTOR_SHEEP * this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));

			this.age += dt;
			this.energy -= FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP * dt;
			this.desire += DESIRE_INCREASE_RATE_SHEEP * dt;

			limitEnergyDesire();
		}

		if (this.dangerSource == null || this.pos.distanceTo(this.dangerSource.getPosition()) > this.sightRange) {
			searchDanger();
		}

		if (this.dangerSource == null) {
			if (this.desire < DESIRE_THRESHOLD_SHEEP)
				setState(State.NORMAL);
			else
				setState(State.MATE);
		}
	}

	private void updateNormal(double dt) {
		moveToDest(dt);

		if (this.dangerSource == null) {
			searchDanger();
		}

		if (this.dangerSource != null) {
			setState(State.DANGER);
		} else if (this.desire > DESIRE_THRESHOLD_SHEEP) {
			setState(State.MATE);
		}
	}

	private void moveToDest(double dt) {
		if (this.pos.distanceTo(this.dest) < COLLISION_RANGE)
			this.dest = new Vector2D(Utils.RAND.nextDouble() * this.regionMngr.getWidth(),
					Utils.RAND.nextDouble() * this.regionMngr.getHeight());

		move(this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));

		this.age += dt;
		this.energy -= FOOD_DROP_RATE_SHEEP * dt;
		this.desire += DESIRE_INCREASE_RATE_SHEEP * dt;

		limitEnergyDesire();
	}

	private boolean outOfRange(Vector2D pos) {
		return pos.getX() < 0 || pos.getX() >= this.regionMngr.getWidth() || pos.getY() < 0
				|| pos.getY() >= this.regionMngr.getHeight();
	}

	private void searchMate() {
		List<Animal> sheeps = this.regionMngr.getAnimalsInRange(this,
				a -> a.getGeneticCode().equals(SHEEP_GENETIC_CODE) && a.getState() != State.DEAD);
		this.mateTarget = this.mateStrategy.select(this, sheeps);
	}

	private void searchDanger() {
		List<Animal> carvivores = this.regionMngr.getAnimalsInRange(this,
				a -> a.getDiet() == Diet.CARNIVORE && a.getState() != State.DEAD);
		this.dangerSource = this.dangerStrategy.select(this, carvivores);
	}

	@Override
	protected void setNormalStateAction() {
		this.mateTarget = null;
		this.dangerSource = null;
	}

	@Override
	protected void setMateStateAction() {
		this.dangerSource = null;
	}

	@Override
	protected void setDangerStateAction() {
		this.mateTarget = null;
	}

	@Override
	protected void setHungerStateAction() {
	}

	@Override
	protected void setDeadStateAction() {
		this.mateTarget = null;
		this.dangerSource = null;
	}

}
