package sg.ec;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;

public class PotionHudElement implements HudElement {
   private static final String MINECRAFT_TEXTURES_MOB_EFFECT_STRENGTH_PNG = "minecraft:textures/mob_effect/strength.png";
   private final Map<MobEffect, PotionHudElement.PotionRowAnim> rowAnimations = new HashMap<>();
   private final Animation widthAnimation = new Animation(0.0F, 10.0F);
   private static final String POTIONS = "Potions";
   private final Animation heightAnimation = new Animation(0.0F, 10.0F);
   private final HudPanel panel;
   private final Animation visibilityAnimation = new Animation(0.0F, 5.0F);

   @Override
   public void render(HudRenderEvent var1) {
      if (mc.player == null) {
         this.panel.setWidth(0.0F);
         this.panel.setHeight(0.0F);
      } else {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         Collection<MobEffectInstance> var3 = mc.player.getActiveEffects();
         boolean var4 = var3.stream().noneMatch(this::shouldShowEffect);
         boolean var5 = mc.gui.screen() instanceof ChatScreen;
         float var6 = this.panel.getCurrentX();
         float var7 = this.panel.getCurrentY();
         float var8 = 16.0F;
         float var9 = 5.0F;
         this.visibilityAnimation.update(var4 && !var5 ? 0.0F : 1.0F);
         float var10 = this.visibilityAnimation.getValue();
         if (var10 <= 0.0F) {
            this.panel.setWidth(0.0F);
            this.panel.setHeight(0.0F);
         } else {
            float var11 = 75.0F;
            int var12 = 0;

            for (MobEffectInstance var14_2 : var3) {
               if (this.shouldShowEffect(var14_2)) {
                  var12++;
                  String var15_2 = ((MobEffect)var14_2.getEffect().value()).getDisplayName().getString();
                  boolean var16_2 = var14_2.getAmplifier() != 0;
                  String var17_2 = var16_2 ? Integer.toString(var14_2.getAmplifier() + 1) : "";
                  String var18_2 = this.formatDuration(var14_2);
                  float var19 = FontManager.semiboldFont[13].getStringWidth(var18_2);
                  float var20 = FontManager.semiboldFont[13].getStringWidth(var15_2);
                  float var21_2 = FontManager.semiboldFont[13].getStringWidth(var17_2);
                  var11 = Math.max(var11, var19 + var20 + var21_2 + 10.0F + 14.0F);
               }
            }

            boolean var13 = var5 && var4;
            this.widthAnimation.update(var13 ? 75.0F : var11);
            this.heightAnimation.update(4.0F + var12 * 11.0F);
            float var14 = this.widthAnimation.getValue();
            float var15 = var8 + this.heightAnimation.getValue();
            this.panel.setWidth(var14);
            this.panel.setHeight(var15);
            HudBackgroundRenderer.drawGradientBackground(var6, var7, var14, var15, var10, var9, var9, var9, var9);
            ScissorStack.push(var6, var7, var14, var15);
            float var16 = FontManager.guiIcons[16].getStringWidth("u");
            FontManager.semiboldFont[14].drawComponent(var2, POTIONS, var6 + 5.0F, var7 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(var10));
            FontManager.guiIcons[18].drawComponent(var2, "u", var6 + var14 - var16 - 4.5F, var7 + 5.0F, HudBackgroundRenderer.getAccentColorWithAlpha(var10));
            int var17 = 0;
            int var18 = 0;

            for (MobEffectInstance var20_2 : var3) {
               MobEffect var21 = (MobEffect)var20_2.getEffect().value();
               PotionHudElement.PotionRowAnim var22 = this.rowAnimations.computeIfAbsent(var21, var0 -> new PotionHudElement.PotionRowAnim());
               boolean var23 = this.shouldShowEffect(var20_2);
               float var24 = var7 + var22.slideAnimation.getValue() - 2.0F;
               String var25 = ((MobEffect)var20_2.getEffect().value()).getDisplayName().getString();
               boolean var26 = var20_2.getAmplifier() != 0;
               String var27 = var26 ? Integer.toString(var20_2.getAmplifier() + 1) : "";
               String var28 = this.formatDuration(var20_2);
               float var29 = FontManager.semiboldFont[13].getStringWidth(var28);
               float var30 = FontManager.semiboldFont[13].getStringWidth(var25);
               float var31 = var22.fadeAnimation.getValue();
               float var32 = 18.0F - (var17 == 0 ? 0.0F : var17 * 10.0F) + var18 * 11.0F;
               float var33 = 10.0F;
               if (var22.slideAnimation.getValue() == 0.0F && var22.fadeAnimation.getValue() < 0.1F) {
                  var22.slideAnimation.snapTo(var32);
               } else {
                  var22.slideAnimation.update(var32);
               }

               var22.fadeAnimation.update(var23 ? 1.0F : 0.0F);
               if (var22.fadeAnimation.getValue() < 0.01F) {
                  var22.slideAnimation.snapTo(0.0F);
               }

               int var34 = var20_2.getDuration();
               if (var34 < 200 && var34 > 5) {
                  int var35 = var34;
                  int var36 = 10 - var35 / 20;
                  float var37 = Mth.clamp(var35 / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F);
                  float var38 = Mth.clamp(var35 / 50.0F, 0.0F, 1.0F);
                  float var39 = Mth.cos(var35 * (float) Math.PI / 5.0F);
                  float var40 = Mth.clamp(var36 / 10.0F * 0.25F, 0.0F, 0.25F);
                  float var41 = var37 + var39 * var40 * var38;
                  var31 = Math.min(var41, var31);
               }

               Identifier var35_2 = this.getEffectTexture(var21);
               RoundedRectShader.drawGlowRectCorners(var35_2, var6 + 5.0F, var24 + 3.0F, 8.0F, 8.0F, HudBackgroundRenderer.getTextColorWithAlpha(var31));
               FontManager.semiboldFont[13]
                  .drawComponent(var2, var27, var6 + var33 + var30 + 7.5F, var24 + 2.5F, HudBackgroundRenderer.getTextColorWithAlpha(0.7F * var31));
               FontManager.semiboldFont[13].drawComponent(var2, var25, var6 + var33 + 5.5F, var24 + 2.5F, HudBackgroundRenderer.getTextColorWithAlpha(var31));
               FontManager.semiboldFont[13]
                  .drawComponent(var2, var28, var6 + var14 - var29 - 4.5F, var24 + 2.5F, HudBackgroundRenderer.getAccentColorWithAlpha(var31));
               if (!var23) {
                  var17++;
               }

               var18++;
            }

            ScissorStack.pop();
         }
      }
   }

