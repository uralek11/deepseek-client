package sg.ec;


public class SettingElement implements GuiElement {
   private float elementX;
   private float height;
   private final Animation hoverAnimation = new Animation(0.0F, 15.0F);
   private Module module;
   private float elementY;
   private final AnimatedFont.TextScrollState textScrollState = new AnimatedFont.TextScrollState();
   private CategoryPanel categoryPanel;
   private float width;

   public float getHoverProgress() {
      this.hoverAnimation.update(this.isVisible() ? 1.0F : 0.0F);
      return this.hoverAnimation.getValue();
   }

   public void setModule(Module var1) {
      this.module = var1;
   }

   public void handleKeyPressed(float var1) {
      this.width = var1;
   }

   public CategoryPanel getCategoryPanel() {
      return this.categoryPanel;
   }

   @Override
   public String toString() {
      return "Element(x="
         + this.getX()
         + ", y="
         + this.getY()
         + ", width="
         + this.getWidth()
         + ", height="
         + this.getHeight()
         + ", panel="
         + this.getCategoryPanel()
         + ", module="
         + this.getModule()
         + ", visibilityAnimation="
         + this.getHoverProgress()
         + ", scrollState="
         + this.getFont()
         + ")";
   }

   public void setModule(CategoryPanel var1) {
      this.categoryPanel = var1;
   }

   public void snapHoverAnimation() {
      this.hoverAnimation.snapTo(this.isVisible() ? 1.0F : 0.0F);
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getX());
      var2 = var2 * 59 + Float.floatToIntBits(this.getY());
      var2 = var2 * 59 + Float.floatToIntBits(this.getWidth());
      var2 = var2 * 59 + Float.floatToIntBits(this.getHeight());
      Object var3 = this.getCategoryPanel();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getModule();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      var2 = var2 * 59 + Float.floatToIntBits(this.getHoverProgress());
      Object var5 = this.getFont();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public boolean isPointHovered(float var1, float var2) {
      return false;
   }

   public float getY() {
      return this.elementY;
   }

   public AnimatedFont.TextScrollState getFont() {
      return this.textScrollState;
   }

   public void setY(float var1) {
      this.elementY = var1;
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.height;
   }

   public Module getModule() {
      return this.module;
   }

   public boolean isMouseOver(float var1, float var2, float var3) {
      return var1 >= this.elementX && var1 <= this.elementX + this.width && var2 >= this.elementY && var2 <= this.elementY + var3;
   }

   public boolean isVisible() {
      return true;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SettingElement var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getX(), var2.getX()) != 0) {
            return false;
         }

         if (Float.compare(this.getY(), var2.getY()) != 0) {
            return false;
         }

         if (Float.compare(this.getWidth(), var2.getWidth()) != 0) {
            return false;
         }

         if (Float.compare(this.getHeight(), var2.getHeight()) != 0) {
            return false;
         }

         Object var3 = this.getCategoryPanel();
         Object var4 = var2.getCategoryPanel();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getModule();
            Object var6 = var2.getModule();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               if (Float.compare(this.getHoverProgress(), var2.getHoverProgress()) != 0) {
                  return false;
               }

               Object var7 = this.getFont();
               Object var8 = var2.getFont();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public float getX() {
      return this.elementX;
   }

   public boolean containsPoint(float var1, float var2) {
      return var1 >= this.elementX && var1 <= this.elementX + this.width && var2 >= this.elementY && var2 <= this.elementY + this.height;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SettingElement;
   }

   public void setX(float var1) {
      this.elementX = var1;
   }

   public void setHeight(float var1) {
      this.height = var1;
   }
}
