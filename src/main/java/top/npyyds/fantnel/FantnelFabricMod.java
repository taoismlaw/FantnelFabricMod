package top.npyyds.fantnel;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.npyyds.fantnel.proxy.FantnelProxyManager;

public class FantnelFabricMod implements ModInitializer {
    public static final String MOD_ID = "fantnel-fabric-mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Fantnel Fabric Mod 初始化中...");
        
        // 初始化代理管理器
        FantnelProxyManager.getInstance().initialize();
        
        LOGGER.info("Fantnel Fabric Mod 初始化完成！");
    }
}
