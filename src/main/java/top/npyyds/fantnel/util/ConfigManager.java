package top.npyyds.fantnel.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Fantnel 配置管理器
 */
public class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-config");
    private static ConfigManager INSTANCE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    private JsonObject config;
    private final Path configPath;
    
    private ConfigManager() {
        // 获取 .minecraft/config/fantnel 目录
        Path minecraftDir = Paths.get(System.getProperty("user.dir"));
        this.configPath = minecraftDir.resolve("config").resolve("fantnel.json");
        
        loadConfig();
    }
    
    public static synchronized ConfigManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ConfigManager();
        }
        return INSTANCE;
    }
    
    /**
     * 加载配置文件
     */
    private void loadConfig() {
        try {
            if (Files.exists(configPath)) {
                try (FileReader reader = new FileReader(configPath.toFile())) {
                    config = GSON.fromJson(reader, JsonObject.class);
                    LOGGER.info("配置文件加载成功: {}", configPath);
                }
            } else {
                config = createDefaultConfig();
                saveConfig();
            }
        } catch (IOException e) {
            LOGGER.error("加载配置文件失败", e);
            config = createDefaultConfig();
        }
    }
    
    /**
     * 创建默认配置
     */
    private JsonObject createDefaultConfig() {
        JsonObject defaultConfig = new JsonObject();
        defaultConfig.addProperty("fantnel_executable", "./fantnel.exe");
        defaultConfig.addProperty("proxy_address", "127.0.0.1");
        defaultConfig.addProperty("proxy_port", 25565);
        defaultConfig.addProperty("auto_start_proxy", true);
        defaultConfig.addProperty("enabled", true);
        return defaultConfig;
    }
    
    /**
     * 保存配置文件
     */
    public synchronized void saveConfig() {
        try {
            Files.createDirectories(configPath.getParent());
            try (FileWriter writer = new FileWriter(configPath.toFile())) {
                GSON.toJson(config, writer);
                LOGGER.info("配置文件保存成功: {}", configPath);
            }
        } catch (IOException e) {
            LOGGER.error("保存配置文件失败", e);
        }
    }
    
    // Getters
    public String getFantnelExecutable() {
        return config.get("fantnel_executable").getAsString();
    }
    
    public String getProxyAddress() {
        return config.get("proxy_address").getAsString();
    }
    
    public int getProxyPort() {
        return config.get("proxy_port").getAsInt();
    }
    
    public boolean isAutoStartProxy() {
        return config.get("auto_start_proxy").getAsBoolean();
    }
    
    public boolean isEnabled() {
        return config.get("enabled").getAsBoolean();
    }
    
    // Setters
    public void setFantnelExecutable(String path) {
        config.addProperty("fantnel_executable", path);
        saveConfig();
    }
    
    public void setAutoStartProxy(boolean autoStart) {
        config.addProperty("auto_start_proxy", autoStart);
        saveConfig();
    }
    
    public void setEnabled(boolean enabled) {
        config.addProperty("enabled", enabled);
        saveConfig();
    }
}
