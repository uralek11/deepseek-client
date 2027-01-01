package sg.ec;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

public class Prediction extends Module {
   private static final String TRIDENT_LABEL = "Трезубец";
   private static final String ITEMS = "Предметы";
   private static final String ARROW_LABEL = "Стрела";
   private final BooleanGroupSetting projectileFilters;
   private static final String ENDER_PEARL_LABEL = "Эндер Пёрл";
   private static final String PROJECTILE_TRAJECTORY_TIMER = "Показывает траекторию снарядов и время до приземления";
   private static final String PREDICTION = "Prediction";
   private final Map<UUID, ProjectileHelper.ProjectilePath> projectilePaths;
   private final Map<UUID, Prediction.ProjectileMarker> projectileMarkers = new HashMap<>();
   private static final String PROJECTILES = "Снаряды";
   private static final int ringBackgroundColor = ColorUtil.rgb(0, 0, 0, 0);
   private long lastGameTime;

   private int getItemColor(Item var1) {
      if (var1 == Items.ENDER_PEARL) {
         return ColorUtil.rgb(140, 255, 200, 210);
      } else if (var1 == Items.TRIDENT) {
         return ColorUtil.rgb(90, 180, 255, 210);
      } else {
         return var1 == Items.ARROW ? ColorUtil.rgb(255, 220, 120, 210) : ColorUtil.rgb(190, 150, 255, 210);
      }
   }

   private void getItemColor(HudRenderEvent var1, Prediction.ProjectileMarker var2) {
      if (var2.impactPos != null) {
         Vector2f var3 = ProjectionHelper.createEntityBox(var2.impactPos);
         if (var3 != null) {
            float var4 = var3.x;
            float var5 = var3.y;
            float var6 = var2.alpha;
            float var7 = var2.maxImpactTime > 0.0F ? Mth.clamp(var2.impactTime / var2.maxImpactTime, 0.0F, 1.0F) : 0.0F;
            float var8 = var4 - 9.5F;
            float var9 = var5 - 9.5F;
            RoundedRectShader.drawBlurRectUniformDefault(var8, var9, 19.0F, 19.0F, 9.5F, ColorUtil.rgb(0, 0, 0, (int)(150.0F * var6)));
            int var10 = ColorUtil.rgb(175, 175, 180, (int)(170.0F * var6));
            RoundedRectShader.drawGlowRectCorners(var8, var9, 19.0F, 19.0F, 9.5F, 1.1F, var10, var6);
            RoundedRectShader.drawGlowRectCorners(
               var8, var9, 19.0F, 8.0F, 8.6F, var7, ringBackgroundColor, HudBackgroundRenderer.getAccentColorWithAlpha(var6), var6
            );
            if (!var2.itemStack.isEmpty()) {
               boolean var11 = RenderTaskQueue.isPassActive();
               if (var11) {
                  RenderTaskQueue.commitTasks();
               }

               float var12 = var4 - 4.5F;
               float var13 = var5 - 4.5F;
               RoundedRectShader.drawGlowRectCorners(var1.getGraphics(), var2.itemStack, var12, var13, 9.0F, var6);
               if (var11) {
                  RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
               }
            }

            this.getItemColor(var1.getGraphics(), String.format("%.1f", var2.impactTime), var4, var5 + 9.5F + 3.0F, var6);
         }
      }
   }

   private boolean shouldTrack(Entity var1) {
      boolean var2 = var1 instanceof ThrownEnderpearl && this.projectileFilters.enabledFor(ENDER_PEARL_LABEL)
         || var1 instanceof AbstractArrow && this.projectileFilters.enabledFor(ARROW_LABEL)
         || var1 instanceof ThrownTrident && this.projectileFilters.enabledFor(TRIDENT_LABEL)
         || var1 instanceof ItemEntity && this.projectileFilters.enabledFor(ITEMS);
      if (!var2) {
         return false;
      } else if (var1 instanceof ItemEntity var3 && var3.isNoGravity()) {
         return false;
      } else if (var1.isInWater()) {
         return false;
      } else {
         return var1.onGround() ? false : var1.getDeltaMovement().lengthSqr() > 1.0E-6;
      }
   }

   public void renderWorldTrajectories(WorldRenderEvent var1) {
      if (this.isInGame()) {
         for (Entity var3 : mc.level.entitiesForRendering()) {
            if (this.shouldTrack(var3)) {
               ItemStack var4 = this.getEntityStack(var3);
               this.getItemColor(this.getItemColor(var3, var4.getItem()), var4.getItem());
            }
         }

         WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      }
   }

   private ItemStack getEntityStack(Entity var1) {
      if (var1 instanceof ItemEntity var2) {
         ItemStack var3 = var2.getItem();
         if (!var3.isEmpty()) {
            return var3;
         }
      }

      if (var1 instanceof ThrowableItemProjectile var2_2) {
         ItemStack var3 = var2_2.getItem();
         if (!var3.isEmpty()) {
            return var3;
         }
      }

      if (var1 instanceof ThrownEnderpearl) {
         return new ItemStack(Items.ENDER_PEARL);
      } else {
         return var1 instanceof ThrownTrident ? new ItemStack(Items.TRIDENT) : new ItemStack(Items.ARROW);
      }
   }

