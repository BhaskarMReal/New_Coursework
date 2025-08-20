
package cycling;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * This class is used to store the method for erasing instance of MiniCyclingPortal
 */
public class eraseCyclingPortal{
    /**
     * Method erases the instance of MiniCyclingPortal by setting contents to empty
     */
    public static void eraseMiniCyclingPortal() {
        try {
            // serialising to override previous state with empty data structures
            SerializeUtil.serializeObject(new ArrayList<Team>(), "res/Teams.ser");
            SerializeUtil.serializeObject(new ArrayList<Rider>(), "res/Riders.ser");
            SerializeUtil.serializeObject(new ArrayList<Integer>(), "res/RiderID.ser");
            SerializeUtil.serializeObject(new ArrayList<Stage>(), "res/Stages.ser");
            SerializeUtil.serializeObject(new ArrayList<Integer>(), "res/StageID.ser");
            SerializeUtil.serializeObject(new ArrayList<Race>(), "res/Races.ser");
            SerializeUtil.serializeObject(new ArrayList<Checkpoint>(), "res/Checkpoints.ser");
            SerializeUtil.serializeObject(new ArrayList<Integer>(), "res/CheckpointID.ser");
            SerializeUtil.serializeObject(new ArrayList<Integer>(), "res/TeamID.ser");
            SerializeUtil.serializeObject(new ArrayList<Integer>(), "res/RaceID.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, LocalTime[]>>(), "res/RiderResults.ser");
            SerializeUtil.serializeObject(new LinkedHashMap<Integer, List<Integer>>(), "res/RaceStageMap.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, LocalTime>>(), "res/ElapsedTimes.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, LocalTime>>(), "res/AdjustedElapsedTimes.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, int[]>(), "res/RiderRankMap.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, LocalTime[]>(), "res/SortedAdjustedElapsedTimes.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, Integer>>(), "res/PointStagePoints.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, Integer>>(), "res/MountainStagePoints.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, LocalTime[]>(), "res/TotalAdjustedTimes.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>(), "res/PointStageResultsForRace.ser");
            SerializeUtil.serializeObject(new HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>(), "res/MountainStagePointsInRace.ser");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}