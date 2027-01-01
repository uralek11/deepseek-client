package sg.ec;

import java.awt.Color;
import java.time.LocalTime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

public class Ambience extends Module {
   private static final String FOLIAGE_LABEL = "Листва";
   private static final String CUSTOM = "Кастом";
   public static final int SUN_GRADIENT_END_COLOR = -8024;
   private static final String STORM = "Шторм";
   public static final ModeSetting timeMode = new ModeSetting(
      Ambience.TIME,
      Ambience.DO_NOT_CHANGE,
      Ambience.DO_NOT_CHANGE,
      Ambience.DAWN,
      Ambience.MORNING,
      "День",
      Ambience.EVENING,
      Ambience.SUN_DOWN,
      Ambience.NIGHT,
      Ambience.REAL_LIFE_TIME
   );
   private static final String NIGHT = "Ночь";
   private static final String NEBULA_SPEED = "Небула: скорость";
   public static final ModeSetting fogMode = new ModeSetting(
      "Туман", Ambience.DO_NOTHING, () -> !Ambience.skyMode.isMode(STORM), Ambience.DO_NOTHING, Ambience.CLEAR, Ambience.OVERRIDE
   );
   private static final int MOONLIGHT_GRADIENT_END_COLOR = -8284219;
   private static final int NEBULA_GRADIENT_START_COLOR = -13369498;
   private static final String PLASMA = "Плазма";
   private static final int SUNSET_GRADIENT_END_COLOR = -42389;
   private static final String MOONLIGHT = "Лунный свет";
   public static final ModeSetting fogColorMode = new ModeSetting(
      Ambience.FOG_COLOR, Ambience.CUSTOM, () -> !Ambience.skyMode.isMode(Ambience.STORM) && fogMode.isMode(Ambience.OVERRIDE), CUSTOM, Ambience.THEME
   );
   private static final int CYBER_GRADIENT_MID_COLOR = -16715521;
   private static final String DO_NOTHING = "Ничего не делать";
   private static final int ECLIPSE_GRADIENT_START_COLOR = -16185839;
   public static final IntSetting customColor = new IntSetting(
      Ambience.CUSTOM_COLOR,
      false,
      -1,
      () -> !Ambience.skyMode.isMode(Ambience.STORM) && fogMode.isMode(Ambience.OVERRIDE) && fogColorMode.isMode(Ambience.CUSTOM)
   );
   private static final String NEBULA = "Небула";
   public static final NumberSetting fogEnd = new NumberSetting(
      Ambience.FOG_END, 1.0F, 0.1F, 1.5F, 0.1F, () -> !Ambience.skyMode.isMode(Ambience.STORM) && fogMode.isMode(Ambience.OVERRIDE)
   );
   private static final int COLOR_FF7A3D = -34243;
   public static final NumberSetting fogStart = new NumberSetting(
      Ambience.FOG_START, 0.5F, 0.1F, 1.5F, 0.1F, () -> !Ambience.skyMode.isMode(Ambience.STORM) && fogMode.isMode(Ambience.OVERRIDE), fogEnd
   );
   private static final String CYBER = "Кибер";
   private static final int ECLIPSE_GRADIENT_MID_COLOR = -9102812;
   public static final BooleanSetting blurSky = new BooleanSetting(Ambience.BLUR_SKY, false);
   private static final String AURORA = "Аврора";
   public static final BooleanSetting blurFog = new BooleanSetting(Ambience.BLUR_FOG, false, () -> !Ambience.skyMode.isMode(Ambience.STORM));
   private static final String WINTER = "Winter";
   private static final String WIND_Z = "Ветер Z";
   private static final String SUNSET_SPEED = "Закат: скорость";
   public static final NumberSetting blurStrength = new NumberSetting(
      Ambience.BLUR_STRENGTH, 2.0F, 0.5F, 5.0F, 0.5F, () -> blurSky.get() || Ambience.skyMode.isMode(Ambience.STORM) || blurFog.get()
   );
   public static final BooleanSetting customDistance = new BooleanSetting(
      Ambience.CUSTOM_DISTANCE, false, () -> !Ambience.skyMode.isMode(Ambience.STORM) && blurFog.get()
   );
   public static final NumberSetting blurDistance = new NumberSetting(
      Ambience.BLUR_DISTANCE, 32.0F, 0.0F, 320.0F, 4.0F, () -> !Ambience.skyMode.isMode(Ambience.STORM) && blurFog.get() && customDistance.get()
   );
   private float fogRed = 0.5F;
   private static final String ECLIPSE = "Затмение";
   private static final String DARK_FANTASY = "Dark Fantasy";
   private static final String AURORA_SPEED = "Аврора: скорость";
   public static final NumberSetting smoothness = new NumberSetting(
      Ambience.SMOOTHNESS, 24.0F, 1.0F, 128.0F, 1.0F, () -> !Ambience.skyMode.isMode(Ambience.STORM) && blurFog.get() && customDistance.get()
   );
   private static final int AURORA_GRADIENT_START_COLOR = -16250337;
   private static final String BLACK_HOLE = "Чёрная дыра";
   public static final ModeSetting skyMode = new ModeSetting(
      "Небо",
      Ambience.DO_NOTHING,
      Ambience::hasBiomeColorTheme,
      Ambience.DO_NOTHING,
      Ambience.SHADER,
      NEBULA,
      Ambience.AURORA,
      Ambience.GALAXY,
      Ambience.SUNSET,
      Ambience.STORM,
      CYBER,
      Ambience.BLOODY,
      Ambience.PLASMA,
      Ambience.ECLIPSE,
      Ambience.BLACK_HOLE,
      Ambience.MOONLIGHT,
      Ambience.HACKER
   );
   private static final String CHERRY = "Cherry";
   private static final String ATMOSPHERE_DESCRIPTION = "Атмосфера, погода, цвета биома и живые звуки";
   public static final NumberSetting nebulaSpeed = new NumberSetting(NEBULA_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(Ambience.NEBULA));
   private static final String DO_NOT_CHANGE = "Не менять";
   public static final NumberSetting auroraSpeed = new NumberSetting(AURORA_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(AURORA));
   private static final String STORM_SPEED = "Шторм: скорость";
   private static final int GALAXY_GRADIENT_MID_COLOR = -9749249;
   public static final NumberSetting galaxySpeed = new NumberSetting(Ambience.GALAXY_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(Ambience.GALAXY));
   private static final String ECLIPSE_MOVEMENT = "Затмение: движение";
   public static final NumberSetting sunsetSpeed = new NumberSetting(SUNSET_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(Ambience.SUNSET));
   public static final NumberSetting stormSpeed = new NumberSetting(STORM_SPEED, 1.0F, 0.0F, 1.0F, 0.1F, () -> skyMode.isMode(Ambience.STORM));
   private static final String HACKER = "Хакер";
   public static final NumberSetting cyberSpeed = new NumberSetting(Ambience.CYBER_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(Ambience.CYBER));
   private static final String BLOCK_REFLECTIONS = "Отражения на блоках";
   private static final int COLOR_FF5533 = -43725;
   private static final int SUN_GRADIENT_START_COLOR = -14786636;
   private static final int BLACK_HOLE_GRADIENT_START_COLOR = -16711418;
   public static final NumberSetting bloodySpeed = new NumberSetting(Ambience.BLOODY_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(Ambience.BLOODY));
   private static final String THEME = "Тема";
   private static final String OVERRIDE = "Переопределить";
   private static final int AURORA_GRADIENT_END_COLOR = -10914817;
   private static final String SUNSET = "Закат";
   private static final int COLOR_FF4FC8 = -45112;
   private static final String MORNING = "Утро";
   public static final NumberSetting plasmaSpeed = new NumberSetting(Ambience.PLASMA_SPEED, 1.0F, 0.0F, 5.0F, 0.1F, () -> skyMode.isMode(PLASMA));
   public static final NumberSetting eclipseMovement = new NumberSetting(ECLIPSE_MOVEMENT, 0.35F, 0.0F, 2.0F, 0.05F, () -> skyMode.isMode(Ambience.ECLIPSE));
   private static final String WIND_X = "Ветер X";
   private static final int RESERVED_SKY_COLOR = -13553075;
   private static final String SNOW = "Снег";
   private static final String FOG_END = "Конец тумана";
   public static final int DEFAULT_COLOR = -1;
   private static final String FIREFLY_COLOR = "Цвет светлячков";
   private static final String MOONLIGHT_SPEED = "Лунный свет: скорость";
   private static final int PLASMA_GRADIENT_MID_COLOR = -16711732;
   public static final NumberSetting blackHoleRotation = new NumberSetting(
      Ambience.BLACK_HOLE_ROTATION, 0.65F, 0.0F, 3.0F, 0.05F, () -> skyMode.isMode(BLACK_HOLE)
   );
   public static final NumberSetting moonlightSpeed = new NumberSetting(MOONLIGHT_SPEED, 0.35F, 0.0F, 2.0F, 0.05F, () -> skyMode.isMode(MOONLIGHT));
   private static final int PLASMA_GRADIENT_END_COLOR = -47958;
   public static final NumberSetting hackerCodeSpeed = new NumberSetting(
      Ambience.HACKER_CODE_SPEED, 1.0F, 0.0F, 3.0F, 0.1F, () -> skyMode.isMode(Ambience.HACKER)
   );
   private static final String DAWN = "Рассвет";
   private static final String SNOW_INTENSITY = "Интенсивность снега";
   private float fogBlue;
   public static final BooleanSetting sun = new BooleanSetting("Солнце", true);
   public static final BooleanSetting moon = new BooleanSetting(Ambience.MOON, true);
   public static final BooleanSetting stars = new BooleanSetting(Ambience.STARS, true);
   public static final BooleanSetting rain = new BooleanSetting(Ambience.RAIN_LABEL, false, () -> !skyMode.isMode(Ambience.STORM) && !isWinterBiome());
   private static final String CYBER_SPEED = "Кибер: скорость";
   private static final String RAIN_LABEL = "Дождь";
   private static final int HACKER_GRADIENT_END_COLOR = -10879078;
   private static final String SUN_DOWN = "Заход солнца";
   private static final String GRASS_LABEL = "Трава";
   private static final int CYBER_GRADIENT_END_COLOR = -65366;
   public static final NumberSetting windX = new NumberSetting(WIND_X, 0.1F, -1.0F, 1.0F, 0.025F, Ambience::isWeatherActive);
   private static final String BIOME_SKY = "Небо биома";
   private static final String GALAXY = "Галактика";
   public static final NumberSetting windZ = new NumberSetting(WIND_Z, 0.05F, -1.0F, 1.0F, 0.025F, Ambience::isWeatherActive);
   public static final int FALLBACK_COLOR = -1;
   private static final int BLACK_HOLE_GRADIENT_MID_COLOR = -35282;
   private static final String CUSTOM_DISTANCE = "Своя дистанция";
   private static final String FOG_COLOR = "Цвет тумана";
   private static final String FIREFLIES = "Светлячки";
   private static final String AUTUMN = "Autumn";
   private static final String FIREFLY_RADIUS = "Радиус светлячков";
   private static final String BLOODY = "Кровавый";
   private static final int HACKER_GRADIENT_START_COLOR = -16772599;
   private static final String HACKER_CODE_SPEED = "Хакер: скорость кода";
   private static final String BLUR_SKY = "Размывать небо";
   private static final int STORM_GRADIENT_END_COLOR = -2299393;
   private static final int CYBER_GRADIENT_START_COLOR = -16448240;
   private static final String SMOOTHNESS = "Плавность";
   private static final String BIOME_COLORS = "Цвета биома";
   private static final int GALAXY_GRADIENT_END_COLOR = -1511169;
   public static final BooleanSetting blockReflections = new BooleanSetting(BLOCK_REFLECTIONS, true, () -> skyMode.isMode(STORM) || rain.get());
   public static final BooleanSetting snow = new BooleanSetting(SNOW, false, Ambience::isWinterBiome);
   private static final String FOG_START = "Начало тумана";
   public static final NumberSetting snowIntensity = new NumberSetting(SNOW_INTENSITY, 1.0F, 0.5F, 2.0F, 0.05F, () -> isWinterBiome() && snow.get());
   private static final int COLOR_0B1020 = -16052192;
   private static final int BLACK_HOLE_GRADIENT_END_COLOR = -11142;
   private static final int BLOODY_GRADIENT_MID_COLOR = -5238752;
   private static final String ONLY_AT_NIGHT = "Только ночью";
   public static final BooleanSetting liveSounds = new BooleanSetting(Ambience.LIVE_SOUNDS, false);
   private static final String WATER_LABEL = "Вода";
   private static final int AURORA_GRADIENT_MID_COLOR = -14683533;
   public static final BooleanSetting fireflies = new BooleanSetting(FIREFLIES, false, () -> !isWinterSnowEnabled());
   private float fogGreen = 0.6F;
   private static final int NEBULA_GRADIENT_END_COLOR = -5570561;
   private static final String BLOODY_SPEED = "Кровавый: скорость";
   private float fogEndDistance;
   private static final int MOONLIGHT_GRADIENT_MID_COLOR = -1577729;
   public static final BooleanSetting onlyAtNight = new BooleanSetting(ONLY_AT_NIGHT, true, fireflies::get);
   private static final int SUNSET_GRADIENT_START_COLOR = -15065024;
   private static final String BLACK_HOLE_ROTATION = "Чёрная дыра: вращение";
   public static final NumberSetting fireflyCount = new NumberSetting(Ambience.FIREFLY_COUNT, 28.0F, 4.0F, 80.0F, 1.0F, fireflies::get);
   private static final int STORM_GRADIENT_MID_COLOR = -12958106;
   private static final String BLUR_DISTANCE = "Дистанция размытия";
   private static final String FIREFLY_SIZE = "Размер светлячков";
   private static final String AMBIENCE = "Ambience";
   public static final NumberSetting fireflyRadius = new NumberSetting(FIREFLY_RADIUS, 18.0F, 6.0F, 40.0F, 1.0F, fireflies::get);
   private static final int MOONLIGHT_GRADIENT_START_COLOR = -16381156;
   public static final NumberSetting fireflySize = new NumberSetting(FIREFLY_SIZE, 0.18F, 0.08F, 0.4F, 0.01F, fireflies::get);
   private static final int SUN_GRADIENT_MID_COLOR = -6503188;
   private static final String TIME = "Время";
   public static final IntSetting fireflyColor = new IntSetting(FIREFLY_COLOR, false, -6547, fireflies::get);
   private static volatile boolean timeControlActive;
   private static final String FIREFLY_COUNT = "Количество светлячков";
   private static final String TINT_STRENGTH = "Сила окрашивания";
   private static final String LIVE_SOUNDS = "Живые звуки";
   private static final String CLEAR = "Очистить";
   private static final String CUSTOM_COLOR = "Кастомный цвет";
   public static final ModeSetting biomeColors = new ModeSetting(
      BIOME_COLORS, DO_NOT_CHANGE, DO_NOT_CHANGE, Ambience.AUTUMN, WINTER, CHERRY, DARK_FANTASY, "Свой"
   );
   public static final NumberSetting tintStrength = new NumberSetting(TINT_STRENGTH, 0.8F, 0.05F, 1.0F, 0.05F, () -> !biomeColors.isMode(DO_NOT_CHANGE));
   private static final int GALAXY_GRADIENT_START_COLOR = -16447468;
   public static final IntSetting biomeSkyColor = new IntSetting(GRASS_LABEL, false, -8409531, Ambience::isCustomBiomeColors);
   public static final IntSetting foliageColor = new IntSetting(FOLIAGE_LABEL, false, -10578373, Ambience::isCustomBiomeColors);
   private static final String BLUR_STRENGTH = "Сила размытия";
   private static final int HACKER_GRADIENT_MID_COLOR = -16715670;
   public static final IntSetting waterColor = new IntSetting(WATER_LABEL, false, -12618072, Ambience::isCustomBiomeColors);
   private static final int SUNSET_SUN_COLOR = -6488;
   private static final String LIGHT_STRENGTH = "Сила освещения";
   public static final IntSetting grassColor = new IntSetting(BIOME_SKY, false, -8869928, Ambience::isCustomBiomeColors);
   private static final String PLASMA_SPEED = "Плазма: скорость";
   private static final int NEBULA_GRADIENT_MID_COLOR = -16777174;
   private static final String REAL_LIFE_TIME = "Время из реальной жизни";
   public static final IntSetting lightingColor = new IntSetting(Ambience.LIGHTING, false, -1, Ambience::isCustomBiomeColors);
   public static final NumberSetting lightStrength = new NumberSetting(LIGHT_STRENGTH, 0.18F, 0.0F, 0.5F, 0.01F, () -> !biomeColors.isMode(DO_NOT_CHANGE));
   public static float lastFogRed = 0.19215687F;
   private static final String EVENING = "Вечер";
   public static float lastFogBlue = 0.19607843F;
   private float fogStartDistance;
   private static final String BLUR_FOG = "Размывать туман";
   private static final String SHADER = "Шейдерное";
   private static final int BLOODY_GRADIENT_START_COLOR = -15071992;
   public static float lastFogGreen = 0.3019608F;
   private static final int ECLIPSE_GRADIENT_END_COLOR = -9821;
   private static final String STARS = "Звёзды";
   private static final String MOON = "Луна";
   private static final String GALAXY_SPEED = "Галактика: скорость";
   private static final String LIGHTING = "Освещение";
   private static final int COLOR_1A0A40 = -15070656;
   private Boolean savedCutoutLeaves;

