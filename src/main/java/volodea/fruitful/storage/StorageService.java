package volodea.fruitful.storage;

import org.springframework.core.io.Resource;

import java.io.InputStream;

public interface StorageService {
    String store(InputStream data, String extension);

    Resource load(String key);

    void delete(String key);
}
