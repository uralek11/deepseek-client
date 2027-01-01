package baritone.utils.schematic.schematica;

import baritone.api.schematic.IStaticSchematic;
import baritone.api.utils.Pair;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import sg.ec.SchematicaOpenSchematic;
import sg.ec.SchematicaSchematicHolder;

public enum SchematicaHelper { ;
   public static boolean isSchematicaPresent() {
      try {
         Class.forName(SchematicaSchematicHolder.class.getName());
         return true;
      } catch (ClassNotFoundException | NoClassDefFoundError var0) {
         return false;
      }
   }

   public static Optional<Pair<IStaticSchematic, BlockPos>> getOpenSchematic() {
      return Optional.ofNullable(SchematicaOpenSchematic.schematicaSchematic).map(var0 -> new Pair<>(new SchematicAdapter(var0), var0.invalidBlockPos));
   }
}
