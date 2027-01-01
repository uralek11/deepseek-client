package sg.ec;

public final class RomanNumeralUtil {
   private static final String VIII = "VIII";
   private static final String LXXX = "LXXX";
   private static final String[] STRING_TABLE = new String[]{"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", LXXX, "XC"};
   private static final String[] unitNumerals = new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", VIII, "IX"};

   private RomanNumeralUtil() {
   }

   public static String toRoman(int var0) {
      if (var0 <= 0) {
         return Integer.toString(var0);
      } else {
         return var0 >= 100 ? Integer.toString(var0) : STRING_TABLE[var0 / 10] + unitNumerals[var0 % 10];
      }
   }
}
