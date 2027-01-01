package sg.ec;

public class Timer extends Module {
   private static final String WORLD_TICK_SPEED = "Изменяет скорость тика мира для ускорения или замедления";
   private final NumberSetting speed;
   private static final String SPEED = "Скорость";
   private static final String TIMER = "Timer";

   public void applyTickSpeed(TickDeltaEvent var1) {
      var1.setTickDelta(this.speed.get());
   }

   public Timer() {
      super(TIMER, WORLD_TICK_SPEED, Category.Movement);
      this.speed = new NumberSetting(SPEED, 1.5F, 0.1F, 5.0F, 0.1F);
      EventBus.subscribe(this, TickDeltaEvent.class, this::applyTickSpeed);
      this.addSettings(this.speed);
   }
}