   public PotionHudElement(HudPanel var1) {
      this.panel = var1;
   }

   private String formatDuration(MobEffectInstance var1) {
      float var2 = mc.level != null ? mc.level.tickRateManager().tickrate() : 20.0F;
      return MobEffectUtil.formatDuration(var1, 1.0F, var2).getString();
   }

   private boolean shouldShowEffect(MobEffectInstance var1) {
      if (var1.getEffect().is(MobEffects.NIGHT_VISION)) {
         FullBright var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(FullBright.class);
         if (var2 != null && var2.isEnabled() && var2.isNightVisionActive()) {
            return false;
         }
      }

      return var1.isInfiniteDuration() || var1.getDuration() > 2;
   }

   private Identifier getEffectTexture(MobEffect var1) {
      Identifier var2 = BuiltInRegistries.MOB_EFFECT.getKey(var1);
      return var2 != null
         ? Identifier.parse(var2.getNamespace() + ":textures/mob_effect/" + var2.getPath() + ".png")
         : Identifier.parse(MINECRAFT_TEXTURES_MOB_EFFECT_STRENGTH_PNG);
   }

   private static final class PotionRowAnim {
      final Animation fadeAnimation = new Animation(0.0F, 5.0F);
      final Animation slideAnimation = new Animation(0.0F, 22.0F);
   }
}
