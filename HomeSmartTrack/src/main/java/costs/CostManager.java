package costs;

import com.mycompany.homesmarttrack.SummaryDisplay;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Holds all the cost records and saves them to a file.
 *
 * @author Samuel Sharpe
 */
public class CostManager implements SummaryDisplay {

    public static final String FILE_NAME = "costs.dat";

    private ArrayList<CostRecord> records = new ArrayList<>();

    public void addRecord(CostRecord record) {
        records.add(record);
    }

    public ArrayList<CostRecord> getAllRecords() {
        return records;
    }

    // returns null if no record has that ID
    public CostRecord searchRecord(String recordId) {
        for (CostRecord record : records) {
            if (record.getRecordId().equalsIgnoreCase(recordId)) {
                return record;
            }
        }
        return null;
    }

    public boolean deleteRecord(String recordId) {
        CostRecord record = searchRecord(recordId);
        if (record == null) {
            return false;
        }
        records.remove(record);
        return true;
    }

    public double getTotalCost() {
        double total = 0;
        for (CostRecord record : records) {
            total = total + record.calculateCost();
        }
        return total;
    }

    //save the whole list to the file
    public void saveToFile(String fileName) throws IOException {
        FileOutputStream fos = new FileOutputStream(fileName);
        ObjectOutputStream oos = new ObjectOutputStream(fos);

        oos.writeObject(records);
        oos.close();
    }

    //load the list back from the file
    public void loadFromFile(String fileName) throws IOException, ClassNotFoundException {
        File file = new File(fileName);
        if (!file.exists()) {
            return; //nothing saved yet
        }

        FileInputStream fis = new FileInputStream(file);
        ObjectInputStream ois = new ObjectInputStream(fis);

        records = (ArrayList<CostRecord>) ois.readObject();
        ois.close();
    }

    @Override
    public String getSummary() {
       return "Total Cost Records: " + records.size() + " | Total Cost: €" + String.format("%.2f", getTotalCost());
    }
}
