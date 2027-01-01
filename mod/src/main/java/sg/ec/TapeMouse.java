package sg.ec;

import sg.mx.MinecraftMixin2;

public class TapeMouse extends Module {
   private static final String DELAY_TICKS = "Задержка (тики)";
   private static final String RIGHT = "Правая";
   private static final String LEFT = "Левая";
   private static final String CLICK_EMULATION = "Циклически эмулирует зажатые ЛКМ или ПКМ с задержкой в тиках";
   public static ModeSetting buttonMode = new ModeSetting("Клавиша", LEFT, LEFT, TapeMouse.RIGHT);
   public static NumberSetting delayTicks = new NumberSetting(DELAY_TICKS, 1.0F, 1.0F, 30.0F, 1.0F);
   private static final String TAPE_MOUSE = "Tape Mouse";
   private int tickCounter = 0;

   public void tickClick(UpdateEvent var1) {
      if (!(++this.tickCounter < delayTicks.get())) {
         MinecraftMixin2 var2 = (MinecraftMixin2)mc;
         if (buttonMode.isMode(LEFT)) {
            var2.invokeStartAttack();
         } else if (buttonMode.isMode(RIGHT)) {
            var2.invokeStartUseItem();
         }

         this.tickCounter = 0;
      }
   }

   public TapeMouse() {
      super(TAPE_MOUSE, CLICK_EMULATION, Category.Miscellaneous);
      EventBus.subscribe(this, UpdateEvent.class, this::tickClick);
      this.addSettings(buttonMode, delayTicks);
   }
}
