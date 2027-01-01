package sg.ec;

/**
 * Данные состояния питомца Clawd для процедурного рендера (см. ClawdRenderState).
 *
 * ВАЖНО (честное ограничение): в оригинале Dimasik (ClawdTrackerState, 707 строк)
 * это полноценный ИИ/физика — питомец ходит рядом с игроком, реагирует на прыжки,
 * использование предметов, получение урона и т.д., переключаясь между всеми 16 стадиями.
 * Эта логика завязана на внутренние события и менеджеры Dimasik, которых нет в этом
 * клиенте, и её честный перенос — отдельная большая задача.
 *
 * Здесь оставлены только поля, которые напрямую читает ClawdRenderState (margin, count,
 * padding, radius, speed, running), и 16 стадий анимации из animation.json/Stage.
 * Сейчас Clawd всегда анимируется в стадии IDLE (дыхание/лёгкое покачивание) —
 * это настоящая, невымышленная анимация Dimasik, просто без игровой реактивности.
 */
public final class ClawdState {
   public int margin;
   public int count;
   public float padding;
   public float radius;
   public float speed = 1.0F;
   public boolean running = true;

   public enum Stage {
      IDLE,
      WALK,
      RUN,
      JUMP,
      FALL,
      GREETING,
      THINKING,
      USING_TOOL,
      DONE,
      ASLEEP,
      ERROR,
      WAITING,
      TYPING,
      DANCE,
      COFFEE,
      ROBOT
   }
}
