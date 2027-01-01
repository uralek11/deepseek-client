package baritone.pathing.calc.openset;

import baritone.pathing.calc.PathNode;

public interface IOpenSet {
   boolean isEmpty();

   void update(PathNode var1);

   PathNode removeLowest();

   void insert(PathNode var1);
}
