package baritone.process.elytra;

import baritone.api.utils.BetterBlockPos;
import dev.babbaj.pathfinder.PathSegment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class UnpackedSegment {
   private final Stream<BetterBlockPos> path;
   private final boolean finished;

   public boolean isFinished() {
      return this.finished;
   }

   public UnpackedSegment(Stream<BetterBlockPos> var1, boolean var2) {
      this.path = var1;
      this.finished = var2;
   }

   public UnpackedSegment append(Stream<BetterBlockPos> var1, boolean var2) {
      return new UnpackedSegment(Stream.concat(this.path, var1), var2);
   }

   public static UnpackedSegment from(PathSegment var0) {
      return new UnpackedSegment(Arrays.stream(var0.packed).mapToObj(BetterBlockPos::deserializeFromLong), var0.finished);
   }

   public UnpackedSegment prepend(Stream<BetterBlockPos> var1) {
      return new UnpackedSegment(Stream.concat(var1, this.path), this.finished);
   }

   public List<BetterBlockPos> collect() {
      List<BetterBlockPos> var1 = this.path.collect(Collectors.toList());
      Map<BetterBlockPos, Integer> var2 = new HashMap<>();

      for (int var3 = 0; var3 < var1.size(); var3++) {
         BetterBlockPos var4 = var1.get(var3);
         if (var2.containsKey(var4)) {
            for (int var5 = var2.get(var4); var3 > var5; var3--) {
               var1.remove(var3);
            }
         } else {
            var2.put(var4, var3);
         }
      }

      return var1;
   }
}
