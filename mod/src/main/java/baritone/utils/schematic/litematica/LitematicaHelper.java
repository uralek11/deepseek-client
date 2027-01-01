package baritone.utils.schematic.litematica;

import baritone.api.schematic.CompositeSchematic;
import baritone.api.schematic.IStaticSchematic;
import baritone.api.utils.Pair;
import baritone.utils.schematic.StaticSchematic;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import sg.ec.EmptyLevelProvider;
import sg.ec.LitematicaDataAccess;
import sg.ec.LitematicaPlacement;
import sg.ec.LitematicaPresenceMarker;
import sg.ec.SubRegionPlacement;

public final class LitematicaHelper {
   public static boolean hasLoadedSchematic(int var0) {
      return 0 <= var0 && var0 < LitematicaDataAccess.getPlacementManager().getPlacements().size();
   }

   public static Pair<IStaticSchematic, Vec3i> getSchematic(int var0) {
      LitematicaPlacement var1 = getPlacement(var0);
      int var2 = Integer.MAX_VALUE;
      int var3 = Integer.MAX_VALUE;
      int var4 = Integer.MAX_VALUE;
      HashMap<Vec3i, StaticSchematic> var5 = new HashMap<>();
      Level var6 = EmptyLevelProvider.getEmptyLevel();
      UnmodifiableIterator var7 = var1.getSubRegionPlacements().entrySet().iterator();

      while (var7.hasNext()) {
         Entry<String, SubRegionPlacement> var8 = (Entry<String, SubRegionPlacement>)var7.next();
         SubRegionPlacement var9 = var8.getValue();
         Vec3i var10 = transform(var9.getPosition(), var1.getMirror(), var1.getRotation());
         Vec3i var11 = var1.getBlockPosLookup().lookupBlockPos(var8.getKey());
         var11 = transform(var11, var1.getMirror(), var1.getRotation());
         var11 = transform(var11, var9.getMirror(), var9.getRotation());
         int var12 = Math.min(var11.getX() + 1, 0);
         int var13 = Math.min(var11.getY() + 1, 0);
         int var14 = Math.min(var11.getZ() + 1, 0);
         var2 = Math.min(var2, var10.getX() + var12);
         var3 = Math.min(var3, var10.getY() + var13);
         var4 = Math.min(var4, var10.getZ() + var14);
         BlockPos var15 = var1.getOrigin().offset(var10).offset(var12, var13, var14);
         BlockState[][][] var16 = new BlockState[Math.abs(var11.getX())][Math.abs(var11.getZ())][Math.abs(var11.getY())];

         for (int var17 = 0; var17 < var16.length; var17++) {
            for (int var18 = 0; var18 < var16[var17].length; var18++) {
               for (int var19 = 0; var19 < var16[var17][var18].length; var19++) {
                  var16[var17][var18][var19] = var6.getBlockState(var15.offset(var17, var19, var18));
               }
            }
         }

         StaticSchematic var17_2 = new StaticSchematic(var16);
         var5.put(var10.offset(var12, var13, var14), var17_2);
      }

      LitematicaHelper.LitematicaPlacementSchematic var7x = new LitematicaHelper.LitematicaPlacementSchematic(var1.getName());

      for (Entry<Vec3i, StaticSchematic> var9_2 : var5.entrySet()) {
         Vec3i var10 = var9_2.getKey().offset(-var2, -var3, -var4);
         var7x.put(var9_2.getValue(), var10.getX(), var10.getY(), var10.getZ());
      }

      return new Pair<>(var7x, var1.getOrigin().offset(var2, var3, var4));
   }

   private static Vec3i transform(Vec3i var0, Mirror var1, Rotation var2) {
      int var3 = var0.getX();
      int var4 = var0.getZ();
      if (var1 == Mirror.LEFT_RIGHT) {
         var4 = -var4;
      } else if (var1 == Mirror.FRONT_BACK) {
         var3 = -var3;
      }

      switch (var2) {
         case CLOCKWISE_90:
            return new Vec3i(-var4, var0.getY(), var3);
         case CLOCKWISE_180:
            return new Vec3i(-var3, var0.getY(), -var4);
         case COUNTERCLOCKWISE_90:
            return new Vec3i(var4, var0.getY(), -var3);
         default:
            return new Vec3i(var3, var0.getY(), var4);
      }
   }

   public static boolean isLitematicaPresent() {
      try {
         Class.forName(LitematicaPresenceMarker.class.getName());
         return true;
      } catch (ClassNotFoundException | NoClassDefFoundError var0) {
         return false;
      }
   }

   private static LitematicaPlacement getPlacement(int var0) {
      return LitematicaDataAccess.getPlacementManager().getPlacements().get(var0);
   }

   private static class LitematicaPlacementSchematic extends CompositeSchematic implements IStaticSchematic {
      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Override
      public BlockState getDirect(int var1, int var2, int var3) {
         return this.inSchematic(var1, var2, var3, null) ? this.desiredState(var1, var2, var3, null, Collections.emptyList()) : null;
      }

      public LitematicaPlacementSchematic(String var1) {
         super(0, 0, 0);
         this.name = var1;
      }
   }
}
