package sg.ec;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

public class HitSound extends Module {
   private static final String PITCH_SETTING = "Высота";
   private static final String SOUND_CRIT = "Крит";
   private static final float PERCENT_DIVISOR = 100.0F;
   private static final String SOUND_EXP = "Опыт";
   private static final String SOUND_HIT_NAME = "Попадание";
   private static final float MAX_VOLUME = 100.0F;
   private static final String MODULE_DESCRIPTION = "Проигрывает звук при атаке";
   private static final long COOLDOWN_MS = 50L;
   private static final String SOUND_CRIT_DEFAULT = "Крит";
   private long lastSoundTime;
   private static final float PITCH_STEP = 0.1F;
   private static final float MIN_PITCH = 0.5F;
   private static final String SOUND_SETTING = "Звук";
   private static final String SOUND_EXP_NAME = "Опыт";
   private final NumberSetting volume;
   private final NumberSetting height;
   private static final String SOUND_HIT = "Попадание";
   private static final String MODULE_NAME = "Hit Sound";
   private final ModeSetting sound;
   private static final String VOLUME_SETTING = "Громкость";
   private static final float DEFAULT_VOLUME = 50.0F;

   public void onAttack(AttackEvent var1) {
      if (!var1.isCancelled() && var1.getTarget() instanceof LivingEntity && mc.player != null && mc.level != null) {
         if (System.currentTimeMillis() - this.lastSoundTime >= COOLDOWN_MS) {
            this.lastSoundTime = System.currentTimeMillis();

            SoundEvent var2 = switch ((String)this.sound.get()) {
               case SOUND_HIT_NAME -> SoundEvents.ARROW_HIT_PLAYER;
               case SOUND_EXP_NAME -> SoundEvents.EXPERIENCE_ORB_PICKUP;
               default -> SoundEvents.PLAYER_ATTACK_CRIT;
            };
            mc.level.playLocalSound(mc.player, var2, mc.player.getSoundSource(), this.volume.get() / PERCENT_DIVISOR, this.height.get());
         }
      }
   }

   public HitSound() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Visuals);
      this.sound = new ModeSetting(SOUND_SETTING, SOUND_CRIT_DEFAULT, SOUND_CRIT, SOUND_HIT, SOUND_EXP);
      this.volume = new NumberSetting(VOLUME_SETTING, DEFAULT_VOLUME, 0.0F, MAX_VOLUME, 1.0F);
      this.height = new NumberSetting(PITCH_SETTING, 1.0F, MIN_PITCH, 2.0F, PITCH_STEP);
      EventBus.subscribe(this, AttackEvent.class, this::onAttack, 4);
      this.addSettings(this.sound, this.volume, this.height);
   }
}
