package sg.ec;

import sg.mx.LivingEntityMixin3;
import sg.mx.MinecraftMixin2;

public class NoDelay extends Module {
   private static final String NO_DELAY = "No Delay";
   private static final String JUMP = "Прыжок";
   private static final String BLOCK_PLACEMENT = "Постановка блоков";
   private final BooleanGroupSetting modes;
   private static final String NO_JUMP_PLACE_DELAY = "Убирает задержку между прыжками и постановкой блоков";
   private static final String MODES = "Режимы";

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null) {
         if (Boolean.TRUE.equals(this.modes.settingAt(0).get())) {
            ((LivingEntityMixin3)mc.player).setNoJumpDelay(0);
         }

         if (Boolean.TRUE.equals(this.modes.settingAt(1).get())) {
            MinecraftMixin2 var2 = (MinecraftMixin2)mc;
            if (var2.getRightClickDelay() > 0) {
               var2.setRightClickDelay(0);
            }
         }
      }
   }

   public NoDelay() {
      super(NO_DELAY, NO_JUMP_PLACE_DELAY, Category.Player);
      this.modes = new BooleanGroupSetting(MODES, new BooleanSetting(JUMP, true), new BooleanSetting(BLOCK_PLACEMENT, true));
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.modes);
   }
}
