package volodea.fruitful.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import volodea.fruitful.storage.LocalStorageService;
import volodea.fruitful.storage.StorageException;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalStorageServiceTest {

    @TempDir
    Path tempDir;

    LocalStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new LocalStorageService(tempDir.toString());
    }

    @Test
    void storeThenLoad_returnsSameBytes() throws Exception {
        byte[] bytes = {1, 2, 3, 4};

        String key = storage.store(new ByteArrayInputStream(bytes), "png");
        Resource resource = storage.load(key);

        assertTrue(key.endsWith(".png"));
        assertArrayEquals(bytes, resource.getInputStream().readAllBytes());
    }

    @Test
    void delete_removesFile() {
        String key = storage.store(new ByteArrayInputStream(new byte[]{1}), "jpg");

        storage.delete(key);

        assertFalse(Files.exists(tempDir.resolve(key)));
    }

    @Test
    void delete_missingFile_doesNothing() {
        assertDoesNotThrow(() -> storage.delete("missing.jpg"));
    }

    @Test
    void load_missingFile_throws() {
        assertThrows(StorageException.class, () -> storage.load("missing.jpg"));
    }

    @Test
    void load_pathTraversal_throws() {
        assertThrows(StorageException.class, () -> storage.load("../secret.txt"));
    }

    @Test
    void delete_emptyKey_throws() {
        assertThrows(StorageException.class, () -> storage.delete(""));
    }

    @Test
    void store_badExtension_throws() {
        var data = new ByteArrayInputStream(new byte[]{1});
        assertThrows(StorageException.class, () -> storage.store(data, "jpg/../x"));
    }
}