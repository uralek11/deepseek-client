package sg.ec;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Locale;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.scores.Objective;

public class EntityTargetHelper implements MinecraftAccess {
   private static final String MOBS = "Мобов";
   private static final String OF_ANIMALS = "Животных";
   private static final String SYMBOL_HEART = "❤️";
   private static final String OF_PLAYERS = "Игроков";
   private static final EquipmentSlot[] EQUIPMENTSLOT_TABLE = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private static final String OF_VILLAGERS = "Жителей";
   private static final String OF_MONSTERS = "Монстров";
   private static final String FRIENDS = "Друзей";
   private static final String ERROR = "ERROR";
   private static final String SELF = "Себя";
   private static final String OF_NAKED = "Голых";
   private static final String HEALTH = "Здоровья";
   private static final String SINGLEPLAYER = "singleplayer";
   private static final String FUNTIME = "funtime";
   private static final String WELLMINE = "wellmine";
   private static final String ITEMS = "Предметы";

   public static boolean isAnimalTarget(LivingEntity var0, BooleanGroupSetting var1) {
      return var0 instanceof Animal && var1.enabledFor(OF_ANIMALS);
   }

   public static boolean isPlayerTarget(LivingEntity var0, BooleanGroupSetting var1) {
      return var0 instanceof AbstractVillager && var1.enabledFor(OF_VILLAGERS);
   }

   public static boolean isPlayerTarget(Entity var0, BooleanGroupSetting var1, boolean var2) {
      if (var0 instanceof Player var3 && var0 != mc.player) {
         boolean var4 = DeepSeekClient.getInstance().getFriendManager().isFriend(var3.getName().getString());
         if (var4) {
            return var1.enabledFor(FRIENDS);
         } else {
            return var2 && !hasArmorEquipped(var3) ? var1.enabledFor(OF_NAKED) : var1.enabledFor(OF_PLAYERS);
         }
      } else {
         return false;
      }
   }

   public static String getServerIp() {
      ServerData var0 = mc.getCurrentServer();
      return var0 != null && !var0.ip.isBlank() ? var0.ip : SINGLEPLAYER;
   }

   public static boolean isOnServer(String var0) {
      return mc.getCurrentServer() != null && mc.getCurrentServer().ip.contains(var0);
   }

   public static boolean isMonsterTarget(LivingEntity var0, BooleanGroupSetting var1) {
      return var0 instanceof Mob && !(var0 instanceof Animal) && !(var0 instanceof AbstractVillager) && var1.enabledFor(OF_MONSTERS);
   }

   public static boolean isAnimalTarget(Entity var0, BooleanGroupSetting var1) {
      return var0 == mc.player && var1.enabledFor(SELF) && !mc.options.getCameraType().isFirstPerson();
   }

   public static boolean isMobTarget(LivingEntity var0, BooleanGroupSetting var1) {
      return var0 instanceof Mob && var1.enabledFor(MOBS);
   }

   public static String matchOnlinePlayerName(String var0) {
      ClientPacketListener var1 = mc.getConnection();

      for (PlayerInfo var3 : var1.getListedOnlinePlayers()) {
         String var4 = var3.getProfile().name();
         if (var0.contains(var4)) {
            return var4;
         }
      }

      return ERROR;
   }

   public static boolean isMobTarget(Entity var0, BooleanGroupSetting var1) {
      return var0 instanceof ItemEntity && var1.enabledFor(ITEMS);
   }

   private static boolean hasArmorEquipped(Player var0) {
      for (EquipmentSlot var4 : EQUIPMENTSLOT_TABLE) {
         ItemStack var5 = var0.getItemBySlot(var4);
         if (!var5.isEmpty()) {
            Equippable var6 = (Equippable)var5.get(DataComponents.EQUIPPABLE);
            if (var6 != null && var6.slot().isArmor()) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isPlayerTarget(Entity var0, BooleanGroupSetting var1) {
      return isPlayerTarget(var0, var1, true);
   }

   public static boolean isMonsterTarget(Entity var0, BooleanGroupSetting var1) {
      return !(var0 instanceof LivingEntity var2)
         ? isMobTarget(var0, var1)
         : isAnimalTarget(var0, var1)
            || isPlayerTarget(var0, var1, true)
            || isPlayerTarget(var2, var1)
            || isAnimalTarget(var2, var1)
            || isMonsterTarget(var2, var1)
            || isMobTarget(var2, var1);
   }

   public static boolean isWellmineServer() {
      ServerData var0 = mc.getCurrentServer();
      return var0 != null && var0.ip.toLowerCase(Locale.ROOT).contains(WELLMINE);
   }

   public static int isPlayerTarget(LivingEntity var0) {
      if (mc.getCurrentServer() != null && mc.level != null) {
         Object2IntMap<Objective> var1 = mc.level.getScoreboard().listPlayerScores(var0);
         if (isOnServer(FUNTIME)) {
            ObjectIterator var5 = var1.object2IntEntrySet().iterator();

            while (var5.hasNext()) {
               Entry<Objective> var3 = (Entry<Objective>)var5.next();
               String var4 = ((Objective)var3.getKey()).getDisplayName().getString();
               if (var4.contains(HEALTH) || var4.contains(SYMBOL_HEART)) {
                  return var3.getIntValue();
               }
            }
         } else {
            ObjectIterator var2 = var1.object2IntEntrySet().iterator();
            if (var2.hasNext()) {
               Entry<Objective> var3 = (Entry<Objective>)var2.next();
               return var3.getIntValue();
            }
         }
      }

      return (int)(var0.getHealth() + var0.getAbsorptionAmount());
   }
}
