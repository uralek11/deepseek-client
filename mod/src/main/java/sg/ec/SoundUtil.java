package sg.ec;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.AudioFormat.Encoding;
import javax.sound.sampled.LineEvent.Type;

public class SoundUtil implements MinecraftAccess {
   private static final Set<Clip> activeClips = ConcurrentHashMap.newKeySet();
   private static final String DEEPSEEK_SOUND = "DeepSeek-Sound";

   private static void startClip(String var0, float var1) {
      InputStream var2 = SoundUtil.class.getResourceAsStream("/assets/deepseek/sounds/" + var0 + ".wav");
      if (var2 != null) {
         try (AudioInputStream var3 = AudioSystem.getAudioInputStream(new BufferedInputStream(var2))) {
            AudioFormat var4 = var3.getFormat();
            AudioFormat var5 = new AudioFormat(
               Encoding.PCM_SIGNED, var4.getSampleRate(), 16, var4.getChannels(), var4.getChannels() * 2, var4.getSampleRate(), false
            );
            AudioInputStream var6 = AudioSystem.isConversionSupported(var5, var4) ? AudioSystem.getAudioInputStream(var5, var3) : var3;
            Clip var7 = AudioSystem.getClip();
            var7.open(var6);
            setClipVolume(var7, var1);
            activeClips.add(var7);
            var7.addLineListener(var1x -> {
               if (var1x.getType() == Type.STOP || var1x.getType() == Type.CLOSE) {
                  activeClips.remove(var7);
                  var7.close();
               }
            });
            var7.start();
         } catch (Exception var3_2) {
            var3_2.printStackTrace();
         }
      }
   }

   private static void setClipVolume(Clip var0, double var1) {
      if (var1 < 0.0) {
         var1 = 0.0;
      }

      if (var1 > 1.0) {
         var1 = 1.0;
      }

      if (var0.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
         FloatControl var3 = (FloatControl)var0.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
         float var4 = var3.getMinimum();
         float var5 = var3.getMaximum();
         if (var1 == 0.0) {
            var3.setValue(var4);
            return;
         }

         float var6 = (float)(20.0 * Math.log10(var1));
         if (var6 < var4) {
            var6 = var4;
         }

         if (var6 > var5) {
            var6 = var5;
         }

         var3.setValue(var6);
      }
   }

   public static void playSound(String var0) {
      if (var0 != null) {
         Sounds var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Sounds.class);
         if (var1 != null && var1.isEnabled()) {
            playSoundForced(var0, Sounds.volume.get() / 100.0F);
         }
      }
   }

   /**
    * Играет звук напрямую, не проверяя, включён ли модуль Sounds (общий рубильник звуков).
    * Используется, когда звук должен быть слышен всегда, независимо от Sounds.
    */
   public static void playSoundForced(String var0, float var1) {
      if (var0 != null && mc.player != null && mc.player.level() != null) {
         Thread var2 = new Thread(() -> startClip(var0, var1), DEEPSEEK_SOUND);
         var2.setDaemon(true);
         var2.start();
      }
   }
}
