package sg.ec;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

public class Trajectory extends Module {
   private static final double TAU = Math.PI * 2;
   private static final float GLOW_RADIUS_OUTER = 8.6F;
   private static final String THROWABLE_TRAJECTORY = "Показывает траекторию бросаемых предметов";
   private static final float ITEM_ICON_SIZE = 9.0F;
   private static final String POTION = "Зелье";
   private static final int TRANSPARENT_COLOR = ColorUtil.rgb(0, 0, 0, 0);
   private static final String TRAJECTORY = "Trajectory";
   private final BooleanGroupSetting itemFilter;
   private static final double TWO_PI = Math.PI * 2;
   private static final String EXPERIENCE_POINTS = "Опыт";
   private static final float TRAJECTORY_LINE_WIDTH = 0.005F;
   private static final String TRIDENT_LABEL = "Трезубец";
   private final List<Float> maxFlightTimes;
   private static final float GLOW_RADIUS_INNER = 8.0F;
   private static final String SNOWBALL_LABEL = "Снежок";
   private static final float GLOW_CORNER_PROGRESS = 1.1F;
   private static final float ENTRY_BOX_SIZE = 19.0F;
   private int lastParticleTick;
   private final BooleanSetting splashZoneParticles;
   private static final String ENDER_PEARL_LABEL = "Эндер Пёрл";
   private List<Trajectory.TrajectoryEntry> trajectories;
   private static final String ITEMS = "Предметы";
   private final BooleanSetting fallTime;
   private static final float ENTRY_BOX_HALF_SIZE = 9.5F;
   private static final String SPLASH_ZONE_PARTICLES = "Партиклы зоны сплеша";
   private static final String CROSSBOW_LABEL = "Арбалет";
   private static final float FLIGHT_TIME_LABEL_OFFSET = 3.0F;
   private static final String FALL_TIME = "Время падения";

