package cycling;
/**
 *  Holds fields and methods to make checkpoint objects
 */
public class Checkpoint {
    private int checkpointId;
    private int stageId;
    private CheckpointType type;
    private double location;
    private double averageGradient;

    /**
     * Checkpoint constructor holds data for individual checkpoints
     * 
     * @param checkpointId integer that represent the checkpoint
     * @param stageId integer that represents the stage
     * @param type represents the type of checkpoint
     * @param location double that represnts the endpoint location
     * @param averageGradient double that represents mean incline of terrain
     */

    public Checkpoint(int checkpointId, int stageId, CheckpointType type, double location, double averageGradient) {
        this.checkpointId = checkpointId;
        this.stageId = stageId;
        this.type = type;
        this.location = location;
        this.averageGradient = averageGradient;
    }
    /**
     * Gets an integer that represents checkpoint
     * 
     * @return the checkpoint identifier
     */
    public int getCheckpointId() {
        return checkpointId;
    }
    
    /**
     * Sets type of checkpoint 
     * 
     * @param type  checkpoint type
     */
    public void setType(CheckpointType type) {
        this.type = type;
    }

    /**
     * Retrives type of checkpoint
     * 
     * @return the type of checkpoint
     */
    public CheckpointType getType() {
        return type;
    } 

    /**
     * Sets the endpoint location
     * 
     * @param location double representing endpoint location
     */
    public void setLocation(double location) {
        this.location = location;
    }

    /**
     * Retrives endpoint location
     * 
     * @return the location recieved
     */
    public double getLocation() {
        return location;
    }

    /**
     * Sets incline of terrain
     * 
     * @param averageGradient double representing mean incline of terrain
     */
    public void setAverageGradient(double averageGradient) {
        this.averageGradient = averageGradient;
    }

    /**
     * Retrives mean incline of terrain
     * 
     * @return the given mean incline of terrain
     */
    public double getAverageGradient() {
        return averageGradient;
    }   

    /**
     * Sets Stageid given its integer identifier
     * 
     * @param stageId integer representing stage
     */
    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    /**
     * Retrives stage identifier
     * 
     * @return the integer stage identifier
     */
    public int getStageId() {
        return stageId;
    }

    /**
     * Creates a string format to represent the object
     * 
     * @return formatted output of object
     */
    @Override
    public String toString() {
        return "Checkpoint: {"+
                "checkpointId=" + checkpointId + 
                ", stageId=" + stageId + 
                ", type=" + type + 
                ", location=" + location +
                ", averageGradient=" + averageGradient +
                '}';
}
    }

