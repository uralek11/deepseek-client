package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.RotationEvent;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
   @Unique
   private float savedYaw;
   @Unique
   private float savedPitch;

   @Inject(
      method = "handleMovePlayer",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;setValuesFromPositionPacket(Lnet/minecraft/world/entity/PositionMoveRotation;Ljava/util/Set;Lnet/minecraft/world/entity/Entity;Z)Z"
      )
   )
   private void saveRotationBefore(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      Player var3 = Minecraft.getInstance().player;
      if (var3 != null) {
         this.savedYaw = var3.getYRot();
         this.savedPitch = var3.getXRot();
      }
   }

   @Inject(
      method = "handleMovePlayer",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;setValuesFromPositionPacket(Lnet/minecraft/world/entity/PositionMoveRotation;Ljava/util/Set;Lnet/minecraft/world/entity/Entity;Z)Z",
         shift = Shift.AFTER
      )
   )
   private void handleNoRotatePosition(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      Player var3 = Minecraft.getInstance().player;
      if (var3 != null) {
         RotationEvent var4 = new RotationEvent(var3.getYRot(), var3.getXRot());
         EventBus.post(var4);
         if (var4.isCancelled()) {
            var3.setYRot(this.savedYaw);
            var3.setXRot(this.savedPitch);
         } else {
            var3.setYRot(var4.getYaw());
            var3.setXRot(var4.getPitch());
         }
      }
   }

   @Inject(method = "handleRotatePlayer", at = @At("HEAD"))
   private void saveRotationBeforeRotate(ClientboundPlayerRotationPacket var1, CallbackInfo var2) {
      Player var3 = Minecraft.getInstance().player;
      if (var3 != null) {
         this.savedYaw = var3.getYRot();
         this.savedPitch = var3.getXRot();
      }
   }

   @Inject(method = "handleRotatePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setOldRot()V"))
   private void handleNoRotateRotation(ClientboundPlayerRotationPacket var1, CallbackInfo var2) {
      Player var3 = Minecraft.getInstance().player;
      if (var3 != null) {
         RotationEvent var4 = new RotationEvent(var3.getYRot(), var3.getXRot());
         EventBus.post(var4);
         if (var4.isCancelled()) {
            var3.setYRot(this.savedYaw);
            var3.setXRot(this.savedPitch);
         } else {
            var3.setYRot(var4.getYaw());
            var3.setXRot(var4.getPitch());
         }
      }
   }
}