   public Prediction() {
      super(PREDICTION, PROJECTILE_TRAJECTORY_TIMER, Category.Visuals);
      this.projectilePaths = new HashMap<>();
      this.lastGameTime = -1L;
      this.projectileFilters = new BooleanGroupSetting(
         PROJECTILES,
         new BooleanSetting(ENDER_PEARL_LABEL, true),
         new BooleanSetting(ARROW_LABEL, true),
         new BooleanSetting(TRIDENT_LABEL, true),
         new BooleanSetting(ITEMS, true)
      );
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderWorldTrajectories);
      this.addSettings(this.projectileFilters);
   }

   public void onHudRender(HudRenderEvent var1) {
      if (this.isInGame()) {
         float var2 = (float)HoverUtil.getFrameTime();
         Set<UUID> var3 = new HashSet<>();

         for (Entity var5_3 : mc.level.entitiesForRendering()) {
            if (this.shouldTrack(var5_3)) {
               ItemStack var6 = this.getEntityStack(var5_3);
               ProjectileHelper.ProjectilePath var7 = this.getItemColor(var5_3, var6.getItem());
               if (var7.hasImpact() && !(var7.impactTime < 0.1F) && ProjectionHelper.createEntityBox(var7.impactPosition) != null) {
                  UUID var8 = var5_3.getUUID();
                  var3.add(var8);
                  Prediction.ProjectileMarker var9 = this.projectileMarkers.computeIfAbsent(var8, var0 -> new Prediction.ProjectileMarker());
                  var9.impactPos = var7.impactPosition;
                  var9.impactTime = var7.impactTime;
                  var9.maxImpactTime = Math.max(var9.maxImpactTime, var7.impactTime);
                  var9.itemStack = var6;
                  var9.alpha = Mth.clamp(var9.alpha + var2 / 0.2F, 0.0F, 1.0F);
               }
            }
         }

         for (UUID var5 : this.projectileMarkers.keySet()) {
            if (!var3.contains(var5)) {
               this.projectileMarkers.get(var5).alpha = Mth.clamp(this.projectileMarkers.get(var5).alpha - var2 / 0.18F, 0.0F, 1.0F);
            }
         }

         this.projectileMarkers.entrySet().removeIf(var1x -> ((Prediction.ProjectileMarker)var1x.getValue()).alpha <= 0.001F && !var3.contains(var1x.getKey()));

         for (Prediction.ProjectileMarker var5_2 : this.projectileMarkers.values()) {
            if (var5_2.alpha > 0.001F) {
               this.getItemColor(var1, var5_2);
            }
         }
      }
   }

   private void getItemColor(ProjectileHelper.ProjectilePath var1, Item var2) {
      if (!var1.segments.isEmpty()) {
         int var3 = this.getItemColor(var2);
         int var4 = var1.segments.size();
         int var5 = 8;
         int var6 = 255;

         for (int var7 = 0; var7 < var4; var7++) {
            Vec3[] var8 = var1.segments.get(var7);
            if (var8 != null && var8.length >= 2 && var8[0] != null && var8[1] != null) {
               float var9 = var4 <= 1 ? 1.0F : (float)var7 / var4;
               float var10 = var4 <= 1 ? 1.0F : (float)(var7 + 1) / var4;
               var9 = (float)Math.pow(var9, 0.5);
               var10 = (float)Math.pow(var10, 0.5);
               int var11 = Mth.clamp((int)Mth.lerp(var9, var5, var6), 0, 255);
               int var12 = Mth.clamp((int)Mth.lerp(var10, var5, var6), 0, 255);
               int var13 = ColorUtil.withAlpha(var3, var11);
               int var14 = ColorUtil.withAlpha(var3, var12);
               Vec3 var15 = var8[0];
               Vec3 var16 = var8[1];
               WorldEspShader.flushShapes(var15.x, var15.y, var15.z, var13, var16.x, var16.y, var16.z, var14, 0.005F);
            }
         }
      }
   }

   private boolean isInGame() {
      return mc.level != null && mc.player != null;
   }

   @Override
   public void onDisable() {
      this.projectileMarkers.clear();
      this.projectilePaths.clear();
      this.lastGameTime = -1L;
      super.onDisable();
   }

   private ProjectileHelper.ProjectilePath getItemColor(Entity var1, Item var2) {
      long var3 = mc.level.getGameTime();
      if (this.lastGameTime != var3) {
         this.projectilePaths.clear();
         this.lastGameTime = var3;
      }

      UUID var5 = var1.getUUID();
      ProjectileHelper.ProjectilePath var6 = this.projectilePaths.get(var5);
      if (var6 != null) {
         return var6;
      }

      ProjectileHelper.ProjectilePath var7 = ProjectileHelper.computeTrajectoryForEntity(mc.level, mc.player, var1.position(), var1.getDeltaMovement(), var2);
      this.projectilePaths.put(var5, var7);
      return var7;
   }

   private void getItemColor(GuiGraphicsExtractor var1, String var2, float var3, float var4, float var5) {
      float var6 = var3 - FontManager.animatedFont[14].getStringWidth(var2) * 0.5F;
      int var7 = ColorUtil.rgb(0, 0, 0, (int)(220.0F * var5));
      int var8 = HudBackgroundRenderer.getTextColorWithAlpha(var5);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6 - 0.5F, var4, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6 + 0.5F, var4, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4 - 0.5F, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4 + 0.5F, var7);
      FontManager.animatedFont[14].drawComponent(var1, var2, var6, var4, var8);
   }

   private static final class ProjectileMarker {
      Vec3 impactPos;
      float alpha;
      ItemStack itemStack = ItemStack.EMPTY;
      float maxImpactTime;
      float impactTime;
   }
}
