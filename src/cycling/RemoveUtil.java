package cycling;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * This class holds the methods and fields with the purpose of removing data from files
 */
public class RemoveUtil implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Method removes checkpoints by their stageId
     * 
     * @param stageId integer representing stage identifier
     */
    public static void removeCheckpointsByStageId(int stageId) {
        // deserialies checkpoints
        final String checkpointFile = "res/Checkpoints.ser";
        try {
            List<Checkpoint> checkpoints = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFile);

            // take away checkpoints related to the given stageid
            Iterator<Checkpoint> iterator = checkpoints.iterator();
            while (iterator.hasNext()) {
                Checkpoint checkpoint = iterator.next();
                if (checkpoint.getStageId() == stageId) {
                    iterator.remove();
                }
            }

            // serialise updated checkpoints
            SerializeUtil.serializeObject(checkpoints, checkpointFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Removes stage from the LinkedHashMap which holds association between raceId and their stageIds
     * @param stageId integer representing stage identifier
     */
    public static void removeStageFromRaceStageMap(int stageId) {
        // derserialise
        final String raceStageMapFile = "res/RaceStageMap.ser";

        try {
            LinkedHashMap<Integer, List<Integer>> raceStageMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
                    .deserializeObject(raceStageMapFile);

            // take out stage by the mapping
            Iterator<Map.Entry<Integer, List<Integer>>> iterator = raceStageMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Integer, List<Integer>> entry = iterator.next();
                List<Integer> stageList = entry.getValue();
                if (stageList.contains(stageId)) {
                    stageList.remove(Integer.valueOf(stageId));
                }
            }

            // serialise update
            SerializeUtil.serializeObject(raceStageMap, raceStageMapFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deletes the rider results for a stage
     * 
     * @param stageId integer representing stage identifier
     * @throws IDNotRecognisedException if stageId is not recognised
     */
    public static void deleteRiderResultsInStage(int stageId) throws IDNotRecognisedException {
        // deserialisse list of riders results
        HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsMap = null;
        final String riderResultsFileName = "res/RiderResults.ser";
        try {
            riderResultsMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
                    .deserializeObject(riderResultsFileName);
        } catch (Exception e) { // all exceptions linked with serialisation and deserialsation is handled in
                                // SerializeUtil
            e.printStackTrace();
        }

        // checking existence for riderid and stageid
        if (!riderResultsMap.containsKey(stageId)) {
            throw new IDNotRecognisedException("Stage ID not recognised");
        }

        // removes the riders results
        HashMap<Integer, LocalTime[]> riderIdResultsForStage = riderResultsMap.get(stageId);
        List<Integer> riderIds = new ArrayList<>(riderIdResultsForStage.keySet());

        for (Integer riderId : riderIds) {
            for (Iterator<Map.Entry<Integer, LocalTime[]>> it = riderIdResultsForStage.entrySet().iterator(); it
                    .hasNext();) {
                Map.Entry<Integer, LocalTime[]> entry = it.next();
                if (entry.getKey() == riderId) {
                    it.remove();
                }
            }
        }
        // serialises update
        try {
            SerializeUtil.serializeObject(riderResultsMap, riderResultsFileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deletes stage from all stages in file
     * 
     * @param stageId integer representing stage identifier
     */
    public static void deleteStageInStages(int stageId) {
        final String stageFile = "res/Stages.ser";
        try {
            // deserialises all stages from file
            List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFile);
            // creates an iterator so the changes that are made (remove) is also reflected
            // in the list
            Iterator<Stage> it = stages.iterator();
            for (Stage stage : stages) {
                if (stage.getStageId() == stageId) {
                    it.remove();
                }
            }

            SerializeUtil.serializeObject(stages, stageFile);

        } catch (IOException e) {
            e.getMessage();
        }
    }

    /**
     * Removes a rider by their riderId
     * 
     * @param riderId integer representing rider identifier
     */
    public static void removeRiderByRiderId(int riderId) {
        final String riderFile = "res/Riders.ser";
        List<Rider> riders = null;
        try {
            riders = (List<Rider>) SerializeUtil.deserializeObject(riderFile);
        } catch (Exception e) {
            e.getMessage();
        }

        Iterator<Rider> it = riders.iterator();
        // iterator to remove rider that has the same riderId as the current iterated
        // value
        while (it.hasNext()) {
            Rider compareRiderId = it.next();
            if (compareRiderId.getRiderId() == riderId) {
                it.remove();
            }
        }

        try {
            SerializeUtil.serializeObject(riders, riderFile);
        } catch (IOException e) {
            e.getMessage();
            System.out.println("Serialisation of riders back into file has failed");
        }

    }

    /**
     * Removes rider results for a rider
     * 
     * @param riderId integer representing riderId identifier
     */
    public static void removeRiderResultsByRiderId(int riderId) {
        // sets hashmap to null to later deserialise
        HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsMap = null;
        final String riderResultsFileName = "res/RiderResults.ser";

        try {
            riderResultsMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
                    .deserializeObject(riderResultsFileName);
        } catch (Exception e) { // all exceptions linked with serialisation and deserialsation is handled in
                                // SerializeUtil
            e.printStackTrace();
        }

        // iterates through every key-pair in the hashmap
        for (Map.Entry<Integer, HashMap<Integer, LocalTime[]>> entry : riderResultsMap.entrySet()) {
            HashMap<Integer, LocalTime[]> innerHashMap = entry.getValue();
            // set iterator to key-pair of innerHashMap to iterate through
            Iterator<Map.Entry<Integer, LocalTime[]>> it = innerHashMap.entrySet().iterator();
            // while there is a next index value
            while (it.hasNext()) {
                // sets entryTwo to HashMap of the next key pair values
                Map.Entry<Integer, LocalTime[]> entryTwo = (Map.Entry<Integer, LocalTime[]>) it.next();
                if (entryTwo.getKey() == riderId) {
                    // if the riderId is the same then remove it
                    it.remove();
                }
            }
            try {
                // serialise updated hashmap
                SerializeUtil.serializeObject(riderResultsMap, riderResultsFileName);

            } catch (IOException e) {
                e.getMessage();
                System.out.println("Error occurred while serialising new rider results HashMap");
            }

        }

    }

    /**
     * Removes race results for a rider
     * 
     * @param filename string containg file path
     * @param riderId itneger representing rider identifier
     */
    @SuppressWarnings("unchecked")
    public static void removeRaceResultsForRiderId(String filename, int riderId) {
        HashMap<Integer, HashMap<Integer,Integer>> pointStagePointsMap = (HashMap<Integer, HashMap<Integer,Integer>>) SerializeUtil.deserializeObject(filename);
        for (Map.Entry<Integer, HashMap<Integer, Integer>> entry : pointStagePointsMap.entrySet()) {
            HashMap<Integer, Integer> toGetRiderPointsRemoved = entry.getValue();
            Iterator<Map.Entry<Integer, Integer>> it = toGetRiderPointsRemoved.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Integer, Integer> removeRiderId = it.next();
                if (removeRiderId.getKey() == riderId) {
                    it.remove();
                }

            }
        }
        try {
            SerializeUtil.serializeObject(pointStagePointsMap, filename);
        } catch (IOException e) {
            e.getMessage();
            System.out.println("Points removed from stage for: " + riderId);
        }
        
    }

    /**
     * Removes the race results for a race
     * 
     * @param filename string containing file path
     * @param riderId integer representing rider identifier
     */
    @SuppressWarnings("unchecked")
    public static void removeRaceResultsForRaceForRiderId(String filename, int riderId) {
        HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> pointStagePointsInRaceMap = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil.deserializeObject(filename);

        for (Map.Entry<Integer, HashMap<Integer, HashMap<Integer, Integer>>> entry : pointStagePointsInRaceMap.entrySet()) {
            HashMap<Integer, HashMap<Integer, Integer>> pointStagePointsInStage = entry.getValue();
            for (Map.Entry<Integer, HashMap<Integer, Integer>> entryTwo : pointStagePointsInStage.entrySet()) {
                HashMap<Integer, Integer> pointStageInStageForRider = entryTwo.getValue();
                Iterator<Map.Entry<Integer, Integer>> it = pointStageInStageForRider.entrySet().iterator();
                for (it.next(); it.hasNext();) {
                    Map.Entry<Integer, Integer> checkRiderId = it.next();
                    if (checkRiderId.getKey() == riderId) {
                        it.remove();
                    }
                }
            }
        } 
        
        try {
            SerializeUtil.serializeObject(pointStagePointsInRaceMap, filename);
        } catch (Exception e) {
            e.getMessage();
            System.out.println("Error has occurred in removeRacResultsForRaceForRiderId");
        }
        

    }
}
