package top.npyyds.fantnel.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.screen.ScreenEvents;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.npyyds.fantnel.proxy.FantnelProxyManager;
import top.npyyds.fantnel.util.ConfigManager;

/**
 * 客户端事件处理器
 */
@Environment(EnvType.CLIENT)
public class ClientEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-client-event");
    
    private static boolean proxyStarted = false;
    
    public static void register() {
        // 注册多人游戏屏幕事件
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof MultiplayerScreen) {
                onMultiplayerScreenOpen();
            }
        });
    }
    
    /**
     * 多人游戏屏幕打开时触发
     */
    private static void onMultiplayerScreenOpen() {
        ConfigManager config = ConfigManager.getInstance();
        
        if (!config.isEnabled()) {
            LOGGER.debug("Fantnel Mod 已禁用");
            return;
        }
        
        if (!proxyStarted && config.isAutoStartProxy()) {
            FantnelProxyManager manager = FantnelProxyManager.getInstance();
            
            if (!manager.isProxyRunning()) {
                LOGGER.info("自动启动 Fantnel 代理");
                manager.startProxy();
                proxyStarted = true;
            }
        }
    }
    
    /**
     * 连接到服务器时触发
     */
    public static void onServerConnect(String serverAddress, int port) {
        LOGGER.debug("正在连接到服务器: {}:{}", serverAddress, port);
    }
    
    /**
     * 断开连接时触发
     */
    public static void onServerDisconnect() {
        LOGGER.debug("已断开连接");
    }
}
