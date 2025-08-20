package cycling;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
/**
 *  Holds methods to serialise and deserilse objects
 */
public class SerializeUtil {
    /**
     * Serilaise object given the objec and file path
     * 
     * @param object holds Object
     * @param filePath string of what the file path is
     * @throws IOException
     */
    public static void serializeObject(Object object, String filePath) throws IOException {
        try {
            // creates new object
            FileOutputStream fileOut = new FileOutputStream(filePath);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);
            // overrides whatever is in the file with object
            objOut.writeObject(object);
            objOut.close();
            fileOut.close();
            System.out.println("Object serialized and stored in " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deserialises object given filePath
     * 
     * @param filePath string of file pathway
     */
    public static Object deserializeObject(String filePath) {
        Object deserializedObject = null;
        try {
            FileInputStream fileIn = new FileInputStream(filePath);
            ObjectInputStream objIn = new ObjectInputStream(fileIn);
            deserializedObject = objIn.readObject();
            objIn.close();
            fileIn.close();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return deserializedObject;
    }
}
