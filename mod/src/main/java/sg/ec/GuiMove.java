package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class GuiMove extends Module {
   private static final String SPOOKYTIME = "SpookyTime";
   private boolean closePending;
   private int lastClickSlot;
   private final List<ServerboundContainerClickPacket> queuedClicks;
   private static final String VANILLA = "Vanilla";
   private boolean sendingInternalClick;
   private int closeDelayTicks;
   private int resendDelayTicks;
   private static final String GRIM = "Grim";
   private static final String GUI_MOVE = "Gui Move";
   private boolean resendQueuedClicks;
   private int sendCooldownTicks;
   private static final String MODE = "Режим";
   private boolean clickForwarded;
   private int containerIdToClose;
   private static final String INVENTORY_MOVE = "Движение с открытым инвентарём";
   private final ModeSetting mode;

   public GuiMove() {
      super(GUI_MOVE, INVENTORY_MOVE, Category.Movement);
      this.mode = new ModeSetting(MODE, GRIM, VANILLA, GRIM, SPOOKYTIME);
      this.queuedClicks = new ArrayList<>();
      this.lastClickSlot = -1;
      EventBus.subscribe(this, ContainerClickEvent.class, this::onContainerClick);
      EventBus.subscribe(this, CloseContainerEvent.class, this::onContainerClick);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.mode);
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (this.usesClickQueueMode() && this.sendCooldownTicks > 0) {
         var1.setForwardImpulse(0.0F);
         var1.setStrafeImpulse(0.0F);
         var1.setJumpPressed(false);
         var1.setSneakPressed(false);
      } else if (!this.mode.isMode(SPOOKYTIME) || this.closeDelayTicks <= 0 && this.resendDelayTicks <= 0 && !this.resendQueuedClicks) {
         if (this.usesClickQueueMode() && mc.gui.screen() instanceof InventoryScreen && mc.player != null) {
            if (!this.queuedClicks.isEmpty() || this.closePending) {
               return;
            }

            ItemStack var2 = mc.player.containerMenu.getCarried();
            boolean var3 = var1.getForwardImpulse() != 0.0F || var1.getStrafeImpulse() != 0.0F || var1.isJumpPressed() || MovementUtil.hasMovementInput();
            if (var2.isEmpty()) {
               this.clickForwarded = false;
               return;
            }

            if (!var3) {
               return;
            }

            var1.setForwardImpulse(0.0F);
            var1.setStrafeImpulse(0.0F);
            var1.setJumpPressed(false);
            var1.setSneakPressed(false);
            if (this.clickForwarded) {
               return;
            }

            if (this.lastClickSlot < 0) {
               return;
            }

            this.clickForwarded = true;
            this.sendingInternalClick = true;
            mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, this.lastClickSlot, 0, ContainerInput.PICKUP, mc.player);
            mc.getConnection().send(new ServerboundContainerClosePacket(this.containerIdToClose));
            this.sendingInternalClick = false;
         }
      } else {
         var1.setForwardImpulse(0.0F);
         var1.setStrafeImpulse(0.0F);
         var1.setJumpPressed(false);
         var1.setSneakPressed(false);
      }
   }

   private boolean usesClickQueueMode() {
      return this.mode.isMode(GRIM) || this.mode.isMode(SPOOKYTIME);
   }

   public void onContainerClick(ContainerClickEvent var1) {
      if (!this.sendingInternalClick && this.usesClickQueueMode() && mc.gui.screen() instanceof InventoryScreen) {
         ServerboundContainerClickPacket var2 = var1.getPacket();
         if (var2 != null) {
            if (!this.hasPendingState()) {
               if (var2.containerInput() == ContainerInput.PICKUP && var2.slotNum() >= 0) {
                  this.lastClickSlot = var2.slotNum();
                  this.clickForwarded = false;
               }
            } else {
               this.queuedClicks.add(var2);
               var1.setCancelled(true);
            }
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.mode.isMode(SPOOKYTIME) && this.closePending) {
         if (this.closeDelayTicks > 0) {
            this.closeDelayTicks--;
         } else if (!this.resendQueuedClicks) {
            if (this.resendDelayTicks > 0) {
               this.resendDelayTicks--;
            } else {
               if (mc.player != null && mc.getConnection() != null) {
                  mc.getConnection().send(new ServerboundContainerClosePacket(this.containerIdToClose));
               }

               this.closePending = false;
            }
         } else {
            if (mc.player != null && mc.getConnection() != null) {
               for (ServerboundContainerClickPacket var3 : this.queuedClicks) {
                  mc.getConnection().send(var3);
               }

               this.queuedClicks.clear();
            }

            this.resendQueuedClicks = false;
            this.resendDelayTicks = 2;
         }
      } else {
         if (this.sendCooldownTicks > 0) {
            this.sendCooldownTicks--;
         }

         if (mc.gui.screen() instanceof InventoryScreen && !(mc.gui.screen() instanceof ChatScreen) && !(mc.gui.screen() instanceof SignEditScreen)) {
            KeyMapping.setAll();
            mc.options.keyShift.setDown(false);
         }

         if (this.closePending && this.usesClickQueueMode() && this.sendCooldownTicks <= 0) {
            if (mc.player != null && mc.getConnection() != null) {
               for (ServerboundContainerClickPacket var3 : this.queuedClicks) {
                  mc.getConnection().send(var3);
               }

               mc.getConnection().send(new ServerboundContainerClosePacket(this.containerIdToClose));
               this.queuedClicks.clear();
               this.closePending = false;
            } else {
               this.queuedClicks.clear();
               this.closePending = false;
            }
         }
      }
   }

   public boolean isSpookyTimeMode() {
      return this.mode.isMode(SPOOKYTIME);
   }

   public void onContainerClick(CloseContainerEvent var1) {
      if (this.usesClickQueueMode() && mc.gui.screen() instanceof InventoryScreen) {
         if (!this.queuedClicks.isEmpty()) {
            var1.setCancelled(true);
            this.containerIdToClose = var1.getWindowId();
            this.closePending = true;
            if (this.mode.isMode(SPOOKYTIME)) {
               this.closeDelayTicks = 2;
               this.resendDelayTicks = 0;
               this.resendQueuedClicks = true;
               this.sendCooldownTicks = 0;
            } else {
               this.sendCooldownTicks = MovementUtil.hasMovementInput() ? 2 : 0;
            }
         } else {
            if (MovementUtil.hasMovementInput()) {
               var1.setCancelled(true);
            }
         }
      }
   }

   private boolean hasPendingState() {
      return this.sendCooldownTicks > 0
         || this.closePending
         || !this.queuedClicks.isEmpty()
         || MovementUtil.hasMovementInput()
         || this.closeDelayTicks > 0
         || this.resendDelayTicks > 0
         || this.resendQueuedClicks;
   }
}
