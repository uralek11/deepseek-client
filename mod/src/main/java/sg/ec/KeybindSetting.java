package sg.ec;

import java.util.function.Supplier;

public class KeybindSetting extends Setting<Integer> {
   private static final String CHORD_BIND_KEY_OUT_OF_RANGE = "Код клавиши вне диапазона chord bind";
   public static final int MOUSE_KEY_BASE = 1000;
   private boolean chordEnabled;

   public KeybindSetting withChord() {
      this.chordEnabled = true;
      return this;
   }

   public KeybindSetting(String var1, Supplier<Boolean> var2) {
      super(var1, -1);
      this.withVisibility(var2);
   }

   public static int getSecondaryKey(int var0) {
      return isChordKey(var0) ? var0 >>> 11 & 2047 : -1;
   }

   public boolean isChordEnabled() {
      return this.chordEnabled;
   }

   public static boolean isChordKey(int var0) {
      return var0 >= 0 && (var0 & 1073741824) != 0;
   }

   public KeybindSetting(String var1) {
      super(var1, -1);
   }

   public static int withChord(int var0, int var1) {
      if (var0 < 0 || var0 > 2047 || var1 < 0 || var1 > 2047) {
         throw new IllegalArgumentException(CHORD_BIND_KEY_OUT_OF_RANGE);
      } else {
         return var0 == var1 ? var0 : 1073741824 | var0 | var1 << 11;
      }
   }

   public static int getPrimaryKey(int var0) {
      return isChordKey(var0) ? var0 & 2047 : var0;
   }
}
