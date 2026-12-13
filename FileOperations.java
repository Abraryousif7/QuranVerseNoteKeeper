import java.io.IOException;

public interface FileOperations {
    void saveToFile() throws IOException;
    void readFromFile() throws IOException;
    void deleteFromFile(int id) throws IOException;
}
