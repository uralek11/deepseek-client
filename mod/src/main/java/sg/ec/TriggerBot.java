package sg.ec;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.EntityHitResult;
import sg.mx.LocalPlayerMixin4;

public class TriggerBot extends Module {
   private int sprintResetTicks;
   private final ModeSetting criticalHits;
   private static final String NAKED = "Голые";
   private final BooleanSetting breakShield;
   private static final String TRIGGER_BOT = "Trigger Bot";
   private static final String FRIENDS_LIST = "Друзья";
   private static final String RAGE = "Rage";
   private static final String LEGIT = "Legit";
   private static final String BOTS = "Боты";
   private static final String MOBS = "Мобы";
   private static final String FLYING_ELYTRA = "Летишь на элитрах";
   private static final String USING_SHIELD = "Используешь щит";
   private static final String TARGET_CONDITIONS = "Условия целей";
   private final BooleanGroupSetting targetConditions;
   private static final String BREAKING_BLOCK = "Ломаешь блок";
   private static final String ONLY_WITH_SPACE = "Только с пробелом";
   private static final String VILLAGERS = "Жители";
   private static final String DONT_ATTACK_IF = "Не атаковать если";
   private static final String ANIMALS = "Животные";
   private static final String PLAYERS = "Игроки";
   private static final String AUTO_ATTACK_TARGET = "Автоматически атакует цель под прицелом";
   private static final String NO_ITEM = "Без предмета";
   private static final String SPRINT_RESET_MODE = "Режим сброса спринта";
   private final BooleanGroupSetting dontAttackIf;
   private static final String DISABLED = "Выключены";
   private static final String CRITICAL_HITS = "Критические удары";
   private static final String TARGETS = "Цели";
   private final ModeSetting sprintResetMode;
   private static final String USING_ITEM = "Используешь предмет";
   private static final String INVISIBLE = "Невидимые";
   private static final String CONTAINER_OPEN = "Открыт контейнер";
   private static final String ALWAYS = "Всегда";
   private final BooleanGroupSetting targets;
   private static final String BREAK_SHIELD = "Ломать щит";

   @Override
   public void onDisable() {
      this.sprintResetTicks = 0;
      super.onDisable();
   }

   private boolean canAttack() {
      if (mc.player.getAttackStrengthScale(0.5F) <= 0.9F) {
         return false;
      } else if (this.criticalHits.isMode(DISABLED) || !CollisionHelper.canCriticalHit()) {
         return true;
      } else {
         return this.criticalHits.isMode(ONLY_WITH_SPACE) && !mc.options.keyJump.isDown() ? true : CollisionHelper.isCriticalFallingWithoutSprint();
      }
   }

   private boolean isValidTarget(LivingEntity var1) {
      if (!var1.isAlive() || var1 == mc.player || var1 instanceof ArmorStand || var1.isSpectator()) {
         return false;
      }

      if (var1.isInvisible() && !this.targetConditions.enabledFor(INVISIBLE)) {
         return false;
      }

      if (var1 instanceof Player var2) {
         boolean var3 = DeepSeekClient.getInstance().getFriendManager().isFriend(var2.getName().getString());
         if (var3 && !this.targetConditions.enabledFor(FRIENDS_LIST)) {
            return false;
         }

         AntiBot var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
         boolean var5 = var4 != null && var4.isEnabled() && var4.isBot(var2);
         return var5 && !this.targetConditions.enabledFor(BOTS)
            ? false
            : isWearingArmor(var2) ? this.targets.enabledFor(PLAYERS) : this.targets.enabledFor(NAKED);
      } else if (var1 instanceof AbstractVillager) {
         return this.targets.enabledFor(VILLAGERS);
      } else {
         return var1 instanceof Animal ? this.targets.enabledFor(ANIMALS) : var1 instanceof Mob && this.targets.enabledFor(MOBS);
      }
   }

   public void onPlayerTick(PlayerTickEvent var1) {
      PacketCriticals var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(PacketCriticals.class);
      if (var2 != null && var2.isEnabled()) {
         this.attackTarget();
      }
   }

   private boolean shouldSkipAttack() {
      if (this.dontAttackIf.enabledFor(USING_ITEM) && mc.player.isUsingItem()) {
         return true;
      } else if (this.dontAttackIf.enabledFor(USING_SHIELD) && mc.player.isBlocking()) {
         return true;
      } else if (this.dontAttackIf.enabledFor(BREAKING_BLOCK) && mc.gameMode.isDestroying()) {
         return true;
      } else if (this.dontAttackIf.enabledFor(NO_ITEM) && mc.player.getMainHandItem().isEmpty()) {
         return true;
      } else {
         return this.dontAttackIf.enabledFor(FLYING_ELYTRA) && mc.player.isFallFlying()
            ? true
            : this.dontAttackIf.enabledFor(CONTAINER_OPEN) && mc.gui.screen() != null;
      }
   }

