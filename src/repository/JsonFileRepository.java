package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import util.SimpleJson;

/**
 * Extends InMemoryRepository so every change is also saved locally in a JSON file,
 * and existing records are loaded back automatically on startup.
 */
public class JsonFileRepository<T, ID> extends InMemoryRepository<T, ID> {
    private final Path filePath;
    private final Function<T, Map<String, Object>> toMap;
    private final Function<Map<String, String>, T> fromMap;

    public JsonFileRepository(
            Function<T, ID> idExtractor,
            Path filePath,
            Function<T, Map<String, Object>> toMap,
            Function<Map<String, String>, T> fromMap) {
        super(idExtractor);
        this.filePath = filePath;
        this.toMap = toMap;
        this.fromMap = fromMap;
        loadFromFile();
    }

    @Override
    public void save(T entity) {
        super.save(entity);
        saveToFile();
    }

    @Override
    public void update(ID id, T entity) {
        super.update(id, entity);
        saveToFile();
    }

    @Override
    public void delete(ID id) {
        super.delete(id);
        saveToFile();
    }

    private void loadFromFile() {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            String json = Files.readString(filePath);
            List<Map<String, String>> rows = SimpleJson.parse(json);
            for (Map<String, String> row : rows) {
                super.save(fromMap.apply(row));
            }
        } catch (IOException ex) {
            throw new RuntimeException("Could not load data from " + filePath + ": " + ex.getMessage(), ex);
        }
    }

    private void saveToFile() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            List<Map<String, Object>> rows = new ArrayList<>();
            for (T item : findAll()) {
                rows.add(toMap.apply(item));
            }
            String json = SimpleJson.stringify(rows);
            Files.writeString(filePath, json);
        } catch (IOException ex) {
            throw new RuntimeException("Could not save data to " + filePath + ": " + ex.getMessage(), ex);
        }
    }
}
