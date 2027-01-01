package sg.ec;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AntiBot extends Module {
   private static final String ANTI_BOT = "Anti Bot";
   private static final String LONYGRIEF = "lonygrief";
   private static final String BOT_LIST_MANAGEMENT = "Добавляет ботов в список и добавляет возможность удалять ботов из мира";
   private final Set<UUID> trackedBotIds = ConcurrentHashMap.newKeySet();
   private final BooleanSetting removeFromWorld;
   private static final String REALLYWORLD = "reallyworld";
   private static final String REMOVE_FROM_WORLD = "Удалять из мира";

   private boolean isLonyGriefBot(Player var1) {
      ItemStack var2 = var1.getItemBySlot(EquipmentSlot.FEET);
      ItemStack var3 = var1.getItemBySlot(EquipmentSlot.LEGS);
      ItemStack var4 = var1.getItemBySlot(EquipmentSlot.CHEST);
      ItemStack var5 = var1.getItemBySlot(EquipmentSlot.HEAD);
      boolean var6 = this.detectBot(var2) && this.detectBot(var3) && this.detectBot(var4) && this.detectBot(var5);
      boolean var7 = var2.isDamaged() && var3.isDamaged() && var4.isDamaged() && var5.isDamaged();
      boolean var8 = DeepSeekClient.getInstance().getFriendManager().isFriend(var1.getName().getString());
      return var1.getName().getString().length() == 6 && !var8 && var1.getArmorValue() != 0 && !var7 && var6;
   }

   private boolean detectBot(Player var1) {
      if (FakePlayerCommand.isFakePlayer(var1)) {
         return false;
      } else {
         String var2 = EntityTargetHelper.getServerIp().toLowerCase(Locale.ROOT);
         if (var2.contains(REALLYWORLD)) {
            return this.isReallyWorldBot(var1);
         } else {
            return var2.contains(LONYGRIEF) ? this.isLonyGriefBot(var1) : !var1.getUUID().equals(UUIDUtil.createOfflinePlayerUUID(var1.getName().getString()));
         }
      }
   }

   @Override
   public void onEnable() {
      this.trackedBotIds.clear();
      this.refreshTrackedBots();
      super.onEnable();
   }

   public void onEntityAdd(EntityAddEvent var1) {
      if (var1.getEntity() instanceof Player var3 && var3 != mc.player) {
         this.onEntityAdd(var3, this.detectBot(var3));
      }
   }

   public AntiBot() {
      super(ANTI_BOT, BOT_LIST_MANAGEMENT, Category.Combat);
      this.removeFromWorld = new BooleanSetting(REMOVE_FROM_WORLD, false);
      EventBus.subscribe(this, EntityAddEvent.class, this::onEntityAdd);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.removeFromWorld);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.trackedBotIds.clear();
   }

   private void removeTrackedFromWorld() {
      if (mc.level != null && !this.trackedBotIds.isEmpty()) {
         for (Player var4 : mc.level.players().toArray(Player[]::new)) {
            if (this.trackedBotIds.contains(var4.getUUID())) {
               mc.level.removeEntity(var4.getId(), RemovalReason.DISCARDED);
            }
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      this.refreshTrackedBots();
      if (this.removeFromWorld.get()) {
         this.removeTrackedFromWorld();
      }
   }

   public boolean isBot(Player var1) {
      if (var1 == null || var1 == mc.player) {
         return false;
      }

      if (FakePlayerCommand.isFakePlayer(var1)) {
         return false;
      }

      boolean var2 = this.detectBot(var1);
      this.onEntityAdd(var1, var2);
      return var2;
   }

   private void refreshTrackedBots() {
      if (mc.level != null && mc.player != null) {
         Set<UUID> var1 = new HashSet<>();

         for (Player var3 : mc.level.players()) {
            if (var3 != mc.player) {
               var1.add(var3.getUUID());
               this.onEntityAdd(var3, this.detectBot(var3));
            }
         }

         this.trackedBotIds.retainAll(var1);
      }
   }

   private void onEntityAdd(Player var1, boolean var2) {
      if (var2) {
         this.trackedBotIds.add(var1.getUUID());
      } else {
         this.trackedBotIds.remove(var1.getUUID());
      }
   }

   @Override
   public void onDisable() {
      this.trackedBotIds.clear();
      super.onDisable();
   }

   private boolean detectBot(ItemStack var1) {
      return var1.isEmpty() || !var1.hasFoil();
   }

   private boolean isReallyWorldBot(Player var1) {
      ItemStack var2 = var1.getItemBySlot(EquipmentSlot.FEET);
      ItemStack var3 = var1.getItemBySlot(EquipmentSlot.LEGS);
      ItemStack var4 = var1.getItemBySlot(EquipmentSlot.CHEST);
      ItemStack var5 = var1.getItemBySlot(EquipmentSlot.HEAD);
      boolean var6 = !var2.isEmpty() && !var3.isEmpty() && !var4.isEmpty() && !var5.isEmpty();
      boolean var7 = var2.isEnchantable() && var3.isEnchantable() && var4.isEnchantable() && var5.isEnchantable();
      boolean var8 = var2.is(Items.LEATHER_BOOTS)
         || var3.is(Items.LEATHER_LEGGINGS)
         || var4.is(Items.LEATHER_CHESTPLATE)
         || var5.is(Items.LEATHER_HELMET)
         || var2.is(Items.IRON_BOOTS)
         || var3.is(Items.IRON_LEGGINGS)
         || var4.is(Items.IRON_CHESTPLATE)
         || var5.is(Items.IRON_HELMET);
      boolean var9 = !var2.isDamaged() && !var3.isDamaged() && !var4.isDamaged() && !var5.isDamaged();
      return var6 && var7 && var1.getOffhandItem().isEmpty() && var8 && !var1.getMainHandItem().isEmpty() && var9 && var1.getFoodData().getFoodLevel() == 20;
   }
}
