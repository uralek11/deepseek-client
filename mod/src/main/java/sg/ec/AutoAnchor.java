package sg.ec;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoAnchor extends Module {
   private final List<BlockPos> completedAnchors;
   private long lastInsertTime;
   private final NumberSetting maxInserts;
   private boolean pendingSlotRestore;
   private final NumberSetting radiusSetting;
   private BlockPos currentTarget;
   private boolean pendingActivation;
   private static final String AUTO_ANCHOR = "Auto Anchor";
   private static final String AUTO_GLOWSTONE_ANCHOR = "Автоматически вставляет светокамень в якоря";
   private int insertCount;
   private static final String RADIUS_SETTING = "Радиус";
   private BlockPos anchorToActivate;
   private static final String MAX_INSERTS = "Макс. вставок";
   private final NumberSetting speed;
   private final Set<BlockPos> knownAnchors;
   private int previousSlot;
   private int inventorySlot;
   private static final String SPEED = "Скорость";

   private boolean isValidAnchor(BlockPos var1) {
      return this.knownAnchors.contains(var1) && mc.level.getBlockState(var1).is(Blocks.RESPAWN_ANCHOR)
         ? !this.completedAnchors.contains(var1)
            && mc.player.distanceToSqr(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5) < this.radiusSetting.get() * this.radiusSetting.get()
         : false;
   }

   private BlockPos findNearestAnchor() {
      double var1 = this.radiusSetting.get().floatValue();
      BlockPos var3 = null;
      double var4 = var1 * var1;

      for (BlockPos var7 : this.knownAnchors) {
         if (this.isValidAnchor(var7)) {
            double var8 = mc.player.distanceToSqr(Vec3.atCenterOf(var7));
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }
      }

      return var3;
   }

   private boolean canInsertSafely(BlockPos var1) {
      AutoTotem var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AutoTotem.class);
      return var2 == null || var2.shouldAllowAnchorUse(var1);
   }

   private void insertGlowstone(BlockPos var1, int var2) {
      Vec3 var3 = mc.player.getEyePosition(1.0F);
      Vec3 var4 = CollisionHelper.clampToBox(var3, new AABB(var1));
      Vec3 var5 = var4.subtract(var3);
      float var6 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var5.z, var5.x)) - 90.0);
      float var7 = (float)(-Math.toDegrees(Math.atan2(var5.y, Math.hypot(var5.x, var5.z))));
      this.getRotationManager().rotateTo(new Angle(var6, var7), 180.0F, 7);
      this.previousSlot = mc.player.getInventory().getSelectedSlot();
      if (var2 < 9) {
         mc.player.getInventory().setSelectedSlot(var2);
      } else {
         InteractionHelper.moveStackToSlot(var2, this.previousSlot);
         this.inventorySlot = var2;
         mc.player.getInventory().setSelectedSlot(this.previousSlot);
      }

      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      var5 = var5.scale(-1.0);
      mc.gameMode
         .useItemOn(
            mc.player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(var4, Direction.getApproximateNearest((float)var5.x, (float)var5.y, (float)var5.z), var1, false)
         );
      mc.player.swing(InteractionHand.MAIN_HAND);
      this.insertCount++;
      DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil().placeBlock(var1);
      DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil().markSwing();
      this.lastInsertTime = System.currentTimeMillis();
      this.pendingSlotRestore = true;
      if (this.insertCount >= this.maxInserts.get()) {
         this.pendingActivation = true;
         this.anchorToActivate = this.currentTarget;
         this.completedAnchors.add(this.currentTarget);
         this.currentTarget = null;
         this.insertCount = 0;
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null && mc.gameMode != null && this.previousSlot != -1) {
         if (this.inventorySlot != -1 && mc.player.containerMenu == mc.player.inventoryMenu) {
            InteractionHelper.moveStackToSlot(this.inventorySlot, this.previousSlot);
         }

         mc.player.getInventory().setSelectedSlot(this.previousSlot);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      this.resetState();
      super.onDisable();
   }

   private void onBlockUpdate(BlockUpdateEvent var1) {
      if (!var1.getNewState().is(Blocks.RESPAWN_ANCHOR)) {
         this.removeAnchor(var1.getPos());
      }
   }

   public AutoAnchor() {
      super(AUTO_ANCHOR, AUTO_GLOWSTONE_ANCHOR, Category.Combat);
      this.speed = new NumberSetting(SPEED, 10.0F, 1.0F, 50.0F, 1.0F);
      this.maxInserts = new NumberSetting(MAX_INSERTS, 4.0F, 1.0F, 10.0F, 1.0F);
      this.radiusSetting = new NumberSetting(RADIUS_SETTING, 5.0F, 1.0F, 10.0F, 0.5F);
      this.completedAnchors = new ArrayList<>();
      this.knownAnchors = new HashSet<>();
      this.currentTarget = null;
      this.insertCount = 0;
      this.lastInsertTime = 0L;
      this.previousSlot = -1;
      this.inventorySlot = -1;
      this.pendingSlotRestore = false;
      this.pendingActivation = false;
      this.anchorToActivate = null;
      EventBus.subscribe(this, BlockPlaceEvent.class, this::insertGlowstone);
      EventBus.subscribe(this, BlockUpdateEvent.class, this::onBlockUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.speed, this.maxInserts, this.radiusSetting);
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player == null || mc.level == null || mc.gameMode == null) {
         this.resetState();
      } else if (mc.gui.screen() == null && mc.player.containerMenu == mc.player.inventoryMenu) {
         if (this.pendingSlotRestore) {
            this.pendingSlotRestore = false;
            if (this.previousSlot != -1) {
               if (this.inventorySlot != -1) {
                  InteractionHelper.moveStackToSlot(this.inventorySlot, this.previousSlot);
                  this.inventorySlot = -1;
               }

               mc.player.getInventory().setSelectedSlot(this.previousSlot);
               ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               this.previousSlot = -1;
            }
         } else if (!mc.player.isUsingItem()) {
            this.knownAnchors.removeIf(var0 -> !mc.level.getBlockState(var0).is(Blocks.RESPAWN_ANCHOR));
            this.completedAnchors.removeIf(var1x -> !this.knownAnchors.contains(var1x));
            if (this.pendingActivation && this.anchorToActivate != null) {
               if (this.knownAnchors.contains(this.anchorToActivate)
                  && mc.level.getBlockState(this.anchorToActivate).is(Blocks.RESPAWN_ANCHOR)
                  && mc.player.distanceToSqr(Vec3.atCenterOf(this.anchorToActivate)) < this.radiusSetting.get() * this.radiusSetting.get()) {
                  if (!this.canInsertSafely(this.anchorToActivate)) {
                     return;
                  }

                  this.findNearestAnchor(this.anchorToActivate);
               }

               this.pendingActivation = false;
               this.anchorToActivate = null;
            } else {
               long var2 = System.currentTimeMillis();
               long var4 = (long)(1000.0F / this.speed.get());
               if (var2 - this.lastInsertTime >= var4) {
                  int var6 = InteractionHelper.findItemSlot(Items.GLOWSTONE);
                  if (var6 != -1) {
                     if (this.currentTarget == null || !this.isValidAnchor(this.currentTarget)) {
                        this.insertCount = 0;
                        this.currentTarget = this.findNearestAnchor();
                     }

                     if (this.currentTarget != null) {
                        if (!this.canInsertSafely(this.currentTarget)) {
                           return;
                        }

                        this.insertGlowstone(this.currentTarget, var6);
                     }
                  }
               }
            }
         }
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   @Override
   public void onEnable() {
      this.resetState();
      super.onEnable();
   }

   private void insertGlowstone(BlockPlaceEvent var1) {
      if (var1.getBlockState().is(Blocks.RESPAWN_ANCHOR)) {
         this.removeAnchor(var1.getPos());
         this.knownAnchors.add(var1.getPos().immutable());
      }
   }

   private void findNearestAnchor(BlockPos var1) {
      int var2 = mc.player.getInventory().getSelectedSlot();
      int var3 = var2;
      if (mc.player.getMainHandItem().is(Items.GLOWSTONE)) {
         var3 = -1;

         for (int var4 = 0; var4 < 9; var4++) {
            if (!mc.player.getInventory().getItem(var4).is(Items.GLOWSTONE)) {
               var3 = var4;
               break;
            }
         }

         if (var3 < 0) {
            return;
         }

         mc.player.getInventory().setSelectedSlot(var3);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      Vec3 var4_2 = mc.player.getEyePosition(1.0F);
      Vec3 var5 = CollisionHelper.clampToBox(var4_2, new AABB(var1));
      Vec3 var6 = var5.subtract(var4_2);
      float var7 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var6.z, var6.x)) - 90.0);
      float var8 = (float)(-Math.toDegrees(Math.atan2(var6.y, Math.hypot(var6.x, var6.z))));
      this.getRotationManager().rotateTo(new Angle(var7, var8), 180.0F, 7);
      var6 = var6.scale(-1.0);
      mc.gameMode
         .useItemOn(
            mc.player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(var5, Direction.getApproximateNearest((float)var6.x, (float)var6.y, (float)var6.z), var1, false)
         );
      mc.player.swing(InteractionHand.MAIN_HAND);
      if (var3 != var2) {
         mc.player.getInventory().setSelectedSlot(var2);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil().placeBlock(var1);
      DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil().markSwing();
   }

   private void removeAnchor(BlockPos var1) {
      this.knownAnchors.remove(var1);
      this.completedAnchors.remove(var1);
      if (var1.equals(this.currentTarget)) {
         this.currentTarget = null;
         this.insertCount = 0;
      }

      if (var1.equals(this.anchorToActivate)) {
         this.pendingActivation = false;
         this.anchorToActivate = null;
      }
   }

   private void resetState() {
      this.knownAnchors.clear();
      this.completedAnchors.clear();
      this.currentTarget = null;
      this.insertCount = 0;
      this.pendingActivation = false;
      this.anchorToActivate = null;
      this.previousSlot = -1;
      this.pendingSlotRestore = false;
      this.inventorySlot = -1;
      this.lastInsertTime = 0L;
   }
}
