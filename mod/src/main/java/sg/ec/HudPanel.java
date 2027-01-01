package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class HudPanel implements MinecraftAccess {
   private float dragOffsetX;
   private final Animation tiltAnimation;
   private final BooleanGroupSetting visibilitySetting;
   private float lastMouseX;
   private boolean dragging;
   private float targetY;
   private float dragOffsetY;
   private final DraggingManager draggingManager;
   private long lastFrameTime;
   private final String name;
   private float currentY;
   private float currentX;
   private float width;
   private static HudPanel draggingPanel;
   private float height;
   private final Animation scaleAnimation = new Animation(1.0F, 10.0F, Easing.easeOutBack);
   private float targetX;
   private static final float MAX_SNAP_DISTANCE = Float.MAX_VALUE;
   private final boolean draggable;
   private final float defaultX;
   private final float defaultY;

   public void setCurrentX(float var1) {
      this.currentX = var1;
   }

   public void setLastMouseX(float var1) {
      this.lastMouseX = var1;
   }

   public float getTargetX() {
      return this.targetX;
   }

   public float getCurrentX() {
      return this.currentX;
   }

   public Animation getTiltAnimation() {
      return this.tiltAnimation;
   }

   public void setWidth(float var1) {
      this.width = var1;
   }

   public float getDragOffsetX() {
      return this.dragOffsetX;
   }

   public boolean isDraggable() {
      return this.draggable;
   }

   public String getName() {
      return this.name;
   }

   public void onMousePress(MousePressEvent var1) {
      if (!var1.isCancelled() && this.canDrag()) {
         float var2 = this.toGuiX(var1.getX());
         float var3 = this.toGuiY(var1.getY());
         int var4 = var1.getButton();
         if (var4 == 0 && this.draggable && draggingPanel == null && this.isHovered(var2, var3)) {
            this.dragging = true;
            draggingPanel = this;
            this.dragOffsetX = var2 - this.currentX;
            this.dragOffsetY = var3 - this.currentY;
            this.draggingManager.bringToFront(this);
            var1.setCancelled(true);
         } else if (var4 == 2 && this.draggable && this.isHovered(var2, var3)) {
            if (!Mth.equal(this.targetX, this.defaultX) || !Mth.equal(this.targetY, this.defaultY)) {
               this.targetX = this.defaultX;
               this.targetY = this.defaultY;
               this.draggingManager.save();
            }

            var1.setCancelled(true);
         }
      }
   }

   public void setDragOffsetX(float var1) {
      this.dragOffsetX = var1;
   }

   private void snapToNeighbors(boolean var1, int var2) {
      float var3 = var1 ? this.targetX : this.targetY;
      float var4 = var1 ? this.width : this.height;
      List<Float> var5 = new ArrayList<>();

      for (HudPanel var7_2 : this.draggingManager.getPanels()) {
         if (var7_2 != null && var7_2 != this && var7_2.isVisible()) {
            if (var1) {
               var5.add(var7_2.targetX);
               var5.add(var7_2.targetX + var7_2.width);
            } else {
               var5.add(var7_2.targetY);
               var5.add(var7_2.targetY + var7_2.height);
            }
         }
      }

      var5.add(var2 / 2.0F);
      float var6 = MAX_SNAP_DISTANCE;
      float var7 = var3;

      for (float var9 : var5) {
         float var10 = Math.abs(var3 - var9);
         float var11 = Math.abs(var3 + var4 / 2.0F - var9);
         float var12 = Math.abs(var3 + var4 - var9);
         float var13 = Math.min(Math.min(var10, var11), var12);
         if (var13 < var6) {
            var6 = var13;
            var7 = var10 == var13 ? var9 : (var11 == var13 ? var9 - var4 / 2.0F : var9 - var4);
         }
      }

      if (var6 <= 2.0F) {
         float var8 = Mth.clamp(var7, 0.0F, var2 - var4);
         if (var1) {
            this.targetX = var8;
         } else {
            this.targetY = var8;
         }
      }
   }

   public float getWidth() {
      return this.width;
   }

   public void clampToScreen() {
      int var1 = GuiScaleHelper.getScaledWidth();
      int var2 = GuiScaleHelper.getScaledHeight();
      float var3 = Math.max(0.0F, var1 - this.width);
      float var4 = Math.max(0.0F, var2 - this.height);
      this.targetX = Mth.clamp(this.targetX, 0.0F, var3);
      this.targetY = Mth.clamp(this.targetY, 0.0F, var4);
   }

   public boolean isDragging() {
      return this.dragging;
   }

   private boolean isVisible() {
      return this.visibilitySetting == null || this.visibilitySetting.enabledFor(this.name);
   }

   public void onMousePress(GuiGraphicsExtractor var1) {
      RoundedRectShader.popTransform();
   }

   public HudPanel(String var1, float var2, float var3, BooleanGroupSetting var4, boolean var5) {
      this.tiltAnimation = new Animation(0.0F, 12.0F, Easing.easeOutCubic);
      EventBus.subscribe(this, MousePressEvent.class, this::onMousePress, 3);
      EventBus.subscribe(this, MouseClickEvent.class, this::onMousePress);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender, 4);
      this.name = var1;
      this.targetX = this.defaultX = var2;
      this.targetY = this.defaultY = var3;
      this.currentX = var2;
      this.currentY = var3;
      this.visibilitySetting = var4;
      this.draggable = var5;
      this.draggingManager = DeepSeekClient.getInstance().getDraggingManager();
      this.draggingManager.registerPanel(this);
      EventBus.register(this);
   }

   public void setLastMouseX(boolean var1) {
      this.dragging = var1;
   }

   public DraggingManager getDraggingManager() {
      return this.draggingManager;
   }

   private boolean isHovered(float var1, float var2) {
      List<HudPanel> var3 = this.draggingManager.getPanels();

      for (int var4 = var3.size() - 1; var4 >= 0; var4--) {
         HudPanel var5 = var3.get(var4);
         if (var5 != null && var5.isVisible() && HoverUtil.isHovered(var1, var2, var5.currentX, var5.currentY, var5.width, var5.height)) {
            return var5 == this;
         }
      }

      return false;
   }

   void resetToDefault() {
      this.dragging = false;
      if (draggingPanel == this) {
         draggingPanel = null;
      }

      this.setX(this.defaultX);
      this.setY(this.defaultY);
   }

   public void setX(float var1) {
      this.targetX = var1;
      this.currentX = var1;
   }

   public void setDragOffsetY(float var1) {
      this.dragOffsetY = var1;
   }

   public void onHudRender(HudRenderEvent var1) {
      float var2 = this.toGuiX((float)mc.mouseHandler.xpos());
      float var3 = this.toGuiY((float)mc.mouseHandler.ypos());
      int var4 = GuiScaleHelper.getScaledWidth();
      int var5 = GuiScaleHelper.getScaledHeight();
      long var6 = System.nanoTime();
      float var8 = this.lastFrameTime == 0L ? 0.016666668F : Mth.clamp((float)(var6 - this.lastFrameTime) / 1.0E9F, 0.0F, 0.05F);
      float var9 = this.lastFrameTime == 0L ? 0.0F : var2 - this.lastMouseX;
      this.lastFrameTime = var6;
      this.lastMouseX = var2;
      if (!this.canDrag()) {
         if (this.dragging) {
            this.finishDrag();
            this.draggingManager.save();
         }
      } else if (this.dragging && this.draggable) {
         float var10 = Math.max(0.0F, var4 - this.width);
         float var11 = Math.max(0.0F, var5 - this.height);
         this.targetX = Mth.clamp(var2 - this.dragOffsetX, 0.0F, var10);
         this.targetY = Mth.clamp(var3 - this.dragOffsetY, 0.0F, var11);
         if (!this.isCtrlDown()) {
            this.snapToNeighbors(true, var4);
            this.snapToNeighbors(false, var5);
         }
      }

      float var10 = 1.0F - (float)Math.exp(-var8 * (this.dragging ? 24.0F : 15.0F));
      this.currentX = Mth.lerp(var10, this.currentX, this.targetX);
      this.currentY = Mth.lerp(var10, this.currentY, this.targetY);
      if (Math.abs(this.currentX - this.targetX) < 0.01F) {
         this.currentX = this.targetX;
      }

      if (Math.abs(this.currentY - this.targetY) < 0.01F) {
         this.currentY = this.targetY;
      }

      float var11 = var9 * 0.016666668F / Math.max(var8, 0.004166667F);
      float var12 = this.dragging ? Mth.clamp(var11 * 0.16F, -1.8F, 1.8F) : 0.0F;
      this.scaleAnimation.update(this.dragging ? 1.035F : 1.0F);
      this.tiltAnimation.update(var12);
      if (this.canDrag()) {
         ;
      }
   }

   private boolean isCtrlDown() {
      long var1 = mc.getWindow().handle();
      return GLFW.glfwGetKey(var1, 341) == 1 || GLFW.glfwGetKey(var1, 345) == 1;
   }

   public BooleanGroupSetting getVisibilitySetting() {
      return this.visibilitySetting;
   }

   public void setY(float var1) {
      this.targetY = var1;
      this.currentY = var1;
   }

   public float getDragOffsetY() {
      return this.dragOffsetY;
   }

   private boolean canDrag() {
      return mc.gui.screen() instanceof ChatScreen
         && DeepSeekClient.getInstance().getModuleManager().getModuleByName(Interface.class).isEnabled()
         && !mc.getDebugOverlay().showDebugScreen();
   }

   public float getDefaultX() {
      return this.defaultX;
   }

   public void setHeight(float var1) {
      this.height = var1;
   }

   public void setCurrentY(float var1) {
      this.currentY = var1;
   }

   public float getLastMouseX() {
      return this.lastMouseX;
   }

   public void snapToNeighbors(GuiGraphicsExtractor var1) {
      float var2 = this.scaleAnimation.getValue();
      float var3 = (float)Math.toRadians(this.tiltAnimation.getValue());
      float var4 = this.currentX;
      float var5 = this.currentY;
      float var6 = this.currentX + this.width * var2 / 2.0F;
      float var7 = this.currentY + this.height * var2 / 2.0F;
      RoundedRectShader.drawGlowRectCorners(var4, var5, var6, var7, var2, var3);
   }

   public void setLastFrameTime(long var1) {
      this.lastFrameTime = var1;
   }

   private void finishDrag() {
      this.dragging = false;
      draggingPanel = null;
      this.targetX = Math.round(this.targetX * 2.0F) / 2.0F;
      this.targetY = Math.round(this.targetY * 2.0F) / 2.0F;
   }

   public float getAnimatedY() {
      return this.currentY;
   }

   private float toGuiY(float var1) {
      return var1 * GuiScaleHelper.getScaledHeight() / mc.getWindow().getHeight();
   }

   public float getTargetY() {
      return this.targetY;
   }

   public void onMousePress(MouseClickEvent var1) {
      if (this.draggable && this.canDrag() && var1.getButton() == 0 && this.dragging) {
         this.finishDrag();
         this.draggingManager.save();
         var1.setCancelled(true);
      }
   }

   public Animation setLastFrameTime() {
      return this.scaleAnimation;
   }

   public float getCurrentY() {
      return this.currentY;
   }

   public float getHeight() {
      return this.height;
   }

   public float getDefaultY() {
      return this.defaultY;
   }

   public long getLastFrameTime() {
      return this.lastFrameTime;
   }

   private float toGuiX(float var1) {
      return var1 * GuiScaleHelper.getScaledWidth() / mc.getWindow().getWidth();
   }

   public float getAnimatedX() {
      return this.currentX;
   }
}
