package sg.mx;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.AhHelper;
import sg.ec.AutoBuy;
import sg.ec.ChatUtil;
import sg.ec.ContainerPacketEvent;
import sg.ec.ContainerRenderEvent;
import sg.ec.EventBus;
import sg.ec.DeepSeekClient;
import sg.ec.SlotClickEvent;
import sg.ec.SlotInteractEvent;
import sg.ec.TooltipEvent;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
   private static final int SLOTS = 36;
   private static final long DELAY = 50L;
   private static final int CHEAPEST_SLOT_COLOR = 1610678016;
   @Shadow
   protected int leftPos;
   @Shadow
   protected int topPos;
   @Shadow
   protected int imageWidth;
   @Shadow
   protected AbstractContainerMenu menu;
   @Shadow
   protected @Nullable Slot hoveredSlot;
   @Unique
   private Button dropBtn;
   @Unique
   private Button stealBtn;
   @Unique
   private Button storeBtn;
   @Unique
   private @Nullable Button invDropBtn;
   @Unique
   private @Nullable Button autoBuyBtn;
   @Unique
   private boolean isCreative;
   @Unique
   private int bulkType;
   @Unique
   private int bulkIdx;
   @Unique
   private int bulkEnd;
   @Unique
   private long bulkNext;
   @Unique
   private @Nullable Item matchItem;
   private static final String DROP_ALL = "Выбросить всё";
   private static final String STEAL_ALL = "Украсть всё";
   private static final String STORE_ALL = "Сложить всё";
   private static final String AUTOBUY_OFF = "Автопокупка: ВЫКЛ";
   private static final String AUTOBUY_ON = "Автопокупка: ВКЛ";
   private static final String SYMBOL_SNOWMAN = "☃";
   private static final String AUCTION = "аукцион";
   private static final String SLOT_INFO = "Слот: idx=%d, containerSlot=%d, containerId=%d, x=%d, y=%d, hasItem=%s";
   private static final String ITEM_EMPTY = "Предмет: <пусто>";
   private static final String ITEM_ID_INFO = "Предмет: %s | id=%s";
   private static final String AMOUNT_TEMPLATE = "Количество: %d/%d, stackable=%s";
   private static final String DURABILITY_INFO = "Прочность: %d/%d, damaged=%s";
   private static final String RARITY_INFO = "Редкость: %s, foil=%s";
   private static final String ITEM_COMPONENTS = "Компоненты: customName=%s, lore=%s, ench=%s, unbreakable=%s, container=%s, customData=%s";
   private static final String CUSTOMDATA_S = "CustomData: %s";
   private static final String ALL_COMPONENTS = "Все компоненты: %s";

   @Shadow
   private @Nullable Slot getHoveredSlot(double var1, double var3) {
      throw new AssertionError();
   }

   @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
   private void renderTooltip(GuiGraphicsExtractor var1, int var2, int var3, CallbackInfo var4) {
      if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
         ItemStack var5 = this.hoveredSlot.getItem();
         TooltipEvent var6 = new TooltipEvent(var1, var5, var2, var3);
         EventBus.post(var6);
         if (var6.isCancelled()) {
            var4.cancel();
         }
      }
   }

   @Inject(method = "extractSlot", at = @At("HEAD"))
   private void ahHelperRenderSlot(GuiGraphicsExtractor var1, Slot var2, int var3, int var4, CallbackInfo var5) {
      if (AhHelper.showCheapest.get() && AhHelper.cheapestSlots.contains(var2.index)) {
         var1.fill(var2.x, var2.y, var2.x + 16, var2.y + 16, 1610678016);
      }
   }

   @Inject(method = "removed", at = @At("HEAD"))
   private void ahHelperOnClose(CallbackInfo var1) {
      AhHelper.cheapestSlots.clear();
   }

   @Inject(
      method = "extractContents",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void renderPre(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      ContainerRenderEvent.ContainerRenderPreEvent var6 = new ContainerRenderEvent.ContainerRenderPreEvent(var1, this.leftPos, this.topPos, this.menu);
      EventBus.post(var6);
      if (var6.isCancelled()) {
         var5.cancel();
      }
   }

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void renderPost(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      EventBus.post(new ContainerRenderEvent.ContainerRenderPostEvent(var1, this.leftPos, this.topPos, this.menu));
      if (this.isAutoBuyEnabled()) {
         this.updateAutoBuyButton();
         if (this.autoBuyBtn != null) {
            this.autoBuyBtn.extractRenderState(var1, var2, var3, var4);
         }
      }

      if (!this.isCreative && this.invDropBtn == null && !this.isFuntimeAuction()) {
         this.updateContainerButtons();
         this.dropBtn.extractRenderState(var1, var2, var3, var4);
         this.stealBtn.extractRenderState(var1, var2, var3, var4);
         this.storeBtn.extractRenderState(var1, var2, var3, var4);
      }
   }

   @Inject(method = "extractContents", at = @At("TAIL"))
   private void renderContentsTail(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      EventBus.post(ContainerPacketEvent.tick(this.menu.containerId, this.menu));
      this.tickBulk();
      if (this.invDropBtn != null) {
         this.invDropBtn.active = this.hasPlayerItems();
         this.invDropBtn.extractRenderState(var1, var2, var3, var4);
      }
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void init(CallbackInfo var1) {
      this.isCreative = ((Object) this) instanceof CreativeModeInventoryScreen;
      boolean var2 = !this.isCreative && ((Object) this) instanceof InventoryScreen;
      int var3 = this.leftPos + this.imageWidth + 6;
      int var4 = this.topPos + 8;
      this.dropBtn = Button.builder(Component.literal(DROP_ALL), var1x -> this.startBulk(1)).bounds(var3, var4, 90, 20).build();
      this.stealBtn = Button.builder(Component.literal(STEAL_ALL), var1x -> this.startBulk(2)).bounds(var3, var4 + 24, 90, 20).build();
      this.storeBtn = Button.builder(Component.literal(STORE_ALL), var1x -> this.startBulk(3)).bounds(var3, var4 + 48, 90, 20).build();
      this.autoBuyBtn = Button.builder(Component.literal(AUTOBUY_OFF), var1x -> {
         AutoBuy var2x = this.getAutoBuyModule();
         if (var2x != null) {
            var2x.setPaused(!var2x.isPaused());
         }
      }).bounds(this.leftPos + (this.imageWidth - 90) / 2, Math.max(2, this.topPos - 22), 90, 20).build();
      if (var2) {
         int var5 = 90;
         int var6 = 20;
         this.invDropBtn = Button.builder(Component.literal(DROP_ALL), var1x -> this.startInventoryDrop())
            .bounds(this.leftPos + (this.imageWidth - var5) / 2, Math.max(2, this.topPos - var6 - 2), var5, var6)
            .build();
      } else {
         this.invDropBtn = null;
      }
   }

   @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
   private void slotClicked(Slot var1, int var2, int var3, ContainerInput var4, CallbackInfo var5) {
      SlotInteractEvent var6 = new SlotInteractEvent(var1, var2, var3, var4);
      EventBus.post(var6);
      if (var6.isCancelled()) {
         var5.cancel();
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void mouseClicked(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this.isCreative) {
         this.fireEvent(var1, SlotClickEvent.SlotClickType.CLICK, var3);
      } else {
         if (var1.button() == 2) {
            Slot var4 = this.getHoveredSlot(var1.x(), var1.y());
            if (var4 != null) {
               this.printSlotDebugInfo(var4);
               var3.setReturnValue(true);
               return;
            }
         }

         if (var1.button() == 0) {
            if (this.autoBuyBtn != null && this.isAutoBuyEnabled() && this.autoBuyBtn.mouseClicked(var1, var2)) {
               var3.setReturnValue(true);
               return;
            }

            if (this.invDropBtn != null) {
               if (this.invDropBtn.mouseClicked(var1, var2)) {
                  var3.setReturnValue(true);
                  return;
               }
            } else if (!this.isFuntimeAuction()) {
               if (this.dropBtn.mouseClicked(var1, var2)) {
                  var3.setReturnValue(true);
                  return;
               }

               if (this.stealBtn.mouseClicked(var1, var2)) {
                  var3.setReturnValue(true);
                  return;
               }

               if (this.storeBtn.mouseClicked(var1, var2)) {
                  var3.setReturnValue(true);
                  return;
               }
            }
         }

         this.fireEvent(var1, SlotClickEvent.SlotClickType.CLICK, var3);
      }
   }

   @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
   private void mouseDragged(MouseButtonEvent var1, double var2, double var4, CallbackInfoReturnable<Boolean> var6) {
      this.fireEvent(var1, SlotClickEvent.SlotClickType.DRAG, var6);
   }

   @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
   private void mouseReleased(MouseButtonEvent var1, CallbackInfoReturnable<Boolean> var2) {
      this.fireEvent(var1, SlotClickEvent.SlotClickType.RELEASE, var2);
   }

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   private void keyPressed(KeyEvent var1, CallbackInfoReturnable<Boolean> var2) {
      if (!this.isCreative) {
         if (var1.key() == 81 && var1.hasControlDown() && var1.hasShiftDown() && this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            int var3 = Math.max(0, this.menu.slots.size() - 36);
            this.matchItem = this.hoveredSlot.getItem().getItem();
            this.bulkType = 4;
            this.bulkNext = 0L;
            this.bulkIdx = 0;
            this.bulkEnd = this.invDropBtn != null ? this.menu.slots.size() : var3;
            var2.setReturnValue(true);
         }
      }
   }

   @Unique
   private void fireEvent(MouseButtonEvent var1, SlotClickEvent.SlotClickType var2, CallbackInfoReturnable<Boolean> var3) {
      Slot var4 = this.getHoveredSlot(var1.x(), var1.y());
      SlotClickEvent var5 = new SlotClickEvent(var4, var4 != null ? var4.index : -1, var1.button(), var1.hasShiftDown(), var2, this.menu);
      EventBus.post(var5);
      if (var5.isCancelled()) {
         var3.setReturnValue(true);
      }
   }

   @Unique
   private void startInventoryDrop() {
      this.bulkType = 5;
      this.bulkNext = 0L;
      this.bulkIdx = 0;
      this.bulkEnd = this.menu.slots.size();
   }

   @Unique
   private boolean hasPlayerItems() {
      Minecraft var1 = Minecraft.getInstance();

      for (Slot var3 : this.menu.slots) {
         if (var3.container == var1.player.getInventory() && var3.hasItem()) {
            return true;
         }
      }

      return false;
   }

   @Unique
   private void updateContainerButtons() {
      int var1 = Math.max(0, this.menu.slots.size() - 36);
      boolean var2 = false;
      boolean var3 = false;

      for (int var4 = 0; var4 < var1 && !var2; var4++) {
         var2 = ((Slot)this.menu.slots.get(var4)).hasItem();
      }

      for (int var4 = var1; var4 < this.menu.slots.size() && !var3; var4++) {
         var3 = ((Slot)this.menu.slots.get(var4)).hasItem();
      }

      this.dropBtn.active = var2;
      this.stealBtn.active = var2;
      this.storeBtn.active = var3;
   }

   @Unique
   private void updateAutoBuyButton() {
      if (this.autoBuyBtn != null) {
         this.autoBuyBtn.setX(this.leftPos + (this.imageWidth - 90) / 2);
         this.autoBuyBtn.setY(Math.max(2, this.topPos - 22));
         AutoBuy var1 = this.getAutoBuyModule();
         boolean var2 = var1 != null && var1.isEnabled() && !var1.isPaused();
         this.autoBuyBtn.active = var1 != null && var1.isEnabled();
         this.autoBuyBtn.setMessage(Component.literal(var2 ? AUTOBUY_ON : AUTOBUY_OFF));
      }
   }

   @Unique
   private boolean isAutoBuyEnabled() {
      AutoBuy var1 = this.getAutoBuyModule();
      return var1 != null && var1.isEnabled();
   }

   @Unique
   private @Nullable AutoBuy getAutoBuyModule() {
      DeepSeekClient var1 = DeepSeekClient.getInstance();
      return var1 != null && var1.getModuleManager() != null ? var1.getModuleManager().getModuleByName(AutoBuy.class) : null;
   }

   @Unique
   private boolean isAuctionScreen() {
      if (((Object) this) instanceof AbstractContainerScreen<?> var1) {
         String var2 = var1.getTitle().getString();
         if (var2.startsWith(SYMBOL_SNOWMAN)) {
            return true;
         }

         String var3 = StringUtil.stripColor(var2).toLowerCase(Locale.ROOT);
         return var3.contains(AUCTION);
      } else {
         return false;
      }
   }

   @Unique
   private boolean isFuntimeAuction() {
      return ((Object) this) instanceof AbstractContainerScreen<?> var1 ? var1.getTitle().getString().startsWith(SYMBOL_SNOWMAN) : false;
   }

   @Unique
   private void startBulk(int var1) {
      int var2 = Math.max(0, this.menu.slots.size() - 36);
      this.bulkType = var1;
      this.bulkNext = 0L;
      this.matchItem = null;
      if (var1 != 1 && var1 != 2) {
         this.bulkIdx = var2;
         this.bulkEnd = this.menu.slots.size();
      } else {
         this.bulkIdx = 0;
         this.bulkEnd = var2;
      }
   }

   @Unique
   private void tickBulk() {
      if (this.bulkType != 0) {
         Minecraft var1 = Minecraft.getInstance();
         long var2 = Util.getMillis();
         if (var2 >= this.bulkNext) {
            int var4 = 0;

            while (this.bulkIdx < this.bulkEnd && var4 < 6) {
               Slot var5 = (Slot)this.menu.slots.get(this.bulkIdx++);
               if (var5.hasItem()
                  && (this.bulkType != 4 || var5.getItem().getItem() == this.matchItem)
                  && (this.bulkType != 5 || var5.container == var1.player.getInventory())) {
                  if (this.bulkType != 1 && this.bulkType != 4 && this.bulkType != 5) {
                     var1.gameMode.handleContainerInput(this.menu.containerId, var5.index, 0, ContainerInput.QUICK_MOVE, var1.player);
                  } else {
                     var1.gameMode.handleContainerInput(this.menu.containerId, var5.index, 1, ContainerInput.THROW, var1.player);
                  }

                  var4++;
               }
            }

            if (this.bulkIdx >= this.bulkEnd) {
               this.bulkType = 0;
               this.matchItem = null;
            } else {
               this.bulkNext = var2 + 50L;
            }
         }
      }
   }

   @Unique
   private void printSlotDebugInfo(Slot var1) {
      ChatUtil.sendPrefixedMessage(SLOT_INFO, var1.index, var1.getContainerSlot(), this.menu.containerId, var1.x, var1.y, var1.hasItem());
      if (!var1.hasItem()) {
         ChatUtil.sendPrefixedMessage(ITEM_EMPTY);
      } else {
         ItemStack var2 = var1.getItem();
         String var3 = BuiltInRegistries.ITEM.getKey(var2.getItem()).toString();
         ChatUtil.sendPrefixedMessage(ITEM_ID_INFO, var2.getHoverName().getString(), var3);
         ChatUtil.sendPrefixedMessage(AMOUNT_TEMPLATE, var2.getCount(), var2.getMaxStackSize(), var2.isStackable());
         ChatUtil.sendPrefixedMessage(DURABILITY_INFO, var2.getDamageValue(), var2.getMaxDamage(), var2.isDamaged());
         ChatUtil.sendPrefixedMessage(RARITY_INFO, var2.getRarity().name(), var2.hasFoil());
         ChatUtil.sendPrefixedMessage(
            ITEM_COMPONENTS,
            var2.has(DataComponents.CUSTOM_NAME),
            var2.has(DataComponents.LORE),
            var2.has(DataComponents.ENCHANTMENTS),
            var2.has(DataComponents.UNBREAKABLE),
            var2.has(DataComponents.CONTAINER),
            var2.has(DataComponents.CUSTOM_DATA)
         );
         CustomData var4 = (CustomData)var2.get(DataComponents.CUSTOM_DATA);
         if (var4 != null) {
            ChatUtil.sendPrefixedMessage(CUSTOMDATA_S, var4.copyTag());
         }

         ChatUtil.sendPrefixedMessage(ALL_COMPONENTS, var2.getComponents());
      }
   }
}
