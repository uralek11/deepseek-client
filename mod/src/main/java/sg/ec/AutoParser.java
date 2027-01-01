package sg.ec;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.ParsedCommandNode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AutoParser extends Module {
   private final List<WantedItem> queue;
   private static final String AUTOPARSER_PLAYER_NOT_FOUND = "[Автопарсер] Игрок не найден";
   private static final String SLOT_MISMATCH = "несовпадение slot=%d name=%s count=%d";
   private static final String START_MODE_S_QUEUE_D = "start mode=%s queue=%d";
   private int nextActionTick;
   private final BooleanSetting debug;
   private static final String AUTOPARSER_CHEAPER_NOT_FOUND = "[Автопарсер] %s: дешевле %.0f/шт нет, лучший %.0f/шт (slot %d)";
   private static final String SEARCH_PROGRESS = "поиск %d/%d attempt=%d query=%s item=%s price=%s";
   private static final String NONE = "none";
   private static final String SCREEN_DEBUG_INFO = "экран: title=\"%s\" slots=%d elapsed=%d";
   private boolean running;
   private final NumberSetting discountPerUnit;
   private static final String CHAT_FALLBACK_COMMAND = "запасной вариант через чат: /%s";
   private static final String QUEUE_ITEM = "очередь: %s price=%s query=%s";
   private static final String COMMAND_SENT = "отправлена команда: /%s";
   private static final double fallbackUnitPrice = Double.MAX_VALUE;
   private static final String SCAN_RESULT_SUMMARY = "результат: item=%s checked=%d unavailable=%d mismatch=%d matched=%d noPrice=%d best=%.0f slot=%d";
   private static final String RETRY_FULL_ITEM_NAME = "повтор по полному имени предмета: %s";
   private static final String INVALID_PRICE = "неверная цена: %s price=%s";
   private int retryStage;
   private final ButtonSetting buttonSetting;
   private static final String COMMAND_PARSE_FAILED = "не удалось разобрать команду: /%s error=%s";
   private static final String DISCOUNT_PER_UNIT = "Скидка за шт %";
   private static final String AUTOBUY_PRICE_SET = "цена AutoBuy установлена: %s -> %d";
   private static final String TIMEOUT_DEBUG = "таймаут: %s elapsed=%d screen=%s";
   private static final String SCAN_ITEM_DEBUG = "скан: item=%s id=%s configured=%d maxUnit=%.0f";
   private WantedItem currentItem;
   private static final String DEBUG = "Debug";
   private static final String COMMAND_PARSE_DEBUG = "разбор команды: /%s known=%s root=%s nodes=%d canRead=%s remaining=\"%s\" exceptions=%d";
   private static final String START_PARSING = "Начать парсинг";
   private static final double unknownPrice = Double.MAX_VALUE;
   private static final String RETRY_VIA_CHAT = "повтор через чат: %s";
   private static final String AUTOPARSER = "AutoParser";
   private static final String AUTOPARSER_LOTS_NOT_FOUND = "[Автопарсер] %s: лоты не найдены";
   private int matchCount;
   private String currentQuery;
   private int requestTick;
   private static final String SEARCH_DISCOUNT_LOTS = "Ищет в списке автопокупки лоты аукциона со скидкой";
   private int queueIndex;
   private boolean awaitingContainer;
   private static final String NO_PRICE = "нет цены slot=%d name=%s count=%d price=%d";
   private static final String AUTOPARSER_CHEAPEST = "[Автопарсер] Самый дешёвый %s x%d: %.0f/шт, всего %d (slot %d)";
   private static final String AUTOBUY_NO_ITEMS = "[Автопарсер] Нет включённых предметов в AutoBuy";
   private static final String AUTOPARSER_CHEAPEST_MATCH = "[Автопарсер] Самый дешёвый %s x%d: %.0f/шт <= %.0f/шт, всего %d (slot %d)";

   private void sendRequest(String var1, boolean var2) {
      if (mc.player != null && mc.player.connection != null) {
         String var3 = var1.startsWith("/") ? var1.substring(1) : var1;
         if (!var3.isBlank()) {
            if (!var2 && this.isKnownCommand(var3)) {
               mc.player.connection.sendCommand(var3);
               this.sendRequest(COMMAND_SENT, var3);
            } else {
               mc.player.connection.sendChat("/" + var3);
               this.sendRequest(CHAT_FALLBACK_COMMAND, var3);
            }
         }
      }
   }

   private String getScreenTitle() {
      return mc.gui.screen() instanceof AbstractContainerScreen<?> var1 ? var1.getTitle().getString() : String.valueOf(mc.gui.screen());
   }

   private void sendRequest(AbstractContainerScreen<?> var1) {
      if (this.currentItem != null) {
         long var2 = this.getConfiguredPrice(this.currentItem);
         boolean var4 = var2 > 0L;
         double var5 = var4 ? var2 * (100.0 - this.discountPerUnit.get().floatValue()) / 100.0 : fallbackUnitPrice;
         int var7 = 0;
         int var8 = 0;
         int var9 = 0;
         int var10 = 0;
         int var11 = 0;
         int var12 = 0;
         int var13 = 0;
         double var14 = Double.MAX_VALUE;
         long var16 = -1L;
         int var18 = 0;
         int var19 = -1;
         this.sendRequest(SCAN_ITEM_DEBUG, this.currentItem.getDisplayName(), this.currentItem.getStack().getItem(), var2, var5);

         for (Slot var21 : var1.getMenu().slots) {
            if (var21.hasItem() && !this.getCleanItemName(var21)) {
               var8++;
               ItemStack var22 = var21.getItem();
               if (AuctionItemParser.isUnavailable(var22)) {
                  var9++;
               } else if (!AuctionItemMatcher.matches(var22, this.currentItem)) {
                  var10++;
                  if (this.debug.get() && var12++ < 3) {
                     this.sendRequest(SLOT_MISMATCH, var21.index, this.getCleanItemName(var22), var22.getCount());
                  }
               } else {
                  long var23 = AuctionItemParser.getPrice(var22);
                  int var25 = var22.getCount();
                  if (var23 > 0L && var25 > 0) {
                     double var26 = (double)var23 / var25;
                     var7++;
                     if (var26 < var14) {
                        var14 = var26;
                        var16 = var23;
                        var18 = var25;
                        var19 = var21.index;
                     }
                  } else {
                     var11++;
                     if (this.debug.get() && var13++ < 3) {
                        this.sendRequest(NO_PRICE, var21.index, this.getCleanItemName(var22), var25, var23);
                     }
                  }
               }
            }
         }

         if (var7 > 0) {
            if (var14 <= var5) {
               this.matchCount++;
               this.updateAutoBuyPrice(var14);
               if (var4) {
                  ChatUtil.sendPrefixedMessage(AUTOPARSER_CHEAPEST_MATCH, this.currentItem.getDisplayName(), var18, var14, var5, var16, var19);
               } else {
                  ChatUtil.sendPrefixedMessage(AUTOPARSER_CHEAPEST, this.currentItem.getDisplayName(), var18, var14, var16, var19);
               }
            } else {
               ChatUtil.sendPrefixedMessage(AUTOPARSER_CHEAPER_NOT_FOUND, this.currentItem.getDisplayName(), var5, var14, var19);
            }
         } else {
            ChatUtil.sendPrefixedMessage(AUTOPARSER_LOTS_NOT_FOUND, this.currentItem.getDisplayName());
         }

         this.sendRequest(SCAN_RESULT_SUMMARY, this.currentItem.getDisplayName(), var8, var9, var10, var7, var11, var14 == unknownPrice ? -1.0 : var14, var19);
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetState();
   }

   public AutoParser() {
      super(AUTOPARSER, SEARCH_DISCOUNT_LOTS, Category.Miscellaneous);
      this.discountPerUnit = new NumberSetting(DISCOUNT_PER_UNIT, 10.0F, 1.0F, 90.0F, 1.0F);
      this.debug = new BooleanSetting(DEBUG, false);
      this.buttonSetting = new ButtonSetting(START_PARSING, () -> {
         if (!this.isEnabled()) {
            this.setEnabled(true);
         }

         this.startParsing();
      });
      this.queue = new ArrayList<>();
      this.currentQuery = "";
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, ContainerPacketEvent.class, this::getCleanItemName);
      this.addSettings(this.discountPerUnit, this.buttonSetting);
   }

   private void startParsing() {
      if (mc.player != null && mc.player.connection != null) {
         this.queue.clear();

         for (WantedItem var2 : ServerItemsCatalog.getByCategory(AutoBuy.mode.get())) {
            if (var2.isEnabled()) {
               this.queue.add(var2);
               this.sendRequest(QUEUE_ITEM, var2.getDisplayName(), var2.getPrice(), this.getSearchQuery(var2));
            }
         }

         this.queueIndex = 0;
         this.matchCount = 0;
         this.currentItem = null;
         this.awaitingContainer = false;
         this.running = !this.queue.isEmpty();
         this.nextActionTick = mc.player.tickCount;
         if (this.queue.isEmpty()) {
            ChatUtil.sendPrefixedMessage(AUTOBUY_NO_ITEMS);
         } else {
            ChatUtil.sendPrefixedMessage(
               "[Автопарсер] Старт: " + this.queue.size() + " предметов, скидка от " + this.discountPerUnit.get().intValue() + "% за шт"
            );
            this.sendRequest(START_MODE_S_QUEUE_D, AutoBuy.mode.get(), this.queue.size());
         }
      } else {
         ChatUtil.sendPrefixedMessage(AUTOPARSER_PLAYER_NOT_FOUND);
      }
   }

   private boolean retrySearch() {
      if (this.currentItem == null) {
         return false;
      } else if (this.retryStage == 0) {
         this.retryStage = 1;
         this.sendRequest(RETRY_VIA_CHAT, this.currentQuery);
         this.getCleanItemName(this.currentQuery, true);
         return true;
      } else {
         String var1 = this.currentItem.getDisplayName();
         if (this.retryStage == 1 && var1 != null && !var1.isBlank() && !var1.equalsIgnoreCase(this.currentQuery)) {
            this.retryStage = 2;
            this.currentQuery = var1;
            this.sendRequest(RETRY_FULL_ITEM_NAME, this.currentQuery);
            this.getCleanItemName(this.currentQuery, true);
            return true;
         } else {
            return false;
         }
      }
   }

   private String getCleanItemName(ItemStack var1) {
      return StringUtil.stripColor(var1.getHoverName().getString());
   }

   private void resetState() {
      this.queue.clear();
      this.currentItem = null;
      this.running = false;
      this.awaitingContainer = false;
      this.queueIndex = 0;
      this.requestTick = 0;
      this.nextActionTick = 0;
      this.matchCount = 0;
   }

   private String getSearchQuery(WantedItem var1) {
      String var2 = var1.getItemName();
      if (var2 != null && !var2.isBlank()) {
         return var2;
      } else {
         return var1.getDisplayName() == null ? "" : var1.getDisplayName();
      }
   }

   private long getConfiguredPrice(WantedItem var1) {
      String var2 = var1.getPrice();
      if (var2 != null && !var2.isBlank()) {
         try {
            return AuctionItemParser.parseAmountLong(var2);
         } catch (NumberFormatException var3) {
            this.sendRequest(INVALID_PRICE, var1.getDisplayName(), var2);
            return -1L;
         }
      } else {
         return -1L;
      }
   }

   private boolean isKnownCommand(String var1) {
      try {
         ClientPacketListener var2_2 = mc.player.connection;
         ParseResults<ClientSuggestionProvider> var3 = var2_2.getCommands().parse(var1, var2_2.getSuggestionsProvider());
         boolean var4 = !var3.getContext().getNodes().isEmpty();
         String var5 = var4 ? ((ParsedCommandNode)var3.getContext().getNodes().get(0)).getNode().getName() : NONE;
         this.sendRequest(
            COMMAND_PARSE_DEBUG,
            var1,
            var4,
            var5,
            var3.getContext().getNodes().size(),
            var3.getReader().canRead(),
            var3.getReader().getRemaining(),
            var3.getExceptions().size()
         );
         return var4;
      } catch (Exception var2) {
         this.sendRequest(COMMAND_PARSE_FAILED, var1, var2.getClass().getSimpleName());
         return false;
      }
   }

   private void finishParsing() {
      this.running = false;
      this.awaitingContainer = false;
      if (mc.player != null) {
         mc.player.closeContainer();
      }

      if (mc.gui.screen() instanceof AbstractContainerScreen) {
         mc.gui.setScreen(null);
      }

      ChatUtil.sendPrefixedMessage("[Автопарсер] Всё спарсено. Найдено лотов: " + this.matchCount);
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.running && mc.player != null && mc.player.connection != null) {
         int var2 = mc.player.tickCount;
         if (this.awaitingContainer) {
            if (var2 - this.requestTick >= 14 && mc.gui.screen() instanceof AbstractContainerScreen<?> var3) {
               this.getCleanItemName(var3);
            } else {
               if (var2 - this.requestTick >= 100 && !this.retrySearch()) {
                  this.sendRequest(TIMEOUT_DEBUG, this.currentItem.getDisplayName(), var2 - this.requestTick, this.getScreenTitle());
                  this.awaitingContainer = false;
                  this.nextActionTick = var2 + 16;
                  this.queueIndex++;
               }
            }
         } else if (var2 >= this.nextActionTick) {
            if (this.queueIndex >= this.queue.size()) {
               this.finishParsing();
            } else {
               this.searchItem(this.queue.get(this.queueIndex));
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private void getCleanItemName(AbstractContainerScreen<?> var1) {
      if (this.awaitingContainer) {
         this.awaitingContainer = false;
         this.sendRequest(SCREEN_DEBUG_INFO, var1.getTitle().getString(), var1.getMenu().slots.size(), mc.player.tickCount - this.requestTick);
         this.sendRequest(var1);
         this.nextActionTick = mc.player.tickCount + 16;
         this.queueIndex++;
      }
   }

   private void searchItem(WantedItem var1) {
      this.currentItem = var1;
      this.currentQuery = this.getSearchQuery(var1);
      this.retryStage = 0;
      if (this.currentQuery.isBlank()) {
         this.queueIndex++;
      } else {
         this.getCleanItemName(this.currentQuery, false);
      }
   }

   private void getCleanItemName(String var1, boolean var2) {
      this.sendRequest("ah search " + var1, var2);
      this.requestTick = mc.player.tickCount;
      this.awaitingContainer = true;
      this.sendRequest(
         SEARCH_PROGRESS, this.queueIndex + 1, this.queue.size(), this.retryStage + 1, var1, this.currentItem.getDisplayName(), this.currentItem.getPrice()
      );
   }

   private void sendRequest(String var1, Object... var2) {
      if (this.debug.get()) {
         ChatUtil.sendPrefixedMessage("[Автопарсер] " + var1, var2);
      }
   }

   private void updateAutoBuyPrice(double var1) {
      long var3 = Math.max(1L, (long)Math.ceil(var1));
      this.currentItem.setPrice(String.valueOf(var3));
      this.sendRequest(AUTOBUY_PRICE_SET, this.currentItem.getDisplayName(), var3);
   }

   public void getCleanItemName(ContainerPacketEvent var1) {
      if (this.running && this.awaitingContainer && mc.player != null) {
         if (var1.getType() == ContainerPacketEvent.ContainerPacketType.CONTENT || var1.getType() == ContainerPacketEvent.ContainerPacketType.SLOT) {
            if (mc.player.tickCount - this.requestTick >= 14) {
               if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2) {
                  this.getCleanItemName(var2);
               }
            }
         }
      }
   }

   private boolean getCleanItemName(Slot var1) {
      return mc.player != null && var1.container == mc.player.getInventory();
   }
}
