package dev.px.leapfrog.Util.File;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.px.leapfrog.Leapfrog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public abstract class File {
    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path filePath;
    protected JsonObject config;

    public File(String fileName, String directory) {
        this.filePath = Paths.get(Leapfrog.NAME + "/" + directory, fileName + ".json");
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
                return new String(Files.readAllBytes(filePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    protected void write() {
        try {
            Files.write(filePath, GSON.toJson(config).getBytes());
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

    public abstract void save();
    public abstract void load();
}