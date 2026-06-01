package top.npyyds.fantnel.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class FantnelClientMod implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-client");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Fantnel 客户端初始化中...");
        
        // 注册客户端事���
        ClientEventHandler.register();
        
        LOGGER.info("Fantnel 客户端初始化完成！");
    }
}
