package baritone.cache;

import baritone.Baritone;
import baritone.api.cache.IWorldProvider;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Pair;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.commons.lang3.SystemUtils;

public class WorldProvider implements IWorldProvider {
   private static final Map<Path, WorldData> worldCache = new HashMap<>();
   private final Baritone baritone;
   private final IPlayerContext ctx;
   private volatile WorldData currentWorld;
   private Level mcWorld;

   public final WorldData getCurrentWorld() {
      if (this.ctx.minecraft().isSameThread()) {
         this.detectAndHandleBrokenLoading();
      }

      return this.currentWorld;
   }

   public WorldProvider(Baritone var1) {
      this.baritone = var1;
      this.ctx = var1.getPlayerContext();
   }

   public final void initWorld(Level var1) {
      this.getSaveDirectories(var1).ifPresent(var2 -> {
         Path var3 = var2.first();
         Path var4 = var2.second();

         try {
            Files.createDirectories(var4);
            Files.write(var4.resolve("readme.txt"), "https://github.com/cabaletta/baritone\n".getBytes(StandardCharsets.US_ASCII));
         } catch (IOException var10) {
         }

         Path var5 = this.getWorldDataDirectory(var3, var1);

         try {
            Files.createDirectories(var5);
         } catch (IOException var9) {
         }

         System.out.println("Baritone world data dir: " + var5);
         synchronized (worldCache) {
            this.currentWorld = worldCache.computeIfAbsent(var5, var1xx -> new WorldData(var1xx, var1.dimensionType(), var1.dimension()));
         }

         this.currentWorld.onOpen();
         this.mcWorld = this.ctx.world();
      });
   }

   private Optional<Pair<Path, Path>> getSaveDirectories(Level var1) {
      Path var3;
      Path var2;
      if (this.ctx.minecraft().hasSingleplayerServer()) {
         var2 = this.ctx.minecraft().getSingleplayerServer().getWorldPath(LevelResource.ROOT);
         if (var2.relativize(this.ctx.minecraft().gameDirectory.toPath()).getNameCount() != 2) {
            var2 = var2.getParent();
         }

         var2 = var2.resolve("baritone");
         var3 = var2;
      } else {
         ServerData var5 = this.ctx.minecraft().getCurrentServer();
         if (var5 == null) {
            System.out.println("World seems to be a replay. Not loading Baritone cache.");
            this.currentWorld = null;
            this.mcWorld = this.ctx.world();
            return Optional.empty();
         }

         String var4 = var5.isRealm() ? "realms" : var5.ip;
         if (SystemUtils.IS_OS_WINDOWS) {
            var4 = var4.replace(":", "_");
         }

         var2 = this.baritone.getDirectory().resolve(var4);
         var3 = this.baritone.getDirectory();
      }

      return Optional.of(new Pair<>(var2, var3));
   }

   private Path getWorldDataDirectory(Path var1, Level var2) {
      Identifier var3 = var2.dimension().identifier();
      int var4 = var2.dimensionType().logicalHeight();
      return var1.resolve(var3.getNamespace()).resolve(var3.getPath() + "_" + var4);
   }

   public final void closeWorld() {
      WorldData var1 = this.currentWorld;
      this.currentWorld = null;
      this.mcWorld = null;
      if (var1 != null) {
         var1.onClose();
      }
   }

   private void detectAndHandleBrokenLoading() {
      if (this.mcWorld != this.ctx.world()) {
         if (this.currentWorld != null) {
            System.out.println("mc.world unloaded unnoticed! Unloading Baritone cache now.");
            this.closeWorld();
         }

         if (this.ctx.world() != null) {
            System.out.println("mc.world loaded unnoticed! Loading Baritone cache now.");
            this.initWorld(this.ctx.world());
         }
      } else if (this.currentWorld == null
         && this.ctx.world() != null
         && (this.ctx.minecraft().hasSingleplayerServer() || this.ctx.minecraft().getCurrentServer() != null)) {
         System.out.println("Retrying to load Baritone cache");
         this.initWorld(this.ctx.world());
      }
   }
}
