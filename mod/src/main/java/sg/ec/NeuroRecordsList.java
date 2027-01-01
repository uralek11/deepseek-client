package sg.ec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public final class NeuroRecordsList {
   private final Map<String, Animation> animations;
   private List<String> records;
   private static final String UE109 = "\ue109";
   private int selectedIndex;
   private float panelY;
   private static final String UE105 = "\ue105";
   private static final String NO_SAVED_RECORDINGS = "Сохранённых записей пока нет";
   private float panelHeight;
   private float panelWidth;
   private boolean visible;
   private int visibleRowCount;
   private float panelX;
   private static final float ROW_CORNER_RADIUS = 3.0F;
   private int scrollOffset;
   private final Animation visibilityAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);

   public void selectRecord(String var1) {
      this.selectedIndex = Math.max(0, this.records.indexOf(var1));
      this.scrollOffset = Math.clamp(this.selectedIndex - this.visibleRowCount / 2, 0, Math.max(0, this.records.size() - this.visibleRowCount));
   }

   public void updateLayout(float var1, float var2, float var3, float var4, float var5) {
      this.panelX = var1;
      this.panelWidth = var3;
      this.visibleRowCount = Math.clamp((int)((var5 - 78.0F) / 23.0F), 1, 5);
      this.scrollOffset = Math.clamp(this.scrollOffset, 0, Math.max(0, this.records.size() - this.visibleRowCount));
      this.panelHeight = Math.min(this.visibleRowCount, Math.max(1, this.records.size())) * 23 + 8;
      this.panelY = Math.clamp(var2 + 42.0F, var4 + 62.0F, Math.max(var4 + 62.0F, var4 + var5 - this.panelHeight - 8.0F));
   }

   public void hide() {
      this.visible = false;
   }

   public void updateHoverAnimation(boolean var1) {
      this.visibilityAnimation.update(this.visible && var1 ? 1.0F : 0.0F);
   }

   public void updateLayout(double var1) {
      this.scrollOffset = Math.clamp(this.scrollOffset - (int)Math.signum(var1), 0, Math.max(0, this.records.size() - this.visibleRowCount));
      this.selectedIndex = Math.clamp(
         this.selectedIndex, this.scrollOffset, Math.max(this.scrollOffset, Math.min(this.records.size() - 1, this.scrollOffset + this.visibleRowCount - 1))
      );
   }

   private float updateLayout(String var1, boolean var2) {
      Animation var3 = this.animations.computeIfAbsent(var1, var0 -> new Animation(0.0F, 7.0F, Easing.easeOutSine));
      var3.update(var2 ? 1.0F : 0.0F);
      return var3.getValue();
   }

   public void setRecords(List<String> var1) {
      this.records = List.copyOf(var1);
      this.visible = true;
   }

   public void updateLayout(GuiGraphicsExtractor var1, float var2, float var3, String var4, float var5) {
      if (!(this.visibilityAnimation.getValue() <= 0.001F)) {
         var5 *= this.visibilityAnimation.getValue();
         if (!this.visible) {
            var2 = -10000.0F;
         }

         RoundedRectShader.drawBlurRectUniformDefault(
            this.panelX, this.panelY, this.panelWidth, this.panelHeight, 5.0F, TextRenderer.drawText(GuiTheme.getPanelBackground(), 1.0F, var5)
         );
         RoundedRectShader.drawGlowRectCorners(this.panelX, this.panelY, this.panelWidth, this.panelHeight, 5.0F, 0.5F, GuiTheme.getBorder(), var5);
         if (this.records.isEmpty()) {
            TextRenderer.drawText(
               var1,
               TextRenderer.truncateText(NO_SAVED_RECORDINGS, this.panelWidth - 18.0F, 13),
               this.panelX + 9.0F,
               this.panelY + 10.0F,
               13,
               GuiTheme.getInactiveText(),
               var5
            );
         } else {
            for (int var6 = 0; var6 < Math.min(this.visibleRowCount, this.records.size() - this.scrollOffset); var6++) {
               int var7 = var6 + this.scrollOffset;
               float var8 = this.panelY + 4.0F + var6 * 23;
               boolean var9 = TextRenderer.drawRightAlignedText(var2, var3, this.panelX + 4.0F, var8, this.panelWidth - 8.0F, 23.0F);
               boolean var10 = this.records.get(var7).equals(var4);
               float var11 = this.updateLayout("picker-hover:" + var7, var9);
               float var12 = this.updateLayout("picker-selected:" + var7, var10 || var7 == this.selectedIndex);
               RoundedRectShader.drawBlurRectUniformDefault(
                  this.panelX + 4.0F,
                  var8,
                  this.panelWidth - 8.0F,
                  23.0F,
                  ROW_CORNER_RADIUS,
                  TextRenderer.drawText(GuiTheme.drawBackground(), 0.08F * var12 + 0.09F * var11, var5)
               );
               TextRenderer.drawText(var1, UE109, this.panelX + 14.0F, var8 + 11.5F, 11, GuiTheme.getInactiveText(), 1.0F, var5);
               float var13 = this.updateLayout("picker-check:" + var7, var10);
               TextRenderer.drawText(
                  var1,
                  TextRenderer.truncateText(this.records.get(var7), this.panelWidth - 54.0F, 14),
                  this.panelX + 26.0F,
                  var8 + 7.0F,
                  14,
                  ColorUtil.rgb(GuiTheme.getHeaderText(), GuiTheme.drawBackground(), var13),
                  var5
               );
               TextRenderer.drawText(var1, UE105, this.panelX + this.panelWidth - 15.0F, var8 + 11.5F, 11, GuiTheme.drawBackground(), var13, var5);
               CursorManager.requestHand(var9);
            }

            if (this.records.size() > this.visibleRowCount) {
               RoundedRectShader.drawBlurRectUniformDefault(
                  this.panelX + this.panelWidth - 3.0F,
                  this.panelY + 5.0F + (this.panelHeight - 23.0F) * this.scrollOffset / ((float)this.records.size() - this.visibleRowCount),
                  1.0F,
                  14.0F,
                  0.5F,
                  TextRenderer.drawText(GuiTheme.drawBackground(), 0.8F, var5)
               );
            }
         }
      }
   }

   public String updateLayout(KeyEvent var1) {
      if (var1.key() == 257 && !this.records.isEmpty()) {
         return this.confirmSelection(this.selectedIndex);
      }

      if (var1.key() == 265 || var1.key() == 264) {
         this.selectedIndex = Math.clamp(this.selectedIndex + (var1.key() == 265 ? -1 : 1), 0, Math.max(0, this.records.size() - 1));
         this.scrollOffset = Math.clamp(
            this.scrollOffset,
            Math.max(0, this.selectedIndex - this.visibleRowCount + 1),
            Math.min(this.selectedIndex, Math.max(0, this.records.size() - this.visibleRowCount))
         );
      }

      return null;
   }

   public NeuroRecordsList() {
      this.animations = new HashMap<>();
      this.records = List.of();
      this.visibleRowCount = 5;
   }

   private String confirmSelection(int var1) {
      this.hide();
      return this.records.get(var1);
   }

   public String updateLayout(float var1, float var2) {
      if (!this.visible) {
         return null;
      } else if (!TextRenderer.drawRightAlignedText(var1, var2, this.panelX, this.panelY, this.panelWidth, this.panelHeight)) {
         this.hide();
         return null;
      } else {
         int var3 = (int)((var2 - this.panelY - 4.0F) / 23.0F);
         return var2 >= this.panelY + 4.0F && var3 >= 0 && var3 < this.visibleRowCount && var3 + this.scrollOffset < this.records.size()
            ? this.confirmSelection(var3 + this.scrollOffset)
            : null;
      }
   }

   public boolean isShown() {
      return this.visible;
   }

   public boolean isActive() {
      return this.visible || this.visibilityAnimation.getValue() > 0.001F;
   }
}
