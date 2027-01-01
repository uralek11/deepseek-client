package sg.ec;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import sg.mx.MultiPlayerGameModeMixin;

public class ExpRepairBot implements MinecraftAccess {
   private static final String OPENING_EXPERIENCE_CHEST_S = "opening experience chest %s";
   private static final double radiansToDegreesAlt = 180.0 / Math.PI;
   private static final String REPAIR_ITEM_S_NOT_FOUND_IN_INVENTORY = "repair item %s not found in inventory";
   private static final String EXPERIENCE = "опыт";
   private static final String LOOTING_EXPERIENCE_FROM_CHEST_SLOT_D = "looting experience from chest slot %d";
   private int moveSourceSlot;
   private int selectedSlot;
   private static final String WAITING_FOR_EXPERIENCE_BOTTLES = "waiting for experience bottles";
   private int targetAnarchy;
   private static final String START_ANARCHY_D_ITEM_S = "start anarchy=%d item=%s";
   private static final String FOUND_EXPERIENCE_CHEST_S = "found experience chest %s";
   private final Stopwatch throwTimer;
   private static final String JOINING_TARGET_ANARCHY_D = "joining target anarchy %d";
   private static final String WAITING_FOR_REPAIR_ITEM_IN_OFFHAND = "waiting for repair item in offhand";
   private final Stopwatch containerTimer;
   private static final String EXPERIENCE_CHEST_FOUND_BUT_TOO_FAR_S = "experience chest found but too far: %s";
   private static final String EXPERIENCE_CHEST_EMPTY_CLOSING = "experience chest empty, closing";
   private final Stopwatch joinTimer = new Stopwatch();
   private Item repairItem;
   private static final String STOP = "stop";
   private static final String ITEM_DOES_NOT_NEED_REPAIR = "item does not need repair";
   private static final String MOVING_REPAIR_ITEM_FROM_SLOT_D_TO_OFFHAND = "moving repair item from slot %d to offhand";
   private static final String TAKING_EXPERIENCE_FROM_OPENED_CHEST = "taking experience from opened chest";
   private static final String EXPERIENCE_CHEST_NOT_FOUND = "experience chest not found";
   private static final String MOVING_EXPERIENCE_FROM_INVENTORY_SLOT_D_TO_HOTBA = "moving experience from inventory slot %d to hotbar slot %d";
   private static final String SELECTING_HOTBAR_EXP_SLOT_D = "selecting hotbar exp slot %d";
   private static final String THROWING_EXPERIENCE = "throwing experience";
   private boolean running;
   private static final String FAILED_TO_RAYTRACE_EXPERIENCE_CHEST_S = "failed to raytrace experience chest %s";
   private BlockPos experienceChestPos;

   private BlockHitResult raytrace(BlockPos var1) {
      Vec3 var2 = mc.player.getEyePosition(1.0F);
      Vec3 var3 = Vec3.atCenterOf(var1);
      ClipContext var4 = new ClipContext(var2, var3, Block.OUTLINE, Fluid.NONE, CollisionContext.of(mc.player));
      return mc.level.clip(var4);
   }

   private void finishSlotSwap() {
      if (this.moveSourceSlot != -1 && this.selectedSlot >= 0) {
         this.raytrace(this.moveSourceSlot, this.selectedSlot);
         this.closeContainer();
         this.moveSourceSlot = -1;
      }
   }

   public void raytrace(int var1, Item var2) {
      if (var1 > 0 && var2 != null && var2 != Items.AIR && mc.player != null) {
         this.raytrace(START_ANARCHY_D_ITEM_S, var1, var2);
         this.running = true;
         this.targetAnarchy = var1;
         this.repairItem = var2;
         this.selectedSlot = mc.player.getInventory().getSelectedSlot();
         this.moveSourceSlot = -1;
         this.experienceChestPos = null;
         this.joinTimer.setStartTime(System.currentTimeMillis() - 3000L);
         this.throwTimer.setStartTime(System.currentTimeMillis() - 75L);
         this.containerTimer.setStartTime(System.currentTimeMillis() - 150L);
      }
   }

   private int toInventorySlot(int var1) {
      return var1 < 9 ? var1 + 36 : var1;
   }

   public boolean isRunning() {
      return this.running;
   }

