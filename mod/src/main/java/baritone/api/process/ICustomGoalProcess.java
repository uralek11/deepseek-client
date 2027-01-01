package baritone.api.process;

import baritone.api.pathing.goals.Goal;

public interface ICustomGoalProcess extends IBaritoneProcess {
   default void setGoalAndPath(Goal var1) {
      this.setGoal(var1);
      this.path();
   }

   void path();

   Goal mostRecentGoal();

   Goal getGoal();

   void setGoal(Goal var1);
}
