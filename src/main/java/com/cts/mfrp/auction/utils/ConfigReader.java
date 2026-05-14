package com.cts.mfrp.auction.utils;

import com.cts.mfrp.auction.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        String env = System.getProperty("env", "default");
        String configFile = "staging".equals(env)
                ? "src/test/resources/config-staging.properties"
                : AppConstants.CONFIG_PATH;
        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties = new Properties();
            properties.load(fis);
            logger.info("Loaded configuration from: {}", configFile);
        } catch (IOException e) {
            logger.error("Failed to load config file: {}", e.getMessage());
            throw new RuntimeException("Cannot load config: " + configFile, e);
        }
    }

    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Config key not found: {}", key);
        }
        return value;
    }

    public static String getBrowser() {
        return properties.getProperty("browser", AppConstants.CHROME_BROWSER);
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url", AppConstants.BASE_URL);
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(properties.getProperty("headless", "false"));
    }

    public static String getAdminEmail()      { return properties.getProperty("admin.email"); }
    public static String getAdminPassword()   { return properties.getProperty("admin.password"); }
    public static String getSellerEmail()     { return properties.getProperty("seller.email"); }
    public static String getSellerPassword()  { return properties.getProperty("seller.password"); }
    public static String getBuyerEmail()      { return properties.getProperty("buyer.email"); }
    public static String getBuyerPassword()   { return properties.getProperty("buyer.password"); }
    public static String getVerifierEmail()   { return properties.getProperty("verifier.email"); }
    public static String getVerifierPassword(){ return properties.getProperty("verifier.password"); }
}
