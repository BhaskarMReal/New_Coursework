package cycling;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.time.Duration;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BadCyclingPortal is a minimally compiling, but non-functioning implementor
 * of the CyclingPortal interface.
 * 
 * @author Bhaskar Madhu and Zak Salmon
 * @version 1.0
 *
 */
public class CyclingPortalImpl implements CyclingPortal {
	private static final long serialVersionUID = 1L;

	@Override
	public int[] getRaceIds() {
		String filePath = "res/RaceID.ser";
		List<Integer> raceIdsList = new ArrayList<>();

		try {
			// deserialises list of integer
			raceIdsList = (List<Integer>) SerializeUtil.deserializeObject(filePath);
		} catch (Exception e) {
			e.printStackTrace();
		}
		// converts list of integers into array of integers as required by contract
		int[] raceIds = new int[raceIdsList.size()];
		for (int i = 0; i < raceIdsList.size(); i++) {
			raceIds[i] = raceIdsList.get(i);
		}

		return raceIds;
	}

	@Override
	public int createRace(String name, String description) throws IllegalNameException, InvalidNameException {
		// default raceId incase anything in IDGenerator fails
		int nextRaceId = 1;
		String fileName = "res/RaceID.ser";
		String raceFileName = "res/Races.ser";

		try {

			List<Race> races = new ArrayList<>();

			Object racesObject = SerializeUtil.deserializeObject(raceFileName);
			// checks is the object is an instance of a list, if so casts it
			if (racesObject instanceof List) {
				races = (List<Race>) racesObject;
			}
			// checks if the race name is already in races list
			boolean nameExists = false;
			for (Race race : races) {
				if (race.getName().equals(name)) {
					nameExists = true;
					break;
				}
			}

			if (nameExists) {
				throw new IllegalNameException("Name already exists in the system");
			}

			if (name == null || name.isEmpty() || name.contains(" ") || name.length() > 30) {
				throw new InvalidNameException(
						"Example: Name is null, empty, more than 30 characters, or has white spaces");
			}

			RaceIDGenerator raceIDGenerator = new RaceIDGenerator(fileName);
			nextRaceId = raceIDGenerator.generateNextRaceId();

			Race myRace = new Race(nextRaceId, name, description, 0, 0);
			System.out.println("Race Object Created: " + myRace.toString());
			races.add(myRace);

			SerializeUtil.serializeObject(races, raceFileName);

		} catch (IllegalNameException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return nextRaceId;
	}

	@Override
	public String viewRaceDetails(int raceId) throws IDNotRecognisedException {
		String raceFilePath = "res/Races.ser";
		try {
			List<Race> races = (List<Race>) SerializeUtil.deserializeObject(raceFilePath);
			// checks if the raceId exists
			boolean raceIdExists = false;
			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					raceIdExists = true;
					break;
				}
			}
			// throws error if it doesn't exist in races
			if (!raceIdExists) {
				throw new IDNotRecognisedException("ID Not Recognised");
			}
			// uses override for toString method to output it in suitable format
			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					return race.toString();
				}
			}
		} catch (Exception e) {
			// prints the backtrace to work out any issues in debug stage
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public void removeRaceById(int raceId) throws IDNotRecognisedException {

		String raceStageMapFile = "res/RaceStageMap.ser";
		String raceFile = "res/Races.ser";
		try {
			// deserialises linkedHashMap
			LinkedHashMap<Integer, List<Integer>> raceStageHashMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFile);
			List<Integer> stageIds = raceStageHashMap.get(raceId); // gets list of stageIds associated with raceId
			// if raceId is not in linkedHashMap then throw exception
			if (!raceStageHashMap.containsKey(raceId)) {
				throw new IDNotRecognisedException("Race ID does not match any in system");
			}

			// uses remove methods from RemoveUtil to delete rider results and checkpoints
			// associated with stageId
			for (Integer stageId : stageIds) {
				RemoveUtil.deleteRiderResultsInStage(stageId);
				RemoveUtil.removeCheckpointsByStageId(stageId);
			}
			// does the same for stageId in raceStageHashMap and removes stage object in the
			// Stages.ser file
			for (Integer stageId : stageIds) {
				RemoveUtil.removeStageFromRaceStageMap(stageId);
				RemoveUtil.deleteStageInStages(stageId);
			}
			// iterates through hash map to remove the raceId from the keys after removing
			// the stageIds
			for (Iterator<Map.Entry<Integer, List<Integer>>> it = raceStageHashMap.entrySet().iterator(); it
					.hasNext();) {

				Map.Entry<Integer, List<Integer>> entry = it.next();
				if (entry.getKey() == raceId) {
					it.remove();
				}
			}
			// removes race from races.ser
			List<Race> races = (List<Race>) SerializeUtil.deserializeObject(raceFile);
			Iterator<Race> iterateRace = races.iterator();
			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					iterateRace.remove();
				}
			}
			// serialises the remaining data as the rest is done within the methods inside
			// RemoveUtil
			SerializeUtil.serializeObject(races, raceFile);

			SerializeUtil.serializeObject(raceStageHashMap, raceStageMapFile);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@Override
	public int getNumberOfStages(int raceId) throws IDNotRecognisedException {
		int numberOfStages = 0;
		String raceFileName = "res/Races.ser";
		try {
			List<Race> races = (List<Race>) SerializeUtil.deserializeObject(raceFileName);
			// checks if race Id exists
			boolean raceIdExists = false;
			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					raceIdExists = true;
					break;
				}
			}
			// throws exception if it doesn't
			if (!raceIdExists) {
				throw new IDNotRecognisedException("ID Not Recognised");
			}

			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					return race.getNumberOfStages();
				}
			}
		} catch (Exception e) {
			System.out.println("An error has occurred while retrieving the number of stages: " + e.getMessage());
		}
		return numberOfStages;
	}

	@Override
	public int addStageToRace(int raceId, String stageName, String description, double length, LocalDateTime startTime,
			StageType type)
			throws IDNotRecognisedException, IllegalNameException, InvalidNameException, InvalidLengthException {
		int stageId = 1;
		String fileName = "res/StageID.ser";
		String stageFileName = "res/Stages.ser";
		String raceFileName = "res/Races.ser";
		String RaceStageMapFileName = "res/RaceStageMap.ser";

		try {
			List<Race> raceList = (List<Race>) SerializeUtil.deserializeObject(raceFileName);
			// checks if raceId exists
			boolean raceIdExists = false;
			for (Race race : raceList) {
				System.out.println(race);
				if (race.getRaceId() == raceId) {
					raceIdExists = true;
					break;
				}
			}
			// if it does not then throw exception
			if (!raceIdExists) {
				throw new IDNotRecognisedException("Race ID not recognised");
			}
			// makes new stages list
			List<Stage> stages = new ArrayList<>();
			// deserialises stages object
			Object stagesObject = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			// if instance of list then cast to list of stage object
			if (stagesObject instanceof List) {
				stages = (List<Stage>) stagesObject;
			}
			// checks if name exists in any stage in stages
			boolean nameExists = false;
			for (Stage stage : stages) {
				if (stage.getStageName().equals(stageName)) {
					nameExists = true;
					break;
				}
			}
			// if it does then throw exception
			if (nameExists) {
				throw new InvalidNameException("Stage Name already exists in the system");
			}
			// checks if stage name is null, empty, the length exceeds 30 and if there are
			// any whitespaces, || is logical OR
			if (stageName == null || stageName.isEmpty() || stageName.length() > 30 || stageName.contains(" ")) {
				// if any conditions trigger then exception is thrown
				throw new InvalidNameException(
						"Stage Name is either null, empty more than 30 characters or has white spaces");
			}
			// checks if length is less than 5 and if it is then exception is thrown
			if (length < 5.0) {
				throw new InvalidLengthException("Stage Length too short");
			}
			// id generator for stageId
			StageIDGenerator stageIDGenerator = new StageIDGenerator(fileName);
			// generates the new stageId
			stageId = stageIDGenerator.generateNextStageId();
			// new list of checkpointId is initialised as empty
			List<Integer> checkpoints = new ArrayList<>();
			// Stage object created
			Stage myStage = new Stage(stageId, stageName, description, length, startTime, StageType.FLAT, checkpoints,
					StageState.Stage_Created);

			// increment from race numberofstages by 1 and add new length to old length of
			// race
			Race updatedRace = null;
			try {
				// raceList = (List<Race>) SerializeUtil.deserializeObject(raceFileName);
				boolean raceExists = false;
				for (Race race : raceList) {
					if (race.getRaceId() == raceId) {
						raceExists = true;
						updatedRace = race;
						break;
					}
				}
				// Updates race with new number of stages and new total length
				if (raceExists && updatedRace != null) {
					updatedRace.setNumberOfStages(updatedRace.getNumberOfStages() + 1);
					updatedRace.setTotalLength(updatedRace.getTotalLength() + length);
					SerializeUtil.serializeObject(raceList, raceFileName);
				}
			} catch (IOException e) {
				System.out.println("Error reading races to raceList: " + e.getMessage());
			}
			// adds new stage to list of stages
			stages.add(myStage);

			SerializeUtil.serializeObject(stages, stageFileName);

			LinkedHashMap<Integer, List<Integer>> RaceStageMap = null;
			try {
				// deserialises raceStageMap, linked hashmap containing raceId and its stageIds
				RaceStageMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
						.deserializeObject(RaceStageMapFileName);
			} catch (Exception e) {
				System.out.println("Exception occurred while deserializing: " + e.getMessage());
			}
			// if it is empty then make a new linked hash map
			if (RaceStageMap == null) {
				RaceStageMap = new LinkedHashMap<>();
			}
			// get stageIds, given raceId and if there are none then make a new arrayList
			List<Integer> stageIds = RaceStageMap.getOrDefault(raceId, new ArrayList<>());
			stageIds.add(stageId);
			// add to hashmap
			RaceStageMap.put(raceId, stageIds);

			try {
				// serialise hashmap into file
				SerializeUtil.serializeObject(RaceStageMap, RaceStageMapFileName);
			} catch (IOException e) {
				System.out.println("Exception occurred while serializing: " + e.getMessage());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return stageId;
	}

	@Override
	public int[] getRaceStages(int raceId) throws IDNotRecognisedException {
		// new array  made in accordance with the return type of method
		int[] listOfStageIds = new int[0];
		String raceFileName = "res/Races.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";

		List<Integer> tempListOfStageIds = null;
		try {
			// checks is the race exists
			List<Race> raceList = (List<Race>) SerializeUtil.deserializeObject(raceFileName);
			boolean raceExists = false;
			for (Race race : raceList) {
				if (race.getRaceId() == raceId) {
					raceExists = true;
					break;
				}
			}
			// if it doesn't then throw exception
			if (!raceExists) {
				throw new IDNotRecognisedException("Race ID not recognised");
			}
			// deserialise 
			LinkedHashMap<Integer, List<Integer>> RaceStageMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			// checks if it contains raceId
			if (RaceStageMap.containsKey(raceId)) {
				// get the list of stageIds
				tempListOfStageIds = RaceStageMap.get(raceId);
				// convert list of integer to array of integer
				listOfStageIds = new int[tempListOfStageIds.size()];
				for (int i = 0; i < tempListOfStageIds.size(); i++) {
					listOfStageIds[i] = tempListOfStageIds.get(i);
				}
			} else {
				listOfStageIds = new int[0];
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}

		return listOfStageIds;
	}

	@Override
	public double getStageLength(int stageId) throws IDNotRecognisedException {
		String stageIdFileName = "res/StageID.ser";
		double stageLength = 0;
		String stageFileName = "res/Stages.ser";

		List<Integer> stageIds = (List<Integer>) SerializeUtil.deserializeObject(stageIdFileName);
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		try {
			// checks if stageId is present in stageIds list (gotten from file)
			boolean idExists = false;
			for (int stageIdIter : stageIds) {
				if (stageIdIter == stageId) {
					idExists = true;
					break;
				}
			}
			// if stageId doesn't exist then throw exception
			if (!idExists) {
				throw new IDNotRecognisedException("Stage ID is not recognised");
			}
			// gets stage length for stageId
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageLength = stage.getLength();
				}
			}

		} catch (Exception e) {
			System.out.println("An error has occurred: " + e.getMessage());
		}

		return stageLength;
	}

	@Override
	public void removeStageById(int stageId) throws IDNotRecognisedException {
		String stageFileName = "res/Stages.ser";
		try {
			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			// throws exception if stageId does not match
			boolean isStageIdValid = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					isStageIdValid = true;
				}
			}
			// if stageId doesn't exist then throw exception
			if (!isStageIdValid) {
				throw new IDNotRecognisedException("Stage ID does not match any in system");
			}
			// utilise methods in RemoveUtil to delete rider results, checkpoints, stageId from racestagemap and stage from stages
			RemoveUtil.deleteRiderResultsInStage(stageId);
			RemoveUtil.removeCheckpointsByStageId(stageId);
			RemoveUtil.removeStageFromRaceStageMap(stageId);
			RemoveUtil.deleteStageInStages(stageId);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@Override
	public int addCategorizedClimbToStage(int stageId, Double location, CheckpointType type, Double averageGradient,
			Double length) throws IDNotRecognisedException, InvalidLocationException, InvalidStageStateException,
			InvalidStageTypeException {

		String stageFileName = "res/Stages.ser";
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		String checkpointIdFileName = "res/CheckpointID.ser";
		String checkpointFileName = "res/Checkpoints.ser";
		int checkpointId = 1;
		try {

			// IDNotRecognised - if stageId doesnt match
			boolean stageIdMatch = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdMatch = true;
					break;
				}
			}

			if (!stageIdMatch) {
				throw new IDNotRecognisedException("ID Not Recognised");
			}

			// InvalidLocationException - if location is out of bounds of stage length
			// Less than 0 or more than length

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if ((stage.getLength() < 0) || (stage.getLength() < location)) {
						throw new InvalidLocationException("Invalid Location: out of bounds");
					}
				}
			}

			// InvalidStageStateException - if stage is waiting for reuslts

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if (stage.getStageState() == StageState.Wait_For_Results) {
						throw new InvalidStageStateException("Stage is \"waiting for results\"");
					}
				}
			}

			// InvalidStageType - Time-Trial (StageType.TT) cannot have checkpoints
			StageType stageType = null;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageType = stage.getType();
					break;
				}
			}

			if (StageType.TT == stageType) {
				throw new InvalidStageTypeException("Time-Trial cannot have any checkpoints");
			}

			// create new checkpoint class containing checkpointId,
			
			CheckpointIDGenerator checkpointIdGenerator = new CheckpointIDGenerator(checkpointIdFileName);
			checkpointId = checkpointIdGenerator.generateNextCheckpointId();

			Checkpoint myCheckpoint = new Checkpoint(checkpointId, stageId, type, location, averageGradient);

			// adds id to list of checkpoints in stage
			Stage updatedStage = null;
			boolean stageExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageExists = true;
					updatedStage = stage;
					break;
				}
			}

			List<Integer> checkpoints = new ArrayList<>();
			if ((stageExists) && (updatedStage != null)) {
				checkpoints = updatedStage.getCheckpoints();
				checkpoints.add(checkpointId);
				updatedStage.setCheckpoints(checkpoints);
				SerializeUtil.serializeObject(stages, stageFileName);
			}

			List<Checkpoint> checkpointsList = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFileName);
			// add new checkpoint to list of checkpoint objects
			checkpointsList.add(myCheckpoint);
			// serialise to file
			SerializeUtil.serializeObject(checkpointsList, checkpointFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return checkpointId;
	}

	@Override
	public int addIntermediateSprintToStage(int stageId, double location) throws IDNotRecognisedException,
			InvalidLocationException, InvalidStageStateException, InvalidStageTypeException {

		int checkpointId = 0;
		String stageFileName = "res/Stages.ser";
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		String checkpointIdFileName = "res/CheckpointID.ser";
		String checkpointFileName = "res/Checkpoints.ser";

		try {
			// IDNotRecognised - if stageId doesnt match
			boolean stageIdMatch = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdMatch = true;
					break;
				}
			}

			if (!stageIdMatch) {
				throw new IDNotRecognisedException("ID Not Recognised");
			}

			// InvalidLocationException - if location is out of bounds of stage length
			// Less than 0 or more than length

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if ((stage.getLength() < 0) || (stage.getLength() < location)) {
						throw new InvalidLocationException("Invalid Location: out of bounds");
					}
				}
			}

			// InvalidStageStateException - if stage is waiting for reuslts

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if (stage.getStageState() == StageState.Wait_For_Results) {
						throw new InvalidStageStateException("Stage is \"waiting for results\"");
					}
				}
			}

			// InvalidStageType - Time-Trial (StageType.TT) cannot have checkpoints
			StageType stageType = null;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageType = stage.getType();
					break;
				}
			}

			if (StageType.TT == stageType) {
				throw new InvalidStageTypeException("Time-Trial cannot have any checkpoints");
			}

			CheckpointIDGenerator checkpointIdGenerator = new CheckpointIDGenerator(checkpointIdFileName);
			checkpointId = checkpointIdGenerator.generateNextCheckpointId();

			// set type to SPRINT, averageGradient not specified so 0
			Checkpoint myCheckpoint = new Checkpoint(checkpointId, stageId, CheckpointType.SPRINT, location, 0);

			// adds id to list of checkpoints in stage
			Stage updatedStage = null;
			boolean stageExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageExists = true;
					updatedStage = stage;
					break;
				}
			}
			// updates checkpoint list in stage 
			List<Integer> checkpoints = new ArrayList<>();
			if ((stageExists) && (updatedStage != null)) {
				checkpoints = updatedStage.getCheckpoints();
				checkpoints.add(checkpointId);
				updatedStage.setCheckpoints(checkpoints);
				SerializeUtil.serializeObject(stages, stageFileName);
			}

			List<Checkpoint> checkpointsList = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFileName);

			checkpointsList.add(myCheckpoint);
			SerializeUtil.serializeObject(checkpointsList, checkpointFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return checkpointId;
	}

	@Override
	public void removeCheckpoint(int checkpointId) throws IDNotRecognisedException, InvalidStageStateException {
		String checkpointFileName = "res/Checkpoints.ser";
		String stageFileName = "res/Stages.ser";
		// deserialises stages and checkpoints
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		List<Checkpoint> checkpoints = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFileName);
		try {
			// checks if checkpoint exists using checkpointId, if it does not then throw exception
			boolean checkpointExists = false;
			for (Checkpoint checkpoint : checkpoints) {
				if (checkpoint.getCheckpointId() == checkpointId) {
					checkpointExists = true;
					break;
				}
			}

			if (!checkpointExists) {
				throw new IDNotRecognisedException("Checkpoint ID does not match any within the system");
			}

			// gets stageId for given checkpointId
			int stageId = 0;
			for (Checkpoint checkpoint : checkpoints) {
				if (checkpoint.getCheckpointId() == checkpointId) {
					stageId = checkpoint.getStageId();
					break;
				}
			}

			StageState stageState = null;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageState = stage.getStageState();
					break;
				}
			}

			if (stageState == StageState.Wait_For_Results) {
				throw new InvalidStageStateException("Stage State is \"waiting for results\"");
			}

			// to remove checkpoint, use checkpointId to remove specific checkpoint from
			// checkpoints.ser
			// then go into checkpoint using checkpointId to get the stageId
			// go into stage and remove checkpointid from list of checkpointIds
			// no return as void is in use

			Iterator<Checkpoint> iterate = checkpoints.iterator();
			while (iterate.hasNext()) {
				Checkpoint checkpoint = iterate.next();
				if (checkpoint.getCheckpointId() == checkpointId) {
					iterate.remove();
					break;
				}
			}

			SerializeUtil.serializeObject(checkpoints, checkpointFileName);
			// checkpoints.ser done (removed checkpoint)

			List<Integer> checkpointIdList = new ArrayList<>();

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					checkpointIdList = stage.getCheckpoints();
					Iterator<Integer> checkpointIdIterator = checkpointIdList.iterator();
					while (checkpointIdIterator.hasNext()) {
						int nextId = checkpointIdIterator.next();
						if (nextId == checkpointId) {
							checkpointIdIterator.remove();
							break;
						}
					}
					stage.setCheckpoints(checkpointIdList);
					break;
				}
			}

			SerializeUtil.serializeObject(stages, stageFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@Override
	public void concludeStagePreparation(int stageId) throws IDNotRecognisedException, InvalidStageStateException {
		
		String stageFileName = "res/Stages.ser";
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		try {

			boolean stageIdExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdExists = true;
					break;
				}
			}

			if (!stageIdExists) {
				throw new IDNotRecognisedException("ID does not match to any stage in system");
			}
			// for each stage, if it's the same stageId, then if state is WAIT_FOR_RESULTs, so throw exception
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if (stage.getStageState() == StageState.Wait_For_Results) {
						throw new InvalidStageStateException("Stage is \"waiting for rsults\"");
					}
				}
			}
			// if it passed the exception, now set to wait for results
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stage.setStageState(StageState.Wait_For_Results);
					break;
				}
			}

			SerializeUtil.serializeObject(stages, stageFileName);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public int[] getStageCheckpoints(int stageId) throws IDNotRecognisedException {
		
		String stageFileName = "res/Stages.ser";
		List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
		int[] stageCheckpoints = {};
		try {
			boolean stageIdExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdExists = true;
					break;
				}
			}

			if (!stageIdExists) {
				throw new IDNotRecognisedException("ID does not match to any stage in system");
			}
			// for each stage in stages, if stageid is the same, get checkpoints, initialise new array with size of checkpointList
			// iterate through to get the id of the checkpoints into array;
			List<Integer> checkpointList = new ArrayList<>();
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					checkpointList = stage.getCheckpoints();
					// sets array size/length
					stageCheckpoints = new int[checkpointList.size()];
					for (int i = 0; i < checkpointList.size(); i++) {
						int checkpointId = checkpointList.get(i);
						stageCheckpoints[i] = checkpointId;
					}
					break;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return stageCheckpoints;
	}

	@Override
	public int createTeam(String name, String description) throws IllegalNameException, InvalidNameException {
		String teamIdFileName = "res/TeamID.ser";
		String teamFileName = "res/Teams.ser";
		int nextTeamId = 0;
		List<Integer> riderIds = new ArrayList<>();
		try {

			List<Team> teams = new ArrayList<>();

			Object teamsObject = SerializeUtil.deserializeObject(teamFileName);

			if (teamsObject instanceof List) {
				teams = (List<Team>) teams;
			}
			// checks if name exists for each team
			boolean nameExists = false;
			for (Team team : teams) {
				if (team.getName().equals(name)) {
					nameExists = true;
					break;
				}
			}
			// if name exists, then throw exception
			if (nameExists) {
				throw new IllegalNameException("Name already exists in the system");
			}

			if (name == null || name.isEmpty() || name.length() > 30 || name.contains(" ")) {
				throw new InvalidNameException("Invalid team name.");
			}
			// generates new team id, makes new team object, adds to teams list, then update file
			TeamIDGenerator teamIdGenerator = new TeamIDGenerator(teamIdFileName);
			nextTeamId = teamIdGenerator.generateNextTeamId();
			Team myTeam = new Team(nextTeamId, name, description, riderIds);

			teams.add(myTeam);

			SerializeUtil.serializeObject(teams, teamFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return nextTeamId;
	}

	@Override
	public void removeTeam(int teamId) throws IDNotRecognisedException {
		String teamFile = "res/Teams.ser";
		// deserialises
		List<Team> teams = (List<Team>) SerializeUtil.deserializeObject(teamFile);
		List<Integer> riderIdsInTeam = null;
		// checks if any team in teams has teamId for id
		boolean isTeamValid = false;
		for (Team team : teams) {
			if (team.getTeamId() == teamId) {
				isTeamValid = true;
			}
		}
		// if it doesn;t then throw exception
		if (!isTeamValid) {
			throw new IDNotRecognisedException("Team ID does not match any in the system");
		}
		// gets list of rider ids for teamid
		for (Team team : teams) {
			if (team.getTeamId() == teamId) {
				riderIdsInTeam = team.getListOfRiderIds();
			}
		}
		// removes rider for the rider ids
		for (Integer riderId : riderIdsInTeam) {
			removeRider(riderId);
		}
		// iterates through teams to remove the team that has id = teamId
		Iterator<Team> it = teams.iterator();

		while (it.hasNext()) {
			if (it.next().getTeamId() == teamId) {
				it.remove();
			}
		}

		try {
			SerializeUtil.serializeObject(teams, teamFile);
		} catch (IOException e) {
			e.getMessage();
			System.out.println("IOException has occurred");
		}

	}

	@Override
	public int[] getTeams() {
		String teamIdFileName = "res/TeamID.ser";
		List<Integer> teamIdsList = new ArrayList<>();
		try {
			// gets all team Id's 
			teamIdsList = (List<Integer>) SerializeUtil.deserializeObject(teamIdFileName);
		} catch (Exception e) {
			e.printStackTrace();
		}

		int[] teamIds = new int[teamIdsList.size()];
		for (int i = 0; i < teamIdsList.size(); i++) {
			teamIds[i] = teamIdsList.get(i);
		}

		return teamIds;
	}

	
	@Override
	public int[] getTeamRiders(int teamId) throws IDNotRecognisedException {
		// A list with riders' ID
		String teamFileName = "res/Teams.ser";
		List<Integer> riders = new ArrayList<>();
		int[] riderIds = {};
		try {

			List<Team> teamsList = (List<Team>) SerializeUtil.deserializeObject(teamFileName);
			// gets the list of rider ids
			for (Team team : teamsList) { // looping through teamslist one index at a time
				int currentTeamId = team.getTeamId(); // getting teamId for current team object
				if (currentTeamId == teamId) { // only being used if current object id is same as given teamId
					riders = (List<Integer>) team.getListOfRiderIds();
					break;
				}
			}
			// convert from list to array
			riderIds = new int[riders.size()];
			for (int i = 0; i < riders.size(); i++) {
				riderIds[i] = riders.get(i);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return riderIds;
	}

	@Override
	public int createRider(int teamID, String name, int yearOfBirth)
			throws IDNotRecognisedException, IllegalArgumentException {
		String riderFileName = "res/Riders.ser";
		String riderIdFileName = "res/RiderID.ser";
		String teamFileName = "res/Teams.ser";
		int nextRiderId = 1;
		List<Rider> riders = new ArrayList<>();
		List<Team> teams = (List<Team>) SerializeUtil.deserializeObject(teamFileName);
		try {
			// checks if any team matches teamId
			boolean teamIdMatch = false;
			for (Team team : teams) {
				if (team.getTeamId() == teamID) {
					teamIdMatch = true;
					break;
				}
			}
			// if not then throw exception
			if (!teamIdMatch) {
				throw new IDNotRecognisedException("ID Not Recognised");
			}
			// if name is null, empty, or year of birth is less than 1900 throw exception
			if (name == null || name.isEmpty() || yearOfBirth < 1900) {
				throw new IllegalArgumentException("Invalid birth year or name.");
			}

			try {
				riders = (List<Rider>) SerializeUtil.deserializeObject(riderFileName);
			} catch (Exception e) {
				e.printStackTrace();
			}
			// generates next id
			RiderIDGenerator riderIdGenerator = new RiderIDGenerator(riderIdFileName);
			nextRiderId = riderIdGenerator.generateNextRiderId();
			// make new rider object and add to list of riders, then serialise
			Rider myRider = new Rider(teamID, nextRiderId, name, yearOfBirth);
			riders.add(myRider);
			SerializeUtil.serializeObject(riders, riderFileName);
			// goes through each teams and gets list of riders and then adds riderId to it
			for (Team team : teams) {
				if (team.getTeamId() == teamID) {
					List<Integer> ridersIdList = team.getListOfRiderIds();
					ridersIdList.add(nextRiderId);
					team.setListOfRidersIds(ridersIdList);
				}
			}

			SerializeUtil.serializeObject(teams, teamFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return nextRiderId;
	}

	@Override
	public void removeRider(int riderId) throws IDNotRecognisedException {
		String teamFileName = "res/Teams.ser";
		String riderFileName = "res/Riders.ser";
		String mountainStagePointsFileName = "res.MountainStagePoints.ser";
		String pointStageResultsForRaceFileName = "res/PointStageResultsForRace.ser";
		String mountainStagePointsInRaceFileName = "res/MountainStagePointsInRace.ser";
		String pointsInStageFileName = "res/PointStagePoints.ser";
		try {
			List<Rider> riders = null;
			try {
				riders = (List<Rider>) SerializeUtil.deserializeObject(riderFileName);
			} catch (Exception e) {
				e.getMessage();
			}

			for (Rider rider : riders) {
				if (rider.getRiderId() == riderId) {
					throw new IDNotRecognisedException("RiderID does not match any rider in the system");
				}
			}

			RemoveUtil.removeRiderResultsByRiderId(riderId);
			RemoveUtil.removeRiderByRiderId(riderId);
			// now team
			List<Team> teams = null;
			try {
				teams = (List<Team>) SerializeUtil.deserializeObject(teamFileName);
			} catch (Exception e) {
				e.getMessage();
				System.out.println("Deserialisation of teams has failed");
			}

			for (Team team : teams) {
				if (team.getListOfRiderIds().contains(riderId)) {
					List<Integer> riderIds = team.getListOfRiderIds();
					for (Integer riderIdInTeam : riderIds) {
						if (riderIdInTeam == riderId) {
							riderIds.remove(riderId);
						}
						team.setListOfRidersIds(riderIds);
					}
				}
			}

			SerializeUtil.serializeObject(teams, teamFileName);

			RemoveUtil.removeRaceResultsForRiderId(pointsInStageFileName, riderId);
			RemoveUtil.removeRaceResultsForRiderId(mountainStagePointsFileName, riderId);

			RemoveUtil.removeRaceResultsForRaceForRiderId(pointStageResultsForRaceFileName, riderId);
			RemoveUtil.removeRaceResultsForRaceForRiderId(mountainStagePointsInRaceFileName, riderId);

		} catch (Exception e) {
			e.getMessage();
		}
	}

	@Override
	public void registerRiderResultsInStage(int stageId, int riderId, LocalTime... checkpoints)
			throws IDNotRecognisedException, DuplicatedResultException, InvalidCheckpointTimesException,
			InvalidStageStateException {
		String riderResultsFileName = "res/RiderResults.ser";
		String stageFileName = "res/Stages.ser";
		String riderFileName = "res/Riders.ser";
		HashMap<Integer, HashMap<Integer, LocalTime[]>> raceResultsHashMap = new HashMap<Integer, HashMap<Integer, LocalTime[]>>();
		HashMap<Integer, LocalTime[]> innerRaceResultsHashMap = new HashMap<Integer, LocalTime[]>();
		try {
			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			List<Rider> riders = (List<Rider>) SerializeUtil.deserializeObject(riderFileName);

			boolean stageIdExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdExists = true;
					break;
				}
			}

			boolean riderIdExists = false;
			for (Rider rider : riders) {
				if (rider.getRiderId() == riderId) {
					riderIdExists = true;
					break;
				}
			}

			if (!riderIdExists && !stageIdExists) {
				throw new IDNotRecognisedException("StageId or RiderId not recognised");
			}

			// InvalidStageStateException - Thrown if the stage is not "waiting for
			// results". Results can only be added to a stage while it is "waiting for
			// results".
			boolean isStageStateWaitForResults = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if (stage.getStageState() == StageState.Wait_For_Results) {
						isStageStateWaitForResults = true;
					}
				}
			}

			if (!isStageStateWaitForResults) {
				throw new InvalidStageStateException("Stage is not \"waiting for results\"");
			}

			// InvalidCheckpointTimesException - Thrown if the length of checkpointTimes is
			// not equal to n+2,
			// where n is the number of checkpoints in the stage; +2 represents the start
			// time and the finish time of the stage.

			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					List<Integer> checkpointIdList = stage.getCheckpoints();
					int checkpointLength = checkpointIdList.size();
					// checkpoint + 2 if not equal to length of checkpoints
					if ((checkpointLength + 2) != checkpoints.length) {
						throw new InvalidCheckpointTimesException(
								"Length of checkpointTimes is not equal to n+2 (length of checkpointId list)");
					}
				}
			}

			// DuplicatedResultException - Thrown if the rider has already a result for the
			// stage. Each rider can have only one result per stage.

			try {
				raceResultsHashMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
						.deserializeObject(riderResultsFileName);
			} catch (Exception e) {
				e.getMessage();
			}

			if (raceResultsHashMap.containsKey(stageId) && raceResultsHashMap.get(stageId).containsKey(riderId)) {
				throw new DuplicatedResultException("Rider already has a result for stage");
			}

			// Record the times of a rider in a stage.
			// stageId The ID of the stage the result refers to.
			// riderId The ID of the rider.
			// checkpoints An array of times at which the rider reached each of the
			// checkpoints of the stage, including the start time and the finish line.


			innerRaceResultsHashMap.put(riderId, checkpoints);
			raceResultsHashMap.put(stageId, innerRaceResultsHashMap);
			SerializeUtil.serializeObject(raceResultsHashMap, riderResultsFileName);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@Override
	public LocalTime[] getRiderResultsInStage(int stageId, int riderId) throws IDNotRecognisedException {

		String riderResultFileName = "res/RiderResults.ser";
		String stageFileName = "res/Stages.ser";
		String riderFileName = "res/Riders.ser";
		String elapsedTimesFileName = "res/ElapsedTimes.ser";
		try {
			// deserialises
			HashMap<Integer, HashMap<Integer, LocalTime>> elapsedTimesHashMap;
			try {
				elapsedTimesHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
						.deserializeObject(elapsedTimesFileName);
			} catch (Exception e) {
				elapsedTimesHashMap = new HashMap<>();
			}

			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			List<Rider> riders = (List<Rider>) SerializeUtil.deserializeObject(riderFileName);

			boolean stageIdExists = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					stageIdExists = true;
					break;
				}
			}

			boolean riderIdExists = false;
			for (Rider rider : riders) {
				if (rider.getRiderId() == riderId) {
					riderIdExists = true;
					break;
				}
			}

			if (!riderIdExists && !stageIdExists) {
				throw new IDNotRecognisedException("StageId or RiderId not recognised");
			}

			try {
				HashMap<Integer, HashMap<Integer, LocalTime[]>> outerRiderResultsHashMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
						.deserializeObject(riderResultFileName);
				HashMap<Integer, LocalTime[]> innerRiderResultsHashMap = outerRiderResultsHashMap.get(stageId);
				LocalTime[] checkpointTimes = innerRiderResultsHashMap.get(riderId);
				LocalTime startTime = checkpointTimes[0];
				LocalTime finishTime = checkpointTimes[checkpointTimes.length - 1];
				// get elapsed time
				LocalTime totalTime = finishTime.minusHours(startTime.getHour()).minusMinutes(startTime.getMinute())
						.minusSeconds(startTime.getSecond()).minusNanos(startTime.getNano());
				checkpointTimes[checkpointTimes.length + 1] = totalTime;
				
				if (!elapsedTimesHashMap.containsKey(stageId)) {
					elapsedTimesHashMap.put(stageId, new HashMap<>());
				}

				elapsedTimesHashMap.get(stageId).put(riderId, totalTime);

				SerializeUtil.serializeObject(elapsedTimesHashMap, elapsedTimesFileName);

				return checkpointTimes;
			} catch (Exception e) {
				e.getMessage();
				LocalTime[] emptyLocalTimes = new LocalTime[0];
				return emptyLocalTimes;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public LocalTime getRiderAdjustedElapsedTimeInStage(int stageId, int riderId) throws IDNotRecognisedException {
		
		String riderResultsFileName = "res/RiderResults.ser";
		LocalTime finishTime = LocalTime.of(0, 0, 0);
		String stageFileName = "res/Stages.ser";
		String adjustedElapsedTimesFileName = "res/AdjustedElapsedTimes.ser";
		String elapsedTimeFileName = "res/ElapsedTimes.ser";
		try {
			// deserialises
			HashMap<Integer, HashMap<Integer, LocalTime>> adjustedElapsedTimesHashMap;
			try {
				adjustedElapsedTimesHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
						.deserializeObject(adjustedElapsedTimesFileName);
			} catch (Exception e) {
				adjustedElapsedTimesHashMap = new HashMap<>();
			}

			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);

			HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResults = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
					.deserializeObject(riderResultsFileName);
			// if stageId exists then continue
			boolean isStageIdValid = false;
			for (HashMap<Integer, LocalTime[]> resultsMap : riderResults.values()) {
				if (resultsMap.containsKey(stageId)) {
					isStageIdValid = true;
					break;
				}
			}
			// if riderId doesn't exist in riderResults by using stageId to get the riderIds 
			boolean isRiderIdValid = false;
			if (riderResults.get(stageId).containsKey(riderId)) {
				isRiderIdValid = true;
			}
			// if one or both are not true then exception is thrown
			// so if there is a riderId is valid so it then false and true which makes true so exception thrown
			if (!isRiderIdValid || !isStageIdValid) {
				throw new IDNotRecognisedException("ID isnt of any rider or stage in the system");
			}

			HashMap<Integer, LocalTime[]> riderResultsMap = riderResults.get(riderId);

			if (riderResultsMap == null || !riderResultsMap.containsKey(stageId)) {
				return null;
			}

			LocalTime[] riderTimes = riderResultsMap.get(stageId);
			finishTime = riderTimes[riderTimes.length - 1];

			// for each stage, checks if stageId is the same, checks if type is time-trial then it deserialises elapsed times, gets the elapsed time for
			// stage and rider then returns it
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					if (stage.getType() == StageType.TT) {
						HashMap<Integer, HashMap<Integer, LocalTime>> elapsedTime = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
								.deserializeObject(elapsedTimeFileName);
						LocalTime elapsedFinishTime = elapsedTime.get(stageId).get(riderId);
						return elapsedFinishTime;
					}
				}
			}
			// if no stageId is present then make a new entry by putting stageId with new hashmap for value
			if (!adjustedElapsedTimesHashMap.containsKey(stageId)) {
				adjustedElapsedTimesHashMap.put(stageId, new HashMap<>());
			}
			//iterates through an then iterates again
			for (int i = 1; i < riderTimes.length; i++) {
				for (int j = 0; j < i; j++) {
					// the previous ridertime is less than 1 sec ahead
					if (riderTimes[i].isBefore(riderTimes[j].plusSeconds(1))) {
						
						LocalTime adjustedElapsedTime = riderTimes[j];
						if (!adjustedElapsedTimesHashMap.containsKey(stageId)) {
							adjustedElapsedTimesHashMap.put(stageId, new HashMap<>());
						}
						adjustedElapsedTimesHashMap.get(stageId).put(riderId, adjustedElapsedTime);
						SerializeUtil.serializeObject(adjustedElapsedTimesHashMap, adjustedElapsedTimesFileName);
						return adjustedElapsedTime;
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return finishTime;
	}

	@Override
	public void deleteRiderResultsInStage(int stageId, int riderId) throws IDNotRecognisedException {
		String riderResultsFile = "res/RiderResults.ser";

		HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsMap = null;

		riderResultsMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
				.deserializeObject(riderResultsFile);

		// checking existence for riderid and stageid
		if (!riderResultsMap.containsKey(stageId) || !riderResultsMap.get(stageId).containsKey(riderId)) {
			throw new IDNotRecognisedException("Rider ID or Stage ID not recognised");
		}

		// removes the riders results
		riderResultsMap.get(stageId).remove(riderId);

		// serialises update
		try {
			SerializeUtil.serializeObject(riderResultsMap, riderResultsFile);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	
	@Override
	public int[] getRidersRankInStage(int stageId) throws IDNotRecognisedException {
		// Get the riders finished position in a a stage.
		// A list of riders ID sorted by their elapsed time. An empty list if there is
		// no result for the stage.

		String elapsedTimesFileName = "res/ElapsedTimes.ser";
		String sortedRiderIdsMapFileName = "res/RidersRankMap.ser";

		try {

			HashMap<Integer, HashMap<Integer, LocalTime>> elapsedTimeHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
					.deserializeObject(elapsedTimesFileName);
			HashMap<Integer, LocalTime> innerElapsedTimeHashMap = elapsedTimeHashMap.get(stageId);

			boolean isStageIdValid = false;
			for (HashMap<Integer, LocalTime> elapsedTimeMap : elapsedTimeHashMap.values()) {
				if (elapsedTimeMap.containsKey(stageId)) {
					isStageIdValid = true;
					break;
				}
			}

			if (!isStageIdValid) {
				throw new IDNotRecognisedException("ID isnt of any stage in the system");
			}

			HashMap<LocalTime, Integer> reverseMap = new HashMap<>();
			for (Map.Entry<Integer, LocalTime> entry : innerElapsedTimeHashMap.entrySet()) {
				reverseMap.put(entry.getValue(), entry.getKey());
			}

			List<LocalTime> elapsedTimeNotSorted = new ArrayList<>(innerElapsedTimeHashMap.values());
			Collections.sort(elapsedTimeNotSorted);

			int[] riderIdsSorted = new int[elapsedTimeNotSorted.size()];
			for (int i = 0; i < elapsedTimeNotSorted.size(); i++) {
				riderIdsSorted[i] = reverseMap.get(elapsedTimeNotSorted.get(i));
			}

			try {
				HashMap<Integer, int[]> sortedRiderIdsMap = (HashMap<Integer, int[]>) SerializeUtil
						.deserializeObject(sortedRiderIdsMapFileName);
				sortedRiderIdsMap.put(stageId, riderIdsSorted);
				SerializeUtil.serializeObject(sortedRiderIdsMap, sortedRiderIdsMapFileName);
			} catch (Exception e) {
				HashMap<Integer, int[]> sortedRiderIdsMap = new HashMap<>();
				sortedRiderIdsMap.put(stageId, riderIdsSorted);
				SerializeUtil.serializeObject(sortedRiderIdsMap, sortedRiderIdsMapFileName);
			}

			return riderIdsSorted;
		} catch (Exception e) {
			e.printStackTrace();
			return new int[0];
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public LocalTime[] getRankedAdjustedElapsedTimesInStage(int stageId) throws IDNotRecognisedException {
		String adjustedElapsedTimesFileName = "res/AdjustedElapsedTimes.ser";
		String sortedAdjustedElapsedTimes = "res/SortedAdjustedElapsedTimes.ser";
		try {
			// deserialises
			HashMap<Integer, HashMap<Integer, LocalTime>> adjustedElapsedTimeHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
					.deserializeObject(adjustedElapsedTimesFileName);
			// gets riderIds and adjusted elapsed time for rider in hashmap for the stageId
			HashMap<Integer, LocalTime> innerAdjustedElapsedTimeHashMap = adjustedElapsedTimeHashMap.get(stageId);
			// checks if stage is valid in hashmap
			boolean isStageIdValid = false;
			for (HashMap<Integer, LocalTime> adjustedElapsedTime : adjustedElapsedTimeHashMap.values()) {
				if (adjustedElapsedTime.containsKey(stageId)) {
					isStageIdValid = true;
					break;
				}
			}
			// if not then exception is thrown
			if (!isStageIdValid) {
				throw new IDNotRecognisedException("Stage ID isnt of any stage in the system");
			}
			
			List<LocalTime> adjustedElapsedTimeList = new ArrayList<>();
			// goes through each key-value pair in hashmap to add the value so add adjusted elapsed time to list
			for (Map.Entry<Integer, LocalTime> entry : innerAdjustedElapsedTimeHashMap.entrySet()) {
				adjustedElapsedTimeList.add(entry.getValue());
			}
			// sort in ascending order
			Collections.sort(adjustedElapsedTimeList);
			LocalTime[] adjustedOrderedTimes = new LocalTime[adjustedElapsedTimeList.size()];
			for (int i = 0; i < adjustedElapsedTimeList.size(); i++) {
				adjustedOrderedTimes[i] = adjustedElapsedTimeList.get(i);
			}
			// deserialises 
			try {
				HashMap<Integer, LocalTime[]> sortedTimeMap = (HashMap<Integer, LocalTime[]>) SerializeUtil
						.deserializeObject(sortedAdjustedElapsedTimes);
				// puts stageid and the ranked times in hashmap
				sortedTimeMap.put(stageId, adjustedOrderedTimes);
				SerializeUtil.serializeObject(sortedTimeMap, sortedAdjustedElapsedTimes);
			} catch (Exception e) {
				HashMap<Integer, LocalTime[]> sortedTimesMap = new HashMap<>();
				sortedTimesMap.put(stageId, adjustedOrderedTimes);
				SerializeUtil.serializeObject(sortedTimesMap, sortedAdjustedElapsedTimes);
			}

			return adjustedOrderedTimes;
		} catch (Exception e) {
			// if any errors then empty array is made and returned
			LocalTime[] emptyAdjustedTimes = new LocalTime[0];
			e.printStackTrace();
			return emptyAdjustedTimes;

		}
	}

	@Override
	public int[] getRidersPointsInStage(int stageId) throws IDNotRecognisedException {
		// Files to deserialise and serialise from

		String stageFileName = "res/Stages.ser";
		String pointsInStageFileName = "res/PointStagePoints.ser";
		String checkpointFileName = "res/Checkpoints.ser";
		String riderResultsFileName = "res/RiderResults.ser";
		String sortedRiderIdsMapFileName = "res/RidersRankMap.ser";

		try {
			// deserialising the hashmaps forrider results

			HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultsHashMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
					.deserializeObject(riderResultsFileName);
			// retrieving the values, given a stageId (HashMap)
			HashMap<Integer, LocalTime[]> innerRiderResultsMap = riderResultsHashMap.get(stageId);

			// default isStageIdValid is false
			boolean isStageIdValid = false;
			// iterates through the hashmap with elapsedTimeMap representing the current
			// value the loop is on
			for (HashMap<Integer, LocalTime[]> riderResult : riderResultsHashMap.values()) {
				// checks if the hashmap contains the stageId
				if (riderResult.containsKey(stageId)) {
					// if true set to true
					isStageIdValid = true;
					// end loop
					break;
				}
			}

			// if false then throw exception
			if (!isStageIdValid) {
				throw new IDNotRecognisedException("ID isnt of any stage in the system");
			}

			// if there are no results for the stage then empty list is returned
			if (innerRiderResultsMap == null) {
				int[] emptyList = new int[0];
				return emptyList;
			}

			// deserialise the stages (list of Stage objects)
			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			int[] stagePoints = {}; // initialise stagePoints array

			// sets list of points for the stage by the type of stage, stageId gives
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					StageType stageType = stage.getType();

					switch (stageType) {
						case FLAT:
							stagePoints = Points.getFlatStagePoints();
							break;
						case MEDIUM_MOUNTAIN:
							stagePoints = Points.getMediumMountainStagePoints();
							break;
						case HIGH_MOUNTAIN:
							stagePoints = Points.getHighMountainStagePoints();
							break;
						case TT:
							stagePoints = Points.getTimeTrialStagePoints();
							break;
						default:
							break;
					}
					break;
				}
			}

			// retrieves array of points from Points class
			int[] sprintPointsList = Points.getIntermediateSprintPoints();
			// deserialise checkpoints
			List<Checkpoint> checkpoints = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFileName);

			List<Integer> sprintIndexPosition = new ArrayList<>(); // storing the index position the checkpoints are in
			List<Checkpoint> stageCheckpointList = new ArrayList<>(); // storing all the checkpoints associated with the
																		// stage

			for (Checkpoint checkpoint : checkpoints) {
				// checks whether current checkpoint;s stageId is the same as stageId given
				if (checkpoint.getStageId() == stageId) {
					// add to Stagecheckpoint list
					stageCheckpointList.add(checkpoint);
				}
			}

			// iterate through from i is 0 to just before the number of elements (number of
			// checkpoints in stage)
			for (int i = 0; i < stageCheckpointList.size(); i++) {
				// gets current checkpoint using i as index
				Checkpoint stageCheckpoint = stageCheckpointList.get(i);
				// checks if the type of checkpoint is SPRINT
				if (stageCheckpoint.getType() == CheckpointType.SPRINT) {
					// if it is add the index position to list of sprint indexes
					sprintIndexPosition.add(i);
				}
			}

			// RiderResults.ser stores the Hashmap of a hashmap with key StageId; riderId
			// and LocalTime[]

			HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultHashMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
					.deserializeObject(riderResultsFileName);
			HashMap<Integer, LocalTime[]> innerRiderResults = riderResultHashMap.get(stageId);

			// new hashmap to store the points with riderId being key and the points being
			// value
			HashMap<Integer, Integer> pointsHashMap = new HashMap<>();

			// iterates through each integer in list of sprint indexes
			for (int sprintIndex : sprintIndexPosition) {
				List<LocalTime> sprintCheckpointTimes = new ArrayList<>();
				// iterates through the set associated with the hashmap, with entry being the
				// current key and value pair
				for (Map.Entry<Integer, LocalTime[]> entry : innerRiderResults.entrySet()) {
					// int riderId = entry.getKey();
					// gets value of entry, stores array of LocalTime type
					LocalTime[] riderTimes = entry.getValue();
					// sets sprintCheckpointTime to the value of the index gotten from the position
					// of sprint checkpoint
					// in stageCheckpoint but adding 1 to compensate for the startTime being in this
					// array
					LocalTime sprintCheckpointTime = riderTimes[sprintIndex + 1];
					// adds to list
					sprintCheckpointTimes.add(sprintCheckpointTime);

				}

				// sorts in ascending order (short to long)
				sprintCheckpointTimes.sort(Comparator.naturalOrder());

				for (int i = 0; i < sprintCheckpointTimes.size(); i++) {
					int riderId = -1; // sets default riderId
					for (Map.Entry<Integer, LocalTime[]> entry : innerRiderResults.entrySet()) {
						// creates a fixed size list using the array sprintCheckpointTimes.
						// uses the currently iterated value of the entry to check if it contains the
						// current time
						// if so it gets the associated key and adds to list
						if (Arrays.asList(entry.getValue()).contains(sprintCheckpointTimes.get(i))) {
							riderId = entry.getKey();
							break;
						}
					}
					// once that is done, get the points by getting the index i from
					// sprintPointsList where the sprint checkpoint
					// points are stored from 1st to .. place
					int points = sprintPointsList[i];
					// puts the riderId as key and new points value into hashmap (uses getOrDefault
					// to check if there is a value or not)
					pointsHashMap.put(riderId, pointsHashMap.getOrDefault(riderId, 0) + points);
				}

				// innerRiderResults
				// innerRiderResults HashMap<Integer, LocalTime[]>
				LocalTime[] finishTimes = {};
				int index = 0;
				for (Map.Entry<Integer, LocalTime[]> entry : innerRiderResults.entrySet()) {
					// LocalTime[] riderTimes = entry.getValue(); // gets current value LocalTime[]
					LocalTime[] riderTimes = entry.getValue();
					LocalTime finishTime = riderTimes[riderTimes.length - 1]; // gets finish time
					finishTimes[index++] = finishTime; // assigns finishTime to index from 0 to however many sets in
														// hashmap - 1
				}
				// converts the finishTimes array to list of LocalTime
				List<LocalTime> finishTimesList = Arrays.asList(finishTimes);
				Collections.sort(finishTimesList);
				// sorts finish times in order

				List<Integer> sortRiderIdsByFinishTime = new ArrayList<>();
				// iterates through for each element in finishTimesList
				for (LocalTime finishTime : finishTimesList) {
					// goes through each key-value pair in the hashmap
					for (Map.Entry<Integer, LocalTime[]> entry : innerRiderResults.entrySet()) {
						// converts array to list and checks whether the value (LocalTime[]) contains a
						// finishTime
						if (Arrays.asList(entry.getValue()).contains(finishTime)) {
							// adds the key (riderId) to list
							sortRiderIdsByFinishTime.add(entry.getKey());
							// breaks this loop and goes back a scope into the for loop to redo this until
							// condition is met
							break;
						}
					}
				}
				// initialises new array with fixed size as number of elements in list
				int[] sortedRiderIds = new int[sortRiderIdsByFinishTime.size()];
				// used to change list of integers to array
				for (int i = 0; i < sortRiderIdsByFinishTime.size(); i++) {
					sortedRiderIds[i] = sortRiderIdsByFinishTime.get(i);
				}

				// iterate through to put the current riderId and add points using the Id
				for (int i = 0; i < sortedRiderIds.length; i++) {
					int points = stagePoints[i];
					// getOrDefault retrieves the value associated with the riderId and adds the
					// points just found
					// if no retrieved points, it is set to 0
					pointsHashMap.put(sortedRiderIds[i], pointsHashMap.getOrDefault(sortedRiderIds[i], 0) + points);
				}

				List<Integer> pointsList = new ArrayList<>();

				// gets the points from hashmaps and adds it to a list of integers
				for (Map.Entry<Integer, Integer> entry : pointsHashMap.entrySet()) {
					int hashValue = entry.getValue();
					pointsList.add(hashValue);

				}

				Collections.sort(pointsList, Collections.reverseOrder());


				HashMap<Integer, HashMap<Integer, Integer>> sortedRiderIdsMap = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
						.deserializeObject(sortedRiderIdsMapFileName);
				HashMap<Integer, Integer> sortedRiderIdsByElapsedTimes = sortedRiderIdsMap.get(stageId);
				HashMap<Integer, Integer> riderIdToPointsMap = new HashMap<>();
				for (Map.Entry<Integer, Integer> entry : pointsHashMap.entrySet()) {
					int riderId = entry.getKey();
					int points = entry.getValue();

					if (sortedRiderIdsByElapsedTimes.containsKey(riderId)) {
						riderIdToPointsMap.put(riderId, points);
					}
				}
				List<Integer> sortedPointsByRiderIds = new ArrayList<>(riderIdToPointsMap.keySet());
				sortedPointsByRiderIds.sort(Comparator.comparing(sortedRiderIdsByElapsedTimes::get));

				List<Integer> sortedPoints = new ArrayList<>();
				for (int riderId : sortedPointsByRiderIds) {
					sortedPoints.add(riderIdToPointsMap.get(riderId));
				}

				int[] finalPointsList = new int[sortedPointsByRiderIds.size()];

				for (int i = 0; i < sortedPointsByRiderIds.size(); i++) {
					int riderId = sortedPointsByRiderIds.get(i);
					finalPointsList[i] = riderIdToPointsMap.get(riderId);
				}

				HashMap<Integer, HashMap<Integer, Integer>> pointsInStageHashMap = new HashMap<>();
				pointsInStageHashMap.put(stageId, pointsHashMap);

				SerializeUtil.serializeObject(pointsInStageHashMap, pointsInStageFileName);
				
				return finalPointsList;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public int[] getRidersMountainPointsInStage(int stageId) throws IDNotRecognisedException {
		// file paths to use in method
		String stageFileName = "res/Stages.ser";
		String checkpointFileName = "res/Checkpoints.ser";
		String riderResultsFileName = "res/RiderResults.ser";
		String mountainStagePointsFileName = "res.MountainStagePoints.ser";
		try {
			// deserialise
			List<Stage> stages = (List<Stage>) SerializeUtil.deserializeObject(stageFileName);
			List<Checkpoint> checkpoints = (List<Checkpoint>) SerializeUtil.deserializeObject(checkpointFileName);
			HashMap<Integer, HashMap<Integer, LocalTime[]>> riderResultHashMap = (HashMap<Integer, HashMap<Integer, LocalTime[]>>) SerializeUtil
					.deserializeObject(riderResultsFileName);
			HashMap<Integer, LocalTime[]> innerRiderResultsMap = riderResultHashMap.get(stageId);
			// checks if there is a stage associated with stageId exists
			boolean isStageValid = false;
			for (Stage stage : stages) {
				if (stage.getStageId() == stageId) {
					isStageValid = true;
					break;
				}
			}
			// if not then throw exception
			if (!isStageValid) {
				throw new IDNotRecognisedException("StageID does not match any stage in the system.");
			}

			// get all checkpoints in stage
			List<Checkpoint> stageCheckpoints = new ArrayList<>();
			for (Checkpoint checkpoint : checkpoints) {
				if (checkpoint.getStageId() == stageId) {
					stageCheckpoints.add(checkpoint);
				}
			}

			List<Integer> mountainCheckpointIndexes = new ArrayList<>();
			HashMap<Integer, CheckpointType> checkpointIndexForTypeMap = new HashMap<>();
			// maps checkpoint type to the indexes in order
			for (int i = 0; i < stageCheckpoints.size(); i++) {
				Checkpoint stageCheckpoint = stageCheckpoints.get(i);
				CheckpointType checkpointType = stageCheckpoint.getType();

				if (checkpointType == CheckpointType.C1 ||
						checkpointType == CheckpointType.C2 ||
						checkpointType == CheckpointType.C3 ||
						checkpointType == CheckpointType.C4 ||
						checkpointType == CheckpointType.HC) {

					mountainCheckpointIndexes.add(i);
					// adds order of mountain checkpoints in list
					checkpointIndexForTypeMap.put(i, checkpointType);
					// each index that is a mountain checkpoint has its index put into hashmap for
					// storage
				}
			}

			// innerRiderResultsMap this will store riderId and results for stage

			HashMap<Integer, HashMap<Integer, Integer>> mountainStagePointsMap = new HashMap<>();
			try {
				mountainStagePointsMap = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
						.deserializeObject(mountainStagePointsFileName);
			} catch (Exception e) {
				mountainStagePointsMap = new HashMap<>();
			}

			for (int mountainCheckpointIndex : mountainCheckpointIndexes) {
				// goes through and gets index of mountain checkpoints
				HashMap<LocalTime, Integer> reverseRiderResults = new HashMap<>();
				List<LocalTime> checkpointTimes = new ArrayList<>();
				for (Map.Entry<Integer, LocalTime[]> entry : innerRiderResultsMap.entrySet()) {
					int riderId = entry.getKey();
					LocalTime[] riderTimes = entry.getValue();
					LocalTime checkpointTime = riderTimes[mountainCheckpointIndex + 1]; // get times
					checkpointTimes.add(checkpointTime);
					Collections.sort(checkpointTimes);
					reverseRiderResults.put(checkpointTime, riderId);
					// stores checkpoint time for checkpoint type with value rierId to be used later
					// to get points properfuly
				}

				CheckpointType mountainCheckpointTypePoints = checkpointIndexForTypeMap.get(mountainCheckpointIndex);
				int[] pointsForMountainCheckpoint = new int[0];
				switch (mountainCheckpointTypePoints) {
					// gets points array for checkpointType
					case C1:
						pointsForMountainCheckpoint = Points.getMountain1CPoints();
						break;
					case C2:
						pointsForMountainCheckpoint = Points.getMountain2CPoints();
						break;
					case C3:
						pointsForMountainCheckpoint = Points.getMountain3CPoints();
						break;
					case C4:
						pointsForMountainCheckpoint = Points.getMountain4CPoints();
						break;
					case HC:
						pointsForMountainCheckpoint = Points.getMountainHCPoints();
						break;

					default:
						break;
				}

				// points for specific index is set
				List<Integer> riderIds = new ArrayList<>();
				for (LocalTime checkpointTime : checkpointTimes) {
					// goes through each time in checkpoint time
					int riderId = reverseRiderResults.get(checkpointTime);
					riderIds.add(riderId);
				}
				// gets riderId in order, now just to give the points

				int[] sortedRiderIds = new int[riderIds.size()];
				for (int i = 0; i < riderIds.size(); i++) {
					sortedRiderIds[i] = riderIds.get(i);
				}

				HashMap<Integer, Integer> innerHashMap = mountainStagePointsMap.get(stageId);
				for (int i = 0; i < riderIds.size(); i++) {
					innerHashMap.put(sortedRiderIds[i],
							innerHashMap.getOrDefault(sortedRiderIds[i], 0) + pointsForMountainCheckpoint[i]);
				}

				// stageId then inside that it's riderId and points
				mountainStagePointsMap.put(stageId, innerHashMap);
			}

			SerializeUtil.serializeObject(mountainStagePointsMap, mountainStagePointsFileName);
			// deserialise
			HashMap<Integer, HashMap<Integer, Integer>> finalMountainStagePointsMap = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
					.deserializeObject(mountainStagePointsFileName);
			HashMap<Integer, Integer> innerFinalMountainStagePointsMap = finalMountainStagePointsMap.get(stageId);
			// puts all riderIds in the stage into new ArrayList
			List<Integer> allRiderIds = new ArrayList<>(innerFinalMountainStagePointsMap.keySet());
			// changes values in list to be in array
			int[] totalRiderIds = new int[allRiderIds.size()];
			for (int i = 0; i < allRiderIds.size(); i++) {
				totalRiderIds[i] = allRiderIds.get(i);
			}
			// gets the all the points into list
			List<Integer> allPoints = new ArrayList<>();
			for (int i = 0; i < totalRiderIds.length; i++) {
				int riderId = totalRiderIds[i];
				int riderPoints = innerFinalMountainStagePointsMap.get(riderId);
				allPoints.add(riderPoints);
			}
			// gets all final times and adds to list, then it puts the finaltime as key and riderid as value into hashmap
			HashMap<LocalTime, Integer> riderIdFinalTimesMap = new HashMap<>();
			List<LocalTime> finalTimes = new ArrayList<>();
			for (Integer riderId : allRiderIds) {
				LocalTime[] times = innerRiderResultsMap.get(riderId);
				LocalTime finalTime = times[times.length - 1];
				finalTimes.add(finalTime);
				riderIdFinalTimesMap.put(finalTime, riderId);
			}
			// sorts in ascending order
			Collections.sort(finalTimes);

			List<Integer> pointsInOrder = new ArrayList<>();
			for (LocalTime finalTime : finalTimes) {
				// for each finalTime (sorted List)
				int riderId = riderIdFinalTimesMap.get(finalTime);
				int points = innerFinalMountainStagePointsMap.get(riderId);
				pointsInOrder.add(points);
			}

			int[] finalPointsInOrder = new int[pointsInOrder.size()];
			for (int i = 0; i < pointsInOrder.size(); i++) {
				finalPointsInOrder[i] = pointsInOrder.get(i);
			}

			return finalPointsInOrder;

		} catch (Exception e) {
			e.printStackTrace();
			return new int[0];
		}

	}

	@Override
	public void eraseCyclingPortal() {

		eraseCyclingPortal.eraseMiniCyclingPortal();

	}

	@Override
	public void saveCyclingPortal(String filename) throws IOException {
		
		saveCyclingPortal.saveCyclingPortal(filename);
	}

	@Override
	public void loadCyclingPortal(String filename) throws IOException, ClassNotFoundException {
		
		loadCyclingPortal.loadMiniCyclingPortal(filename);

	}

	@Override
	public void removeRaceByName(String name) throws NameNotRecognisedException {
		String raceFile = "res/Races.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";
		try {
			List<Race> races = null;
			try {
				races = (List<Race>) SerializeUtil.deserializeObject(raceFile);
			} catch (Exception e) {
				e.getMessage();
				System.out.println("Races.ser failed to deserialise");
			}
			// stream() is the same as for loop. 
			// finds if there are any matches by iterating through and getting the name and checking if it is equal to name
			// if there is a match then isNameValid is true
			boolean isNameValid = false;
			if (races.stream().anyMatch(i -> i.getName().equals(name))) {
				isNameValid = true;
			}
			// if no match then throw exception
			if (!isNameValid) {
				throw new NameNotRecognisedException("Race Name does not match any in the system");
			}

			// get raceId by using race name
			int raceId = -1;
			for (Race race : races) {
				if (race.getName() == name) {
					raceId = race.getRaceId();
				}
			}

			LinkedHashMap<Integer, List<Integer>> raceStageMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			List<Integer> stageIds = raceStageMap.get(raceId);
			// for each stage in StageIds, delete rider results, checkpoints, stageId from raceStageMap, stage from stages
			for (Integer stageId : stageIds) {
				RemoveUtil.deleteRiderResultsInStage(stageId);
				RemoveUtil.removeCheckpointsByStageId(stageId);
				RemoveUtil.removeStageFromRaceStageMap(stageId);
				RemoveUtil.deleteStageInStages(stageId);
				// new iterator using the raceid and list of stageIds
				for (Iterator<Map.Entry<Integer, List<Integer>>> it = raceStageMap.entrySet().iterator(); it
						.hasNext();) {
					// keeps going until there is no next, entry is set to the next key-value pair
					Map.Entry<Integer, List<Integer>> entry = it.next();
					if (entry.getKey() == raceId) {
						// removes raceId from hashmap 
						it.remove();
					}
				}

				races = (List<Race>) SerializeUtil.deserializeObject(raceFile);
				// removes race from races list using iterator
				Iterator<Race> iterateRace = races.iterator();
				for (Race race : races) {
					if (race.getRaceId() == raceId) {
						iterateRace.remove();
					}
				}
			}
			// serialise updated races list and raceStageMap
			SerializeUtil.serializeObject(races, raceFile);

			SerializeUtil.serializeObject(raceStageMap, raceStageMapFileName);
		}

		catch (Exception e) {
			e.getMessage();
			System.out.println("Remove race by name has failed");
		}

	}

	@Override
	public LocalTime[] getGeneralClassificationTimesInRace(int raceId) throws IDNotRecognisedException {
		// Files to deserialise and serialise from
		String raceStageMapFileName = "res/RaceStageMap.ser";
		String raceFileName = "res/Races.ser";
		String adjustedElapsedTimesFileName = "res/AdjustedElapsedTimes.ser";
		String totalAdjustedTimesFileName = "res/TotalAdjustedTimes.ser";

		try {

			List<Race> races = (List<Race>) SerializeUtil.deserializeObject(raceFileName);
			// checks if raceId is valid
			boolean isRaceIdValid = false;
			for (Race race : races) {
				if (race.getRaceId() == raceId) {
					isRaceIdValid = true;
					break;
				}
			}
			// throws exception if raceId is not present within Races.ser
			if (!isRaceIdValid) {
				throw new IDNotRecognisedException("RaceID does not exist in system");
			}

			LinkedHashMap<Integer, List<Integer>> raceStageMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			List<Integer> stageIds = raceStageMap.get(raceId); // stageIds retrieved from hashmap using key

			// HashMap<stageId, HashMap<riderId, adjusted elapsed time>>
			HashMap<Integer, HashMap<Integer, LocalTime>> adjustedTimesHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
					.deserializeObject(adjustedElapsedTimesFileName);
			HashMap<Integer, Duration> totalAdjustedTimes = new HashMap<>(); // new hashmap to store total adjusted
																				// elapsed times using Duration
			// iterates through stage until all stages are done
			for (Integer stageId : stageIds) {
				// gets the times using the key to get the values, if it doesnt then it creates
				// a new hashmap
				HashMap<Integer, LocalTime> adjustedTimesForStage = adjustedTimesHashMap.getOrDefault(stageId,
						new HashMap<>());
				// iterates through each key and value pair in adjustTimesForStage
				for (Map.Entry<Integer, LocalTime> entry : adjustedTimesForStage.entrySet()) {
					Integer riderId = entry.getKey(); // gets key for current key-value pair
					LocalTime adjustedTime = entry.getValue(); // gets value

					// gets total adjusted time from hashmap, if there isn't a value, then duration
					// is set to 0
					Duration totalAdjustedTime = totalAdjustedTimes.getOrDefault(riderId, Duration.ZERO);
					// adds duration to retrieved duration
					totalAdjustedTime = totalAdjustedTime.plusHours(adjustedTime.getHour())
							.plusMinutes(adjustedTime.getMinute()).plusSeconds(adjustedTime.getSecond());
					// puts current updated adjusted time into hashmap linked to riderId
					totalAdjustedTimes.put(riderId, totalAdjustedTime);
				}
			}
			// Serialises rider id and total adjusted elasped time to be used further down
			// in the code
			SerializeUtil.serializeObject(totalAdjustedTimes, totalAdjustedTimesFileName);
			// This is because we want the LocalTime[] array to store LocalTime while to add
			// times you have to use Duration
			List<LocalTime> adjustedTimesList = new ArrayList<>(); // new list of LocalTime type
			for (Map.Entry<Integer, Duration> entry : totalAdjustedTimes.entrySet()) { // iterates through every set
				Duration totalAdjustedTime = entry.getValue();
				long hours = totalAdjustedTime.toHours(); // stores number of hours
				long minutes = totalAdjustedTime.minusHours(hours).toMinutes(); // gets number of minutes
				long seconds = totalAdjustedTime.minusHours(hours).minusMinutes(minutes).getSeconds(); // gets number of
																										// seconds
				adjustedTimesList.add(LocalTime.of((int) hours, (int) minutes, (int) seconds)); // adds newly converted
																								// duration into
																								// LocalTime, then added
																								// to list
			}

			// sorts in ascending order
			Collections.sort(adjustedTimesList);

			// converts list to array using initialisation of array size of number of
			// elements in list
			return adjustedTimesList.toArray(new LocalTime[adjustedTimesList.size()]);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public int[] getRidersPointsInRace(int raceId) throws IDNotRecognisedException {
		String pointsInStageFileName = "res/PointStagePoints.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";
		String totalAdjustedTimesFileName = "res/TotalAdjustedTimes.ser";
		String pointStageResultsForRaceFileName = "res/PointStageResultsForRace.ser";
		try {
			// deserialise data from file
			LinkedHashMap<Integer, List<Integer>> raceStageHashMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			HashMap<Integer, HashMap<Integer, Integer>> pointsInStageHashMap = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
					.deserializeObject(pointsInStageFileName);
			List<Integer> stageIds = raceStageHashMap.get(raceId);

			HashMap<Integer, HashMap<Integer, Integer>> findStageForStageHashMap = null;
			HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> pointStageResultsForRaceHashMap = null;
			try {
				pointStageResultsForRaceHashMap = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
						.deserializeObject(pointStageResultsForRaceFileName);
				findStageForStageHashMap = pointStageResultsForRaceHashMap.get(raceId);

			} catch (Exception e) {
				pointStageResultsForRaceHashMap = new HashMap<>();
			}

			if (!raceStageHashMap.containsKey(raceId)) {
				throw new IDNotRecognisedException("Race ID not recognized.");
			}

			if (stageIds == null || stageIds.isEmpty()) {
				return new int[0];
			}
			HashMap<Integer, Integer> findRiderIdForPointStageHashMap = new HashMap<>();
			for (Integer stageId : stageIds) {
				HashMap<Integer, Integer> riderPointsHashMap = pointsInStageHashMap.get(stageId);

				for (Map.Entry<Integer, Integer> entry : riderPointsHashMap.entrySet()) {
					// rider Id and points
					int riderId = entry.getKey();
					int points = entry.getValue();

					findRiderIdForPointStageHashMap = findStageForStageHashMap.get(stageId);
					// gives riderId, points
					findRiderIdForPointStageHashMap.put(riderId,
							findRiderIdForPointStageHashMap.getOrDefault(riderId, 0) + points);

				}
				findStageForStageHashMap.put(stageId, findRiderIdForPointStageHashMap);
				pointStageResultsForRaceHashMap.put(raceId, findStageForStageHashMap);
			}

			SerializeUtil.serializeObject(pointStageResultsForRaceHashMap, pointStageResultsForRaceFileName);

			HashMap<Integer, Duration> totalAdjustedTimesHashMap = (HashMap<Integer, Duration>) SerializeUtil
					.deserializeObject(totalAdjustedTimesFileName);
			// reverse to key=total adjusted time, value=riderId
			List<Duration> durationList = new ArrayList<>();
			HashMap<Duration, Integer> reverseHashMap = new HashMap<>();
			for (Map.Entry<Integer, Duration> entry : totalAdjustedTimesHashMap.entrySet()) {
				int adjustedTimesRiderId = entry.getKey();
				Duration adjustedTime = entry.getValue();
				durationList.add(adjustedTime);
				reverseHashMap.put(adjustedTime, adjustedTimesRiderId);
			}

			Collections.sort(durationList);

			List<Integer> sortedRiderIds = new ArrayList<>();
			for (Duration duration : durationList) {
				sortedRiderIds.add(reverseHashMap.get(duration));

			}

			// riderIds is sorted by their total adjuted time
			List<Integer> sortedPoints = new ArrayList<>();
			for (int riderId : sortedRiderIds) {
				for (Map.Entry<Integer, Integer> entry : findRiderIdForPointStageHashMap.entrySet()) {
					int mapRiderId = entry.getKey();
					if (riderId == mapRiderId) {
						sortedPoints.add(entry.getValue());
					}
				}
			}

			int[] finalSortedPoints = new int[sortedPoints.size()];
			for (int i = 0; i < sortedPoints.size(); i++) {
				finalSortedPoints[i] = sortedPoints.get(i);
			}

			return finalSortedPoints;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public int[] getRidersMountainPointsInRace(int raceId) throws IDNotRecognisedException {
		String mountainStagePointsFileName = "res/MountainStagePoints.ser";
		String mountainStagePointsInRaceFileName = "res/MountainStagePointsInRace.ser";
		String totalAdjustedTimesFileName = "res/TotalAdjustedTimes.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";

		try {
			// deserialise from files
			LinkedHashMap<Integer, List<Integer>> raceStageHashMap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			HashMap<Integer, HashMap<Integer, Integer>> mountainStagePointsHashMap = (HashMap<Integer, HashMap<Integer, Integer>>) SerializeUtil
					.deserializeObject(mountainStagePointsFileName);
			List<Integer> stageIds = raceStageHashMap.get(raceId);

			HashMap<Integer, HashMap<Integer, Integer>> findStageForStageHashMap = null;
			HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> mountainStagePointsInRaceHashMap = null;
			try {
				mountainStagePointsInRaceHashMap = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
						.deserializeObject(mountainStagePointsInRaceFileName);
				// get stageid, with hashmap<riderid, points>
				findStageForStageHashMap = mountainStagePointsInRaceHashMap.get(raceId);

			} catch (Exception e) {
				// if any deserialisation errors occur make new hashmap
				mountainStagePointsInRaceHashMap = new HashMap<>();
			}
			// new exception thrown if raceid isn't recognised
			if (!raceStageHashMap.containsKey(raceId)) {
				throw new IDNotRecognisedException("Race ID not recognized.");
			}
			// if no stageIds or if it is list is empty then output empty array
			if (stageIds == null || stageIds.isEmpty()) {
				return new int[0];
			}
			// for each stage, get the hashmap of riderid and points, then for each rider, add points until all points for riders are added for the stage
			// continue for all stages, so finally all rider's points for all stages should be added together and saved
			HashMap<Integer, Integer> findRiderIdForMountainStageHashMap = new HashMap<>();
			for (Integer stageId : stageIds) {
				HashMap<Integer, Integer> riderPointsHashMap = mountainStagePointsHashMap.get(stageId);

				for (Map.Entry<Integer, Integer> entry : riderPointsHashMap.entrySet()) {
					int riderId = entry.getKey();
					int points = entry.getValue();

					findRiderIdForMountainStageHashMap = findStageForStageHashMap.get(stageId);
					findRiderIdForMountainStageHashMap.put(riderId,
							findRiderIdForMountainStageHashMap.getOrDefault(riderId, 0) + points);
				}
				findStageForStageHashMap.put(stageId, findRiderIdForMountainStageHashMap);
				mountainStagePointsInRaceHashMap.put(raceId, findStageForStageHashMap);
			}

			SerializeUtil.serializeObject(mountainStagePointsInRaceHashMap, mountainStagePointsInRaceFileName);

			// Retrieve and sort riders by total adjusted elapsed time
			HashMap<Integer, Duration> totalAdjustedTimesHashMap = (HashMap<Integer, Duration>) SerializeUtil
					.deserializeObject(totalAdjustedTimesFileName);
			// reverse hash map so it is total adjusted times and then value is riderId
			List<Duration> durationList = new ArrayList<>();
			HashMap<Duration, Integer> reverseHashMap = new HashMap<>();
			for (Map.Entry<Integer, Duration> entry : totalAdjustedTimesHashMap.entrySet()) {
				int adjustedTimesRiderId = entry.getKey();
				Duration adjustedTime = entry.getValue();
				durationList.add(adjustedTime);
				reverseHashMap.put(adjustedTime, adjustedTimesRiderId);
			}
			// sort as fast to short
			Collections.sort(durationList);
			// riderIds added in order of duration List to be in order
			List<Integer> sortedRiderIds = new ArrayList<>();
			for (Duration duration : durationList) {
				sortedRiderIds.add(reverseHashMap.get(duration));
			}

			// Retrieve mountain points for sorted rider ids
			List<Integer> sortedPoints = new ArrayList<>();
			for (int riderId : sortedRiderIds) {
				for (Map.Entry<Integer, Integer> entry : findRiderIdForMountainStageHashMap.entrySet()) {
					int mapRiderId = entry.getKey();
					if (riderId == mapRiderId) {
						sortedPoints.add(entry.getValue());
					}
				}
			}

			int[] finalSortedPoints = new int[sortedPoints.size()];
			for (int i = 0; i < sortedPoints.size(); i++) {
				finalSortedPoints[i] = sortedPoints.get(i);
			}

			return finalSortedPoints;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@Override
	public int[] getRidersGeneralClassificationRank(int raceId) throws IDNotRecognisedException {
		
		String totalAdjustedTimesFileName = "res/TotalAdjustedTimes.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";
		String adjustedElapsedTimesFileName = "res/AdjustedElapsedTimes";
		try {
			// deserialise from files
			HashMap<Integer, Duration> totalAdjustedTimesHashMap = (HashMap<Integer, Duration>) SerializeUtil
					.deserializeObject(totalAdjustedTimesFileName);
			LinkedHashMap<Integer, List<Integer>> raceStageHashmap = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
					.deserializeObject(raceStageMapFileName);
			HashMap<Integer, HashMap<Integer, LocalTime>> adjustedElapsedTimesHashMap = (HashMap<Integer, HashMap<Integer, LocalTime>>) SerializeUtil
					.deserializeObject(adjustedElapsedTimesFileName);
			if (raceStageHashmap.containsKey(raceId)) {
				throw new IDNotRecognisedException("Race ID does not match any race in system");
			}

			List<Integer> stageIds = raceStageHashmap.get(raceId);
			List<Integer> riderIds = new ArrayList<>(); // new arraylist to store riders for stage and race as it
			// iterates through all stages in race
			
			
				for (Integer stageId : stageIds) {
				// gets riderId and adjusted elapsed times for the stage
				HashMap<Integer, LocalTime> innerAdjustedElapsedTimes = adjustedElapsedTimesHashMap.get(stageId);
				// iterates through each riderId and adjusted time in inner hashmap

				for (Map.Entry<Integer, LocalTime> entry : innerAdjustedElapsedTimes.entrySet()) {
					int riderId = entry.getKey();
					riderIds.add(riderId);
				}
			}

			List<Duration> totalAdjustedTimeList = new ArrayList<>();
			// all riderIds for race stored
			for (Integer riderId : riderIds) {
				Duration totalAdjustedTime = totalAdjustedTimesHashMap.get(riderId);
				totalAdjustedTimeList.add(totalAdjustedTime);
			}
			// sort in ascending time hence it'll be smallest duration to longest
			Collections.sort(totalAdjustedTimeList);
			// sorts riderId by total adjusted elapsed times
			List<Integer> sortedRiderIds = new ArrayList<>();
			for (Duration totalAdjustedTime : totalAdjustedTimeList) {
				for (Map.Entry<Integer, Duration> entry : totalAdjustedTimesHashMap.entrySet()) {
					if (entry.getValue().equals(totalAdjustedTime)) {
						sortedRiderIds.add(entry.getKey());
						break;
					}
				}
			}
			// converts list of integers to array of integers
			int[] finalRiderIds = new int[sortedRiderIds.size()];

			for (int i = 0; i < sortedRiderIds.size(); i++) {
				finalRiderIds[i] = sortedRiderIds.get(i);
			}

			return finalRiderIds;
		} catch (Exception e) {
			e.printStackTrace();

		}

		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public int[] getRidersPointClassificationRank(int raceId) throws IDNotRecognisedException {

		String pointStageResultsForRaceFileName = "res/PointStageResultsForRace.ser";
		String raceStageMapFileName = "res/RaceStageMap.ser";
		HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> bigHashMapForRiderPointsInRace = null;
		HashMap<Integer, HashMap<Integer, Integer>> mediumHashMapForRiderPointsInRace = null;
		// deserialise from the files 
		LinkedHashMap<Integer, List<Integer>> stageIdsForRace = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
				.deserializeObject(raceStageMapFileName);
		bigHashMapForRiderPointsInRace = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
				.deserializeObject(pointStageResultsForRaceFileName);
		mediumHashMapForRiderPointsInRace = bigHashMapForRiderPointsInRace.get(raceId);
		// if the big hash map doesn;t contain raceId then exception is thrown because hashmap goes raceid>stageid>riderid, points
		if (!bigHashMapForRiderPointsInRace.containsKey(raceId)) {
			throw new IDNotRecognisedException("RaceID does not match any in the system");
		}
		// reverse the riders and points so it is points, riderid to use later
		HashMap<Integer, Integer> reversePointsRiderHashMap = new HashMap<>();
		List<Integer> pointsList = new ArrayList<>();
		List<Integer> stageIds = stageIdsForRace.get(raceId);
		for (Integer stageId : stageIds) {
			HashMap<Integer, Integer> pointsHashMap = mediumHashMapForRiderPointsInRace.get(stageId);
			for (Map.Entry<Integer, Integer> entry : pointsHashMap.entrySet()) {
				int riderId = entry.getKey();
				int points = entry.getValue();
				pointsList.add(points);
				reversePointsRiderHashMap.put(points, riderId);
			}
			// sort in descending order so first has most points
			Collections.reverse(pointsList);
		}
		// use the reversed hashmap which will get the riderIds in order as it gets the riderId for the pointsList
		List<Integer> sortedRiderIds = new ArrayList<>();
		for (Integer points : pointsList) {
			int riderId = reversePointsRiderHashMap.get(points);
			sortedRiderIds.add(riderId);
		}
		// convert list of integers to array of integers 
		int[] finalRiderIdsList = new int[sortedRiderIds.size()];

		for (int i = 0; i < sortedRiderIds.size(); i++) {
			finalRiderIdsList[i] = sortedRiderIds.get(i);
		}

		return finalRiderIdsList;

	}

	@SuppressWarnings("unchecked")
	@Override
	public int[] getRidersMountainPointClassificationRank(int raceId) throws IDNotRecognisedException {
		String raceStageMapFileName = "res/RaceStageMap.ser";
		String mountainStagePointsInRaceFileName = "res/MountainStagePointsInRace.ser";


		HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>> bigHashMapForRiderPointsInRace = null;
		HashMap<Integer, HashMap<Integer, Integer>> mediumHashMapForRiderPointsInRace = null;
		// deserialise from the files 
		LinkedHashMap<Integer, List<Integer>> stageIdsForRace = (LinkedHashMap<Integer, List<Integer>>) SerializeUtil
				.deserializeObject(raceStageMapFileName);
		bigHashMapForRiderPointsInRace = (HashMap<Integer, HashMap<Integer, HashMap<Integer, Integer>>>) SerializeUtil
				.deserializeObject(mountainStagePointsInRaceFileName);
		mediumHashMapForRiderPointsInRace = bigHashMapForRiderPointsInRace.get(raceId);
		// if the big hash map doesn;t contain raceId then exception is thrown because hashmap goes raceid>stageid>riderid, points
		if (!bigHashMapForRiderPointsInRace.containsKey(raceId)) {
			throw new IDNotRecognisedException("RaceID does not match any in the system");
		}
		// reverse the riders and points so it is points, riderid to use later
		HashMap<Integer, Integer> reversePointsRiderHashMap = new HashMap<>();
		List<Integer> pointsList = new ArrayList<>();
		List<Integer> stageIds = stageIdsForRace.get(raceId);
		for (Integer stageId : stageIds) {
			HashMap<Integer, Integer> pointsHashMap = mediumHashMapForRiderPointsInRace.get(stageId);
			for (Map.Entry<Integer, Integer> entry : pointsHashMap.entrySet()) {
				int riderId = entry.getKey();
				int points = entry.getValue();
				pointsList.add(points);
				reversePointsRiderHashMap.put(points, riderId);
			}
			// sort in descending order so first has most points
			Collections.reverse(pointsList);
		}
		// use the reversed hashmap which will get the riderIds in order as it gets the riderId for the pointsList
		List<Integer> sortedRidersIds = new ArrayList<>();
		for (Integer points : pointsList) {
			int riderId = reversePointsRiderHashMap.get(points);
			sortedRidersIds.add(riderId);
		}
		// convert list of integers to array of integers 
		int[] finalRidersIdsList = new int[sortedRidersIds.size()];

		for (int i = 0; i < sortedRidersIds.size(); i++) {
			finalRidersIdsList[i] = sortedRidersIds.get(i);
		}

		return finalRidersIdsList;

	}

}
