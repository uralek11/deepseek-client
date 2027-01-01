package sg.ec;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class TargetHud implements HudElement {
   private final Animation healthAnimation;
   private float lastHurtRatio;
   private final HudPanel panel;
   private final Animation visibilityAnimation = new Animation(0.0F, 6.0F, Easing.easeOutCubic);
   private static final Vector4f spriteBounds = new Vector4f(8.0F, 8.0F, 4.0F, 8.0F);
   private final AnimatedFont.TextFadeState healthFont;
   private final Animation absorptionAnimation;
   private final CopyOnWriteArrayList<TargetHud.HitParticle> hitParticles;
   private static final String X_MARKER = "х";
   private Entity lastTarget;
   private static final EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
   };

   @Override
   public void render(HudRenderEvent var1) {
      float var2 = this.panel.getCurrentX();
      float var3 = this.panel.getCurrentY();
      AttackAura var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      LivingEntity var5 = var4 != null && var4.isEnabled() ? var4.findTarget() : null;
      Entity var6 = this.resolveTarget(var5);
      float var7 = var6 != null ? 1.0F : 0.0F;
      if ((var6 != null ? var6 : this.lastTarget) instanceof LivingEntity var9) {
         float var10 = Math.max(1.0F, var9.getMaxHealth());
         float var11 = Mth.clamp(this.getTargetHealth(var9) / var10, 0.0F, 1.0F);
         float var12 = Mth.clamp(var9.getAbsorptionAmount() / 20.0F, 0.0F, 1.0F);
         if (var6 != this.lastTarget && var6 != null) {
            this.healthAnimation.snapTo(var11);
            this.absorptionAnimation.snapTo(var12);
         }

         this.healthAnimation.update(var11);
         this.absorptionAnimation.update(var12);
      }

      this.visibilityAnimation.update(var7);
      if (this.visibilityAnimation.getValue() <= 0.01F && !this.hitParticles.isEmpty()) {
         this.hitParticles.clear();
      }

      if (this.visibilityAnimation.getValue() > 0.01F) {
         this.getHealthBarColor(var1.getGraphics(), var6 != null ? var6 : this.lastTarget, var2, var3);
         this.panel.setWidth(120.0F);
         this.panel.setHeight(32.0F);
      } else {
         this.panel.setWidth(0.0F);
         this.panel.setHeight(0.0F);
      }

      this.lastTarget = var6 != null ? var6 : this.lastTarget;
   }

   private int getHealthBarColor(float var1) {
      int var2 = HudBackgroundRenderer.getAccentColor();
      if (var1 > 0.5F) {
         return var2;
      }

      int var3 = ColorUtil.rgb(230, 60, 60);
      float var4 = Mth.clamp(var1 / 0.5F, 0.0F, 1.0F);
      return ColorUtil.rgb(var3, var2, var4);
   }

   private void getHealthBarColor(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, float var5) {
      boolean var6 = RenderTaskQueue.isPassActive();
      if (var6) {
         RenderTaskQueue.commitTasks();
      }

      this.getHealthBarRight(var1, var2, var3, var4, var5);
      if (var6) {
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
      }
   }

   public TargetHud(HudPanel var1) {
      this.healthAnimation = new Animation(1.0F, 7.0F, Easing.easeOutCubic);
      this.absorptionAnimation = new Animation(0.0F, 7.0F, Easing.easeOutCubic);
      this.lastTarget = null;
      this.lastHurtRatio = 0.0F;
      this.healthFont = new AnimatedFont.TextFadeState();
      this.hitParticles = new CopyOnWriteArrayList<>();
      this.panel = var1;
   }

   private void getHealthBarColor(GuiGraphicsExtractor var1, Entity var2, float var3, float var4) {
      if (var2 instanceof LivingEntity var5) {
         float var6 = this.visibilityAnimation.getValue();
         float var7 = var5.hurtTime > 0 ? Math.min(0.5F, (float)var5.hurtTime / Math.max(1, var5.hurtDuration)) : 0.0F;
         if (var7 > this.lastHurtRatio) {
            for (int var8 = 0; var8 < 12; var8++) {
               this.hitParticles.add(new TargetHud.HitParticle(new Vec3(20.0, 20.0, 0.0)));
            }
         }

         this.lastHurtRatio = var7;
         int var8 = ThemeColor.HUD_BACKGROUND.applyAlpha(var6);
         RoundedRectShader.drawBlurRectUniformDefault(
            var3, var4, 120.0F, 32.0F, 8.0F, ColorUtil.applyAlphaFactor(var8, var6 - 0.1F), ColorUtil.applyAlphaFactor(var8, var6 - 0.4F), 3.0F, var6
         );
         this.getHealthBarColor(var1, var2, var3, var4, var6);
         this.getHealthBarColor(var1, var5, var3, var4, var6);
         this.drawHealthBar(var1, var5, var3, var4, var6);
         this.getHealthBarColor(var3, var4, var6);
         this.getHealthBarRight(var1, var2, var3, var4, var6);
      }
   }

   private void getHealthBarColor(GuiGraphicsExtractor var1, Entity var2, float var3, float var4, float var5) {
      String var6 = var2.getName().getString();
      int var7 = ThemeColor.HUD_TEXT.applyAlpha(var5);
      float var8 = 36.0F;
      FontManager.semiboldFont[15].drawComponent(var1, var6, var3 + 32.0F, var4 + 6.0F, var7, var8);
   }

   private float getHealthBarRight(float var1) {
      return var1 + 120.0F - 4.0F - 12.0F;
   }

   private void getHealthBarRight(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, float var5) {
      float var6 = var3 + 32.0F - 2.0F;
      float var7 = var4 + 16.0F + 1.0F;
      int var8 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(0, 0, 0), 0.25F * var5);
      int var9 = ThemeColor.HUD_TEXT.applyAlpha(var5);

      for (EquipmentSlot var13 : equipmentSlots) {
         ItemStack var14 = var2.getItemBySlot(var13);
         if (!var14.isEmpty()) {
            RoundedRectShader.drawGlowRectCorners(var1, var14, var6 + 0.5F, var7 + 0.5F, 8.0F, var5);
         } else {
            String var15 = X_MARKER;
            float var16 = FontManager.semiboldFont[14].getStringWidth(var15);
            float var17 = var6 + (9.0F - var16) / 2.0F;
            float var18 = var7 + (9.0F - FontManager.semiboldFont[14].getLineHeight()) / 2.0F;
            FontManager.semiboldFont[14].drawComponent(var1, var15, var17, var18, var9);
         }

         var6 += 10.0F;
      }
   }

   private Entity resolveTarget(LivingEntity var1) {
      return (Entity)(var1 == null && mc.gui.screen() instanceof ChatScreen ? mc.player : var1);
   }

   private void drawHealthBar(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, float var5) {
      float var6 = this.getTargetHealth(var2);
      float var7 = this.getHealthBarRight(var3);
      float var8 = this.drawHealthBar(var4);
      float var9 = var7 - 12.0F;
      float var10 = var8 - 12.0F;
      int var11 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(35, 35, 40), var5);
      float var12 = Mth.clamp(this.healthAnimation.getValue(), 0.0F, 1.0F);
      int var13 = ColorUtil.applyAlphaFactor(this.getHealthBarColor(var12), var5);
      RoundedRectShader.drawGlowRectCorners(var9, var10, 24.0F, 8.5F, 10.0F, var12, var11, var13, 1.0F);
      float var14 = Mth.clamp(this.absorptionAnimation.getValue(), 0.0F, 1.0F);
      if (var14 > 0.01F) {
         int var15 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(255, 210, 0), var5);
         int var16 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(35, 35, 40), 0.0F);
         RoundedRectShader.drawGlowRectCorners(var9, var10, 24.0F, 8.5F, 10.0F, var14 * 0.5F, var16, var15, 1.0F);
      }

      String var15_2 = String.valueOf(Math.max(0, Math.round(var6)));
      int var16 = ThemeColor.HUD_TEXT.applyAlpha(var5);
      float var17 = FontManager.semiboldFont[14].getStringWidth(var15_2);
      FontManager.semiboldFont[14].drawComponent(var1, var15_2, var7 + var17 / 2.0F, var8 - 4.0F, var16, var17 + 4.0F, this.healthFont);
   }

   public CopyOnWriteArrayList<TargetHud.HitParticle> getHealthBarColor() {
      return this.hitParticles;
   }

   private void getHealthBarRight(GuiGraphicsExtractor var1, Entity var2, float var3, float var4, float var5) {
      if (var2 instanceof LivingEntity var6) {
         if (var2 instanceof Player) {
            Identifier var7;
            if (var2 instanceof AbstractClientPlayer var8) {
               var7 = var8.getSkin().body().texturePath();
            } else {
               var7 = DefaultPlayerSkin.getDefaultTexture();
            }

            RoundedRectShader.drawGlowRectCorners(var7, var6, var3 + 4.0F, var4 + 4.0F, 24.0F, 24.0F, 6.0F, var5);
         } else {
            int var7_2 = ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var5);
            RoundedRectShader.drawBlurRectUniformDefault(var3 + 4.0F, var4 + 4.0F, 24.0F, 24.0F, 6.0F, ThemeColor.HUD_BACKGROUND.applyAlpha(var5));
            String var8_2 = "?";
            float var9 = FontManager.semiboldFont[16].getStringWidth(var8_2);
            FontManager.semiboldFont[16].drawComponent(var1, var8_2, var3 + 4.0F + (24.0F - var9) / 2.0F, var4 + 4.0F + 7.0F, var7_2);
         }
      }
   }

   private float drawHealthBar(float var1) {
      return var1 + 16.0F;
   }

   private void getHealthBarColor(float var1, float var2, float var3) {
      long var4 = System.currentTimeMillis();
      this.hitParticles.removeIf(var2x -> var4 - var2x.startTime > var2x.lifetime);

      for (TargetHud.HitParticle var7 : this.hitParticles) {
         var7.update(var4, var1, var2);
         float var8 = 2.3F;
         int var9 = ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var7.alpha * var3);
         RoundedRectShader.drawBlurRectUniformDefault(
            (float)var7.currentPos.x - 5.0F, (float)var7.currentPos.y - 5.0F, var8 * 2.0F, var8 * 2.0F, var8 - 1.0F, var9
         );
      }
   }

   private float getTargetHealth(LivingEntity var1) {
      ScoreboardHealth var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ScoreboardHealth.class);
      if (var2 != null && var2.isEnabled()) {
         float var3 = EntityTargetHelper.isPlayerTarget(var1);
         float var4 = var1.getHealth() + var1.getAbsorptionAmount();
         return var3 == Math.floor(var4) ? var1.getHealth() : Math.max(0.0F, var3);
      } else {
         return var1.getHealth();
      }
   }

   public static class HitParticle {
      private final long lifetime;
      private final long startTime;
      private float alpha;
      private final Vec3 startPos;
      private final Vec3 endPos;
      private Vec3 currentPos;

      public HitParticle(Vec3 var1) {
         ThreadLocalRandom var2 = ThreadLocalRandom.current();
         this.startPos = var1;
         this.endPos = var1.add(var2.nextFloat(-38.0F, 38.0F), var2.nextFloat(-38.0F, 38.0F), 0.0);
         this.currentPos = var1;
         this.startTime = System.currentTimeMillis();
         this.lifetime = 550L + var2.nextLong(400L);
      }

      public void update(long var1, float var3, float var4) {
         float var5 = Mth.clamp((float)(var1 - this.startTime) / (float)this.lifetime, 0.0F, 1.0F);
         float var6 = 1.0F - (1.0F - var5) * (1.0F - var5) * (1.0F - var5);
         double var7 = Mth.lerp(var6, (float)this.startPos.x, (float)this.endPos.x);
         double var9 = Mth.lerp(var6, (float)this.startPos.y, (float)this.endPos.y);
         this.currentPos = new Vec3(var3 + var7, var4 + var9, 0.0);
         if (var5 < 0.08F) {
            this.alpha = var5 / 0.08F;
         } else {
            float var11 = (var5 - 0.08F) / 0.92F;
            this.alpha = 1.0F - var11 * var11;
         }
      }
   }
}
