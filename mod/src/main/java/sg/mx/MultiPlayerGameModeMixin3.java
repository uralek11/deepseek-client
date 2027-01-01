package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.AttackEvent;
import sg.ec.BlockDamageEvent;
import sg.ec.BlockUseEvent;
import sg.ec.ContainerClickEvent;
import sg.ec.EventBus;
import sg.ec.EventResult;
import sg.ec.FakePlayerCommand;
import sg.ec.ItemInteractionEvent;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin3 {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Shadow
   private void ensureHasSentCarriedItem() {
   }

   @Inject(method = "startDestroyBlock", at = @At("HEAD"))
   private void selectInitialTool(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (this.minecraft.level != null) {
         EventBus.post(new BlockDamageEvent(this.minecraft.level.getBlockState(var1), var1, BlockDamageEvent.DamagePhase.START));
      }
   }

   @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
   private void beforeUseItem(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      ItemInteractionEvent var4 = new ItemInteractionEvent(var1, var2, ItemInteractionEvent.ItemUsePhase.USE);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.setReturnValue(InteractionResult.PASS);
      }
   }

   @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
   private void beforeReleaseItem(Player var1, CallbackInfo var2) {
      ItemInteractionEvent var3 = new ItemInteractionEvent(var1, var1.getUsedItemHand(), ItemInteractionEvent.ItemUsePhase.RELEASE);
      EventBus.post(var3);
      if (var3.isCancelled()) {
         var2.cancel();
      }
   }

   @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
   private void clickBlockRight(LocalPlayer var1, InteractionHand var2, BlockHitResult var3, CallbackInfoReturnable<InteractionResult> var4) {
      ClientLevel var5 = this.minecraft.level;
      BlockUseEvent var6 = new BlockUseEvent(var1, var5, var2, var3);
      EventBus.post(var6);
      if (var6.isCancelled()) {
         this.ensureHasSentCarriedItem();
         var4.setReturnValue(InteractionResult.PASS);
      }
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   private void onGetTargetingMargin(Player var1, Entity var2, CallbackInfo var3) {
      AttackEvent var4 = new AttackEvent(var2);
      EventBus.post(var4);
      boolean var5 = var2.equals(var1) || var4.isCancelled();
      boolean var6 = !var5 && FakePlayerCommand.isFakePlayer(var2);
      if (var6) {
         FakePlayerCommand.removeFakePlayer(var1);
      }

      boolean var7 = var5 || var6;
      EventResult.storeResult(var7, var6);
      if (var7) {
         var3.cancel();
      }
   }

   @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
   private void localFakePlayerInteract(Player var1, Entity var2, EntityHitResult var3, InteractionHand var4, CallbackInfoReturnable<InteractionResult> var5) {
      if (FakePlayerCommand.isFakePlayer(var2)) {
         var5.setReturnValue(InteractionResult.SUCCESS);
      }
   }

   @Redirect(
      method = "handleContainerInput",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V")
   )
   private void windowClickSend(ClientPacketListener var1, Packet<?> var2) {
      if (var2 instanceof ServerboundContainerClickPacket var3) {
         ContainerClickEvent var4 = new ContainerClickEvent(var3.containerId(), var3.slotNum(), var3.buttonNum() & 255, var3.containerInput(), var3);
         EventBus.post(var4);
         if (var4.isCancelled()) {
            return;
         }
      }

      var1.send(var2);
   }
}
