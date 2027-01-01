package sg.ec;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AttackRecorder implements MinecraftAccess {
   private long lastTargetTick;
   private int lastTargetId;
   private float lastPitch;
   private static final String TOO_LOW = "маловато";
   private static final String RECORDING_NOT_STARTED = "Запись не запущена";
   private int missingTargetTicks;
   private long tickCounter;
   private Path filePath;
   private boolean hasPreviousRotation;
   private static final String T_GCD_CLEAN_YAW_PITCH_DYAW_DPITCH_HAS_TID_RX_RY = "t,gcd,clean,yaw,pitch,dyaw,dpitch,has,tid,rx,ry,rz,bw,bh,dist,vis,on,atk,hp,ground,sprint,detect,variant\n";
   private int sampleCount;
   private boolean pendingAttack;
   private int pendingFlushCount;
   private BufferedWriter writer;
   private int attackCount;
   private float lastYaw;
   private static final String CSV_HEADER = "t,gcd,clean,yaw,pitch,dyaw,dpitch,has,tid,rx,ry,rz,bw,bh,dist,vis,on,atk,hp,ground,sprint,detect,variant\n";
   private String sessionName = "";
   private static final String GOOD = "хорошо";
   private static final String RECORDING_ALREADY = "Запись уже идёт";

   public static String getSampleQualityLabel(int var0) {
      if (var0 < 6000) {
         return "мало";
      } else if (var0 < 18000) {
         return TOO_LOW;
      } else {
         return var0 < 36000 ? "нормально" : GOOD;
      }
   }

   public void resetAttackTracking() {
      if (this.isRecording()) {
         this.lastTargetId = -1;
         this.missingTargetTicks = 0;
         this.pendingAttack = false;
         this.hasPreviousRotation = false;

         try {
            this.writer.flush();
            this.pendingFlushCount = 0;
         } catch (IOException var1) {
            this.closeWriter();
            throw new IllegalStateException("Не удалось сохранить паузу записи: " + var1.getMessage(), var1);
         }
      }
   }

   private static float computeSensitivityFactor() {
      double var0 = (Double)mc.options.sensitivity().get();
      double var2 = var0 * 0.6 + 0.2;
      return (float)(var2 * var2 * var2 * 1.2);
   }

   private static double distanceToBox(Vec3 var0, AABB var1) {
      double var2 = Mth.clamp(var0.x, var1.minX, var1.maxX);
      double var4 = Mth.clamp(var0.y, var1.minY, var1.maxY);
      double var6 = Mth.clamp(var0.z, var1.minZ, var1.maxZ);
      return var0.distanceTo(new Vec3(var2, var4, var6));
   }

   public AttackRecorder() {
      this.lastTargetId = -1;
   }

   public void distanceToBox(AttackAura var1) {
      if (this.isRecording() && mc.player != null && mc.level != null) {
         this.tickCounter++;
         boolean var2 = !var1.getRotationManager().isRotating();
         float var3 = mc.player.getYRot();
         float var4 = mc.player.getXRot();
         float var5 = this.hasPreviousRotation ? Mth.wrapDegrees(var3 - this.lastYaw) : 0.0F;
         float var6 = this.hasPreviousRotation ? var4 - this.lastPitch : 0.0F;
         this.lastYaw = var3;
         this.lastPitch = var4;
         this.hasPreviousRotation = true;
         LivingEntity var7 = this.getRememberedTarget();
         if (var7 == null) {
            var7 = this.findNearestTarget();
         }

         if (var7 == null) {
            if (this.missingTargetTicks-- > 0) {
               this.distanceToBox(var2, var3, var4, var5, var6, null);
            } else {
               this.pendingAttack = false;
            }
         } else {
            this.missingTargetTicks = 40;
            this.distanceToBox(var2, var3, var4, var5, var6, var7);
         }
      }
   }

   public void onAttack(Entity var1) {
      if (this.isRecording() && var1 != null) {
         this.lastTargetId = var1.getId();
         this.lastTargetTick = this.tickCounter;
         this.pendingAttack = true;
      }
   }

   public String getStatusText() {
      if (!this.isRecording()) {
         return RECORDING_NOT_STARTED;
      }

      this.closeWriter();
      return "Записано в "
         + this.sessionName
         + ".csv: "
         + this.sampleCount
         + " тиков ("
         + getSampleQualityLabel(this.sampleCount)
         + "), ударов "
         + this.attackCount;
   }

   private void distanceToBox(boolean var1, float var2, float var3, float var4, float var5, LivingEntity var6) {
      boolean var7 = this.pendingAttack;
      this.pendingAttack = false;
      if (var7) {
         this.attackCount++;
      }

      Vec3 var8 = mc.player.getEyePosition();
      AABB var9 = var6 == null ? null : var6.getBoundingBox();
      Vec3 var10 = var9 == null ? Vec3.ZERO : var9.getCenter().subtract(var8);
      double var11 = var9 == null ? -1.0 : distanceToBox(var8, var9);

      try {
         this.writer
            .write(
               String.format(
                  Locale.ROOT,
                  "%d,%.6f,%d,%.4f,%.4f,%.4f,%.4f,%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%d,%d,%.1f,%d,%d,%.2f,%s\n",
                  this.tickCounter,
                  computeSensitivityFactor(),
                  var1 ? 1 : 0,
                  var2,
                  var3,
                  var4,
                  var5,
                  var6 == null ? 0 : 1,
                  var6 == null ? -1 : var6.getId(),
                  var10.x,
                  var10.y,
                  var10.z,
                  var9 == null ? 0.0 : var9.getXsize(),
                  var9 == null ? 0.0 : var9.getYsize(),
                  var11,
                  var6 != null && VisibilityUtil.hasLineOfSight(var6) ? 1 : 0,
                  var9 != null && this.distanceToBox(var2, var3, var9) ? 1 : 0,
                  var7 ? 1 : 0,
                  var6 == null ? -1.0F : var6.getHealth(),
                  mc.player.onGround() ? 1 : 0,
                  mc.player.isSprinting() ? 1 : 0,
                  -1.0F,
                  "-"
               )
            );
         this.sampleCount++;
         if (++this.pendingFlushCount >= 256) {
            this.pendingFlushCount = 0;
            this.writer.flush();
         }
      } catch (Exception var13) {
         this.closeWriter();
         throw new IllegalStateException("Не удалось записать датасет: " + var13.getMessage(), var13);
      }
   }

   public void distanceToBox(Path var1, String var2) throws IOException {
      if (this.isRecording()) {
         throw new IllegalStateException(RECORDING_ALREADY);
      }

      Files.createDirectories(var1.getParent());
      boolean var3 = !Files.isRegularFile(var1) || Files.size(var1) == 0L;
      int var4 = 0;
      if (!var3) {
         try (Stream<String> var5 = Files.lines(var1)) {
            var4 = Math.max(0, (int)var5.count() - 1);
         }
      }

      this.writer = Files.newBufferedWriter(var1, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      if (var3) {
         this.writer.write(T_GCD_CLEAN_YAW_PITCH_DYAW_DPITCH_HAS_TID_RX_RY);
      }

      this.filePath = var1;
      this.sessionName = var2;
      this.sampleCount = var4;
      this.attackCount = this.pendingFlushCount = this.missingTargetTicks = 0;
      this.tickCounter = 0L;
      this.lastTargetId = -1;
      this.pendingAttack = this.hasPreviousRotation = false;
   }

   private boolean distanceToBox(LivingEntity var1, boolean var2) {
      if (var1 != null && var1 != mc.player && var1.isAlive()) {
         return distanceToBox(mc.player.getEyePosition(), var1.getBoundingBox()) > 5.0 ? false : !var2 || VisibilityUtil.hasLineOfSight(var1);
      } else {
         return false;
      }
   }

   private void closeWriter() {
      if (this.writer != null) {
         try {
            this.writer.flush();
            this.writer.close();
         } catch (Exception var2) {
         }

         this.writer = null;
      }
   }

   public Path onAttack() {
      return this.filePath;
   }

   public boolean isRecording() {
      return this.writer != null;
   }

   private LivingEntity findNearestTarget() {
      LivingEntity var1 = null;
      double var2 = 5.0;

      for (Entity var5 : mc.level.entitiesForRendering()) {
         if (var5 instanceof LivingEntity var6 && this.distanceToBox(var6, true)) {
            double var7 = distanceToBox(mc.player.getEyePosition(), var6.getBoundingBox());
            if (var7 <= var2) {
               var2 = var7;
               var1 = var6;
            }
         }
      }

      return var1;
   }

   public int getAttackCount() {
      return this.attackCount;
   }

   private boolean distanceToBox(float var1, float var2, AABB var3) {
      Vec3 var4 = mc.player.getEyePosition();
      return var3.contains(var4) ? true : var3.clip(var4, var4.add(Vec3.directionFromRotation(var2, var1).scale(5.0))).isPresent();
   }

   public int getSampleCount() {
      return this.sampleCount;
   }

   private LivingEntity getRememberedTarget() {
      if (this.lastTargetId >= 0 && this.tickCounter - this.lastTargetTick <= 60L) {
         return mc.level.getEntity(this.lastTargetId) instanceof LivingEntity var2 && this.distanceToBox(var2, false) ? var2 : null;
      } else {
         return null;
      }
   }
}
