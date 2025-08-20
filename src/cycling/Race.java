package cycling;

import java.io.Serializable;

/**
 *  Holds fields and methods to make race
 */
public class Race implements Serializable {
    private int raceId;
    private String name;
    private String description;
    private int numberOfStages;
    private double totalLength;
	private static final long serialVersionUID = 1L;

    /**
     * Race conctructor holds data for individual races
     * 
     * @param raceId integer representing race
     * @param name string of the name of race
     * @param description string that holds 
     * @param numberOfStages intger for the amount of stages
     * @param totalLength double acumulate length of race 
     */
    public Race(int raceId, String name, String description, int numberOfStages, double totalLength) {
        this.raceId = raceId;
        this.name = name;
        this.description = description;
        this.numberOfStages = numberOfStages;
        this.totalLength = totalLength;
    }

    /**
     * Sets intger identifer for race
     * 
     * @param raceId integer idenitfier for race
     */
    public void setRaceId(int raceId) {
        this.raceId = raceId;
    }
    
    /**
     * Retrives an integer that represents race
     * 
     * @return the race identifier
     */
    public int getRaceId() {
        return raceId;
    }

    /**
     * Sets string name of race
     * 
     * @param name string idenitfier for race
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrives the name of race
     * 
     * @return the race name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets string description of race
     * 
     * @param description string descripton of race
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Retrives description of race
     * 
     * @return given descritption
     */
    public String getDescription() {
        return description;
    }

    public void setNumberOfStages(int numberOfStages) {
        this.numberOfStages = numberOfStages;
    }

    /**
     * Retrives an integer that represents amount of stages
     * 
     * @return intger amount of stages
     */
    public int getNumberOfStages() {
        return numberOfStages;
    }

    /**
     * Sets double of summed length
     * 
     * @param totalLength double of summed total
     */
    public void setTotalLength(double totalLength) {
        this.totalLength = totalLength;
    }

    /**
     * Retrives an integer that is the summed race length
     * 
     * @return summed total as double
     */
    public double getTotalLength() {
        return totalLength;
    }

    /**
     * Creates a string format to represent the object
     * 
     * @return formatted output of object
     */
    @Override
    public String toString() {
        return "Race: {" +
                "raceId=" + raceId + 
                ", name=" + name + // possible scanner
                ", description=" + description + '\'' +
                ", numberOfStages=" + numberOfStages +
                ", totalLength=" + totalLength +
                '}';



}}