package volodea.fruitful.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class LocalStorageService implements StorageService{

    private static final Pattern SAFE_EXTENSION = Pattern.compile("^[a-z0-9]{1,5}$");

    private final Path root;

    public LocalStorageService(@Value("${storage.local.root}") String rootDir) {
        this.root = Path.of(rootDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new StorageException("Can not create storage directory " + root, e);
        }
    }

    @Override
    public String store(InputStream data, String extension) {
        if(extension == null || !SAFE_EXTENSION.matcher(extension).matches()) {
            throw new StorageException("Invalid extension");
        }

        String key = UUID.randomUUID() + "." + extension;

        try {
            Files.copy(data, resolveSafe(key));
        } catch (IOException e) {
            throw new StorageException("Problems with copy in storage", e);
        }

        return key;
    }

    @Override
    public Resource load(String key) {
        Path path = resolveSafe(key);
        if(!Files.isReadable(path)) {
            throw new StorageException("File not found: " + key);
        }

        return new FileSystemResource(path);
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolveSafe(key));
        } catch (IOException e) {
            throw new StorageException("Problems with deleting file", e);
        }
    }

    private Path resolveSafe(String key) {
        try {
            Path path = root.resolve(key).normalize();
            if (!root.equals(path.getParent())) {
                throw new StorageException("Invalid key");
            }
            return path;
        } catch (InvalidPathException e) {
            throw new StorageException("Invalid key", e);
        }
    }
}
