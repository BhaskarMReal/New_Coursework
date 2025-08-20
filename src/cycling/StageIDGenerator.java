package cycling;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class generates the next riderId
 */
public class StageIDGenerator {
    private String stageIdFileName;

    /**
     * Constructor holds the filename 
     * 
     * @param stageIdFileName string containig file path
     */
    public StageIDGenerator(String stageIdFileName) {
        this.stageIdFileName = stageIdFileName;
    }

     /**
     * Generates the next stage identifier
     * 
     * @return stageId as an int
     */
    public int generateNextStageId() {
        List<Integer> stageIds = readStageIdsFromFile(stageIdFileName);
        // checks if stageIds is empty and if so then it sets lastStageId to 0
        // then if it not empty then it gets the integer for the last index in list
        int lastStageId = stageIds.isEmpty() ? 0 : stageIds.get(stageIds.size() - 1);
        int nextStageId = lastStageId + 1;
        saveStageIdToFile(nextStageId, stageIdFileName);
        return nextStageId;
    }

     /**
     * Deserialises contents from file and casts it to a list of integers
     * 
     * @param fileName string containing file path
     * @return list of stageIds (as List<Integer>)
     */
    private List<Integer> readStageIdsFromFile(String fileName) {
        // deserialises from file
        List<Integer> stageIds = new ArrayList<>();
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(fileName))) {
            stageIds = (List<Integer>) inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading stage IDs from file: " + e.getMessage());
        }
        return stageIds;
    }

    /**
     * Serialises to file specified and overrides anything inside the file
     * 
     * @param stageId integer represting stage identifier
     * @param fileName string containing file path
     */
    private void saveStageIdToFile(int stageId, String fileName) {
        // serialises to file
        List<Integer> stageIds = readStageIdsFromFile(fileName);
        stageIds.add(stageId);
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            outputStream.writeObject(stageIds);
        } catch (IOException e) {
            System.out.println("Error saving stage ID to file: " + e.getMessage());
        }
    }
}
