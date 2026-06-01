package top.npyyds.fantnel.proxy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.npyyds.fantnel.FantnelFabricMod;
import top.npyyds.fantnel.util.ConfigManager;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fantnel 代理管理器
 * 负责启动和管理 Fantnel 本地代理服务
 */
public class FantnelProxyManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-proxy");
    private static FantnelProxyManager INSTANCE;
    
    private boolean initialized = false;
    private int proxyPort = 25565;
    private String proxyAddress = "127.0.0.1";
    private String fantanelExecutable;
    private Process fantanelProcess;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    
    private FantnelProxyManager() {}
    
    public static synchronized FantnelProxyManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new FantnelProxyManager();
        }
        return INSTANCE;
    }
    
    public void initialize() {
        if (initialized) return;
        
        try {
            ConfigManager config = ConfigManager.getInstance();
            this.fantanelExecutable = config.getFantnelExecutable();
            this.proxyPort = config.getProxyPort();
            this.proxyAddress = config.getProxyAddress();
            
            LOGGER.info("Fantnel 代理管理器初始化完成");
            LOGGER.info("代理地址: {}:{}", proxyAddress, proxyPort);
            
            initialized = true;
        } catch (Exception e) {
            LOGGER.error("初始化 Fantnel 代理管理器失败", e);
        }
    }
    
    /**
     * 启动 Fantnel 本地代理
     */
    public synchronized void startProxy() {
        if (fantanelProcess != null && fantanelProcess.isAlive()) {
            LOGGER.warn("Fantnel 代理已经在运行");
            return;
        }
        
        try {
            LOGGER.info("正在启动 Fantnel 代理...");
            
            // 启动 Fantnel 进程
            ProcessBuilder pb = new ProcessBuilder(fantanelExecutable);
            fantanelProcess = pb.start();
            
            // 等待代理启动
            Thread.sleep(2000);
            
            // 检查代理是否成功启动
            if (isProxyAvailable()) {
                LOGGER.info("Fantnel 代理启动成功");
            } else {
                LOGGER.error("Fantnel 代理启动失败或不可用");
                stopProxy();
            }
        } catch (Exception e) {
            LOGGER.error("启动 Fantnel 代理失败", e);
        }
    }
    
    /**
     * 停止 Fantnel 代理
     */
    public synchronized void stopProxy() {
        if (fantanelProcess != null && fantanelProcess.isAlive()) {
            try {
                LOGGER.info("正在停止 Fantnel 代理...");
                fantanelProcess.destroy();
                fantanelProcess.waitFor();
                LOGGER.info("Fantnel 代理已停止");
            } catch (InterruptedException e) {
                LOGGER.error("停止 Fantnel 代理失败", e);
                fantanelProcess.destroyForcibly();
            }
        }
    }
    
    /**
     * 检查代理是否可用
     */
    private boolean isProxyAvailable() {
        try {
            Socket socket = new Socket(proxyAddress, proxyPort);
            socket.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * 获取代理地址
     */
    public String getProxyAddress() {
        return proxyAddress;
    }
    
    /**
     * 获取代理端口
     */
    public int getProxyPort() {
        return proxyPort;
    }
    
    /**
     * 判断代理是否运行中
     */
    public boolean isProxyRunning() {
        return fantanelProcess != null && fantanelProcess.isAlive();
    }
    
    /**
     * 销毁资源
     */
    public void shutdown() {
        stopProxy();
        executor.shutdown();
    }
}
