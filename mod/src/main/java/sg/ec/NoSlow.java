package sg.ec;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class NoSlow extends Module {
   private int intValue;
   private ItemStack offhandItem;
   private InteractionHand targetHand;
   private static final String NO_ITEM_USE_SLOWDOWN = "Убирает замедление при использовании предметов";
   private static final int MAX_PACKET_QUEUE = 256;
   private ItemStack mainHandItem;
   private int intValue2;
   private long stateStartTime;
   private static final String MODE = "Mode";
   private static final String VANILLA = "Vanilla";
   private boolean flag;
   private final ModeSetting mode;
   private static final String FUNTIME_CROSSBOW = "Фантайм арбалет";
   private static final String SPOOKY_TX_SWAP_LONG = "SpookyTxSwapLong";
   private int desyncTicks;
   private boolean pulseToggle;
   private static final String NO_SLOW = "No Slow";
   private static final String SPOOKYGRIMPULSE = "SpookyGrimPulse";
   private final Queue<ServerboundPongPacket> queue;
   private static final String REALLYWORLD = "ReallyWorld";
   private boolean sendingPacket;
   private NoSlow.NoSlowState state;

   private ServerboundPlayerActionPacket createSwapPacket() {
      return new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN);
   }

   private void abortSequence() {
      NoSlow.NoSlowState var1 = this.state;
      if (var1 == NoSlow.NoSlowState.IDLE && this.queue.isEmpty()) {
         this.syncUseKey();
      } else {
         boolean var2 = var1 == NoSlow.NoSlowState.WAITING_SLOT || var1 == NoSlow.NoSlowState.USING_ITEM;

         ServerboundPongPacket var3;
         while ((var3 = this.queue.poll()) != null) {
            this.sendPacket(var3);
         }

         if (var2) {
            this.sendPacket(this.createSwapPacket());
         }

         this.resetState();
         this.syncUseKey();
      }
   }

   private void sendPacket(Packet<?> var1) {
      if (mc.getConnection() != null) {
         this.sendingPacket = true;

         try {
            mc.getConnection().send(var1);
         } finally {
            this.sendingPacket = false;
         }
      }
   }

   public void onNoSlow(NoSlowEvent var1) {
      if (mc.player != null && !mc.player.isFallFlying() && this.isUsingSlowableItem()) {
         if (this.mode.isMode(SPOOKYGRIMPULSE)) {
            if (this.pulseToggle) {
               var1.setCancelled(true);
            }
         } else if (this.mode.isMode(SPOOKY_TX_SWAP_LONG)) {
            if (this.state == NoSlow.NoSlowState.USING_ITEM && mc.player.getUsedItemHand() == this.targetHand) {
               mc.player.setSprinting(true);
               var1.setCancelled(true);
            }
         } else if (this.mode.isMode(VANILLA)) {
            var1.setCancelled(true);
         } else if (this.mode.isMode(FUNTIME_CROSSBOW) && mc.player.getUseItem().is(Items.CROSSBOW)) {
            var1.setCancelled(true);
         } else {
            int var2 = mc.player.onGround() ? 3 : 2;
            if (this.intValue2 >= var2) {
               var1.setCancelled(true);
               this.intValue2 = 0;
            }
         }
      }
   }

   public NoSlow() {
      super(NO_SLOW, NO_ITEM_USE_SLOWDOWN, Category.Movement);
      this.mode = new ModeSetting(MODE, FUNTIME_CROSSBOW, FUNTIME_CROSSBOW, VANILLA, REALLYWORLD, SPOOKY_TX_SWAP_LONG, SPOOKYGRIMPULSE);
      this.queue = new ConcurrentLinkedQueue<>();
      this.state = NoSlow.NoSlowState.IDLE;
      this.targetHand = InteractionHand.OFF_HAND;
      this.offhandItem = ItemStack.EMPTY;
      this.mainHandItem = ItemStack.EMPTY;
      this.intValue = -1;
      EventBus.subscribe(this, NoSlowEvent.class, this::onNoSlow);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      this.addSettings(this.mode);
   }

   @Override
   public void onDisable() {
      this.pulseToggle = false;
      this.abortSequence();
      this.flag = false;
      super.onDisable();
   }

   private boolean isUseKeyDown() {
      if (mc.options != null && mc.getWindow() != null) {
         Key var1 = InputConstants.getKey(mc.options.keyUse.saveString());
         return var1.getType() == Type.MOUSE
            ? GLFW.glfwGetMouseButton(mc.getWindow().handle(), var1.getValue()) == 1
            : InputConstants.isKeyDown(mc.getWindow(), var1.getValue());
      } else {
         return false;
      }
   }

   public void onPacket(PacketDirectionEvent var1) {
      if (!this.sendingPacket && this.state != NoSlow.NoSlowState.IDLE) {
         Packet<?> var2 = var1.getPacket();
         if (var1.isReceive() && var2 instanceof ClientboundPlayerPositionPacket) {
            this.flag = true;
            this.abortSequence();
         } else if (var1.isSend() && var2 instanceof ServerboundPongPacket var3) {
            var1.setCancelled(true);
            this.queue.add(var3);
            if (this.queue.size() > 256) {
               this.flag = true;
               this.abortSequence();
            } else {
               if (this.state == NoSlow.NoSlowState.WAITING_PONG) {
                  this.state = NoSlow.NoSlowState.WAITING_SLOT;
                  this.sendPacket(this.createSwapPacket());
               }
            }
         } else {
            if (var1.isSend()
               && var2 instanceof ServerboundPlayerActionPacket var3_2
               && var3_2.getAction() == Action.RELEASE_USE_ITEM
               && this.state == NoSlow.NoSlowState.USING_ITEM) {
               var1.setCancelled(true);
               this.sendPacket(var3_2);
               this.abortSequence();
            }
         }
      }
   }

   private boolean isSlowableItem(ItemStack var1) {
      ItemUseAnimation var2 = var1.getUseAnimation();
      return var2 == ItemUseAnimation.EAT || var2 == ItemUseAnimation.DRINK || var1.is(Items.BOW) || var1.is(Items.CROSSBOW) || var1.is(Items.TRIDENT);
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.mode.isMode(SPOOKYGRIMPULSE)) {
         if (this.state != NoSlow.NoSlowState.IDLE || !this.queue.isEmpty()) {
            this.abortSequence();
         }

         this.intValue2 = 0;
         if (this.isUsingSlowableItem()) {
            this.pulseToggle = !this.pulseToggle;
         } else {
            this.pulseToggle = false;
         }
      } else {
         this.pulseToggle = false;
         if (this.mode.isMode(SPOOKY_TX_SWAP_LONG)) {
            this.intValue2 = 0;
            this.tickSwapSequence();
         } else {
            if (this.state != NoSlow.NoSlowState.IDLE || !this.queue.isEmpty()) {
               this.abortSequence();
            }

            if (this.mode.isMode(REALLYWORLD) && mc.player != null && !mc.player.isFallFlying()) {
               if (mc.player.isUsingItem()) {
                  this.intValue2++;
               } else {
                  this.intValue2 = 0;
               }
            } else {
               this.intValue2 = 0;
            }
         }
      }
   }

   private void tickSwapSequence() {
      if (mc.player == null || mc.getConnection() == null || mc.gameMode == null) {
         this.resetState();
      } else if (this.state != NoSlow.NoSlowState.IDLE) {
         long var1 = System.currentTimeMillis() - this.stateStartTime;
         if ((this.state == NoSlow.NoSlowState.WAITING_PONG || this.state == NoSlow.NoSlowState.WAITING_SLOT) && var1 > 1500L) {
            this.flag = true;
            this.abortSequence();
         } else if (var1 > 5000L) {
            this.flag = true;
            this.abortSequence();
         } else if (this.state == NoSlow.NoSlowState.WAITING_SLOT) {
            if (mc.player.getInventory().getSelectedSlot() == this.intValue
               && ItemStack.matches(mc.player.getMainHandItem(), this.mainHandItem)
               && ItemStack.matches(mc.player.getOffhandItem(), this.offhandItem)) {
               if (!this.isUseKeyDown() || mc.gui.screen() != null) {
                  this.flag = true;
                  this.abortSequence();
                  return;
               }

               mc.player.stopUsingItem();
               mc.gameMode.useItem(mc.player, this.targetHand);
               if (!this.isUsingSlowableItem() || mc.player.getUsedItemHand() != this.targetHand) {
                  this.flag = true;
                  this.abortSequence();
                  return;
               }

               this.state = NoSlow.NoSlowState.USING_ITEM;
               this.desyncTicks = 0;
               mc.options.keyUse.setDown(true);
            }
         } else if (this.state == NoSlow.NoSlowState.USING_ITEM) {
            mc.player.setSprinting(true);
            if (this.isUsingSlowableItem() && mc.player.getUsedItemHand() == this.targetHand) {
               this.desyncTicks = 0;
            } else if (++this.desyncTicks >= 5) {
               this.abortSequence();
            }
         }
      } else if (this.flag) {
         if (!this.isUseKeyDown()) {
            this.flag = false;
         }
      } else {
         if (this.isUsingSlowableItem()) {
            this.beginSwapSequence();
         }
      }
   }

   private boolean isUsingSlowableItem() {
      return mc.player != null && mc.player.isUsingItem() && !mc.player.isPassenger() && this.isSlowableItem(mc.player.getUseItem());
   }

   private void resetState() {
      this.queue.clear();
      this.state = NoSlow.NoSlowState.IDLE;
      this.stateStartTime = 0L;
      this.desyncTicks = 0;
      this.targetHand = InteractionHand.OFF_HAND;
      this.offhandItem = ItemStack.EMPTY;
      this.mainHandItem = ItemStack.EMPTY;
      this.intValue = -1;
   }

   private void beginSwapSequence() {
      if (mc.gui.screen() == null && this.isUsingSlowableItem()) {
         this.targetHand = mc.player.getUsedItemHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         this.offhandItem = mc.player.getMainHandItem().copy();
         this.mainHandItem = mc.player.getOffhandItem().copy();
         this.intValue = mc.player.getInventory().getSelectedSlot();
         this.state = NoSlow.NoSlowState.WAITING_PONG;
         this.stateStartTime = System.currentTimeMillis();
         this.desyncTicks = 0;
         this.queue.clear();
         mc.options.keyUse.setDown(false);
      }
   }

   private void syncUseKey() {
      if (mc.options != null) {
         mc.options.keyUse.setDown(this.isUseKeyDown());
      }
   }

   private enum NoSlowState {
      IDLE,
      WAITING_PONG,
      WAITING_SLOT,
      USING_ITEM;
   }
}
