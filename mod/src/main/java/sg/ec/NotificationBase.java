package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class NotificationBase {
   protected static final AnimatedFont font = FontManager.semiboldFont[13];
   protected static final float SEPARATOR_TEXT_GAP = 3.0F;
   protected static final float SEPARATOR_WIDTH = 0.5F;
   protected static final float NOTIFICATION_HEIGHT = 16.0F;
   protected long lifetimeMs;
   protected static final float PADDING_LEFT = 4.0F;
   protected static final float TEXT_RIGHT_GAP = 2.5F;
   protected static final float PROGRESS_RADIUS = 3.2F;
   protected static final float PADDING_RIGHT = 4.0F;
   protected static final float PROGRESS_WIDTH = 7.0F;
   protected final Animation alphaAnimation;
   protected static final float PROGRESS_HEIGHT = 2.2F;
   protected boolean slideInitialized;
   protected final long creationTime = System.currentTimeMillis();
   protected static final float ICON_TEXT_GAP = 2.0F;
   protected static final float PADDING_TOP = 4.0F;
   protected final String messageText;
   protected boolean flag;
   protected static final float SEPARATOR_HEIGHT = 8.0F;
   protected final Animation slideAnimation;
   protected final Component message;

   public final void render(GuiGraphicsExtractor var1, float var2, float var3) {
      this.initSlideAnimation(var3);
      boolean var4 = this.isExpired();
      this.alphaAnimation.update(var4 ? 0.0F : 1.0F);
      this.slideAnimation.update(var3);
      float var5 = this.alphaAnimation.getCurrentValue();
      if (!(var5 <= 0.001F)) {
         float var6 = this.slideAnimation.getCurrentValue();
         float var7 = this.getWidth();
         HudBackgroundRenderer.drawGradientBackground(var2, var6, var7, 16.0F, var5, 5.0F, 5.0F, 5.0F, 5.0F);
         this.renderContent(var1, var2, var6, var5);
         this.render(var2, var6, var7, var5);
      }
   }

   protected static float textX(float var0, float var1) {
      return initSlideAnimation(var0, var1) + 0.5F + 3.0F;
   }

   protected static float content(float var0) {
      return var0 + 4.0F;
   }

   protected abstract void renderContent(GuiGraphicsExtractor var1, float var2, float var3, float var4);

   public long getCreationTime() {
      return this.creationTime;
   }

   public void setDismissed(boolean var1) {
      this.flag = var1;
   }

   public Component getMessage() {
      return this.message;
   }

   public abstract float getWidth();

   protected void initSlideAnimation(float var1) {
      if (!this.slideInitialized) {
         this.slideAnimation.update(var1);
         this.slideInitialized = true;
      }
   }

   protected static float render(float var0, float var1) {
      return 4.0F + var0 + 2.0F + 0.5F + 3.0F + var1 + 2.5F + 7.0F + 4.0F;
   }

   public Animation getSlideAnimation() {
      return this.slideAnimation;
   }

   protected static float content(float var0, float var1) {
      return var0 + (16.0F - var1) * 0.5F;
   }

   protected float getLifetimeProgress() {
      return Mth.clamp((float)(System.currentTimeMillis() - this.creationTime) / (float)this.lifetimeMs, 0.0F, 1.0F);
   }

   protected static float initSlideAnimation(float var0, float var1) {
      return var0 + 4.0F + var1 + 2.0F;
   }

   public void dismiss() {
      this.flag = true;
   }

   public boolean isDismissed() {
      return this.flag;
   }

   protected static float separatorHeight() {
      return 8.0F;
   }

   public boolean isSlideInitialized() {
      return this.slideInitialized;
   }

   public long content() {
      return this.lifetimeMs;
   }

   protected void render(float var1, float var2, float var3, float var4) {
      float var5 = var1 + var3 - 4.0F - 7.0F;
      float var6 = var2 + 4.5F;
      int var7 = ThemeColor.SETTING_BORDER.applyAlpha(var4);
      int var8 = ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var4);
      RoundedRectShader.drawGlowRectCorners(var5, var6, 7.0F, 2.2F, 3.2F, 1.0F - this.getLifetimeProgress(), var7, var8, var4);
   }

   public Animation initSlideAnimation() {
      return this.alphaAnimation;
   }

   public String getMessageText() {
      return this.messageText;
   }

   protected NotificationBase(Component var1) {
      this.lifetimeMs = 1500L;
      this.alphaAnimation = new Animation(0.0F, 4.0F, Easing.easeOutQuart);
      this.slideAnimation = new Animation(0.0F, 6.0F, Easing.easeOutQuart);
      this.message = var1;
      this.messageText = var1.getString();
   }

   public boolean isExpired() {
      return this.flag || System.currentTimeMillis() - this.creationTime > this.lifetimeMs;
   }

   protected static float separatorY(float var0) {
      return var0 + 4.0F;
   }
}
