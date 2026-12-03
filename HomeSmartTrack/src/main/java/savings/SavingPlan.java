package savings;

/**
 * Stores the basic details of a saving plan
 *
 * @author Kyrylo Horiachyi
 */
public class SavingPlan implements java.io.Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String planName;
    private String appliance;
    private double currentHours;
    private double targetHours;

    public SavingPlan(String planName, String appliance,
            double currentHours, double targetHours) {
        setPlanName(planName);
        setAppliance(appliance);
        setHours(currentHours, targetHours);
    }

    public String getPlanName() {
        return planName;
    }

    public final void setPlanName(String planName) {
        if (planName == null || planName.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a plan name.");
        }
        this.planName = planName.trim();
    }

    public String getAppliance() {
        return appliance;
    }

    public final void setAppliance(String appliance) {
        if (appliance == null || appliance.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter an appliance name.");
        }
        this.appliance = appliance.trim();
    }

    public double getCurrentHours() {
        return currentHours;
    }

    public double getTargetHours() {
        return targetHours;
    }

    // Check both values before changing the hours
    public final void setHours(double currentHours, double targetHours) {
        if (!Double.isFinite(currentHours)
                || !Double.isFinite(targetHours)
                || currentHours < 0 || currentHours > 24
                || targetHours < 0 || targetHours > 24) {
            throw new IllegalArgumentException(
                    "Hours must be between 0 and 24.");
        }

        if (targetHours > currentHours) {
            throw new IllegalArgumentException(
                    "Target hours cannot exceed current hours.");
        }

        this.currentHours = currentHours;
        this.targetHours = targetHours;
    }

    public double getHoursSavedPerDay() {
        return currentHours - targetHours;
    }

    // A basic plan has no power value, so its energy savings are unknown
    public double getEnergySavedPerDay() {
        return 0;
    }

    // The plan name will appear when a plan is shown in a list
    @Override
    public String toString() {
        return planName;
    }
}
