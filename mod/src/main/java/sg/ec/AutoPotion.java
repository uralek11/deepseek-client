package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoPotion extends Module {
   private static final String FIRE_RESISTANCE_LABEL = "Огнестойкость";
   private static final String SPEED_LABEL = "Скорость";
   private static final String STRENGTH_LABEL = "Сила";
   private static final String CONST_THROW = "Бросать";
   private static final String ONLY_IN_PVP = "Только при пвп";
   private int tickCounter;
   private final BooleanSetting onlyInPvp;
   private final BooleanGroupSetting booleanGroupSetting;
   private static final String POTION_ROTATION_DESCRIPTION = "Бросает зелья скорости, силы и огнеупора из хотбара под ротацию";
   private static final String AUTO_POTION = "Auto Potion";
   private static final int HOTBAR_SIZE = 9;

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null && mc.getConnection() != null) {
         this.tickCounter++;
         if (!this.onlyInPvp.get() || PvpTimerTracker.isPvpActive()) {
            if (this.tickCounter >= 20) {
               if (!MovementUtil.hasSpaceBelow(0.5F)) {
                  List<Integer> var2 = new ArrayList<>();
                  this.isHotbarSlot(var2, Boolean.TRUE.equals(this.booleanGroupSetting.enabledFor(SPEED_LABEL)), MobEffects.SPEED);
                  this.isHotbarSlot(var2, Boolean.TRUE.equals(this.booleanGroupSetting.enabledFor(STRENGTH_LABEL)), MobEffects.STRENGTH);
                  this.isHotbarSlot(var2, Boolean.TRUE.equals(this.booleanGroupSetting.enabledFor(FIRE_RESISTANCE_LABEL)), MobEffects.FIRE_RESISTANCE);
                  if (!var2.isEmpty()) {
                     this.getRotationManager().rotateTo(new Angle(mc.player.getYRot(), 90.0F), 360.0F, 10);
                     if (!(new Angle(mc.player).lerpVector(Angle.fromVector()) > 1.0)) {
                        int var3 = mc.player.getInventory().getSelectedSlot();

                        for (int var5 : var2) {
                           if (isHotbarSlot(var5)) {
                              this.selectSlot(var5);
                              InteractionHelper.useItemFromInventory(InteractionHand.MAIN_HAND);
                           }
                        }

                        this.selectSlot(var3);
                        this.tickCounter = 0;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.tickCounter = 20;
   }

   private void selectSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private static boolean isHotbarSlot(int var0) {
      return var0 >= 0 && var0 < 9;
   }

   private void isHotbarSlot(List<Integer> var1, boolean var2, Holder<MobEffect> var3) {
      if (var2 && !mc.player.hasEffect(var3)) {
         int var4 = InteractionHelper.findPotionSlot(var3);
         if (isHotbarSlot(var4) && !var1.contains(var4)) {
            var1.add(var4);
         }
      }
   }

   public AutoPotion() {
      super(AUTO_POTION, POTION_ROTATION_DESCRIPTION, Category.Combat);
      this.booleanGroupSetting = new BooleanGroupSetting(
         CONST_THROW, new BooleanSetting(SPEED_LABEL, true), new BooleanSetting(STRENGTH_LABEL, true), new BooleanSetting(FIRE_RESISTANCE_LABEL, true)
      );
      this.onlyInPvp = new BooleanSetting(ONLY_IN_PVP, true);
      this.tickCounter = 20;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.onlyInPvp, this.booleanGroupSetting);
   }
}
