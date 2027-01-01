package sg.ec;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;

public class InfoHudElement implements HudElement {
   private static final float ICON_PADDING_X = 4.0F;
   private final HudPanel panel;
   private static final float ICON_OFFSET_Y = 3.0F;
   private static final float ENTRY_SPACING = 6.0F;
   private static final String DEEPSEEK = "DeepSeek Client";
   private static final float LABEL_PADDING = 11.0F;
   private static final int FIRST_ROW_MAX_ENTRIES = 5;
   private final List<InfoHudElement.InfoRow> entries = new ArrayList<>();
   private static final String X_D_Y_D_Z_D = "x%d y%d z%d";

   private double getSpeedBps() {
      double var1 = mc.player.getX() - mc.player.xo;
      double var3 = mc.player.getZ() - mc.player.zo;
      double var5 = Math.sqrt(var1 * var1 + var3 * var3);
      return Math.round(var5 * 200.0) / 10.0;
   }

   private void renderEntryRow(GuiGraphicsExtractor var1, float var2, float var3, List<InfoHudElement.InfoRow> var4, int var5, int var6) {
      HudBackgroundRenderer.getAccentColorWithAlpha(var2, var3, this.renderEntryRow(var4, var5, var6), 17.0F);
      float var7 = 0.0F;

      for (int var8 = var5; var8 < var6; var8++) {
         InfoHudElement.InfoRow var9 = var4.get(var8);
         String var10 = var9.getText();
         float var11 = FontManager.semiboldFont[13].getStringWidth(var10);
         float var12 = FontManager.watermarkIcons[16].getStringWidth(String.valueOf(var9.icon));
         float var13 = 2.0F;
         FontManager.semiboldFont[13].drawComponent(var1, var10, var2 + var7 + var13 + 13.0F, var3 + 4.5F, HudBackgroundRenderer.getTextColorWithAlpha(1.0F));
         FontManager.watermarkIcons[16]
            .drawComponent(var1, String.valueOf(var9.icon), var2 + var7 + var13 + 3.0F, var3 + 4.5F, HudBackgroundRenderer.getAccentColorWithAlpha(1.0F));
         var7 += var11 + var12 + var13 + 6.0F;
      }
   }

   private float renderEntryRow(List<InfoHudElement.InfoRow> var1, int var2, int var3) {
      float var4 = 0.0F;

      for (int var5 = var2; var5 < var3; var5++) {
         InfoHudElement.InfoRow var6 = var1.get(var5);
         String var7 = var6.getText();
         float var8 = FontManager.semiboldFont[13].getStringWidth(var7);
         float var9 = FontManager.watermarkIcons[16].getStringWidth(String.valueOf(var6.icon));
         var4 += var8 + var9 + 9.3F;
      }

      return var4;
   }

   private void renderEntryRow(GuiGraphicsExtractor var1, float var2, float var3, InfoHudElement.InfoRow var4) {
      HudBackgroundRenderer.getAccentColorWithAlpha(var2, var3, this.renderEntryRow(var4), 17.0F);
      FontManager.watermarkIcons[20]
         .drawComponent(var1, String.valueOf(var4.icon), var2 + 4.0F, var3 + 3.5F, HudBackgroundRenderer.getAccentColorWithAlpha(1.0F));
      FontManager.semiboldFont[13]
         .drawComponent(
            var1,
            var4.getText(),
            var2 + 11.0F + 5.0F,
            var3 + 4.5F,
            HudBackgroundRenderer.getAccentColor(),
            HudBackgroundRenderer.getTextColorWithAlpha(1.0F),
            1.0F,
            50,
            14.0F
         );
   }

   private int getPing() {
      if (mc.getConnection() == null) {
         return 0;
      }

      PlayerInfo var1 = mc.getConnection().getPlayerInfo(mc.player.getUUID());
      return var1 == null ? 0 : Math.max(0, var1.getLatency());
   }

   private List<InfoHudElement.InfoRow> getEntries() {
      return this.entries;
   }

   private float renderEntryRow(InfoHudElement.InfoRow var1) {
      return 11.0F + FontManager.semiboldFont[13].getStringWidth(var1.getText()) + 10.200001F;
   }

