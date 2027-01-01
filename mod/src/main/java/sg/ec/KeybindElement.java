package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class KeybindElement extends SettingElement {
   private static final float BADGE_BORDER_WIDTH = 0.5F;
   private int pendingKey;
   private static final float BADGE_HEIGHT = 9.5F;
   private static final float BADGE_ROUNDING = 2.5F;
   private static final float BADGE_TEXT_PADDING_X = 3.5F;
   private static final float KEY_BADGE_HEIGHT = 9.5F;
   private static final String NONE = "NONE";
   private static final float ELEMENT_HEIGHT = 13.0F;
   private static final float BADGE_PADDING_X = 3.5F;
   private boolean listening;
   private final KeybindSetting keybindSetting;
   private final Animation animation = new Animation(0.0F, 8.0F);

   private float measureKeyWidth(AnimatedFont var1) {
      return var1.getStringWidth(this.getKeyDisplay()) + 7.0F;
   }

   @Override
   public boolean keyReleased(KeyEvent var1) {
      if (this.listening && this.keybindSetting.isChordEnabled() && this.pendingKey == var1.key()) {
         this.applyKey(this.pendingKey);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      AnimatedFont var6 = FontManager.animatedFont[13];
      float var7 = this.getX() + 12.0F;
      float var8 = this.measureKeyWidth(var6);
      float var9 = this.getX() + this.getWidth() - 12.0F - var8;
      float var10 = this.getY() + 1.75F;
      float var11 = var9 - 7.0F;
      boolean var12 = this.containsPoint(var2, var3);
      int var13 = ThemeColor.SETTING_TEXT.applyAlpha(var4);
      float var14 = this.getY() + (13.0F - var5.getLineHeight()) / 2.0F;
      var5.drawComponent(var1, this.keybindSetting.getName(), var7, var14, var11 - var7, var13, var12, this.getFont());
      if (this.isHovered(var2, var3)) {
         CursorManager.requestHand(true);
      }

      this.animation.update(this.listening ? 1.0F : 0.0F);
      float var15 = this.animation.getValue();
      RoundedRectShader.drawBlurRectUniformDefault(var9, var10, var8, 9.5F, 2.5F, ThemeColor.SETTING_BACKGROUND.applyAlpha(var4));
      RoundedRectShader.drawGlowRectCorners(
         var9,
         var10,
         var8,
         9.5F,
         2.5F,
         BADGE_BORDER_WIDTH,
         ColorUtil.rgb(ThemeColor.SETTING_BORDER.getColor(), ThemeColor.SETTING_ACCENT.getColor(), var15),
         var4
      );
      int var16 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.SETTING_TEXT.getColor(), var15), var4);
      var6.drawComponent(var1, this.getKeyDisplay(), var9 + BADGE_TEXT_PADDING_X, var10 + (KEY_BADGE_HEIGHT - var6.getLineHeight()) / 2.0F, var16);
      this.setHeight(13.0F);
   }

   private void applyKey(int var1) {
      this.keybindSetting.setValue(var1);
      this.listening = false;
      this.pendingKey = -1;
   }

   @Override
   public boolean isVisible() {
      return this.keybindSetting.isVisible();
   }

   private String getKeyDisplay() {
      if (this.listening) {
         return this.pendingKey >= 0 ? KeyName.getKeyLabel(this.pendingKey) + " + ..." : "...";
      }

      int var1 = this.keybindSetting.get();
      return var1 == -1 ? NONE : KeyName.getKeyLabel(var1);
   }

   private void captureKey(int var1) {
      if (!this.keybindSetting.isChordEnabled()) {
         this.applyKey(var1);
      } else if (this.pendingKey < 0) {
         this.pendingKey = var1;
      } else {
         if (this.pendingKey != var1) {
            this.applyKey(KeybindSetting.withChord(this.pendingKey, var1));
         }
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      boolean var4 = this.isHovered(var3.x, var3.y);
      if (this.listening) {
         this.captureKey(1000 + var1.button());
         return true;
      }

      if (var1.button() == 2 && var4) {
         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.keybindSetting);
         this.listening = false;
         return true;
      }

      if (var1.button() == 1 && var4) {
         this.keybindSetting.setValue(-1);
         this.listening = false;
         return true;
      }

      if (var1.button() != 0) {
         return false;
      }

      if (var4) {
         this.listening = !this.listening;
         this.pendingKey = -1;
         return true;
      }

      if (this.listening) {
         this.listening = false;
         this.pendingKey = -1;
      }

      return false;
   }

   @Override
   public void close() {
      this.listening = false;
      this.pendingKey = -1;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      int var2 = 1000 + var1.button();
      if (this.listening && this.keybindSetting.isChordEnabled() && this.pendingKey == var2) {
         this.applyKey(this.pendingKey);
         return true;
      } else {
         return false;
      }
   }

   private boolean isHovered(float var1, float var2) {
      float var3 = this.measureKeyWidth(FontManager.animatedFont[13]);
      float var4 = this.getX() + this.getWidth() - 12.0F - var3;
      float var5 = this.getY() + 1.75F;
      return var1 >= var4 && var1 <= var4 + var3 && var2 >= var5 && var2 <= var5 + 9.5F;
   }

   public int getPendingKey() {
      return this.pendingKey;
   }

   public KeybindElement(KeybindSetting var1) {
      this.pendingKey = -1;
      this.keybindSetting = var1;
      this.setHeight(13.0F);
   }

   public boolean isListening() {
      return this.listening;
   }

   public Animation getAnimation() {
      return this.animation;
   }

   @Override
   public boolean handleKeyPressed(KeyEvent var1) {
      if (!this.listening) {
         return false;
      }

      int var2 = var1.key();
      if (var2 != 256 && var2 != 261 && var2 != 259) {
         this.captureKey(var2);
      } else {
         this.applyKey(-1);
      }

      return true;
   }

   public KeybindSetting getKeybindSetting() {
      return this.keybindSetting;
   }
}
