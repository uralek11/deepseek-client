package sg.mx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ClientPacketEvent;
import sg.ec.ContainerPacketEvent;
import sg.ec.CritParticleEvent;
import sg.ec.EntityDeathEvent;
import sg.ec.EventBus;
import sg.ec.TotemPopEvent;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin5 {
   @Unique
   private final Map<Integer, Entity> map = new HashMap<>();
   @Unique
   private final Map<Integer, Long> map2 = new HashMap<>();
   @Shadow
   private ClientLevel level;

   @Inject(
      method = "handleMoveEntity",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void beforeMoveEntity(ClientboundMoveEntityPacket var1, CallbackInfo var2) {
      Entity var3 = var1.getEntity(this.level);
      if (var3 != null && this.cancelEntityPacket(var1, var3.getId())) {
         var2.cancel();
      }
   }

   @Inject(
      method = "handleEntityPositionSync",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void beforeEntityPositionSync(ClientboundEntityPositionSyncPacket var1, CallbackInfo var2) {
      if (this.cancelEntityPacket(var1, var1.id())) {
         var2.cancel();
      }
   }

   @Inject(
      method = "handleTeleportEntity",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void beforeTeleportEntity(ClientboundTeleportEntityPacket var1, CallbackInfo var2) {
      if (this.cancelEntityPacket(var1, var1.id())) {
         var2.cancel();
      }
   }

   @Inject(
      method = "handleRotateMob",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void beforeRotateMob(ClientboundRotateHeadPacket var1, CallbackInfo var2) {
      Entity var3 = var1.getEntity(this.level);
      if (var3 != null && this.cancelEntityPacket(var1, var3.getId())) {
         var2.cancel();
      }
   }

   @Inject(
      method = "handleDamageEvent",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleDamageEvent(Lnet/minecraft/world/damagesource/DamageSource;)V")
   )
   private void rememberDamageKiller(ClientboundDamageEventPacket var1, CallbackInfo var2) {
      Entity var3 = var1.getSource(this.level).getEntity();
      if (var3 != null) {
         this.map.put(var1.entityId(), var3);
      } else {
         this.map.remove(var1.entityId());
      }

      this.map2.put(var1.entityId(), System.currentTimeMillis());
      this.cleanupLastDamageKillers();
   }

   @Inject(
      method = "handleEntityEvent",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V",
         shift = Shift.BEFORE
      ),
      cancellable = true
   )
   private void popTotem(ClientboundEntityEventPacket var1, CallbackInfo var2) {
      Entity var3 = var1.getEntity(this.level);
      if (var3 != null) {
         TotemPopEvent var4 = new TotemPopEvent(var3);
         EventBus.post(var4);
      }
   }

   @Inject(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleEntityEvent(B)V"))
   private void playerEntityKilled(ClientboundEntityEventPacket var1, CallbackInfo var2) {
      if (var1.getEventId() == 3 && var1.getEntity(this.level) instanceof Player var4) {
         Entity var5 = this.map.remove(var4.getId());
         this.map2.remove(var4.getId());
         LivingEntity var6 = var5 instanceof LivingEntity var7 ? var7 : null;
         EventBus.post(new EntityDeathEvent(var4, var5, var6));
      }
   }

   @Inject(
      method = "handleAnimate",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;)V",
         ordinal = 0,
         shift = Shift.BEFORE
      )
   )
   private void criticalHit(ClientboundAnimatePacket var1, CallbackInfo var2) {
      Entity var3 = this.level.getEntity(var1.getId());
      if (var3 != null && var1.getAction() == 4) {
         CritParticleEvent var4 = new CritParticleEvent(var3);
         EventBus.post(var4);
      }
   }

   @Inject(method = "handleOpenScreen", at = @At("TAIL"))
   private void containerOpen(ClientboundOpenScreenPacket var1, CallbackInfo var2) {
      EventBus.post(
         ContainerPacketEvent.open(
            var1.getContainerId(),
            Minecraft.getInstance().player != null ? Minecraft.getInstance().player.containerMenu : null,
            var1.getType(),
            var1.getTitle(),
            var1
         )
      );
   }

   @Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
   private void containerSetSlot(ClientboundContainerSetSlotPacket var1, CallbackInfo var2) {
      EventBus.post(
         ContainerPacketEvent.slot(var1.getContainerId(), this.resolveMenu(var1.getContainerId()), var1.getStateId(), var1.getSlot(), var1.getItem(), var1)
      );
   }

   @Inject(method = "handleContainerContent", at = @At("TAIL"))
   private void containerContent(ClientboundContainerSetContentPacket var1, CallbackInfo var2) {
      EventBus.post(
         ContainerPacketEvent.content(var1.containerId(), this.resolveMenu(var1.containerId()), var1.stateId(), var1.items(), var1.carriedItem(), var1)
      );
   }

   @Inject(method = "handleContainerSetData", at = @At("TAIL"))
   private void containerSetData(ClientboundContainerSetDataPacket var1, CallbackInfo var2) {
      EventBus.post(ContainerPacketEvent.data(var1.getContainerId(), this.resolveMenu(var1.getContainerId()), var1.getId(), var1.getValue(), var1));
   }

   @Inject(method = "handleContainerClose", at = @At("HEAD"))
   private void containerClose(ClientboundContainerClosePacket var1, CallbackInfo var2) {
      EventBus.post(
         ContainerPacketEvent.close(var1.getContainerId(), Minecraft.getInstance().player != null ? Minecraft.getInstance().player.containerMenu : null, var1)
      );
   }

   @Redirect(
      method = "handleBossUpdate",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;update(Lnet/minecraft/network/protocol/game/ClientboundBossEventPacket;)V"
      )
   )
   private void safeBossOverlayUpdate(BossHealthOverlay var1, ClientboundBossEventPacket var2) {
      var1.update(var2);
   }

   private AbstractContainerMenu resolveMenu(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null) {
         return null;
      } else if (var1 == 0) {
         return var2.player.inventoryMenu;
      } else {
         return var2.player.containerMenu.containerId == var1 ? var2.player.containerMenu : null;
      }
   }

   @Unique
   private void cleanupLastDamageKillers() {
      long var1 = System.currentTimeMillis();
      Iterator<Entry<Integer, Long>> var3 = this.map2.entrySet().iterator();

      while (var3.hasNext()) {
         Entry<Integer, Long> var4 = var3.next();
         if (var1 - var4.getValue() > 10000L) {
            this.map.remove(var4.getKey());
            var3.remove();
         }
      }
   }

   @Unique
   private boolean cancelEntityPacket(Packet<?> var1, int var2) {
      ClientPacketEvent var3 = new ClientPacketEvent(var1, var2);
      EventBus.post(var3);
      return var3.isCancelled();
   }
}
