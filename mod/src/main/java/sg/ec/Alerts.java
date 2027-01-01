package sg.ec;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Alerts extends Module {
   private static final String ALMOST_BROKEN = " почти сломан!";
   private static final String DESKTOP_NOTIFICATION = "Уведомление на ПК";
   private static final EquipmentSlot[] EQUIPMENTSLOT_TABLE = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   public final BooleanSetting nicknameMention;
   private final int[] lastDurability;
   private static final String NOTIFY_MENTIONS_EFFECTS_ARMOR = "Уведомляет об упоминаниях, эффектах и низкой прочности брони";
   public final BooleanSetting desktopNotification;
   private static final String ALERTS = "Alerts";
   private final Item[] lastItems;
   private static final String LOW_ITEM_DURABILITY = "Низкая прочность предметов";
   private static final String DEEPSEEK = "DeepSeek Client";
   private final Set<Holder<MobEffect>> previousEffects;
   private static final String MENTION_CHAT_NOTIFY = "Тебя упомянули в чате, посмотри, вдруг там что-то важное";
   private static final String NICKNAME_MENTION = "Упоминание ника";
   public final BooleanSetting lowItemDurability;
   public final BooleanSetting importantPotionsOut;
   private static final String MENTIONED_IN_CHAT = "Тебя упомянули в чате!";
   private static final String IMPORTANT_POTIONS_OUT = "Закончились важные зелья";

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.importantPotionsOut.get()) {
            Set<Holder<MobEffect>> var2 = new HashSet<>();

            for (MobEffectInstance var4_2 : mc.player.getActiveEffects()) {
               var2.add(var4_2.getEffect());
            }

            Iterator<Holder<MobEffect>> var3 = this.previousEffects.iterator();

            while (var3.hasNext()) {
               Holder<MobEffect> var4 = var3.next();
               if (!var2.contains(var4)) {
                  NotificationManager.showRounded("a", "Эффект '" + ((MobEffect)var4.value()).getDisplayName().getString() + "' больше не активен!");
                  var3.remove();
               }
            }

            this.previousEffects.addAll(var2);
         } else {
            this.previousEffects.clear();
         }

         if (this.lowItemDurability.get()) {
            for (int var2_2 = 0; var2_2 < EQUIPMENTSLOT_TABLE.length; var2_2++) {
               ItemStack var3_2 = mc.player.getItemBySlot(EQUIPMENTSLOT_TABLE[var2_2]);
               if (!var3_2.isEmpty() && var3_2.getMaxDamage() > 0) {
                  Item var4_3 = var3_2.getItem();
                  if (this.lastItems[var2_2] != var4_3) {
                     this.lastItems[var2_2] = var4_3;
                     this.lastDurability[var2_2] = 0;
                  }

                  int var5 = var3_2.getMaxDamage();
                  int var6 = var3_2.getDamageValue();
                  int var7 = Math.max(0, var5 - var6);
                  int var8 = (int)(var7 * 100.0 / var5);
                  if (var8 >= 1 && var8 <= 5 && this.lastDurability[var2_2] != var8) {
                     Identifier var9 = BuiltInRegistries.ITEM.getKey(var4_3);
                     Identifier var10 = Identifier.fromNamespaceAndPath(var9.getNamespace(), "textures/item/" + var9.getPath() + ".png");
                     Component var11 = Component.empty().append(var3_2.getHoverName()).append(ALMOST_BROKEN);
                     NotificationManager.showRoundedColored(var10, var11);
                     this.lastDurability[var2_2] = var8;
                  }
               } else {
                  this.lastItems[var2_2] = null;
                  this.lastDurability[var2_2] = 0;
               }
            }
         } else {
            for (int var2_2 = 0; var2_2 < EQUIPMENTSLOT_TABLE.length; var2_2++) {
               this.lastItems[var2_2] = null;
               this.lastDurability[var2_2] = 0;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.previousEffects.clear();

      for (int var1 = 0; var1 < EQUIPMENTSLOT_TABLE.length; var1++) {
         this.lastItems[var1] = null;
         this.lastDurability[var1] = 0;
      }

      super.onDisable();
   }

   private void onPacket(PacketDirectionEvent var1) {
      if (mc.player != null && var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundPlayerChatPacket var2) {
            String var5 = var2.unsignedContent().getString();
            String var4 = mc.player.getName().getString();
            if (var5.toLowerCase().contains(var4.toLowerCase())) {
               if (this.nicknameMention.get()) {
                  NotificationManager.showRounded("S", MENTIONED_IN_CHAT);
               }

               if (this.desktopNotification.get() && !mc.isWindowActive()) {
                  PowerShellUtil.runCommand(DEEPSEEK, MENTION_CHAT_NOTIFY);
               }
            }
         }
      }
   }

   public Alerts() {
      super(ALERTS, NOTIFY_MENTIONS_EFFECTS_ARMOR, Category.Miscellaneous);
      this.nicknameMention = new BooleanSetting(NICKNAME_MENTION, false);
      this.desktopNotification = new BooleanSetting(DESKTOP_NOTIFICATION, false, this.nicknameMention::get);
      this.importantPotionsOut = new BooleanSetting(IMPORTANT_POTIONS_OUT, true);
      this.lowItemDurability = new BooleanSetting(LOW_ITEM_DURABILITY, true);
      this.previousEffects = new HashSet<>();
      this.lastDurability = new int[EQUIPMENTSLOT_TABLE.length];
      this.lastItems = new Item[EQUIPMENTSLOT_TABLE.length];
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.nicknameMention, this.desktopNotification, this.importantPotionsOut, this.lowItemDurability);
   }
}
