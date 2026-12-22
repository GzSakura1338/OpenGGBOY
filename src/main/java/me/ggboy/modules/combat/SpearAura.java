package me.ggboy.modules.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ModelRenderEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.DamageSourceType;
import me.ggboy.utils.world.DamageUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
public class SpearAura extends Module {
   public BooleanSetting auto = new BooleanSetting("Auto", "自动", false);
   public BooleanSetting spearModel = new BooleanSetting("SpearModel", "长矛模型替换", false);
   private boolean swinging = false;
   public long lastSwingTime = -2147483648L;
   private final Map<Object, Identifier> ids = new HashMap<>();
   public Stopwatch stopwatch;

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isUsingItem() && InventoryUtils.isHighHashSword(mc.player.getMainHandStack()) && mc.player.itemUseTimeLeft == 71999) {
            GGBoyClient.soundManager.playSpearUse();
         }

         if (this.auto.getValue()) {
            if (mc.options.useKey.isPressed()
               && !mc.player.isUsingItem()
               && InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
               && this.stopwatch.hasPassed(200L)) {
               mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
               this.stopwatch.reset();
            }

            if (PlayerUtils.isUsingInventoryItem(mc.player)) {
               ItemStack activeItem = mc.player.getActiveItem();
               int i = getSwordDamageScore(activeItem);
               Hand activeHand = mc.player.getActiveHand();
               if (mc.player.getItemUseTime() > i) {
                  mc.interactionManager.stopUsingItem(mc.player);
                  ClientPlayerEntity player = mc.player;
                  mc.interactionManager.interactItem(player, activeHand);
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getPacket() instanceof EntityStatusS2CPacket arg && arg.getStatus() == 2) {
            ClientWorld world = mc.world;
            if (arg.getEntity(world) instanceof PlayerEntity player) {
               this.lastSwingTime = mc.world.getTime();
            }
         }
      }
   }

   public float getAttackCooldown(Entity entity, float f) {
      return this.lastSwingTime < 0L ? 0.0F : (float)(mc.world.getTime() - this.lastSwingTime) + f;
   }

   public static int getSwordDamageScore(ItemStack stack) {
      if (!InventoryUtils.isHighHashSword(stack)) {
         return 0;
      } else {
         Item item = stack.getItem();
         float f;
         if (item == Items.DIAMOND_SWORD) {
            f = 10.0F;
         } else if (item == Items.NETHERITE_SWORD) {
            f = 8.75F;
         } else if (item == Items.IRON_SWORD) {
            f = 11.25F;
         } else if (item != Items.STONE_SWORD && item != Items.GOLDEN_SWORD) {
            if (item != Items.WOODEN_SWORD) {
               return 0;
            }

            f = 15.0F;
         } else {
            f = 13.75F;
         }

         return (int)f * 20;
      }
   }

   @EventHandler
   public void onModelRender(ModelRenderEvent event) {
      if (this.spearModel.getValue()) {
         ItemStack stack = event.getStack();
         if (this.ids.containsKey(stack.getItem()) && InventoryUtils.isHighHashSword(stack)) {
            Identifier id = (Identifier)this.ids.get(stack.getItem());
            if (id != null) {
               event.setId(id);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.swinging = false;
   }

   public SpearAura() {
      super("SpearAura", "长矛光环", ModuleCategory.COMBAT);
      this.ids.put(Items.WOODEN_SWORD, Identifier.of("ggboy", "wooden_spear"));
      this.ids.put(Items.STONE_SWORD, Identifier.of("ggboy", "stone_spear"));
      this.ids.put(Items.IRON_SWORD, Identifier.of("ggboy", "iron_spear"));
      this.ids.put(Items.GOLDEN_SWORD, Identifier.of("ggboy", "golden_spear"));
      this.ids.put(Items.DIAMOND_SWORD, Identifier.of("ggboy", "diamond_spear"));
      this.ids.put(Items.NETHERITE_SWORD, Identifier.of("ggboy", "netherite_spear"));
      this.stopwatch = new Stopwatch();
      this.setDescription("长矛光环");
   }

   public boolean isSpearItem(ItemStack stack) {
      Item item = stack.getItem();
      Identifier id = (Identifier)this.ids.get(item);
      return id != null && InventoryUtils.isHighHashSword(stack);
   }

   @EventHandler
   public void onSpearPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof EntityDamageS2CPacket entityDamageS2CPacket) {
            if (entityDamageS2CPacket.sourceCauseId() == mc.player.getId()) {
               if (mc.world.getEntityById(entityDamageS2CPacket.entityId()) instanceof LivingEntity arg
                  && !(mc.world.getEntityById(entityDamageS2CPacket.entityId()) instanceof EndCrystalEntity)) {
                  Optional key = entityDamageS2CPacket.sourceType().getKey();
                  Object obj = null;
                  if (DamageUtils.matchesDamageType((RegistryKey)key.orElse(obj), DamageSourceType.spear.name())) {
                     GGBoyClient.soundManager.playRandomFlySound(mc.player.getBlockPos());
                  }
               }
            } else if (mc.world.getEntityById(entityDamageS2CPacket.entityId()) instanceof LivingEntity entity) {
               ;
            }
         }
      }
   }

   @EventHandler
   public void onSpearTickEnd(ClientTickEndEvent event) {
      if (this.swinging) {
         mc.options.useKey.setPressed(true);
         this.swinging = false;
      }
   }

   @Override
   public void onDisable() {
      this.swinging = false;
   }
}