   private boolean ensureRepairItemInOffhand() {
      if (mc.player.getOffhandItem().is(this.repairItem)) {
         return true;
      } else {
         int var1 = this.useBlock(this.repairItem);
         if (var1 == -1) {
            this.raytrace(REPAIR_ITEM_S_NOT_FOUND_IN_INVENTORY, this.repairItem);
            return false;
         } else {
            this.raytrace(MOVING_REPAIR_ITEM_FROM_SLOT_D_TO_OFFHAND, var1);
            this.swapToOffhand(var1);
            return mc.player.getOffhandItem().is(this.repairItem);
         }
      }
   }

   private boolean raytrace(ChestMenu var1) {
      if (!this.containerTimer.hasElapsed(150L)) {
         return false;
      }

      int var2 = var1.slots.size() - 36;

      for (int var3 = 0; var3 < var2; var3++) {
         Slot var4 = (Slot)var1.slots.get(var3);
         if (var4 != null) {
            ItemStack var5 = var4.getItem();
            if (!var5.isEmpty() && var5.is(Items.EXPERIENCE_BOTTLE)) {
               this.raytrace(LOOTING_EXPERIENCE_FROM_CHEST_SLOT_D, var4.index);
               mc.gameMode.handleContainerInput(var1.containerId, var4.index, 0, ContainerInput.QUICK_MOVE, mc.player);
               this.containerTimer.reset();
               return false;
            }
         }
      }

      this.raytrace(EXPERIENCE_CHEST_EMPTY_CLOSING);
      mc.player.closeContainer();
      this.containerTimer.reset();
      this.experienceChestPos = null;
      return false;
   }

