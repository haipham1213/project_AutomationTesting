package com.haipham.automation.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Reads test data from JSON files under src/test/resources/testdata (classpath based, no absolute paths).
 */
public final class JsonDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String DATA_FOLDER = "testdata/";

    private JsonDataReader() {
    }

    public static <T> T read(String fileName, Class<T> type) {
        try (InputStream in = open(fileName)) {
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot parse test data file " + fileName, e);
        }
    }

    public static <T> List<T> readList(String fileName, Class<T> itemType) {
        CollectionType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, itemType);
        try (InputStream in = open(fileName)) {
            return MAPPER.readValue(in, listType);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot parse test data file " + fileName, e);
        }
    }

    private static InputStream open(String fileName) {
        InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(DATA_FOLDER + fileName);
        if (in == null) {
            throw new IllegalStateException("Test data file not found: " + DATA_FOLDER + fileName);
        }
        return in;
    }
}
