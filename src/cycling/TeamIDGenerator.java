package cycling;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class generates the next teamId
 */
public class TeamIDGenerator {
    private String teamIdFileName;

    /**
     * Contructor holds the filename
     * @param teamIdFileName string containing file path
     */
    public TeamIDGenerator(String teamIdFileName) {
        // attribute containing file name
        this.teamIdFileName = teamIdFileName;
    }

    /**
     * Generates the next team id
     * @return teamId as an int
     */
    public int generateNextTeamId() {
        List<Integer> teamIds = readTeamIdsFromFile(teamIdFileName); // reads contents of file
        // if file is empty, set to 0, if not get integer for last index
        int lastTeamId = teamIds.isEmpty() ? 0 : teamIds.get(teamIds.size() - 1);
        int nextTeamId = lastTeamId + 1; // adds one, hence if teamIds is empty then first id is 1
        // serialise to file
        saveTeamIdToFile(nextTeamId, teamIdFileName);
        return nextTeamId;
    }

    /**
     * Deserialises contents from file and casts it to a list of integers
     * @param fileName string containing file path
     * @return list of teamIds (as List<Integer>)
     */
    @SuppressWarnings("unchecked")
    private List<Integer> readTeamIdsFromFile(String fileName) {
        // deserialises from file
        List<Integer> teamIds = new ArrayList<>();// new arrayList is made incase deserialising fails
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(fileName))) {
            teamIds = (List<Integer>) inputStream.readObject();
            // catches serialize exception
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading team IDs from file: " + e.getMessage());
        }
        return teamIds;
    }

    /**
     * Serialises to file specified and overrides anything inside the file
     * 
     * @param teamId integer representing team identifier
     * @param fileName string containing file path
     */
    private void saveTeamIdToFile(int teamId, String fileName) {
        List<Integer> teamIds = readTeamIdsFromFile(fileName);
        // adds new id to list of ids (Integer)
        teamIds.add(teamId);
        // serialises to res/Teams.ser
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            // overrides previous content with new content
            outputStream.writeObject(teamIds);
        } catch (IOException e) {
            System.out.println("Error saving team ID to file: " + e.getMessage());
        }
    }
}
