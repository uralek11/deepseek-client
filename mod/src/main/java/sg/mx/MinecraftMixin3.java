package sg.mx;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.AntiLeaveInPvP;
import sg.ec.BlockDamageEvent;
import sg.ec.ClientTickEvent;
import sg.ec.DropItemEvent;
import sg.ec.EntityInteractEvent;
import sg.ec.EventBus;
import sg.ec.HotbarScrollEvent;
import sg.ec.ItemUseEvent;
import sg.ec.DeepSeekClient;
import sg.ec.PvpTimerTracker;
import sg.ec.ThirdPersonEvent;
import sg.ec.WorldLoadEvent;

@Mixin(Minecraft.class)
public class MinecraftMixin3 {
   @Unique
   private boolean autosaveSaved;
   @Shadow
   public HitResult hitResult;
   @Shadow
   public ClientLevel level;
   @Shadow
   public LocalPlayer player;

   @Inject(method = "tick", at = @At("HEAD"))
   private void preTick(CallbackInfo var1) {
      EventBus.post(new ClientTickEvent());
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void saveAutosaveOnShutdown(CallbackInfo var1) {
      if (!this.autosaveSaved) {
         this.autosaveSaved = true;

         try {
            DeepSeekClient var2 = DeepSeekClient.getInstance();
            if (var2 != null && var2.getConfigManager() != null) {
               var2.getConfigManager().saveAutosave();
            }

            if (var2 != null && var2.getDiscordRPCManager() != null) {
               var2.getDiscordRPCManager().shutdown();
            }
         } catch (Throwable var2_2) {
            System.err.println("[ConfigManager] Не удалось сохранить autosave при закрытии: " + var2_2.getMessage());
         }
      }
   }

   @Inject(method = "disconnectFromWorld", at = @At("HEAD"), cancellable = true)
   private void antiLeaveInPvP(Component var1, CallbackInfo var2) {
      if (AntiLeaveInPvP.shouldConfirmExit((Minecraft)(Object) this, var1)) {
         var2.cancel();
      }
   }

   @Inject(method = "disconnectFromWorld", at = @At("RETURN"))
   private void resetPvPState(Component var1, CallbackInfo var2) {
      PvpTimerTracker.reset();
   }

   @Inject(method = "setLevel", at = @At("RETURN"))
   private void swapWorldLoad(ClientLevel var1, CallbackInfo var2) {
      EventBus.post(new WorldLoadEvent(WorldLoadEvent.WorldLoadType.CHANGED));
      EventBus.post(new WorldLoadEvent(WorldLoadEvent.WorldLoadType.LOAD));

      try {
         DeepSeekClient.getInstance().getDiscordRPCManager().refreshPresence();
      } catch (Throwable var4) {
      }
   }

   @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;cycle()Lnet/minecraft/client/CameraType;"))
   private CameraType cancelThirdPerson(CameraType var1) {
      ThirdPersonEvent var2 = new ThirdPersonEvent();
      EventBus.post(var2);
      return var2.isCancelled() ? var1 : var1.cycle();
   }

   @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
   private void cancelHotbarKey(Inventory var1, int var2) {
      HotbarScrollEvent var3 = new HotbarScrollEvent();
      EventBus.post(var3);
      if (!var3.isCancelled()) {
         var1.setSelectedSlot(var2);
      }
   }

   @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;drop(Z)Z"))
   private boolean dropItem(LocalPlayer var1, boolean var2) {
      DropItemEvent var3 = new DropItemEvent(var1.getInventory().getSelectedSlot());
      EventBus.post(var3);
      return var3.isCancelled() ? false : var1.drop(var2);
   }

   @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
   private void keepCombatMining(boolean var1, CallbackInfo var2) {
      if (DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil().canAttack()) {
         var2.cancel();
      }
   }

   @Inject(
      method = "continueAttack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
         shift = Shift.BEFORE
      )
   )
   private void blockDamageStart(boolean var1, CallbackInfo var2) {
      BlockPos var3 = ((BlockHitResult)this.hitResult).getBlockPos();
      EventBus.post(new BlockDamageEvent(this.level.getBlockState(var3), var3, BlockDamageEvent.DamagePhase.START));
   }

   @Inject(
      method = "continueAttack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
         shift = Shift.AFTER
      )
   )
   private void blockDamageStop(boolean var1, CallbackInfo var2) {
      BlockPos var3 = ((BlockHitResult)this.hitResult).getBlockPos();
      EventBus.post(new BlockDamageEvent(this.level.getBlockState(var3), var3, BlockDamageEvent.DamagePhase.STOP));
   }

   @Inject(
      method = "startUseItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;)V", ordinal = 0),
      cancellable = true
   )
   private void onStartUseItem(CallbackInfo var1) {
      if (this.hitResult != null && this.hitResult.getType() == Type.ENTITY) {
         EntityHitResult var2 = (EntityHitResult)this.hitResult;
         EntityInteractEvent var3 = new EntityInteractEvent(var2.getEntity());
         EventBus.post(var3);
         if (var3.isCancelled()) {
            var1.cancel();
         }
      }
   }

   @Inject(
      method = "startUseItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
      ),
      cancellable = true
   )
   private void rightClickItemCheck(CallbackInfo var1, @Local InteractionHand var2, @Local ItemStack var3) {
      ItemUseEvent var4 = new ItemUseEvent(var3, var2);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var1.cancel();
      }
   }
}
