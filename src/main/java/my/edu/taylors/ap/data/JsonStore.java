package my.edu.taylors.ap.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class JsonStore<T> {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path file;
    private final Type listType;

    private JsonStore(Path file, Type listType) {
        this.file = file;
        this.listType = listType;
    }

    public static <T> JsonStore<T> of(Path file, Class<T> elementType) {
        return new JsonStore<>(file, TypeToken.getParameterized(List.class, elementType).getType());
    }

    public static <T> JsonStore<T> seeded(Path seed, Path live, Class<T> elementType) throws DataAccessException {
        if (!Files.exists(live) && Files.exists(seed)) {
            try {
                Files.createDirectories(live.toAbsolutePath().getParent());
                Files.copy(seed, live);
            } catch (IOException e) {
                throw new DataAccessException("Cannot seed " + live.getFileName() + ": " + e.getMessage(), e);
            }
        }
        return of(live, elementType);
    }

    public Path file() {
        return file;
    }

    public synchronized List<T> findAll() throws DataAccessException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<T> items = GSON.fromJson(in, listType);
            return items == null ? new ArrayList<>() : new ArrayList<>(items);
        } catch (IOException | JsonParseException e) {
            throw new DataAccessException("Cannot read " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    public List<T> findWhere(Predicate<? super T> filter) throws DataAccessException {
        return findAll().stream().filter(filter).toList();
    }

    public synchronized void saveAll(List<T> items) throws DataAccessException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            Path tmp = Files.createTempFile(parent, file.getFileName().toString(), ".tmp");
            try (Writer out = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(items, listType, out);
            }
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataAccessException("Cannot write " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    public synchronized void append(T item) throws DataAccessException {
        List<T> all = findAll();
        all.add(item);
        saveAll(all);
    }

    public static Gson gson() {
        return GSON;
    }
}
