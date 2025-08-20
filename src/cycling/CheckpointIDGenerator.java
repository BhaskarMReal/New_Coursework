package cycling;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class generates the next checkpointId
 */
public class CheckpointIDGenerator {
    private String checkpointIdFileName;

    /**
     * Constructor holds the filename 
     * 
     * @param checkpointIdFileName string containing file path
     */
    public CheckpointIDGenerator(String checkpointIdFileName) {
        this.checkpointIdFileName = checkpointIdFileName;
    }

    /**
     * Generates the next checkpoint id 
     * 
     * @return checkpointId as an int
     */
    public int generateNextCheckpointId() {
        // same as TeamIDGenerator
        List<Integer> checkpointIds = readCheckpointIdsFromFile(checkpointIdFileName);
        int lastCheckpointId = checkpointIds.isEmpty() ? 0 : checkpointIds.get(checkpointIds.size() - 1);
        int nextCheckpointId = lastCheckpointId + 1;
        saveCheckpointIdToFile(nextCheckpointId, checkpointIdFileName);
        return nextCheckpointId;
    }

    /**
     * Deserialises contents from file and casts it to a list of integers
     * 
     * @param fileName string containing file path
     * @return list of checkpointIds (as List<Integer>)
     */
    @SuppressWarnings("unchecked")
    private List<Integer> readCheckpointIdsFromFile(String fileName) {
        List<Integer> checkpointIds = new ArrayList<>();
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(fileName))) {
            checkpointIds = (List<Integer>) inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading checkpoint IDs from file: " + e.getMessage());
        }
        return checkpointIds;
    }

    /**
     * Serialises to file specified and overrides anything inside the file
     * 
     * @param checkpointId integer representing rider identifier
     * @param fileName string containing file path
     */
    private void saveCheckpointIdToFile(int checkpointId, String fileName) {
        List<Integer> checkpointIds = readCheckpointIdsFromFile(fileName);
        checkpointIds.add(checkpointId);
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            outputStream.writeObject(checkpointIds);
        } catch (IOException e) {
            System.out.println("Error saving checkpoint ID to file: " + e.getMessage());
        }
    }
}
