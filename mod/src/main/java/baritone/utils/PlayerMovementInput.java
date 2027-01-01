package baritone.utils;

import baritone.api.utils.input.Input;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;

public class PlayerMovementInput extends ClientInput {
   private final InputOverrideHandler handler;

   public void tick() {
      boolean var1 = this.handler.baritone.getPathingBehavior().isPathing();
      boolean var2 = !var1 && this.handler.ctx.minecraft().options.keyUp.isDown();
      boolean var3 = !var1 && this.handler.ctx.minecraft().options.keyDown.isDown();
      boolean var4 = !var1 && this.handler.ctx.minecraft().options.keyLeft.isDown();
      boolean var5 = !var1 && this.handler.ctx.minecraft().options.keyRight.isDown();
      boolean var6 = this.handler.ctx.minecraft().options.keyJump.isDown();
      boolean var7 = this.handler.ctx.minecraft().options.keyShift.isDown();
      boolean var8 = this.handler.ctx.minecraft().options.keySprint.isDown();
      float var9 = var2 == var3 ? 0.0F : (var2 ? 1.0F : -1.0F);
      float var10 = var4 == var5 ? 0.0F : (var4 ? 1.0F : -1.0F);
      if (this.handler.isInputForcedDown(Input.MOVE_FORWARD)) {
         var9 = Math.max(var9, 1.0F);
         var2 = true;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_BACK)) {
         var9 = Math.min(var9, -1.0F);
         var3 = true;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_LEFT)) {
         var10 = Math.max(var10, 1.0F);
         var4 = true;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_RIGHT)) {
         var10 = Math.min(var10, -1.0F);
         var5 = true;
      }

      if (this.handler.isInputForcedDown(Input.JUMP)) {
         var6 = true;
      }

      if (this.handler.isInputForcedDown(Input.SNEAK)) {
         var7 = true;
      }

      if (this.handler.isInputForcedDown(Input.SPRINT)) {
         var8 = true;
      }

      if (var7) {
         var10 *= 0.3F;
         var9 *= 0.3F;
      }

      Vec2 var11 = new Vec2(var10, var9);
      this.moveVector = var11.lengthSquared() < 1.0E-8F ? Vec2.ZERO : var11.normalized();
      this.keyPresses = new net.minecraft.world.entity.player.Input(var2, var3, var4, var5, var6, var7, var8);
   }

   PlayerMovementInput(InputOverrideHandler var1) {
      this.handler = var1;
   }
}
