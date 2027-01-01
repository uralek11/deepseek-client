package sg.ec;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

public class Speed extends Module {
   private static final String BOOST_VALUE = "Значение буста";
   private static final String AUTO_JUMP = "Авто прыжок";
   private static final String SPEED_NAME = "Speed";
   private static final String SPEED_Y = "Скорость Y";
   private static final String BOAT = "Boat";
   private final NumberSetting speedZ;
   private static final String SPEED_X = "Скорость X";
   private static final String METAHVH = "MetaHvH";
   private static final String CUSTOM = "Custom";
   private static final String ATTRIBUTEMODIFIERS = "AttributeModifiers";
   private final NumberSetting speed3;
   private static final String GOD_ORB = "Шар GOD";
   private static final String BOOST_DURATION = "Длительность буста";
   private static final String MODE = "Режим";
   private static final String RUBIKS_CUBE = "КУБИК-РУБИК";
   public final ModeSetting mode2;
   private static final String SPEED_UP_MOVEMENT = "Ускоряет передвижение в выбранном режиме";
   private static final String RANGE = "Радиус действия";
   private final ModeSetting mode;
   private final BooleanSetting autoJump;
   private final DamageTracker damageTracker;
   private final NumberSetting boostValue;
   private static final String VENOM_TALISMAN = "Талисман Венома";
   private final NumberSetting boostDuration;
   private final NumberSetting range;
   private static final String AMOUNT_3_0D_SLOT_HEAD_ATTRIBUTENAME_MINECRAFT_GE = ":[{Amount:3.0d,Slot:\"head\",AttributeName:\"minecraft:generic.armor\",Operation:0,UUID:[I;427683850,761809167,-1124274585,-962634053]";
   private final NumberSetting speedX;
   private final BooleanSetting damageBoost;
   private static final String CONST_DEFAULT = "Default";
   private static final String MOTION = "Motion";
   private static final String AMOUNT_3_5D_SLOT_HEAD_ATTRIBUTENAME_MINECRAFT_GE = ":[{Amount:3.5d,Slot:\"head\",AttributeName:\"minecraft:generic.armor\",Operation:0,UUID:[I;-368453572,-1112977890,-1779712266,-159547550]";
   private static final String GRIM = "Grim";
   private final NumberSetting speed4;
   private static final String SPEED_LABEL = "Скорость";
   private static final String CHAMPION_ORB = "Шар CHAMPION";
   private final NumberSetting speedY;
   private static final String DAMAGE_BOOST = "Буст с дамагом";
   private static final String SPEED_Z = "Скорость Z";
   private static final String HERCULES_ORB_2 = "Шар Геракла 2";

   public void onMove(MoveEvent var1) {
      if (this.mode2.isMode(GRIM)) {
         if (mc.player != null && mc.level != null && MovementUtil.hasMovementInput()) {
            AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
            LivingEntity var3 = var2 != null && var2.isEnabled() ? var2.findTarget() : null;
            if (var3 != null) {
               int var4 = 0;

               for (Entity var6 : mc.level.entitiesForRendering()) {
                  if (var6 != mc.player
                     && !(var6 instanceof ArmorStand)
                     && (var6 instanceof LivingEntity || var6 instanceof AbstractBoat)
                     && mc.player.getBoundingBox().inflate(0.5).intersects(var6.getBoundingBox())) {
                     var4++;
                  }
               }

               double var5 = MovementUtil.computeMovementYaw(true);
               double var7 = 0.07 * var4;
               double var9 = -Math.sin(var5) * var7;
               double var11 = Math.cos(var5) * var7;
               mc.player.push(var9, 0.0, var11);
               var1.getMotion().x += var9;
               var1.getMotion().z += var11;
            }
         }
      }
   }

