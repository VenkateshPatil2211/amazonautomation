package core_utilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.time.Duration;

public class ConfigLoader {
	private static final ConfigLoader Driver = new ConfigLoader();
    private final Properties props = new Properties();

    private ConfigLoader() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new RuntimeException("config.properties not found in classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static ConfigLoader getInstance() { 
    	return Driver;
    	}

    public String getBaseUrl() {
    	return props.getProperty("baseUrl").trim();
    	}
    
    public String getBrowser() {
    	return props.getProperty("browser", "chrome").trim();
    	}
    
    public boolean isHeadless() {
    	return Boolean.parseBoolean(props.getProperty("headless", "false")); 
    	}
    
    public Duration getImplicitWait() {
    	return Duration.ofSeconds(Long.parseLong(props.getProperty("implicitWait", "10")));
    	}
    
    public Duration getPageLoadTimeout() {
    	return Duration.ofSeconds(Long.parseLong(props.getProperty("pageLoadTimeout", "30"))); 
    	}
    
    public boolean runSuggestionTests() {
    	return Boolean.parseBoolean(props.getProperty("runSuggestionTests", "false")); 
    	}
    
}


