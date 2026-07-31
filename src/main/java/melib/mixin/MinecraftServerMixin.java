package melib.mixin;

import melib.MelibServer;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MinecraftServer.class, remap = false)
public abstract class MinecraftServerMixin {

	@Inject(at = @At("HEAD"), method = "doTick")
	private void doTickInject(CallbackInfo ci) {
		MelibServer.fireTick();
	}

	@Inject(at = @At("TAIL"), method = "startServer")
	private void startServerInject(CallbackInfoReturnable<Boolean> cir){
		MelibServer.fireStarted();
	}

	@Inject(at = @At("HEAD"), method = "stopServer")
	private void stopServerInject(CallbackInfo ci){
		MelibServer.fireStopping();
	}
}