   public static boolean isWinterSnowEnabled() {
      return isBiomeColorsActive() && biomeColors.isMode(WINTER) && snow.get();
   }

   private void updateLeafCutout() {
      boolean var1 = isWinterSnowEnabled();
      if (var1) {
         if (this.savedCutoutLeaves == null) {
            this.savedCutoutLeaves = (Boolean)mc.options.cutoutLeaves().get();
         }

         if ((Boolean)mc.options.cutoutLeaves().get()) {
            mc.options.cutoutLeaves().set(false);
         }
      } else {
         this.restoreLeafCutout();
      }
   }

   public static int tintColor(int var0, Ambience.TintTarget var1) {
      if (!isBiomeColorsActive()) {
         return var0;
      }

      int var2 = tintColor(var1);
      float var3 = tintStrength.get();
      float var4 = ((var0 >> 16 & 0xFF) * 0.2126F + (var0 >> 8 & 0xFF) * 0.7152F + (var0 & 0xFF) * 0.0722F) / 255.0F;
      float var5 = Math.max(0.15F, ((var2 >> 16 & 0xFF) * 0.2126F + (var2 >> 8 & 0xFF) * 0.7152F + (var2 & 0xFF) * 0.0722F) / 255.0F);
      float var6 = Math.max(0.45F, Math.min(1.45F, var4 / var5));
      int var7 = 0xFF000000
         | Math.min(255, Math.round((var2 >> 16 & 0xFF) * var6)) << 16
         | Math.min(255, Math.round((var2 >> 8 & 0xFF) * var6)) << 8
         | Math.min(255, Math.round((var2 & 0xFF) * var6));
      return lerpColor(var0, var7, var3);
   }

