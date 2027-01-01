package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class HandInteractionHandler implements MinecraftAccess {
   private final WorldToScreen worldToScreen;
   private float dragStartPitch;
   private final BooleanSetting itemsOnly;
   private final HandTransformSettings offHandSettings;
   private double dragStartX;
   private InteractionHand draggedHand;
   private final HandTransformSettings mainHandSettings;
   private float dragStartYaw;
   private double dragStartY;

   private InteractionHand pickHand(double var1, double var3) {
      if (mc.player != null && mc.getWindow() != null) {
         int var5 = mc.getWindow().getWidth();
         int var6 = mc.getWindow().getHeight();
         if (var5 > 0 && var6 > 0) {
            double[] var7 = this.worldToScreen.computeBothHandsBounds(var1, var3);
            double var8 = var7[0];
            double var10 = var7[1];
            ShaderHandsShader var12 = ShaderHandsShader.getInstance();
            if (var12.isHandHovered(var8, var10)) {
               return !var12.renderSoftOutline(var8, var10) ? null : this.pickHand(var8, var10, var5, var6);
            } else {
               boolean var13 = this.isHandUsable(InteractionHand.MAIN_HAND)
                  && this.worldToScreen.isPointInsideHand(this.mainHandSettings, this.isRightHand(InteractionHand.MAIN_HAND), var8, var10, var5, var6);
               boolean var14 = this.isHandUsable(InteractionHand.OFF_HAND)
                  && this.worldToScreen.isPointInsideHand(this.offHandSettings, this.isRightHand(InteractionHand.OFF_HAND), var8, var10, var5, var6);
               if (!var13 && !var14) {
                  return null;
               } else if (var13 && !var14) {
                  return InteractionHand.MAIN_HAND;
               } else {
                  return var14 && !var13 ? InteractionHand.OFF_HAND : this.pickHand(var8, var10, var5, var6);
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public ScreenRect getHoveredHandBounds() {
      InteractionHand var1 = this.getActiveHand();
      return var1 == null ? null : this.worldToScreen.computeBothHandsBounds(this.getTransformSettings(var1), this.isRightHand(var1));
   }

   public void onMouseScroll(MouseScrollEvent var1) {
      if (!var1.isCancelled()) {
         InteractionHand var2 = this.pickHand(mc.mouseHandler.xpos(), mc.mouseHandler.ypos());
         if (var2 != null) {
            float var3 = Math.signum((float)var1.getScrollDelta());
            if (var3 != 0.0F) {
               this.getTransformSettings(var2).addScale(var3);
               var1.setCancelled(true);
            }
         }
      }
   }

   public void onMouseScroll(InteractionHand var1) {
      if (this.draggedHand == var1) {
         this.draggedHand = null;
      }
   }

   public HandInteractionHandler(BooleanSetting var1, HandTransformSettings var2, HandTransformSettings var3, WorldToScreen var4) {
      this.itemsOnly = var1;
      this.mainHandSettings = var2;
      this.offHandSettings = var3;
      this.worldToScreen = var4;
   }

   public void onMouseScroll(MousePressEvent var1) {
      if (!var1.isCancelled() && var1.getButton() == 0) {
         InteractionHand var2 = this.pickHand(var1.getX(), var1.getY());
         if (var2 != null) {
            double[] var3 = this.worldToScreen.computeBothHandsBounds(var1.getX(), var1.getY());
            HandTransformSettings var4 = this.getTransformSettings(var2);
            this.draggedHand = var2;
            this.dragStartX = var3[0];
            this.dragStartY = var3[1];
            this.dragStartYaw = var4.createSetting().get();
            this.dragStartPitch = var4.getYSetting().get();
            var1.setCancelled(true);
         }
      }
   }

   public void resetDrag() {
      this.draggedHand = null;
   }

   public boolean isRightHand(InteractionHand var1) {
      if (mc.player == null) {
         return var1 == InteractionHand.MAIN_HAND;
      }

      boolean var2 = mc.player.getMainArm() == HumanoidArm.RIGHT;
      return var1 == InteractionHand.MAIN_HAND ? var2 : !var2;
   }

   private InteractionHand pickHand(double var1, double var3, int var5, int var6) {
      boolean var7 = this.isHandUsable(InteractionHand.MAIN_HAND);
      boolean var8 = this.isHandUsable(InteractionHand.OFF_HAND);
      if (var7 && !var8) {
         return InteractionHand.MAIN_HAND;
      }

      if (var8 && !var7) {
         return InteractionHand.OFF_HAND;
      }

      if (!var7) {
         return null;
      }

      double var9 = this.worldToScreen.computeHandDistanceSquared(this.mainHandSettings, this.isRightHand(InteractionHand.MAIN_HAND), var1, var3, var5, var6);
      double var11 = this.worldToScreen.computeHandDistanceSquared(this.offHandSettings, this.isRightHand(InteractionHand.OFF_HAND), var1, var3, var5, var6);
      return var9 <= var11 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
   }

   public InteractionHand getActiveHand() {
      if (this.draggedHand != null) {
         if (!this.isHandUsable(this.draggedHand)) {
            this.draggedHand = null;
            return null;
         } else {
            return this.draggedHand;
         }
      } else {
         return this.pickHand(mc.mouseHandler.xpos(), mc.mouseHandler.ypos());
      }
   }

   public HandTransformSettings getTransformSettings(InteractionHand var1) {
      return var1 == InteractionHand.MAIN_HAND ? this.mainHandSettings : this.offHandSettings;
   }

   public void updateDragPosition() {
      if (this.draggedHand != null) {
         if (!this.isHandUsable(this.draggedHand)) {
            this.draggedHand = null;
         } else {
            int var1 = mc.getWindow().getWidth();
            int var2 = mc.getWindow().getHeight();
            float var3 = this.worldToScreen.computeHorizontalFovScale(var1, var2);
            float var4 = this.worldToScreen.computeFovScale();
            double[] var5 = this.worldToScreen.computeBothHandsBounds(mc.mouseHandler.xpos(), mc.mouseHandler.ypos());
            HandTransformSettings var6 = this.getTransformSettings(this.draggedHand);
            var6.createSetting().setClamped(this.dragStartYaw + (float)((var5[0] - this.dragStartX) / var1 * var3));
            var6.getYSetting().setClamped(this.dragStartPitch - (float)((var5[1] - this.dragStartY) / var2 * var4));
         }
      }
   }

   public ScreenRect getAllHandsBounds() {
      InteractionHand var1 = this.getActiveHand();
      if (var1 == null) {
         return null;
      }

      InteractionHand var2 = var1 == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
      return this.worldToScreen
         .computeBothHandsBounds(this.getTransformSettings(var1), this.isRightHand(var1), this.getTransformSettings(var2), this.isRightHand(var2));
   }

   public boolean isHandUsable(InteractionHand var1) {
      return mc.player == null ? false : !this.itemsOnly.get() || !mc.player.getItemInHand(var1).isEmpty();
   }

   public boolean isDraggingHand(InteractionHand var1) {
      return this.draggedHand == var1 && this.isHandUsable(var1);
   }

   public boolean isDragging() {
      return this.draggedHand != null && this.isHandUsable(this.draggedHand);
   }

   public void onMouseScroll(MouseClickEvent var1) {
      if (var1.getButton() == 0 && this.draggedHand != null) {
         this.draggedHand = null;
         var1.setCancelled(true);
      }
   }
}
