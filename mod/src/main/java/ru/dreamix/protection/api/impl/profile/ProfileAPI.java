package ru.dreamix.protection.api.impl.profile;

import ru.dreamix.protection.api.IApi;
import ru.dreamix.protection.api.bridge.ProfileNativeBridge;
import ru.dreamix.protection.api.exceptions.ApiException;
import ru.dreamix.protection.api.impl.profile.models.ProfileInformationModel;
import ru.dreamix.protection.api.impl.profile.objects.RoleObject;
import ru.dreamix.protection.api.impl.profile.objects.SubscriptionObject;

public class ProfileAPI implements IApi<ProfileInformationModel> {
   private final ProfileInformationModel profileInformationModel;
   private static ProfileAPI allocatedProfile;

   public static ProfileAPI get() {
      if (allocatedProfile == null) {
         throw new ApiException("profile not allocated.");
      } else {
         return allocatedProfile;
      }
   }

   private static ProfileAPI createNativeProfile() throws UnsatisfiedLinkError {
      return new ProfileAPI(
         new ProfileInformationModel(
            ProfileNativeBridge.getUsername(),
            new SubscriptionObject(ProfileNativeBridge.getSubscriptionTill()),
            ProfileNativeBridge.getUserIdentifier(),
            ProfileNativeBridge.getRole(),
            ProfileNativeBridge.getLaunchedProduct()
         )
      );
   }

   public static ProfileAPI create(String var0, int var1, RoleObject var2) {
      if (allocatedProfile != null) {
         throw new ApiException("twice allocate");
      }

      try {
         return allocatedProfile = createNativeProfile();
      } catch (UnsatisfiedLinkError var3) {
         return allocatedProfile = new ProfileAPI(new ProfileInformationModel(var0, new SubscriptionObject("01.01.2048"), var1, var2, ""));
      }
   }

   public static ProfileAPI createWithProduct(String var0, int var1, RoleObject var2, String var3) {
      if (allocatedProfile != null) {
         throw new ApiException("twice allocate");
      }

      try {
         return allocatedProfile = createNativeProfile();
      } catch (UnsatisfiedLinkError var4) {
         return allocatedProfile = new ProfileAPI(new ProfileInformationModel(var0, new SubscriptionObject("01.01.2048"), var1, var2, var3));
      }
   }

   public ProfileInformationModel getModel() {
      return this.profileInformationModel;
   }

   public ProfileAPI(ProfileInformationModel var1) {
      this.profileInformationModel = var1;
   }
}
