package costs;

import java.io.Serializable;

/**
 * Parent class for one electricity cost record.
 * Abstract because daily and monthly costs are shown differently.
 *
 * @author Samuel Sharpe
 */
public abstract class CostRecord implements CostCalculable, Serializable {

    //attributes
    private String recordId;
    private String date;
    private double kWhUsed;
    private double ratePerKWh;

    //constructor
    public CostRecord(String recordId, String date, double kWhUsed, double ratePerKWh) {
        this.recordId = recordId;
        this.date = date;
        this.kWhUsed = kWhUsed;
        this.ratePerKWh = ratePerKWh;
    }

    //getters
    public String getRecordId() {
        return recordId;
    }

    public String getDate() {
        return date;
    }

    public double getKWhUsed() {
        return kWhUsed;
    }

    public double getRatePerKWh() {
        return ratePerKWh;
    }

    // kWh x price per kWh
    @Override
    public double calculateCost() {
        return kWhUsed * ratePerKWh;
    }

    //abstract methods - each child class writes its own
    public abstract String getType();

    public abstract String getCostSummary();
}
