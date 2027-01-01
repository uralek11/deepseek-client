package sg.ec;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class TeleportCommand implements MinecraftAccess {
   private static int targetX;
   private static final int NO_BLOCK_BELOW_SENTINEL = Integer.MIN_VALUE;
   private static final String NO_BLOCK_BELOW = "Не найден блок под %s — чанк не прогружен либо там пусто";
   private static boolean teleporting;
   private static final int NULL_LEVEL_SENTINEL = Integer.MIN_VALUE;
   private static final String TELEPORTED_TO_PLAYER = "Успешно телепортировался к %s (%s)%s";
   public static final int NO_HEIGHT_SENTINEL = Integer.MIN_VALUE;
   private static final String BLOCK_BY_PARTY_DATA = " — блок по данным пати";
   private static final int SCAN_FAILED_SENTINEL = Integer.MIN_VALUE;
   private static final int NOT_FOUND_SENTINEL = Integer.MIN_VALUE;
   private static final String NOT_IN_FLIGHT_NO_TELEPORT = "Вы не в режиме полета, телепорт невозможен";
   private static int targetZ;
   private static final String TELEPORTED_TO = "Успешно телепортировался в %s";
   private static final String PLAYER_NOT_FOUND = "Игрок не найден";
   private static final int KEEP_CURRENT_Y_SENTINEL = Integer.MIN_VALUE;
   private static final int DEFAULT_HEIGHT_SENTINEL = Integer.MIN_VALUE;

   public static boolean teleportTowards(BlockPos var0) {
      if (mc.player != null && mc.level != null) {
         int var1 = teleportTo(var0.getX() + 0.5, var0.getY(), var0.getZ() + 0.5);
         double var2 = var1 == KEEP_CURRENT_Y_SENTINEL ? var0.getY() : var1;
         Vec3 var4 = new Vec3(var0.getX() + 0.5, var2, var0.getZ() + 0.5);
         Vec3 var5 = var4.subtract(mc.player.position());
         double var6 = var5.length();
         mc.player.setDeltaMovement(Vec3.ZERO);
         if (var6 <= 6.0) {
            mc.player.setPos(var4);
            return true;
         } else {
            mc.player.setPos(mc.player.position().add(var5.scale(6.0 / var6)));
            return false;
         }
      } else {
         return true;
      }
   }

   public static void teleportToPlayer(String var0) {
      if (mc.player != null && mc.level != null) {
         Player var1 = mc.level.players().stream().filter(var1x -> var1x.getName().getString().equals(var0)).findFirst().orElse(null);
         if (var1 == null) {
            ChatUtil.sendPrefixedMessage(PLAYER_NOT_FOUND);
         } else {
            Vec3 var2 = var1.position();
            if (var1.getPose() == Pose.SWIMMING && !var1.isSwimming()) {
               mc.player.setPos(var2.x, var2.y, var2.z);
               ChatUtil.sendPrefixedMessage(TELEPORTED_TO, var0);
            } else {
               resolveAndTeleport(var2.x, var2.y, var2.z, DEFAULT_HEIGHT_SENTINEL, var0);
            }
         }
      }
   }

   private static void resolveAndTeleport(double var0, double var2, double var4, int var6, String var7) {
      int var8 = teleportTo(var0, var2, var4);
      boolean var9 = var8 == SCAN_FAILED_SENTINEL;
      if (var9) {
         var8 = var6;
      }

      if (var8 == NO_BLOCK_BELOW_SENTINEL) {
         ChatUtil.sendPrefixedMessage(NO_BLOCK_BELOW, var7);
      } else {
         int var10 = (int)Math.floor(var0);
         int var11 = (int)Math.floor(var4);
         mc.player.setPos(var10 + 0.5, var8, var11 + 0.5);
         ChatUtil.sendPrefixedMessage(TELEPORTED_TO_PLAYER, var7, String.format(Locale.ROOT, "%d %d %d", var10, var8, var11), var9 ? BLOCK_BY_PARTY_DATA : "");
      }
   }

   public static void teleportTo(double var0, double var2, double var4, int var6, String var7) {
      if (mc.player != null && mc.level != null) {
         if (!mc.player.getAbilities().flying) {
            ChatUtil.sendPrefixedMessage(NOT_IN_FLIGHT_NO_TELEPORT);
         } else {
            resolveAndTeleport(var0, var2, var4, var6, var7);
         }
      }
   }

   public static void cancelSmoothTeleport() {
      teleporting = false;
   }

   public void onUpdate(UpdateEvent var1) {
      if (teleporting) {
         if (mc.player != null && mc.level != null && mc.player.getAbilities().flying) {
            Vec3 var2 = mc.player.position();
            Vec3 var3 = new Vec3(targetX + 0.5 - var2.x, 0.0, targetZ + 0.5 - var2.z);
            double var4 = var3.horizontalDistance();
            mc.player.setDeltaMovement(Vec3.ZERO);
            if (var4 <= 8.0) {
               mc.player.setPos(targetX + 0.5, var2.y, targetZ + 0.5);
               teleporting = false;
            } else {
               double var6 = Math.min(96.0, var4);
               Vec3 var8 = var2.add(var3.scale(var6 / var4));
               mc.player.setPos(var8.x, var2.y, var8.z);
            }
         } else {
            cancelSmoothTeleport();
         }
      }
   }

   public TeleportCommand() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   public static boolean isSmoothTeleporting() {
      return teleporting;
   }

   private static boolean hasCollision(BlockPos var0) {
      return mc.level == null ? false : !mc.level.getBlockState(var0).getCollisionShape(mc.level, var0).isEmpty();
   }

   public static void teleportTo(int var0, int var1, boolean var2) {
      if (mc.player != null && mc.level != null && mc.player.getAbilities().flying) {
         targetX = var0;
         targetZ = var1;
         teleporting = true;
      }
   }

   public static int teleportTo(double var0, double var2, double var4) {
      if (mc.level == null) {
         return NULL_LEVEL_SENTINEL;
      }

      int var6 = (int)Math.floor(var0);
      int var7 = (int)Math.floor(var4);

      for (int var8 = (int)Math.floor(var2); var8 > 0; var8--) {
         if (hasCollision(new BlockPos(var6, var8, var7))) {
            return var8;
         }
      }

      return NOT_FOUND_SENTINEL;
   }
}
