package sg.ec;

import ru.dreamix.protection.api.bridge.ProfileNativeBridge;

public class UserProfile {
   public static String userId;
   private static final String ADMIN = "Admin";
   public static String providerName;
   public static String subscriptionTill;
   public static String role;
   private static final String SK3DGUARDNEW = "Sk3dGuardNew";

   public static String getSubscriptionTill() {
      return subscriptionTill;
   }

   public static String getRole() {
      return role;
   }

   public static String getUserId() {
      return userId;
   }

   public static void loadProfile() {
      try {
         providerName = "Sk3dGuardNew";
         userId = String.valueOf(ProfileNativeBridge.getUserIdentifier());
         subscriptionTill = ProfileNativeBridge.getSubscriptionTill();
      } catch (NoClassDefFoundError | UnsatisfiedLinkError var0) {
         providerName = SK3DGUARDNEW;
         userId = "0";
         subscriptionTill = "01-01-2048";
         role = ADMIN;
      }
   }

   public static String getProviderName() {
      return "Sk3dGuardNew";
   }
}