   private void useBlock(BlockPos var1) {
      BlockHitResult var2 = this.raytrace(var1);
      if (var2 != null && var2.getType() != Type.MISS && var1.equals(var2.getBlockPos())) {
         mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var2);
      } else {
         this.raytrace(FAILED_TO_RAYTRACE_EXPERIENCE_CHEST_S, var1.toString());
      }
   }

   private boolean ensureExperienceInHand() {
      if (mc.player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)) {
         return true;
      }

      if (mc.gui.screen() instanceof AbstractContainerScreen && mc.player.containerMenu instanceof ChestMenu var1_2) {
         this.raytrace(TAKING_EXPERIENCE_FROM_OPENED_CHEST);
         return this.raytrace(var1_2);
      }

      int var1 = this.useBlock(Items.EXPERIENCE_BOTTLE);
      if (var1 != -1) {
         if (var1 < 9) {
            this.raytrace(SELECTING_HOTBAR_EXP_SLOT_D, var1);
            this.selectHotbarSlot(var1);
            return true;
         }

         if (this.selectedSlot < 0) {
            this.selectedSlot = mc.player.getInventory().getSelectedSlot();
         }

         this.moveSourceSlot = var1;
         this.raytrace(MOVING_EXPERIENCE_FROM_INVENTORY_SLOT_D_TO_HOTBA, var1, this.selectedSlot);
         this.raytrace(var1, this.selectedSlot);
         this.selectHotbarSlot(this.selectedSlot);
         return mc.player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE);
      } else if (!this.containerTimer.hasElapsed(150L)) {
         return false;
      } else {
         BlockPos var2 = this.raytrace();
         if (var2 == null) {
            this.raytrace(EXPERIENCE_CHEST_NOT_FOUND);
            return false;
         } else {
            this.experienceChestPos = var2;
            if (mc.player.blockPosition().distSqr(var2) > 3.0) {
               this.raytrace(EXPERIENCE_CHEST_FOUND_BUT_TOO_FAR_S, var2.toString());
               return false;
            } else {
               this.lookAt(var2);
               this.raytrace(OPENING_EXPERIENCE_CHEST_S, var2.toString());
               this.useBlock(var2);
               this.containerTimer.reset();
               return false;
            }
         }
      }
   }

   public void stop() {
      if (mc.player != null && mc.gameMode != null) {
         this.finishSlotSwap();
         this.restoreOffhand();
         if (this.selectedSlot >= 0) {
            this.selectHotbarSlot(this.selectedSlot);
         }
      }

      this.raytrace(STOP);
      this.running = false;
      this.targetAnarchy = -1;
      this.repairItem = Items.AIR;
      this.selectedSlot = -1;
      this.moveSourceSlot = -1;
      this.experienceChestPos = null;
   }

   private int useBlock(Item var1) {
      for (int var2 = 0; var2 < 36; var2++) {
         if (mc.player.getInventory().getItem(var2).is(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private void selectHotbarSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private void restoreOffhand() {
      if (this.selectedSlot >= 0 && mc.player.getOffhandItem().is(this.repairItem)) {
         this.swapToOffhand(this.selectedSlot);
      }
   }

   private boolean raytrace(SignBlockEntity var1) {
      String var2 = var1.getFrontText().getMessage(0, false).getString().toLowerCase();
      String var3 = var1.getFrontText().getMessage(1, false).getString().toLowerCase();
      String var4 = var1.getFrontText().getMessage(2, false).getString().toLowerCase();
      String var5 = var1.getFrontText().getMessage(3, false).getString().toLowerCase();
      return var2.contains(EXPERIENCE) || var3.contains(EXPERIENCE) || var4.contains(EXPERIENCE) || var5.contains(EXPERIENCE);
   }

   private BlockPos raytrace() {
      BlockPos var1 = mc.player.blockPosition();
      BlockPos var2 = null;
      double var3 = Double.MAX_VALUE;

      for (BlockPos var6 : BlockPos.betweenClosed(var1.offset(-12, -12, -12), var1.offset(12, 12, 12))) {
         if (mc.level.hasChunkAt(var6) && mc.level.getBlockEntity(var6) instanceof SignBlockEntity var8 && this.raytrace(var8)) {
            for (Direction var12 : Direction.values()) {
               BlockPos var13 = var6.relative(var12);
               if (mc.level.getBlockState(var13).is(Blocks.CHEST) || mc.level.getBlockState(var13).is(Blocks.TRAPPED_CHEST)) {
                  double var14 = var13.distSqr(var1);
                  if (var14 < var3) {
                     var3 = var14;
                     var2 = var13.immutable();
                  }
               }
            }
         }
      }

      if (var2 != null) {
         this.raytrace(FOUND_EXPERIENCE_CHEST_S, var2.toString());
      }

      return var2;
   }

   private void raytrace(String var1, Object... var2) {
      ChatUtil.sendPrefixedMessage("[AutoFix Debug] " + var1, var2);
   }

   private void raytrace(int var1, int var2) {
      mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, this.toInventorySlot(var1), var2, ContainerInput.SWAP, mc.player);
      this.closeContainer();
   }

   private boolean isOffhandItemDamaged() {
      ItemStack var1 = mc.player.getOffhandItem();
      return !var1.isEmpty() && var1.isDamageableItem() ? var1.isDamaged() : false;
   }

   private void lookAt(BlockPos var1) {
      Vec3 var2 = mc.player.getEyePosition(1.0F);
      Vec3 var3 = Vec3.atCenterOf(var1);
      double var4 = var3.x - var2.x;
      double var6 = var3.y - var2.y;
      double var8 = var3.z - var2.z;
      float var10 = (float)(Mth.atan2(var8, var4) * radiansToDegreesAlt) - 90.0F;
      float var11 = (float)(-(Mth.atan2(var6, Mth.sqrt((float)(var4 * var4 + var8 * var8))) * (180.0 / Math.PI)));
      this.getRotationManager().rotateTo(new Angle(var10, var11), 180.0F, 5);
   }

   private void closeContainer() {
      mc.getConnection().send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
   }

   public ExpRepairBot() {
      this.throwTimer = new Stopwatch();
      this.containerTimer = new Stopwatch();
      this.targetAnarchy = -1;
      this.repairItem = Items.AIR;
      this.selectedSlot = -1;
      this.moveSourceSlot = -1;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.running && mc.player != null && mc.gameMode != null && mc.player.connection != null) {
         if (AnarchyModeHelper.getCurrentAnarchy() != this.targetAnarchy) {
            if (this.joinTimer.hasElapsed(3000L)) {
               this.raytrace(JOINING_TARGET_ANARCHY_D, this.targetAnarchy);
               AnarchyModeHelper.switchToAnarchy(this.targetAnarchy);
               this.joinTimer.reset();
            }
         } else if (!this.ensureRepairItemInOffhand()) {
            this.raytrace(WAITING_FOR_REPAIR_ITEM_IN_OFFHAND);
         } else if (!this.isOffhandItemDamaged()) {
            this.raytrace(ITEM_DOES_NOT_NEED_REPAIR);
         } else if (!this.ensureExperienceInHand()) {
            this.raytrace(WAITING_FOR_EXPERIENCE_BOTTLES);
         } else {
            mc.player.setXRot(90.0F);
            if (this.throwTimer.hasElapsed(75L)) {
               this.raytrace(THROWING_EXPERIENCE);
               InteractionHelper.useItemFromInventory(InteractionHand.MAIN_HAND);
               this.throwTimer.reset();
            }
         }
      }
   }

   private void swapToOffhand(int var1) {
      mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, this.toInventorySlot(var1), 40, ContainerInput.SWAP, mc.player);
      this.closeContainer();
   }
}