   private void simulateShot(GuiGraphicsExtractor var1, String var2, float var3, float var4, float var5) {
      float var6 = var3 - FontManager.animatedFont[14].getStringWidth(var2) * 0.5F;
      int var7 = ColorUtil.rgb(0, 0, 0, (int)(220.0F * var5));
      int var8 = HudBackgroundRenderer.getTextColorWithAlpha(var5);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6 - 0.5F, var4, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6 + 0.5F, var4, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4 - 0.5F, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4 + 0.5F, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4, var8);
   }

   private void drawCircle(Vec3 var1, float var2, Vec3 var3, int var4) {
      Vector3f var5 = new Vector3f((float)var3.x, (float)var3.y, (float)var3.z);
      if (var5.lengthSquared() < 1.0E-6F) {
         var5.set(0.0F, 1.0F, 0.0F);
      }

      var5.normalize();
      Vector3f var6 = Math.abs(var5.y()) < 0.999F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
      Vector3f var7 = new Vector3f(var6).cross(var5).normalize();
      Vector3f var8 = new Vector3f(var5).cross(var7).normalize();
      int var9 = 64;

      for (int var10 = 0; var10 < var9; var10++) {
         double var11 = TAU * var10 / var9;
         double var13 = TWO_PI * (var10 + 1) / var9;
         float var15 = (float)Math.cos(var11);
         float var16 = (float)Math.sin(var11);
         float var17 = (float)Math.cos(var13);
         float var18 = (float)Math.sin(var13);
         Vector3f var19 = new Vector3f(var7).mul(var2 * var15).add(new Vector3f(var8).mul(var2 * var16)).add((float)var1.x, (float)var1.y, (float)var1.z);
         Vector3f var20 = new Vector3f(var7).mul(var2 * var17).add(new Vector3f(var8).mul(var2 * var18)).add((float)var1.x, (float)var1.y, (float)var1.z);
         WorldEspShader.flushShapes(var19.x(), var19.y(), var19.z(), var4, var20.x(), var20.y(), var20.z(), var4, 0.005F);
      }
   }

   private void drawCircle(Trajectory.TrajectoryEntry var1, int var2) {
      if (mc.level != null) {
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         Vec3 var4 = var1.hitPos;
         float var5 = var1.circleRadius;
         DustParticleOptions var6 = new DustParticleOptions(var2 & 16777215, 1.2F);
         int var7 = 14;

         for (int var8 = 0; var8 < var7; var8++) {
            double var9 = var3.nextDouble() * Math.PI * 2.0;
            double var11 = var5 * Math.sqrt(var3.nextDouble());
            double var13 = Math.cos(var9) * var11;
            double var15 = Math.sin(var9) * var11;
            double var17 = var4.x + var13;
            double var19 = var4.y + 0.08 + var3.nextDouble() * 0.12;
            double var21 = var4.z + var15;
            double var23 = (var3.nextDouble() - 0.5) * 0.02;
            double var25 = 0.015 + var3.nextDouble() * 0.04;
            double var27 = (var3.nextDouble() - 0.5) * 0.02;
            mc.level.addParticle(var6, var17, var19, var21, var23, var25, var27);
         }
      }
   }

   private Vec3 drawCircle(float var1, float var2) {
      float var3 = (float)Math.toRadians(var1);
      float var4 = (float)Math.toRadians(var2);
      float var5 = -Mth.sin(var3) * Mth.cos(var4);
      float var6 = -Mth.sin(var4);
      float var7 = Mth.cos(var3) * Mth.cos(var4);
      return new Vec3(var5, var6, var7).normalize();
   }

   private void drawCircle(Trajectory.TrajectoryEntry var1) {
      ProjectileHelper.ProjectilePath var2 = ProjectileHelper.computeTrajectoryForEntity(
         mc.level, mc.player, var1.startPosition, var1.initialVelocity, var1.item
      );
      var1.hit = var2.hasImpact();
      var1.hitPos = var2.impactPosition;
      var1.hitTime = var2.impactTime;
      List<Vec3[]> var3 = var2.segments;
      if (!var3.isEmpty()) {
         int var4 = HudBackgroundRenderer.getAccentColor();
         int var5 = var3.size();
         int var6 = 8;
         int var7 = 255;
         int var8 = ColorUtil.withAlpha(var4, var7);

         for (int var9 = 0; var9 < var5; var9++) {
            Vec3[] var10 = var3.get(var9);
            if (var10 != null && var10.length >= 2 && var10[0] != null && var10[1] != null) {
               float var11_2 = (float)Math.pow((float)var9 / var5, 0.5);
               float var12 = (float)Math.pow((float)(var9 + 1) / var5, 0.5);
               int var13 = Mth.clamp((int)Mth.lerp(var11_2, var6, var7), 0, 255);
               int var14 = Mth.clamp((int)Mth.lerp(var12, var6, var7), 0, 255);
               int var15 = ColorUtil.withAlpha(var4, var13);
               int var16 = ColorUtil.withAlpha(var4, var14);
               var8 = var16;
               Vec3 var17 = var9 == 0 && var1.renderPosition != null ? var1.renderPosition : var10[0];
               Vec3 var18 = var10[1];
               WorldEspShader.flushShapes(var17.x, var17.y, var17.z, var15, var18.x, var18.y, var18.z, var16, 0.005F);
            }
         }

         if (var2.hasImpact()) {
            if (var2.hitEntity != null) {
               this.drawCircle(var2.hitEntity, var1.partialTick, var8);
               if (var1.circleRadius > 0.0F) {
                  Vec3 var9_2 = ProjectionHelper.createEntityBox(var2.hitEntity, var1.partialTick);
                  AABB var10_2 = ProjectionHelper.createEntityBox(var2.hitEntity, var9_2);
                  Vec3 var11 = new Vec3(var9_2.x, var10_2.minY, var9_2.z);
                  this.drawCircle(var11, var1.circleRadius, new Vec3(0.0, 1.0, 0.0), var8);
               }
            } else if (var1.circleRadius > 0.0F) {
               Vec3 var9_2 = var2.impactFaceNormal != null ? var2.impactFaceNormal : new Vec3(0.0, 1.0, 0.0);
               this.drawCircle(var2.impactPosition, var1.circleRadius, var9_2, var8);
            }
         }
      }
   }

   private Vec3 drawCircle(float var1) {
      if (mc.player == null) {
         return this.drawCircle(0.0F, 0.0F);
      }

      Vec3 var2 = mc.player.getUpVector(1.0F);
      Quaternionf var3 = new Quaternionf().setAngleAxis((float)Math.toRadians(var1), var2.x, var2.y, var2.z);
      Vec3 var4 = mc.player.getViewVector(1.0F);
      Vector3f var5 = var4.toVector3f().rotate(var3);
      return new Vec3(var5.x(), var5.y(), var5.z()).normalize();
   }

   private Trajectory.TrajectoryEntry simulateShot(Vec3 var1, float var2, float var3, float var4, Item var5, float var6) {
      float var7 = (float)Math.toRadians(var3);
      float var8 = (float)Math.toRadians(var2);
      float var9 = (float)Math.toRadians(-20.0);
      float var10 = -Mth.sin(var8) * Mth.cos(var7);
      float var11 = -Mth.sin(var7 + var9);
      float var12 = Mth.cos(var8) * Mth.cos(var7);
      Vec3 var13 = new Vec3(var10, var11, var12).normalize();
      Vec3 var14 = var1.add(0.0, -0.1, 0.0);
      Vec3 var15 = mc.player.getDeltaMovement();
      Vec3 var16 = var13.scale(var4).add(var15.x, mc.player.onGround() ? 0.0 : var15.y, var15.z);
      Trajectory.TrajectoryEntry var17 = new Trajectory.TrajectoryEntry(var14, var16, var5, var6);
      var17.renderPosition = this.drawCircle(var1, var2).add(0.0, -0.1, 0.0);
      return var17;
   }

   private void drawCircle(Entity var1, float var2, int var3) {
      Vec3 var4 = ProjectionHelper.createEntityBox(var1, var2);
      AABB var5 = ProjectionHelper.createEntityBox(var1, var4);
      WorldEspShader.flushShapes(var5, var3, false, true);
   }

   private Trajectory.TrajectoryEntry drawCircle(Vec3 var1, float var2, float var3, float var4, Item var5, float var6) {
      Vec3 var7 = this.drawCircle(var2, var3);
      Vec3 var8 = var1.add(var7.scale(0.16));
      Vec3 var9 = mc.player.getDeltaMovement();
      Vec3 var10 = var7.scale(var4).add(var9.x, mc.player.onGround() ? 0.0 : var9.y, var9.z);
      Trajectory.TrajectoryEntry var11 = new Trajectory.TrajectoryEntry(var8, var10, var5, var6);
      var11.renderPosition = this.drawCircle(var1, var2).add(var7.scale(0.16));
      return var11;
   }

   public void onHudRender(HudRenderEvent var1) {
      if (this.fallTime.get() && mc.player != null && mc.level != null) {
         if (!this.trajectories.isEmpty()) {
            for (int var2 = 0; var2 < this.trajectories.size(); var2++) {
               Trajectory.TrajectoryEntry var3 = this.trajectories.get(var2);
               if (var3.hit && var3.hitPos != null) {
                  float var4 = var2 < this.maxFlightTimes.size() ? this.maxFlightTimes.get(var2) : 0.0F;
                  this.drawCircle(var1, var3, var4);
               }
            }
         }
      }
   }

   private static int getPotionColor(ItemStack var0) {
      PotionContents var1 = (PotionContents)var0.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      return var1.getColor() & 16777215;
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (mc.player != null && mc.level != null) {
         ItemStack var2 = mc.player.getMainHandItem();
         if (var2.isEmpty()) {
            this.trajectories = Collections.emptyList();
            this.maxFlightTimes.clear();
         } else {
            float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            List<Trajectory.TrajectoryEntry> var4 = this.drawCircle(var2, var3);
            if (var4.isEmpty()) {
               this.trajectories = Collections.emptyList();
               this.maxFlightTimes.clear();
            } else {
               this.trajectories = var4;

               while (this.maxFlightTimes.size() < var4.size()) {
                  this.maxFlightTimes.add(0.0F);
               }

               while (this.maxFlightTimes.size() > var4.size()) {
                  this.maxFlightTimes.removeLast();
               }

               for (int var5 = 0; var5 < var4.size(); var5++) {
                  this.drawCircle(var4.get(var5));
                  Trajectory.TrajectoryEntry var6_2 = var4.get(var5);
                  if (var6_2.hit) {
                     this.maxFlightTimes.set(var5, Math.max(this.maxFlightTimes.get(var5), var6_2.hitTime));
                  }
               }

               WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
               if (this.splashZoneParticles.get()
                  && Boolean.TRUE.equals(this.itemFilter.enabledFor(POTION))
                  && mc.player.tickCount % 5 == 0
                  && this.lastParticleTick != mc.player.tickCount) {
                  this.lastParticleTick = mc.player.tickCount;
                  Item var5_2 = var2.getItem();
                  if (var5_2 == Items.SPLASH_POTION || var5_2 == Items.LINGERING_POTION) {
                     int var6 = getPotionColor(var2);

                     for (Trajectory.TrajectoryEntry var8 : var4) {
                        if (var8.hit && var8.circleRadius > 0.0F && var8.hitPos != null) {
                           this.drawCircle(var8, var6);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public Trajectory() {
      super(TRAJECTORY, THROWABLE_TRAJECTORY, Category.Visuals);
      this.itemFilter = new BooleanGroupSetting(
         ITEMS,
         new BooleanSetting("Лук", true),
         new BooleanSetting(CROSSBOW_LABEL, true),
         new BooleanSetting(ENDER_PEARL_LABEL, true),
         new BooleanSetting(SNOWBALL_LABEL, true),
         new BooleanSetting("Яйцо", true),
         new BooleanSetting(POTION, true),
         new BooleanSetting(EXPERIENCE_POINTS, true),
         new BooleanSetting(TRIDENT_LABEL, true)
      );
      this.fallTime = new BooleanSetting(FALL_TIME, false);
      this.splashZoneParticles = new BooleanSetting(SPLASH_ZONE_PARTICLES, false, () -> Boolean.TRUE.equals(this.itemFilter.enabledFor(POTION)));
      this.trajectories = new ArrayList<>();
      this.maxFlightTimes = new ArrayList<>();
      this.lastParticleTick = -1;
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      this.addSettings(this.itemFilter, this.fallTime, this.splashZoneParticles);
   }

   private List<Trajectory.TrajectoryEntry> drawCircle(ItemStack var1, float var2) {
      Item var3 = var1.getItem();
      List<Trajectory.TrajectoryEntry> var4 = new ArrayList<>();
      Vec3 var5 = ProjectionHelper.createEntityBox(mc.player, var2);
      double var6 = mc.player.getEyeY() - mc.player.getY();
      Vec3 var8 = var5.add(0.0, var6, 0.0);
      float var9 = mc.player.getYRot();
      float var10 = mc.player.getXRot();
      if (var3 == Items.BOW && this.itemFilter.enabledFor("Лук")) {
         if (mc.player.isUsingItem() && mc.player.getUseItem() == var1) {
            int var11_2 = mc.player.getTicksUsingItem();
            float var12 = BowItem.getPowerForTime(var11_2);
            if (var12 < 0.1F) {
               var12 = 0.1F;
            }

            float var13 = 3.0F;
            float var14_2 = var13 * var12;
            var4.add(this.drawCircle(var8, var9, var10, var14_2, Items.ARROW, var2));
            return var4;
         } else {
            return var4;
         }
      } else if (var3 == Items.CROSSBOW && this.itemFilter.enabledFor(CROSSBOW_LABEL)) {
         if (!CrossbowItem.isCharged(var1)) {
            return var4;
         }

         float var11_3 = 3.15F;
         boolean var12_2 = false;
         ItemEnchantments var13_2 = var1.getEnchantments();

         for (Entry<Holder<Enchantment>> var15 : var13_2.entrySet()) {
            if (((Holder)var15.getKey()).is(Enchantments.MULTISHOT) && var15.getIntValue() > 0) {
               var12_2 = true;
               break;
            }
         }

         Vec3 var14 = this.drawCircle(var8, var9);
         if (var12_2) {
            float var15_2 = 10.0F;
            Vec3 var16 = this.drawCircle(0.0F);
            Vec3 var17 = var8.add(var16.scale(0.16));
            Vec3 var18_2 = var16.scale(var11_3);
            Trajectory.TrajectoryEntry var19 = new Trajectory.TrajectoryEntry(var17, var18_2, Items.ARROW, var2);
            var19.renderPosition = var14.add(var16.scale(0.16));
            var4.add(var19);
            Vec3 var20 = this.drawCircle(-var15_2);
            Vec3 var21 = this.drawCircle(var15_2);
            Vec3 var22 = var8.add(var20.scale(0.16));
            Vec3 var23 = var8.add(var21.scale(0.16));
            Vec3 var24 = var20.scale(var11_3);
            Vec3 var25 = var21.scale(var11_3);
            Trajectory.TrajectoryEntry var26 = new Trajectory.TrajectoryEntry(var22, var24, Items.ARROW, var2);
            Trajectory.TrajectoryEntry var27 = new Trajectory.TrajectoryEntry(var23, var25, Items.ARROW, var2);
            var26.renderPosition = var14.add(var20.scale(0.16));
            var27.renderPosition = var14.add(var21.scale(0.16));
            var4.add(var26);
            var4.add(var27);
            return var4;
         } else {
            Vec3 var15_3 = this.drawCircle(0.0F);
            Vec3 var16 = var8.add(var15_3.scale(0.16));
            Vec3 var17 = var15_3.scale(var11_3);
            Trajectory.TrajectoryEntry var18 = new Trajectory.TrajectoryEntry(var16, var17, Items.ARROW, var2);
            var18.renderPosition = var14.add(var15_3.scale(0.16));
            var4.add(var18);
            return var4;
         }
      } else if (var3 == Items.ENDER_PEARL && this.itemFilter.enabledFor(ENDER_PEARL_LABEL)) {
         var4.add(this.drawCircle(var8, var9, var10, 1.5F, Items.ENDER_PEARL, var2));
         return var4;
      } else if (var3 == Items.SNOWBALL && this.itemFilter.enabledFor(SNOWBALL_LABEL)) {
         var4.add(this.drawCircle(var8, var9, var10, 1.5F, Items.SNOWBALL, var2));
         return var4;
      } else if (var3 == Items.EGG && this.itemFilter.enabledFor("Яйцо")) {
         var4.add(this.drawCircle(var8, var9, var10, 1.5F, Items.EGG, var2));
         return var4;
      } else if (var3 == Items.TRIDENT && this.itemFilter.enabledFor(TRIDENT_LABEL)) {
         var4.add(this.drawCircle(var8, var9, var10, 2.5F, Items.TRIDENT, var2));
         return var4;
      } else if (var3 == Items.EXPERIENCE_BOTTLE && this.itemFilter.enabledFor(EXPERIENCE_POINTS)) {
         var4.add(this.simulateShot(var8, var9, var10, 0.7F, Items.EXPERIENCE_BOTTLE, var2));
         return var4;
      } else if (var3 == Items.LINGERING_POTION && this.itemFilter.enabledFor(POTION)) {
         Trajectory.TrajectoryEntry var11 = this.simulateShot(var8, var9, var10, 0.5F, Items.LINGERING_POTION, var2);
         var11.circleRadius = 3.0F;
         var4.add(var11);
         return var4;
      } else if (var3 == Items.SPLASH_POTION && this.itemFilter.enabledFor(POTION)) {
         Trajectory.TrajectoryEntry var11 = this.simulateShot(var8, var9, var10, 0.5F, Items.SPLASH_POTION, var2);
         var11.circleRadius = 4.0F;
         var4.add(var11);
         return var4;
      } else {
         return var4;
      }
   }

   private int getItemColor(Item var1) {
      if (var1 == Items.ENDER_PEARL) {
         return ColorUtil.rgb(140, 255, 200, 210);
      } else if (var1 == Items.TRIDENT) {
         return ColorUtil.rgb(90, 180, 255, 210);
      } else {
         return var1 == Items.ARROW ? ColorUtil.rgb(255, 220, 120, 210) : ColorUtil.rgb(190, 150, 255, 210);
      }
   }

   private void drawCircle(HudRenderEvent var1, Trajectory.TrajectoryEntry var2, float var3) {
      Vector2f var4 = ProjectionHelper.createEntityBox(var2.hitPos);
      if (var4 != null) {
         float var5 = 1.0F;
         float var6 = var4.x;
         float var7 = var4.y;
         float var8 = var3 > 0.0F ? Mth.clamp(var2.hitTime / var3, 0.0F, 1.0F) : 1.0F;
         float var9 = var6 - 9.5F;
         float var10 = var7 - 9.5F;
         RoundedRectShader.drawBlurRectUniformDefault(var9, var10, 19.0F, 19.0F, 9.5F, ColorUtil.rgb(0, 0, 0, (int)(150.0F * var5)));
         int var11 = ColorUtil.rgb(175, 175, 180, (int)(170.0F * var5));
         RoundedRectShader.drawGlowRectCorners(var9, var10, 19.0F, 19.0F, 9.5F, 1.1F, var11, var5);
         RoundedRectShader.drawGlowRectCorners(
            var9, var10, 19.0F, 8.0F, 8.6F, var8, TRANSPARENT_COLOR, HudBackgroundRenderer.getAccentColorWithAlpha(var5), var5
         );
         ItemStack var12 = new ItemStack(var2.item);
         if (!var12.isEmpty()) {
            boolean var13 = RenderTaskQueue.isPassActive();
            if (var13) {
               RenderTaskQueue.commitTasks();
            }

            float var14 = var6 - 4.5F;
            float var15 = var7 - 4.5F;
            RoundedRectShader.drawGlowRectCorners(var1.getGraphics(), var12, var14, var15, 9.0F, var5);
            if (var13) {
               RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
            }
         }

         this.simulateShot(var1.getGraphics(), String.format("%.1f", var2.hitTime), var6, var7 + 9.5F + 3.0F, var5);
      }
   }

   private Vec3 drawCircle(Vec3 var1, float var2) {
      float var3 = (float)Math.toRadians(var2);
      double var4 = mc.player.getMainArm() == HumanoidArm.RIGHT ? -0.3 : 0.3;
      double var6 = var1.x + var4 * Mth.cos(var3);
      double var8 = var1.z + var4 * Mth.sin(var3);
      double var10 = var1.y - 0.1;
      return new Vec3(var6, var10, var8);
   }

   private static class TrajectoryEntry {
      float hitTime;
      final float partialTick;
      Vec3 hitPos;
      final Item item;
      final Vec3 initialVelocity;
      boolean hit;
      float circleRadius;
      final Vec3 startPosition;
      Vec3 renderPosition;

      TrajectoryEntry(Vec3 var1, Vec3 var2, Item var3, float var4) {
         this.startPosition = var1;
         this.initialVelocity = var2;
         this.item = var3;
         this.partialTick = var4;
         this.renderPosition = null;
         this.circleRadius = 0.0F;
         this.hit = false;
         this.hitPos = null;
         this.hitTime = 0.0F;
      }
   }
}
