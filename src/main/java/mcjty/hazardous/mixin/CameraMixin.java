package mcjty.hazardous.mixin;

import mcjty.hazardous.client.ClientFxManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraMixin {

    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void hazardous$cameraEffects(DeltaTracker delta, CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;
        var offset = ClientFxManager.getCameraOffset(delta.getGameTimeDeltaPartialTick(false));
        if (offset.yaw() != 0 || offset.pitch() != 0 || offset.roll() != 0) {
            setRotation(camera.yRot() + offset.yaw(), camera.xRot() + offset.pitch());
            camera.rotation().rotateZ(offset.roll() * Mth.DEG_TO_RAD);
            forwards.set(0, 0, -1).rotate(camera.rotation());
            up.set(0, 1, 0).rotate(camera.rotation());
            left.set(-1, 0, 0).rotate(camera.rotation());
        }
    }
}
