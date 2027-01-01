package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NoPushEvent;
import sg.ec.NoRenderEvent;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
   @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
   private static void cancelBlockOverlay(TextureAtlasSprite var0, PoseStack var1, SubmitNodeCollector var2, int var3, CallbackInfo var4) {
      NoPushEvent var5 = new NoPushEvent(NoPushEvent.NoPushCause.Block);
      EventBus.post(var5);
      if (var5.isCancelled()) {
         var4.cancel();
      }
   }

   @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
   private static void cancelFire(PoseStack var0, SubmitNodeCollector var1, TextureAtlasSprite var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.FIRE);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void cancelTotem(ItemStack var1, RandomSource var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.TOTEM);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }
}
