package sg.ec;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public class KillEffect extends Module {
   private static final String SMOKE = "Дым";
   private static final double MAX_DISTANCE_SQR = Double.MAX_VALUE;
   private static final float JITTER_MAX = 0.22F;
   private final Map<Integer, Long> killTimestamps;
   private final Set<Integer> spawnedIds;
   private static final String ANIMALS = "Животные";
   private final NumberSetting smokeHeight;
   private final Set<Integer> pendingIds;
   private static final String DISPERSION = "Рассеивание";
   private static final String TEXTURES_PARTICLES_BLOOM_PNG = "textures/particles/bloom.png";
   private static final String SIZE = "Размер";
   private static final String SMOKE_HEIGHT = "Высота дыма";
   private final ModeSetting mode;
   private static final String LIFETIME_SECONDS = "Время жизни (сек)";
   private final NumberSetting modelColor;
   private static final String MOBS = "Мобы";
   private static final String PLAYERS = "Игроки";
   private final Int2ObjectMap<Vec3> int2ObjectMap;
   private final NumberSetting size2;
   private static final String SMOKE_COLOR = "Цвет дыма";
   private static final String MODE = "Режим";
   private final IntSetting smokeColor;
   private final Int2ObjectMap<EntityRenderState> renderStates;
   private final Int2ObjectMap<Vec3> positions;
   private static final String ONLY_OWN_KILLS = "Только свои убийства";
   private static final String KILL_EFFECT = "Позволяет увидеть визуальный эффект после убийства сущности";
   private final ArrayList<KillEffect.SmokePuff> smokeParticles;
   private static final String KILL_EFFECT_NAME = "Kill Effect";
   private final Int2ObjectMap<List<Vec3>> modelParticles;
   private static final float TWO_PI = (float) (Math.PI * 2);
   private final List<KillEffect.GlowParticle> glowEffects;
   private final NumberSetting dispersion;
   private static final String MODEL_COLOR = "Цвет модельки";
   private static final String ASCENT = "Подъём";
   private static final float JITTER_MIN = -0.22F;
   private final NumberSetting lifetimeSeconds;
   private static final float MIN_SIZE_SCALE = 0.75F;
   private final NumberSetting ascent;
   private static final String TARGETS = "Цели";
   private final BooleanSetting onlyOwnKills;
   private static final Identifier BLOOM_TEXTURE = Identifier.fromNamespaceAndPath(KillEffect.DEEPSEEK, TEXTURES_PARTICLES_BLOOM_PNG);
   private static final String DEEPSEEK = "deepseek";
   private final BooleanGroupSetting targets;

   private static boolean isDead(LivingEntity var0) {
      return var0.isDeadOrDying() || var0.getHealth() <= 0.0F || var0.deathTime > 0;
   }

   private static double getMinY(List<Vec3> var0) {
      double var1 = Double.POSITIVE_INFINITY;

      for (Vec3 var4 : var0) {
         if (var4.y < var1) {
            var1 = var4.y;
         }
      }

      return var1;
   }

   private void getMinY(int var1, LivingEntity var2, LivingEntityRenderEvent var3) {
      if (!this.mode.isMode("Старый")) {
         this.spawnGlowEffect(var1, var2);
      } else {
         List<Vec3> var4 = (List<Vec3>)this.modelParticles.get(var1);
         Vec3 var5 = (Vec3)this.int2ObjectMap.get(var1);
         if ((var4 == null || var4.isEmpty()) && var3 != null) {
            var4 = this.sampleModelParticles(var3);
            var5 = new Vec3(var3.getRenderState().x, var3.getRenderState().y, var3.getRenderState().z);
            if (!var4.isEmpty()) {
               this.modelParticles.put(var1, var4);
               this.int2ObjectMap.put(var1, var5);
            }
         }

         if (var4 != null && !var4.isEmpty() && var5 != null) {
            this.getMinY(var1, var4, var5);
         } else {
            this.pendingIds.add(var1);
         }
      }
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         long var2 = System.currentTimeMillis();
         this.killTimestamps.entrySet().removeIf(var2x -> var2 - (Long)var2x.getValue() > 8000L);
         Set<Integer> var4 = new HashSet<>();

         for (Player var6_2 : mc.level.players()) {
            if (var6_2 != mc.player) {
               var4.add(var6_2.getId());
            }
         }

         for (Entity var6 : mc.level.entitiesForRendering()) {
            if (var6 instanceof LivingEntity var7 && var7 != mc.player) {
               var4.add(var7.getId());
            }
         }

         this.pendingIds.removeIf(var2x -> !var4.contains(var2x) && !this.killTimestamps.containsKey(var2x));
         this.spawnedIds.removeIf(var2x -> !var4.contains(var2x) && !this.killTimestamps.containsKey(var2x));
         this.modelParticles.keySet().removeIf(var2x -> !var4.contains(var2x) && !this.pendingIds.contains(var2x) && !this.killTimestamps.containsKey(var2x));
         this.int2ObjectMap.keySet().removeIf(var1x -> !this.modelParticles.containsKey(var1x));
         this.renderStates.keySet().removeIf(var2x -> !var4.contains(var2x) && !this.killTimestamps.containsKey(var2x));
         this.positions.keySet().removeIf(var1x -> !this.renderStates.containsKey(var1x));
         this.killTimestamps
            .keySet()
            .removeIf(
               var2x -> !var4.contains(var2x)
                  && !this.modelParticles.containsKey(var2x)
                  && !this.renderStates.containsKey(var2x)
                  && !this.pendingIds.contains(var2x)
                  && !this.spawnedIds.contains(var2x)
            );
      }
   }

   private void clearAll() {
      this.smokeParticles.clear();
      this.modelParticles.clear();
      this.int2ObjectMap.clear();
      this.renderStates.clear();
      this.positions.clear();
      this.killTimestamps.clear();
      this.spawnedIds.clear();
      this.pendingIds.clear();
      this.glowEffects.clear();
   }

   private void onEntityRender(LivingEntityRenderEvent var1) {
      if (mc.level != null && mc.player != null) {
         LivingEntityRenderState var2 = var1.getRenderState();
         int var3 = this.getMinY(var2);
         if (var3 >= 0) {
            if (mc.level.getEntity(var3) instanceof LivingEntity var5 && var5 != mc.player && this.isTargetEntity(var5)) {
               if (!isDead(var5)) {
                  this.getMinY(var3, var1);
                  this.getMinY(var3, var5);
                  this.spawnedIds.remove(var3);
                  this.pendingIds.remove(var3);
               } else {
                  if (this.pendingIds.contains(var3)) {
                     this.getMinY(var3, var5, var1);
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.clearAll();
      super.onDisable();
   }

   private void onWorldRender(WorldRenderEvent var1) {
      this.renderSmoke(var1);
      this.renderGlowEffects(var1);
   }

   public KillEffect() {
      super(KILL_EFFECT_NAME, KILL_EFFECT, Category.Visuals);
      this.mode = new ModeSetting(MODE, SMOKE, SMOKE, "Старый");
      this.targets = new BooleanGroupSetting(
         TARGETS, new BooleanSetting(PLAYERS, true), new BooleanSetting(MOBS, true), new BooleanSetting(ANIMALS, true)
      );
      this.onlyOwnKills = new BooleanSetting(ONLY_OWN_KILLS, false);
      this.size2 = new NumberSetting(SIZE, 0.14F, 0.06F, 0.35F, 0.01F);
      this.lifetimeSeconds = new NumberSetting(LIFETIME_SECONDS, 1.35F, 0.6F, 4.0F, 0.05F);
      this.ascent = new NumberSetting(ASCENT, 1.0F, 0.4F, 2.0F, 0.1F);
      this.smokeColor = new IntSetting(SMOKE_COLOR, true, ColorUtil.rgb(42, 38, 48, 205));
      this.smokeHeight = new NumberSetting(SMOKE_HEIGHT, 1.35F, 0.0F, 3.0F, 0.05F);
      this.dispersion = new NumberSetting(DISPERSION, 1.0F, 0.2F, 2.0F, 0.05F);
      this.modelColor = new NumberSetting(MODEL_COLOR, 0.85F, 0.0F, 1.0F, 0.05F);
      this.smokeParticles = new ArrayList<>();
      this.modelParticles = new Int2ObjectOpenHashMap();
      this.int2ObjectMap = new Int2ObjectOpenHashMap();
      this.renderStates = new Int2ObjectOpenHashMap();
      this.positions = new Int2ObjectOpenHashMap();
      this.killTimestamps = new HashMap<>();
      this.spawnedIds = new HashSet<>();
      this.pendingIds = new HashSet<>();
      this.glowEffects = new ArrayList<>();
      EventBus.subscribe(this, WorldLoadEvent.class, this::renderSmoke);
      EventBus.subscribe(this, LivingEntityRenderEvent.class, this::onEntityRender);
      EventBus.subscribe(this, EntityDeathEvent.class, this::getMinY);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.size2.visibleWhen(() -> this.mode.isMode("Старый"));
      this.ascent.visibleWhen(() -> this.mode.isMode("Старый"));
      this.smokeColor.visibleWhen(() -> this.mode.isMode(SMOKE));
      this.smokeHeight.visibleWhen(() -> this.mode.isMode(SMOKE));
      this.dispersion.visibleWhen(() -> this.mode.isMode(SMOKE));
      this.modelColor.visibleWhen(() -> this.mode.isMode(SMOKE));
      this.addSettings(
         this.mode,
         this.targets,
         this.onlyOwnKills,
         this.size2,
         this.lifetimeSeconds,
         this.ascent,
         this.smokeColor,
         this.smokeHeight,
         this.dispersion,
         this.modelColor
      );
   }

   private EntityRenderState createRenderState(LivingEntity var1) {
      EntityRenderer var2 = mc.getEntityRenderDispatcher().getRenderer(var1);
      if (var2 == null) {
         return null;
      }

      EntityRenderState var3 = var2.createRenderState();
      var2.extractRenderState(var1, var3, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
      return var3;
   }

   private static List<Vec3> normalizeToGround(List<Vec3> var0) {
      if (var0.isEmpty()) {
         return var0;
      }

      double var1 = getMinY(var0);
      if (Double.isFinite(var1) && !(Math.abs(var1) < 1.0E-4)) {
         List<Vec3> var3 = new ArrayList<>(var0.size());

         for (Vec3 var5 : var0) {
            var3.add(new Vec3(var5.x, var5.y - var1, var5.z));
         }

         return var3;
      } else {
         return var0;
      }
   }

   private void getMinY(int var1, LivingEntityRenderEvent var2) {
      List<Vec3> var3 = this.sampleModelParticles(var2);
      if (!var3.isEmpty()) {
         this.modelParticles.put(var1, var3);
         this.int2ObjectMap.put(var1, new Vec3(var2.getRenderState().x, var2.getRenderState().y, var2.getRenderState().z));
         this.killTimestamps.put(var1, System.currentTimeMillis());
      }
   }

   private void spawnGlowEffect(int var1, LivingEntity var2) {
      if (!this.spawnedIds.contains(var1)) {
         EntityRenderState var3 = (EntityRenderState)this.renderStates.get(var1);
         if (var3 == null && var2 != null) {
            var3 = this.createRenderState(var2);
         }

         if (var3 != null) {
            Vec3 var4 = var2 != null ? new Vec3(var2.getX(), var2.getY(), var2.getZ()) : (Vec3)this.positions.get(var1);
            if (var4 != null) {
               this.spawnedIds.add(var1);
               long var5 = Math.max(1L, (long)(this.lifetimeSeconds.get() * 1000.0F));
               float var7 = var1 * 0.618034F % 1.0F * TWO_PI;
               this.glowEffects.add(new KillEffect.GlowParticle(var3, var4.x, var4.y, var4.z, System.currentTimeMillis(), var5, var7));
               this.renderStates.remove(var1);
               this.positions.remove(var1);
               this.killTimestamps.remove(var1);
            }
         }
      }
   }

   private void spawnSmokeParticles(List<Vec3> var1) {
      if (!var1.isEmpty()) {
         Vec3 var2 = Vec3.ZERO;

         for (Vec3 var4_2 : var1) {
            var2 = var2.add(var4_2);
         }

         var2 = var2.scale(1.0 / var1.size());
         int var3 = HudBackgroundRenderer.getAccentColor();
         long var4 = System.currentTimeMillis();
         long var6 = (long)(this.lifetimeSeconds.get() * 1000.0F);
         float var8 = this.ascent.get();
         float var9 = this.size2.get();
         ThreadLocalRandom var10 = ThreadLocalRandom.current();

         for (Vec3 var12 : var1) {
            Vec3 var13 = var12.subtract(var2);
            double var14 = var13.x;
            double var16 = var13.z;
            double var18 = Math.sqrt(var14 * var14 + var16 * var16);
            double var20 = var18 > 1.0E-5 ? var14 / var18 : var10.nextDouble(-1.0, 1.0);
            double var22 = var18 > 1.0E-5 ? var16 / var18 : var10.nextDouble(-1.0, 1.0);
            float var24 = randomRange(0.35F, 1.15F);
            double var25 = var20 * var24 * 0.55 + randomRange(-0.22F, 0.22F);
            double var27 = randomRange(0.15F, 0.65F) * var8;
            double var29 = var22 * var24 * 0.55 + randomRange(JITTER_MIN, JITTER_MAX);
            long var31 = var6 + var10.nextInt(350);
            float var33 = var9 * randomRange(MIN_SIZE_SCALE, 1.15F);
            this.smokeParticles.add(new KillEffect.SmokePuff(var12.x, var12.y, var12.z, var25, var27, var29, var3, var33, var4, var31, var8));
         }
      }
   }

   private void getMinY(int var1, List<Vec3> var2, Vec3 var3) {
      if (this.spawnedIds.add(var1)) {
         this.pendingIds.remove(var1);
         Entity var4 = mc.level != null ? mc.level.getEntity(var1) : null;
         double var5;
         double var7;
         double var9;
         if (var4 != null) {
            var5 = var4.getX();
            var9 = var4.getZ();
            var7 = var4.getBoundingBox().minY;
         } else {
            if (var3 == null) {
               return;
            }

            var5 = var3.x;
            var7 = var3.y;
            var9 = var3.z;
         }

         List<Vec3> var11 = new ArrayList<>(var2.size());

         for (Vec3 var13 : var2) {
            var11.add(new Vec3(var5 + var13.x, var7 + var13.y, var9 + var13.z));
         }

         double var12 = var7 - getMinY(var11);
         if (Math.abs(var12) > 1.0E-4) {
            for (int var14 = 0; var14 < var11.size(); var14++) {
               Vec3 var15 = var11.get(var14);
               var11.set(var14, new Vec3(var15.x, var15.y + var12, var15.z));
            }
         }

         this.spawnSmokeParticles(var11);
         this.killTimestamps.remove(var1);
      }
   }

   private int getMinY(LivingEntityRenderState var1) {
      if (var1 instanceof AvatarRenderState var2_2) {
         return var2_2.id;
      } else {
         if (mc.level == null) {
            return -1;
         }

         Entity var2 = null;
         double var3 = MAX_DISTANCE_SQR;

         for (Entity var6 : mc.level.entitiesForRendering()) {
            if (var6 instanceof LivingEntity && var6.getType() == var1.entityType) {
               double var7_2 = var6.distanceToSqr(var1.x, var1.y, var1.z);
               if (var7_2 < var3) {
                  var3 = var7_2;
                  var2 = var6;
               }
            }
         }

         if (var2 != null && var3 < 4.0) {
            return var2.getId();
         }

         AABB var5 = new AABB(var1.x - 2.0, var1.y - 2.0, var1.z - 2.0, var1.x + 2.0, var1.y + 2.0, var1.z + 2.0);

         for (LivingEntity var7 : mc.level.getEntitiesOfClass(LivingEntity.class, var5)) {
            if (var7.getType() == var1.entityType) {
               double var8 = var7.distanceToSqr(var1.x, var1.y, var1.z);
               if (var8 < var3) {
                  var3 = var8;
                  var2 = var7;
               }
            }
         }

         return var2 != null && var3 < 4.0 ? var2.getId() : -1;
      }
   }

   private void getMinY(Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, int var5) {
      WorldEspShader.flushShapes(
         BLOOM_TEXTURE,
         var1.x,
         var1.y,
         var1.z,
         var2.x,
         var2.y,
         var2.z,
         var3.x,
         var3.y,
         var3.z,
         var4.x,
         var4.y,
         var4.z,
         var5,
         var5,
         var5,
         var5,
         0.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         0.0F
      );
   }

   private void getMinY(EntityDeathEvent var1) {
      if (mc.player != null && mc.level != null) {
         LivingEntity var2 = var1.getEntity();
         if (var2 != mc.player && this.isTargetEntity(var2)) {
            if (!this.onlyOwnKills.get() || var1.getKiller() == mc.player || var1.getKillCredit() == mc.player) {
               this.getMinY(var2.getId(), var2, null);
            }
         }
      }
   }

   private void renderGlowEffects(WorldRenderEvent var1) {
      if (!this.glowEffects.isEmpty()) {
         GlowShader var2 = GlowShader.INSTANCE;
         long var3 = System.currentTimeMillis();
         Iterator<KillEffect.GlowParticle> var5 = this.glowEffects.iterator();

         while (var5.hasNext()) {
            KillEffect.GlowParticle var6 = var5.next();
            float var7 = Mth.clamp((float)(var3 - var6.bornAt) / (float)var6.lifeMillis, 0.0F, 1.0F);
            if (var7 >= 1.0F) {
               var5.remove();
            } else {
               float var8 = var7 <= 0.03F ? 0.0F : (var7 - 0.03F) / 0.97F;
               float var9 = 1.0F - (1.0F - var8) * (1.0F - var8) * (1.0F - var8);
               double var10 = var6.y + this.smokeHeight.get() * var9;
               double var12 = this.dispersion.get() * var8 * var8 * 0.22;
               double var14 = var6.x + Math.cos(var6.phase + var8 * 2.4F) * var12;
               double var16 = var6.z + Math.sin(var6.phase + var8 * 2.1F) * var12;
               GlowShader.GlowTarget var18 = new GlowShader.GlowTarget(var6.snapshot, var14, var10, var16, 1.0F);
               var2.getOrthoMatrix(List.of(var18));
               var2.prepareUniforms(var1.getModelViewMatrix());
               var2.renderSmoke(
                  this.smokeColor.get(), var8, 1.0F, this.modelColor.get(), this.dispersion.get(), (float)(var3 - var6.bornAt) / 1000.0F + var6.phase
               );
               var2.invalidateSmoke();
            }
         }
      }
   }

   private boolean isTargetEntity(LivingEntity var1) {
      if (var1 instanceof Player) {
         return this.targets.enabledFor(PLAYERS);
      } else {
         return !(var1 instanceof Animal) && !(var1 instanceof WaterAnimal) ? this.targets.enabledFor(MOBS) : this.targets.enabledFor(ANIMALS);
      }
   }

   private List<Vec3> sampleModelParticles(LivingEntityRenderEvent var1) {
      List<Vec3> var2 = ModelParticleSampler.sampleSurface(var1.getPoseStack(), var1.getModel());
      if (var2.isEmpty()) {
         return List.of();
      }

      LivingEntityRenderState var3 = var1.getRenderState();
      Vec3 var4 = var1.getCameraRenderState() != null ? var1.getCameraRenderState().pos : mc.gameRenderer.mainCamera().position();
      Vec3 var5 = new Vec3(var3.x, var3.y, var3.z);
      List<Vec3> var6 = new ArrayList<>(var2.size());

      for (Vec3 var8 : var2) {
         var6.add(var8.add(var4).subtract(var5));
      }

      var6 = getMinY(var6, Math.max(var3.boundingBoxHeight, 1.8F));
      return normalizeToGround(var6);
   }

   private void renderSmoke(WorldRenderEvent var1) {
      if (!this.smokeParticles.isEmpty()) {
         Camera var2 = mc.gameRenderer.mainCamera();
         Vector3fc var3 = var2.leftVector();
         Vector3fc var4 = var2.upVector();
         Vec3 var5 = new Vec3(-var3.x(), -var3.y(), -var3.z());
         Vec3 var6 = new Vec3(var4.x(), var4.y(), var4.z());
         long var7 = System.currentTimeMillis();
         Iterator<KillEffect.SmokePuff> var9 = this.smokeParticles.iterator();

         while (var9.hasNext()) {
            KillEffect.SmokePuff var10 = var9.next();
            if (var10.isExpired(var7)) {
               var9.remove();
            } else {
               Vec3 var11 = var10.getPosition(var7);
               float var12 = var10.getSize(var7) * 0.5F;
               float var13 = var10.getAlpha(var7);
               Vec3 var14 = var5.scale(var12);
               Vec3 var15 = var6.scale(var12);
               Vec3 var16 = var11.subtract(var14).subtract(var15);
               Vec3 var17 = var11.add(var14).subtract(var15);
               Vec3 var18 = var11.add(var14).add(var15);
               Vec3 var19 = var11.subtract(var14).add(var15);
               int var20 = ColorUtil.applyAlphaFactor(var10.color, var13);
               this.getMinY(var16, var17, var18, var19, var20);
               this.getMinY(var16, var17, var18, var19, brightenColor(var20, 70));
            }
         }

         WorldEspShader.renderTextured(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      }
   }

   private void renderSmoke(WorldLoadEvent var1) {
      this.clearAll();
   }

   private static float randomRange(float var0, float var1) {
      return var0 + (var1 - var0) * ThreadLocalRandom.current().nextFloat();
   }

   private static List<Vec3> getMinY(List<Vec3> var0, float var1) {
      if (var0.size() < 8) {
         return var0;
      }

      double var2 = Math.max(2.5, var1 * 1.4 + 0.4);
      double var4 = Math.max(1.6, var1 * 0.85 + 0.5);
      List<Vec3> var6 = new ArrayList<>(var0.size());

      for (Vec3 var8 : var0) {
         if (!(var8.y < -0.5) && !(var8.y > var2) && !(var8.x * var8.x + var8.z * var8.z > var4 * var4)) {
            var6.add(var8);
         }
      }

      return var6.size() >= 12 ? var6 : var0;
   }

   private void getMinY(int var1, LivingEntity var2) {
      EntityRenderState var3 = this.createRenderState(var2);
      if (var3 != null) {
         this.renderStates.put(var1, var3);
         this.positions.put(var1, new Vec3(var2.getX(), var2.getY(), var2.getZ()));
         this.killTimestamps.put(var1, System.currentTimeMillis());
      }
   }

   private static int brightenColor(int var0, int var1) {
      return ColorUtil.getAlpha(var0) << 24
         | Math.min(255, ColorUtil.red(var0) + var1) << 16
         | Math.min(255, ColorUtil.pulse(var0) + var1) << 8
         | Math.min(255, ColorUtil.blue(var0) + var1);
   }

   private record GlowParticle(EntityRenderState snapshot, double x, double y, double z, long bornAt, long lifeMillis, float phase) {
   }

   private static final class SmokePuff {
      private final float baseSize;
      private final float phase;
      private final double baseX;
      private final int color;
      private final double velocityY;
      private final double velocityZ;
      private final long lifeMillis;
      private final float ascent;
      private final double velocityX;
      private final float wobbleSpeed;
      private final double baseY;
      private final long bornAt;
      private final double baseZ;

      private float getAlpha(long var1) {
         float var3 = this.getProgress(var1);
         float var4 = Mth.clamp((float)(var1 - this.bornAt) / 80.0F, 0.0F, 1.0F);
         if (var3 <= 0.28F) {
            return var4 * 0.95F;
         }

         float var5 = (var3 - 0.28F) / 0.72F;
         float var6 = (1.0F - var5) * (1.0F - var5);
         float var7 = 0.75F + 0.25F * (float)Math.sin(this.phase + var5 * this.wobbleSpeed);
         return var4 * var6 * var7;
      }

      private float getSize(long var1) {
         float var3 = this.getProgress(var1);
         if (var3 <= 0.28F) {
            return this.baseSize * (1.0F + easeOutQuart(var3 / 0.28F) * 0.12F);
         }

         float var4 = (var3 - 0.28F) / 0.72F;
         return this.baseSize * (1.12F + var4 * 0.7F);
      }

      private SmokePuff(
         double var1, double var3, double var5, double var7, double var9, double var11, int var13, float var14, long var15, long var17, float var19
      ) {
         this.baseX = var1;
         this.baseY = var3;
         this.baseZ = var5;
         this.velocityX = var7;
         this.velocityY = var9;
         this.velocityZ = var11;
         this.color = var13;
         this.baseSize = var14;
         this.bornAt = var15;
         this.lifeMillis = var17;
         this.ascent = var19;
         this.phase = ThreadLocalRandom.current().nextFloat() * (float) (Math.PI * 2);
         this.wobbleSpeed = 4.0F + ThreadLocalRandom.current().nextFloat() * 4.0F;
      }

      private static float easeOutQuart(float var0) {
         float var1 = 1.0F - var0;
         return 1.0F - var1 * var1 * var1 * var1;
      }

      private boolean isExpired(long var1) {
         return var1 - this.bornAt >= this.lifeMillis;
      }

      private float getProgress(long var1) {
         return Mth.clamp((float)(var1 - this.bornAt) / (float)this.lifeMillis, 0.0F, 1.0F);
      }

      private Vec3 getPosition(long var1) {
         float var3 = this.getProgress(var1);
         double var4 = this.baseX;
         double var6 = this.baseY;
         double var8 = this.baseZ;
         if (var3 > 0.28F) {
            float var10 = (var3 - 0.28F) / 0.72F;
            float var11 = easeOutQuart(var10) * 0.35F * this.ascent;
            var6 += var11;
            float var12 = var10 * ((float)this.lifeMillis / 1000.0F) * 0.72F;
            float var13 = (float)Math.exp(-1.2F * var10);
            var4 += this.velocityX * var12 * var13;
            var6 += this.velocityY * var12 * var13;
            var8 += this.velocityZ * var12 * var13;
            var4 += Math.cos(this.phase + var10 * this.wobbleSpeed) * 0.03 * var10;
            var8 += Math.sin(this.phase + var10 * this.wobbleSpeed * 0.87) * 0.03 * var10;
         }

         return new Vec3(var4, var6, var8);
      }
   }
}