   public Speed() {
      super(SPEED_NAME, SPEED_UP_MOVEMENT, Category.Movement);
      this.mode2 = new ModeSetting(MODE, GRIM, GRIM, MOTION, METAHVH, BOAT);
      this.speed4 = new NumberSetting(SPEED_LABEL, 0.15F, 0.1F, 0.5F, 0.01F, () -> this.mode2.isMode(MOTION));
      this.autoJump = new BooleanSetting(AUTO_JUMP, true, () -> this.mode2.isMode(MOTION));
      this.mode = new ModeSetting(MODE, CONST_DEFAULT, () -> this.mode2.isMode(METAHVH), CONST_DEFAULT, CUSTOM);
      this.speed3 = new NumberSetting(SPEED_LABEL, 0.2F, 0.2F, 1.05F, 0.01F, () -> this.mode2.isMode(METAHVH) && this.mode.isMode(CUSTOM));
      this.damageBoost = new BooleanSetting(DAMAGE_BOOST, false, () -> this.mode2.isMode(METAHVH));
      this.boostValue = new NumberSetting(BOOST_VALUE, 0.7F, 0.1F, 5.0F, 0.1F, () -> this.mode2.isMode(METAHVH) && this.damageBoost.get());
      this.boostDuration = new NumberSetting(BOOST_DURATION, 700.0F, 100.0F, 2000.0F, 100.0F, () -> this.mode2.isMode(METAHVH) && this.damageBoost.get());
      this.range = new NumberSetting(RANGE, 0.75F, 0.1F, 2.0F, 0.05F, () -> this.mode2.isMode(BOAT));
      this.speedX = new NumberSetting(SPEED_X, 1.7F, 1.0F, 3.0F, 0.1F, () -> this.mode2.isMode(BOAT));
      this.speedY = new NumberSetting(SPEED_Y, 1.6F, 1.0F, 3.0F, 0.1F, () -> this.mode2.isMode(BOAT));
      this.speedZ = new NumberSetting(SPEED_Z, 1.7F, 1.0F, 3.0F, 0.1F, () -> this.mode2.isMode(BOAT));
      this.damageTracker = new DamageTracker();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, MoveEvent.class, this::onMove);
      EventBus.subscribe(this, MoveSpeedEvent.class, this::onMove);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
      this.addSettings(
         this.mode2,
         this.speed4,
         this.autoJump,
         this.mode,
         this.speed3,
         this.damageBoost,
         this.boostValue,
         this.boostDuration,
         this.range,
         this.speedX,
         this.speedY,
         this.speedZ
      );
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         switch ((String)this.mode2.get()) {
            case MOTION:
               this.applyMotionSpeed();
               break;
            case METAHVH:
               this.applyMetaHvhSpeed();
         }
      }
   }

   private void applyMetaHvhSpeed() {
      if (!mc.player.isFallFlying()) {
         ItemStack var1 = mc.player.getOffhandItem();
         MobEffectInstance var2 = mc.player.getEffect(MobEffects.SPEED);
         MobEffectInstance var3 = mc.player.getEffect(MobEffects.SLOWNESS);
         String var4 = var1.getHoverName().getString();
         float var5 = 0.0F;
         if (this.mode.isMode(CONST_DEFAULT)) {
            if (var2 != null) {
               int var6 = var2.getAmplifier();
               if (var6 == 2) {
                  var5 = this.isBoostItem(var4) ? 0.49665F : 0.41598004F;
               } else if (var6 == 1) {
                  var5 = this.isBoostItem(var4) ? 0.43F : 0.36F;
               } else {
                  var5 = this.isBoostItem(var4) ? 0.2924F : 0.24480002F;
               }
            } else {
               var5 = this.isBoostItem(var4) ? 0.2924F : 0.24480002F;
            }
         } else if (this.mode.isMode(CUSTOM)) {
            var5 = this.speed3.get();
         }

         if (var3 != null) {
            var5 *= 0.835F;
         }

         if (!mc.player.onGround()) {
            var5 *= 1.435F;
         }

         if (this.damageBoost.get()) {
            this.damageTracker.tickDamageBoost(this.boostDuration.get().longValue());
            if (this.damageTracker.isDamageBoostActive()) {
               var5 += this.boostValue.get() / 10.0F;
            }
         }

         if (this.hasArmorHead()) {
            var5 /= 1.3F;
         }

         MovementUtil.setSpeed(var5);
      }
   }

   private boolean hasHighArmorHead(ItemStack var1) {
      if (var1.is(Items.PLAYER_HEAD) && var1.has(DataComponents.CUSTOM_DATA)) {
         String var2 = ((CustomData)var1.get(DataComponents.CUSTOM_DATA)).copyTag().toString();
         if (!var2.contains(ATTRIBUTEMODIFIERS)) {
            return false;
         }

         try {
            return var2.split(ATTRIBUTEMODIFIERS, 2)[1].startsWith(AMOUNT_3_5D_SLOT_HEAD_ATTRIBUTENAME_MINECRAFT_GE);
         } catch (Exception var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean isBoostItem(String var1) {
      return var1.contains(HERCULES_ORB_2)
         || var1.contains(CHAMPION_ORB)
         || var1.contains(GOD_ORB)
         || var1.contains(VENOM_TALISMAN)
         || var1.contains(RUBIKS_CUBE);
   }

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (this.mode2.isMode(METAHVH) && this.damageBoost.get() && var1.isReceive()) {
         this.damageTracker.onPacket(var1);
      }
   }

   private boolean hasLowArmorHead(ItemStack var1) {
      if (var1.is(Items.PLAYER_HEAD) && var1.has(DataComponents.CUSTOM_DATA)) {
         String var2 = ((CustomData)var1.get(DataComponents.CUSTOM_DATA)).copyTag().toString();
         if (!var2.contains(ATTRIBUTEMODIFIERS)) {
            return false;
         }

         try {
            return var2.split(ATTRIBUTEMODIFIERS, 2)[1].startsWith(AMOUNT_3_0D_SLOT_HEAD_ATTRIBUTENAME_MINECRAFT_GE);
         } catch (Exception var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   public void onMove(MoveSpeedEvent var1) {
      if (this.mode2.isMode(BOAT)) {
         if (mc.player != null && mc.level != null) {
            boolean var2 = !mc.level
               .getEntitiesOfClass(AbstractBoat.class, mc.player.getBoundingBox().inflate(this.range.get().floatValue()), var0 -> true)
               .isEmpty();
            if (var2) {
               Vec3 var3 = mc.player.getDeltaMovement();
               mc.player
                  .setDeltaMovement(var3.x * this.speedX.get().floatValue(), var3.y * this.speedY.get().floatValue(), var3.z * this.speedZ.get().floatValue());
            }
         }
      }
   }

   private boolean hasArmorHead() {
      ItemStack var1 = mc.player.getItemBySlot(EquipmentSlot.HEAD);
      return this.hasLowArmorHead(var1) || this.hasHighArmorHead(var1);
   }

   private void applyMotionSpeed() {
      if (!mc.player.isFallFlying()) {
         if (MovementUtil.hasMovementInput()) {
            if (mc.player.onGround() && this.autoJump.get()) {
               mc.player.jumpFromGround();
            }

            MovementUtil.setSpeed(this.speed4.get().floatValue());
         }
      }
   }
}
