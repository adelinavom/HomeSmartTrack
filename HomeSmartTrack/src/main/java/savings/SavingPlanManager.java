package savings;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import com.mycompany.homesmarttrack.SummaryDisplay;

/**
 * Stores saving plans and saves changes to a file
 *
 * @author Kyrylo Horiachyi
 */
public class SavingPlanManager implements SummaryDisplay {

    private final ArrayList<SavingPlan> plans = new ArrayList<>();

    private boolean storageAvailable = true;

    private String loadError;

    public SavingPlanManager() {
        try {
            loadPlans();
        } catch (IOException | ClassNotFoundException ex) {
            storageAvailable = false;
            loadError = "Could not load saving-plans.dat.\n"
                    + "Saving is disabled to protect the existing file.\n"
                    + "Restore the file and restart the application.";
        }
    }

    public String getLoadError() {
        return loadError;
    }

    // Call the correct calculation for each plan through the parent type
    public double getTotalEnergySavedPerDay() {
        double total = 0;
        for (SavingPlan plan : plans) {
            total += plan.getEnergySavedPerDay();
        }
        return total;
    }

    @Override
    public String getSummary() {
        if (!storageAvailable) {
            return "Saved plans unavailable | Saving is disabled";
        }
        String noun = plans.size() == 1 ? "plan" : "plans";
        return String.format("%d %s | Estimated savings: %.2f kWh/day",
                plans.size(), noun, getTotalEnergySavedPerDay());
    }

    // Return a copy so forms cannot directly change the stored list
    public ArrayList<SavingPlan> getAllPlans() {
        return new ArrayList<>(plans);
    }

    public SavingPlan findByName(String name) {
        if (name == null) {
            return null;
        }

        for (SavingPlan plan : plans) {
            if (plan.getPlanName().equalsIgnoreCase(name.trim())) {
                return plan;
            }
        }

        return null;
    }

    public void addPlan(SavingPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("Select a valid plan.");
        }

        if (findByName(plan.getPlanName()) != null) {
            throw new IllegalArgumentException(
                    "A plan with this name already exists.");
        }

        ArrayList<SavingPlan> updatedPlans = new ArrayList<>(plans);
        updatedPlans.add(plan);
        storeChanges(updatedPlans);
    }

    public void updatePlan(SavingPlan original, SavingPlan replacement) {
        int index = plans.indexOf(original);

        if (index < 0 || replacement == null) {
            throw new IllegalArgumentException("Plan not found.");
        }

        SavingPlan duplicate = findByName(replacement.getPlanName());

        if (duplicate != null && duplicate != original) {
            throw new IllegalArgumentException(
                    "A plan with this name already exists.");
        }

        ArrayList<SavingPlan> updatedPlans = new ArrayList<>(plans);
        updatedPlans.set(index, replacement);
        storeChanges(updatedPlans);
    }

    public boolean deletePlan(SavingPlan plan) {
        ArrayList<SavingPlan> updatedPlans = new ArrayList<>(plans);

        if (!updatedPlans.remove(plan)) {
            return false;
        }

        storeChanges(updatedPlans);
        return true;
    }

    // Save first, then update the list in memory
    private void storeChanges(ArrayList<SavingPlan> updatedPlans) {
        if (!storageAvailable) {
            throw new IllegalArgumentException(
                    "Saving is disabled because the data file could not be loaded. "
                    + "Restore the file and restart the application.");
        }

        try {
            savePlans(updatedPlans);
        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Could not save plans. Check folder permissions.",
                    ex);
        }

        plans.clear();
        plans.addAll(updatedPlans);
    }

    // Finish writing the temporary file before replacing the saved file
    private void savePlans(ArrayList<SavingPlan> plansToSave)
            throws IOException {

        Path file = Path.of("saving-plans.dat");
        Path temporary = Path.of("saving-plans.tmp");

        try (ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(temporary))) {
            output.writeObject(plansToSave);
        }

        Files.move(
                temporary,
                file,
                StandardCopyOption.REPLACE_EXISTING);
    }

    // A missing file means there are no saved plans yet
    private void loadPlans()
            throws IOException, ClassNotFoundException {

        Path file = Path.of("saving-plans.dat");

        if (!Files.exists(file)) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(file))) {

            Object stored = input.readObject();

            if (!(stored instanceof ArrayList<?>)) {
                throw new IOException("Invalid saving plans file.");
            }

            ArrayList<?> storedList = (ArrayList<?>) stored;
            ArrayList<SavingPlan> loadedPlans = new ArrayList<>();

            for (Object item : storedList) {
                if (!(item instanceof SavingPlan)) {
                    throw new IOException(
                            "The file contains an invalid plan.");
                }

                SavingPlan plan = (SavingPlan) item;

                // Check stored values before accepting the plan
                try {
                    plan.setPlanName(plan.getPlanName());
                    plan.setAppliance(plan.getAppliance());
                    plan.setHours(
                            plan.getCurrentHours(),
                            plan.getTargetHours());
                    if (plan instanceof ElectricSavingPlan) {
                        ElectricSavingPlan electric = (ElectricSavingPlan) plan;
                        electric.setPowerWatts(electric.getPowerWatts());
                    }
                } catch (IllegalArgumentException ex) {
                    throw new IOException(
                            "The file contains invalid plan details.", ex);
                }

                for (SavingPlan existing : loadedPlans) {
                    if (existing.getPlanName().equalsIgnoreCase(
                            plan.getPlanName())) {
                        throw new IOException(
                                "The file contains duplicate plan names.");
                    }
                }

                loadedPlans.add(plan);
            }

            // Update the list only after reading and checking every plan
            plans.clear();
            plans.addAll(loadedPlans);
        }
    }
}
