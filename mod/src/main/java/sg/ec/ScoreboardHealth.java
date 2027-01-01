package sg.ec;

public class ScoreboardHealth extends Module {
   private static final String PARSE_SCOREBOARD_HEALTH_DESCRIPTION = "Парсит здоровье игроков из scoreboard";
   private static final String SCOREBOARD_HEALTH = "Scoreboard Health";

   public ScoreboardHealth() {
      super(SCOREBOARD_HEALTH, PARSE_SCOREBOARD_HEALTH_DESCRIPTION, Category.Miscellaneous);
   }
}
