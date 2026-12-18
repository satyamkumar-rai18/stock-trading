import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Saves and loads PlatformState using Java object serialization. */
public final class DataStore {
    private DataStore() {}

    public static void save(PlatformState state, String path) throws IOException {
        File target = new File(path);
        File tmp = new File(path + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
            out.writeObject(state);
        }
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /** Loads saved state, or returns a brand-new platform if no usable save file exists. */
    public static PlatformState load(String path) {
        File f = new File(path);
        if (f.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(f)))) {
                return (PlatformState) in.readObject();
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.out.println("[!] Could not read save file (" + e.getMessage() + "). Starting fresh.");
            }
        }
        return new PlatformState(Market.createDefault());
    }
}
