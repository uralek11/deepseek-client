package sg.ec;


public class ThirdPersonHandsEvent extends CancellableEvent {
   private boolean vanillaFirstPerson;

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ThirdPersonHandsEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.isVanillaFirstPerson() == var2.isVanillaFirstPerson();
      }
   }

   public ThirdPersonHandsEvent(boolean var1) {
      this.vanillaFirstPerson = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + (this.isVanillaFirstPerson() ? 79 : 97);
   }

   public boolean isVanillaFirstPerson() {
      return this.vanillaFirstPerson;
   }

   @Override
   public String toString() {
      return "EventThirdPersonRender(thirdperson=" + this.isVanillaFirstPerson() + ")";
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ThirdPersonHandsEvent;
   }

   public void setVanillaFirstPerson(boolean var1) {
      this.vanillaFirstPerson = var1;
   }
}