   public void tintColor(ParticleSpawnEvent var1) {
      if (isRainWeather() && var1.getParticleOptions().getType() == ParticleTypes.RAIN) {
         var1.setCancelled(true);
      }
   }

   private static boolean hasBiomeColorTheme() {
      return biomeColors.isMode(DO_NOT_CHANGE);
   }

   public static boolean isRainWeather() {
      return isModuleEnabled() && !biomeColors.isMode(WINTER) && (skyMode.isMode(STORM) || rain.get());
   }

   public static long tintColor(long var0) {
      if (timeControlActive && !timeMode.isMode(DO_NOT_CHANGE)) {
         return switch ((String)timeMode.get()) {
            case DAWN -> 23000L;
            case MORNING -> 1000L;
            case "День" -> 6000L;
            case EVENING -> 12000L;
            case SUN_DOWN -> 13000L;
            case NIGHT -> 18000L;
            case REAL_LIFE_TIME -> getRealLifeTime();
            default -> var0;
         };
      } else {
         return var0;
      }
   }

   public void tintColor(FogColorEvent var1) {
      if (isBiomeColorsActive() && !skyMode.isMode(STORM) && !fogMode.isMode(OVERRIDE)) {
         int var2_2 = 0xFF000000
            | Math.round(var1.getFogColor().x * 255.0F) << 16
            | Math.round(var1.getFogColor().y * 255.0F) << 8
            | Math.round(var1.getFogColor().z * 255.0F);
         int var3_2 = tintSkyColor(var2_2);
         var1.getFogColor().set((var3_2 >> 16 & 0xFF) / 255.0F, (var3_2 >> 8 & 0xFF) / 255.0F, (var3_2 & 0xFF) / 255.0F, var1.getFogColor().w);
      }

      this.fogRed = var1.getFogColor().x;
      this.fogGreen = var1.getFogColor().y;
      this.fogBlue = var1.getFogColor().z;
      lastFogRed = this.fogRed;
      lastFogBlue = this.fogGreen;
      lastFogGreen = this.fogBlue;
      this.fogStartDistance = var1.getFogData().environmentalStart;
      this.fogEndDistance = var1.getFogData().environmentalEnd;
      float var2 = var1.getRenderDistance() * 16.0F;
      if (skyMode.isMode(STORM)) {
         float var3 = 0.19215687F;
         float var4 = 0.19607843F;
         float var5 = 0.3019608F;
         var1.getFogColor().set(var3, var4, var5, 1.0F);
         lastFogRed = var3;
         this.fogRed = var3;
         lastFogBlue = var4;
         this.fogGreen = var4;
         lastFogGreen = var5;
         this.fogBlue = var5;
         float var6 = var2 * 0.1F;
         float var7 = var2 * 0.4F;
         this.tintColor(var1, var6, var7);
      } else if (!fogMode.isMode(DO_NOTHING)) {
         if (fogMode.isMode(CLEAR)) {
            this.tintColor(var1, var2 * 4.0F, var2 * 8.0F);
         } else {
            if (fogMode.isMode(OVERRIDE)) {
               int var3_2 = fogColorMode.isMode(THEME) ? HudBackgroundRenderer.getAccentColor() : customColor.get();
               float var4 = (var3_2 >> 24 & 0xFF) / 255.0F;
               float var5 = (var3_2 >> 16 & 0xFF) / 255.0F;
               float var6 = (var3_2 >> 8 & 0xFF) / 255.0F;
               float var7 = (var3_2 & 0xFF) / 255.0F;
               float[] var8 = Color.RGBtoHSB((int)(var5 * 255.0F), (int)(var6 * 255.0F), (int)(var7 * 255.0F), null);
               int var9 = Color.HSBtoRGB(var8[0], var8[1], var8[2]);
               var5 = (var9 >> 16 & 0xFF) / 255.0F;
               var6 = (var9 >> 8 & 0xFF) / 255.0F;
               var7 = (var9 & 0xFF) / 255.0F;
               var1.getFogColor().set(var5, var6, var7, var4 == 0.0F ? 1.0F : var4);
               lastFogRed = var5;
               this.fogRed = var5;
               lastFogBlue = var6;
               this.fogGreen = var6;
               lastFogGreen = var7;
               this.fogBlue = var7;
               float var10 = var2 * fogStart.get();
               float var11 = var2 * fogEnd.get();
               float var12 = Math.max(4.0F, Math.min(64.0F, var2 / 10.0F));
               if (var11 < var10) {
                  var11 = var10;
               }

               if (var11 - var10 < var12) {
                  var11 = var10 + var12;
               }

               this.tintColor(var1, var10, var11);
            }
         }
      }
   }

