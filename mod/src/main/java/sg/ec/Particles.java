package sg.ec;

import java.util.ArrayList;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public class Particles extends Module {
   private static final String PARTICLES = "Particles";
   private final BooleanSetting glow;
   private final NumberSetting amount;
   private static final String ADD_WHEN = "Добавлять при";
   private static final String ON_TOTEM_POP = "Сносе тотема";
   private static final String ON_ATTACK = "Атаке";
   private static final String TRIDENT_FALL = "Падении трезубца";
   private static final String RUNNING = "Беге";
   private static final String ARROW_FALL = "Падении стрелы";
   private static final String STAR = "Star";
   private final BooleanGroupSetting addWhen;
   private final NumberSetting lifetimeSeconds;
   private static final String AMOUNT = "Количество";
   private static final String HACKER = "Hacker";
   private final ModeSetting texture;
   private static final String BLOOM = "Bloom";
   private static final String ON_IDLE = "Бездействии";
   private static final String PEARL_FALL = "Падении перла";
   private static final String ROMB = "Romb";
   private static final String HEART = "Heart";
   private static final String TEXTURE = "Текстура";
   private static final String DOLLAR = "Dollar";
   private static final String CROWN = "Crown";
   private static final String PUMPKIN = "Pumpkin";
   private static final String LINE = "Line";
   private final ArrayList<Particles.ParticleInstance> particles;
   private static final String GLOW = "Свечение";
   private static final String LIFETIME_SECONDS = "Время жизни (сек)";
   private static final String CUSTOM_PARTICLES = "Кастомные партиклы в мире";
   private static final String CROSS = "Cross";

   public Particles() {
      super(PARTICLES, CUSTOM_PARTICLES, Category.Visuals);
      this.addWhen = new BooleanGroupSetting(
         ADD_WHEN,
         new BooleanSetting(ON_IDLE, true),
         new BooleanSetting(RUNNING, false),
         new BooleanSetting(ON_ATTACK, false),
         new BooleanSetting(PEARL_FALL, false),
         new BooleanSetting(TRIDENT_FALL, false),
         new BooleanSetting(ARROW_FALL, false),
         new BooleanSetting(ON_TOTEM_POP, false)
      );
      this.texture = new ModeSetting(TEXTURE, BLOOM, BLOOM, STAR, DOLLAR, HEART, LINE, CROSS, CROWN, HACKER, ROMB, PUMPKIN);
      this.glow = new BooleanSetting(GLOW, true);
      this.amount = new NumberSetting(AMOUNT, 1.0F, 0.1F, 3.0F, 0.1F);
      this.lifetimeSeconds = new NumberSetting(LIFETIME_SECONDS, 2.0F, 0.3F, 10.0F, 0.1F);
      this.particles = new ArrayList<>();
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, MovementPacketEvent.class, this::isFallingInAir);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, AttackEvent.class, this::isFallingInAir);
      EventBus.subscribe(this, TotemPopEvent.class, this::getTextureMode);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.texture, this.addWhen, this.glow, this.amount, this.lifetimeSeconds);
   }

   private Particles.ParticleTexture getTextureMode() {
      String var1 = this.texture.get();

      for (Particles.ParticleTexture var5 : Particles.ParticleTexture.values()) {
         if (var5.name().equals(var1)) {
            return var5;
         }
      }

      return Particles.ParticleTexture.Bloom;
   }

   private static float randomRange(float var0, float var1) {
      return (float)(Math.random() * (var1 - var0) + var0);
   }

   private boolean isFallingInAir(Entity var1) {
      if (!var1.onGround() && !(var1.getDeltaMovement().lengthSqr() <= 1.0E-4)) {
         Vec3 var2 = var1.position();
         Vec3 var3 = var1.getDeltaMovement().normalize().scale(0.5);
         BlockPos var4 = BlockPos.containing(var2);
         BlockPos var5 = BlockPos.containing(var2.add(var3));
         return mc.level.getBlockState(var4).isAir() && mc.level.getBlockState(var5).isAir();
      } else {
         return false;
      }
   }

   private int getAccentColor() {
      return HudBackgroundRenderer.getAccentColor();
   }

   private static int isFallingInAir(int var0, int var1) {
      int var2 = Math.min(255, ColorUtil.red(var0) + var1);
      int var3 = Math.min(255, ColorUtil.pulse(var0) + var1);
      int var4 = Math.min(255, ColorUtil.blue(var0) + var1);
      return ColorUtil.getAlpha(var0) << 24 | var2 << 16 | var3 << 8 | var4;
   }

   private void onWorldRender(WorldRenderEvent var1) {
      if (mc.player != null && mc.level != null) {
         this.particles.removeIf(var0 -> var0.stopwatch.hasElapsed(var0.lifetimeMillis));
         if (!this.particles.isEmpty()) {
            Camera var2 = mc.gameRenderer.mainCamera();
            Vector3fc var3 = var2.leftVector();
            Vector3fc var4 = var2.upVector();
            Vec3 var5 = new Vec3(-var3.x(), -var3.y(), -var3.z());
            Vec3 var6 = new Vec3(var4.x(), var4.y(), var4.z());
            Particles.ParticleTexture var7 = this.getTextureMode();

            for (Particles.ParticleInstance var9 : this.particles) {
               var9.tick();
               if (this.getTextureMode(var9.position.x, var9.position.y, var9.position.z)) {
                  Identifier var10 = var9.frame == 1 && var7.altTexture != null ? var7.altTexture : var7.texture;
                  float var11 = var9.size * 0.5F;
                  Vec3 var12 = var5.scale(var11);
                  Vec3 var13 = var6.scale(var11);
                  Vec3 var14 = var9.position;
                  Vec3 var15 = var14.subtract(var12).subtract(var13);
                  Vec3 var16 = var14.add(var12).subtract(var13);
                  Vec3 var17 = var14.add(var12).add(var13);
                  Vec3 var18 = var14.subtract(var12).add(var13);
                  int var19 = var9.color & 16777215 | (int)(var9.alpha * 255.0F) << 24;
                  this.getTextureMode(var10, var15, var16, var17, var18, var19);
                  if (this.glow.get()) {
                     this.getTextureMode(var10, var15, var16, var17, var18, isFallingInAir(var19, 90));
                  }
               }
            }

            WorldEspShader.renderTextured(var1.getModelViewMatrix(), var1.getProjectionMatrix());
         }
      }
   }

   private int pickAnimationFrame() {
      if (this.getTextureMode().altTexture == null) {
         return 0;
      } else {
         return Math.random() < 0.5 ? 1 : 0;
      }
   }

   @Override
   public void onDisable() {
      this.particles.clear();
      super.onDisable();
   }

   private void getTextureMode(double var1, double var3, double var5, Vec3 var7, int var8, float var9, long var10, float var12, double var13, float var15) {
      Vec3 var16 = Particles.ParticleInstance.positionIfUnobstructed(var1, var3, var5, var9);
      if (var16 != null) {
         this.particles.add(new Particles.ParticleInstance(var16.x, var16.y, var16.z, var7, var8, var9, var10, var12, var13, var15, this.pickAnimationFrame()));
      }
   }

   private void getTextureMode(Identifier var1, Vec3 var2, Vec3 var3, Vec3 var4, Vec3 var5, int var6) {
      WorldEspShader.flushShapes(
         var1,
         var2.x,
         var2.y,
         var2.z,
         var3.x,
         var3.y,
         var3.z,
         var4.x,
         var4.y,
         var4.z,
         var5.x,
         var5.y,
         var5.z,
         var6,
         var6,
         var6,
         var6,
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

   private void isFallingInAir(MovementPacketEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.addWhen.enabledFor(RUNNING) && MovementUtil.hasMovementInput()) {
            Vec3 var2 = mc.player.getDeltaMovement();
            double var3 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
            Vec3 var5;
            if (var3 < 0.01) {
               var5 = mc.player.getViewVector(1.0F).scale(-1.0);
            } else if (mc.player.isFallFlying()) {
               var5 = var2.normalize().scale(-1.0);
            } else {
               var5 = new Vec3(-var2.x / var3, 0.0, -var2.z / var3);
            }

            double var6 = (mc.player.isFallFlying() ? 0.8 : 0.35) + (var3 > 0.1 ? var3 * 0.6 : 0.0);
            int var8 = (int)(6.0F * this.amount.get());

            for (int var9 = 0; var9 < var8; var9++) {
               double var10 = var6 + randomRange(-0.1F, 0.1F);
               double var12 = randomRange(-0.2F, 0.2F);
               double var14 = randomRange(-0.2F, 0.2F);
               long var16 = (long)(randomRange(600.0F, 1100.0F) * this.lifetimeSeconds.get() / 2.0F);
               double var18 = mc.player.getX() + var5.x * var10 + var12;
               double var20 = mc.player.isFallFlying()
                  ? mc.player.getY() + mc.player.getBbHeight() / 2.0 + var5.y * var10 + randomRange(-0.25F, 0.25F)
                  : mc.player.getY() + randomRange(0.1F, mc.player.getBbHeight());
               double var22 = mc.player.getZ() + var5.z * var10 + var14;
               if (this.getTextureMode(var18, var20, var22)) {
                  float var24 = randomRange(-0.3F, 0.3F);
                  float var25 = randomRange(-0.1F, 0.5F);
                  float var26 = randomRange(-0.3F, 0.3F);
                  Vec3 var27 = var5.scale(0.04).add(new Vec3(var24 * 0.03F, var25 * 0.03F, var26 * 0.03F));
                  this.getTextureMode(var18, var20, var22, var27, this.getAccentColor(), 0.25F, var16, 2.5F, 0.001F, 0.3F);
               }
            }
         }

         for (Entity var3_2 : mc.level.entitiesForRendering()) {
            if (this.addWhen.enabledFor(PEARL_FALL) && var3_2 instanceof ThrownEnderpearl var4_3 && !var4_3.onGround()) {
               this.getTextureMode(var4_3.position());
            }

            if (this.addWhen.enabledFor(TRIDENT_FALL) && var3_2 instanceof ThrownTrident var4_2 && this.isFallingInAir(var4_2)) {
               this.getTextureMode(var4_2.position());
            }

            if (this.addWhen.enabledFor(ARROW_FALL) && var3_2 instanceof Arrow var4 && this.isFallingInAir(var4)) {
               this.getTextureMode(var4.position());
            }
         }
      }
   }

   private boolean getTextureMode(double var1, double var3, double var5) {
      Camera var7 = mc.gameRenderer.mainCamera();
      Vec3 var8 = var7.position();
      Vector3fc var9 = var7.forwardVector();
      double var10 = var1 - var8.x;
      double var12 = var3 - var8.y;
      double var14 = var5 - var8.z;
      double var16 = var10 * var10 + var12 * var12 + var14 * var14;
      if (var16 < 4.0) {
         return true;
      }

      double var18 = var10 * var9.x() + var12 * var9.y() + var14 * var9.z();
      return var18 > 0.0;
   }

   private void getTextureMode(TotemPopEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.addWhen.enabledFor(ON_TOTEM_POP) && var1.getEntity() != mc.player) {
            Entity var2 = var1.getEntity();
            if (var2 != null) {
               Vec3 var3 = var2.position().add(0.0, var2.getBbHeight() / 2.0, 0.0);
               int var4 = (int)(30.0F * this.amount.get());
               int var5 = this.getAccentColor();

               for (int var6 = 0; var6 < var4; var6++) {
                  double var7 = var3.x + randomRange(-0.5F, 0.5F);
                  double var9 = var3.y + randomRange(-0.5F, 0.5F);
                  double var11 = var3.z + randomRange(-0.5F, 0.5F);
                  long var13 = (long)(randomRange(1500.0F, 2000.0F) * this.lifetimeSeconds.get() / 2.0F);
                  double var15 = randomRange(-0.05F, 0.05F);
                  double var17 = randomRange(0.02F, 0.08F);
                  double var19 = randomRange(-0.05F, 0.05F);
                  this.getTextureMode(var7, var9, var11, new Vec3(var15, var17, var19), var5, 0.3F, var13, 0.6F, 2.0E-4, 0.0F);
               }
            }
         }
      }
   }

   private void isFallingInAir(Vec3 var1) {
      double var2 = randomRange(7.0F, 40.0F);
      double var4 = Math.toRadians(randomRange(0.0F, 360.0F));
      double var6 = randomRange(-7.0F, 25.0F);
      Vec3 var8 = new Vec3(Math.cos(var4) * var2, var6, Math.sin(var4) * var2);
      Vec3 var9 = var1.add(var8);
      if (this.getTextureMode(var9.x, var9.y, var9.z)) {
         long var10 = (long)(randomRange(1500.0F, 2000.0F) * this.lifetimeSeconds.get() / 2.0F);
         double var12 = Math.random() < 0.8 ? randomRange(0.015F, 0.03F) : 0.125;
         double var14 = Math.toRadians(randomRange(0.0F, 360.0F));
         float var16 = 3.0F;
         Vec3 var17 = new Vec3(Math.cos(var14) * var12, randomRange((float)(-var12 * 0.1F), (float)(var12 * 0.1F)), Math.sin(var14) * var12);
         this.getTextureMode(var9.x, var9.y, var9.z, var17, this.getAccentColor(), 0.4F, var10, var16, 5.0E-6F, 0.0F);
      }
   }

   private void isFallingInAir(AttackEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.addWhen.enabledFor(ON_ATTACK) && var1.getTarget() != null) {
            Entity var2 = var1.getTarget();
            int var3 = (int)(50.0F * this.amount.get());
            int var4 = this.getAccentColor();
            this.particles.ensureCapacity(this.particles.size() + var3);

            for (int var5 = 0; var5 < var3; var5++) {
               double var6 = var2.getX() + randomRange(-0.4F, 0.4F);
               double var8 = var2.getY() + randomRange(-0.4F, var2.getBbHeight() + 0.4F);
               double var10 = var2.getZ() + randomRange(-0.4F, 0.4F);
               if (this.getTextureMode(var6, var8, var10)) {
                  float var12 = randomRange(-0.8F, 0.8F) * 2.0F;
                  float var13 = randomRange(-0.4F, 1.3F);
                  float var14 = randomRange(-0.8F, 0.8F) * 2.0F;
                  float var15 = 0.75F;
                  long var16 = (long)(randomRange(1000.0F, 1250.0F) * this.lifetimeSeconds.get() / 2.0F);
                  Vec3 var18 = new Vec3(var12 * 0.07F, var13 * 0.07F, var14 * 0.07F);
                  this.getTextureMode(var6, var8, var10, var18, var4, 0.25F, var16, var15, 5.0E-4F, 0.0F);
               }
            }
         }
      }
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.addWhen.enabledFor(ON_IDLE)) {
            Vec3 var2 = new Vec3(mc.player.getX(), mc.player.getY() + mc.player.getBbHeight() / 2.0, mc.player.getZ());
            int var3 = (int)(10.0F * this.amount.get());
            this.particles.ensureCapacity(this.particles.size() + var3);

            for (int var4 = 0; var4 < var3; var4++) {
               this.isFallingInAir(var2);
            }
         }
      }
   }

   private void onWorldLoad(WorldLoadEvent var1) {
      this.particles.clear();
   }

   private void getTextureMode(Vec3 var1) {
      if (this.getTextureMode(var1.x, var1.y, var1.z)) {
         int var2 = (int)(4.0F * this.amount.get());
         int var3 = this.getAccentColor();

         for (int var4 = 0; var4 < var2; var4++) {
            double var5 = randomRange(0.1F, 0.35F);
            Vec3 var7 = new Vec3(var1.x, var1.y + var5, var1.z);
            long var8 = (long)(randomRange(2000.0F, 2500.0F) * this.lifetimeSeconds.get() / 2.0F);
            float var10 = randomRange(0.015F, 0.0375F);
            float var11 = randomRange(0.05F, 0.075F);
            double var12 = randomRange(var10, var11);
            double var14 = var12 * 0.4;
            double var16 = Math.toRadians(randomRange(0.0F, 360.0F));
            double var18 = Math.cos(var16) * var12;
            double var20 = Math.sin(var16) * var12;
            double var22 = randomRange((float)(-var14), (float)var14);
            this.getTextureMode(var7.x, var7.y, var7.z, new Vec3(var18, var22, var20), var3, 0.3F, var8, 2.0F, 5.0E-5F, 0.0F);
         }
      }
   }

   static class ParticleInstance implements MinecraftAccess {
      float size;
      long lifetimeMillis;
      float decayExponent;
      Stopwatch stopwatch;
      Vec3 position;
      float bounce;
      private long lastUpdateNanos;
      Vec3 motion;
      float alpha = 1.0F;
      int color;
      int frame;
      private final double gravity;

      void tick() {
         long var1 = System.nanoTime();
         double var3 = (var1 - this.lastUpdateNanos) / 1.0E9;
         this.lastUpdateNanos = var1;
         float var5 = Math.min(1.0F, (float)this.stopwatch.getElapsed() / (float)this.lifetimeMillis);
         double var6 = Math.pow(1.0 - var5, this.decayExponent);
         double var8 = var3 * 60.0;
         double var10 = this.motion.x;
         double var12 = this.motion.y;
         double var14 = this.motion.z;
         double var16 = this.position.x;
         double var18 = this.position.y;
         double var20 = this.position.z;
         double var22 = var16 + var10 * var6 * var8;
         if (positionIfUnobstructed(var22, var18, var20, this.size) == null) {
            var10 *= -0.8;
            var22 = var16;
         }

         double var24 = var18 + var12 * var6 * var8;
         if (positionIfUnobstructed(var22, var24, var20, this.size) == null) {
            if (this.bounce > 0.0F) {
               var12 *= -(1.5 + this.bounce);
            } else {
               var12 *= -1.5;
            }

            var24 = var18;
         }

         double var26 = var20 + var14 * var6 * var8;
         if (positionIfUnobstructed(var22, var24, var26, this.size) == null) {
            var14 *= -0.8;
            var26 = var20;
         }

         this.position = new Vec3(var22, var24, var26);
         this.motion = new Vec3(var10 * 0.9999, var12 * 0.9999 - this.gravity, var14 * 0.9999);
         this.alpha = 1.0F - var5;
      }

      static Vec3 positionIfUnobstructed(double var0, double var2, double var4, float var6) {
         if (mc.level == null) {
            return new Vec3(var0, var2, var4);
         }

         double var7 = var6 * 0.5;
         int var9 = Mth.floor(var0 - var7);
         int var10 = Mth.floor(var0 + var7);
         int var11 = Mth.floor(var2 - var7);
         int var12 = Mth.floor(var2 + var7);
         int var13 = Mth.floor(var4 - var7);
         int var14 = Mth.floor(var4 + var7);
         MutableBlockPos var15 = new MutableBlockPos();

         for (int var16 = var9; var16 <= var10; var16++) {
            for (int var17 = var11; var17 <= var12; var17++) {
               for (int var18 = var13; var18 <= var14; var18++) {
                  BlockState var19 = mc.level.getBlockState(var15.set(var16, var17, var18));
                  if (!var19.isAir()) {
                     return null;
                  }
               }
            }
         }

         return new Vec3(var0, var2, var4);
      }

      ParticleInstance(double var1, double var3, double var5, Vec3 var7, int var8, float var9, long var10, float var12, double var13, float var15, int var16) {
         this.stopwatch = new Stopwatch();
         this.position = new Vec3(var1, var3, var5);
         this.motion = var7;
         this.color = var8;
         this.size = var9;
         this.lifetimeMillis = var10;
         this.stopwatch.reset();
         this.lastUpdateNanos = System.nanoTime();
         this.decayExponent = var12;
         this.gravity = var13;
         this.bounce = var15;
         this.frame = var16;
      }
   }

   private enum ParticleTexture {
      Bloom(texturePath("bloom.png")),
      Star(texturePath("star.png")),
      Dollar(texturePath("dollar.png")),
      Heart(texturePath("heart.png")),
      Line(texturePath("line.png")),
      Cross(texturePath("cross.png")),
      Crown(texturePath("crown.png")),
      Hacker(texturePath("hacker/0.png"), texturePath("hacker/1.png")),
      Romb(texturePath("rombik.png")),
      Pumpkin(texturePath("pumpkin.png"));

      final Identifier texture;
      final Identifier altTexture;

      ParticleTexture(Identifier var3) {
         this(var3, null);
      }

      ParticleTexture(Identifier var3, Identifier var4) {
         this.texture = var3;
         this.altTexture = var4;
      }

      private static Identifier texturePath(String var0) {
         return Identifier.fromNamespaceAndPath("deepseek", "textures/particles/" + var0);
      }
   }
}
