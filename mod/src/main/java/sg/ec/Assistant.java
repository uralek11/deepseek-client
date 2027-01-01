package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/**
 * DeepSeek text assistant. Understands Russian and English.
 * Works fully offline (rule based). If an API key is saved with ".deepseek key <key>"
 * unknown phrases are additionally sent to the DeepSeek API and turned into actions.
 */
public final class Assistant implements MinecraftAccess {
   private static final Map<String, String> MODULE_ALIASES = new LinkedHashMap<>();
   private static final Map<String, String[]> CATEGORY_ALIASES = new LinkedHashMap<>();
   private static final Map<String, String[]> PRESETS = new LinkedHashMap<>();
   private static final String[] ON = {"включи", "включить", "вкл", "enable", "on", "activate", "start", "запусти", "turn on", "enabled"};
   private static final String[] OFF = {"выключи", "выключить", "выкл", "отключи", "disable", "off", "stop", "turn off", "disabled"};
   private static final String[] TRUE_WORDS = {"on", "true", "yes", "да", "вкл", "включено", "включи"};
   private static final String[] FALSE_WORDS = {"off", "false", "no", "нет", "выкл", "выключено", "выключи"};

   static {
      alias("attackaura", "killaura", "киллаура", "килаура", "кила", "аура", "aura", "ka", "кс");
      alias("fullbright", "fb", "яркость", "фуллбрайт", "ночное зрение", "nightvision");
      alias("entityesp", "esp", "еспешка", "есп", "подсветка", "chams");
      alias("blockesp", "бесп", "блок есп");
      alias("tags", "неймтеги", "нейм теги", "nametags", "теги");
      alias("sprint", "спринт", "автоспринт");
      alias("velocity", "антиотбрасывание", "антикб", "antikb", "velo", "велосити");
      alias("autototem", "тотем", "автототем", "totem");
      alias("flight", "полет", "полёт", "fly", "флай");
      alias("speed", "скорость", "спид");
      alias("noslow", "ноуслоу", "беззамедления");
      alias("freecamera", "фрикам", "freecam", "камера");
      alias("thirdperson", "третьелицо", "третье лицо", "3 лицо");
      alias("aspectratio", "аспект", "растяжка", "stretch");
      alias("jumpcircle", "круги", "круг прыжка");
      alias("viewmodel", "рука", "вьюмодель", "руки");
      alias("autoarmor", "автоброня", "броня");
      alias("chesstealer", "стилер", "chest stealer", "стиллер");
      alias("triggerbot", "триггер", "триггербот");
      alias("aimassist", "аим", "аимассист", "aim");
      alias("hitboxes", "хитбоксы", "хитбокс", "hitbox");
      alias("autoeat", "автоеда", "автоеат");
      alias("autofish", "автоудочка", "рыбалка", "fishing");

      CATEGORY_ALIASES.put("Visuals", new String[]{"visuals", "visual", "render", "визуалы", "визуал", "визуалка", "визуальные", "рендер", "графика"});
      CATEGORY_ALIASES.put("Combat", new String[]{"combat", "pvp", "комбат", "бой", "боевые", "пвп", "драка"});
      CATEGORY_ALIASES.put("Movement", new String[]{"movement", "move", "мув", "мувмент", "движение", "передвижение"});
      CATEGORY_ALIASES.put("Player", new String[]{"player", "игрок", "плеер"});
      CATEGORY_ALIASES.put("Miscellaneous", new String[]{"misc", "miscellaneous", "разное", "мисц", "прочее"});

      PRESETS.put("Visuals", new String[]{"Tags", "Entity ESP", "FullBright", "Block Overlay", "Jump Circle", "Trajectory", "Hit Color", "Arrows", "Sword Animations", "Removals"});
      PRESETS.put("Combat", new String[]{"Attack Aura", "Auto Totem", "No Friend Damage", "Velocity"});
      PRESETS.put("Movement", new String[]{"Sprint", "Gui Move"});
      PRESETS.put("Player", new String[]{"Auto Armor", "Auto Tool", "Auto Respawn"});
      PRESETS.put("Miscellaneous", new String[]{});
   }

