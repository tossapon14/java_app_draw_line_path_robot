package com.gensurv;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class DataStorage {
    private Properties properties;
    private static DataStorage instance;

    private DataStorage() {
        properties = new Properties();
        try (InputStream input = new FileInputStream(".config.properties")) {
            properties = new Properties();
            properties.load(input);
            input.close();
        } catch (IOException io) {
            return;
        } catch (Exception e) {
            System.err.println(e);
        }

    }

    public HashMap<String, String> readStorage() {
        Map data = properties;
        @SuppressWarnings("unchecked")
        Map<String, String> data2 = (Map<String, String>) data;
        // System.out.println(data2);
        return new HashMap<String, String>(data2);
    }

    public void saveStorage(String key, String data) {
        try (OutputStream output = new FileOutputStream(".config.properties")) {
            properties.setProperty(key, data);
            properties.store(output, null);
            output.close();
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    public void deleteKey(String key) {
        try (OutputStream output = new FileOutputStream(".config.properties")) {
            properties.remove(key);
            properties.store(output, null);
            output.close();
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    public static DataStorage getInstance() {
        if (instance == null) {
            instance = new DataStorage();
        }
        return instance;
    }

}
