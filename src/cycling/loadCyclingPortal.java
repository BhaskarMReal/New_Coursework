package cycling;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.time.LocalTime;
import java.util.List;

/**
 * 
 */
public class loadCyclingPortal {
    /**
     * Method loads contents from specified file, gets contents out and serialises (overrides) to relevant files
     * @param filename string contains file path
     * @throws IOException
     */
    @SuppressWarnings("unchecked")
    public static void loadMiniCyclingPortal(String filename) throws IOException {
        try {
            // deserialise the savedSate of MiniCyclingPortal and retrives indivdual state data thats stored in the over arching ArrayList
            ArrayList<Object> portalStateData = (ArrayList<Object>) SerializeUtil.deserializeObject(filename);
            ArrayList<Team> teamsData = (ArrayList<Team>) portalStateData.get(0);
            ArrayList<Rider> ridersData = (ArrayList<Rider>) portalStateData.get(1);
            ArrayList<Integer> riderIDData = (ArrayList<Integer>) portalStateData.get(2);
            HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsMapData = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) portalStateData.get(3);
            ArrayList<Stage> stagesData = (ArrayList<Stage>) portalStateData.get(4);
            ArrayList<Integer> stageIDData = (ArrayList<Integer>) portalStateData.get(5);
            ArrayList<Race> raceData = (ArrayList<Race>) portalStateData.get(6);
            LinkedHashMap<Integer, List<Integer>> racesStageMapData = (LinkedHashMap<Integer, List<Integer>>) portalStateData.get(7);
            ArrayList<Checkpoint> checkpointsData = (ArrayList<Checkpoint>) portalStateData.get(8);
            ArrayList<Integer> checkpointIDData = (ArrayList<Integer>) portalStateData.get(9);
            ArrayList<Integer> teamIDData = (ArrayList<Integer>) portalStateData.get(10);
            HashMap<Integer, HashMap<Integer, LocalTime>> elapsedTimesData = (HashMap<Integer, HashMap<Integer, LocalTime>>) portalStateData.get(11);
            HashMap<Integer, HashMap<Integer, LocalTime>> adjustedElapsedTimesData = (HashMap<Integer, HashMap<Integer, LocalTime>>) portalStateData.get(12);
            HashMap<Integer, int[]> ridersRankMapData = (HashMap<Integer, int[]>) portalStateData.get(13);
            HashMap<Integer, LocalTime[]> sortedAdjustedElapsedTimesData = (HashMap<Integer, LocalTime[]>) portalStateData.get(14);
            HashMap<Integer, HashMap<Integer, Integer>> pointStagePointsData = (HashMap<Integer, HashMap<Integer, Integer>>) portalStateData.get(15);
            HashMap<Integer, HashMap<Integer, Integer>> mountainStagePointsData = (HashMap<Integer, HashMap<Integer, Integer>>) portalStateData.get(16);
            HashMap<Integer, LocalTime[]> totalAdjustedTimesData = (HashMap<Integer, LocalTime[]>) portalStateData.get(17);
            HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> pointStageResultsForRaceData = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) portalStateData.get(18);
            HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> mountainStagePointsInRaceData = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) portalStateData.get(19);
            ArrayList<Integer> raceIDData = (ArrayList<Integer>) portalStateData.get(20);
            // then seriailises these individual sections back into the pre-existing files overriding the previous state
            SerializeUtil.serializeObject(teamsData, "res/Teams.ser");
            SerializeUtil.serializeObject(ridersData, "res/Riders.ser");
            SerializeUtil.serializeObject(riderIDData, "res/RiderID.ser");
            SerializeUtil.serializeObject(riderResultsMapData, "res/RiderResults.ser");
            SerializeUtil.serializeObject(stagesData, "res/Stages.ser");
            SerializeUtil.serializeObject(stageIDData, "res/StageID.ser");
            SerializeUtil.serializeObject(raceData, "res/Races.ser");
            SerializeUtil.serializeObject(racesStageMapData, "res/RaceStageMap.ser");
            SerializeUtil.serializeObject(checkpointsData, "res/Checkpoints.ser");
            SerializeUtil.serializeObject(checkpointIDData, "res/CheckpointID.ser");
            SerializeUtil.serializeObject(teamIDData, "res/TeamID.ser");
            SerializeUtil.serializeObject(elapsedTimesData, "res/ElapsedTimes.ser");
            SerializeUtil.serializeObject(adjustedElapsedTimesData, "res/AdjustedElapsedTimes.ser");
            SerializeUtil.serializeObject(ridersRankMapData, "res/RiderRankMap.ser");
            SerializeUtil.serializeObject(sortedAdjustedElapsedTimesData, "res/SortedAdjustedElapsedTimes.ser");
            SerializeUtil.serializeObject(pointStagePointsData, "res/PointStagePoints.ser");
            SerializeUtil.serializeObject(mountainStagePointsData, "res/MountainStagePoints.ser");
            SerializeUtil.serializeObject(totalAdjustedTimesData, "res/TotalAdjustedTimes.ser");
            SerializeUtil.serializeObject(pointStageResultsForRaceData, "res/PointStageResultsForRace.ser");
            SerializeUtil.serializeObject(mountainStagePointsInRaceData, "res/MountainStagePointsInRace.ser");
            SerializeUtil.serializeObject(raceIDData, "res/RaceID.ser");

        } catch (IOException e) {
            throw new IOException("Error occurred when loading data from file!!!!!", e);
        }
    }
}
