package sg.ec;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ItemWheelScreen extends Screen implements MinecraftAccess {
   private int hoveredSlot = -1;
   private static final int MAX_SLOTS = 8;
   private static final int HIGHLIGHT_ALPHA = 180;
   private static final double startAngle = -Math.PI / 2;
   private static final float WHEEL_OUTER_RADIUS = 115.0F;
   private static final float WHEEL_MID_RADIUS = 97.75F;
   private static final float WHEEL_INNER_RADIUS = 80.5F;
   private static final double fullCircleAngle = Math.PI * 2;
   private final Animation[] highlightAnimations;
   private static final double sectorSpanAngle = Math.PI * 2;
   private static final double angleOffset = Math.PI / 2;
   private static final double wrapAngle = Math.PI * 2;
   private static final float WHEEL_DIAMETER = 230.0F;
   private final Animation[] scaleAnimations = new Animation[8];

   private ItemStack getStack(ServerKitManager var1, int var2) {
      WantedItem var3 = var1.findSlotByItem(var2);
      return var3 == null ? ItemStack.EMPTY : var3.getStack().copy();
   }

   private float updateScale(int var1) {
      this.scaleAnimations[var1].update(var1 == this.hoveredSlot ? 1.15F : 1.0F);
      return this.scaleAnimations[var1].getValue();
   }

   public int getHoveredSlot() {
      return this.hoveredSlot;
   }

   public ItemWheelScreen() {
      super(Component.literal(""));
      this.highlightAnimations = new Animation[8];

      for (int var1 = 0; var1 < 8; var1++) {
         this.scaleAnimations[var1] = new Animation(1.0F, 8.0F, Easing.linear);
         this.highlightAnimations[var1] = new Animation(0.0F, 6.0F, Easing.easeOutSine);
      }
   }

   private ServerKitManager getWheelHandler() {
      return DeepSeekClient.getInstance().getHandlerManager().getServerKitManager();
   }

   private void drawPlus(GuiGraphicsExtractor var1, float var2, float var3) {
      String var4 = "+";
      AnimatedFont var5 = FontManager.animatedFont[22];
      var5.drawComponent(var1, var4, var2 - var5.getStringWidth(var4) / 2.0F, var3 - var5.getLineHeight() / 2.0F, ColorUtil.rgb(255, 255, 255, 235));
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      ServerKitManager var3 = this.getWheelHandler();
      if (var3 == null) {
         return super.mouseClicked(var1, var2);
      }

      if (this.hoveredSlot < 0) {
         return super.mouseClicked(var1, var2);
      }

      if (var1.button() == 0) {
         ItemStack var4 = this.getStack(var3, this.hoveredSlot);
         if (var4.isEmpty()) {
            var3.beginSlotAssignment(this.hoveredSlot);
         }

         return true;
      } else if (var1.button() == 1) {
         var3.clearSlot(this.hoveredSlot);
         return true;
      } else {
         return super.mouseClicked(var1, var2);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void updateHoveredSlot(float var1, float var2, float var3, float var4, int var5) {
      double var6 = var1 - var3;
      double var8 = var2 - var4;
      double var10 = Math.hypot(var6, var8);
      if (!(var10 < 80.5) && !(var10 > 115.0)) {
         double var12 = Math.atan2(var8, var6) + angleOffset;
         if (var12 < 0.0) {
            var12 += wrapAngle;
         }

         this.hoveredSlot = Math.min((int)(var12 / (fullCircleAngle / var5)), var5 - 1);
      } else {
         this.hoveredSlot = -1;
      }
   }

   private void drawItems(GuiGraphicsExtractor var1, float var2, float var3, int var4, ServerKitManager var5) {
      for (int var6 = 0; var6 < var4; var6++) {
         float var7 = (float)(startAngle + sectorSpanAngle / var4 * (var6 + 0.5));
         float var8 = var2 + (float)Math.cos(var7) * 97.75F;
         float var9 = var3 + (float)Math.sin(var7) * 97.75F;
         float var10 = this.updateScale(var6);
         ItemStack var11 = this.getStack(var5, var6);
         if (var11.isEmpty()) {
            this.drawPlus(var1, var8, var9);
         } else {
            float var12 = 16.0F * var10;
            RoundedRectShader.drawGlowRectCorners(var1, var11, var8 - var12 / 2.0F, var9 - var12 / 2.0F, var12, 1.0F);
         }
      }
   }

   public void tick() {
      for (KeyMapping var4 : new KeyMapping[]{mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump}) {
         var4.setDown(KeyName.isKeyDown(var4.getDefaultKey().getValue()));
      }

      super.tick();
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      super.extractRenderState(var1, var2, var3, var4);
      float var5 = GuiScaleHelper.getScale();
      float var6 = (float)(mc.mouseHandler.xpos() / var5);
      float var7 = (float)(mc.mouseHandler.ypos() / var5);
      float var8 = GuiScaleHelper.getScaledWidth() / 2.0F;
      float var9 = GuiScaleHelper.getScaledHeight() / 2.0F;
      ServerKitManager var10 = this.getWheelHandler();
      int var11 = var10 != null ? var10.getVisibleSlotCount() : 0;
      if (var11 > 0) {
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
         this.updateHoveredSlot(var6, var7, var8, var9, var11);
         this.drawWheel(var1, var8, var9, var11);
         this.drawItems(var1, var8, var9, var11, var10);
         RenderTaskQueue.popPass();
         RenderTaskQueue.commitTasks();
      }
   }

   private void drawWheel(GuiGraphicsExtractor var1, float var2, float var3, int var4) {
      int[] var5 = new int[var4];
      int var6 = ThemeColor.HUD_ACCENT.getColor();
      int var7 = ThemeColor.ACCENT.getColor();

      for (int var8 = 0; var8 < var4; var8++) {
         this.highlightAnimations[var8].update(var8 == this.hoveredSlot ? 1.0F : 0.0F);
         int var9 = ColorUtil.withAlpha(var6, (int)(this.highlightAnimations[var8].getValue() * 180.0F));
         var5[var8] = var8 == this.hoveredSlot ? ColorUtil.rgb(var9, ColorUtil.withAlpha(var7, 255), 0.35F) : var9;
      }

      RoundedRectShader.drawGlowRectCorners(
         var2 - 115.0F, var3 - 115.0F, 230.0F, 80.5F, 115.0F, 2.0F, 0.3F, 1.0F, ThemeColor.BACKGROUND.getColor(), ThemeColor.OUTLINE.getColor(), var4, var5
      );
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }
}
