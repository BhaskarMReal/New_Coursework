package cycling;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Class holds fields and methods to make a stage
 */
public class Stage implements Serializable {
    private int stageId;
    private String stageName;
    private String description;
    private double length;
    private LocalDateTime startTime;
    private StageType type;
    private List<Integer> checkpoints;
    private StageState stageState;
	private static final long serialVersionUID = 1L;
    
    /**
     * Constructor holds data for a stage
     * 
     * @param stageId integer respresenting identifier of stage
     * @param stageName string containing stage name
     * @param description string containing stage description
     * @param length double containing total length of stage
     * @param startTime LocalDateTime representing start time of stage
     * @param type StageType representing the type of stage 
     * @param checkpoints list of checkpointIds storing checkpoints
     * @param stageState StageState enum representing state of stage
     */
    public Stage(int stageId, String stageName, String description, double length, LocalDateTime startTime, 
    StageType type, List<Integer> checkpoints, StageState stageState) {
        this.stageId = stageId; // needed
        this.stageName = stageName; // needed
        this.description = description; // needed
        this.length = length; // needed
        this.startTime = startTime; // meeded
        this.type = type; // needed
        this.checkpoints = checkpoints; 
        this.stageState = stageState; 
    }

    /**
     * Sets stage identifier
     * 
     * @param stageId integer respresenting identifier of stage
     */
    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    /**
     * Retrieves identifier of stage
     * 
     * @return integer respresenting stage identifier
     */
    public int getStageId() {
        return stageId;
    }

    /**
     * Sets stage name
     * 
     * @param stageName string containing the name of the stage
     */
    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    /**
     * Retrieves stage name
     * 
     * @return string containing name of the stage
     */
    public String getStageName() {
        return stageName;
    }

    /**
     * Sets description of stage
     * 
     * @param description string of description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Retrieves description of stage
     * 
     * @return string of description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets length of stage
     * 
     * @param length double representing total length of the stage
     */
    public void setLength(double length) {
        this.length = length;
    }

    /**
     * Retrieves total length of stage
     * 
     * @return total length of the stage
     */
    public double getLength() {
        return this.length;
    }

    /**
     * Sets the start time of a stage
     * 
     * @param startTime LocalDateTime representing the date and time 
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Retrieves start time of stage
     * 
     * @return start time as LocalDateTime which holds time and date  
     */
    public LocalDateTime getStartTime() {
        return this.startTime;
    }

    /**
     * Sets type of stage
     * 
     * @param type enum of StageType
     */
    public void setType(StageType type) {
        this.type = type;
    }
    
    /**
     * Retrieves the type of stage
     * 
     * @return enum of type of stage
     */
    public StageType getType() {
        return type;
    }

    /**
     * Sets list of checkpoints for stage
     * 
     * @param checkpoints list of checkpointIds that respresent an identifier of a checkpoint
     */
    public void setCheckpoints(List<Integer> checkpoints) {
        this.checkpoints = checkpoints;
    }

    /**
     * Retrieves checkpoint identifiers in stage
     * 
     * @return list of integers containing checkpointId
     */
    public List<Integer> getCheckpoints() {
        return checkpoints;
    }

    /**
     * Sets stage state
     * 
     * @param stageState enum of stageState
     */
    public void setStageState(StageState stageState) {
        this.stageState = stageState;
    }

    /**
     * Retrieves state of stage
     * 
     * @return enum of state of stage
     */
    public StageState getStageState() {
        return stageState;
    }

    /**
     * Method to override standard formatting in order to create custom format
     * @return custom formatting for stage object 
     */
    @Override
    public String toString() {
        return "Stage: {"+
                "stageId=" + stageId + 
                ", name=" + stageName + 
                ", description=" + description + '\'' +
                ", length=" + length +
                ", startTime=" + startTime +
                ", StageType=" + type + 
                ", checkpointIds=" + checkpoints +
                '}';
}



}
