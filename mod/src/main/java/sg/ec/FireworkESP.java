package sg.ec;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

public class FireworkESP extends Module {
   private static final String SECONDS_FORMAT = "%.1f сек.";
   private static final String FIREWORK_ESP = "Firework ESP";
   private final List<FireworkESP.FireworkMarker> activeFireworks;
   private static final String SHOW_TIME = "Отображать время";
   private final BooleanSetting showTime;
   private static final String FIREWORK_POSITION_TAG = "Показывает тег на позиции использованного фейерверка";
   private static final String TEXTURES_ITEM_FIREWORK_ROCKET_PNG = "textures/item/firework_rocket.png";

   public FireworkESP() {
      super(FIREWORK_ESP, FIREWORK_POSITION_TAG, Category.Visuals);
      this.showTime = new BooleanSetting(SHOW_TIME, true);
      this.activeFireworks = new CopyOnWriteArrayList<>();
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.showTime);
   }

   @Override
   public void onDisable() {
      this.activeFireworks.clear();
      super.onDisable();
   }

   private boolean isNearTrackedFirework(Vec3 var1) {
      double var2 = 25.0;
      return this.activeFireworks.stream().filter(FireworkESP.FireworkMarker::isActive).anyMatch(var1x -> {
         double var2x = var1.distanceToSqr(var1x.getPosition());
         return var2x <= 25.0;
      });
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.activeFireworks.clear();
   }

   private void removeExpired() {
      this.activeFireworks.removeIf(var0 -> {
         if (var0.stopwatch.getElapsed() >= var0.getLifetimeMs()) {
            if (!var0.isFadingOut()) {
               var0.startFadeOut();
            }

            return var0.isFinished();
         } else {
            return false;
         }
      });
   }

   private void renderMarker(HudRenderEvent var1, FireworkESP.FireworkMarker var2, Vector2f var3, boolean var4) {
      float var5 = var3.x - 20.0F;
      float var6 = var3.y;
      String var7 = String.format(SECONDS_FORMAT, Math.max(0.0, (var2.getLifetimeMs() - var2.stopwatch.getElapsed()) / 1000.0));
      float var8 = var4 ? FontManager.animatedFont[14].getStringWidth(var7) + 14.0F : 10.0F;
      RoundedRectShader.drawBlurRectUniformDefault(var5, var6, var8, 11.0F, ColorUtil.rgb(0, 0, 0, (int)(120.0F * var2.getAlpha())));
      RoundedRectShader.drawGlowRectCorners(
         Identifier.withDefaultNamespace(TEXTURES_ITEM_FIREWORK_ROCKET_PNG),
         var5 + 0.5F,
         var6 + 1.5F,
         8.0F,
         8.0F,
         ColorUtil.rgb(255, 255, 255, (int)(255.0F * var2.getAlpha()))
      );
      if (var4) {
         float var9 = var6 + (11.0F - FontManager.animatedFont[14].getLineHeight()) / 2.0F;
         FontManager.animatedFont[14]
            .drawComponent(var1.getGraphics(), var7, var5 + 11.0F, var9, ColorUtil.rgb(255, 255, 255, (int)(255.0F * var2.getAlpha())));
      }
   }

   public void onPacket(PacketDirectionEvent var1) {
      if (var1.isReceive()
         && var1.getPacket() instanceof ClientboundSoundPacket var2
         && var2.getSource() == SoundSource.AMBIENT
         && var2.getSound().value() == SoundEvents.FIREWORK_ROCKET_LAUNCH) {
         Vec3 var3 = new Vec3(var2.getX(), var2.getY(), var2.getZ());
         if (!this.isNearTrackedFirework(var3)) {
            this.activeFireworks.add(new FireworkESP.FireworkMarker(var3));
         }
      }
   }

   public void onHudRender(HudRenderEvent var1) {
      if (!this.activeFireworks.isEmpty()) {
         this.removeExpired();

         for (FireworkESP.FireworkMarker var3 : this.activeFireworks) {
            var3.updateAlpha();
            Vec3 var4 = var3.getPosition();
            Vector2f var5 = ProjectionHelper.createEntityBox(var4);
            if (var5 != null) {
               this.renderMarker(var1, var3, var5, this.showTime.get());
            }
         }
      }
   }

   public static class FireworkMarker {
      private final long lifetimeMs;
      private boolean fadingOut;
      private final Animation animation;
      private final Stopwatch stopwatch = new Stopwatch();
      private final Vec3 position;

      public Stopwatch getStopwatch() {
         return this.stopwatch;
      }

      public FireworkMarker(Vec3 var1) {
         this.lifetimeMs = 5000L;
         this.fadingOut = false;
         this.animation = new Animation(1.0F, 6.0F, Easing.linear);
         this.position = var1;
      }

      public float getAlpha() {
         return this.animation.getValue();
      }

      public boolean isFadingOut() {
         return this.fadingOut;
      }

      public void updateAlpha() {
         if (this.fadingOut) {
            this.animation.update(0.0F);
         }
      }

      public long getLifetimeMs() {
         return 5000L;
      }

      public boolean isFinished() {
         return this.fadingOut && this.animation.isFinished();
      }

      public void startFadeOut() {
         if (!this.fadingOut) {
            this.fadingOut = true;
            this.animation.update(0.0F);
         }
      }

      public Vec3 getPosition() {
         return this.position;
      }

      public boolean isActive() {
         return !this.fadingOut || this.getAlpha() > 0.1F;
      }
   }
}