   private Assistant() {
   }

   private static void alias(String module, String... names) {
      for (String name : names) {
         MODULE_ALIASES.put(norm(name), module);
      }
   }

   // ------------------------------------------------------------------ text helpers

   static String norm(String s) {
      return s.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[^\\p{L}\\p{Nd}.,\\- ]", " ").trim().replaceAll("\\s+", " ");
   }

   private static String key(String s) {
      return norm(s).replaceAll("[^\\p{L}\\p{Nd}]", "");
   }

   private static boolean containsAny(List<String> tokens, String text, String[] words) {
      for (String w : words) {
         if (w.contains(" ") ? text.contains(w) : tokens.contains(w)) {
            return true;
         }
      }

      return false;
   }

   /** Very small Russian stemmer so "киллауру", "киллауры", "киллаура" all match. */
   static String stem(String s) {
      s = key(s);
      for (String end : new String[]{"ов", "ев", "ам", "ям", "ах", "ях", "ом", "ем", "ой", "ей", "ую", "юю", "ами", "ями"}) {
         if (s.length() > end.length() + 3 && s.endsWith(end)) {
            return s.substring(0, s.length() - end.length());
         }
      }

      if (s.length() > 4 && "аяуюыиеоьй".indexOf(s.charAt(s.length() - 1)) >= 0) {
         s = s.substring(0, s.length() - 1);
      }

      return s;
   }

   private static int distance(String a, String b) {
      int[] prev = new int[b.length() + 1];
      int[] cur = new int[b.length() + 1];
      for (int j = 0; j <= b.length(); j++) {
         prev[j] = j;
      }

      for (int i = 1; i <= a.length(); i++) {
         cur[0] = i;
         for (int j = 1; j <= b.length(); j++) {
            int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
            cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
         }

         int[] tmp = prev;
         prev = cur;
         cur = tmp;
      }

      return prev[b.length()];
   }

   // ------------------------------------------------------------------ messages

