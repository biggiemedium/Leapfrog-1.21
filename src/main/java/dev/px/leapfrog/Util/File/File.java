package dev.px.leapfrog.Util.File;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.EncryptionUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public abstract class File {
    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path filePath;
    protected JsonObject config;
    private final boolean encrypted;

    public File(String fileName, String directory) {
        this(fileName, directory, false);
    }

    public File(String fileName, String directory, boolean encrypted) {
        this.encrypted = encrypted;
        String extension = encrypted ? ".enc" : ".json";
        this.filePath = Paths.get(Leapfrog.NAME + "/" + directory, fileName + extension);
        this.config = new JsonObject();
        createDirectory();
        initializeConfig();
    }

    private void createDirectory() {
        try {
            Files.createDirectories(filePath.getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initializeConfig() {
        String content = read();
        if (content != null) {
            try {
                this.config = JsonParser.parseString(content).getAsJsonObject();
            } catch (Exception e) {
                e.printStackTrace();
                this.config = new JsonObject();
            }
        }
    }

    protected String read() {
        try {
            if (Files.exists(filePath)) {
                byte[] data = Files.readAllBytes(filePath);
                String content = new String(data);

                if (encrypted) {
                    return EncryptionUtil.decrypt(content);
                }
                return content;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    protected void write() {
        try {
            String jsonContent = GSON.toJson(config);

            if (encrypted) {
                String encryptedContent = EncryptionUtil.encrypt(jsonContent);
                Files.write(filePath, encryptedContent.getBytes());
            } else {
                Files.write(filePath, jsonContent.getBytes());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void writeValue(String key, String value) {
        config.addProperty(key, value);
        write();
    }

    protected void writeValue(String key, Number value) {
        config.addProperty(key, value);
        write();
    }

    protected void writeValue(String key, Boolean value) {
        config.addProperty(key, value);
        write();
    }

    protected String readString(String key, String defaultValue) {
        return config.has(key) ? config.get(key).getAsString() : defaultValue;
    }

    protected double readDouble(String key, double defaultValue) {
        return config.has(key) ? config.get(key).getAsDouble() : defaultValue;
    }

    protected int readInt(String key, int defaultValue) {
        return config.has(key) ? config.get(key).getAsInt() : defaultValue;
    }

    protected boolean readBoolean(String key, boolean defaultValue) {
        return config.has(key) ? config.get(key).getAsBoolean() : defaultValue;
    }

    /**
     * Batch write operations for better performance
     */
    protected void batchWrite(Runnable operations) {
        operations.run();
        write();
    }

    /**
     * Checks if the config file exists
     */
    public boolean exists() {
        return Files.exists(filePath);
    }

    /**
     * Deletes the config file
     */
    public boolean delete() {
        try {
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public abstract void save();
    public abstract void load();
}