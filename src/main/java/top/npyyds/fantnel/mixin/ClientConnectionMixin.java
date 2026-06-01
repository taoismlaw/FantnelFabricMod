package top.npyyds.fantnel.mixin;

import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.npyyds.fantnel.util.ConfigManager;

import java.net.InetSocketAddress;

/**
 * 客户端连接 Mixin
 * 用于拦截和修改服务器连接地址
 */
@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    private static final Logger LOGGER = LoggerFactory.getLogger("fantnel-mixin");
    
    /**
     * 拦截连接到服务器的操作
     * 如果启用了 Fantnel，则连接到本地代理而不是原始服务器
     */
    @Inject(method = "connect", at = @At("HEAD"), cancellable = true)
    private static void onConnect(InetSocketAddress address, CallbackInfoReturnable<?> cir) {
        ConfigManager config = ConfigManager.getInstance();
        
        if (!config.isEnabled()) {
            return;
        }
        
        // 获取原始服务器地址
        String originalHost = address.getHostName();
        int originalPort = address.getPort();
        
        LOGGER.info("原始服务器地址: {}:{}", originalHost, originalPort);
        
        // 在这里可以添加地址转换逻辑
        // 例如：连接到本地 Fantnel 代理
    }
}
