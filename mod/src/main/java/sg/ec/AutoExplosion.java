package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoExplosion extends Module {
   private static final String OBSIDIAN_LABEL = "Обсидиан";
   private static final String FRIENDS = "Друзей";
   private final KeybindSetting obsidian2;
   private boolean skipPlacementTick;
   private static final String PACKET_SWAP = "Пакетный свап (инвентарь)";
   private static final String CRYSTAL = "Кристалл";
   private static final String AUTO_CRYSTAL = "Автоматически взрывает кристаллы";
   private final KeybindSetting crystal;
   private static final String AUTO_EXPLOSION = "Auto Explosion";
   private static final String ITEMS = "Предметы";
   private static final String TO_HAND_HOTBAR = "В руку (хотбар)";
   private static final String SELF = "Себя";
   private BlockPos pendingCrystalPos;
   private static final String CHECK_RADIUS = "Радиус проверки";
   private static final String CRYSTAL_SOURCE = "Источник кристалла";
   private final ModeSetting crystalSource;
   private int crystalSlot;
   private static final String PLACE_CRYSTAL = "Ставить кристалл";
   private static final String NO_EXPLODE = "Не взрывать";
   private boolean restoreSlotPending;
   private final BooleanGroupSetting noExplode;
   private final KeybindSetting placeCrystal;
   private AABB aABB;
   private final NumberSetting checkRadius;
   private final BooleanSetting placeObsidianCrystal;
   private long lastPlaceTime;
   private int savedHotbarSlot;
   private static final String PLACE_OBSIDIAN_CRYSTAL = "Ставить обсидиан и кристалл";

   private void onKeyInput(KeyInputEvent var1) {
      if (!var1.isPressed()) {
         if (mc.player != null && mc.level != null) {
            if (mc.gui.screen() == null) {
               if (this.placeObsidianCrystal.get()) {
                  int var2 = var1.getKeyCode();
                  if (var2 == this.crystal.get()) {
                     this.tryPlaceCrystal();
                  } else {
                     if (var2 == this.obsidian2.get()) {
                        this.placeObsidian();
                     }
                  }
               } else if (this.placeCrystal.get() != -1 && var1.getKeyCode() == this.placeCrystal.get()) {
                  this.tryPlaceCrystal();
               }
            }
         }
      }
   }

   private boolean hasValuableItemsNearby(BlockPos var1) {
      if (mc.level == null) {
         return false;
      }

      double var2 = this.checkRadius.get().floatValue();
      AABB var4 = new AABB(
         var1.getX() - var2, var1.getY() - var2, var1.getZ() - var2, var1.getX() + var2 + 1.0, var1.getY() + var2 + 2.0, var1.getZ() + var2 + 1.0
      );

      for (Entity var6 : mc.level.getEntities((Entity)null, var4)) {
         if (var6 instanceof ItemEntity var7) {
            Item var8 = var7.getItem().getItem();
            if (isValuableItem(var8)) {
               return true;
            }
         }
      }

      return false;
   }

   public AutoExplosion() {
      super(AUTO_EXPLOSION, AUTO_CRYSTAL, Category.Combat);
      this.noExplode = new BooleanGroupSetting(
         NO_EXPLODE, new BooleanSetting(SELF, true), new BooleanSetting(FRIENDS, false), new BooleanSetting(ITEMS, true)
      );
      this.checkRadius = new NumberSetting(CHECK_RADIUS, 6.0F, 1.0F, 20.0F, 0.5F);
      this.placeObsidianCrystal = new BooleanSetting(PLACE_OBSIDIAN_CRYSTAL, false);
      this.placeCrystal = new KeybindSetting(PLACE_CRYSTAL, () -> !this.placeObsidianCrystal.get());
      this.obsidian2 = new KeybindSetting(OBSIDIAN_LABEL, () -> this.placeObsidianCrystal.get());
      this.crystal = new KeybindSetting(CRYSTAL, () -> this.placeObsidianCrystal.get());
      this.crystalSource = new ModeSetting(CRYSTAL_SOURCE, TO_HAND_HOTBAR, () -> !this.placeObsidianCrystal.get(), TO_HAND_HOTBAR, PACKET_SWAP);
      EventBus.subscribe(this, ObsidianPlaceEvent.class, this::onBlockUse);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, BlockUseEvent.class, this::onBlockUse);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      this.addSettings(this.noExplode, this.checkRadius, this.placeObsidianCrystal, this.placeCrystal, this.obsidian2, this.crystal, this.crystalSource);
   }

   private boolean isSafeToExplode(BlockPos var1) {
      if (var1 == null) {
         return false;
      } else if (Boolean.TRUE.equals(this.noExplode.enabledFor(SELF)) && mc.player.getY() > var1.getY()) {
         return false;
      } else {
         return Boolean.TRUE.equals(this.noExplode.enabledFor(FRIENDS)) && this.isFriendNear(var1)
            ? false
            : !Boolean.TRUE.equals(this.noExplode.enabledFor(ITEMS)) || !this.hasValuableItemsNearby(var1);
      }
   }

   private void onBlockUse(BlockUseEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (!mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.END_CRYSTAL))) {
            BlockPos var2 = var1.getHitResult().getBlockPos();
            Block var3 = mc.level.getBlockState(var2).getBlock();
            if (var3 == Blocks.OBSIDIAN || var3 == Blocks.BEDROCK) {
               if (!this.isSafeToExplode(var2)) {
                  return;
               }

               this.aABB = new AABB(var2.above()).inflate(0.1);
            }
         }
      }
   }

   private void placeObsidian() {
      if (mc.hitResult != null && mc.hitResult.getType() == Type.BLOCK) {
         BlockHitResult var1 = (BlockHitResult)mc.hitResult;
         BlockPos var2 = var1.getBlockPos();
         Direction var3 = var1.getDirection();
         BlockPos var4 = var2.relative(var3);
         if (mc.level.getBlockState(var4).canBeReplaced()) {
            int var5 = InteractionHelper.findItemSlot(Items.OBSIDIAN);
            if (var5 != -1) {
               this.onBlockUse(var5, () -> {
                  mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var1);
                  mc.player.swing(InteractionHand.MAIN_HAND);
               });
            }
         }
      }
   }

   private void tryPlaceCrystal() {
      long var1 = System.currentTimeMillis();
      if (var1 - this.lastPlaceTime >= 100L) {
         this.lastPlaceTime = var1;
         if (mc.hitResult != null && mc.hitResult.getType() == Type.BLOCK) {
            BlockHitResult var3 = (BlockHitResult)mc.hitResult;
            BlockPos var4 = var3.getBlockPos();
            Block var5 = mc.level.getBlockState(var4).getBlock();
            if (var5 == Blocks.OBSIDIAN || var5 == Blocks.BEDROCK) {
               BlockPos var6 = var4.above();
               if (mc.level.getBlockState(var6).isAir() && mc.level.getBlockState(var6.above()).isAir()) {
                  if (!mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.END_CRYSTAL))) {
                     int var7 = InteractionHelper.findItemSlot(Items.END_CRYSTAL);
                     if (var7 != -1) {
                        if (this.placeObsidianCrystal.get()) {
                           this.onBlockUse(var7, () -> this.onBlockUse(var4, Direction.UP, InteractionHand.MAIN_HAND));
                        } else if (this.crystalSource.isMode(TO_HAND_HOTBAR)) {
                           int var8 = mc.player.getInventory().getSelectedSlot();
                           if (var7 == var8) {
                              this.onBlockUse(var4, Direction.UP, InteractionHand.MAIN_HAND);
                           } else if (var7 < 9) {
                              mc.player.getInventory().setSelectedSlot(var7);
                              ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
                              this.onBlockUse(var4, Direction.UP, InteractionHand.MAIN_HAND);
                              mc.player.getInventory().setSelectedSlot(var8);
                              ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
                           } else {
                              this.onBlockUse(var7, () -> this.onBlockUse(var4, Direction.UP, InteractionHand.MAIN_HAND));
                           }
                        } else {
                           this.onBlockUse(var7, () -> this.onBlockUse(var4, Direction.UP, InteractionHand.MAIN_HAND));
                        }

                        if (this.isSafeToExplode(var4)) {
                           this.aABB = new AABB(var4.above()).inflate(0.1);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void onBlockUse(BlockPos var1, Direction var2, InteractionHand var3) {
      Vec3 var4 = new Vec3(var1.getX() + 0.5, var1.getY() + 1.0, var1.getZ() + 0.5);
      BlockHitResult var5 = new BlockHitResult(var4, var2, var1, false);
      mc.gameMode.useItemOn(mc.player, var3, var5);
      mc.player.swing(var3);
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.restoreSlotPending) {
            this.restoreSlotPending = false;
            mc.player.getInventory().setSelectedSlot(this.savedHotbarSlot);
            ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
         } else if (this.pendingCrystalPos != null) {
            if (mc.level.getBlockState(this.pendingCrystalPos).isAir()) {
               this.pendingCrystalPos = null;
            } else if (this.skipPlacementTick) {
               this.skipPlacementTick = false;
            } else {
               if (!this.isSafeToExplode(this.pendingCrystalPos)) {
                  this.pendingCrystalPos = null;
                  return;
               }

               Vec3 var2 = mc.player.getEyePosition(1.0F);
               Vec3 var3_2 = CollisionHelper.clampToBox(var2, new AABB(this.pendingCrystalPos));
               Vec3 var4 = var3_2.subtract(var2);
               float var5 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var4.z, var4.x)) - 90.0);
               float var6 = (float)(-Math.toDegrees(Math.atan2(var4.y, Math.hypot(var4.x, var4.z))));
               this.getRotationManager().rotateTo(new Angle(var5, var6), 180.0F, 6);
               this.savedHotbarSlot = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(this.crystalSlot);
               ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               var4 = var4.scale(-1.0);
               Direction var7 = Direction.getApproximateNearest((float)var4.x, (float)var4.y, (float)var4.z);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var3_2, var7, this.pendingCrystalPos, false));
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.restoreSlotPending = true;
               this.pendingCrystalPos = null;
            }
         }

         if (this.aABB != null) {
            for (Entity var3 : mc.level.entitiesForRendering()) {
               if (var3 instanceof EndCrystal && this.aABB.contains(var3.position())) {
                  if (!this.canAttackCrystal(var3)) {
                     this.aABB = null;
                     return;
                  }

                  if (!var3.getBoundingBox().contains(mc.player.getEyePosition(1.0F))) {
                     Vec3 var4 = CollisionHelper.getVectorToEntity(var3);
                     float var5 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var4.z, var4.x)) - 90.0);
                     float var6 = (float)(-Math.toDegrees(Math.atan2(var4.y, Math.hypot(var4.x, var4.z))));
                     this.getRotationManager().rotateTo(new Angle(var5, var6), 180.0F, 6);
                  }

                  mc.gameMode.attack(mc.player, var3);
                  mc.player.swing(InteractionHand.MAIN_HAND);
                  this.aABB = null;
                  return;
               }
            }
         }
      }
   }

   public void onBlockUse(ObsidianPlaceEvent var1) {
      if (mc.player != null) {
         if (var1.getBlock() == Blocks.OBSIDIAN) {
            if (mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.END_CRYSTAL))) {
               return;
            }

            int var2 = InteractionHelper.findItemSlot(Items.END_CRYSTAL);
            if (var2 == -1) {
               return;
            }

            if (var2 < 9) {
               this.pendingCrystalPos = var1.getPos();
               this.crystalSlot = var2;
            }
         }

         this.skipPlacementTick = true;
      }
   }

   private void onBlockUse(int var1, Runnable var2) {
      int var3 = mc.player.getInventory().getSelectedSlot();
      if (var1 < 9) {
         mc.player.getInventory().setSelectedSlot(var1);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
         var2.run();
         mc.player.getInventory().setSelectedSlot(var3);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      } else {
         int var4 = mc.player.containerMenu.containerId;
         mc.gameMode.handleContainerInput(var4, var1, var3, ContainerInput.SWAP, mc.player);
         var2.run();
         mc.gameMode.handleContainerInput(var4, var1, var3, ContainerInput.SWAP, mc.player);
      }
   }

   private static boolean isValuableItem(Item var0) {
      return var0 == Items.NETHERITE_HELMET
         || var0 == Items.NETHERITE_CHESTPLATE
         || var0 == Items.NETHERITE_LEGGINGS
         || var0 == Items.NETHERITE_BOOTS
         || var0 == Items.DIAMOND_HELMET
         || var0 == Items.DIAMOND_CHESTPLATE
         || var0 == Items.DIAMOND_LEGGINGS
         || var0 == Items.DIAMOND_BOOTS
         || var0 == Items.NETHERITE_SWORD
         || var0 == Items.DIAMOND_SWORD
         || var0 == Items.NETHERITE_PICKAXE
         || var0 == Items.DIAMOND_PICKAXE
         || var0 == Items.NETHERITE_SHOVEL
         || var0 == Items.DIAMOND_SHOVEL
         || var0 == Items.NETHERITE_AXE
         || var0 == Items.DIAMOND_AXE
         || var0 == Items.TOTEM_OF_UNDYING
         || var0 == Items.END_CRYSTAL
         || var0 == Items.ENCHANTED_GOLDEN_APPLE
         || var0 == Items.GOLDEN_APPLE
         || var0 == Items.ENDER_PEARL
         || var0 == Items.TRIDENT
         || var0 == Items.CROSSBOW
         || var0 == Items.ELYTRA;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.pendingCrystalPos = null;
      this.restoreSlotPending = false;
      this.aABB = null;
      this.skipPlacementTick = false;
   }

   private boolean isFriendNear(BlockPos var1) {
      if (mc.level != null && mc.player != null) {
         Vec3 var2 = new Vec3(var1.getX() + 0.5, var1.getY() + 1, var1.getZ() + 0.5);
         double var3 = this.checkRadius.get().floatValue();
         double var5 = var3 * var3;

         for (Player var8 : mc.level.players()) {
            if (var8 != mc.player
               && DeepSeekClient.getInstance().getFriendManager().isFriend(var8.getName().getString())
               && var8.position().distanceToSqr(var2) <= var5) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean canAttackCrystal(Entity var1) {
      if (var1 == null) {
         return false;
      }

      BlockPos var2 = var1.blockPosition();
      return Boolean.TRUE.equals(this.noExplode.enabledFor(FRIENDS)) && this.isFriendNear(var2)
         ? false
         : !Boolean.TRUE.equals(this.noExplode.enabledFor(ITEMS)) || !this.hasValuableItemsNearby(var2);
   }
}