   private static int tintColor(Ambience.TintTarget var0) {
      if (biomeColors.isMode("Свой")) {
         return switch (var0) {
            case GRASS -> biomeSkyColor.get();
            case FOLIAGE -> foliageColor.get();
            case WATER -> waterColor.get();
            case SKY -> grassColor.get();
            case LIGHT -> lightingColor.get();
         };
      } else {
         int[] var1 = switch ((String)biomeColors.get()) {
            case AUTUMN -> new int[]{-5670862, -3908569, -12424072, -2518942, -14966};
            case WINTER -> new int[]{-4666672, -2694427, -9332811, -6306077, -2298881};
            case CHERRY -> new int[]{-7227290, -1008715, -9001019, -18740, -10010};
            case DARK_FANTASY -> new int[]{-13285586, -11979694, -14270638, -13358260, -6653771};
            default -> new int[]{-8409531, -10578373, -12618072, -8869928, -1};
         };
         return var1[var0.ordinal()];
      }
   }

   private void restoreLeafCutout() {
      if (this.savedCutoutLeaves != null) {
         if (mc.options.cutoutLeaves().get() != this.savedCutoutLeaves) {
            mc.options.cutoutLeaves().set(this.savedCutoutLeaves);
         }

         this.savedCutoutLeaves = null;
      }
   }

