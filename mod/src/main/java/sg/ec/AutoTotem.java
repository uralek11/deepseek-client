package sg.ec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import sg.mx.AbstractArrowMixin;

public class AutoTotem extends Module {
   private static final String CHECKS_FOR = "Проверки на";
   private static final String MACE_LABEL = "Булава";
   private final NumberSetting tntCheckDistance;
   private final ModeSetting bypass;
   private final BooleanSetting keepEnchanted;
   private static final String BYPASS = "Обход";
   private static final String ANCHORS = "Якори";
   private static final String TRIDENTS = "Трезубцы";
   private int ticksSinceSwap;
   private static final String FALLING = "Падение";
   private final BooleanGroupSetting checks;
   private static final String TRIDENT_CHECK_DISTANCE = "Дистанция проверки на трезубец";
   private static final String AUTO_TOTEM = "auto-totem";
   private final NumberSetting anchorCheckDistance;
   private static final String DONT_CHANGE_SPHERE = "Не менять шар";
   private static final String CRYSTALS = "Кристаллы";
   private static final String GOLDEN_HEARTS = "Золотые сердца";
   private final NumberSetting tridentCheckDistance;
   private final NumberSetting maceCheckDistance;
   private static final String ANCHOR_CHECK_DISTANCE = "Дистанция проверки на якорь";
   private static final String TNT_CHECK_DISTANCE = "Дистанция проверки на TNT";
   private int totemCount;
   private static final String AUTO_TOTEM_NAME = "Auto Totem";
   private static final int SWAP_DURATION_TICKS = 40;
   private final BooleanSetting returnItem;
   private final BooleanSetting dontChangeSphere;
   private final NumberSetting crystalCheckDistance;
   private static final String MACE_CHECK_DISTANCE = "Дистанция проверки на булаву";
   private final NumberSetting healthLevel;
   private int previousOffhandSlot;
   private static final String DIRECT = "Прямой";
   private static final String AUTO_TOTEM_DESCRIPTION = "Автоматически берет автототем в руку (не дрочит им)";
   private final NumberSetting healthOnElytra;
   private static final String CRYSTAL_CHECK_DISTANCE = "Дистанция проверки на кристалл";
   private static final String HEALTH_LEVEL = "Уровень здоровья";
   private static final String RETURN_ITEM = "Возвращать предмет";
   private static final String KEEP_ENCHANTED = "Сохранять зачарованный";
   private static final String HEALTH_ON_ELYTRA = "Здоровье на элитре";

   private BundleManager getBundleManager() {
      HandlerManager var1 = DeepSeekClient.getInstance().getHandlerManager();
      return var1 != null ? var1.getBundleManager() : null;
   }

   private boolean isEnchanted(ItemStack var1) {
      ItemEnchantments var2 = (ItemEnchantments)var1.get(DataComponents.ENCHANTMENTS);
      return var2 != null && !var2.isEmpty();
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private void countTotems() {
      this.totemCount = 0;

      for (int var1 = 0; var1 < 36; var1++) {
         ItemStack var2 = mc.player.getInventory().getItem(var1);
         if (var2.is(Items.TOTEM_OF_UNDYING) && !this.isEnchanted(var2)) {
            this.totemCount++;
         }
      }
   }

   private void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   private boolean isTotemEquipped() {
      return this.isUsableTotem(mc.player.getMainHandItem()) || this.isUsableTotem(mc.player.getOffhandItem());
   }

   private boolean isHealthCritical() {
      float var1 = mc.player.getHealth();
      if (this.checks.enabledFor(GOLDEN_HEARTS) && mc.player.hasEffect(MobEffects.ABSORPTION)) {
         var1 += mc.player.getAbsorptionAmount();
      }

      if (!this.shouldKeepSphere() && this.checks.enabledFor(FALLING) && !mc.player.isInWater() && !mc.player.isFallFlying() && mc.player.fallDistance > 10.0) {
         return true;
      }

      float var2 = mc.player.isFallFlying() ? this.healthOnElytra.get() : this.healthLevel.get();
      return var1 <= var2;
   }

   private boolean hasNearbyAnchor() {
      int var1 = (int)Math.ceil(this.anchorCheckDistance.get().floatValue());
      BlockPos var2 = mc.player.blockPosition();

      for (BlockPos var4 : BlockPos.betweenClosed(var2.offset(-var1, -var1, -var1), var2.offset(var1, var1, var1))) {
         if (this.isDangerousAnchor(var4)) {
            return true;
         }
      }

      return false;
   }

   private void onPacketDirection(PacketDirectionEvent var1) {
      if (var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundAddEntityPacket var2) {
            if (var2.getType() == EntityTypes.END_CRYSTAL || var2.getType() == EntityTypes.TRIDENT || var2.getType() == EntityTypes.TNT) {
               ClientLevel var3 = mc.level;
               mc.execute(() -> {
                  if (this.isEnabled() && var3 != null && mc.level == var3) {
                     this.findTotemSlot(var2);
                  }
               });
            }
         }
      }
   }

