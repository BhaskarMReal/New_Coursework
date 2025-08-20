package cycling;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class generates the next riderId
 */
public class RiderIDGenerator {
    private String riderIdFileName;

    /**
     * Constructor holds the filename 
     * 
     * @param riderIdFileName string containig file path
     */
    public RiderIDGenerator(String riderIdFileName) {
        this.riderIdFileName = riderIdFileName;
    }

    /**
     * Generates the next rider identifier
     * 
     * @return riderId as an int
     */
    public int generateNextRiderId() {
        List<Integer> riderIds = readRiderIdsFromFile(riderIdFileName);
        // same as other IDGenerators
        int lastRiderId = riderIds.isEmpty() ? 0 : riderIds.get(riderIds.size() - 1);
        int nextRiderId = lastRiderId + 1;
        saveRiderIdToFile(nextRiderId, riderIdFileName);
        return nextRiderId;
    }

    /**
     * Deserialises contents from file and casts it to a list of integers
     * 
     * @param fileName string containing file path
     * @return list of riderIds (as List<Integer>)
     */
    @SuppressWarnings("unchecked")
    private List<Integer> readRiderIdsFromFile(String fileName) {
        // deserialises from file
        List<Integer> riderIds = new ArrayList<>();
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(fileName))) {
            riderIds = (List<Integer>) inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading rider IDs from file: " + e.getMessage());
        }
        return riderIds;
    }

    /**
     * Serialises to file specified and overrides anything inside the file
     * 
     * @param riderId integer represting rider identifier
     * @param fileName string containing file path
     */
    private void saveRiderIdToFile(int riderId, String fileName) {
        // serialise to file
        List<Integer> riderIds = readRiderIdsFromFile(fileName);
        riderIds.add(riderId);
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            outputStream.writeObject(riderIds);
        } catch (IOException e) {
            System.out.println("Error saving rider ID to file: " + e.getMessage());
        }
    }
}
