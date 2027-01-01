package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import sg.mx.LocalPlayerMixin4;

public class Strafe extends Module {
   private static final String STRAFE = "Strafe";
   private static final String IMPROVE_STRAFE = "Улучшает стрейф-движение после ударов и в комбо со спринтом";
   private final MovementPredictor movementPredictor = new MovementPredictor();

   private void onMoveSpeed(MoveSpeedEvent var1) {
      if (this.canStrafe()) {
         if (!this.isBlocked()) {
            this.movementPredictor.scaleByFriction(var1.getSpeed());
         }
      }
   }

   private void onPacket(PacketDirectionEvent var1) {
      if (this.canStrafe()) {
         if (!this.isBlocked()) {
            if (var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
               this.movementPredictor.setPredictedSpeed(0.0);
            }
         }
      }
   }

   private void onMovementPacket(MovementPacketEvent var1) {
      if (this.canStrafe()) {
         if (!this.isBlocked()) {
            boolean var2 = ((LocalPlayerMixin4)mc.player).getWasSprinting();
            if (var2 != this.movementPredictor.isNotSprinting() || this.movementPredictor.isAirborne()) {
               this.movementPredictor.setAirborne(false);
            }
         }
      }
   }

   public Strafe() {
      super(STRAFE, IMPROVE_STRAFE, Category.Movement);
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket);
      EventBus.subscribe(this, MoveEvent.class, this::onMoveSpeed);
      EventBus.subscribe(this, NoSlowEvent.class, this::onMoveSpeed);
      EventBus.subscribe(this, MoveSpeedEvent.class, this::onMoveSpeed);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
   }

   public void onMoveSpeed(NoSlowEvent var1) {
      if (this.canStrafe()) {
         var1.setCancelled(true);
      }
   }

   private boolean canStrafe() {
      if (mc.player == null || mc.level == null) {
         return false;
      }

      if (mc.player.getAbilities().flying) {
         return false;
      }

      Flight var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Flight.class);
      return var1 == null || !var1.isEnabled() || var1.isDragonMode();
   }

   private boolean isBlocked() {
      if (mc.player == null || mc.level == null) {
         return true;
      } else if (!mc.player.isCrouching() && !mc.player.isFallFlying() && !mc.player.isInWater() && !mc.player.isInLava()) {
         BlockPos var1 = mc.player.blockPosition();
         BlockState var2 = mc.level.getBlockState(var1);
         BlockState var3 = mc.level.getBlockState(var1.below());
         BlockState var4 = mc.level.getBlockState(var1.above());
         boolean var5 = var4.isAir() && var3.is(Blocks.WATER);
         boolean var6 = var2.is(Blocks.COBWEB);
         boolean var7 = var3.is(Blocks.SOUL_SAND);
         return var5 || var6 || var7;
      } else {
         return true;
      }
   }

   private void onMoveSpeed(MoveEvent var1) {
      if (this.canStrafe()) {
         if (!this.isBlocked()) {
            double var2 = this.movementPredictor.getBaseSpeed(var1, 0.0255F);
            this.onMoveSpeed(var1, var2);
         }
      }
   }

   private static double onMoveSpeed(boolean var0, boolean var1) {
      if (var0 == var1) {
         return 0.0;
      } else {
         return var0 ? 1.0 : -1.0;
      }
   }

   private void onMoveSpeed(MoveEvent var1, double var2) {
      Input var4 = mc.player.input.keyPresses;
      double var5 = onMoveSpeed(var4.forward(), var4.backward());
      double var7 = onMoveSpeed(var4.left(), var4.right());
      float var9 = mc.player.getYRot();
      if (var5 != 0.0) {
         if (var7 > 0.0) {
            var9 += var5 > 0.0 ? -45.0F : 45.0F;
         } else if (var7 < 0.0) {
            var9 += var5 > 0.0 ? 45.0F : -45.0F;
         }

         var7 = 0.0;
         var5 = Math.signum(var5);
      }

      double var10 = Math.toRadians(var9 + 90.0F);
      double var12 = Math.cos(var10);
      double var14 = Math.sin(var10);
      var1.getMotion().x = var5 * var2 * var12 + var7 * var2 * var14;
      var1.getMotion().z = var5 * var2 * var14 - var7 * var2 * var12;
   }
}
