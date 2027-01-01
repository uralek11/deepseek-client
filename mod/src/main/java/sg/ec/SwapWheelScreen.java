package sg.ec;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class SwapWheelScreen extends Screen implements MinecraftAccess {
   private static final double INNER_DEADZONE_RADIUS = 80.5;
   private static final float WHEEL_HALF_WIDTH = 115.0F;
   private static final float WHEEL_BORDER_THICKNESS = 0.3F;
   private static final float WHEEL_WIDTH = 230.0F;
   private static final float SELECTION_ANIM_SPEED = 6.0F;
   private static final float WHEEL_INNER_RADIUS = 80.5F;
   private static final int HOVER_ALPHA = 180;
   private static final float HOVER_ALPHA_FACTOR = 180.0F;
   private static final double SECTOR_ANGLE_STEP = Math.PI * 2.0 / 3.0;
   private final Animation[] hoverAnimations;
   private static final int SELECTION_ALPHA = 255;
   private static final double SECTOR_HALF_OFFSET = 0.5;
   private static final float SLOT_RADIUS_FLOAT = 97.75F;
   private final Animation[] itemScaleAnimations;
   private static final float WHEEL_HALF_HEIGHT = 115.0F;
   private static final float WHEEL_OUTER_RADIUS = 115.0F;
   private static final double SLOT_CENTER_RADIUS_X = 97.75;
   private static final float INNER_RADIUS_FLOAT = 80.5F;
   private static final float ITEM_HALF_WIDTH = 8.0F;
   private static final float WHEEL_DIAMETER = 230.0F;
   private static final double ROTATION_OFFSET_ANGLE = Math.PI / 2;
   private static final double TWO_PI = Math.PI * 2;
   private static final double SECTOR_ANGLE_SIZE = Math.PI * 2.0 / 3.0;
   private int hoveredSlot = -1;
   private static final double START_ANGLE = -Math.PI / 2;
   private static final double SLOT_CENTER_RADIUS_Y = 97.75;
   private final Animation[] selectionAnimations;
   private static final float ITEM_HALF_HEIGHT = 8.0F;
   private static final float HOVER_ANIM_SPEED = 6.0F;
   private static final float ITEM_HOVER_SCALE = 1.25F;
   private static final float ITEM_SCALE_ANIM_SPEED = 8.0F;
   private static final float WHEEL_RADIUS = 115.0F;

   public void tick() {
      KeyMapping[] var1 = new KeyMapping[]{mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump};

      for (KeyMapping var5 : var1) {
         var5.setDown(KeyName.isKeyDown(var5.getDefaultKey().getValue()));
      }

      super.tick();
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      if (this.hoveredSlot < 0) {
         return super.mouseClicked(var1, var2);
      }

      ItemWheelConfig var3 = DeepSeekClient.getInstance().getHandlerManager().getItemWheelConfig();
      if (var3 == null) {
         return super.mouseClicked(var1, var2);
      }

      if (var1.button() == 0) {
         ItemStack var4 = this.getStackForSlot(this.hoveredSlot);
         if (var4.isEmpty()) {
            var3.pickItemForSlot(this.hoveredSlot);
         } else {
            var3.setSelectedSlot(this.hoveredSlot);
         }

         return true;
      } else if (var1.button() == 1) {
         var3.clearSlot(this.hoveredSlot);
         return true;
      } else {
         return super.mouseClicked(var1, var2);
      }
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      super.extractRenderState(var1, var2, var3, var4);
      RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
      float var5 = this.width / 2.0F;
      float var6 = this.height / 2.0F;
      this.updateHoveredSlot(var2, var3, var5, var6);
      ItemWheelConfig var7 = DeepSeekClient.getInstance().getHandlerManager().getItemWheelConfig();
      int var8 = ThemeColor.BACKGROUND.getColor();
      int var9 = ThemeColor.OUTLINE.getColor();
      int var10 = var7.getSelectedSlot();
      int var11 = ThemeColor.HUD_ACCENT.getColor();
      int var12 = ThemeColor.ACCENT.getColor();
      int[] var13 = new int[3];

      for (int var14 = 0; var14 < 3; var14++) {
         this.hoverAnimations[var14].update(var14 == this.hoveredSlot ? 1.0F : 0.0F);
         this.selectionAnimations[var14].update(var14 == var10 ? 1.0F : 0.0F);
         int var15 = ColorUtil.withAlpha(var11, (int)(this.hoverAnimations[var14].getValue() * HOVER_ALPHA_FACTOR));
         int var16 = ColorUtil.withAlpha(var12, 255);
         var13[var14] = ColorUtil.rgb(var15, var16, this.selectionAnimations[var14].getValue());
      }

      RoundedRectShader.drawGlowRectCorners(
         var5 - WHEEL_HALF_WIDTH,
         var6 - WHEEL_HALF_HEIGHT,
         WHEEL_WIDTH,
         WHEEL_INNER_RADIUS,
         WHEEL_OUTER_RADIUS,
         2.0F,
         WHEEL_BORDER_THICKNESS,
         1.0F,
         var8,
         var9,
         var13[0],
         var13[1],
         var13[2]
      );
      double var14_2 = SECTOR_ANGLE_STEP;

      for (int var16 = 0; var16 < 3; var16++) {
         double var17 = START_ANGLE + var14_2 * (var16 + SECTOR_HALF_OFFSET);
         float var19 = var5 + (float)(Math.cos(var17) * SLOT_CENTER_RADIUS_X);
         float var20 = var6 + (float)(Math.sin(var17) * SLOT_CENTER_RADIUS_Y);
         boolean var21 = var16 == this.hoveredSlot;
         ItemStack var22 = this.getStackForSlot(var16);
         if (!var22.isEmpty()) {
            this.itemScaleAnimations[var16].update(var21 ? ITEM_HOVER_SCALE : 1.0F);
            float var23_2 = this.itemScaleAnimations[var16].getValue();
            var1.pose().pushMatrix();
            var1.pose().scale(var23_2, var23_2);
            int var24 = Math.round(var19 / var23_2 - ITEM_HALF_WIDTH);
            int var25_2 = Math.round(var20 / var23_2 - ITEM_HALF_HEIGHT);
            var1.item(var22, var24, var25_2);
            var1.pose().popMatrix();
         } else {
            String var23 = "+";
            AnimatedFont var24_2 = FontManager.animatedFont[18];
            float var25 = var24_2.getStringWidth(var23);
            float var26 = var24_2.getLineHeight();
            var24_2.drawComponent(var1, var23, var19 - var25 / 2.0F, var20 - var26 / 2.0F, ColorUtil.rgb(255, 255, 255, 220));
         }
      }

      RenderTaskQueue.popPass();
      RenderTaskQueue.commitTasks();
   }

   public SwapWheelScreen() {
      super(Component.literal(""));
      this.itemScaleAnimations = new Animation[3];
      this.hoverAnimations = new Animation[3];
      this.selectionAnimations = new Animation[3];

      for (int var1 = 0; var1 < 3; var1++) {
         this.itemScaleAnimations[var1] = new Animation(1.0F, ITEM_SCALE_ANIM_SPEED, Easing.linear);
         this.hoverAnimations[var1] = new Animation(0.0F, HOVER_ANIM_SPEED, Easing.easeOutSine);
         this.selectionAnimations[var1] = new Animation(0.0F, SELECTION_ANIM_SPEED, Easing.easeOutSine);
      }
   }

   private void updateHoveredSlot(int var1, int var2, float var3, float var4) {
      double var5 = var1 - var3;
      double var7 = var2 - var4;
      double var9 = Math.hypot(var5, var7);
      if (var9 < INNER_DEADZONE_RADIUS) {
         this.hoveredSlot = -1;
      } else {
         double var11 = Math.atan2(var7, var5) + ROTATION_OFFSET_ANGLE;
         if (var11 < 0.0) {
            var11 += TWO_PI;
         }

         double var13 = SECTOR_ANGLE_SIZE;
         int var15 = (int)(var11 / var13);
         if (var15 >= 3) {
            var15 = 2;
         }

         this.hoveredSlot = var15;
      }
   }

   public int getHoveredSlot() {
      return this.hoveredSlot;
   }

   private ItemStack getStackForSlot(int var1) {
      ItemWheelConfig var2 = DeepSeekClient.getInstance().getHandlerManager().getItemWheelConfig();
      return var2 == null ? ItemStack.EMPTY : var2.onCloseContainer(var1);
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }
}
