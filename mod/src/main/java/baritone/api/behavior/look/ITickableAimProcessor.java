package baritone.api.behavior.look;

import baritone.api.utils.Rotation;

public interface ITickableAimProcessor extends IAimProcessor {
   void advance(int var1);

   void tick();

   Rotation nextRotation(Rotation var1);
}
