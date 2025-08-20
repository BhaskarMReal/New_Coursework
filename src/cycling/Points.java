package cycling;

/**
 * This class holds arrays of points for different {@link CheckpointType} and {@link StageType}
 */
public class Points {
    
    private static final int[] flatStagePoints = { 50, 30, 20, 18, 16, 14, 12, 10, 8, 7, 6, 5, 4, 3, 2 };
    private static final int[] mediumMountainStagePoints = { 30, 25, 22, 19, 17, 15, 13, 11, 9, 7, 6, 5, 4, 3, 2 };
    private static final int[] highMountainStagePoints = { 20, 17, 15, 13, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 };
    private static final int[] timeTrialStagePoints = { 20, 17, 15, 13, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 };
    private static final int[] intermediateSprintPoints = { 20, 17, 15, 13, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 };
    private static final int[] mountain4CPoints = { 1 };
    private static final int[] mountain3CPoints = { 2, 1 };
    private static final int[] mountain2CPoints = { 5, 3, 2, 1 };
    private static final int[] mountain1CPoints = { 10, 8, 6, 4, 2, 1 };
    private static final int[] mountainHCPoints = { 20, 15, 12, 10, 8, 6, 4, 2 };

    /**
     * Retrieves FLAT stage points
     * 
     * @return array of points
     */
    public static int[] getFlatStagePoints() {
        return flatStagePoints;
    }

    /**
     * Retrieves Medium Mountain stage points
     * 
     * @return array of points
     */
    public static int[] getMediumMountainStagePoints() {
        return mediumMountainStagePoints;
    }

    /**
     * Retrieves High Mountain stage points
     * 
     * @return array of points
     */
    public static int[] getHighMountainStagePoints() {
        return highMountainStagePoints;
    }

    /**
     * Retrieves Time trial stage points
     * 
     * @return array of points
     */
    public static int[] getTimeTrialStagePoints() {
        return timeTrialStagePoints;
    }

    /**
     * Retrieves C4 Mountain checkpoint points
     * 
     * @return array of points
     */
    public static int[] getMountain4CPoints() {
        return mountain4CPoints;
    }

    /**
     * Retrieves C3 Mountain Checkpoint points
     * 
     * @return array of points
     */
    public static int[] getMountain3CPoints() {
        return mountain3CPoints;
    }

    /**
     * Retrieves C2 Mountain Checkpoint points
     * 
     * @return array of points
     */
    public static int[] getMountain2CPoints() {
        return mountain2CPoints;
    }

    /**
     * Retrieves C1 Mountain Checkpoint points
     * 
     * @return array of points
     */
    public static int[] getMountain1CPoints() {
        return mountain1CPoints;
    }

    /**
     * Retrieves HC Mountain Checkpoint points
     * 
     * @return array of points
     */
    public static int[] getMountainHCPoints() {
        return mountainHCPoints;
    }

    /**
     * Retrieves  SPRINT checkpointpoints
     * 
     * @return array of points
     */
    public static int[] getIntermediateSprintPoints() {
        return intermediateSprintPoints;
    }

}