   private InteractionHelper.SlotRef findTotemSlot() {
      this.countTotems();

      for (int var1 = 0; var1 < 36; var1++) {
         ItemStack var2 = mc.player.getInventory().getItem(var1);
         if (this.isTotemCandidate(var2)) {
            return InteractionHelper.SlotRef.direct(var1);
         }
      }

      for (int var1 = 0; var1 < 36; var1++) {
         if (InteractionHelper.hasBundleItems(var1)) {
            BundleContents var2_2 = (BundleContents)InteractionHelper.getStack(var1).get(DataComponents.BUNDLE_CONTENTS);
            int var3 = 0;

            for (ItemStack var5 : var2_2.itemCopyStream().toList()) {
               if (this.isTotemCandidate(var5)) {
                  return InteractionHelper.SlotRef.bundle(var1, var3);
               }

               var3++;
            }
         }
      }

      return InteractionHelper.SlotRef.none();
   }

   private void findTotemSlot(ClientboundAddEntityPacket var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null && !this.shouldKeepSphere()) {
         float var2;
         if (var1.getType() == EntityTypes.END_CRYSTAL && this.checks.enabledFor(CRYSTALS)) {
            var2 = this.crystalCheckDistance.get();
         } else if (var1.getType() == EntityTypes.TNT && this.checks.enabledFor("TNT")) {
            var2 = this.tntCheckDistance.get();
         } else {
            if (var1.getType() != EntityTypes.TRIDENT
               || !this.checks.enabledFor(TRIDENTS)
               || var1.getData() == mc.player.getId()
               || !(var1.getMovement().lengthSqr() > 1.0E-4)) {
               return;
            }

            var2 = this.tridentCheckDistance.get();
         }

         double var3 = mc.player.getX() - var1.getX();
         double var5 = mc.player.getY() - var1.getY();
         double var7 = mc.player.getZ() - var1.getZ();
         if (!(var3 * var3 + var5 * var5 + var7 * var7 > var2 * var2)) {
            BundleManager var9 = this.getBundleManager();
            if (var9 != null && !var9.isBusy(AUTO_TOTEM)) {
               InteractionHelper.SlotRef var10 = this.findTotemSlot();
               if (var10.valid() && !this.isTotemEquipped()) {
                  this.findTotemSlot(var9, var10);
               }
            }
         }
      }
   }

   private boolean isDangerousAnchor(BlockPos var1) {
      return mc.player.distanceToSqr(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5)
            <= this.anchorCheckDistance.get() * this.anchorCheckDistance.get()
         && mc.level.getBlockState(var1).is(Blocks.RESPAWN_ANCHOR)
         && !(Boolean)mc.level.environmentAttributes().getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, var1);
   }

   private boolean isUsableTotem(ItemStack var1) {
      if (!var1.is(Items.TOTEM_OF_UNDYING)) {
         return false;
      } else {
         return !this.keepEnchanted.get() ? true : !this.isEnchanted(var1) || this.totemCount <= 0;
      }
   }

   public boolean shouldAllowAnchorUse(BlockPos var1) {
      if (!this.isEnabled() || !this.checks.enabledFor(ANCHORS)) {
         return true;
      }

      if (mc.player == null || mc.level == null || mc.gameMode == null) {
         return false;
      }

      if (!this.isDangerousAnchor(var1)) {
         return true;
      }

      BundleManager var2 = this.getBundleManager();
      if (var2 != null && !var2.isBusy(AUTO_TOTEM)) {
         if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            return true;
         }

         if (this.shouldKeepSphere()) {
            return false;
         }

         InteractionHelper.SlotRef var3 = this.findTotemSlot();
         if (var3.valid()) {
            this.findTotemSlot(var2, var3);
         }

         return !var2.isBusy(AUTO_TOTEM) && mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
      } else {
         return false;
      }
   }

   private void resetState() {
      this.previousOffhandSlot = -1;
      this.ticksSinceSwap = 0;
      this.totemCount = 0;
      BundleManager var1 = this.getBundleManager();
      if (var1 != null) {
         var1.cancel(AUTO_TOTEM);
      }
   }

   private void findTotemSlot(BundleManager var1, InteractionHelper.SlotRef var2) {
      if (!mc.player.getOffhandItem().isEmpty() && this.previousOffhandSlot == -1) {
         this.previousOffhandSlot = var2.slot();
      }

      var1.startSwap(AUTO_TOTEM, var2.slot(), 40, BundleManager.BundleBypassMode.fromSetting(this.bypass), null, var2.bundleIndex());
      this.ticksSinceSwap = 0;
   }

   public AutoTotem() {
      super(AUTO_TOTEM_NAME, AUTO_TOTEM_DESCRIPTION, Category.Combat);
      this.healthLevel = new NumberSetting(HEALTH_LEVEL, 4.0F, 1.0F, 20.0F, 0.5F);
      this.healthOnElytra = new NumberSetting(HEALTH_ON_ELYTRA, 8.0F, 1.0F, 20.0F, 0.5F);
      this.returnItem = new BooleanSetting(RETURN_ITEM, true);
      this.dontChangeSphere = new BooleanSetting(DONT_CHANGE_SPHERE, false);
      this.keepEnchanted = new BooleanSetting(KEEP_ENCHANTED, true);
      this.bypass = new ModeSetting(BYPASS, DIRECT, BundleManager.BundleBypassMode.MODE_NAMES);
      this.checks = new BooleanGroupSetting(
         CHECKS_FOR,
         new BooleanSetting(GOLDEN_HEARTS, true),
         new BooleanSetting(CRYSTALS, true),
         new BooleanSetting(FALLING, true),
         new BooleanSetting(ANCHORS, true),
         new BooleanSetting(TRIDENTS, true),
         new BooleanSetting("TNT", true),
         new BooleanSetting(MACE_LABEL, true)
      );
      this.crystalCheckDistance = new NumberSetting(CRYSTAL_CHECK_DISTANCE, 6.0F, 1.0F, 6.0F, 1.0F, () -> this.checks.enabledFor(CRYSTALS));
      this.anchorCheckDistance = new NumberSetting(ANCHOR_CHECK_DISTANCE, 10.0F, 1.0F, 20.0F, 1.0F, () -> this.checks.enabledFor(ANCHORS));
      this.tridentCheckDistance = new NumberSetting(TRIDENT_CHECK_DISTANCE, 10.0F, 1.0F, 20.0F, 1.0F, () -> this.checks.enabledFor(TRIDENTS));
      this.tntCheckDistance = new NumberSetting(TNT_CHECK_DISTANCE, 8.0F, 1.0F, 20.0F, 1.0F, () -> this.checks.enabledFor("TNT"));
      this.maceCheckDistance = new NumberSetting(MACE_CHECK_DISTANCE, 10.0F, 1.0F, 20.0F, 1.0F, () -> this.checks.enabledFor(MACE_LABEL));
      this.previousOffhandSlot = -1;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(
         this.healthLevel, this.healthOnElytra, this.returnItem, this.dontChangeSphere, this.keepEnchanted, this.bypass, this.checks, this.crystalCheckDistance
      );
      this.addSettings(this.anchorCheckDistance, this.tridentCheckDistance, this.tntCheckDistance, this.maceCheckDistance);
   }

   private boolean shouldKeepSphere() {
      return this.dontChangeSphere.get()
         && mc.player.getOffhandItem().is(Items.PLAYER_HEAD)
         && (!this.checks.enabledFor(FALLING) || !(mc.player.fallDistance > 5.0));
   }

   private boolean hasNearbyThreat() {
      for (Entity var2 : mc.level.entitiesForRendering()) {
         if (var2 != mc.player && var2.isAlive()) {
            double var3 = var2.distanceToSqr(mc.player);
            if (this.checks.enabledFor(CRYSTALS)
               && var2.getType() == EntityTypes.END_CRYSTAL
               && var3 <= this.crystalCheckDistance.get() * this.crystalCheckDistance.get()) {
               return true;
            }

            if (this.checks.enabledFor("TNT")
               && var3 <= this.tntCheckDistance.get() * this.tntCheckDistance.get()
               && (var2 instanceof PrimedTnt || var2 instanceof MinecartTNT var5_3 && var5_3.isPrimed())) {
               return true;
            }

            if (this.checks.enabledFor(TRIDENTS)
               && var3 <= this.tridentCheckDistance.get() * this.tridentCheckDistance.get()
               && var2 instanceof ThrownTrident var5
               && var5.getOwner() != mc.player
               && !var5.isNoPhysics()
               && !((AbstractArrowMixin)var5).invokeIsInGround()
               && var5.getDeltaMovement().lengthSqr() > 1.0E-4) {
               return true;
            }

            if (this.checks.enabledFor(MACE_LABEL)
               && var2 instanceof Player var5_2
               && !var5_2.isSpectator()
               && var5_2.getY() > mc.player.getY()
               && var5_2.getMainHandItem().is(Items.MACE)
               && var3 <= this.maceCheckDistance.get() * this.maceCheckDistance.get()) {
               return true;
            }
         }
      }

      return this.checks.enabledFor(ANCHORS) && this.hasNearbyAnchor();
   }

   private boolean isTotemCandidate(ItemStack var1) {
      return !var1.isEmpty() && var1.is(Items.TOTEM_OF_UNDYING) ? !this.keepEnchanted.get() || !this.isEnchanted(var1) || this.totemCount <= 0 : false;
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         BundleManager var2 = this.getBundleManager();
         if (var2 != null && !var2.isBusy(AUTO_TOTEM)) {
            this.ticksSinceSwap++;
            boolean var3 = this.hasNearbyThreat();
            if ((this.shouldKeepSphere() || !var3) && !this.isHealthCritical()) {
               if (this.ticksSinceSwap >= 15) {
                  if (this.previousOffhandSlot != -1 && this.returnItem.get()) {
                     if (!var3) {
                        var2.startSwap(AUTO_TOTEM, this.previousOffhandSlot, 40, BundleManager.BundleBypassMode.fromSetting(this.bypass));
                        this.previousOffhandSlot = -1;
                        this.ticksSinceSwap = 0;
                     }
                  }
               }
            } else {
               this.ticksSinceSwap = 0;
               InteractionHelper.SlotRef var4 = this.findTotemSlot();
               if (var4.valid() && !this.isTotemEquipped()) {
                  this.findTotemSlot(var2, var4);
               }
            }
         }
      } else {
         this.resetState();
      }
   }
}
