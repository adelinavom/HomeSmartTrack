package savings;

/**
 * Calculates electricity saved by reducing appliance usage
 *
 * @author Kyrylo Horiachyi
 */
public class ElectricSavingPlan extends SavingPlan {
    
    private static final long serialVersionUID = -8546334708471776042L;

    private double powerWatts;

    public ElectricSavingPlan(String planName, String appliance,
            double currentHours, double targetHours, double powerWatts) {
        super(planName, appliance, currentHours, targetHours);
        setPowerWatts(powerWatts);
    }

    public double getPowerWatts() {
        return powerWatts;
    }

    public final void setPowerWatts(double powerWatts) {
        if (!Double.isFinite(powerWatts) || powerWatts <= 0) {
            throw new IllegalArgumentException(
                    "Power must be greater than zero.");
        }
        this.powerWatts = powerWatts;
    }

    // Convert watts to kilowatts, then multiply by hours saved
    @Override
    public double getEnergySavedPerDay() {
        return (powerWatts / 1000.0) * getHoursSavedPerDay();
    }
}