   public InfoHudElement(HudPanel var1) {
      this.panel = var1;
      this.entries.add(new InfoHudElement.InfoRow('a', () -> DEEPSEEK));
      this.entries.add(new InfoHudElement.InfoRow('b', UserProfile::getProviderName));
      this.entries.add(new InfoHudElement.InfoRow('n', () -> mc.getFps(), var0 -> Math.round(var0) + "fps", 250L, 9.0F));
      this.entries.add(new InfoHudElement.InfoRow('d', this::getPing, var0 -> Math.round(var0) + "ms", 400L, 8.0F));
      this.entries.add(new InfoHudElement.InfoRow('h', this::getTime));
      this.entries
         .add(new InfoHudElement.InfoRow('l', () -> String.format(Locale.US, X_D_Y_D_Z_D, mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ())));
      this.entries.add(new InfoHudElement.InfoRow('m', this::getSpeedBps, var0 -> String.format(Locale.US, "%.1fbps", var0), 80L, 12.0F));
      this.entries.add(new InfoHudElement.InfoRow('p', TpsTracker::getTps, var0 -> Math.round(var0) + "tps", 250L, 7.0F));
   }

   private float renderEntryRow(float var1, float var2, float var3) {
      float var4 = GuiScaleHelper.getScaledWidth();
      float var5 = var1 + var2 / 2.0F;
      if (var5 > var4 * 2.0F / 3.0F) {
         return var1 + var2 - var3;
      } else {
         return var5 > var4 / 3.0F ? var1 + (var2 - var3) / 2.0F : var1;
      }
   }

   private String getTime() {
      LocalTime var1 = LocalTime.now();
      return String.format("%02d:%02d:%02d", var1.getHour(), var1.getMinute(), var1.getSecond());
   }

   @Override
   public void render(HudRenderEvent var1) {
      if (mc.player != null) {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         float var3 = this.panel.getCurrentX();
         float var4 = this.panel.getCurrentY();
         List<InfoHudElement.InfoRow> var5 = this.getEntries();
         int var6 = Math.min(5, var5.size());
         boolean var7 = var5.size() > 5;
         InfoHudElement.InfoRow var8 = var5.get(0);
         float var9 = this.renderEntryRow(var8);
         float var10 = this.renderEntryRow(var5, 1, var6);
         float var11 = var9 + var10;
         float var12 = var7 ? this.renderEntryRow(var5, 5, var5.size()) : 0.0F;
         this.panel.setWidth(var11);
         this.panel.setHeight(var7 ? 34.0F : 17.0F);
         this.renderEntryRow(var2, var3, var4, var8);
         this.renderEntryRow(var2, var3 + var9 + 2.0F, var4, var5, 1, var6);
         if (var7) {
            float var13 = this.renderEntryRow(var3, var11, var12);
            this.renderEntryRow(var2, var13, var4 + 19.0F, var5, 5, var5.size());
         }
      }
   }

   private static final class InfoRow {
      private final DoubleFunction<String> formatter;
      private boolean isInitialized;
      private final long refreshIntervalMillis;
      private final char icon;
      private double sampledValue;
      private final DoubleSupplier valueSupplier;
      private long lastSampleMillis;
      private final float smoothSpeed;
      private double animatedValue;
      private final Supplier<String> textSupplier;
      private long lastFrameNanos;

      private InfoRow(char var1, Supplier<String> var2) {
         this.icon = var1;
         this.textSupplier = var2;
         this.valueSupplier = null;
         this.formatter = null;
         this.refreshIntervalMillis = 0L;
         this.smoothSpeed = 0.0F;
      }

      private String getText() {
         if (this.valueSupplier == null) {
            return this.textSupplier.get();
         }

         long var1 = System.currentTimeMillis();
         long var3 = System.nanoTime();
         if (!this.isInitialized) {
            this.animatedValue = this.sampledValue = this.valueSupplier.getAsDouble();
            this.isInitialized = true;
            this.lastSampleMillis = var1;
            this.lastFrameNanos = var3;
         } else {
            if (var1 - this.lastSampleMillis >= this.refreshIntervalMillis) {
               this.sampledValue = this.valueSupplier.getAsDouble();
               this.lastSampleMillis = var1;
            }

            double var5 = Math.clamp((var3 - this.lastFrameNanos) / 1.0E9, 0.0, 0.05);
            double var7 = 1.0 - Math.exp(-var5 * this.smoothSpeed);
            this.animatedValue = this.animatedValue + (this.sampledValue - this.animatedValue) * var7;
            if (Math.abs(this.animatedValue - this.sampledValue) < 0.001) {
               this.animatedValue = this.sampledValue;
            }

            this.lastFrameNanos = var3;
         }

         return this.formatter.apply(this.animatedValue);
      }

      private InfoRow(char var1, DoubleSupplier var2, DoubleFunction<String> var3, long var4, float var6) {
         this.icon = var1;
         this.textSupplier = null;
         this.valueSupplier = var2;
         this.formatter = var3;
         this.refreshIntervalMillis = var4;
         this.smoothSpeed = var6;
      }
   }
}
