package sg.mx;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.AutoBuyScreen;
import sg.ec.BindScreen;
import sg.ec.CrosshairRenderEvent;
import sg.ec.EventBus;
import sg.ec.HotbarBackgroundEvent;
import sg.ec.HotbarItemRenderEvent;
import sg.ec.HotbarPanelEvent;
import sg.ec.HotbarRenderEvent;
import sg.ec.HudRenderEvent;
import sg.ec.KawaseBlurShader;
import sg.ec.RenderTaskQueue;
import sg.ec.RoundedRectShader;

@Mixin(Hud.class)
public class HudMixin3 {
   @Unique
   private boolean forceCrosshair;

   @Inject(method = "extractItemHotbar", at = @At("HEAD"))
   private void onRenderItemHotbar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      EventBus.post(new HotbarRenderEvent(var1, var2));
   }

   @WrapOperation(
      method = "extractItemHotbar",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
      )
   )
   private void deepseek$replaceHotbarBackground(
      GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
   ) {
      HotbarBackgroundEvent var9 = new HotbarBackgroundEvent(var3);
      EventBus.post(var9);
      if (!var9.isCancelled()) {
         var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
      }
   }

   @Inject(method = "extractSlot", at = @At("HEAD"))
   private void onRenderSlot(GuiGraphicsExtractor var1, int var2, int var3, DeltaTracker var4, Player var5, ItemStack var6, int var7, CallbackInfo var8) {
      if (!var6.isEmpty()) {
         EventBus.post(new HotbarItemRenderEvent(var1, var4, var2, var3, var6, HotbarItemRenderEvent.ItemRenderPhase.PRE));
      }
   }

   @Inject(method = "extractSlot", at = @At("TAIL"))
   private void onRenderSlotPost(GuiGraphicsExtractor var1, int var2, int var3, DeltaTracker var4, Player var5, ItemStack var6, int var7, CallbackInfo var8) {
      if (!var6.isEmpty()) {
         EventBus.post(new HotbarItemRenderEvent(var1, var4, var2, var3, var6, HotbarItemRenderEvent.ItemRenderPhase.POST));
      }
   }

   @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
   private void hideCrosshairOverModuleGui(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      this.forceCrosshair = false;
      if (!(Minecraft.getInstance().gui.screen() instanceof AutoBuyScreen) && !(Minecraft.getInstance().gui.screen() instanceof BindScreen)) {
         CrosshairRenderEvent var4 = new CrosshairRenderEvent(var1, var2);
         EventBus.post(var4);
         this.forceCrosshair = var4.isForceCrosshair();
         if (var4.isCancelled()) {
            var3.cancel();
         }
      } else {
         var3.cancel();
      }
   }

   @WrapOperation(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
   private boolean wrapCrosshairFirstPerson(CameraType var1, Operation<Boolean> var2) {
      return var2.call(new Object[]{var1}) ? true : this.forceCrosshair;
   }

   @Inject(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
         shift = Shift.AFTER
      )
   )
   public void renderHook(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.level != null && var4.player != null) {
         if (var4.gui.screen() instanceof AutoBuyScreen) {
            var1.nextStratum();
         } else {
            RenderTaskQueue.runPass(() -> KawaseBlurShader.INSTANCE.computeBlur(2.0F, 4), RenderTaskQueue.RenderStage.HUD);
            RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
            EventBus.post(new HudRenderEvent(var1, var2));
            RenderTaskQueue.popPass();
            RenderTaskQueue.commitTasks();
            if (var4.gui.screen() != null) {
               RenderTaskQueue.runPass(() -> KawaseBlurShader.INSTANCE.computeBlur(2.0F, 4), RenderTaskQueue.RenderStage.HUD);
            }

            var1.nextStratum();
         }
      }
   }

   @WrapOperation(
      method = "extractVignette",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIII)V"
      )
   )
   private void deepseek$blitVignetteNow(
      GuiGraphicsExtractor var1,
      RenderPipeline var2,
      Identifier var3,
      int var4,
      int var5,
      float var6,
      float var7,
      int var8,
      int var9,
      int var10,
      int var11,
      int var12,
      Operation<Void> var13
   ) {
      RoundedRectShader.drawGlowRectCorners(var3, var12);
   }

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void postRender(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      var1.nextStratum();
   }

   @Inject(method = "extractItemHotbar", at = @At("TAIL"))
   private void renderArmorHud(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      Player var4 = Minecraft.getInstance().player;
      if (var4 != null) {
         boolean var5 = !var4.getOffhandItem().isEmpty();
         boolean var6 = var4.getMainArm().getOpposite() == HumanoidArm.LEFT;
         int var7 = var1.guiWidth() / 2;
         int var8 = var1.guiHeight() - 22;
         int var9 = 82;
         int var10 = 6;
         int var11 = var6 ? var7 + 91 + var10 : var7 - 91 - var9 - var10;
         EventBus.post(new HotbarPanelEvent(var1, var2, var11, var8, !var6, var5));
      }
   }
}
