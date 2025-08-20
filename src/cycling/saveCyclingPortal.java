package cycling;

import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
/**
 * This class is used to store the method to save the state of MiniCyclingPortal
 */
public class saveCyclingPortal {
    /** Deserialises files that reperesnt state of MiniCyclingPortal and stores each inside master file containg an ArrayList of the saved state
     * 
     * @param filename string containing file path
     * @throws IOException
     */
    @SuppressWarnings("unchecked")
    public static void saveCyclingPortal(String filename) throws IOException {
        // deserialises individual file states
        try {
            ArrayList<Team> teamsData = (ArrayList<Team>) SerializeUtil.deserializeObject("res/Teams.ser");
            ArrayList<Rider> ridersData = (ArrayList<Rider>) SerializeUtil.deserializeObject("res/Riders.ser");
            ArrayList<Integer> riderIDData = (ArrayList<Integer>) SerializeUtil.deserializeObject("res/RiderID.ser");
            HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsMapData = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
                    .deserializeObject("res/RiderResults.ser");
            ArrayList<Stage> stagesData = (ArrayList<Stage>) SerializeUtil.deserializeObject("res/Stages.ser");
            ArrayList<Integer> stageIDData = (ArrayList<Integer>) SerializeUtil.deserializeObject("res/StageID.ser");
            ArrayList<Race> raceData = (ArrayList<Race>) SerializeUtil.deserializeObject("res/Races.ser");
            LinkedHashMap<Integer, List<Integer>> racesStageMapData = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
                    .deserializeObject("res/RaceStageMap.ser");
            ArrayList<Checkpoint> checkpointsData = (ArrayList<Checkpoint>) SerializeUtil
                    .deserializeObject("res/Checkpoints.ser");
            ArrayList<Integer> checkpointIDData = (ArrayList<Integer>) SerializeUtil
                    .deserializeObject("res/CheckpointID.ser");
            ArrayList<Integer> teamIDData = (ArrayList<Integer>) SerializeUtil.deserializeObject("res/TeamID.ser");
            HashMap<Integer, HashMap<Integer, LocalTime>> elapsedTimesData = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
                    .deserializeObject("res/ElapsedTimes.ser");
            HashMap<Integer, HashMap<Integer, LocalTime>> adjustedElapsedTimesData = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
                    .deserializeObject("res/AdjustedElapsedTimes.ser");
            HashMap<Integer, int[]> ridersRankMapData = (HashMap<Integer, int[]>) SerializeUtil
                    .deserializeObject("res/RiderRankMap.ser");
            HashMap<Integer, LocalTime[]> sortedAdjustedElapsedTimesData = (HashMap<Integer, LocalTime[]>) SerializeUtil
                    .deserializeObject("res/SortedAdjustedElapsedTimes.ser");
            HashMap<Integer, HashMap<Integer, Integer>> pointStagePointsData = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
                    .deserializeObject("res/PointStagePoints.ser");
            HashMap<Integer, HashMap<Integer, Integer>> mountainStagePointsData = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
                    .deserializeObject("res/MountainStagePoints.ser");
            HashMap<Integer, LocalTime[]> totalAdjustedTimesData = (HashMap<Integer, LocalTime[]>) SerializeUtil
                    .deserializeObject("res/TotalAdjustedTimes.ser");
            HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> pointStageResultsForRaceData = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
                    .deserializeObject("res/PointStageResultsForRace.ser");
            HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> mountainStagePointsInRaceData = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
                    .deserializeObject("res/mountainStagePointsInRace.ser");
            ArrayList<Integer> raceIDData = (ArrayList<Integer>) SerializeUtil.deserializeObject("res/RaceID.ser");

            ArrayList<Object> portalStateData = new ArrayList<>();
            File savedStateFile = new File(filename);
            if (savedStateFile.exists()) {
                portalStateData = (ArrayList<Object>) SerializeUtil.deserializeObject(filename);
            }
            // adding these file states
            portalStateData.add(teamsData);
            portalStateData.add(ridersData);
            portalStateData.add(riderIDData);
            portalStateData.add(riderResultsMapData);
            portalStateData.add(stagesData);
            portalStateData.add(stageIDData);
            portalStateData.add(raceData);
            portalStateData.add(racesStageMapData);
            portalStateData.add(checkpointsData);
            portalStateData.add(checkpointIDData);
            portalStateData.add(teamIDData);
            portalStateData.add(elapsedTimesData);
            portalStateData.add(adjustedElapsedTimesData);
            portalStateData.add(ridersRankMapData);
            portalStateData.add(sortedAdjustedElapsedTimesData);
            portalStateData.add(pointStagePointsData);
            portalStateData.add(mountainStagePointsData);
            portalStateData.add(totalAdjustedTimesData);
            portalStateData.add(pointStageResultsForRaceData);
            portalStateData.add(mountainStagePointsInRaceData);
            portalStateData.add(raceIDData);

            // serialises whole strucuture
            SerializeUtil.serializeObject(portalStateData, filename);
        } catch (IOException e) {
            throw new IOException("Error occurred when saving these datas into file!!!!!", e);
        }
    }
}
