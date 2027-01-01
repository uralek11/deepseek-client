package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Spider extends Module {
   private int jumpCount;
   private final ModeSetting mode;
   private static final String MAX_JUMPS = "Максимум прыжков";
   private static final String SPHERE = "Сфера";
   private static final String WALL_CLIMB = "Позволяет лазить по стенам как челпук";
   private static final String MATRIX = "Matrix";
   private static final String FUNTIME = "FunTime";
   private long lastJumpTime;
   private final NumberSetting maxJumps;
   private static final String SPIDER = "Spider";
   private static final String MODE = "Режим";

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (this.mode.isMode(MATRIX)) {
            this.findWallTarget(0.42, 180L);
         } else if (this.mode.isMode(SPHERE)) {
            this.findWallTarget(0.2, 120L);
         } else if (this.mode.isMode(FUNTIME)) {
            if (mc.player.onGround()) {
               this.jumpCount = 0;
            }

            if (!(this.jumpCount >= this.maxJumps.get()) && System.currentTimeMillis() - this.lastJumpTime >= 400L) {
               if (mc.player.horizontalCollision && this.hasMovementInput()) {
                  Item var2 = Blocks.GRANITE.asItem();
                  if (var2 instanceof BlockItem) {
                     int var3 = InteractionHelper.findItemSlot(var2);
                     if (var3 >= 0) {
                        Spider.WallClimbTarget var4 = this.findWallTarget();
                        if (var4 != null && this.findWallTarget(var3, var4)) {
                           this.lastJumpTime = System.currentTimeMillis();
                           if (!mc.player.onGround()) {
                              this.jumpCount++;
                           }

                           Vec3 var5 = mc.player.getDeltaMovement();
                           mc.player.setDeltaMovement(var5.x, this.getJumpVelocity(), var5.z);
                           mc.player.setOnGround(true);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public Spider() {
      super(SPIDER, WALL_CLIMB, Category.Movement);
      this.mode = new ModeSetting(MODE, FUNTIME, FUNTIME, MATRIX, SPHERE);
      this.maxJumps = new NumberSetting(
         MAX_JUMPS, 3.0F, 2.0F, 8.0F, 1.0F, () -> this.mode.isMode(FUNTIME) || this.mode.isMode(MATRIX) || this.mode.isMode(SPHERE)
      );
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.mode, this.maxJumps);
   }

   private Spider.WallClimbTarget findWallTarget() {
      BlockPos var1 = mc.player.blockPosition();
      Direction var2 = Direction.fromYRot(mc.player.getYRot());
      Direction[] var3 = new Direction[]{var2, var2.getOpposite(), var2.getClockWise(), var2.getCounterClockWise()};

      for (Direction var7 : var3) {
         BlockPos var8 = var1.relative(var7);
         BlockState var9 = mc.level.getBlockState(var8);
         if (var9.isSolid()) {
            BlockPos var10 = var8.relative(var7.getOpposite());
            if (mc.level.getBlockState(var10).canBeReplaced()) {
               return new Spider.WallClimbTarget(var8, var7.getOpposite());
            }
         }
      }

      return null;
   }

   private void findWallTarget(double var1, long var3) {
      if (mc.player.onGround()) {
         this.jumpCount = 0;
      }

      if (!(this.jumpCount >= this.maxJumps.get()) && System.currentTimeMillis() - this.lastJumpTime >= var3) {
         if (mc.player.horizontalCollision && this.hasMovementInput()) {
            Vec3 var5 = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(var5.x, var1, var5.z);
            mc.player.setOnGround(true);
            this.jumpCount++;
            this.lastJumpTime = System.currentTimeMillis();
         }
      }
   }

   @Override
   public void onDisable() {
      this.jumpCount = 0;
      this.lastJumpTime = 0L;
      super.onDisable();
   }

   private boolean hasMovementInput() {
      return mc.player.input.keyPresses.forward()
         || mc.player.input.keyPresses.backward()
         || mc.player.input.keyPresses.left()
         || mc.player.input.keyPresses.right();
   }

   private double getJumpVelocity() {
      MobEffectInstance var1 = mc.player.getEffect(MobEffects.JUMP_BOOST);
      return 0.42 + (var1 == null ? 0.0 : 0.1 * (var1.getAmplifier() + 1));
   }

   private boolean findWallTarget(int var1, Spider.WallClimbTarget var2) {
      int var3 = mc.player.getInventory().getSelectedSlot();
      int var4 = var1 < 9 ? var1 : (var3 + 1) % 9;
      if (var1 >= 9) {
         InteractionHelper.moveStackToSlot(var1, var4);
      }

      mc.player.getInventory().setSelectedSlot(var4);
      BlockHitResult var5 = new BlockHitResult(Vec3.atCenterOf(var2.wall()), var2.face(), var2.wall(), false);
      InteractionResult var6 = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var5);
      if (var1 >= 9) {
         InteractionHelper.moveStackToSlot(var1, var4);
      }

      mc.player.getInventory().setSelectedSlot(var3);
      if (var6 instanceof Success var7 && var7.swingSource() == SwingSource.CLIENT) {
         mc.player.swing(InteractionHand.MAIN_HAND);
      }

      return var6.consumesAction();
   }

   private record WallClimbTarget(BlockPos wall, Direction face) {
   }
}
