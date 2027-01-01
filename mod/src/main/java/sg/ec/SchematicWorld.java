package sg.ec;

import net.minecraft.world.level.Level;

public abstract class SchematicWorld extends Level {
   private SchematicWorld() {
      super(null, null, null, null, false, false, 0L, 0);
      throw new LinkageError();
   }
}
