package sg.ec;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class AmbienceSoundInstance implements MinecraftAccess {
   private static final String FOREST_MORNING = "forest.morning";
   private static final AmbienceSoundInstance instance = new AmbienceSoundInstance();
   private static final RandomSource random = RandomSource.create();
   private static final int WATER_SEARCH_STEP = 2;
   private SimpleSoundInstance forestTrackInstance;
   private static final String NETHER_EXPLOSION = "nether.explosion";
   private static final Identifier rainId = createSoundId(AmbienceSoundInstance.RAIN);
   private AmbienceSoundInstance.FadingSoundInstance rainInstance;
   private SimpleSoundInstance forestWindInstance;
   private static final Identifier snowId = createSoundId(AmbienceSoundInstance.SNOW_SOUND_ID);
   private static final String RAIN = "rain";
   private SimpleSoundInstance coastBirdInstance;
   private static final Identifier forestMorningId = createSoundId(FOREST_MORNING);
   private BlockPos waterPos;
   private SimpleSoundInstance netherFxInstance;
   private int netherFxCooldown;
   private static final Identifier forestDayId = createSoundId(AmbienceSoundInstance.FOREST_DAY);
   private int endVoidCooldown;
   private static final Identifier forestEveningId = createSoundId(AmbienceSoundInstance.FOREST_EVENING);
   private SimpleSoundInstance netherEventInstance;
   private static final Identifier forestNightId = createSoundId(AmbienceSoundInstance.FOREST_NIGHT);
   private static final String NETHER_HEARTBEAT = "nether.heartbeat";
   private static final String NETHER_SOULS = "nether.souls";
   private static final String NETHER_WIND = "nether.wind";
   private int soulsCooldown;
   private static final String END_DISTANT = "end.distant";
   private int birdCooldown;
   private SimpleSoundInstance netherWindInstance;
   private static final int SOUL_SEARCH_RADIUS = 6;
   private static final Identifier forestBirdId = createSoundId(AmbienceSoundInstance.FOREST_BIRD);
   private SimpleSoundInstance endDistantInstance;
   private int netherWindCooldown;
   private static final Identifier forestWindId = createSoundId(AmbienceSoundInstance.FOREST_WIND);
   private static final Identifier riverWaterId = createSoundId(AmbienceSoundInstance.WATER_RIVER);
   private static final String FOREST_NIGHT = "forest.night";
   private static final String NETHER_FX = "nether.fx";
   private static final Identifier oceanWaterId = createSoundId(AmbienceSoundInstance.WATER_OCEAN);
   private static final String FOREST_BIRD = "forest.bird";
   private boolean oceanWater;
   private int rescanCooldown;
   private SimpleSoundInstance endVoidInstance;
   private int waterCooldown;
   private SimpleSoundInstance waterInstance;
   private static final Identifier coastBirdId = createSoundId(AmbienceSoundInstance.WATER_COAST_BIRD);
   private static final Identifier netherFxId = createSoundId(NETHER_FX);
   private static final int maxSearchDistance = Integer.MAX_VALUE;
   private static final String END_VOID = "end.void";
   private static final String DEEPSEEK = "deepseek";
   private static final String NETHER_WHISPER = "nether.whisper";
   private static final String WATER_OCEAN = "water.ocean";
   private static final Identifier netherWindId = createSoundId(NETHER_WIND);
   private SimpleSoundInstance simpleSoundInstance;
   private int forestWindCooldown;
   private static final String FOREST_EVENING = "forest.evening";
   private int coastBirdCooldown;
   private static final int maxScanDistance = Integer.MAX_VALUE;
   private static final Identifier netherExplosionId = createSoundId(NETHER_EXPLOSION);
   private int forestTrackCooldown;
   private static final String FOREST_WIND = "forest.wind";
   private static final String SNOW_SOUND_ID = "snow";
   private static final String WATER_COAST_BIRD = "water.coast_bird";
   private AmbienceSoundInstance.FadingSoundInstance snowInstance;
   private static final String FOREST_DAY = "forest.day";
   private static final Identifier netherWhisperId = createSoundId(NETHER_WHISPER);
   private int endDistantCooldown;
   private static final Identifier netherHeartbeatId = createSoundId(NETHER_HEARTBEAT);
   private BlockPos soulsPos;
   private static final Identifier netherSoulsId = createSoundId(NETHER_SOULS);
   private float waterProximity;
   private static final Identifier endVoidId = createSoundId(END_VOID);
   private static final Identifier endDistantId = createSoundId(END_DISTANT);
   private static final float RAIN_VOLUME = 0.58F;
   private SimpleSoundInstance soulsInstance;
   private static final String WATER_RIVER = "water.river";
   private int netherEventCooldown;

   private void updateNetherAmbience(boolean var1) {
      if (!var1) {
         this.netherFxInstance = this.stopSound(this.netherFxInstance);
         this.netherWindInstance = this.stopSound(this.netherWindInstance);
         this.netherEventInstance = this.stopSound(this.netherEventInstance);
         this.soulsInstance = this.stopSound(this.soulsInstance);
         this.netherFxCooldown = this.netherWindCooldown = this.netherEventCooldown = this.soulsCooldown = 0;
      } else {
         this.netherFxInstance = this.updateFadingSound(this.netherFxInstance);
         this.netherWindInstance = this.updateFadingSound(this.netherWindInstance);
         this.netherEventInstance = this.updateFadingSound(this.netherEventInstance);
         this.soulsInstance = this.updateFadingSound(this.soulsInstance);
         this.netherFxCooldown = decrementCooldown(this.netherFxCooldown);
         this.netherWindCooldown = decrementCooldown(this.netherWindCooldown);
         this.netherEventCooldown = decrementCooldown(this.netherEventCooldown);
         this.soulsCooldown = decrementCooldown(this.soulsCooldown);
         if (this.netherFxInstance == null && this.netherFxCooldown == 0) {
            this.netherFxInstance = this.updateFadingSound(netherFxId, 0.46F, randomRange(0.82F, 1.18F), this.updateFadingSound(7, 14));
            this.netherFxCooldown = randomDelayTicks(20, 55);
         }

         if (this.netherWindInstance == null && this.netherWindCooldown == 0) {
            this.netherWindInstance = this.updateFadingSound(netherWindId, 0.3F, randomRange(0.9F, 1.1F));
            this.netherWindCooldown = randomDelayTicks(45, 120);
         }

         if (this.netherEventInstance == null && this.netherEventCooldown == 0) {
            int var2 = random.nextInt(5);
            Identifier var3 = var2 <= 1 ? netherExplosionId : (var2 <= 3 ? netherWhisperId : netherHeartbeatId);
            float var4 = var3 == netherExplosionId ? 0.48F : 0.38F;
            this.netherEventInstance = var3 == netherHeartbeatId
               ? this.updateFadingSound(var3, 0.28F, randomRange(0.96F, 1.04F))
               : this.updateFadingSound(var3, var4, randomRange(0.9F, 1.08F), this.updateFadingSound(9, 15));
            this.netherEventCooldown = randomDelayTicks(60, 140);
         }

         if (this.soulsPos == null) {
            this.soulsInstance = this.stopSound(this.soulsInstance);
            this.soulsCooldown = 0;
         } else if (this.soulsInstance == null && this.soulsCooldown == 0) {
            this.soulsInstance = this.updateFadingSound(netherSoulsId, 0.4F, randomRange(0.96F, 1.04F), this.soulsPos);
            this.soulsCooldown = randomDelayTicks(8, 20);
         }
      }
   }

   private boolean isInForest() {
      BlockPos var1 = mc.player.blockPosition();
      return mc.level.getBiome(var1).is(BiomeTags.IS_FOREST)
         || mc.level.getBiome(var1).is(BiomeTags.IS_TAIGA)
         || mc.level.getBiome(var1).is(BiomeTags.IS_JUNGLE);
   }

   private SimpleSoundInstance stopSound(SimpleSoundInstance var1) {
      if (var1 != null) {
         mc.getSoundManager().stop(var1);
      }

      return null;
   }

   private static Identifier createSoundId(String var0) {
      return Identifier.fromNamespaceAndPath(DEEPSEEK, "ambience." + var0);
   }

   private static int randomDelayTicks(int var0, int var1) {
      return (var0 + random.nextInt(var1 - var0 + 1)) * 20;
   }

   private AmbienceSoundInstance.FadingSoundInstance updateFadingSound(
      AmbienceSoundInstance.FadingSoundInstance var1, Identifier var2, SoundSource var3, float var4
   ) {
      if (var1 != null && !mc.getSoundManager().isActive(var1)) {
         var1 = null;
      }

      if (var1 == null && var4 > 0.001F) {
         var1 = new AmbienceSoundInstance.FadingSoundInstance(var2, var3);
         mc.getSoundManager().play(var1);
      }

      if (var1 != null) {
         var1.fadeTo(var4);
      }

      return var1;
   }

   private void updateEndAmbience(boolean var1) {
      if (!var1) {
         this.endVoidInstance = this.stopSound(this.endVoidInstance);
         this.endDistantInstance = this.stopSound(this.endDistantInstance);
         this.endVoidCooldown = this.endDistantCooldown = 0;
      } else {
         this.endVoidInstance = this.updateFadingSound(this.endVoidInstance);
         this.endDistantInstance = this.updateFadingSound(this.endDistantInstance);
         this.endVoidCooldown = decrementCooldown(this.endVoidCooldown);
         this.endDistantCooldown = decrementCooldown(this.endDistantCooldown);
         if (this.endVoidInstance == null && this.endVoidCooldown == 0) {
            this.endVoidInstance = this.updateFadingSound(endVoidId, 0.52F, randomRange(0.96F, 1.04F));
            this.endVoidCooldown = randomDelayTicks(4, 12);
         }

         if (this.endDistantInstance == null && this.endDistantCooldown == 0) {
            this.endDistantInstance = this.updateFadingSound(endDistantId, 0.32F, randomRange(0.86F, 1.06F), this.updateFadingSound(10, 15));
            this.endDistantCooldown = randomDelayTicks(50, 130);
         }
      }
   }

   private void updateFadingSound(boolean var1, boolean var2, float var3) {
      if (var1 && this.waterPos != null) {
         this.waterInstance = this.updateFadingSound(this.waterInstance);
         this.coastBirdInstance = this.updateFadingSound(this.coastBirdInstance);
         this.waterCooldown = decrementCooldown(this.waterCooldown);
         this.coastBirdCooldown = decrementCooldown(this.coastBirdCooldown);
         if (this.waterInstance == null && this.waterCooldown == 0) {
            Identifier var4 = this.oceanWater ? oceanWaterId : riverWaterId;
            float var5 = this.oceanWater ? 0.42F : 0.3F;
            float var6 = 0.35F + this.waterProximity * 0.65F;
            this.waterInstance = this.updateFadingSound(var4, var5 * var6 * var3, randomRange(0.96F, 1.04F), this.waterPos);
            this.waterCooldown = randomDelayTicks(this.oceanWater ? 18 : 40, this.oceanWater ? 32 : 70);
         }

         if (!this.oceanWater || !var2) {
            this.coastBirdInstance = this.stopSound(this.coastBirdInstance);
            this.coastBirdCooldown = 0;
         } else if (this.coastBirdInstance == null && this.coastBirdCooldown == 0) {
            this.coastBirdInstance = this.updateFadingSound(coastBirdId, 0.27F, randomRange(0.94F, 1.06F), this.updateFadingSound(7, 14));
            this.coastBirdCooldown = randomDelayTicks(25, 90);
         }
      } else {
         this.waterInstance = this.stopSound(this.waterInstance);
         this.coastBirdInstance = this.stopSound(this.coastBirdInstance);
         this.waterCooldown = this.coastBirdCooldown = 0;
      }
   }

   public void tickAmbientSounds() {
      if (Ambience.hasLiveSounds() && mc.level != null && mc.player != null) {
         boolean var1 = mc.level.dimension().equals(Level.OVERWORLD);
         boolean var2 = mc.level.dimension().equals(Level.NETHER);
         boolean var3 = mc.level.dimension().equals(Level.END);
         BlockPos var4 = mc.player.blockPosition();
         float var5 = mc.level.getRainLevel(1.0F);
         boolean var6 = Ambience.isRainWeather();
         Precipitation var7 = mc.level.getPrecipitationAt(var4);
         boolean var8 = var6 || var5 > 0.05F && var7 != Precipitation.NONE;
         boolean var9 = Ambience.isWinterSnowEnabled();
         if (!var9 && !var6 && var8) {
            var9 = var7 == Precipitation.SNOW;
         }

         boolean var10 = mc.level.canSeeSky(var4.above());
         float var11 = var10 ? 1.0F : 0.38F;
         float var12 = !var6 && !Ambience.isWinterSnowEnabled() ? Mth.clamp(var5, 0.0F, 1.0F) : 1.0F;
         float var13 = var8 && !var9 ? RAIN_VOLUME * var12 * var11 : 0.0F;
         float var14 = var9 ? 0.34F * var12 * var11 : 0.0F;
         this.rainInstance = this.updateFadingSound(this.rainInstance, rainId, SoundSource.WEATHER, var13);
         this.snowInstance = this.updateFadingSound(this.snowInstance, snowId, SoundSource.WEATHER, var14);
         if (--this.rescanCooldown <= 0) {
            this.updateFadingSound(var1, var2);
         }

         boolean var15 = mc.player.isUnderWater();
         boolean var16 = this.isNearSurface(var4);
         boolean var17 = var8 || var9;
         long var18 = Math.floorMod(mc.level.getDefaultClockTime(), 24000L);
         boolean var20 = var18 < 13000L || var18 >= 23000L;
         this.updateFadingSound(var1 && var16 && !var15 && !var17 && this.isInForest(), var18);
         this.updateFadingSound(var1 && var16 && !var15 && this.waterProximity > 0.04F, var20 && !var17, var17 ? 0.55F : 1.0F);
         this.updateNetherAmbience(var2);
         this.updateEndAmbience(var3);
      } else {
         this.stopAll();
      }
   }

   private void updateFadingSound(boolean var1, boolean var2) {
      this.rescanCooldown = 20;
      this.waterProximity = 0.0F;
      this.oceanWater = false;
      this.waterPos = null;
      this.soulsPos = null;
      if (var1) {
         this.findNearestWater();
      }

      if (var2) {
         this.findNearestSoulSand();
      }
   }

   private void updateFadingSound(AmbienceSoundInstance.FadingSoundInstance var1) {
      if (var1 != null) {
         var1.finish();
         mc.getSoundManager().stop(var1);
      }
   }

   private SimpleSoundInstance updateFadingSound(Identifier var1, float var2, float var3) {
      SimpleSoundInstance var4 = new SimpleSoundInstance(
         var1, SoundSource.AMBIENT, var2, var3, SoundInstance.createUnseededRandom(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true
      );
      mc.getSoundManager().play(var4);
      return var4;
   }

   public static AmbienceSoundInstance updateFadingSound() {
      return instance;
   }

   private boolean isNearSurface(BlockPos var1) {
      int var2 = mc.level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var1.getX(), var1.getZ()) - 1;
      return var1.getY() >= var2 - 5;
   }

   private void findNearestSoulSand() {
      BlockPos var1 = mc.player.blockPosition();
      MutableBlockPos var2 = new MutableBlockPos();
      int var3 = maxScanDistance;

      for (int var4 = -2; var4 <= 3; var4++) {
         for (int var5 = -6; var5 <= 6; var5++) {
            for (int var6 = -6; var6 <= 6; var6++) {
               var2.set(var1.getX() + var6, var1.getY() + var4, var1.getZ() + var5);
               boolean var7 = mc.level.getBlockState(var2).is(Blocks.SOUL_SAND) || mc.level.getBlockState(var2).is(Blocks.SOUL_SOIL);
               if (var7) {
                  int var8 = var6 * var6 + var4 * var4 + var5 * var5;
                  if (var8 < var3) {
                     var3 = var8;
                     this.soulsPos = var2.immutable();
                  }
               }
            }
         }
      }
   }

   private BlockPos updateFadingSound(int var1, int var2) {
      double var3 = random.nextDouble() * Math.PI * 2.0;
      double var5 = var1 + random.nextDouble() * (var2 - var1);
      int var7 = random.nextInt(9) - 3;
      return BlockPos.containing(mc.player.getX() + Math.cos(var3) * var5, mc.player.getY() + var7, mc.player.getZ() + Math.sin(var3) * var5);
   }

   private static float randomRange(float var0, float var1) {
      return var0 + random.nextFloat() * (var1 - var0);
   }

   private AmbienceSoundInstance() {
   }

   private void updateFadingSound(boolean var1, long var2) {
      if (!var1) {
         this.forestTrackInstance = this.stopSound(this.forestTrackInstance);
         this.simpleSoundInstance = this.stopSound(this.simpleSoundInstance);
         this.forestWindInstance = this.stopSound(this.forestWindInstance);
         this.forestTrackCooldown = this.birdCooldown = this.forestWindCooldown = 0;
      } else {
         this.forestTrackInstance = this.updateFadingSound(this.forestTrackInstance);
         this.simpleSoundInstance = this.updateFadingSound(this.simpleSoundInstance);
         this.forestWindInstance = this.updateFadingSound(this.forestWindInstance);
         this.forestTrackCooldown = decrementCooldown(this.forestTrackCooldown);
         this.birdCooldown = decrementCooldown(this.birdCooldown);
         this.forestWindCooldown = decrementCooldown(this.forestWindCooldown);
         if (this.forestTrackInstance == null && this.forestTrackCooldown == 0) {
            Identifier var4;
            int var5;
            if (var2 < 2500L || var2 >= 23000L) {
               var4 = forestMorningId;
               var5 = 40;
            } else if (var2 < 11000L) {
               var4 = forestDayId;
               var5 = 40;
            } else if (var2 < 14000L) {
               var4 = forestEveningId;
               var5 = 40;
            } else {
               var4 = forestNightId;
               var5 = 70;
            }

            float var6 = 1.0F - this.waterProximity * 0.45F;
            this.forestTrackInstance = this.updateFadingSound(var4, 0.44F * var6, randomRange(0.97F, 1.03F));
            this.forestTrackCooldown = randomDelayTicks(var2 >= 14000L && var2 < 23000L ? 20 : 18, var5);
         }

         boolean var4_2 = var2 < 13000L || var2 >= 23000L;
         if (!var4_2) {
            this.simpleSoundInstance = this.stopSound(this.simpleSoundInstance);
            this.birdCooldown = 0;
         } else if (this.simpleSoundInstance == null && this.birdCooldown == 0) {
            this.simpleSoundInstance = this.updateFadingSound(forestBirdId, 0.34F, randomRange(0.92F, 1.08F), this.updateFadingSound(5, 13));
            this.birdCooldown = randomDelayTicks(15, 60);
         }

         if (this.forestWindInstance == null && this.forestWindCooldown == 0) {
            this.forestWindInstance = this.updateFadingSound(forestWindId, 0.2F, randomRange(0.9F, 1.08F));
            this.forestWindCooldown = randomDelayTicks(30, 150);
         }
      }
   }

   private static int decrementCooldown(int var0) {
      return Math.max(0, var0 - 1);
   }

   private SimpleSoundInstance updateFadingSound(Identifier var1, float var2, float var3, BlockPos var4) {
      SimpleSoundInstance var5 = new SimpleSoundInstance(
         var1,
         SoundSource.AMBIENT,
         var2,
         var3,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         Attenuation.LINEAR,
         var4.getX() + 0.5,
         var4.getY() + 0.5,
         var4.getZ() + 0.5,
         false
      );
      mc.getSoundManager().play(var5);
      return var5;
   }

   public void stopAll() {
      this.updateFadingSound(this.rainInstance);
      this.updateFadingSound(this.snowInstance);
      this.rainInstance = null;
      this.snowInstance = null;
      this.forestTrackInstance = this.stopSound(this.forestTrackInstance);
      this.simpleSoundInstance = this.stopSound(this.simpleSoundInstance);
      this.forestWindInstance = this.stopSound(this.forestWindInstance);
      this.waterInstance = this.stopSound(this.waterInstance);
      this.coastBirdInstance = this.stopSound(this.coastBirdInstance);
      this.netherFxInstance = this.stopSound(this.netherFxInstance);
      this.netherWindInstance = this.stopSound(this.netherWindInstance);
      this.netherEventInstance = this.stopSound(this.netherEventInstance);
      this.soulsInstance = this.stopSound(this.soulsInstance);
      this.endVoidInstance = this.stopSound(this.endVoidInstance);
      this.endDistantInstance = this.stopSound(this.endDistantInstance);
      this.rescanCooldown = 0;
      this.forestTrackCooldown = this.birdCooldown = this.forestWindCooldown = 0;
      this.waterCooldown = this.coastBirdCooldown = 0;
      this.netherFxCooldown = this.netherWindCooldown = this.netherEventCooldown = this.soulsCooldown = 0;
      this.endVoidCooldown = this.endDistantCooldown = 0;
      this.waterProximity = 0.0F;
      this.oceanWater = false;
      this.waterPos = null;
      this.soulsPos = null;
   }

   private SimpleSoundInstance updateFadingSound(SimpleSoundInstance var1) {
      return var1 != null && mc.getSoundManager().isActive(var1) ? var1 : null;
   }

   private void findNearestWater() {
      BlockPos var1 = mc.player.blockPosition();
      MutableBlockPos var2 = new MutableBlockPos();
      int var3 = maxSearchDistance;
      int var4 = 0;

      for (int var5 = -20; var5 <= 20; var5 += 2) {
         for (int var6 = -20; var6 <= 20; var6 += 2) {
            int var7 = var1.getX() + var6;
            int var8 = var1.getZ() + var5;
            if (mc.level.hasChunkAt(var7, var8)) {
               int var9 = mc.level.getHeight(Types.WORLD_SURFACE, var7, var8) - 1;
               var2.set(var7, var9, var8);
               if (mc.level.getFluidState(var2).is(FluidTags.WATER)) {
                  int var10 = var6 * var6 + var5 * var5;
                  if (var10 < var3) {
                     var3 = var10;
                     this.waterPos = var2.immutable();
                  }

                  if (mc.level.getBiome(var2).is(BiomeTags.IS_OCEAN)) {
                     var4++;
                  }
               }
            }
         }
      }

      if (this.waterPos != null) {
         float var5_2 = Mth.sqrt(var3);
         this.waterProximity = 1.0F - Mth.clamp(var5_2 / 20.0F, 0.0F, 1.0F);
         this.oceanWater = var4 > 0 || mc.level.getBiome(var1).is(BiomeTags.IS_OCEAN) || mc.level.getBiome(var1).is(BiomeTags.IS_BEACH);
      }
   }

   private static final class FadingSoundInstance extends AbstractTickableSoundInstance {
      private float targetVolume;

      public boolean canStartSilent() {
         return true;
      }

      private FadingSoundInstance(Identifier var1, SoundSource var2) {
         super(SoundEvent.createVariableRangeEvent(var1), var2, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
         this.volume = 0.0F;
      }

      private void finish() {
         this.stop();
      }

      public void tick() {
         this.volume = this.volume + (this.targetVolume - this.volume) * 0.08F;
         if (Math.abs(this.targetVolume - this.volume) < 0.001F) {
            this.volume = this.targetVolume;
         }

         if (this.targetVolume == 0.0F && this.volume == 0.0F) {
            this.stop();
         }
      }

      private void fadeTo(float var1) {
         this.targetVolume = Mth.clamp(var1, 0.0F, 1.0F);
      }
   }
}
