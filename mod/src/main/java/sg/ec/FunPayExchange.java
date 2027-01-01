package sg.ec;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;

public class FunPayExchange implements MinecraftAccess {
   private static final String TEAM_DISABLED = "Команда успешно деактивирована";
   private static final String PURCHASE = "Покупка";
   private static final String EXCHANGE = "Биржа";
   private boolean flag;
   private static final String EXCHANGE_COMMAND = "/exchange";
   private static final String ADD_COINS_PATTERN = "▶ Добавить (\\d+) \\|❘\\| \\(коинов\\)";
   private int targetAmount = -1;
   private int intValue;
   private static final String BALANCE_REGEX = "Ваш баланс:\\s*(\\d+)\\s*\\|";
   private static final String TEAM_DISABLED_COINS_MISMATCH = "Команда деактивирована. Указанное кол-во коинов закупки, не соответствует вашему балансу коинов.";
   private static final String LMB_BUY = "[ЛКМ] — Приобрести";
   private static final Pattern balancePattern = Pattern.compile(BALANCE_REGEX);
   private static final String YOU_GIVE_REGEX = "Вы отдадите:\\s*(\\d+)\\s*\\|";
   private Screen lastScreen;
   private static final Pattern ratePattern = Pattern.compile(FunPayExchange.RATE_REGEX);
   private static final Pattern expectedPattern = Pattern.compile(FunPayExchange.EXPECTED_REGEX);
   private static final Pattern youGivePattern = Pattern.compile(YOU_GIVE_REGEX);
   private static final String EXPECTED_REGEX = "Ожидается:\\s*(\\d+)\\s*\\|";
   private static final String RATE_REGEX = "Курс:\\s*([\\d,]+)\\s*¤";
   private int selectedSlot = -1;
   private static final Pattern addCoinsPattern = Pattern.compile(ADD_COINS_PATTERN);
   private int randomDelay;

   public boolean isActive() {
      return this.flag;
   }

   public int getTargetAmount() {
      return this.targetAmount;
   }

   private int findBalance(AbstractContainerMenu var1) {
      for (Slot var3 : var1.slots) {
         if (var3 != null && var3.hasItem()) {
            int var4 = parseIntFromLore(this.getTooltipLines(var3), balancePattern);
            if (var4 != -1) {
               return var4;
            }
         }
      }

      return -1;
   }

   private Slot findPurchaseSlot(AbstractContainerMenu var1) {
      for (Slot var3 : var1.slots) {
         if (var3 != null && var3.hasItem()) {
            List<Component> var4 = this.getTooltipLines(var3);
            boolean var5 = false;
            int var6 = -1;

            for (Component var8 : var4) {
               String var9 = var8.getString();
               if (var9.contains(LMB_BUY)) {
                  var5 = true;
               }

               Matcher var10 = youGivePattern.matcher(var9);
               if (var10.find()) {
                  var6 = Integer.parseInt(var10.group(1));
               }
            }

            if (var5 && var6 == this.targetAmount) {
               return var3;
            }
         }
      }

      return null;
   }

   private void handlePurchaseMenu(AbstractContainerMenu var1) {
      if (mc.player.tickCount % 10 == 0) {
         int var2 = -1;

         for (Slot var4 : var1.slots) {
            if (var4 != null && var4.hasItem()) {
               int var5 = parseIntFromLore(this.getTooltipLines(var4), youGivePattern);
               if (var5 != -1) {
                  var2 = var5;
                  break;
               }
            }
         }

         if (var2 != -1) {
            if (var2 == this.targetAmount) {
               Slot var3 = this.findPurchaseSlot(var1);
               if (var3 != null) {
                  this.getTooltipLines(var1, var3.index, 0);
                  this.deactivate();
               }
            } else {
               int var3_2 = this.targetAmount - var2;
               if (var3_2 > 0) {
                  Slot var4 = this.getTooltipLines(var1, var3_2);
                  if (var4 != null) {
                     this.getTooltipLines(var1, var4.index, 0);
                  }
               }
            }
         }
      }
   }

   private void selectExchangeItem(AbstractContainerMenu var1) {
      Slot var2 = this.getTooltipLines(var1);
      if (var2 != null) {
         int var3 = parseIntFromLore(this.getTooltipLines(var2), expectedPattern);
         if (var3 >= this.targetAmount) {
            this.getTooltipLines(var1, var2.index, 1);
            this.selectedSlot = var2.index;
         }
      }
   }

   public void deactivate() {
      this.flag = false;
      this.resetState();
   }

   private static int parseIntFromLore(List<Component> var0, Pattern var1) {
      for (Component var3 : var0) {
         Matcher var4 = var1.matcher(var3.getString());
         if (var4.find()) {
            return Integer.parseInt(var4.group(1).replace(",", ""));
         }
      }

      return -1;
   }

