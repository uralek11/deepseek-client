package sg.ec;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class TNTTimer extends Module {
   private static final String TNT_TIMER = "Отображает оставшееся время до взрыва подставленного TNT";
   private static final int backgroundColor = ColorUtil.rgb(0, 0, 0, 120);
   private static final String WITH = " с";
   private static final String TNT_TIMER_NAME = "TNT Timer";

   public TNTTimer() {
      super(TNT_TIMER_NAME, TNT_TIMER, Category.Visuals);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
   }

   private void renderLabel(GuiGraphicsExtractor var1, AnimatedFont var2, Component var3, float var4, float var5, int var6) {
      float var7 = var2.drawString(var3);
      float var8 = var2.getLineHeight();
      float var9 = var4 - var7 / 2.0F;
      this.renderLabel(var9 - 2.0F, var5 - 2.0F, var7 + 4.0F, var8 + 4.0F, var6);
      var2.drawComponent(var1, var3, var9, var5, -1);
   }

   private void renderLabel(float var1, float var2, float var3, float var4, int var5) {
      RoundedRectShader.drawBlurRectUniformDefault(var1, var2, var3, var4, 0.0F, var5);
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.level != null) {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         AnimatedFont var4 = FontManager.semiboldFont[14];

         for (Entity var6 : mc.level.entitiesForRendering()) {
            if (var6 instanceof PrimedTnt var7 && ProjectionHelper.isEntityVisible(var7)) {
               Vector4f var8 = this.renderLabel(var7, var3);
               if (var8 != null) {
                  int var9 = var7.getFuse();
                  if (var9 > 0) {
                     float var10 = var9 / 20.0F;
                     ChatFormatting var11 = var9 <= 20 ? ChatFormatting.RED : ChatFormatting.YELLOW;
                     MutableComponent var12 = Component.literal(String.format("%.1f", var10))
                        .withStyle(var11)
                        .append(Component.literal(WITH).withStyle(ChatFormatting.GRAY));
                     float var13 = (var8.x + var8.z) / 2.0F;
                     float var14 = var8.y - var4.getLineHeight() - 3.0F;
                     this.renderLabel(var2, var4, var12, var13, var14, backgroundColor);
                  }
               }
            }
         }
      }
   }

   private Vector4f renderLabel(Entity var1, float var2) {
      Vec3 var3 = ProjectionHelper.createEntityBox(var1, var2);
      AABB var4 = ProjectionHelper.createEntityBox(var1, var3);
      Vector4f var5 = ProjectionHelper.getAabbScreenBounds(var4);
      return !(var5.z <= var5.x) && !(var5.w <= var5.y) ? var5 : null;
   }
}
