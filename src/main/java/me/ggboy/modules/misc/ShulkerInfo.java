package me.ggboy.modules.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.Render2DUtils;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
public class ShulkerInfo extends Module {
   public BooleanSetting icon = new BooleanSetting("Icon", "图标", true);

   public void renderContainerPreview(DrawContext context, int i, int i2, ItemStack stack) {
      ItemStack stack2 = stack;

      try {
         ContainerComponent containerComponent = stack2.get(DataComponentTypes.CONTAINER);
         Item item = stack.getItem();
         java.awt.Color WHITE = java.awt.Color.WHITE;
         java.awt.Color color = null;
         boolean flag = item instanceof BlockItem;
         if (flag) {
            BlockItem blockItem = (BlockItem)item;
            Block block = blockItem.getBlock();
            flag = block instanceof ShulkerBoxBlock;
            label38:
            if (flag) {
               ShulkerBoxBlock shulkerBoxBlock = (ShulkerBoxBlock)block;
               ShulkerBoxBlock shulkerBoxBlock2 = shulkerBoxBlock;

               try {
                  color = new java.awt.Color(shulkerBoxBlock2.getColor().getEntityColor());
               } catch (Exception e) {
                  break label38;
               }

               WHITE = color;
            }
         }

         i += 4;
         byte b = 62;
         i2 -= b + GGBoyClient.fontManager.getFontHeight();
         RenderSystem.disableDepthTest();
         GL11.glClear(256);
         Render2DUtils.fillRect(context.getMatrices(), i, i2, i + 164, i2 + 60 + GGBoyClient.fontManager.getFontHeight(), new java.awt.Color(0, 0, 0, 200));
         Render2DUtils.drawVerticalLine(context.getMatrices(), i, i2, i + 164, i2 + 60 + GGBoyClient.fontManager.getFontHeight(), WHITE);
         GGBoyClient.fontManager.drawString(context, stack.getName().getString(), i + 3, i2 + 3, java.awt.Color.WHITE);
         int i3 = 0;
         int i4 = 0;
         Iterator iterator = containerComponent.stream().toList().iterator();
         Iterator iterator2 = iterator;
         flag = iterator.hasNext();
         if (flag) {
            ItemStack stack3 = (ItemStack)iterator.next();
            int i5 = i + 1 + 0;
            int i6 = i2 + GGBoyClient.fontManager.getFontHeight() + 5 + 0;
            context.drawItem(stack3, i5, i6);
            TextRenderer textRenderer = mc.textRenderer;
            context.drawStackOverlay(textRenderer, stack3, i5, i6);
            i4++;
            flag = iterator.hasNext();
            if (flag) {
               stack3 = (ItemStack)iterator.next();
               i5 = i + 1 + i4 * 18;
               i6 = i2 + GGBoyClient.fontManager.getFontHeight() + 5 + 0;
               context.drawItem(stack3, i5, i6);
               TextRenderer textRenderer2 = mc.textRenderer;
               context.drawStackOverlay(textRenderer2, stack3, i5, i6);
               i4++;

               while (true) {
                  flag = iterator2.hasNext();
                  if (!flag) {
                     break;
                  }

                  stack3 = (ItemStack)iterator2.next();
                  i5 = i + 1 + i4 * 18;
                  i6 = i2 + GGBoyClient.fontManager.getFontHeight() + 5 + i3 * 18;
                  context.drawItem(stack3, i5, i6);
                  textRenderer2 = mc.textRenderer;
                  context.drawStackOverlay(textRenderer2, stack3, i5, i6);
                  if (++i4 >= 9) {
                     i4 = 0;
                     i3++;
                  }
               }
            }
         }

         RenderSystem.enableDepthTest();
      } catch (Exception e2) {
      }
   }

   public boolean hasContainerItems(ItemStack stack) {
      ContainerComponent containerComponent = stack.get(DataComponentTypes.CONTAINER);
      return containerComponent != null && !containerComponent.stream().toList().isEmpty();
   }

   public ShulkerInfo() {
      super("ShulkerInfo", "Renders a preview of the contents of the shulker you are hovering.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("潜影盒信息");
   }
}
