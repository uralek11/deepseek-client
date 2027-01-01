package sg.ec;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class ElytraJump extends Module {
   private int lastFlyAttemptTick;
   private ItemStack savedChestItem;
   private final BooleanSetting elytraAutoSwap;
   private static final String ELYTRA_AUTO_SWAP = "Авто-свап элитры";
   private static final String ELYTRA_JUMP = "Elytra Jump";
   private static final String ELYTRA_AUTO_FLIGHT_DESCRIPTION = "Автоматический взлёт и вертикальная поддержка на элитрах";
   private int swappedSlot;

   public void onWorldLoad(WorldLoadEvent var1) {
      this.swappedSlot = -1;
      this.savedChestItem = ItemStack.EMPTY;
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (this.hasElytraEquipped() && mc.gui.screen() == null && mc.player.onGround()) {
         var1.setJumpPressed(true);
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.getConnection() != null && mc.gui.screen() == null) {
         if (this.elytraAutoSwap.get()
            && !this.hasElytraEquipped()
            && this.swappedSlot == -1
            && mc.player.containerMenu == mc.player.inventoryMenu
            && mc.player.containerMenu.getCarried().isEmpty()) {
            int var2_2 = InteractionHelper.findItemSlot(Items.ELYTRA);
            if (var2_2 >= 0 && var2_2 < 36) {
               this.savedChestItem = mc.player.getItemBySlot(EquipmentSlot.CHEST).copy();
               this.swappedSlot = var2_2;
               InteractionHelper.moveItem(var2_2, 6);
            }
         }

         if (this.hasElytraEquipped() && !mc.player.isInWater() && !mc.player.isInLava() && !mc.player.isPassenger()) {
            if (!mc.player.onGround()
               && !mc.player.isFallFlying()
               && (mc.player.tickCount - this.lastFlyAttemptTick >= 5 || mc.player.tickCount < this.lastFlyAttemptTick)) {
               this.lastFlyAttemptTick = mc.player.tickCount;
               if (mc.player.tryToStartFallFlying()) {
                  mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, Action.START_FALL_FLYING));
               }
            }

            if (mc.player.isFallFlying()) {
               Vec3 var2 = mc.player.getDeltaMovement();
               if ((var2.y > 0.08 || mc.player.fallDistance > 0.1) && Math.abs(var2.x) <= 0.01 && Math.abs(var2.z) <= 0.01) {
                  mc.player.setDeltaMovement(0.0, var2.y + 0.03062, 0.0);
               }
            }
         }
      }
   }

   public boolean canElytraJump() {
      return this.isEnabled() && (this.swappedSlot >= 0 || this.elytraAutoSwap.get());
   }

   private boolean hasElytraEquipped() {
      return mc.player != null && mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
   }

   public ElytraJump() {
      super(ELYTRA_JUMP, ELYTRA_AUTO_FLIGHT_DESCRIPTION, Category.Movement);
      this.elytraAutoSwap = new BooleanSetting(ELYTRA_AUTO_SWAP, false);
      this.swappedSlot = -1;
      this.savedChestItem = ItemStack.EMPTY;
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.elytraAutoSwap);
   }

   @Override
   public void onDisable() {
      if (this.swappedSlot >= 0
         && this.hasElytraEquipped()
         && mc.gameMode != null
         && mc.player.containerMenu == mc.player.inventoryMenu
         && mc.player.containerMenu.getCarried().isEmpty()
         && ItemStack.isSameItemSameComponents(InteractionHelper.getStack(this.swappedSlot), this.savedChestItem)) {
         InteractionHelper.moveItem(this.swappedSlot, 6);
      }

      this.swappedSlot = -1;
      this.savedChestItem = ItemStack.EMPTY;
      super.onDisable();
   }
}
