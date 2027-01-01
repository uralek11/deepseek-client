package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class ClanUpgrade extends Module {
   private BlockPos pendingBreakPos;
   private static final String CLAN_UPGRADE = "Clan Upgrade";
   private boolean walking;
   private BlockPos walkTargetPos;
   private static final String AUTO_CLAN_REDSTONE = "Автоматически прокачивает клан благодаря редстоуну";

   @Override
   public void onEnable() {
      super.onEnable();
      this.walking = true;
      this.walkTargetPos = null;
      if (mc.player != null && mc.level != null) {
         this.walkTargetPos = mc.player.blockPosition().below();
         BlockPos var1 = mc.player.blockPosition();
         if (mc.level.getBlockState(var1).is(Blocks.REDSTONE_WIRE)) {
            this.breakBlockAt(var1);
         }
      }

      this.pendingBreakPos = null;
   }

   @Override
   public void onDisable() {
      this.pendingBreakPos = null;
      this.walkTargetPos = null;
      this.walking = false;
      super.onDisable();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (this.pendingBreakPos != null) {
            this.breakBlockAt(this.pendingBreakPos);
            this.pendingBreakPos = null;
         }

         BlockPos var2 = mc.player.blockPosition();
         BlockPos var3 = var2.below();
         if (!mc.level.getBlockState(var3).isAir()) {
            int var4 = InteractionHelper.findItemSlot(Items.REDSTONE);
            if (var4 != -1) {
               this.selectHotbarSlot(var4);
               if (Blocks.REDSTONE_WIRE.defaultBlockState().canSurvive(mc.level, var2)) {
                  this.placeRedstoneAt(var3);
                  this.pendingBreakPos = var2;
               }
            }
         }
      }
   }

   private void selectHotbarSlot(int var1) {
      if (mc.player != null && mc.gameMode != null) {
         int var2 = mc.player.getInventory().getSelectedSlot();
         if (var1 < 9) {
            if (var2 != var1) {
               mc.player.getInventory().setSelectedSlot(var1);
            }
         } else {
            int var3 = var2;
            InteractionHelper.getItemCount(var1, var3);
            mc.player.getInventory().setSelectedSlot(var3);
         }
      }
   }

   public ClanUpgrade() {
      super(CLAN_UPGRADE, AUTO_CLAN_REDSTONE, Category.Miscellaneous);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
   }

   private float computeAxisSign(boolean var1, boolean var2) {
      if (var1 == var2) {
         return 0.0F;
      } else {
         return var1 ? 1.0F : -1.0F;
      }
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (this.walking && mc.player != null && this.walkTargetPos != null) {
         double var2 = this.walkTargetPos.getX() + 0.5;
         double var4 = this.walkTargetPos.getZ() + 0.5;
         double var6 = var2 - mc.player.getX();
         double var8 = var4 - mc.player.getZ();
         double var10 = Math.hypot(var6, var8);
         if (!(var10 <= 0.05)) {
            float var12 = (float)(Math.toDegrees(Math.atan2(var8, var6)) - 90.0);
            float var13 = Mth.wrapDegrees(var12 - mc.player.getYRot());
            float var14 = (float)Math.toRadians(var13);
            float var15 = Mth.cos(var14);
            float var16 = -Mth.sin(var14);
            float var17 = 0.25F;
            boolean var18 = var15 > var17;
            boolean var19 = var15 < -var17;
            boolean var20 = var16 > var17;
            boolean var21 = var16 < -var17;
            float var22 = this.computeAxisSign(var18, var19);
            float var23 = this.computeAxisSign(var20, var21);
            float var24 = (float)Math.sqrt(var22 * var22 + var23 * var23);
            if (var24 > 1.0E-5F) {
               var22 /= var24;
               var23 /= var24;
            }

            var1.setForwardPressed(var18);
            var1.setBackPressed(var19);
            var1.setLeftPressed(var20);
            var1.setRightPressed(var21);
            var1.setForwardImpulse(var22);
            var1.setStrafeImpulse(var23);
            return;
         }

         this.walking = false;
      }

      var1.setForwardImpulse(0.0F);
      var1.setStrafeImpulse(0.0F);
   }

   private void placeRedstoneAt(BlockPos var1) {
      if (mc.player != null && mc.gameMode != null) {
         Vec3 var2 = Vec3.atCenterOf(var1).add(0.0, 1.0, 0.0);
         Vec3 var3 = mc.player.getEyePosition();
         Angle var4 = Angle.fromVector(var2.subtract(var3));
         float var5 = Math.abs(Mth.wrapDegrees(var4.getYaw() - mc.player.getYRot()));
         float var6 = Math.abs(var4.getPitch() - mc.player.getXRot());
         float var7 = (float)(Math.sin(System.currentTimeMillis() / 1220.0) * (var5 / 8.0F)) + HoverUtil.randomFloat(-0.1F, 0.1F);
         float var8 = (float)(Math.sin(System.currentTimeMillis() / 1220.0) * (var6 / 8.0F)) + HoverUtil.randomFloat(-0.1F, 0.1F);
         float var9 = Mth.clamp(88.0F + var8, -90.0F, 90.0F);
         this.getRotationManager().rotateTo(new Angle(var7, var9), 240.0F);
         if (!(Math.abs(mc.player.getXRot() - var9) > 0.1F)) {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var2, Direction.UP, var1, false));
            mc.player.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   private void breakBlockAt(BlockPos var1) {
      if (mc.gameMode != null) {
         mc.gameMode.startDestroyBlock(var1, Direction.UP);
         mc.gameMode.stopDestroyBlock();
      }
   }
}