   private void resetState() {
      this.targetAmount = -1;
      this.selectedSlot = -1;
      this.lastScreen = null;
      this.intValue = 0;
      this.randomDelay = 0;
   }

   private List<Component> getTooltipLines(Slot var1) {
      return var1.getItem().getTooltipLines(TooltipContext.of(mc.level), mc.player, this.getTooltipLines());
   }

   private Slot getTooltipLines(AbstractContainerMenu var1) {
      Slot var2 = null;
      long var3 = -1L;

      for (Slot var6 : var1.slots) {
         if (var6 != null && var6.hasItem()) {
            List<Component> var7 = this.getTooltipLines(var6);
            long var8 = parseLongFromLore(var7, ratePattern);
            int var10 = parseIntFromLore(var7, expectedPattern);
            if (var8 != -1L && var10 != -1 && var10 >= this.targetAmount && var8 > var3) {
               var3 = var8;
               var2 = var6;
            }
         }
      }

      return var2;
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.flag && mc.player != null && mc.level != null) {
         if (this.targetAmount > 0) {
            if (mc.gui.screen() == null) {
               if (mc.player.tickCount % 10 == 0) {
                  mc.player.connection.sendChat(EXCHANGE_COMMAND);
               }

               this.selectedSlot = -1;
               this.lastScreen = null;
            } else if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2) {
               AbstractContainerMenu var3 = var2.getMenu();
               if (var3 != null) {
                  this.updateScreenState();
                  if (mc.player.tickCount >= this.intValue + this.randomDelay) {
                     String var4 = var2.getTitle().getString();
                     int var5 = this.findBalance(var3);
                     if (var5 != -1 && var5 < this.targetAmount) {
                        ChatUtil.sendPrefixedMessage(TEAM_DISABLED_COINS_MISMATCH);
                        mc.player.closeContainer();
                        this.deactivate();
                     } else if (!var4.contains(EXCHANGE) && !var4.contains(PURCHASE)) {
                        mc.player.closeContainer();
                        this.selectedSlot = -1;
                     } else {
                        if (var4.contains(EXCHANGE) && mc.player.tickCount % 10 == 0 && this.selectedSlot != -1) {
                           this.selectedSlot = -1;
                        }

                        if (this.selectedSlot != -1) {
                           if (var4.contains(PURCHASE)) {
                              this.handlePurchaseMenu(var3);
                           }
                        } else {
                           if (var4.contains(EXCHANGE) && !var4.contains(PURCHASE)) {
                              this.selectExchangeItem(var3);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void getTooltipLines(AbstractContainerMenu var1, int var2, int var3) {
      if (mc.gameMode != null) {
         mc.gameMode.handleContainerInput(var1.containerId, var2, var3, ContainerInput.PICKUP, mc.player);
      }
   }

   private Slot getTooltipLines(AbstractContainerMenu var1, int var2) {
      Slot var3 = null;
      int var4 = 0;

      for (Slot var6 : var1.slots) {
         if (var6 != null && var6.hasItem() && var6.getItem().getItem() == Items.STAINED_GLASS_PANE.lime()) {
            for (Component var8 : this.getTooltipLines(var6)) {
               Matcher var9 = addCoinsPattern.matcher(var8.getString());
               if (var9.find()) {
                  int var10 = Integer.parseInt(var9.group(1));
                  if (var10 > 0 && var10 <= var2 && var10 > var4) {
                     var4 = var10;
                     var3 = var6;
                  }
                  break;
               }
            }
         }
      }

      return var3;
   }

   public FunPayExchange() {
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   private static long parseLongFromLore(List<Component> var0, Pattern var1) {
      for (Component var3 : var0) {
         Matcher var4 = var1.matcher(var3.getString());
         if (var4.find()) {
            return Long.parseLong(var4.group(1).replace(",", ""));
         }
      }

      return -1L;
   }

   private TooltipFlag getTooltipLines() {
      return mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (this.flag) {
         if (var1.isPressed() && var1.getKeyCode() == 256) {
            ChatUtil.sendPrefixedMessage(TEAM_DISABLED);
            this.deactivate();
         }
      }
   }

   public void start(int var1) {
      this.flag = true;
      this.targetAmount = var1;
      this.selectedSlot = -1;
      this.lastScreen = null;
      this.intValue = 0;
      this.randomDelay = 0;
   }

   private void updateScreenState() {
      Screen var1 = mc.gui.screen();
      if (var1 != this.lastScreen) {
         this.lastScreen = var1;
         this.intValue = mc.player.tickCount;
         this.randomDelay = ThreadLocalRandom.current().nextInt(3, 5);
      }
   }
}
