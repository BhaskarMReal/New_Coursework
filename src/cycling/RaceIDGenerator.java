package cycling;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class generates the next raceId
 */
public class RaceIDGenerator {
    private String raceIdFileName;

    /**
     * Constructor holds the filename 
     * 
     * @param raceIdFileName string containg file path
     */
    public RaceIDGenerator(String raceIdFileName) {
        this.raceIdFileName = raceIdFileName;
    }

    /**
     * Generates the next race id 
     * 
     * @return raceId as an int
     */
    public int generateNextRaceId() {
        List<Integer> raceIds = readRaceIdsFromFile(raceIdFileName);
        int lastRaceId = raceIds.isEmpty() ? 0 : raceIds.get(raceIds.size() - 1);
        int nextRaceId = lastRaceId + 1;
        saveRaceIdToFile(nextRaceId, raceIdFileName);
        return nextRaceId;
    }

    /**
     * Deserialises contents from file and casts it to a list of integers
     * 
     * @param fileName string containing file path
     * @return list of raceIds (as List<Integer>)
     */
    @SuppressWarnings("unchecked")
    private List<Integer> readRaceIdsFromFile(String fileName) {
        List<Integer> raceIds = new ArrayList<>();
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(fileName))) {
            raceIds = (List<Integer>) inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading race IDs from file: " + e.getMessage());
        }
        return raceIds;
    }

    /**
     * Serialises to file specified and overrides anything inside the file
     * 
     * @param raceId integer respresenting race identifier
     * @param fileName string containing file path
     */
    private void saveRaceIdToFile(int raceId, String fileName) {
        List<Integer> raceIds = readRaceIdsFromFile(fileName);
        raceIds.add(raceId);
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            outputStream.writeObject(raceIds);
        } catch (IOException e) {
            System.out.println("Error saving race ID to file: " + e.getMessage());
        }
    }
}
