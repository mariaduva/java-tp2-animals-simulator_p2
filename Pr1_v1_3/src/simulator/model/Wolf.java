package simulator.model;

import java.util.List;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Wolf extends Animal {

	// CONSTANTES
	final static double CATCH_DISTANCE = 8.0;
	final static String WOLF_GENETIC_CODE = "Wolf";
	final static double INIT_SIGHT_WOLF = 50;
	final static double INIT_SPEED_WOLF = 60;
	final static double BOOST_FACTOR_WOLF = 3.0;
	final static double MAX_AGE_WOLF = 14.0;
	final static double FOOD_THRSHOLD_WOLF = 50.0;
	final static double FOOD_DROP_BOOST_FACTOR_WOLF = 1.2;
	final static double FOOD_DROP_RATE_WOLF = 18.0;
	final static double FOOD_DROP_DESIRE_WOLF = 10.0;
	final static double FOOD_EAT_VALUE_WOLF = 50.0;
	final static double DESIRE_THRESHOLD_WOLF = 65.0;
	final static double DESIRE_INCREASE_RATE_WOLF = 30.0;
	final static double PREGNANT_PROBABILITY_WOLF = 0.75;

	private Animal huntTarget;
	private SelectionStrategy huntingStrategy;

	public Wolf(SelectionStrategy mateStrategy, SelectionStrategy huntingStrategy, Vector2D pos) {
		super(WOLF_GENETIC_CODE, Diet.CARNIVORE, INIT_SIGHT_WOLF, INIT_SPEED_WOLF, mateStrategy, pos);
		if (huntingStrategy == null)
			throw new IllegalArgumentException("La estrategia de caza no puede ser nula");
		

		this.huntingStrategy = huntingStrategy;
		this.huntTarget = null;
	}

	protected Wolf(Wolf p1, Animal p2) {
		super(p1, p2);
		this.huntingStrategy = p1.huntingStrategy;
		this.huntTarget = null;
	}

	// UPDATE

	@Override
	public void update(double dt) {
		if (this.state == State.DEAD)
			return;
		
		switch (this.state) {
		case NORMAL:
			updateNormal(dt);
			break;
		case HUNGER:
			updateHunger(dt);
			break;
		case MATE:
			updateMate(dt);
			break;
		case DANGER:
		case DEAD:
		default:
			break;
		}

		// Ajustar si sale del mapa
		if (outOfRange(this.pos)) {
			this.pos = adjustPos(this.pos.getX(), this.pos.getY(), this.regionMngr.getWidth(), this.regionMngr.getHeight());
			setState(State.NORMAL);
		}

		// Muerte por edad o energía
		if (this.energy <= 0.0 || this.age > MAX_AGE_WOLF) {
			setState(State.DEAD);
			return;
		}

			// Come alimentos disponibles
		if (this.state != State.DEAD) {
			this.energy += this.regionMngr.getFood(this, dt);
			this.energy = Math.min(Math.max(this.energy, 0.0), MAX_ENERGY);
		}
	
		
	}

	// ESTADOS
	private void updateNormal(double dt) {
		moveNormal(dt);

		if (this.energy < FOOD_THRSHOLD_WOLF)
			setState(State.HUNGER);
		else if (this.desire > DESIRE_THRESHOLD_WOLF)
			setState(State.MATE);
	}

	private void updateHunger(double dt) {
		if (this.huntTarget == null || this.huntTarget.getState() == State.DEAD
				|| this.pos.distanceTo(this.huntTarget.getPosition()) > this.sightRange) {
			searchPrey();
		}

		if (this.huntTarget == null) {
			moveNormal(dt);
		} else {
			this.dest = this.huntTarget.getPosition();
			move(BOOST_FACTOR_WOLF * this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			
			this.age += dt;
			this.energy -= FOOD_DROP_RATE_WOLF * FOOD_DROP_BOOST_FACTOR_WOLF * dt;
			this.desire += DESIRE_INCREASE_RATE_WOLF * dt;
			limitEnergyDesire();
			
			if (this.pos.distanceTo(this.huntTarget.getPosition()) < CATCH_DISTANCE) {
				this.huntTarget.setState(State.DEAD);
				this.huntTarget = null;
				
				this.energy += FOOD_EAT_VALUE_WOLF; 
				limitEnergyDesire();
			}
		}
		
		if (this.energy > FOOD_THRSHOLD_WOLF) {
			if (this.desire < DESIRE_THRESHOLD_WOLF)
				setState(State.NORMAL);
			else
				setState(State.MATE);
		}
	}

	
	private void updateMate(double dt) {
		if (this.mateTarget != null && (this.mateTarget.getState() == State.DEAD || this.pos.distanceTo(this.mateTarget.getPosition()) > this.sightRange)) {
			this.mateTarget = null;
		}
		
		if (this.mateTarget == null) {
			searchMate();
		}

		if (this.mateTarget == null) {
			moveNormal(dt);
		}
		else {
			this.dest = this.mateTarget.getPosition();
			move(BOOST_FACTOR_WOLF * this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			this.age += dt;
	
			this.energy -= FOOD_DROP_RATE_WOLF * FOOD_DROP_BOOST_FACTOR_WOLF * dt;
			this.desire += DESIRE_INCREASE_RATE_WOLF * dt;
			limitEnergyDesire();
	
			
			if(this.pos.distanceTo(this.mateTarget.getPosition()) < CATCH_DISTANCE) {
				this.desire=0.0;
				this.mateTarget.resetDesire(); 
		
	
				if (this.baby == null && Utils.RAND.nextDouble() < PREGNANT_PROBABILITY_WOLF) {
					this.baby = new Wolf(this, this.mateTarget);
				}
	
				this.energy = Math.max(this.energy - FOOD_DROP_DESIRE_WOLF, 0.0);
				this.mateTarget = null;
			}
		}

		if (this.energy < FOOD_THRSHOLD_WOLF)
			setState(State.HUNGER);
		else if (this.desire < DESIRE_THRESHOLD_WOLF)
			setState(State.NORMAL);
	}

	// ACCIONES DE ESTADO

	@Override
	protected void setNormalStateAction() {
		this.huntTarget = null;
		this.mateTarget = null;
	}

	@Override

	protected void setMateStateAction() {
		this.huntTarget = null;
	}

	@Override
	protected void setHungerStateAction() {
		this.mateTarget = null;
	}

	@Override
	protected void setDangerStateAction() {
	}

	@Override
	protected void setDeadStateAction() {
		this.huntTarget = null;
		this.mateTarget = null;
	}

	// METODOS AUXIALIARES

	private void moveNormal(double dt) {
		if (this.pos.distanceTo(this.dest) < COLLISION_RANGE) {
			this.dest = new Vector2D(Utils.RAND.nextDouble() * this.regionMngr.getWidth(),
					Utils.RAND.nextDouble() * this.regionMngr.getHeight());
		}
		
		move(this.speed * dt * Math.exp((this.energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
		
		this.age += dt;
		this.energy -= FOOD_DROP_RATE_WOLF * dt;
		this.desire += DESIRE_INCREASE_RATE_WOLF * dt;

		limitEnergyDesire();
	}

	private void searchPrey() {
		List<Animal> herbivores = this.regionMngr.getAnimalsInRange(this, a -> a.getDiet() == Diet.HERBIVORE && a.getState() != State.DEAD);
		this.huntTarget = this.huntingStrategy.select(this, herbivores);
	}

	private void searchMate() {		
		List<Animal> wolves= this.regionMngr.getAnimalsInRange(this, a-> a.getGeneticCode().equals(this.getGeneticCode()) && a != this && a.getState() !=State.DEAD);
		this.mateTarget = this.mateStrategy.select(this, wolves);
	}
	
	private boolean outOfRange(Vector2D pos) {
		return pos.getX() < 0 || pos.getX() >= this.regionMngr.getWidth() || pos.getY() < 0
				|| pos.getY() >= this.regionMngr.getHeight();
	}

}
