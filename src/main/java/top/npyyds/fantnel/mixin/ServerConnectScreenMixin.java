package top.npyyds.fantnel.mixin;

import net.minecraft.client.gui.screen.ConnectScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.npyyds.fantnel.client.ClientEventHandler;

/**
 * 服务器连接屏幕 Mixin
 * 用于在连接到服务器前执行 Fantnel 初始化
 */
@Mixin(ConnectScreen.class)
public class ServerConnectScreenMixin {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-connect-mixin");
    
    @Inject(method = "connect", at = @At("HEAD"))
    private static void onConnect(String address, int port, CallbackInfo ci) {
        LOGGER.info("尝试连接到服务器: {}:{}", address, port);
        ClientEventHandler.onServerConnect(address, port);
    }
}
