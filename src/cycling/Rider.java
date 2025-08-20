package cycling;

import java.io.Serializable;

/**
 * Holds fields and methods to make a rider
 */
public class Rider implements Serializable {
    private static final long serialVersionUID = 1L;
    private int teamId;
    private int riderId;
    private String name;
    private int yearOfBirth; 

    /**
     * Constructor holds data for indivdual rider
     * 
     * @param teamId integer representing team identifier
     * @param riderId iteger representing rider indentifier
     * @param name string containing name
     * @param yearOfBirth integer containing year of birth 
     */
    public Rider(int teamId, int riderId, String name, int yearOfBirth) {
        this.teamId = teamId;
        this.riderId = riderId;
        this.name = name;
        this.yearOfBirth = yearOfBirth;
    }


    /**
     * Sets teamId for rider being modified
     * 
     * @param teamId integer representing team identifier
     */
    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    /**
     * Retrieves teamId for rider object
     * @return identifier for team
     */
    public int getTeamId() {
        return this.teamId;
    }

    /**
     * Set identifier of rider 
     * 
     * @param riderId integer representing identifier of rider
     */
    public void setRiderId(int riderId) {
        this.riderId = riderId;
    }
   
    /**
     * Retrieve identifier of rider
     * 
     * @return integer identifier of rider
     */
    public int getRiderId() {
        return this.riderId;
    }

    /**
     * Sets rider name
     * 
     * @param name string containing rider's name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrieves name of rider
     * 
     * @return rider's name as string
     */
    public String getName() {
        return this.name;
    }

    /**
     * Sets year of birth of rider 
     * 
     * @param yearOfBirth integer containing year of birth
     */
    public void setYearOfBirth(int yearOfBirth) {
        this.yearOfBirth = yearOfBirth;
    }
    
    /**
     * Retrieves year of birth of rider
     * 
     * @return yearOfBirth as an integer
     */
    public int getYearOfBirth() {
        return this.yearOfBirth;
    }

    /**
     * Method to change instance of object into a string format
     * 
     * @return formatted string containing rider object data
     */
    @Override
    public String toString() {
        return "Rider{" +
                "teamId=" + teamId + 
                ", riderId=" + riderId + // possible scanner
                ", name='" + name + '\'' +
                ", birthdate=" + yearOfBirth +
                '}';
}









}