   private static void say(String text) {
      ChatUtil.sendPrefixedMessage(Component.literal(text).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)));
   }

   private static void gray(String text) {
      ChatUtil.sendPrefixedMessage(Component.literal(text).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
   }

   private static boolean ru(String text) {
      return text.chars().anyMatch(c -> c >= 0x400 && c <= 0x4FF);
   }

   // ------------------------------------------------------------------ module lookup

   private static List<Module> modules() {
      DeepSeekClient client = DeepSeekClient.getInstance();
      return client == null || client.getModuleManager() == null ? List.of() : client.getModuleManager().getModules();
   }

   static Module findModule(String name) {
      String k = key(name);
      if (k.isEmpty()) {
         return null;
      }

      String aliased = MODULE_ALIASES.get(norm(name));
      if (aliased != null) {
         k = aliased;
      } else if (MODULE_ALIASES.containsKey(k)) {
         k = MODULE_ALIASES.get(k);
      }

      for (Module m : modules()) {
         if (key(m.getName()).equals(k)) {
            return m;
         }
      }

      return null;
   }

   /** Finds the best module mentioned in the token list; returns null if nothing is close. */
   private static Module bestModule(List<String> tokens, String text, boolean[] used) {
      Module best = null;
      int bestScore = 0;
      // multi word / alias phrases first
      for (Map.Entry<String, String> e : MODULE_ALIASES.entrySet()) {
         if (text.contains(e.getKey()) && e.getKey().length() >= 3) {
            Module m = findModule(e.getValue());
            if (m != null && e.getKey().length() > bestScore) {
               best = m;
               bestScore = e.getKey().length();
            }
         }
      }

      for (Module m : modules()) {
         String mk = key(m.getName());
         if (mk.length() >= 3 && text.replace(" ", "").contains(mk) && mk.length() + 100 > bestScore) {
            best = m;
            bestScore = mk.length() + 100;
         }
      }

      if (best != null) {
         return best;
      }

      for (String token : tokens) {
         if (key(token).length() < 4) {
            continue;
         }

         String ts = stem(token);
         for (Map.Entry<String, String> e : MODULE_ALIASES.entrySet()) {
            if (!e.getKey().contains(" ") && e.getKey().length() >= 4 && stem(e.getKey()).equals(ts)) {
               Module m = findModule(e.getValue());
               if (m != null) {
                  return m;
               }
            }
         }
      }

      for (String token : tokens) {
         String tk = key(token);
         if (tk.length() < 4) {
            continue;
         }

         for (Module m : modules()) {
            int d = distance(tk, key(m.getName()));
            if (d <= (tk.length() >= 7 ? 2 : 1)) {
               return m;
            }
         }
      }

      return null;
   }

   private static String categoryOf(List<String> tokens, String text) {
      for (Map.Entry<String, String[]> e : CATEGORY_ALIASES.entrySet()) {
         for (String a : e.getValue()) {
            if (tokens.contains(a) || (a.contains(" ") && text.contains(a)) || (a.length() >= 4 && tokens.stream().anyMatch(x -> stem(x).equals(stem(a))))) {
               return e.getKey();
            }
         }
      }

      return null;
   }

   // ------------------------------------------------------------------ entry point

   public static void handle(String raw) {
      String text = norm(raw == null ? "" : raw);
      boolean russian = ru(raw == null ? "" : raw);
      List<String> tokens = new ArrayList<>(List.of(text.split(" ")));
      if (text.isEmpty() || containsAny(tokens, text, new String[]{"help", "помощь", "помоги", "хелп", "что умеешь"}) && tokens.size() <= 3) {
         help(russian);
         return;
      }

      if (tokens.get(0).equals("key") || tokens.get(0).equals("ключ")) {
         saveKey(tokens.size() > 1 ? raw.trim().split("\\s+", 2)[1].trim() : "", russian);
         return;
      }

      boolean wantsOn = containsAny(tokens, text, ON);
      boolean wantsOff = containsAny(tokens, text, OFF);
      boolean wantsToggle = containsAny(tokens, text, new String[]{"toggle", "переключи"});
      boolean wantsList = containsAny(tokens, text, new String[]{"list", "список", "покажи", "show", "modules", "модули", "что есть", "какие"});
      boolean wantsConfig = containsAny(tokens, text, new String[]{"настрой", "настроить", "настройки", "настройка", "configure", "config", "setup", "set", "setting", "settings", "preset", "пресет", "поставь", "установи", "измени", "change"});
      boolean wantsReset = containsAny(tokens, text, new String[]{"reset", "сброс", "сбрось", "default", "дефолт"});

      String category = categoryOf(tokens, text);
      Module module = bestModule(tokens, text, null);
      boolean categoryOnly = category != null && (module == null || module.getCategory().getName().equals(category) && key(module.getName()).length() < 4);

      if (wantsList && module == null) {
         listModules(category, russian);
         return;
      }

      if (module != null && !categoryOnly) {
         if (wantsReset) {
            resetModule(module, russian);
         } else if (wantsConfig || hasValueWords(tokens)) {
            configureModule(module, tokens, text, wantsOff, russian);
         } else if (wantsOff) {
            module.setEnabled(false);
            say(module.getName() + (russian ? " выключен." : " disabled."));
         } else if (wantsToggle) {
            module.toggle();
            say(module.getName() + (module.isEnabled() ? (russian ? " включен." : " enabled.") : (russian ? " выключен." : " disabled.")));
         } else if (wantsOn) {
            module.setEnabled(true);
            say(module.getName() + (russian ? " включен." : " enabled."));
         } else {
            describeModule(module, russian);
         }

         return;
      }

      if (category != null) {
         if (wantsOff) {
            applyPreset(category, false, russian);
         } else if (wantsConfig || wantsOn) {
            applyPreset(category, true, russian);
         } else {
            listModules(category, russian);
         }

         return;
      }

      if (!askApi(raw, russian)) {
         unknown(tokens, russian);
      }
   }

   private static boolean hasValueWords(List<String> tokens) {
      for (String t : tokens) {
         if (t.matches("-?\\d+([.,]\\d+)?")) {
            return true;
         }
      }

      return false;
   }

   // ------------------------------------------------------------------ actions

   private static void help(boolean russian) {
      if (russian) {
         say("Я текстовый помощник DeepSeek Client. Пиши .deepseek или .дипсик и что нужно:");
         gray(".дипсик настрой визуалы  - включить набор визуальных модулей");
         gray(".дипсик включи киллауру / выключи киллауру");
         gray(".дипсик настрой киллауру радиус 4 режим funtime");
         gray(".дипсик киллаура metahvh  (ротация MetaHVH)");
         gray(".дипсик киллаура ragehvh  (рейдж для хвх без античита)");
         gray(".дипсик список визуалов  |  .дипсик настройки киллауры");
         gray(".дипсик выключи комбат  |  .дипсик сбрось киллауру");
         gray(".дипсик ключ <DeepSeek API key>  - подключить нейросеть для сложных фраз");
      } else {
         say("I'm the DeepSeek Client text assistant. Type .deepseek (or .дипсик) and what you need:");
         gray(".deepseek configure visuals  - enable a set of visual modules");
         gray(".deepseek enable killaura / disable killaura");
         gray(".deepseek configure killaura range 4 mode funtime");
         gray(".deepseek killaura metahvh  (MetaHVH rotation)");
         gray(".deepseek killaura ragehvh  (rage mode for no-anticheat HvH)");
         gray(".deepseek list visuals  |  .deepseek settings killaura");
         gray(".deepseek disable combat  |  .deepseek reset killaura");
         gray(".deepseek key <DeepSeek API key>  - connect the AI for complex phrases");
      }
   }

   private static void listModules(String category, boolean russian) {
      StringBuilder sb = new StringBuilder();
      for (Module m : modules()) {
         if (category == null || m.getCategory().getName().equals(category)) {
            if (!sb.isEmpty()) {
               sb.append(", ");
            }

            sb.append(m.isEnabled() ? "[+]" : "").append(m.getName());
         }
      }

      say((category == null ? (russian ? "Все модули" : "All modules") : category) + " ([+] = " + (russian ? "включён" : "on") + "):");
      gray(sb.toString());
   }

   private static void describeModule(Module module, boolean russian) {
      say(module.getName() + " - " + (module.isEnabled() ? (russian ? "включён" : "on") : (russian ? "выключен" : "off")) + " (" + module.getCategory().getName() + ")");
      StringBuilder sb = new StringBuilder();
      for (Setting<?> s : module.getSettings()) {
         if (s instanceof BooleanSetting || s instanceof NumberSetting || s instanceof ModeSetting) {
            if (!sb.isEmpty()) {
               sb.append(" | ");
            }

            sb.append(s.getName()).append(" = ").append(s.get());
            if (s instanceof ModeSetting ms) {
               sb.append(" {").append(String.join("/", ms.modes)).append("}");
            }
         }
      }

      gray(sb.isEmpty() ? (russian ? "Нет настроек." : "No settings.") : sb.toString());
      gray(russian ? "Изменить: .дипсик настрой " + module.getName() + " <настройка> <значение>" : "Change: .deepseek configure " + module.getName() + " <setting> <value>");
   }

   private static void applyPreset(String category, boolean on, boolean russian) {
      String[] names = on ? PRESETS.getOrDefault(category, new String[0]) : null;
      List<String> done = new ArrayList<>();
      if (on) {
         for (String n : names) {
            Module m = findModule(n);
            if (m != null && m.getCategory().getName().equals(category)) {
               m.setEnabled(true);
               done.add(m.getName());
            }
         }
      } else {
         for (Module m : modules()) {
            if (m.getCategory().getName().equals(category) && m.isEnabled()) {
               m.setEnabled(false);
               done.add(m.getName());
            }
         }
      }

      if (done.isEmpty()) {
         say(russian ? "Для " + category + " нечего менять. Посмотри список: .дипсик список " + category : "Nothing to change for " + category + ". See: .deepseek list " + category);
         return;
      }

      say((on ? (russian ? "Включил: " : "Enabled: ") : (russian ? "Выключил: " : "Disabled: ")) + String.join(", ", done));
      if (on) {
         gray(russian ? "Тонкая настройка: .дипсик настрой <модуль> <настройка> <значение>" : "Fine tune: .deepseek configure <module> <setting> <value>");
      }
   }

   private static void resetModule(Module module, boolean russian) {
      for (Setting<?> s : module.getSettings()) {
         if (s instanceof BooleanSetting b) {
            b.setValue(b.getDefaultValue());
         } else if (s instanceof NumberSetting n) {
            n.setClamped(n.defaultValue);
         } else if (s instanceof ModeSetting m) {
            m.setValue(m.defaultMode);
         }
      }

      say(module.getName() + (russian ? ": настройки сброшены." : ": settings reset."));
   }

   private static void configureModule(Module module, List<String> tokens, String text, boolean wantsOff, boolean russian) {
      List<String> changes = new ArrayList<>();
      List<Setting<?>> settings = module.getSettings();
      boolean[] consumed = new boolean[tokens.size()];

      for (Setting<?> s : settings) {
         String sk = key(s.getName());
         if (sk.length() < 2) {
            continue;
         }

         int at = indexOfSetting(tokens, s, sk, key(module.getName()));
         if (at < 0) {
            continue;
         }

         if (s instanceof NumberSetting n) {
            Float v = numberAfter(tokens, at);
            if (v != null) {
               n.setClamped(v);
               changes.add(n.getName() + "=" + n.get());
               consumed[at] = true;
            }
         } else if (s instanceof BooleanSetting b) {
            Boolean v = boolAround(tokens, at);
            b.setValue(v == null ? !b.get() : v);
            changes.add(b.getName() + "=" + b.get());
            consumed[at] = true;
         } else if (s instanceof ModeSetting m) {
            String mode = modeAfter(tokens, at, m);
            if (mode != null) {
               m.setValue(mode);
               changes.add(m.getName() + "=" + mode);
               consumed[at] = true;
            }
         }
      }

      // a bare mode name ("killaura funtime") sets the matching mode
      for (Setting<?> s : settings) {
         if (s instanceof ModeSetting m) {
            for (String mode : m.modes) {
               String mk = key(mode);
               if (mk.length() >= 3 && tokens.stream().anyMatch(t -> key(t).equals(mk)) && !mode.equalsIgnoreCase(m.get())) {
                  boolean already = changes.stream().anyMatch(c -> c.startsWith(m.getName() + "="));
                  if (!already) {
                     m.setValue(mode);
                     changes.add(m.getName() + "=" + mode);
                  }
               }
            }
         }
      }

      boolean viewOnly = changes.isEmpty() && (tokens.contains("настройки") || tokens.contains("settings") || tokens.contains("setting"));
      if (viewOnly) {
         describeModule(module, russian);
         return;
      }

      if (wantsOff) {
         module.setEnabled(false);
         changes.add(russian ? "выключен" : "disabled");
      } else if (!module.isEnabled()) {
         module.setEnabled(true);
         changes.add(russian ? "включен" : "enabled");
      }

      if (changes.isEmpty()) {
         describeModule(module, russian);
      } else {
         say(module.getName() + ": " + String.join(", ", changes));
      }
   }

   private static int indexOfSetting(List<String> tokens, Setting<?> s, String sk, String moduleKey) {
      String[] synonyms = synonymsFor(sk);
      for (int i = 0; i < tokens.size(); i++) {
         String tk = key(tokens.get(i));
         if (tk.length() < 3 || moduleKey.contains(tk)) {
            continue;
         }

         if (sk.contains(tk) || tk.contains(sk) && sk.length() >= 4) {
            return i;
         }

         for (String syn : synonyms) {
            if (tk.equals(syn)) {
               return i;
            }
         }
      }

      return -1;
   }

   private static String[] synonymsFor(String settingKey) {
      if (settingKey.contains("radius") || settingKey.contains("радиус") || settingKey.contains("дистан") || settingKey.contains("range")) {
         return new String[]{"radius", "радиус", "range", "дальность", "дистанция", "distance", "reach"};
      }

      if (settingKey.contains("speed") || settingKey.contains("скорость")) {
         return new String[]{"speed", "скорость", "спид"};
      }

      if (settingKey.contains("rotation") || settingKey.contains("ротац")) {
         return new String[]{"rotation", "ротация", "ротейшн", "rotate"};
      }

      if (settingKey.contains("mode") || settingKey.contains("режим")) {
         return new String[]{"mode", "режим"};
      }

      return new String[0];
   }

   private static Float numberAfter(List<String> tokens, int at) {
      for (int i = at + 1; i < Math.min(tokens.size(), at + 3); i++) {
         if (tokens.get(i).matches("-?\\d+([.,]\\d+)?")) {
            return Float.parseFloat(tokens.get(i).replace(',', '.'));
         }
      }

      if (at > 0 && tokens.get(at - 1).matches("-?\\d+([.,]\\d+)?")) {
         return Float.parseFloat(tokens.get(at - 1).replace(',', '.'));
      }

      return null;
   }

   private static Boolean boolAround(List<String> tokens, int at) {
      for (int i = Math.max(0, at - 1); i < Math.min(tokens.size(), at + 3); i++) {
         if (i == at) {
            continue;
         }

         String t = tokens.get(i);
         if (java.util.Arrays.asList(TRUE_WORDS).contains(t)) {
            return true;
         }

         if (java.util.Arrays.asList(FALSE_WORDS).contains(t)) {
            return false;
         }
      }

      return null;
   }

   private static String modeAfter(List<String> tokens, int at, ModeSetting m) {
      for (int i = at + 1; i < Math.min(tokens.size(), at + 4); i++) {
         String tk = key(tokens.get(i));
         for (String mode : m.modes) {
            if (key(mode).equals(tk)) {
               return mode;
            }
         }
      }

      for (int i = 0; i < tokens.size(); i++) {
         String tk = key(tokens.get(i));
         for (String mode : m.modes) {
            if (tk.length() >= 3 && key(mode).equals(tk)) {
               return mode;
            }
         }
      }

      return null;
   }

   private static void unknown(List<String> tokens, boolean russian) {
      say(russian ? "Не понял запрос. Попробуй: .дипсик настрой визуалы" : "I didn't get that. Try: .deepseek configure visuals");
      List<String> guesses = new ArrayList<>();
      for (String t : tokens) {
         String tk = key(t);
         if (tk.length() < 3) {
            continue;
         }

         for (Module m : modules()) {
            String mk = key(m.getName());
            if (mk.contains(tk) || distance(tk, mk) <= 2) {
               guesses.add(m.getName());
            }
         }
      }

      if (!guesses.isEmpty()) {
         gray((russian ? "Может, ты имел в виду: " : "Did you mean: ") + String.join(", ", guesses.stream().distinct().limit(6).toList()));
      }

      gray(russian ? "Список команд: .дипсик помощь" : "Command list: .deepseek help");
   }

   // ------------------------------------------------------------------ DeepSeek API (optional)

   private static Path keyFile() {
      return Path.of(ClientPaths.SYSTEM_DRIVE, "temp", "assistant_key.txt");
   }

   private static void saveKey(String apiKey, boolean russian) {
      try {
         if (apiKey.isBlank()) {
            Files.deleteIfExists(keyFile());
            say(russian ? "API-ключ удалён. Работаю офлайн." : "API key removed. Working offline.");
            return;
         }

         Files.createDirectories(keyFile().getParent());
         Files.writeString(keyFile(), apiKey.trim());
         say(russian ? "API-ключ сохранён. Сложные фразы теперь понимает DeepSeek AI." : "API key saved. DeepSeek AI now handles complex phrases.");
      } catch (Exception e) {
         say("Error: " + e.getMessage());
      }
   }

   private static boolean askApi(String raw, boolean russian) {
      String apiKey;
      try {
         if (!Files.exists(keyFile())) {
            return false;
         }

         apiKey = Files.readString(keyFile()).trim();
      } catch (Exception e) {
         return false;
      }

      if (apiKey.isEmpty()) {
         return false;
      }

      StringBuilder catalog = new StringBuilder();
      for (Module m : modules()) {
         catalog.append(m.getName()).append(" [").append(m.getCategory().getName()).append("]");
         StringBuilder st = new StringBuilder();
         for (Setting<?> s : m.getSettings()) {
            if (s instanceof BooleanSetting) {
               st.append(s.getName()).append(":bool,");
            } else if (s instanceof NumberSetting n) {
               st.append(s.getName()).append(":number(").append(n.min).append("-").append(n.max).append("),");
            } else if (s instanceof ModeSetting ms) {
               st.append(s.getName()).append(":mode{").append(String.join("/", ms.modes)).append("},");
            }
         }

         catalog.append(" {").append(st).append("}\n");
      }

      String system = "You control a Minecraft client. Reply ONLY with a JSON array of actions. Each action: "
         + "{\"action\":\"enable|disable|set\",\"module\":\"exact module name\",\"setting\":\"exact setting name (for set)\",\"value\":\"value (for set)\"}. "
         + "Use only modules/settings from the catalog. User may write Russian or English.\nCatalog:\n" + catalog;
      JsonObject body = new JsonObject();
      body.addProperty("model", "deepseek-chat");
      body.addProperty("temperature", 0);
      JsonArray messages = new JsonArray();
      messages.add(message("system", system));
      messages.add(message("user", raw));
      body.add("messages", messages);

      say(russian ? "Думаю..." : "Thinking...");
      Thread thread = new Thread(() -> {
         try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.deepseek.com/chat/completions"))
               .timeout(Duration.ofSeconds(30))
               .header("Content-Type", "application/json")
               .header("Authorization", "Bearer " + apiKey)
               .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
               .build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
               mc.execute(() -> say("DeepSeek API: HTTP " + response.statusCode()));
               return;
            }

            String content = JsonParser.parseString(response.body())
               .getAsJsonObject().getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message").get("content").getAsString();
            int a = content.indexOf('[');
            int b = content.lastIndexOf(']');
            JsonArray actions = JsonParser.parseString(content.substring(a, b + 1)).getAsJsonArray();
            mc.execute(() -> runActions(actions, russian));
         } catch (Exception e) {
            mc.execute(() -> say("DeepSeek API error: " + e.getMessage()));
         }
      }, "DeepSeek-Assistant");
      thread.setDaemon(true);
      thread.start();
      return true;
   }

   private static JsonObject message(String role, String content) {
      JsonObject o = new JsonObject();
      o.addProperty("role", role);
      o.addProperty("content", content);
      return o;
   }

   private static void runActions(JsonArray actions, boolean russian) {
      int ok = 0;
      for (JsonElement el : actions) {
         JsonObject a = el.getAsJsonObject();
         Module m = findModule(a.get("module").getAsString());
         if (m == null) {
            continue;
         }

         String action = a.get("action").getAsString();
         if (action.equals("enable")) {
            m.setEnabled(true);
            ok++;
         } else if (action.equals("disable")) {
            m.setEnabled(false);
            ok++;
         } else if (action.equals("set") && a.has("setting") && a.has("value")) {
            String value = a.get("value").getAsString();
            for (Setting<?> s : m.getSettings()) {
               if (!key(s.getName()).equals(key(a.get("setting").getAsString()))) {
                  continue;
               }

               try {
                  if (s instanceof NumberSetting n) {
                     n.setClamped(Float.parseFloat(value.replace(',', '.')));
                  } else if (s instanceof BooleanSetting b) {
                     b.setValue(java.util.Arrays.asList(TRUE_WORDS).contains(norm(value)));
                  } else if (s instanceof ModeSetting ms) {
                     for (String mode : ms.modes) {
                        if (key(mode).equals(key(value))) {
                           ms.setValue(mode);
                        }
                     }
                  }

                  ok++;
               } catch (NumberFormatException ignored) {
               }
            }
         }
      }

      say(russian ? "Готово, применено действий: " + ok : "Done, actions applied: " + ok);
   }
}
