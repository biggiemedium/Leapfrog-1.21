package dev.px.leapfrog.Util.File;

import com.google.gson.*;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public abstract class File implements Global {

    private String fileName;
    private String mainDirectory;
    private String subDirectory;

    public Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public File(String fileName, String subDirectory) {
        this.fileName = fileName;
        this.mainDirectory = Leapfrog.NAME;
        this.subDirectory = subDirectory;
        try {
            createDirectories();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Creates necessary directories for the file
     */
    public void createDirectories() throws IOException {
        Path directoryPath = Paths.get(mainDirectory, subDirectory);
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
        }
    }

    /**
     * Get the complete path to the file
     */
    public Path getPath() {
        return Paths.get(mainDirectory, subDirectory, fileName + ".json");
    }

    public abstract void save();

    public abstract void load();

    public String getMainDirectory() {
        return mainDirectory;
    }

    public void setMainDirectory(String mainDirectory) {
        this.mainDirectory = mainDirectory;
    }

    public String getSubDirectory() {
        return subDirectory;
    }

    public void setSubDirectory(String subDirectory) {
        this.subDirectory = subDirectory;
    }

    public Gson getGSON() {
        return GSON;
    }

    /**
     * Read data from the file
     * @param classOfT Class of the object to read
     * @param <T> Type of the object
     * @return The read object or null if failed
     */
    protected <T> T readData(Class<T> classOfT) {
        try {
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                T data = GSON.fromJson(json, classOfT);
                System.out.println("Successfully loaded " + fileName + " from: " + getPath().toString());
                return data;
            } else {
                System.out.println("File does not exist: " + getPath().toString());
                return null;
            }
        } catch (IOException e) {
            System.err.println("Failed to load " + fileName + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Read an integer value from the file with a specific key
     * @param key The key of the integer value
     * @param defaultValue The default value to return if the key doesn't exist
     * @return The integer value
     */
    protected int readInt(String key, int defaultValue) {
        try {
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

                if (jsonObject.has(key) && jsonObject.get(key).isJsonPrimitive()) {
                    JsonPrimitive primitive = jsonObject.getAsJsonPrimitive(key);
                    if (primitive.isNumber()) {
                        return primitive.getAsInt();
                    }
                }

                return defaultValue;
            } else {
                return defaultValue;
            }
        } catch (Exception e) {
            System.err.println("Failed to read int value for key " + key + ": " + e.getMessage());
            return defaultValue;
        }
    }

    /**
     * Read a double value from the file with a specific key
     * @param key The key of the double value
     * @param defaultValue The default value to return if the key doesn't exist
     * @return The double value
     */
    protected double readDouble(String key, double defaultValue) {
        try {
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

                if (jsonObject.has(key) && jsonObject.get(key).isJsonPrimitive()) {
                    JsonPrimitive primitive = jsonObject.getAsJsonPrimitive(key);
                    if (primitive.isNumber()) {
                        return primitive.getAsDouble();
                    }
                }

                return defaultValue;
            } else {
                return defaultValue;
            }
        } catch (Exception e) {
            System.err.println("Failed to read double value for key " + key + ": " + e.getMessage());
            return defaultValue;
        }
    }

    /**
     * Read a boolean value from the file with a specific key
     * @param key The key of the boolean value
     * @param defaultValue The default value to return if the key doesn't exist
     * @return The boolean value
     */
    protected boolean readBoolean(String key, boolean defaultValue) {
        try {
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

                if (jsonObject.has(key) && jsonObject.get(key).isJsonPrimitive()) {
                    JsonPrimitive primitive = jsonObject.getAsJsonPrimitive(key);
                    if (primitive.isBoolean()) {
                        return primitive.getAsBoolean();
                    }
                }

                return defaultValue;
            } else {
                return defaultValue;
            }
        } catch (Exception e) {
            System.err.println("Failed to read boolean value for key " + key + ": " + e.getMessage());
            return defaultValue;
        }
    }

    /**
     * Read a string value from the file with a specific key
     * @param key The key of the string value
     * @param defaultValue The default value to return if the key doesn't exist
     * @return The string value
     */
    protected String readString(String key, String defaultValue) {
        try {
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

                if (jsonObject.has(key) && jsonObject.get(key).isJsonPrimitive()) {
                    JsonPrimitive primitive = jsonObject.getAsJsonPrimitive(key);
                    if (primitive.isString()) {
                        return primitive.getAsString();
                    }
                }

                return defaultValue;
            } else {
                return defaultValue;
            }
        } catch (Exception e) {
            System.err.println("Failed to read string value for key " + key + ": " + e.getMessage());
            return defaultValue;
        }
    }

    /**
     * Write a primitive value to the file with a specific key
     * @param key The key of the value
     * @param value The value to write
     * @return true if written successfully
     */
    protected boolean writeValue(String key, Object value) {
        try {
            JsonObject jsonObject;

            // Read existing data or create new object
            if (Files.exists(getPath())) {
                String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
                jsonObject = JsonParser.parseString(json).getAsJsonObject();
            } else {
                jsonObject = new JsonObject();
            }

            // Add or update the value
            if (value instanceof String) {
                jsonObject.addProperty(key, (String) value);
            } else if (value instanceof Number) {
                jsonObject.addProperty(key, (Number) value);
            } else if (value instanceof Boolean) {
                jsonObject.addProperty(key, (Boolean) value);
            } else if (value instanceof Character) {
                jsonObject.addProperty(key, (Character) value);
            } else {
                jsonObject.add(key, GSON.toJsonTree(value));
            }

            // Write back to file
            String json = GSON.toJson(jsonObject);
            Files.write(getPath(), json.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return true;
        } catch (Exception e) {
            System.err.println("Failed to write value for key " + key + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

}