   private static int lerpColor(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var3 = Math.round((var0 >> 16 & 0xFF) + ((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
      int var4 = Math.round((var0 >> 8 & 0xFF) + ((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
      int var5 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var0 & 0xFF000000 | var3 << 16 | var4 << 8 | var5;
   }

   public static boolean isModuleEnabled() {
      if (DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getModuleManager() != null) {
         Ambience var0 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Ambience.class);
         return var0 != null && var0.isEnabled();
      } else {
         return false;
      }
   }

   public void onUpdate(UpdateEvent var1) {
      AmbienceSoundInstance.updateFadingSound().tickAmbientSounds();
   }

   private static long getRealLifeTime() {
      LocalTime var0 = LocalTime.now();
      int var1 = var0.getHour() * 3600 + var0.getMinute() * 60 + var0.getSecond();
      int var2 = (var1 - 21600) % 86400;
      if (var2 < 0) {
         var2 += 86400;
      }

      return (long)(var2 / 86400.0 * 24000.0);
   }

   private static float smoothstep(float var0, float var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, (var2 - var0) / (var1 - var0)));
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   public static boolean hasLiveSounds() {
      return isModuleEnabled() && liveSounds.get();
   }

   private static boolean isWinterBiome() {
      return biomeColors.isMode(WINTER);
   }

   public void tintColor(PlaySoundEvent var1) {
      if (liveSounds.get() && (var1.getSound() == SoundEvents.WEATHER_RAIN || var1.getSound() == SoundEvents.WEATHER_RAIN_ABOVE)) {
         var1.setCancelled(true);
      }
   }

   private static boolean isCustomBiomeColors() {
      return biomeColors.isMode("Свой");
   }

   @Override
   public void onEnable() {
      timeControlActive = true;
      this.refreshLevelRenderer();
      super.onEnable();
   }

   public Ambience() {
      super(AMBIENCE, ATMOSPHERE_DESCRIPTION, Category.Visuals);
      this.fogBlue = 0.7F;
      this.fogStartDistance = 1000000.0F;
      this.fogEndDistance = 2000000.0F;
      EventBus.subscribe(this, FogColorEvent.class, this::tintColor);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PlaySoundEvent.class, this::tintColor);
      EventBus.subscribe(this, ParticleSpawnEvent.class, this::tintColor);
      EventBus.subscribe(this, AmbientSoundEvent.class, this::tintColor);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldRender);
      EventBus.subscribe(this, SkyColorEvent.class, this::tintColor);
      this.addSettings(
         timeMode,
         fogMode,
         fogColorMode,
         customColor,
         fogStart,
         fogEnd,
         blurSky,
         blurFog,
         blurStrength,
         customDistance,
         blurDistance,
         smoothness,
         biomeColors,
         tintStrength,
         biomeSkyColor,
         foliageColor,
         waterColor,
         grassColor,
         lightingColor,
         lightStrength,
         skyMode,
         nebulaSpeed,
         auroraSpeed,
         galaxySpeed,
         sunsetSpeed,
         stormSpeed,
         cyberSpeed,
         bloodySpeed,
         plasmaSpeed,
         eclipseMovement,
         blackHoleRotation,
         moonlightSpeed,
         hackerCodeSpeed,
         sun,
         moon,
         stars,
         rain,
         windX,
         windZ,
         blockReflections,
         snow,
         snowIntensity,
         liveSounds,
         fireflies,
         onlyAtNight,
         fireflyCount,
         fireflyRadius,
         fireflySize,
         fireflyColor
      );
      Runnable var1 = this::refreshLevelRenderer;
      biomeColors.setOnChange(() -> {
         if (!biomeColors.isMode(DO_NOT_CHANGE)) {
            skyMode.setValue(DO_NOTHING);
         }

         if (biomeColors.isMode(WINTER)) {
            rain.setValue(false);
         } else {
            FogShader.writeVertex().reset();
         }

         var1.run();
      });
      snow.setOnChange(() -> {
         if (!snow.get()) {
            FogShader.writeVertex().reset();
         }
      });
      liveSounds.setOnChange(() -> {
         if (!liveSounds.get()) {
            AmbienceSoundInstance.updateFadingSound().stopAll();
         }
      });
      tintStrength.setOnChange(var1);
      biomeSkyColor.setOnChange(var1);
      foliageColor.setOnChange(var1);
      waterColor.setOnChange(var1);
   }

   private float getSunAngle() {
      Float var1 = (Float)mc.level.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, BlockPos.ZERO);
      return var1 * (float) (Math.PI / 180.0);
   }

   private void refreshLevelRenderer() {
      if (mc.level != null && mc.levelExtractor != null) {
         mc.levelExtractor.allChanged();
      }
   }

   private static boolean isWeatherActive() {
      return skyMode.isMode(STORM) || rain.get() || isWinterBiome() && snow.get();
   }

   public void tintColor(AmbientSoundEvent var1) {
      boolean var2 = mc.level != null && (mc.level.dimension().equals(Level.NETHER) || mc.level.dimension().equals(Level.END));
      if (liveSounds.get() && var2) {
         var1.getAmbientSounds(AmbientSounds.EMPTY);
      }
   }

   private static int getWinterSkyColor() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.level == null) {
         return -6306077;
      }

