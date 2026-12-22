package me.ggboy.utils.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.movement.HitboxDesync;
import me.ggboy.utils.player.MovementPrediction;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class HoleUtils implements MinecraftAccess {
   private static final Vec3i[] vectors = new Vec3i[]{new Vec3i(0, -1, 0), new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)};
   private static final Vec3i[] upperHeadOffsets = new Vec3i[]{
      new Vec3i(1, 1, 0), new Vec3i(0, 1, 1), new Vec3i(-1, 1, 0), new Vec3i(0, 1, -1), new Vec3i(1, 2, 0), new Vec3i(0, 2, 0)
   };
   private static final Vec3i[] singleHoleOffsets = new Vec3i[]{new Vec3i(-1, 0, 0), new Vec3i(1, 0, 0), new Vec3i(0, 0, -1), new Vec3i(0, 0, 1), new Vec3i(0, -1, 0)};
   private static final Vec3i[] doubleHoleXOffsets = new Vec3i[]{
      new Vec3i(-1, 0, 0),
      new Vec3i(0, 0, -1),
      new Vec3i(0, 0, 1),
      new Vec3i(0, -1, 0),
      new Vec3i(2, 0, 0),
      new Vec3i(1, 0, -1),
      new Vec3i(1, 0, 1),
      new Vec3i(1, -1, 0)
   };
   private static final Vec3i[] doubleHoleZOffsets = new Vec3i[]{
      new Vec3i(0, 0, -1),
      new Vec3i(-1, 0, 0),
      new Vec3i(1, 0, 0),
      new Vec3i(0, -1, 0),
      new Vec3i(0, 0, 2),
      new Vec3i(-1, 0, 1),
      new Vec3i(1, 0, 1),
      new Vec3i(0, -1, 1)
   };
   private static final Vec3i[] quadHoleOffsets = new Vec3i[]{
      new Vec3i(-1, 0, 0),
      new Vec3i(0, 0, -1),
      new Vec3i(0, -1, 0),
      new Vec3i(2, 0, 0),
      new Vec3i(1, 0, -1),
      new Vec3i(1, -1, 0),
      new Vec3i(-1, 0, 1),
      new Vec3i(0, 0, 2),
      new Vec3i(0, -1, 1),
      new Vec3i(2, 0, 1),
      new Vec3i(1, 0, 2),
      new Vec3i(1, -1, 1)
   };

   public static List findCandidateHolePositions(Entity entity) {
      ArrayList list = new ArrayList();
      BlockPos pos = MovementPrediction.getFeetBlockPos(entity);

      for (Vec3i vec : vectors) {
         if (vec.getY() < pos.getY()) {
            BlockPos pos2 = pos.add(vec);
            List list2 = mc.world.getOtherEntities(null, new Box(pos2)).stream().filter(arg -> arg == entity).toList();
            if (!list2.isEmpty()) {
               Box boundingBox = ((Entity)list2.getFirst()).getBoundingBox();

               for (int i = (int)Math.floor(boundingBox.minX); i < Math.ceil(boundingBox.maxX); i++) {
                  for (int j = (int)Math.floor(boundingBox.minZ); j < Math.ceil(boundingBox.maxZ); j++) {
                     BlockPos pos3 = new BlockPos(i, pos.getY(), j);
                     if (!list.contains(pos3)) {
                        list.add(pos3);
                     }
                  }
               }
            }
         }
      }

      if (list.isEmpty()) {
         list.add(pos);
      }

      return list;
   }

   public static Hole checkQuadHole(BlockPos pos, double d) {
      if (mc.world.getBlockState(pos).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0))).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1))).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 1))).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.up().up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0)).up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0)).up().up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up().up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 1)).up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 1)).up().up()).getBlock().equals(Blocks.AIR)) {
         Vec3i[] vectors2 = quadHoleOffsets;
         int i = vectors2.length;
         int i2 = 0;
         label341:
         if (i2 < i) {
            Vec3i vec = vectors2[i2];
            if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
               return null;
            }

            HoleMaterial holeMaterial;
            outerLoop:
            while (true) {
               label336: {
                  label349: {
                     if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                        if (null == HoleMaterial.OBSIDIAN) {
                           break label349;
                        }

                        if (null != HoleMaterial.MIXED) {
                           holeMaterial = HoleMaterial.BEDROCK;
                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (holeMaterial == HoleMaterial.BEDROCK) {
                                 holeMaterial = HoleMaterial.MIXED;
                              } else if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.OBSIDIAN;
                              }
                           }

                           while (true) {
                              if (++i2 >= i) {
                                 break outerLoop;
                              }

                              vec = vectors2[i2];
                              if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                 return null;
                              }

                              if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                 if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                    break label349;
                                 }

                                 if (holeMaterial != HoleMaterial.MIXED) {
                                    holeMaterial = HoleMaterial.BEDROCK;
                                 }
                              }

                              if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                 || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                 || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                 if (holeMaterial == HoleMaterial.BEDROCK) {
                                    holeMaterial = HoleMaterial.MIXED;
                                 } else if (holeMaterial != HoleMaterial.MIXED) {
                                    holeMaterial = HoleMaterial.OBSIDIAN;
                                 }
                              }
                           }
                        }
                     }

                     if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                        && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                        && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                        break label336;
                     }

                     if (null == HoleMaterial.BEDROCK) {
                        holeMaterial = HoleMaterial.MIXED;

                        while (true) {
                           if (++i2 >= i) {
                              break outerLoop;
                           }

                           vec = vectors2[i2];
                           if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              return null;
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                              if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                 break;
                              }

                              if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.BEDROCK;
                              }
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (holeMaterial == HoleMaterial.BEDROCK) {
                                 holeMaterial = HoleMaterial.MIXED;
                              } else if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.OBSIDIAN;
                              }
                           }
                        }
                     } else {
                        if (null == HoleMaterial.MIXED) {
                           break label336;
                        }

                        holeMaterial = HoleMaterial.OBSIDIAN;

                        while (true) {
                           if (++i2 >= i) {
                              break outerLoop;
                           }

                           vec = vectors2[i2];
                           if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              return null;
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                              if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                 break;
                              }

                              if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.BEDROCK;
                              }
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (holeMaterial == HoleMaterial.BEDROCK) {
                                 holeMaterial = HoleMaterial.MIXED;
                              } else if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.OBSIDIAN;
                              }
                           }
                        }
                     }
                  }

                  while (true) {
                     holeMaterial = HoleMaterial.MIXED;

                     while (true) {
                        if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                           || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                           || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                           if (holeMaterial == HoleMaterial.BEDROCK) {
                              holeMaterial = HoleMaterial.MIXED;
                           } else if (holeMaterial != HoleMaterial.MIXED) {
                              holeMaterial = HoleMaterial.OBSIDIAN;
                           }
                        }

                        if (++i2 >= i) {
                           break outerLoop;
                        }

                        vec = vectors2[i2];
                        if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                           return null;
                        }

                        if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                           if (holeMaterial == HoleMaterial.OBSIDIAN) {
                              break;
                           }

                           if (holeMaterial != HoleMaterial.MIXED) {
                              holeMaterial = HoleMaterial.BEDROCK;
                           }
                        }
                     }
                  }
               }

               if (++i2 >= i) {
                  break label341;
               }

               vec = vectors2[i2];
               if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                  return null;
               }
            }

            if (holeMaterial != null) {
               return new Hole(new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 2), HoleType.QUAD, holeMaterial);
            }
         }

         HoleMaterial OBSIDIAN = HoleMaterial.OBSIDIAN;
         return new Hole(new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 2), HoleType.QUAD, OBSIDIAN);
      } else {
         return null;
      }
   }

   public static Hole checkSingleHole(BlockPos pos, boolean flag) {
      if (!mc.world.getBlockState(pos).getBlock().equals(Blocks.AIR) && !mc.world.getBlockState(pos).getBlock().equals(Blocks.COBWEB)) {
         return null;
      } else if (!mc.world.getBlockState(pos.up()).getBlock().equals(Blocks.AIR)
         && !mc.world.getBlockState(pos.up()).getBlock().equals(Blocks.COBWEB)) {
         return null;
      } else if (!mc.world.getBlockState(pos.up().up()).getBlock().equals(Blocks.AIR)
         && !mc.world.getBlockState(pos.up().up()).getBlock().equals(Blocks.COBWEB)) {
         return null;
      } else if (!mc.world.getBlockState(pos.down()).isSolidBlock(mc.world, pos.down())) {
         return null;
      } else {
         if (flag) {
            if (!mc.world.getBlockState(pos.up().up().up()).getBlock().equals(Blocks.AIR)) {
               return null;
            }

            if (!mc.world.getBlockState(pos.up().up().up().up()).getBlock().equals(Blocks.AIR)) {
               return null;
            }
         }

         for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN && direction != Direction.UP) {
               BlockPos pos2 = pos.offset(direction);
               if (mc.world.getBlockState(pos2).getBlock().equals(Blocks.BEDROCK)
                  && mc.world.getBlockState(pos2.up()).getBlock().equals(Blocks.BEDROCK)
                  && mc.world.getBlockState(pos2.down()).getBlock().equals(Blocks.BEDROCK)) {
                  return new Hole(
                     new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1), HoleType.SINGLE, HoleMaterial.BEDROCK
                  );
               }
            }
         }

         return null;
      }
   }

   public static HashSet getFootBlockPositions(PlayerEntity player, boolean flag, boolean flag2, boolean flag3) {
      HashSet set = new HashSet();
      HashSet set2 = new HashSet();
      HitboxDesync hitboxDesync = (HitboxDesync)GGBoyClient.moduleManager.getModule(HitboxDesync.class);
      BlockPos pos = MovementPrediction.getFeetBlockPos(player);
      set2.add(pos);
      if (flag) {
         for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isVertical()) {
               BlockPos pos2 = pos.offset(direction);
               List list = WorldUtils.getPlayersInBlock(pos2);
               if (!list.isEmpty()) {
                  for (PlayerEntity player2 : (Iterable<PlayerEntity>) (list)) {
                     if ((player2 != mc.player || !hitboxDesync.isEnabled() || hitboxDesync.close.getValue()) && (!flag3 || player2 == player)) {
                        Box boundingBox = player2.getBoundingBox();

                        for (int i = (int)Math.floor(boundingBox.minX); i < Math.ceil(boundingBox.maxX); i++) {
                           for (int j = (int)Math.floor(boundingBox.minZ); j < Math.ceil(boundingBox.maxZ); j++) {
                              set2.add(new BlockPos(i, pos.getY(), j));
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      for (BlockPos pos3 : (Iterable<BlockPos>) (set2)) {
         if (flag2) {
            set.add(pos3.down());
         }

         for (Direction direction2 : Direction.values()) {
            if (direction2.getAxis().isHorizontal()) {
               BlockPos pos4 = pos3.offset(direction2);
               if (!set2.contains(pos4)) {
                  set.add(pos4);
               }
            }
         }
      }

      if (player == mc.player && hitboxDesync.isEnabled() && hitboxDesync.close.getValue()) {
         ArrayList list2 = new ArrayList();
         Vec3d toCenterPos = mc.player.getBlockPos().toCenterPos();
         if (toCenterPos.x - mc.player.getX() > 0.0) {
            if (toCenterPos.z - mc.player.getZ() > 0.0) {
               list2.add(new BlockPos(mc.player.getBlockPos().add(-1, 0, 0)));
               list2.add(new BlockPos(mc.player.getBlockPos().add(0, 0, -1)));
            } else {
               list2.add(new BlockPos(mc.player.getBlockPos().add(-1, 0, 0)));
               list2.add(new BlockPos(mc.player.getBlockPos().add(0, 0, 1)));
            }
         } else {
            boolean flag4 = false;
            if (toCenterPos.z - mc.player.getZ() > 0.0) {
               list2.add(new BlockPos(mc.player.getBlockPos().add(1, 0, 0)));
               list2.add(new BlockPos(mc.player.getBlockPos().add(0, 0, -1)));
            } else {
               list2.add(new BlockPos(mc.player.getBlockPos().add(1, 0, 0)));
               list2.add(new BlockPos(mc.player.getBlockPos().add(0, 0, 1)));
            }
         }

         set.removeIf(list2::contains);
      }

      return set;
   }

   public static Hole checkSafeHole(BlockPos pos, double d) {
      return checkHole(pos, d, true);
   }

   public static Hole checkDoubleHole(BlockPos pos, double d) {
      if (mc.world.getBlockState(pos).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.up()).getBlock().equals(Blocks.AIR)
         && mc.world.getBlockState(pos.up().up()).getBlock().equals(Blocks.AIR)) {
         Box box;
         label1169: {
            label1168: {
               label1175: {
                  HoleMaterial holeMaterial;
                  label1230: {
                     label1164: {
                        Vec3i[] vectors2;
                        int i;
                        int i2;
                        label1163: {
                           Vec3i vec;
                           label1228: {
                              if (mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0))).getBlock().equals(Blocks.AIR)
                                 && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0)).up()).getBlock().equals(Blocks.AIR)
                                 && mc.world.getBlockState(pos.add(new Vec3i(1, 0, 0)).up().up()).getBlock().equals(Blocks.AIR)) {
                                 if (!mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1))).getBlock().equals(Blocks.AIR)
                                    || !mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up()).getBlock().equals(Blocks.AIR)
                                    || !mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up().up()).getBlock().equals(Blocks.AIR)) {
                                    vectors2 = doubleHoleXOffsets;
                                    i = vectors2.length;
                                    i2 = 0;

                                    outerLoop2:
                                    while (true) {
                                       if (i2 >= i) {
                                          box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 1);
                                          break label1168;
                                       }

                                       vec = vectors2[i2];
                                       if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                          && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                          && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                          && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                          return null;
                                       }

                                       label876: {
                                          label1201: {
                                             if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                if (null == HoleMaterial.OBSIDIAN) {
                                                   break label1201;
                                                }

                                                if (null != HoleMaterial.MIXED) {
                                                   holeMaterial = HoleMaterial.BEDROCK;
                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      if (holeMaterial == HoleMaterial.BEDROCK) {
                                                         holeMaterial = HoleMaterial.MIXED;
                                                      } else if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.OBSIDIAN;
                                                      }
                                                   }

                                                   while (true) {
                                                      if (++i2 >= i) {
                                                         break outerLoop2;
                                                      }

                                                      vec = vectors2[i2];
                                                      if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         return null;
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                         if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                            break label1201;
                                                         }

                                                         if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.BEDROCK;
                                                         }
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         if (holeMaterial == HoleMaterial.BEDROCK) {
                                                            holeMaterial = HoleMaterial.MIXED;
                                                         } else if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.OBSIDIAN;
                                                         }
                                                      }
                                                   }
                                                }
                                             }

                                             if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                break label876;
                                             }

                                             if (null == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;

                                                while (true) {
                                                   if (++i2 >= i) {
                                                      break outerLoop2;
                                                   }

                                                   vec = vectors2[i2];
                                                   if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      return null;
                                                   }

                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                      if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                         break;
                                                      }

                                                      if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.BEDROCK;
                                                      }
                                                   }

                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      if (holeMaterial == HoleMaterial.BEDROCK) {
                                                         holeMaterial = HoleMaterial.MIXED;
                                                      } else if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.OBSIDIAN;
                                                      }
                                                   }
                                                }
                                             } else {
                                                if (null == HoleMaterial.MIXED) {
                                                   break label876;
                                                }

                                                holeMaterial = HoleMaterial.OBSIDIAN;

                                                while (true) {
                                                   if (++i2 >= i) {
                                                      break outerLoop2;
                                                   }

                                                   vec = vectors2[i2];
                                                   if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      return null;
                                                   }

                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                      if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                         break;
                                                      }

                                                      if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.BEDROCK;
                                                      }
                                                   }

                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      if (holeMaterial == HoleMaterial.BEDROCK) {
                                                         holeMaterial = HoleMaterial.MIXED;
                                                      } else if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.OBSIDIAN;
                                                      }
                                                   }
                                                }
                                             }
                                          }

                                          while (true) {
                                             holeMaterial = HoleMaterial.MIXED;

                                             while (true) {
                                                if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                   if (holeMaterial == HoleMaterial.BEDROCK) {
                                                      holeMaterial = HoleMaterial.MIXED;
                                                   } else if (holeMaterial != HoleMaterial.MIXED) {
                                                      holeMaterial = HoleMaterial.OBSIDIAN;
                                                   }
                                                }

                                                if (++i2 >= i) {
                                                   break outerLoop2;
                                                }

                                                vec = vectors2[i2];
                                                if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                   && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                   && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                   && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                   return null;
                                                }

                                                if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                   if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                      break;
                                                   }

                                                   if (holeMaterial != HoleMaterial.MIXED) {
                                                      holeMaterial = HoleMaterial.BEDROCK;
                                                   }
                                                }
                                             }
                                          }
                                       }

                                       i2++;
                                    }

                                    box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 1);
                                    break label1230;
                                 }

                                 vectors2 = doubleHoleXOffsets;
                                 i = vectors2.length;
                                 i2 = 0;

                                 while (true) {
                                    if (i2 >= i) {
                                       box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 1);
                                       if (box != null) {
                                          break label1168;
                                       }

                                       vectors2 = doubleHoleZOffsets;
                                       i = vectors2.length;
                                       i2 = 0;

                                       while (true) {
                                          if (i2 >= i) {
                                             break label1175;
                                          }

                                          vec = vectors2[i2];
                                          if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             break label1168;
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                             if (null == HoleMaterial.OBSIDIAN) {
                                                holeMaterial = HoleMaterial.MIXED;
                                                if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                   if (holeMaterial == HoleMaterial.BEDROCK) {
                                                      holeMaterial = HoleMaterial.MIXED;
                                                   } else if (holeMaterial != HoleMaterial.MIXED) {
                                                      holeMaterial = HoleMaterial.OBSIDIAN;
                                                   }
                                                }

                                                i2++;
                                                break label1163;
                                             }

                                             if (null != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.BEDROCK;
                                                if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                   || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                   if (holeMaterial == HoleMaterial.BEDROCK) {
                                                      holeMaterial = HoleMaterial.MIXED;
                                                   } else if (holeMaterial != HoleMaterial.MIXED) {
                                                      holeMaterial = HoleMaterial.OBSIDIAN;
                                                   }
                                                }

                                                i2++;
                                                break label1163;
                                             }
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             if (null == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;
                                                i2++;
                                                break label1163;
                                             }

                                             if (null != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.OBSIDIAN;
                                                i2++;
                                                break label1163;
                                             }
                                          }

                                          i2++;
                                       }
                                    }

                                    vec = vectors2[i2];
                                    if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                       && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                       && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                       && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                       break;
                                    }

                                    label1184: {
                                       label1218: {
                                          label1144: {
                                             label1186: {
                                                if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                   if (null == HoleMaterial.OBSIDIAN) {
                                                      break label1186;
                                                   }

                                                   if (null != HoleMaterial.MIXED) {
                                                      holeMaterial = HoleMaterial.BEDROCK;
                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         if (holeMaterial == HoleMaterial.BEDROCK) {
                                                            holeMaterial = HoleMaterial.MIXED;
                                                         } else if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.OBSIDIAN;
                                                         }
                                                      }

                                                      while (true) {
                                                         if (++i2 >= i) {
                                                            break label1218;
                                                         }

                                                         vec = vectors2[i2];
                                                         if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                            && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                            && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                            && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                            break label1144;
                                                         }

                                                         if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                            if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                               break label1186;
                                                            }

                                                            if (holeMaterial != HoleMaterial.MIXED) {
                                                               holeMaterial = HoleMaterial.BEDROCK;
                                                            }
                                                         }

                                                         if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                            || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                            || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                            if (holeMaterial == HoleMaterial.BEDROCK) {
                                                               holeMaterial = HoleMaterial.MIXED;
                                                            } else if (holeMaterial != HoleMaterial.MIXED) {
                                                               holeMaterial = HoleMaterial.OBSIDIAN;
                                                            }
                                                         }
                                                      }
                                                   }
                                                }

                                                if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                   && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                   && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                   break label1184;
                                                }

                                                if (null == HoleMaterial.BEDROCK) {
                                                   holeMaterial = HoleMaterial.MIXED;

                                                   while (true) {
                                                      if (++i2 >= i) {
                                                         break label1218;
                                                      }

                                                      vec = vectors2[i2];
                                                      if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         break label1144;
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                         if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                            break;
                                                         }

                                                         if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.BEDROCK;
                                                         }
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         if (holeMaterial == HoleMaterial.BEDROCK) {
                                                            holeMaterial = HoleMaterial.MIXED;
                                                         } else if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.OBSIDIAN;
                                                         }
                                                      }
                                                   }
                                                } else {
                                                   if (null == HoleMaterial.MIXED) {
                                                      break label1184;
                                                   }

                                                   holeMaterial = HoleMaterial.OBSIDIAN;

                                                   while (true) {
                                                      if (++i2 >= i) {
                                                         break label1218;
                                                      }

                                                      vec = vectors2[i2];
                                                      if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         break label1144;
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                         if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                            break;
                                                         }

                                                         if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.BEDROCK;
                                                         }
                                                      }

                                                      if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                         || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                         if (holeMaterial == HoleMaterial.BEDROCK) {
                                                            holeMaterial = HoleMaterial.MIXED;
                                                         } else if (holeMaterial != HoleMaterial.MIXED) {
                                                            holeMaterial = HoleMaterial.OBSIDIAN;
                                                         }
                                                      }
                                                   }
                                                }
                                             }

                                             outerLoop3:
                                             while (true) {
                                                holeMaterial = HoleMaterial.MIXED;

                                                while (true) {
                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      if (holeMaterial == HoleMaterial.BEDROCK) {
                                                         holeMaterial = HoleMaterial.MIXED;
                                                      } else if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.OBSIDIAN;
                                                      }
                                                   }

                                                   if (++i2 >= i) {
                                                      break label1218;
                                                   }

                                                   vec = vectors2[i2];
                                                   if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                      && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                      break outerLoop3;
                                                   }

                                                   if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                      if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                         break;
                                                      }

                                                      if (holeMaterial != HoleMaterial.MIXED) {
                                                         holeMaterial = HoleMaterial.BEDROCK;
                                                      }
                                                   }
                                                }
                                             }
                                          }

                                          vectors2 = doubleHoleZOffsets;
                                          i = vectors2.length;
                                          i2 = 0;
                                          if (i2 >= i) {
                                             break label1164;
                                          }

                                          vec = vectors2[i2];
                                          if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             return null;
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                             if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                break label1228;
                                             }

                                             if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.BEDROCK;
                                             }
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             if (holeMaterial == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;
                                             } else if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.OBSIDIAN;
                                             }
                                          }

                                          while (true) {
                                             if (++i2 >= i) {
                                                break label1164;
                                             }

                                             vec = vectors2[i2];
                                             if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                                && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                return null;
                                             }

                                             if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                                if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                   break label1228;
                                                }

                                                if (holeMaterial != HoleMaterial.MIXED) {
                                                   holeMaterial = HoleMaterial.BEDROCK;
                                                }
                                             }

                                             if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                                || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                                || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                                if (holeMaterial == HoleMaterial.BEDROCK) {
                                                   holeMaterial = HoleMaterial.MIXED;
                                                } else if (holeMaterial != HoleMaterial.MIXED) {
                                                   holeMaterial = HoleMaterial.OBSIDIAN;
                                                }
                                             }
                                          }
                                       }

                                       box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + d, pos.getZ() + 1);
                                       if (box != null) {
                                          break label1230;
                                       }

                                       vectors2 = doubleHoleZOffsets;
                                       i = vectors2.length;
                                       i2 = 0;
                                       break label1163;
                                    }

                                    i2++;
                                 }
                              } else if (!mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1))).getBlock().equals(Blocks.AIR)
                                 || !mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up()).getBlock().equals(Blocks.AIR)
                                 || !mc.world.getBlockState(pos.add(new Vec3i(0, 0, 1)).up().up()).getBlock().equals(Blocks.AIR)) {
                                 return null;
                              }

                              vectors2 = doubleHoleZOffsets;
                              i = vectors2.length;
                              i2 = 0;
                              if (i2 >= i) {
                                 break label1175;
                              }

                              vec = vectors2[i2];
                              if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                 return null;
                              }

                              outerLoop4:
                              while (true) {
                                 if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                    if (null == HoleMaterial.OBSIDIAN) {
                                       break;
                                    }

                                    if (null != HoleMaterial.MIXED) {
                                       holeMaterial = HoleMaterial.BEDROCK;
                                       if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                          || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                          || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                          if (holeMaterial == HoleMaterial.BEDROCK) {
                                             holeMaterial = HoleMaterial.MIXED;
                                          } else if (holeMaterial != HoleMaterial.MIXED) {
                                             holeMaterial = HoleMaterial.OBSIDIAN;
                                          }
                                       }

                                       while (true) {
                                          if (++i2 >= i) {
                                             break label1164;
                                          }

                                          vec = vectors2[i2];
                                          if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             return null;
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                             if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                break outerLoop4;
                                             }

                                             if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.BEDROCK;
                                             }
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             if (holeMaterial == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;
                                             } else if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.OBSIDIAN;
                                             }
                                          }
                                       }
                                    }
                                 }

                                 if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                    || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                    || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                    if (null == HoleMaterial.BEDROCK) {
                                       holeMaterial = HoleMaterial.MIXED;

                                       while (true) {
                                          if (++i2 >= i) {
                                             break label1164;
                                          }

                                          vec = vectors2[i2];
                                          if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             return null;
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                             if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                break outerLoop4;
                                             }

                                             if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.BEDROCK;
                                             }
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             if (holeMaterial == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;
                                             } else if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.OBSIDIAN;
                                             }
                                          }
                                       }
                                    }

                                    if (null != HoleMaterial.MIXED) {
                                       holeMaterial = HoleMaterial.OBSIDIAN;

                                       while (true) {
                                          if (++i2 >= i) {
                                             break label1164;
                                          }

                                          vec = vectors2[i2];
                                          if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             return null;
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                             if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                                break outerLoop4;
                                             }

                                             if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.BEDROCK;
                                             }
                                          }

                                          if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                             || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                             if (holeMaterial == HoleMaterial.BEDROCK) {
                                                holeMaterial = HoleMaterial.MIXED;
                                             } else if (holeMaterial != HoleMaterial.MIXED) {
                                                holeMaterial = HoleMaterial.OBSIDIAN;
                                             }
                                          }
                                       }
                                    }
                                 }

                                 if (++i2 >= i) {
                                    break label1175;
                                 }

                                 vec = vectors2[i2];
                                 if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                    return null;
                                 }
                              }
                           }

                           while (true) {
                              holeMaterial = HoleMaterial.MIXED;

                              while (true) {
                                 if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                    || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                    || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                    if (holeMaterial == HoleMaterial.BEDROCK) {
                                       holeMaterial = HoleMaterial.MIXED;
                                    } else if (holeMaterial != HoleMaterial.MIXED) {
                                       holeMaterial = HoleMaterial.OBSIDIAN;
                                    }
                                 }

                                 if (++i2 >= i) {
                                    break label1164;
                                 }

                                 vec = vectors2[i2];
                                 if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                    && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                    return null;
                                 }

                                 if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                    if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                       break;
                                    }

                                    if (holeMaterial != HoleMaterial.MIXED) {
                                       holeMaterial = HoleMaterial.BEDROCK;
                                    }
                                 }
                              }
                           }
                        }

                        for (; i2 < i; i2++) {
                           Vec3i vec2 = vectors2[i2];
                           if (!mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.BEDROCK)
                              && !mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.OBSIDIAN)
                              && !mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              && !mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              break label1230;
                           }

                           if (mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.BEDROCK)) {
                              if (holeMaterial == HoleMaterial.OBSIDIAN) {
                                 holeMaterial = HoleMaterial.MIXED;
                              } else if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.BEDROCK;
                              }
                           }

                           if (mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec2)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (holeMaterial == HoleMaterial.BEDROCK) {
                                 holeMaterial = HoleMaterial.MIXED;
                              } else if (holeMaterial != HoleMaterial.MIXED) {
                                 holeMaterial = HoleMaterial.OBSIDIAN;
                              }
                           }
                        }
                     }

                     box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + d, pos.getZ() + 2);
                  }

                  if (box == null) {
                     return null;
                  }

                  if (holeMaterial != null) {
                     return new Hole(box, HoleType.DOUBLE, holeMaterial);
                  }
                  break label1169;
               }

               box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + d, pos.getZ() + 2);
            }

            if (box == null) {
               return null;
            }
         }

         HoleMaterial OBSIDIAN = HoleMaterial.OBSIDIAN;
         return new Hole(box, HoleType.DOUBLE, OBSIDIAN);
      } else {
         return null;
      }
   }

   public static Hole checkHole(BlockPos pos, double d, boolean flag) {
      if (mc.world.getBlockState(pos).getBlock().equals(Blocks.AIR)
         && (mc.world.getBlockState(pos.up()).getBlock().equals(Blocks.AIR) || !flag)
         && (mc.world.getBlockState(pos.up().up()).getBlock().equals(Blocks.AIR) || !flag)) {
         Object obj = null;
         Vec3i[] vectors2 = singleHoleOffsets;
         int i = vectors2.length;
         int i2 = 0;
         label306:
         if (i2 < i) {
            Vec3i vec = vectors2[i2];
            if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
               && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
               return null;
            }

            outerLoop5:
            while (true) {
               label301: {
                  label317: {
                     if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                        if (obj == HoleMaterial.OBSIDIAN) {
                           break label317;
                        }

                        if (obj != HoleMaterial.MIXED) {
                           obj = HoleMaterial.BEDROCK;
                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (obj == HoleMaterial.BEDROCK) {
                                 obj = HoleMaterial.MIXED;
                              } else if (obj != HoleMaterial.MIXED) {
                                 obj = HoleMaterial.OBSIDIAN;
                              }
                           }

                           while (true) {
                              if (++i2 >= i) {
                                 break outerLoop5;
                              }

                              vec = vectors2[i2];
                              if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                 && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                 return null;
                              }

                              if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                                 if (obj == HoleMaterial.OBSIDIAN) {
                                    break label317;
                                 }

                                 if (obj != HoleMaterial.MIXED) {
                                    obj = HoleMaterial.BEDROCK;
                                 }
                              }

                              if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                                 || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                                 || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                                 if (obj == HoleMaterial.BEDROCK) {
                                    obj = HoleMaterial.MIXED;
                                 } else if (obj != HoleMaterial.MIXED) {
                                    obj = HoleMaterial.OBSIDIAN;
                                 }
                              }
                           }
                        }
                     }

                     if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                        && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                        && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                        break label301;
                     }

                     if (obj == HoleMaterial.BEDROCK) {
                        obj = HoleMaterial.MIXED;

                        while (true) {
                           if (++i2 >= i) {
                              break outerLoop5;
                           }

                           vec = vectors2[i2];
                           if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              return null;
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                              if (obj == HoleMaterial.OBSIDIAN) {
                                 break;
                              }

                              if (obj != HoleMaterial.MIXED) {
                                 obj = HoleMaterial.BEDROCK;
                              }
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (obj == HoleMaterial.BEDROCK) {
                                 obj = HoleMaterial.MIXED;
                              } else if (obj != HoleMaterial.MIXED) {
                                 obj = HoleMaterial.OBSIDIAN;
                              }
                           }
                        }
                     } else {
                        if (obj == HoleMaterial.MIXED) {
                           break label301;
                        }

                        obj = HoleMaterial.OBSIDIAN;

                        while (true) {
                           if (++i2 >= i) {
                              break outerLoop5;
                           }

                           vec = vectors2[i2];
                           if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              return null;
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                              if (obj == HoleMaterial.OBSIDIAN) {
                                 break;
                              }

                              if (obj != HoleMaterial.MIXED) {
                                 obj = HoleMaterial.BEDROCK;
                              }
                           }

                           if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                              || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                              if (obj == HoleMaterial.BEDROCK) {
                                 obj = HoleMaterial.MIXED;
                              } else if (obj != HoleMaterial.MIXED) {
                                 obj = HoleMaterial.OBSIDIAN;
                              }
                           }
                        }
                     }
                  }

                  while (true) {
                     obj = HoleMaterial.MIXED;

                     while (true) {
                        if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                           || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                           || mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                           if (obj == HoleMaterial.BEDROCK) {
                              obj = HoleMaterial.MIXED;
                           } else if (obj != HoleMaterial.MIXED) {
                              obj = HoleMaterial.OBSIDIAN;
                           }
                        }

                        if (++i2 >= i) {
                           break outerLoop5;
                        }

                        vec = vectors2[i2];
                        if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                           && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                           return null;
                        }

                        if (mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)) {
                           if (obj == HoleMaterial.OBSIDIAN) {
                              break;
                           }

                           if (obj != HoleMaterial.MIXED) {
                              obj = HoleMaterial.BEDROCK;
                           }
                        }
                     }
                  }
               }

               if (++i2 >= i) {
                  break label306;
               }

               vec = vectors2[i2];
               if (!mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.BEDROCK)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.OBSIDIAN)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.RESPAWN_ANCHOR)
                  && !mc.world.getBlockState(pos.add(vec)).getBlock().equals(Blocks.ENDER_CHEST)) {
                  return null;
               }
            }

            if (obj != null) {
               return new Hole(
                  new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + d, pos.getZ() + 1), HoleType.SINGLE, (HoleMaterial)obj
               );
            }
         }

         obj = HoleMaterial.OBSIDIAN;
         return new Hole(
            new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + d, pos.getZ() + 1), HoleType.SINGLE, (HoleMaterial)obj
         );
      } else {
         return null;
      }
   }

   public static List getSurroundPositions(PlayerEntity player, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5) {
      ArrayList list = new ArrayList();
      BlockPos pos = MovementPrediction.getFeetBlockPos(player);
      if (flag3) {
         list.add(pos.add(1, 2, 0));
         list.add(pos.add(-1, 2, 0));
         list.add(pos.add(0, 2, 1));
         list.add(pos.add(0, 2, -1));
      }

      if (flag4) {
         list.add(pos.add(0, 3, 0));
      }

      if (flag) {
         BlockPos pos2 = pos.add(0, 2, 0);
         if (WorldUtils.findPlaceDirectionVisible(pos2, flag5) != null) {
            list.add(pos2);
            return list;
         }

         Vec3i[] vectors2 = new Vec3i[]{new Vec3i(1, 1, 0), new Vec3i(1, 2, 0), new Vec3i(0, 2, 0)};

         for (Vec3i vec : vectors2) {
            list.add(pos.add(vec));
         }
      } else {
         for (Vec3i vec2 : upperHeadOffsets) {
            if (flag2 || vec2.getY() != 2) {
               list.add(pos.add(vec2));
            }
         }
      }

      return list;
   }

   public static boolean isInHole(PlayerEntity player) {
      return getFootBlockPositions(player, true, true, false).stream().noneMatch(arg -> mc.world.getBlockState(((BlockPos) arg)).isReplaceable());
   }
}
