package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.mixins.accessors.CreativeInventoryScreenAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.JigsawBlockScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.screen.ingame.StructureBlockScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemGroup.Type;
import net.minecraft.util.math.MathHelper;
public class ArrowControls extends Module {
   public NumberSetting speed = new NumberSetting("Speed", "The speed at which the camera will be moving at.", 1.0F, 0.1F, 10.0F);
   public BooleanSetting inventory = new BooleanSetting("Inventory", "Allows you to control the camera when a screen is opened.", true);
   private long lastUpdateTime;

   public ArrowControls() {
      super("ArrowControls", "允许你按上下左右键控制视角", ModuleCategory.MOVEMENT);
      this.setDescription("箭头控制");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (mc.currentScreen == null
            || this.inventory.getValue()
               && !(mc.currentScreen instanceof ChatScreen)
               && !(mc.currentScreen instanceof BookEditScreen)
               && !(mc.currentScreen instanceof SignEditScreen)
               && !(mc.currentScreen instanceof JigsawBlockScreen)
               && !(mc.currentScreen instanceof StructureBlockScreen)
               && !(mc.currentScreen instanceof AnvilScreen)
               && (!(mc.currentScreen instanceof CreativeInventoryScreen) || CreativeInventoryScreenAccessor.getSelectedTab().getType() != Type.SEARCH)) {
            float f = 0.0F;
            float f2 = 0.0F;
            float f3 = (float)(System.currentTimeMillis() - this.lastUpdateTime) / 10.0F * this.speed.getValue().floatValue();
            this.lastUpdateTime = System.currentTimeMillis();
            if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 263)) {
               f = 0.0F - f3;
            }

            if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 262)) {
               f += f3;
            }

            if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 265)) {
               f2 = 0.0F - f3;
            }

            if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 264)) {
               f2 += f3;
            }

            ClientPlayerEntity player = mc.player;
            float f4 = mc.player.getYaw() + f;
            player.setYaw(f4);
            mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + f2, -90.0F, 90.0F));
         }
      }
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.speed.getValue().floatValue());
   }
}
