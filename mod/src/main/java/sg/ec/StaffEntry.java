package sg.ec;

import net.minecraft.network.chat.Component;

public class StaffEntry {
   private final boolean vanished;
   private final String name;
   private final Component component;

   public Component getPrefix() {
      return this.component;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof StaffEntry var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getName();
         Object var4 = var2.getName();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public String getName() {
      return this.name;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof StaffEntry;
   }

   public StaffEntry(String var1, Component var2, boolean var3) {
      this.name = var1;
      this.component = var2;
      this.vanished = var3;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getName();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public boolean isVanished() {
      return this.vanished;
   }
}