   public TriggerBot() {
      super(TRIGGER_BOT, AUTO_ATTACK_TARGET, Category.Combat);
      this.targets = new BooleanGroupSetting(
         TARGETS,
         new BooleanSetting(PLAYERS, true),
         new BooleanSetting(NAKED, true),
         new BooleanSetting(ANIMALS, true),
         new BooleanSetting(MOBS, true),
         new BooleanSetting(VILLAGERS, true)
      );
      this.targetConditions = new BooleanGroupSetting(
         TARGET_CONDITIONS, new BooleanSetting(INVISIBLE, false), new BooleanSetting(FRIENDS_LIST, false), new BooleanSetting(BOTS, false)
      );
      this.dontAttackIf = new BooleanGroupSetting(
         DONT_ATTACK_IF,
         new BooleanSetting(USING_ITEM, false),
         new BooleanSetting(USING_SHIELD, false),
         new BooleanSetting(BREAKING_BLOCK, false),
         new BooleanSetting(NO_ITEM, false),
         new BooleanSetting(FLYING_ELYTRA, false),
         new BooleanSetting(CONTAINER_OPEN, false)
      );
      this.criticalHits = new ModeSetting(CRITICAL_HITS, DISABLED, DISABLED, ALWAYS, ONLY_WITH_SPACE);
      this.sprintResetMode = new ModeSetting(SPRINT_RESET_MODE, LEGIT, LEGIT, RAGE);
      this.breakShield = new BooleanSetting(BREAK_SHIELD, true);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PlayerTickEvent.class, this::onPlayerTick);
      EventBus.subscribe(this, SprintEvent.class, this::onSprint);
      this.addSettings(this.targets, this.targetConditions, this.dontAttackIf, this.criticalHits, this.sprintResetMode, this.breakShield);
   }

   private void attackTarget() {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (!this.shouldSkipAttack()) {
            if (mc.hitResult instanceof EntityHitResult var1 && var1.getEntity() instanceof LivingEntity var2) {
               if (this.isValidTarget(var2) && this.canAttack()) {
                  if (mc.player.isUsingItem()) {
                     mc.gameMode.releaseUsingItem(mc.player);
                  }

                  if (this.handleSprintReset()) {
                     mc.gameMode.attack(mc.player, var2);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     this.tryBreakShield(var2);
                  }
               }
            }
         }
      }
   }

   private boolean handleSprintReset() {
      boolean var1 = ((LocalPlayerMixin4)mc.player).getWasSprinting() && !mc.player.isUnderWater() && !mc.player.isInLava() && !mc.player.isSwimming();
      if (!var1) {
         return true;
      }

      switch ((String)this.sprintResetMode.get()) {
         case RAGE:
            this.sprintResetTicks = 2;
            ((LocalPlayerMixin4)mc.player).setWasSprinting(false);
            mc.player.setSprinting(false);
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, Action.STOP_SPRINTING));
            break;
         case LEGIT:
            mc.player.setSprinting(false);
            this.sprintResetTicks = 2;
            if (((LocalPlayerMixin4)mc.player).getWasSprinting()) {
               return false;
            }
      }

      return true;
   }

   public void onSprint(SprintEvent var1) {
      if (this.sprintResetTicks > 0) {
         var1.setSprinting(false);
         this.sprintResetTicks--;
      }
   }

   public void onUpdate(UpdateEvent var1) {
      PacketCriticals var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(PacketCriticals.class);
      if (var2 == null || !var2.isEnabled()) {
         this.attackTarget();
      }
   }

   private static boolean isWearingArmor(Player var0) {
      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var5 = var0.getItemBySlot(var4);
         Equippable var6 = (Equippable)var5.get(DataComponents.EQUIPPABLE);
         if (!var5.isEmpty() && var6 != null && var6.slot().isArmor()) {
            return true;
         }
      }

      return false;
   }

   private void tryBreakShield(LivingEntity var1) {
      if (this.breakShield.get() && var1 instanceof Player var2 && var2.isBlocking() && var2.getUseItem().is(Items.SHIELD)) {
         int var3 = InteractionHelper.findAxeSlot();
         if (var3 >= 0) {
            int var4 = mc.player.getInventory().getSelectedSlot();
            if (var3 < 9) {
               mc.player.getInventory().setSelectedSlot(var3);
               mc.gameMode.attack(mc.player, var2);
               mc.player.swing(InteractionHand.MAIN_HAND);
               mc.player.getInventory().setSelectedSlot(var4);
            } else {
               int var5 = mc.player.containerMenu.containerId;
               mc.gameMode.handleContainerInput(var5, var3, var4, ContainerInput.SWAP, mc.player);
               mc.gameMode.attack(mc.player, var2);
               mc.player.swing(InteractionHand.MAIN_HAND);
               mc.gameMode.handleContainerInput(var5, var3, var4, ContainerInput.SWAP, mc.player);
            }
         }
      }
   }
}
