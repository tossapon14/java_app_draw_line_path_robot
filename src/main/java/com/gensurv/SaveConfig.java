package com.gensurv;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

public class SaveConfig {
    private Properties properties;
    private static SaveConfig instance;

    private SaveConfig()  {
         properties = new Properties();
        try (InputStream input = new FileInputStream(".configSavePath.properties")) {
            properties.load(input);
            input.close();
        }catch(IOException io){
              return;
        } catch (Exception e) {
            System.err.println(e);
        }

    }

    public String pathCurrent() {
        try {
            String path = properties.getProperty("savepath");
            return path;
        } catch (Exception e) {
            return "";
        }

    }

    public void saveCurrent(String path) {
        try (OutputStream output = new FileOutputStream(".configSavePath.properties")) {
            properties.clear();
            properties.setProperty("savepath", path);
            properties.store(output, null);
            output.close();
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    public static SaveConfig getInstance()   {
        if (instance == null) {
            instance = new SaveConfig();
        }
        return instance;
    }

}
