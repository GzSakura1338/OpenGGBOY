package me.ggboy.modules.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.EntityRemoveEvent;
import me.ggboy.events.impl.Render3DLateEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.gui.hud.NameTagLayoutMetrics;
import me.ggboy.mixins.accessors.ItemRenderStateAccessor;
import me.ggboy.mixins.accessors.ItemRenderStateLayerRenderStateAccessor;
import me.ggboy.mixins.accessors.ItemRendererAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.KillAura;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.misc.FakePlayer;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.item.ItemRenderState.Glint;
import net.minecraft.client.render.item.ItemRenderState.LayerRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.MatrixUtil;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
public class NameTags extends Module {
   public BooleanSetting gameMode = new BooleanSetting("GameMode", "Renders the player's gamemode.", false);
   public BooleanSetting ping = new BooleanSetting("Ping", "Renders the player's latency to the server.", true);
   public BooleanSetting entityID = new BooleanSetting("EntityID", "Renders the player's entity ID.", false);
   public BooleanSetting health = new BooleanSetting("Health", "Renders the player's health and absorption.", true);
   public BooleanSetting totemPops = new BooleanSetting("TotemPops", "Renders the amount of totems that the player has popped.", true);
   public BooleanSetting antiBot = new BooleanSetting("AntiBot", "Prevents bots from having nametags rendered for them.", false);
   public BooleanSetting sydneyCheck = new BooleanSetting("SydneyCheck", "Adds an indicator next to the name of other users..", true);
   public BooleanSetting items = new BooleanSetting("Items", "Renders the items that the player is wearing or holding.", true);
   public BooleanSetting enchantments = new BooleanSetting("Enchantments", "Renders the enchantments of the player's items.", false);
   public BooleanSetting durability = new BooleanSetting("Durability", "Renders the durability of the player's items.", true);
   public BooleanSetting itemName = new BooleanSetting("ItemName", "Renders the name of the item that the player is currently holding.", true);
   public BooleanSetting potionMsg = new BooleanSetting("PotionMsg", "渲染玩家药水信息.", true);
   public BooleanSetting booleanSetting = new BooleanSetting("1.21.5+", "渲染玩家药水信息,1.21.5或以上的版本.", new BooleanVisibility(this.potionMsg, true), false);
   public BooleanSetting showInfo = new BooleanSetting("ShowInfo", "聊天栏显示丢药水信息.", new BooleanVisibility(this.potionMsg, true), true);
   public BooleanSetting popUp = new BooleanSetting("PopUp", "判断玩家是否能被砍出坑", false);
   public NumberSetting scale = new NumberSetting("Scale", "The scaling that will be applied to the nametag rendering.", 30, 10, 100);
   public ModeSetting border = new ModeSetting("Border", "The border that will surround the text.", "Both", new String[]{"None", "Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor",
      "The color that will be used for the fill rendering.",
      new ModeVisibility(this.border, "Fill", "Both"),
      new ColorValue(new java.awt.Color(0, 0, 0, 100), false, false)
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor",
      "The color that will be used for the outline rendering.",
      new ModeVisibility(this.border, "Outline", "Both"),
      new ColorValue(new java.awt.Color(0, 0, 0, 100), false, false)
   );
   private final ItemRenderState itemRenderState = new ItemRenderState();
   private ConcurrentHashMap<Integer, NameTagLayoutMetrics> nameTagLayoutMetricses = new ConcurrentHashMap<>();
   private HashMap<Integer, Object> map = new HashMap<>();

   public static float getEntityScaleFactor(Entity entity2) {
      return Math.max(0.0F, Math.min(0.3F, (entity2.age - 2) / 20.0F));
   }

   private String formatEnchantment(Object obj, int i) {
      String s2 = ((Enchantment)obj).toString().replace("Enchantment", "");
      return s2.trim() + " " + (i > 1 ? i : "");
   }

   public double squaredDistanceBetweenBoxes(Box box, Box box2) {
      double d = Math.max(Math.max(box.minX - box2.maxX, box2.minX - box.maxX), 0.0);
      double d2 = Math.max(Math.max(box.minY - box2.maxY, box2.minY - box.maxY), 0.0);
      double d3 = Math.max(Math.max(box.minZ - box2.maxZ, box2.minZ - box.maxZ), 0.0);
      return MathHelper.squaredMagnitude(d, d2, d3);
   }

   @EventHandler
   public void onEntityRemove(EntityRemoveEvent event) {
      if (event.getEntity() instanceof PotionEntity arg && arg.getOwner() != null) {
         ItemStack stack = arg.getStack();
         LocalDateTime now = LocalDateTime.now();
         DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
         String s2 = now.format(dateTimeFormatter);
         PotionContentsComponent DEFAULT = PotionContentsComponent.DEFAULT;
         ComponentType POTION_CONTENTS = DataComponentTypes.POTION_CONTENTS;
         PotionContentsComponent potionContentsComponent = stack.getOrDefault(POTION_CONTENTS, DEFAULT);
         if (this.showInfo.getValue()) {
            if (potionContentsComponent.matches(Potions.TURTLE_MASTER)) {
               String s3 = "§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l1级神龟药水！";
               this.sendMessage(s3);
            }

            if (potionContentsComponent.matches(Potions.LONG_TURTLE_MASTER)) {
               this.sendMessage("§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l2级神龟药水！");
            }

            if (potionContentsComponent.matches(Potions.STRONG_TURTLE_MASTER)) {
               this.sendMessage("§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l3级神龟药水！");
            }

            if (potionContentsComponent.matches(Potions.STRENGTH)) {
               this.sendMessage("§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l1级力量药水！");
            }

            if (potionContentsComponent.matches(Potions.LONG_STRENGTH)) {
               this.sendMessage("§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l2级力量药水！");
            }

            if (potionContentsComponent.matches(Potions.STRONG_STRENGTH)) {
               String s4 = "§a§l" + arg.getOwner().getName().getString() + " " + s2 + "§r丢了§e§l3级力量药水！";
               this.sendMessage(s4);
            }
         }

         Box box = arg.getBoundingBox().expand(4.0, 2.0, 4.0);
         Box box2 = null;
         float f = 0.0F;
         if (this.booleanSetting.getValue()) {
            HitResult hitResult = ProjectileUtil.getCollision(arg, Entity::canHit);
            box2 = arg.getBoundingBox().offset(hitResult.getPos().subtract(arg.getPos()));
            f = getEntityScaleFactor(arg);
         }

         List list = mc.world.getNonSpectatingEntities(LivingEntity.class, box);
         if (!list.isEmpty()) {
            String s5 = "";

            for (LivingEntity entity2 : (Iterable<LivingEntity>) (list)) {
               if (entity2.isAffectedBySplashPotions()) {
                  double d;
                  if (this.booleanSetting.getValue()) {
                     Box box3 = entity2.getBoundingBox().expand(f);
                     d = this.squaredDistanceBetweenBoxes(box2, box3);
                  } else {
                     d = arg.squaredDistanceTo(entity2);
                  }

                  if (d < 16.0) {
                     double d2 = 1.0 - Math.sqrt(d) / 4.0;
                     if (potionContentsComponent.hasEffects()) {
                        for (StatusEffectInstance statusEffectInstance : potionContentsComponent.getEffects()) {
                           RegistryEntry effectType = statusEffectInstance.getEffectType();
                           int i = statusEffectInstance.mapDuration(arg2 -> (int)(d2 * arg2 + 0.5));
                           StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(
                              effectType, i, statusEffectInstance.getAmplifier(), statusEffectInstance.isAmbient(), statusEffectInstance.shouldShowParticles()
                           );
                           StatusEffect value = statusEffectInstance.getEffectType().value();
                           String string = value.getName().getString();
                           int i2 = statusEffectInstance2.getDuration() / 20;
                           int i3 = statusEffectInstance.getAmplifier() + 1;
                           s5 = s5 + entity2.getName().getString() + " " + string + (i3 + 1) + "  " + i2 + "秒";
                           if (value.equals(StatusEffects.STRENGTH.value())) {
                              if (!this.nameTagLayoutMetricses.containsKey(entity2.getId())) {
                                 if (i3 == 1) {
                                    this.nameTagLayoutMetricses.put(entity2.getId(), new NameTagLayoutMetrics(this, entity2.getId()).setMetricE(statusEffectInstance2.getDuration()));
                                 } else if (i3 == 2) {
                                    ConcurrentHashMap nameTagLayoutMetricses = this.nameTagLayoutMetricses;
                                    Integer integer = entity2.getId();
                                    NameTagLayoutMetrics nameTagLayoutMetrics = new NameTagLayoutMetrics(this, entity2.getId());
                                    int i4 = statusEffectInstance2.getDuration();
                                    nameTagLayoutMetricses.put(integer, nameTagLayoutMetrics.setMetricF(i4));
                                 } else if (i3 == 3) {
                                    this.nameTagLayoutMetricses.put(entity2.getId(), new NameTagLayoutMetrics(this, entity2.getId()).setMetricG(statusEffectInstance2.getDuration()));
                                 }
                              } else if (i3 == 1 && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).getMetricE() < statusEffectInstance2.getDuration()) {
                                 ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).setMetricE(statusEffectInstance2.getDuration());
                              } else if (i3 == 2 && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).getMetricF() < statusEffectInstance2.getDuration()) {
                                 ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).setMetricF(statusEffectInstance2.getDuration());
                              } else if (i3 == 3) {
                                 ConcurrentHashMap nameTagLayoutMetricses2 = this.nameTagLayoutMetricses;
                                 Integer integer2 = entity2.getId();
                                 if (((NameTagLayoutMetrics)nameTagLayoutMetricses2.get(integer2)).getMetricG() < statusEffectInstance2.getDuration()) {
                                    ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).setMetricG(statusEffectInstance2.getDuration());
                                 }
                              }
                           } else if (value.equals(StatusEffects.RESISTANCE.value())) {
                              if (!this.nameTagLayoutMetricses.containsKey(entity2.getId())) {
                                 if (potionContentsComponent.matches(Potions.TURTLE_MASTER)) {
                                    this.nameTagLayoutMetricses.put(entity2.getId(), new NameTagLayoutMetrics(this, entity2.getId()).setMetricB(statusEffectInstance2.getDuration()));
                                 } else if (potionContentsComponent.matches(Potions.LONG_TURTLE_MASTER)) {
                                    this.nameTagLayoutMetricses.put(entity2.getId(), new NameTagLayoutMetrics(this, entity2.getId()).setMetricC(statusEffectInstance2.getDuration()));
                                 } else if (potionContentsComponent.matches(Potions.STRONG_TURTLE_MASTER)) {
                                    this.nameTagLayoutMetricses.put(entity2.getId(), new NameTagLayoutMetrics(this, entity2.getId()).setMetricD(statusEffectInstance2.getDuration()));
                                 }
                              } else if (potionContentsComponent.matches(Potions.TURTLE_MASTER) && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).getMetricB() < statusEffectInstance2.getDuration()) {
                                 ConcurrentHashMap nameTagLayoutMetricses3 = this.nameTagLayoutMetricses;
                                 Integer integer3 = entity2.getId();
                                 ((NameTagLayoutMetrics)nameTagLayoutMetricses3.get(integer3)).setMetricB(statusEffectInstance2.getDuration());
                              } else if (potionContentsComponent.matches(Potions.LONG_TURTLE_MASTER)
                                 && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).getMetricC() < statusEffectInstance2.getDuration()) {
                                 ConcurrentHashMap nameTagLayoutMetricses4 = this.nameTagLayoutMetricses;
                                 Integer integer4 = entity2.getId();
                                 NameTagLayoutMetrics nameTagLayoutMetrics2 = (NameTagLayoutMetrics)nameTagLayoutMetricses4.get(integer4);
                                 int i5 = statusEffectInstance2.getDuration();
                                 nameTagLayoutMetrics2.setMetricC(i5);
                              } else if (potionContentsComponent.matches(Potions.STRONG_TURTLE_MASTER)
                                 && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).getMetricD() < statusEffectInstance2.getDuration()) {
                                 ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(entity2.getId())).setMetricD(statusEffectInstance2.getDuration());
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (event.getPlayer() != mc.player) {
         if (this.nameTagLayoutMetricses.containsKey(event.getPlayer().getId())) {
            this.nameTagLayoutMetricses.remove(event.getPlayer().getId());
         }
      }
   }

   @Override
   public void onEnable() {
      this.nameTagLayoutMetricses.clear();
   }

   private ItemStack getEquipmentByIndex(Object obj, int i) {
      return switch (i) {
         case 0 -> ((PlayerEntity)obj).getMainHandStack();
         case 1 -> (ItemStack)((PlayerEntity)obj).getInventory().armor.get(3);
         case 2 -> (ItemStack)((PlayerEntity)obj).getInventory().armor.get(2);
         case 3 -> {
            byte b = 1;
            yield ((PlayerEntity)obj).getInventory().armor.get(b);
         }
         case 4 -> (ItemStack)((PlayerEntity)obj).getInventory().armor.get(0);
         case 5 -> ((PlayerEntity)obj).getOffHandStack();
         default -> ItemStack.EMPTY;
      };
   }

   @EventHandler(priority = -15)
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         this.map.clear();
         this.map.putAll(this.nameTagLayoutMetricses);
         Set keySet = this.map.keySet();
         Iterator iterator = keySet.iterator();

         while (iterator.hasNext()) {
            Integer integer = (Integer)iterator.next();
            if (((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricB() <= 0
               && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricC() <= 0
               && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricD() <= 0
               && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricE() <= 0
               && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricF() <= 0
               && ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricG() <= 0) {
               this.nameTagLayoutMetricses.remove(integer);
            } else {
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricB(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricB() - 1);
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricC(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricC() - 1);
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricD(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricD() - 1);
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricE(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricE() - 1);
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricF(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricF() - 1);
               ((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).setMetricG(((NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(integer)).getMetricG() - 1);
            }
         }
      }
   }

   public void onRenderNoop() {
   }

   public NameTags() {
      super("NameTags", "Replaces the default Minecraft NameTag with a more visible and customizable one.", ModuleCategory.VISUALS);
      this.setDescription("命名标签");
   }

   @EventHandler
   public void onRender3DLate(Render3DLateEvent event) {
      MatrixStack matrices = event.getMatrices();
      Immediate entityVertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();

      for (PlayerEntity player2 : mc.world.getPlayers().stream().sorted(Comparator.comparing(arg -> -mc.player.distanceTo(arg))).toList()) {
         if (player2 != mc.player && (!this.antiBot.getValue() || !EntityInfoUtils.isRealPlayer(player2)) && RenderUtils.isInFrustum(player2.getBoundingBox())) {
            double d = MathHelper.lerp((double)event.getTickDelta(), player2.lastRenderX, player2.getX());
            double d2 = MathHelper.lerp((double)event.getTickDelta(), player2.lastRenderY, player2.getY()) + player2.getBoundingBox().getLengthY() + 0.1;
            double d3 = MathHelper.lerp((double)event.getTickDelta(), player2.lastRenderZ, player2.getZ());
            Vec3d vec = new Vec3d(
               d - mc.getEntityRenderDispatcher().camera.getPos().x,
               d2 - mc.getEntityRenderDispatcher().camera.getPos().y,
               d3 - mc.getEntityRenderDispatcher().camera.getPos().z
            );
            Vec3d pos = mc.getEntityRenderDispatcher().camera.getPos();
            float f = (float)pos.squaredDistanceTo(d, d2, d3);
            float f2 = (float)Math.sqrt(f);
            float f3 = 0.0018F + this.scale.getValue().intValue() / 10000.0F * f2;
            f3 = Math.max(0.01F, Math.min(f3, 0.8F));
            matrices.push();
            matrices.translate(vec.x, vec.y, vec.z);
            matrices.multiply(mc.getEntityRenderDispatcher().getRotation());
            matrices.scale(f3, -f3, f3);
            String s2 = ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
               ? PlayerUtils.encodePlayerName(player2)
               : player2.getName().getString();
            if (this.gameMode.getValue()) {
               s2 = s2 + " [" + EntityInfoUtils.getGameModeLabel(EntityInfoUtils.getGameMode(player2)) + "]";
            }

            if (this.ping.getValue()) {
               s2 = s2 + " " + EntityInfoUtils.getLatency(player2) + "ms";
            }

            if (this.entityID.getValue()) {
               s2 = s2 + " " + player2.getId();
            }

            if (this.health.getValue()) {
               s2 = s2
                  + " "
                  + ColorUtil.getTpsFormatting(player2.getHealth() + player2.getAbsorptionAmount())
                  + new DecimalFormat("0.0").format(player2.getHealth() + player2.getAbsorptionAmount())
                  + Formatting.RESET;
            }

            if (this.potionMsg.getValue() && this.nameTagLayoutMetricses.containsKey(player2.getId())) {
               NameTagLayoutMetrics nameTagLayoutMetrics = (NameTagLayoutMetrics)this.nameTagLayoutMetricses.get(player2.getId());
               if (nameTagLayoutMetrics.getMetricD() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "神龟III:" + nameTagLayoutMetrics.getMetricD() / 20;
               } else if (nameTagLayoutMetrics.getMetricC() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "神龟II:" + nameTagLayoutMetrics.getMetricC() / 20;
               } else if (nameTagLayoutMetrics.getMetricC() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "神龟I:" + nameTagLayoutMetrics.getMetricB() / 20;
               }

               if (nameTagLayoutMetrics.getMetricG() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "力量III:" + nameTagLayoutMetrics.getMetricG() / 20;
               } else if (nameTagLayoutMetrics.getMetricF() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "力量II:" + nameTagLayoutMetrics.getMetricF() / 20;
               } else if (nameTagLayoutMetrics.getMetricF() > 0) {
                  s2 = s2 + " " + ColorUtil.getWarningFormatting() + "力量I:" + nameTagLayoutMetrics.getMetricE() / 20;
               }
            }

            if (this.popUp.getValue() && player2.equals(KillAura.entity) && player2.getPose() == EntityPose.STANDING) {
               List list = PlayerUtils.getOccupiedPositions(player2);
               List list2 = PlayerUtils.getSurroundPositions(player2);
               Iterator iterator = list.iterator();

               BlockPos pos2;
               outerLoop:
               do {
                  if (!iterator.hasNext()) {
                     for (BlockPos pos3 : (Iterable<BlockPos>) (list2)) {
                        if (mc.world.getBlockState(pos3).getBlock().equals(Blocks.AIR)
                           || mc.world.getBlockState(pos3).getBlock().asItem() == Items.AIR
                           || mc.world.getBlockState(pos3).getBlock().asItem() == Items.COBWEB
                           || mc.world.getBlockState(pos3).isReplaceable()) {
                           break outerLoop;
                        }
                     }

                     s2 = s2 + " " + ColorUtil.getWarningFormatting() + "砍出";
                     break;
                  }

                  pos2 = (BlockPos)iterator.next();
               } while (
                  !mc.world.getBlockState(pos2).getBlock().equals(Blocks.AIR)
                     && mc.world.getBlockState(pos2).getBlock().asItem() != Items.AIR
                     && mc.world.getBlockState(pos2).getBlock().asItem() != Items.COBWEB
                     && !mc.world.getBlockState(pos2).isReplaceable()
               );
            }

            int i = (Integer)GGBoyClient.playerTracker.getMap().getOrDefault(player2.getUuid(), 0);
            if (this.totemPops.getValue() && i > 0) {
               s2 = s2 + " " + ColorUtil.getPingFormatting(i) + "-" + i;
            }

            int i2;
            label299: {
               i2 = GGBoyClient.fontManager.getStringWidth(s2);
               if (!Objects.equals("Fill".toUpperCase(), this.border.getValue().toUpperCase())) {
                  String value = this.border.getValue();
                  if (!Objects.equals("Both".toUpperCase(), value.toUpperCase())) {
                     break label299;
                  }
               }

               Render2DUtils.fillRect(matrices, -i2 / 2.0F - 1.0F, -GGBoyClient.fontManager.getFontHeight() - 1, i2 / 2.0F + 2.0F, 0.0F, this.fillColor.getColor());
            }

            label304: {
               String value2 = this.border.getValue();
               if (!Objects.equals("Outline".toUpperCase(), value2.toUpperCase())) {
                  value2 = this.border.getValue();
                  if (!Objects.equals("Both".toUpperCase(), value2.toUpperCase())) {
                     break label304;
                  }
               }

               Render2DUtils.drawVerticalLine(matrices, -i2 / 2.0F - 1.0F, -GGBoyClient.fontManager.getFontHeight() - 1, i2 / 2.0F + 2.0F, 0.0F, this.outlineColor.getColor());
            }

            GGBoyClient.fontManager
               .drawStringWorld(
                  matrices,
                  s2,
                  -i2 / 2,
                  -GGBoyClient.fontManager.getFontHeight(),
                  entityVertexConsumers,
                  ((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).isEnabled()
                        && ((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).getFakePlayer() == player2
                     ? new java.awt.Color(225, 0, 70)
                     : (
                        player2.isSneaking()
                           ? new java.awt.Color(255, 170, 0)
                           : (GGBoyClient.friendManager.getList().contains(player2.getName().getString()) ? GGBoyClient.friendManager.getFriendColor() : java.awt.Color.WHITE)
                     )
               );
            int i3 = 0;
            if (this.enchantments.getValue()) {
               int i4 = 0;

               do {
                  ItemStack stack = this.getEquipmentByIndex(player2, i4);
                  ItemEnchantmentsComponent itemEnchantmentsComponent = EnchantmentHelper.getEnchantments(stack);
                  if (!itemEnchantmentsComponent.getEnchantments().isEmpty()) {
                     int i5 = itemEnchantmentsComponent.getEnchantments().size() * GGBoyClient.fontManager.getFontHeight() / 2 - 18;
                     if (i5 > 0 && i5 + 1 > i3) {
                        i3 = i5 + 1;
                     }
                  }
               } while (++i4 < 6);
            }

            int i6 = 0;

            label425: {
               MatrixStack matrices2;
               String s3;
               float f4;
               float f5;
               float f6;
               while (true) {
                  if (i6 >= 6) {
                     if (!this.itemName.getValue() || player2.getMainHandStack().isEmpty()) {
                        break label425;
                     }

                     s3 = player2.getMainHandStack().getName().getString();
                     matrices.push();
                     matrices2 = matrices;
                     f4 = -GGBoyClient.fontManager.getStringWidth(s3) / 2.0F / 2.0F;
                     f5 = -GGBoyClient.fontManager.getFontHeight() - 1 - GGBoyClient.fontManager.getFontHeight() / 2.0F - 1.0F;
                     f6 = 0.0F;
                     break;
                  }

                  ItemStack stack2 = this.getEquipmentByIndex(player2, i6);
                  if (!stack2.isEmpty()) {
                     float f7;
                     outerLoop2:
                     while (true) {
                        int i7 = -54 + i6 * 18 + 1;
                        int i8 = -GGBoyClient.fontManager.getFontHeight() - 1 - (this.items.getValue() ? 18 + i3 : 1);
                        if (this.items.getValue()) {
                           ((ItemRendererAccessor)mc.getItemRenderer())
                              .getItemModelManager()
                              .update(this.itemRenderState, stack2, ModelTransformationMode.GUI, false, mc.world, mc.player, 0);
                           matrices.push();
                           matrices.translate((float)(i7 + 8), (float)(i8 + 8), 0.0F);
                           matrices.scale(16.0F, -16.0F, -0.001F);
                           RenderSystem.enableBlend();
                           RenderSystem.defaultBlendFunc();
                           GL11.glDepthFunc(519);

                           for (int i9 = 0; i9 < ((ItemRenderStateAccessor)this.itemRenderState).getLayerCount(); i9++) {
                              LayerRenderState layerRenderState = ((ItemRenderStateAccessor)this.itemRenderState).getLayers()[i9];
                              matrices.push();
                              ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getModel().getTransformation().getTransformation(ModelTransformationMode.GUI).apply(false, matrices);
                              matrices.translate(-0.5F, -0.5F, -0.5F);
                              if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getSpecialModelType() != null) {
                                 SpecialModelRenderer specialModelType = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getSpecialModelType();
                                 Object data = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getData();
                                 ModelTransformationMode GUI = ModelTransformationMode.GUI;
                                 int i10 = OverlayTexture.DEFAULT_UV;
                                 boolean flag = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getGlint() != Glint.NONE;
                                 int i11 = i10;
                                 int i12 = 15728880;
                                 ModelTransformationMode modelTransformationMode = GUI;
                                 Object obj = data;
                                 specialModelType.render(obj, modelTransformationMode, matrices, entityVertexConsumers, i12, i11, flag);
                              } else if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getModel() != null) {
                                 RenderLayer renderLayer = RenderLayer.getGuiTextured(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
                                 VertexConsumer vertexConsumer;
                                 if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getGlint() == Glint.SPECIAL) {
                                    Entry copy = matrices.peek().copy();
                                    MatrixUtil.scale(copy.getPositionMatrix(), 0.5F);
                                    vertexConsumer = ItemRendererAccessor.invokeGetDynamicDisplayGlintConsumer(entityVertexConsumers, renderLayer, copy);
                                 } else {
                                    vertexConsumer = ItemRenderer.getItemGlintConsumer(entityVertexConsumers, renderLayer, true, ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getGlint() != Glint.NONE);
                                 }

                                 ItemRendererAccessor.inovkeRenderBakedItemModel(
                                    ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getModel(), ((ItemRenderStateLayerRenderStateAccessor)layerRenderState).getTints(), 15728880, OverlayTexture.DEFAULT_UV, matrices, vertexConsumer
                                 );
                              }

                              matrices.pop();
                           }

                           entityVertexConsumers.draw();
                           GL11.glDepthFunc(515);
                           RenderSystem.disableBlend();
                           matrices.pop();
                           if (stack2.getItem().equals(Items.ENCHANTED_GOLDEN_APPLE)) {
                              matrices.push();
                              matrices.translate((float)i7, (float)i8, 0.0F);
                              matrices.scale(0.5F, 0.5F, 1.0F);
                              GGBoyClient.fontManager.drawStringWorld(matrices, "God", 0, 0, entityVertexConsumers, new java.awt.Color(255, 125, 255));
                              matrices.pop();
                           }

                           if (stack2.getCount() != 1) {
                              String s4 = stack2.getCount() + "";
                              matrices.push();
                              matrices.translate((float)(i7 + 17 - GGBoyClient.fontManager.getStringWidth(s4)), (float)(i8 + 9), 0.0F);
                              GGBoyClient.fontManager.drawStringWorld(matrices, s4, 0, 0, entityVertexConsumers, java.awt.Color.WHITE);
                              matrices.pop();
                           }
                        }

                        if (this.durability.getValue() && stack2.isDamageable()) {
                           outerLoop3:
                           while (true) {
                              float f8 = (float)(stack2.getMaxDamage() - stack2.getDamage()) / stack2.getMaxDamage();
                              matrices.push();
                              matrices.translate((float)i7, i8 - GGBoyClient.fontManager.getFontHeight() / 2.0F - 1.0F, 0.0F);
                              matrices.scale(0.5F, 0.5F, 1.0F);
                              GGBoyClient.fontManager
                                 .drawStringWorld(
                                    matrices,
                                    Math.round((stack2.getMaxDamage() - stack2.getDamage()) * 100.0F / stack2.getMaxDamage()) + "%",
                                    0,
                                    0,
                                    entityVertexConsumers,
                                    Math.round((stack2.getMaxDamage() - stack2.getDamage()) * 100.0F / stack2.getMaxDamage()) <= 20
                                       ? java.awt.Color.RED
                                       : java.awt.Color.YELLOW
                                 );
                              matrices.pop();

                              outerLoop4:
                              while (true) {
                                 if (this.items.getValue() && this.enchantments.getValue() && stack2.hasEnchantments()) {
                                    ItemEnchantmentsComponent itemEnchantmentsComponent2 = EnchantmentHelper.getEnchantments(stack2);
                                    Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();

                                    for (RegistryEntry registryEntry : itemEnchantmentsComponent2.getEnchantments()) {
                                       object2IntOpenHashMap.put(registryEntry, itemEnchantmentsComponent2.getLevel(registryEntry));
                                    }

                                    int i13 = 0;

                                    for (ObjectIterator iterator2 = Object2IntMaps.fastIterable(object2IntOpenHashMap).iterator();
                                       iterator2.hasNext();
                                       i13 += GGBoyClient.fontManager.getFontHeight() / 2
                                    ) {
                                       it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)iterator2.next();
                                       String s5 = this.formatEnchantment((Enchantment)((RegistryEntry)entry.getKey()).value(), entry.getIntValue());
                                       matrices.push();
                                       matrices.translate((float)i7, (float)(i8 + i13), 0.0F);
                                       matrices.scale(0.5F, 0.5F, 1.0F);
                                       GGBoyClient.fontManager.drawStringWorld(matrices, s5, 0, 0, entityVertexConsumers, java.awt.Color.WHITE);
                                       matrices.pop();
                                    }
                                 }

                                 while (++i6 < 6) {
                                    stack2 = this.getEquipmentByIndex(player2, i6);
                                    if (!stack2.isEmpty()) {
                                       i7 = -54 + i6 * 18 + 1;
                                       i8 = -GGBoyClient.fontManager.getFontHeight() - 1 - (this.items.getValue() ? 18 + i3 : 1);
                                       if (this.items.getValue()) {
                                          ((ItemRendererAccessor)mc.getItemRenderer())
                                             .getItemModelManager()
                                             .update(this.itemRenderState, stack2, ModelTransformationMode.GUI, false, mc.world, mc.player, 0);
                                          matrices.push();
                                          matrices.translate((float)(i7 + 8), (float)(i8 + 8), 0.0F);
                                          matrices.scale(16.0F, -16.0F, -0.001F);
                                          RenderSystem.enableBlend();
                                          RenderSystem.defaultBlendFunc();
                                          GL11.glDepthFunc(519);

                                          for (int j = 0; j < ((ItemRenderStateAccessor)this.itemRenderState).getLayerCount(); j++) {
                                             LayerRenderState layerRenderState2 = ((ItemRenderStateAccessor)this.itemRenderState).getLayers()[j];
                                             matrices.push();
                                             ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getModel().getTransformation().getTransformation(ModelTransformationMode.GUI).apply(false, matrices);
                                             matrices.translate(-0.5F, -0.5F, -0.5F);
                                             if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getSpecialModelType() != null) {
                                                SpecialModelRenderer specialModelType2 = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getSpecialModelType();
                                                Object data2 = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getData();
                                                ModelTransformationMode GUI2 = ModelTransformationMode.GUI;
                                                int i14 = OverlayTexture.DEFAULT_UV;
                                                boolean flag2 = ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getGlint() != Glint.NONE;
                                                int i15 = i14;
                                                int i16 = 15728880;
                                                ModelTransformationMode modelTransformationMode2 = GUI2;
                                                Object obj2 = data2;
                                                specialModelType2.render(obj2, modelTransformationMode2, matrices, entityVertexConsumers, i16, i15, flag2);
                                             } else if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getModel() != null) {
                                                RenderLayer renderLayer2 = RenderLayer.getGuiTextured(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
                                                VertexConsumer vertexConsumer2;
                                                if (((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getGlint() == Glint.SPECIAL) {
                                                   Entry copy2 = matrices.peek().copy();
                                                   MatrixUtil.scale(copy2.getPositionMatrix(), 0.5F);
                                                   vertexConsumer2 = ItemRendererAccessor.invokeGetDynamicDisplayGlintConsumer(entityVertexConsumers, renderLayer2, copy2);
                                                } else {
                                                   vertexConsumer2 = ItemRenderer.getItemGlintConsumer(entityVertexConsumers, renderLayer2, true, ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getGlint() != Glint.NONE);
                                                }

                                                ItemRendererAccessor.inovkeRenderBakedItemModel(
                                                   ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getModel(), ((ItemRenderStateLayerRenderStateAccessor)layerRenderState2).getTints(), 15728880, OverlayTexture.DEFAULT_UV, matrices, vertexConsumer2
                                                );
                                             }

                                             matrices.pop();
                                          }

                                          entityVertexConsumers.draw();
                                          GL11.glDepthFunc(515);
                                          RenderSystem.disableBlend();
                                          matrices.pop();
                                          if (stack2.getItem().equals(Items.ENCHANTED_GOLDEN_APPLE)) {
                                             matrices.push();
                                             matrices.translate((float)i7, (float)i8, 0.0F);
                                             matrices.scale(0.5F, 0.5F, 1.0F);
                                             GGBoyClient.fontManager.drawStringWorld(matrices, "God", 0, 0, entityVertexConsumers, new java.awt.Color(255, 125, 255));
                                             matrices.pop();
                                          }

                                          if (stack2.getCount() != 1) {
                                             String s6 = stack2.getCount() + "";
                                             matrices.push();
                                             matrices.translate((float)(i7 + 17 - GGBoyClient.fontManager.getStringWidth(s6)), (float)(i8 + 9), 0.0F);
                                             GGBoyClient.fontManager.drawStringWorld(matrices, s6, 0, 0, entityVertexConsumers, java.awt.Color.WHITE);
                                             matrices.pop();
                                          }
                                       }

                                       if (this.durability.getValue() && stack2.isDamageable()) {
                                          continue outerLoop3;
                                       }
                                       continue outerLoop4;
                                    }
                                 }

                                 if (!this.itemName.getValue() || player2.getMainHandStack().isEmpty()) {
                                    break label425;
                                 }

                                 s3 = player2.getMainHandStack().getName().getString();
                                 matrices.push();
                                 matrices2 = matrices;
                                 f4 = -GGBoyClient.fontManager.getStringWidth(s3) / 2.0F / 2.0F;
                                 f5 = -GGBoyClient.fontManager.getFontHeight() - 1 - GGBoyClient.fontManager.getFontHeight() / 2.0F - 1.0F;
                                 f6 = this.items.getValue() ? 18 + i3 : 1;
                                 if (this.durability.getValue()) {
                                    f7 = GGBoyClient.fontManager.getFontHeight() / 2.0F + 1.0F;
                                    break outerLoop2;
                                 }
                                 break outerLoop3;
                              }
                           }
                        } else {
                           if (this.items.getValue() && this.enchantments.getValue() && stack2.hasEnchantments()) {
                              ItemEnchantmentsComponent itemEnchantmentsComponent3 = EnchantmentHelper.getEnchantments(stack2);
                              Object2IntOpenHashMap object2IntOpenHashMap2 = new Object2IntOpenHashMap();

                              for (RegistryEntry registryEntry2 : itemEnchantmentsComponent3.getEnchantments()) {
                                 object2IntOpenHashMap2.put(registryEntry2, itemEnchantmentsComponent3.getLevel(registryEntry2));
                              }

                              int i17 = 0;

                              for (ObjectIterator iterator3 = Object2IntMaps.fastIterable(object2IntOpenHashMap2).iterator();
                                 iterator3.hasNext();
                                 i17 += GGBoyClient.fontManager.getFontHeight() / 2
                              ) {
                                 it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry2 = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)iterator3.next();
                                 String s7 = this.formatEnchantment((Enchantment)((RegistryEntry)entry2.getKey()).value(), entry2.getIntValue());
                                 matrices.push();
                                 matrices.translate((float)i7, (float)(i8 + i17), 0.0F);
                                 matrices.scale(0.5F, 0.5F, 1.0F);
                                 GGBoyClient.fontManager.drawStringWorld(matrices, s7, 0, 0, entityVertexConsumers, java.awt.Color.WHITE);
                                 matrices.pop();
                              }
                           }

                           while (++i6 < 6) {
                              stack2 = this.getEquipmentByIndex(player2, i6);
                              if (!stack2.isEmpty()) {
                                 continue outerLoop2;
                              }
                           }

                           if (!this.itemName.getValue() || player2.getMainHandStack().isEmpty()) {
                              break label425;
                           }

                           s3 = player2.getMainHandStack().getName().getString();
                           matrices.push();
                           matrices2 = matrices;
                           f4 = -GGBoyClient.fontManager.getStringWidth(s3) / 2.0F / 2.0F;
                           f5 = -GGBoyClient.fontManager.getFontHeight() - 1 - GGBoyClient.fontManager.getFontHeight() / 2.0F - 1.0F;
                           f6 = this.items.getValue() ? 18 + i3 : 1;
                           if (this.durability.getValue()) {
                           }
                        }

                        f7 = 0.0F;
                        break;
                     }

                     f6 += f7;
                     break;
                  }

                  i6++;
               }

               matrices2.translate(f4, f5 - f6, 0.0F);
               float f9 = 1.0F;
               float f10 = 0.5F;
               float f11 = 0.5F;
               matrices.scale(f11, f10, f9);
               GGBoyClient.fontManager.drawStringWorld(matrices, s3, 0, 0, entityVertexConsumers, java.awt.Color.WHITE);
               matrices.pop();
            }

            matrices.pop();
         }
      }
   }
}