      long var1 = Math.floorMod(var0.level.getDefaultClockTime(), 24000L);
      double var3 = (var1 - 6000L) / 24000.0 * Math.PI * 2.0;
      float var5 = (float)(Math.cos(var3) * 0.5 + 0.5);
      float var6 = smoothstep(0.14F, 0.68F, var5);
      int var7 = -16313565;
      int var8 = -6306077;
      int var9 = lerpColor(var7, var8, var6);
      float var10 = Math.min(timeDistance(var1, 0L), timeDistance(var1, 12000L));
      float var11 = 1.0F - smoothstep(0.0F, 1900.0F, var10);
      return lerpColor(var9, -10322789, var11 * 0.32F);
   }

   public void onWorldRender(WorldRenderEvent var1) {
      this.updateLeafCutout();
      if (mc.level != null) {
         boolean var2 = isWinterSnowEnabled();
         if (var2 && fireflies.get()) {
            fireflies.setValue(false);
         }

         BloomParticleRenderer.drawQuad()
            .drawQuad(
               var1, fireflies.get() && !var2, onlyAtNight.get(), Math.round(fireflyCount.get()), fireflyRadius.get(), fireflySize.get(), fireflyColor.get()
            );
         boolean var3 = skyMode.isMode(STORM);
         boolean var4 = var3 || blurFog.get();
         if (blurSky.get() || var4) {
            float var5 = this.fogStartDistance;
            float var6 = this.fogEndDistance;
            if (var3) {
               var5 = 0.0F;
               var6 = 31.0F;
            } else if (customDistance.get()) {
               var5 = blurDistance.get();
               var6 = var5 + smoothness.get();
            }

            BlurFogShader.getInstance().getInstance(blurSky.get(), var4, blurStrength.get(), var5, var6);
         }

         if (isBiomeColorsActive()) {
            SaturationShader.render()
               .render(tintColor(Ambience.TintTarget.LIGHT), lightStrength.get(), tintColor(Ambience.TintTarget.FOLIAGE), tintStrength.get());
         }
      }
   }

   public static boolean hasWeatherEffects() {
      return isRainWeather() || isWinterSnowEnabled();
   }

   public void onWorldRender(WorldLoadEvent var1) {
      WeatherShader.applyWindSway().reset();
      FogShader.writeVertex().reset();
      BloomParticleRenderer.drawQuad().clear();
      AmbienceSoundInstance.updateFadingSound().stopAll();
   }

   @Override
   public void onDisable() {
      timeControlActive = false;
      this.restoreLeafCutout();
      WeatherShader.applyWindSway().reset();
      FogShader.writeVertex().reset();
      BloomParticleRenderer.drawQuad().clear();
      AmbienceSoundInstance.updateFadingSound().stopAll();
      this.refreshLevelRenderer();
      super.onDisable();
   }

   private void tintColor(FogColorEvent var1, float var2, float var3) {
      var1.getFogData().environmentalStart = var2;
      var1.getFogData().environmentalEnd = var3;
      var1.getFogData().renderDistanceStart = var2;
      var1.getFogData().renderDistanceEnd = var3;
      var1.getFogData().skyEnd = var3;
      var1.getFogData().cloudEnd = var3;
      this.fogStartDistance = var2;
      this.fogEndDistance = var3;
   }

   private static float timeDistance(long var0, long var2) {
      long var4 = Math.abs(var0 - var2);
      return (float)Math.min(var4, 24000L - var4);
   }

   public static boolean isSkyEffectsActive() {
      return isModuleEnabled() && hasBiomeColorTheme() && !skyMode.isMode(DO_NOTHING);
   }

   public static boolean isBiomeColorsActive() {
      return isModuleEnabled() && !biomeColors.isMode(DO_NOT_CHANGE);
   }

   public void tintColor(SkyColorEvent var1) {
      if (mc.level != null && hasBiomeColorTheme() && !skyMode.isMode(DO_NOTHING)) {
         float var2 = this.getSunAngle();
         BlurShader var3 = BlurShader.getInstance();
         switch ((String)skyMode.get()) {
            case NEBULA:
               var3.renderNebulaSky(-13369498, -16777174, -5570561, this.fogRed, this.fogGreen, this.fogBlue, nebulaSpeed.get());
               break;
            case AURORA:
               var3.renderAuroraSky(-16250337, -14683533, -10914817, this.fogRed, this.fogGreen, this.fogBlue, auroraSpeed.get());
               break;
            case GALAXY:
               var3.renderGalaxySky(-16447468, -9749249, -45112, -1511169, this.fogRed, this.fogGreen, this.fogBlue, galaxySpeed.get());
               break;
            case SUNSET:
               var3.renderSunsetSky(var2, -15065024, -34243, -6488, -42389, this.fogRed, this.fogGreen, this.fogBlue, sunsetSpeed.get());
               break;
            case STORM:
               var3.renderStormSky(-16052192, -12958106, -2299393, this.fogRed, this.fogGreen, this.fogBlue, stormSpeed.get());
               break;
            case CYBER:
               var3.renderCyberSky(-16448240, -16715521, -65366, this.fogRed, this.fogGreen, this.fogBlue, cyberSpeed.get());
               break;
            case BLOODY:
               var3.renderCrimsonSky(var2, -15071992, -5238752, -43725, this.fogRed, this.fogGreen, this.fogBlue, bloodySpeed.get());
               break;
            case PLASMA:
               var3.renderPlasmaSky(-15070656, -16711732, -47958, this.fogRed, this.fogGreen, this.fogBlue, plasmaSpeed.get());
               break;
            case ECLIPSE:
               var3.renderEclipseSky(var2, -16185839, -9102812, -9821, this.fogRed, this.fogGreen, this.fogBlue, eclipseMovement.get());
               break;
            case BLACK_HOLE:
               var3.renderBlackHoleSky(-16711418, -35282, -11142, this.fogRed, this.fogGreen, this.fogBlue, blackHoleRotation.get());
               break;
            case MOONLIGHT:
               var3.renderMoonlightSky(-16381156, -1577729, -8284219, this.fogRed, this.fogGreen, this.fogBlue, moonlightSpeed.get());
               break;
            case HACKER:
               var3.renderHackerSky(-16772599, -16715670, -10879078, this.fogRed, this.fogGreen, this.fogBlue, hackerCodeSpeed.get());
               break;
            default:
               var3.renderTexturedSky(var2, -14786636, -6503188, -8024, sun.get(), this.fogRed, this.fogGreen, this.fogBlue);
         }

         var1.setCancelled(true);
      }
   }

   public static int tintSkyColor(int var0) {
      if (!isBiomeColorsActive()) {
         return var0;
      }

      int var1 = biomeColors.isMode(WINTER) ? getWinterSkyColor() : tintColor(Ambience.TintTarget.SKY);
      return lerpColor(var0, var1, tintStrength.get());
   }

   public enum TintTarget {
      GRASS,
      FOLIAGE,
      WATER,
      SKY,
      LIGHT;
   }
}
