package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class Trails extends Module {
   private static final String OF_INVISIBLE = "Невидимых";
   private final NumberSetting length;
   private static final String OF_PLAYERS = "Игроков";
   private static final String SELF = "Себя";
   private final Map<Integer, List<Trails.TrailPoint>> trailPoints;
   private static final String FRIENDS = "Друзей";
   private static final String TRAILS = "Trails";
   private static final String ENTITY_TRAIL = "Рисует шлейф по последним позициям существ";
   private final BooleanGroupSetting targetFilter;
   private static final String DISPLAY = "Отображать";
   private static final String LENGTH = "Длина";

   public void onWorldLoad(WorldLoadEvent var1) {
      this.trailPoints.clear();
   }

   private boolean shouldTrack(Entity var1) {
      if (!var1.isAlive() || !ProjectionHelper.isEntityVisible(var1)) {
         return false;
      } else if (var1.isInvisible() && !this.targetFilter.enabledFor(OF_INVISIBLE)) {
         return false;
      } else if (!(var1 instanceof Player)) {
         return false;
      } else {
         return var1 == mc.player
            ? EntityTargetHelper.isAnimalTarget(var1, this.targetFilter)
            : EntityTargetHelper.isPlayerTarget(var1, this.targetFilter, false);
      }
   }

   public Trails() {
      super(TRAILS, ENTITY_TRAIL, Category.Visuals);
      this.targetFilter = new BooleanGroupSetting(
         DISPLAY,
         new BooleanSetting(OF_PLAYERS, false),
         new BooleanSetting(FRIENDS, true),
         new BooleanSetting(SELF, true),
         new BooleanSetting(OF_INVISIBLE, false)
      );
      this.length = new NumberSetting(LENGTH, 2.5F, 2.0F, 4.0F, 0.5F);
      this.trailPoints = new HashMap<>();
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.targetFilter, this.length);
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (mc.level != null && mc.player != null) {
         float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         float var3 = this.length.get() * 100.0F;

         for (Entity var5 : mc.level.entitiesForRendering()) {
            if (this.shouldTrack(var5) && var5 instanceof LivingEntity var6) {
               double var7 = Mth.lerp(var2, var6.xo, var6.getX());
               double var9 = Mth.lerp(var2, var6.yo, var6.getY()) + 0.05 - (var6.isFallFlying() ? 0.15 : 0.0);
               double var11 = Mth.lerp(var2, var6.zo, var6.getZ());
               boolean var13 = var6 == mc.player && mc.options.getCameraType().isFirstPerson();
               if (!var13) {
                  List<Trails.TrailPoint> var14_2 = this.trailPoints.computeIfAbsent(var6.getId(), var0 -> new ArrayList<>());
                  var14_2.add(new Trails.TrailPoint(var7, var9, var11));
               }

               float var14 = var6.getBbHeight() * (var6.isCrouching() ? 0.8F : 1.0F);
               float var15 = var14 * 0.01F;
               List<Trails.TrailPoint> var16 = this.trailPoints.get(var6.getId());
               if (var16 != null) {
                  Trails.TrailPoint var17 = null;
                  boolean var18 = true;
                  int var19 = 0;
                  Iterator<Trails.TrailPoint> var20 = var16.iterator();

                  while (var20.hasNext()) {
                     Trails.TrailPoint var21 = var20.next();
                     if ((float)(System.currentTimeMillis() - var21.createdMillis) > var3) {
                        var20.remove();
                     } else {
                        var21.alpha = Math.clamp((float)(System.currentTimeMillis() - var21.createdMillis) / var3, 0.0F, 1.0F) * 255.0F;
                        int var22 = ColorUtil.withAlpha(HudBackgroundRenderer.getAccentColor(), (int)(255 * (255 - Math.round(var21.alpha)) / 220.0F));
                        if (var18) {
                           WorldEspShader.flushShapes(
                              var21.x,
                              var21.y,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y,
                              var21.z,
                              var22
                           );
                        } else {
                           WorldEspShader.flushShapes(
                              var17.x,
                              var17.y,
                              var17.z,
                              var19,
                              var17.x,
                              var17.y + var14,
                              var17.z,
                              var19,
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y,
                              var21.z,
                              var22
                           );
                        }

                        if (var18) {
                           WorldEspShader.flushShapes(
                              var21.x,
                              var21.y,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y,
                              var21.z,
                              var22
                           );
                        } else {
                           WorldEspShader.flushShapes(
                              var17.x,
                              var17.y,
                              var17.z,
                              var19,
                              var17.x,
                              var17.y + var15,
                              var17.z,
                              var19,
                              var21.x,
                              var21.y + var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y,
                              var21.z,
                              var22
                           );
                        }

                        if (var18) {
                           WorldEspShader.flushShapes(
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14 - var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14 - var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22
                           );
                        } else {
                           WorldEspShader.flushShapes(
                              var17.x,
                              var17.y + var14,
                              var17.z,
                              var19,
                              var17.x,
                              var17.y + var14 - var15,
                              var17.z,
                              var19,
                              var21.x,
                              var21.y + var14 - var15,
                              var21.z,
                              var22,
                              var21.x,
                              var21.y + var14,
                              var21.z,
                              var22
                           );
                        }

                        var18 = false;
                        var17 = var21;
                        var19 = var22;
                     }
                  }

                  if (var16.isEmpty()) {
                     this.trailPoints.remove(var6.getId());
                  }
               }
            }
         }

         WorldEspShader.flushShapes(var1.getModelViewMatrix(), var1.getProjectionMatrix(), false, true);
      }
   }

   @Override
   public void onDisable() {
      this.trailPoints.clear();
      super.onDisable();
   }

   public static final class TrailPoint {
      float alpha;
      final double z;
      final long createdMillis;
      final double y;
      final double x;

      public TrailPoint(double var1, double var3, double var5) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
         this.createdMillis = System.currentTimeMillis();
      }
   }
}
