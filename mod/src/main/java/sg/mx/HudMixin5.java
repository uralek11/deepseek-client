package sg.mx;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatNameHighlighter;
import sg.ec.EventBus;
import sg.ec.ScoreboardRenderEvent;

@Mixin(Hud.class)
public abstract class HudMixin5 {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private static final Comparator<PlayerScoreEntry> SCORE_DISPLAY_ORDER = Comparator.<PlayerScoreEntry>comparingInt(PlayerScoreEntry::value)
      .reversed()
      .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER);

   @Shadow
   public abstract Font getFont();

   @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void displayScoreboardSidebar(GuiGraphicsExtractor var1, Objective var2, CallbackInfo var3) {
      Scoreboard var4 = var2.getScoreboard();
      NumberFormat var5 = var2.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
      List<ScoreboardRenderEvent.ScoreboardLine> var6 = new ArrayList<>();
      var4.listPlayerScores(var2).stream().filter(var0 -> !var0.isHidden()).sorted(SCORE_DISPLAY_ORDER).limit(15L).forEach(var3x -> {
         PlayerTeam var4x = var4.getPlayersTeam(var3x.owner());
         Component var5x = PlayerTeam.formatNameForTeam(var4x, var3x.ownerName());
         Component var6x = var3x.formatValue(var5);
         var6.add(new ScoreboardRenderEvent.ScoreboardLine(var5x, var6x));
      });
      ScoreboardRenderEvent var7 = new ScoreboardRenderEvent(var2, var2.getDisplayName(), var6);
      EventBus.post(var7);
      if (var7.isCancelled()) {
         var3.cancel();
      } else {
         var7.replaceTitleText(ChatNameHighlighter.replaceNameInText(var7.getTitle()));

         for (ScoreboardRenderEvent.ScoreboardLine var9 : var7.getLines()) {
            var9.setName(ChatNameHighlighter.replaceNameInText(var9.getName()));
            var9.setText(ChatNameHighlighter.replaceNameInText(var9.getText()));
         }

         this.renderSidebar(var1, var7.getTitle(), var7.getLines());
         var3.cancel();
      }
   }

   @Unique
   private void renderSidebar(GuiGraphicsExtractor var1, Component var2, List<ScoreboardRenderEvent.ScoreboardLine> var3) {
      Font var4 = this.getFont();
      int var5 = var4.width(var2);
      int var6 = var5;
      int var7 = var4.width(": ");

      for (ScoreboardRenderEvent.ScoreboardLine var9 : var3) {
         int var10 = var4.width(var9.getText());
         var6 = Math.max(var6, var4.width(var9.getName()) + (var10 > 0 ? var7 + var10 : 0));
      }

      int var8 = var3.size();
      int var9_2 = var8 * 9;
      int var10 = var1.guiHeight() / 2 + var9_2 / 3;
      int var11 = var1.guiWidth() - var6 - 3;
      int var12 = var1.guiWidth() - 1;
      int var13 = this.minecraft.options.getBackgroundColor(0.3F);
      int var14 = this.minecraft.options.getBackgroundColor(0.4F);
      int var15 = var10 - var8 * 9;
      var1.fill(var11 - 2, var15 - 9 - 1, var12, var15 - 1, var14);
      var1.fill(var11 - 2, var15 - 1, var12, var10, var13);
      var1.text(var4, var2, var11 + var6 / 2 - var5 / 2, var15 - 9, -1, false);

      for (int var16 = 0; var16 < var8; var16++) {
         ScoreboardRenderEvent.ScoreboardLine var17 = var3.get(var16);
         int var18 = var10 - (var8 - var16) * 9;
         int var19 = var4.width(var17.getText());
         var1.text(var4, var17.getName(), var11, var18, -1, false);
         var1.text(var4, var17.getText(), var12 - var19, var18, -1, false);
      }
   }
}
