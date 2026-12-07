package pl.backstab.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.backstab.BackstabMod;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerMixin {

    // Knockback i kierunek hita liczone są z POZYCJI atakującego na serwerze,
    // więc przed atakiem "przenosimy" się za plecy celu, a zaraz po ataku wracamy.
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void backstab$before(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (!BackstabMod.enabled || !(target instanceof PlayerEntity)) return;
        var net = MinecraftClient.getInstance().getNetworkHandler();
        if (net == null) return;

        Vec3d forward = Vec3d.fromPolar(0f, target.getYaw());
        Vec3d behind = target.getPos().subtract(forward.multiply(1.2));

        net.sendPacket(new PlayerMoveC2SPacket.Full(
                behind.x, target.getY(), behind.z,
                target.getYaw(), player.getPitch(),
                target.isOnGround(), false));
    }

    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void backstab$after(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (!BackstabMod.enabled || !(target instanceof PlayerEntity)) return;
        var net = MinecraftClient.getInstance().getNetworkHandler();
        if (net == null) return;

        net.sendPacket(new PlayerMoveC2SPacket.Full(
                player.getX(), player.getY(), player.getZ(),
                player.getYaw(), player.getPitch(),
                player.isOnGround(), player.horizontalCollision));
    }
}
