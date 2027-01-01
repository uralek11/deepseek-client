package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public class CategoryPanel implements GuiElement {
   private Category category;
   private float floatValue;
   protected float positionX;
   protected float floatValue2;
   float contentHeight = 0.0F;
   private final float headerHeight;
   protected float floatValue3;
   protected float width = 116.5F;
   private List<ModuleWidget> modules;
   private final float moduleHeaderHeight;
   private final float moduleHeaderPadding;
   private static final float SCROLL_STEP = 15.0F;
   private static final float CORNER_RADIUS = 9.0F;
   private final float floatValue4;
   private final Animation scrollAnimation;

   private boolean isInsideContent(float var1, float var2) {
      return var1 >= this.positionX
         && var1 <= this.positionX + this.width
         && var2 >= this.floatValue2 + 26.0F
         && var2 <= this.floatValue2 + this.floatValue3 - 6.0F;
   }

   @Override
   public boolean mouseReleased(KeyEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).mouseReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public String toString() {
      return "Panel(category="
         + this.setCategory()
         + ", x="
         + this.getX()
         + ", y="
         + this.getY()
         + ", maxHeight="
         + this.getMaxScroll()
         + ", width="
         + this.getWidth()
         + ", height="
         + this.getHeight()
         + ", modules="
         + this.getModules()
         + ", scrollTarget="
         + this.getScrollOffset()
         + ", scrollAnimation="
         + this.getScrollAnimation()
         + ", HEADER_RECT_HEIGHT="
         + this.getHeaderHeight()
         + ", CONTENT_TOP="
         + this.getContentInset()
         + ", MODULE_ROW_HEIGHT="
         + this.getModuleHeaderHeight()
         + ", MODULE_OFFSET="
         + this.getModuleHeaderPadding()
         + ")";
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).handleMouseScrolled(var1)) {
            return true;
         }
      }

      return false;
   }

   public float getX() {
      return this.positionX;
   }

   public CategoryPanel(Category var1) {
      this.floatValue3 = 264.0F;
      this.modules = new ArrayList<>();
      this.scrollAnimation = new Animation(0.0F, 6.0F, Easing.easeOutExpo);
      this.headerHeight = 26.0F;
      this.floatValue4 = 26.0F;
      this.moduleHeaderHeight = 17.0F;
      this.moduleHeaderPadding = 4.0F;
      this.category = var1;
   }

   @Override
   public boolean mouseReleased(CharacterEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).mouseReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getX());
      var2 = var2 * 59 + Float.floatToIntBits(this.getY());
      var2 = var2 * 59 + Float.floatToIntBits(this.getMaxScroll());
      var2 = var2 * 59 + Float.floatToIntBits(this.getWidth());
      var2 = var2 * 59 + Float.floatToIntBits(this.getHeight());
      var2 = var2 * 59 + Float.floatToIntBits(this.getScrollOffset());
      var2 = var2 * 59 + Float.floatToIntBits(this.getHeaderHeight());
      var2 = var2 * 59 + Float.floatToIntBits(this.getContentInset());
      var2 = var2 * 59 + Float.floatToIntBits(this.getModuleHeaderHeight());
      var2 = var2 * 59 + Float.floatToIntBits(this.getModuleHeaderPadding());
      Object var3 = this.setCategory();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getModules();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getScrollAnimation();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public float getMaxScroll() {
      return this.contentHeight;
   }

   public void setX(float var1) {
      this.positionX = var1;
   }

   public ModuleWidget findModuleAt(float var1, float var2) {
      float var3 = this.floatValue2 + 26.0F;
      float var4 = this.floatValue2 + this.floatValue3 - 2.0F;
      if (!(var1 < this.positionX) && !(var1 > this.positionX + this.width) && !(var2 < var3) && !(var2 > var4)) {
         for (ModuleWidget var6 : this.modules) {
            if (var6.isVisible() && !(var6.getVisibilityAnimation().getValue() <= 0.01F) && var6.isMouseOver(var1, var2, 17.0F)) {
               return var6;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void setCategory(Category var1) {
      this.category = var1;
   }

   public void setContentHeight(float var1) {
      this.contentHeight = var1;
   }

   public List<ModuleWidget> getModules() {
      return this.modules;
   }

   public Category setCategory() {
      return this.category;
   }

   public float getHeight() {
      return this.floatValue3;
   }

   public float getModuleHeaderHeight() {
      return 17.0F;
   }

   @Override
   public boolean handleCharTyped(CharacterEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).handleCharTyped(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof CategoryPanel var2)) {
         return false;
      } else {
         if (!var2.mouseClicked(this)) {
            return false;
         }

         if (Float.compare(this.getX(), var2.getX()) != 0) {
            return false;
         }

         if (Float.compare(this.getY(), var2.getY()) != 0) {
            return false;
         }

         if (Float.compare(this.getMaxScroll(), var2.getMaxScroll()) != 0) {
            return false;
         }

         if (Float.compare(this.getWidth(), var2.getWidth()) != 0) {
            return false;
         }

         if (Float.compare(this.getHeight(), var2.getHeight()) != 0) {
            return false;
         }

         if (Float.compare(this.getScrollOffset(), var2.getScrollOffset()) != 0) {
            return false;
         }

         if (Float.compare(this.getHeaderHeight(), var2.getHeaderHeight()) != 0) {
            return false;
         }

         if (Float.compare(this.getContentInset(), var2.getContentInset()) != 0) {
            return false;
         }

         if (Float.compare(this.getModuleHeaderHeight(), var2.getModuleHeaderHeight()) != 0) {
            return false;
         }

         if (Float.compare(this.getModuleHeaderPadding(), var2.getModuleHeaderPadding()) != 0) {
            return false;
         }

         Object var3 = this.setCategory();
         Object var4 = var2.setCategory();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getModules();
            Object var6 = var2.getModules();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getScrollAnimation();
               Object var8 = var2.getScrollAnimation();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public float getWidth() {
      return this.width;
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, boolean var2) {
      for (int var3 = this.modules.size() - 1; var3 >= 0; var3--) {
         if (this.modules.get(var3).handleMouseScrolled(var1, var2)) {
            return true;
         }
      }

      return false;
   }

   public void setWidth(float var1) {
      this.width = var1;
   }

   @Override
   public boolean keyReleased(KeyEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).keyReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean handleKeyReleased(KeyEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).handleKeyReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   public float getModuleHeaderPadding() {
      return 4.0F;
   }

   public void setModules(List<ModuleWidget> var1) {
      this.modules = var1;
   }

   @Override
   public boolean handleMouseScrolled(double var1, double var3, double var5, double var7) {
      for (int var9 = this.modules.size() - 1; var9 >= 0; var9--) {
         if (this.modules.get(var9).handleMouseScrolled(var1, var3, var5, var7)) {
            return true;
         }
      }

      return false;
   }

   public void getModules(float var1) {
      this.floatValue2 = var1;
   }

   public Animation getScrollAnimation() {
      return this.scrollAnimation;
   }

   public float getContentInset() {
      return 26.0F;
   }

   public float getScrollOffset() {
      return this.floatValue;
   }

   @Override
   public boolean handleKeyPressed(KeyEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).handleKeyPressed(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      int var5 = ThemeColor.HUD_BACKGROUND.applyAlpha(var4);
      RoundedRectShader.drawBlurRectUniformDefault(
         this.positionX,
         this.floatValue2,
         this.width,
         this.floatValue3,
         9.0F,
         ColorUtil.applyAlphaFactor(var5, var4 - 0.05F),
         ColorUtil.applyAlphaFactor(var5, var4 - 0.3F),
         3.0F,
         var4
      );
      AnimatedFont var6 = FontManager.animatedFont[18];
      var6.drawComponent(var1, this.category.getName(), this.positionX + 8.0F, this.floatValue2 + 8.5F, ThemeColor.HEADER_TEXT.applyAlpha(var4));
      AnimatedFont var7 = FontManager.categoryIcons[21];
      String var8 = String.valueOf(this.category.getIcon());
      float var9 = var7.getStringWidth(var8);
      float var10 = var7.getLineHeight();
      float var11 = this.positionX + this.width - var9 - 8.0F;
      float var12 = this.floatValue2 + (26.0F - var10) / 2.0F + 1.0F;
      var7.drawComponent(var1, var8, var11, var12, ThemeColor.CATEGORY_ICON.applyAlpha(var4));
      float var13 = 2.0F;
      float var14 = 2.0F;
      float var15 = 0.0F;
      int var16 = 0;

      for (ModuleWidget var18_2 : this.modules) {
         var18_2.updateVisibilityAnimation();
         float var19 = var18_2.getVisibilityAnimation().getValue();
         if (var18_2.isVisible() || !(var19 <= 0.01F)) {
            var15 += (17.0F + var18_2.getContentHeight() + 4.0F) * var19;
            var16++;
         }
      }

      if (var16 > 0) {
         var15 -= 4.0F;
      }

      float var17 = this.floatValue2 + 26.0F;
      float var18 = this.floatValue3 - 26.0F - 2.0F;
      float var19 = var17 + var18;
      this.contentHeight = Math.max(0.0F, 2.0F + var15 - var18);
      this.floatValue = Mth.clamp(this.floatValue, 0.0F, this.contentHeight);
      this.scrollAnimation.update(this.floatValue);
      float var20 = this.scrollAnimation.getValue();
      ScissorStack.push(this.positionX, var17, this.width, var18);
      float var21 = var17 + 2.0F - var20;

      for (ModuleWidget var23 : this.modules) {
         float var24 = var23.getVisibilityAnimation().getValue();
         if (var23.isVisible() || !(var24 <= 0.01F)) {
            float var25 = 17.0F + var23.getContentHeight();
            var23.setModule(this);
            var23.setX(this.positionX - 14.0F * (1.0F - var24));
            var23.setY(var21);
            var23.handleKeyPressed(this.width);
            var23.setHeight(var25);
            if (var21 + var25 > var17 && var21 < var19) {
               var23.render(var1, var2, var3, var4);
            }

            var21 += (var25 + 4.0F) * var24;
         }
      }

      ScissorStack.pop();
   }

   private boolean findModuleAt(ModuleWidget var1, float var2, float var3) {
      return var1.isVisible() && var1.getVisibilityAnimation().getValue() > 0.01F && var1.containsPoint(var2, var3);
   }

   @Override
   public void close() {
      for (ModuleWidget var2 : this.modules) {
         var2.close();
      }
   }

   public float getHeaderHeight() {
      return 26.0F;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      for (int var2 = this.modules.size() - 1; var2 >= 0; var2--) {
         if (this.modules.get(var2).mouseReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   protected boolean mouseClicked(Object var1) {
      return var1 instanceof CategoryPanel;
   }

   public float getY() {
      return this.floatValue2;
   }

   @Override
   public boolean mouseReleased(double var1, double var3, double var5, double var7) {
      if (!(var1 < this.positionX)
         && !(var1 > this.positionX + this.width)
         && !(var3 < this.floatValue2)
         && !(var3 > this.floatValue2 + this.floatValue3)
         && var7 != 0.0) {
         for (int var9 = this.modules.size() - 1; var9 >= 0; var9--) {
            ModuleWidget var10 = this.modules.get(var9);
            if (this.findModuleAt(var10, (float)var1, (float)var3) && var10.mouseReleased(var1, var3, var5, var7)) {
               return true;
            }
         }

         this.floatValue = Mth.clamp(this.floatValue - (float)var7 * 15.0F, 0.0F, this.contentHeight);
         return true;
      } else {
         return false;
      }
   }

   public void setHeight(float var1) {
      this.floatValue3 = var1;
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, double var2, double var4) {
      for (int var6 = this.modules.size() - 1; var6 >= 0; var6--) {
         if (this.modules.get(var6).handleMouseScrolled(var1, var2, var4)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void renderOverlay(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      for (ModuleWidget var6 : this.modules) {
         var6.renderOverlay(var1, var2, var3, var4);
      }
   }

   public void handleCharTyped(float var1) {
      this.floatValue = var1;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = var3.x;
      float var5 = var3.y;
      if (!this.isInsideContent(var4, var5)) {
         return false;
      }

      for (int var6 = this.modules.size() - 1; var6 >= 0; var6--) {
         ModuleWidget var7 = this.modules.get(var6);
         if ((var7.isWaitingForKeybind() || this.findModuleAt(var7, var4, var5)) && var7.mouseClicked(var1, var2)) {
            return true;
         }
      }

      for (int var6 = this.modules.size() - 1; var6 >= 0; var6--) {
         ModuleWidget var7 = this.modules.get(var6);
         if (var7.isVisible() && var7.isMouseOver(var4, var5, 17.0F)) {
            if (var1.button() == 0) {
               var7.getModule().toggle();
            } else if (var1.button() == 1 && !var7.getSettingElements().isEmpty()) {
               var7.setExpanded(!var7.isExpanded());
            } else if (var1.button() == 2) {
               var7.setWaitingForKeybind(true);
            }

            return true;
         }
      }

      return false;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1, double var2, double var4) {
      for (int var6 = this.modules.size() - 1; var6 >= 0; var6--) {
         if (this.modules.get(var6).mouseReleased(var1, var2, var4)) {
            return true;
         }
      }

      return false;
   }
}
