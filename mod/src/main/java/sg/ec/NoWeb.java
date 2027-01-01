package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoWeb extends Module {
   private final BooleanSetting full;
   private static final String NO_WEB = "No Web";
   private static final String PACKET_COUNT = "Кол-во пакетов";
   private static final String FULL = "Полноценный";
   private static final String COBWEB_MOVEMENT_DESCRIPTION = "Позволяет двигаться в паутине";
   private final NumberSetting packetCount;

   public NoWeb() {
      super(NO_WEB, COBWEB_MOVEMENT_DESCRIPTION, Category.Movement);
      this.full = new BooleanSetting(FULL, false);
      this.packetCount = new NumberSetting(PACKET_COUNT, 3.0F, 1.0F, 10.0F, 1.0F);
      EventBus.subscribe(this, StuckInBlockEvent.class, this::onStuckInBlock);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.full, this.packetCount);
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.getConnection() != null) {
         AABB var2 = mc.player.getBoundingBox().deflate(1.0E-4);
         BlockPos var3 = null;

         for (BlockPos var5_2 : BlockPos.betweenClosed(
            BlockPos.containing(var2.minX, var2.minY, var2.minZ), BlockPos.containing(var2.maxX, var2.maxY, var2.maxZ)
         )) {
            if (mc.level.getBlockState(var5_2).is(Blocks.COBWEB)) {
               var3 = var5_2.immutable();
               break;
            }
         }

         if (var3 != null) {
            if (!this.full.get()) {
               Vec3 var4_2 = mc.player.getDeltaMovement();
               double var5 = mc.options.keyJump.isDown() ? 0.8 : (mc.options.keyShift.isDown() ? -0.8 : var4_2.y);
               mc.player.setDeltaMovement(var4_2.x, var5, var4_2.z);
               MovementUtil.setSpeed(0.22F);
            } else {
               for (int var4 = 0; var4 < this.packetCount.get(); var4++) {
                  mc.getConnection().send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, var3, Direction.UP));
               }
            }
         }
      }
   }

   private void onStuckInBlock(StuckInBlockEvent var1) {
      if (this.full.get() && var1.getEntity() == mc.player && var1.getBlockState().is(Blocks.COBWEB)) {
         var1.setCancelled(true);
      }
   }
}
