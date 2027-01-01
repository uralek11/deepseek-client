package sg.mx;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.ChatVisiblity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatHelper;
import sg.ec.DeepSeekClient;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin2 {
   @Unique
   private final Map<Line, Integer> map = new IdentityHashMap<>();
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private List<Line> trimmedMessages;
   @Shadow
   private int chatScrollbarPos;

   @Shadow
   public abstract int getLinesPerPage();

   @Shadow
   abstract int getWidth();

   @Shadow
   abstract double getScale();

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V",
      at = @At("HEAD")
   )
   private void drawAdaptiveRects(GuiGraphicsExtractor var1, Font var2, int var3, int var4, int var5, DisplayMode var6, boolean var7, CallbackInfo var8) {
      if (isAdaptiveChatWidthEnabled()) {
         if (this.minecraft.options.chatVisibility().get() != ChatVisiblity.HIDDEN) {
            int var9 = this.trimmedMessages.size();
            if (var9 > 0) {
               float var10 = (float)this.getScale();
               int var11 = Math.min(var9 - this.chatScrollbarPos, this.getLinesPerPage());
               if (var11 > 0) {
                  int var12 = Mth.ceil(this.getWidth() / var10);
                  int var13 = (int)(9.0 * ((Double)this.minecraft.options.chatLineSpacing().get() + 1.0));
                  int var14 = Mth.floor((var1.guiHeight() - 40) / var10);
                  float var15 = ((Double)this.minecraft.options.textBackgroundOpacity().get()).floatValue();
                  float var16 = var1.guiHeight() / var10;
                  float var17 = var1.guiWidth() / var10 - 4.0F;
                  int var18 = -4;
                  int var19 = Mth.floor(Math.min(var17, var12 + 8.0F));
                  var1.pose().pushMatrix();
                  var1.pose().scale(var10, var10);
                  var1.pose().translate(4.0F, 0.0F);

                  for (int var20 = var11 - 1; var20 >= 0; var20--) {
                     int var21 = var20 + this.chatScrollbarPos;
                     Line var22 = this.trimmedMessages.get(var21);
                     float var23 = var6.foreground ? 1.0F : getLineAlpha(var3, var22);
                     if (!(var23 <= 1.0E-5F)) {
                        int var24 = var14 - var20 * var13;
                        int var25 = var24 - var13;
                        this.fillLineRect(var1, var18, var19, this.getLineWidthCached(var2, var22), var25, var24, var16, var23 * var15);
                     }
                  }

                  var1.pose().popMatrix();
               }
            }
         }
      }
   }

   @ModifyVariable(
      method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
      at = @At("STORE"),
      ordinal = 2
   )
   private float disableVanillaChatBackground(float var1) {
      return !isAdaptiveChatWidthEnabled() ? var1 : 0.0F;
   }

   @Unique
   private void fillLineRect(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8) {
      int var9 = Mth.floor(Math.max(0.0F, var5));
      int var10 = Mth.ceil(Math.min(var7, var6));
      int var11 = Math.min(var3, var4);
      if (var10 > var9 && var11 > var2) {
         var1.fill(var2, var9, var11, var10, ARGB.black(Mth.clamp(var8, 0.0F, 1.0F)));
      }
   }

   @Unique
   private int getLineWidthCached(Font var1, Line var2) {
      Integer var3 = this.map.get(var2);
      if (var3 != null) {
         return var3;
      }

      int var4 = var1.width(var2.content());
      if (var2.tag() != null && var2.tag().icon() != null) {
         var4 += 4 + var2.tag().icon().width + 2;
      }

      if (this.map.size() >= 256) {
         this.map.clear();
      }

      this.map.put(var2, var4);
      return var4;
   }

   @Unique
   private static float getLineAlpha(int var0, Line var1) {
      int var2 = var0 - var1.addedTime();
      double var3 = 1.0 - var2 / 200.0;
      var3 *= 10.0;
      var3 = Mth.clamp(var3, 0.0, 1.0);
      var3 *= var3;
      return (float)var3;
   }

   @Unique
   private static boolean isAdaptiveChatWidthEnabled() {
      DeepSeekClient var0 = DeepSeekClient.getInstance();
      if (var0 != null && var0.getModuleManager() != null) {
         ChatHelper var1 = var0.getModuleManager().getModuleByName(ChatHelper.class);
         return var1 != null && var1.isEnabled() && var1.adaptChatWidth.get();
      } else {
         return false;
      }
   }
}
