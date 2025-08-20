package cycling;

import java.io.Serializable;
import java.util.List;

/**
 * Holds fields and methods to make a team
 */
public class Team implements Serializable {
    private int teamId;
    private String name;
    private String description;
    private List<Integer> listOfRiderIds;
    private static final long serialVersionUID = 1L;

    /**
     * Constructor holds data for indivdual teams
     * 
     * @param teamId integer representing team identifier
     * @param name string containing name
     * @param description string containing description of team
     * @param listOfRiderIds list containing all riders in the team
     */
    public Team(int teamId, String name, String description, List<Integer> listOfRiderIds) {
        this.teamId = teamId;
        this.name = name;
        this.description = description;
        this.listOfRiderIds = listOfRiderIds;
    }

    /**
     * Retrieves teams identifier
     * 
     * @return integer representing team
     */
    public int getTeamId() {
        return this.teamId;
    }

    /**
     * Sets the team identifier
     * 
     * @param teamId integer representing team identifier
     */
    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    /**
     * Retrieves name of team
     * 
     * @return team's name as string
     */
    public String getName() {
        return this.name;
    }
 

    /**
     * Set team name
     * 
     * @param name string containing team's name
     */
    public void setName(String name) {
        this.name = name;
    }
    /**
     * Retrieves description of the team
     * 
     * @return team's descritption as string
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Sets team name
     * 
     * @param name string containing team's name
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Retrieves the list of riders in the team
     * 
     * @return team's riders as an intger list
     */
    public List<Integer> getListOfRiderIds() {
        return this.listOfRiderIds;
    }

    /**
     * Sets the list of riders ids in the team 
     * 
     * @param listOfRiderIds intger list of rider identifiers
     */
    public void setListOfRidersIds(List<Integer> listOfRiderIds) {
        this.listOfRiderIds = listOfRiderIds;
    }

    /**
     * Creates a string format to represent the object
     * 
     * @return formatted output of object
     */
    @Override
    public String toString() {
        return "Stage: {" +
                "teamId=" + teamId +
                ", name=" + name +
                ", description=" + description + '\'' +
                ", ListOfRiderIds=" + listOfRiderIds +
                '}';
    }

}
