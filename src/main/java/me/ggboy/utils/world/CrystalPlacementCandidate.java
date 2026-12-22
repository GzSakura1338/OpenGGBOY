package me.ggboy.utils.world;

import java.util.List;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
public class CrystalPlacementCandidate {
   private BlockPos pos;
   private PlayerEntity player;
   public List<Entity> entities;
   private BlockPos anchorPos;
   private float damage;
   private int count;

   public CrystalPlacementCandidate copy() {
      return new CrystalPlacementCandidate(this.pos, this.player, this.entities, this.anchorPos, this.damage, this.count);
   }

   @Generated
   public BlockPos getAnchorPos() {
      return this.anchorPos;
   }

   @Generated
   public int getCount() {
      return this.count;
   }

   @Generated
   public List getEntities() {
      return this.entities;
   }

   @Generated
   public CrystalPlacementCandidate(BlockPos pos, PlayerEntity player, List list, BlockPos pos2, float f, int i) {
      this.pos = pos;
      this.player = player;
      this.entities = list;
      this.anchorPos = pos2;
      this.damage = f;
      this.count = i;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   public Object clone() throws CloneNotSupportedException {
      return this.copy();
   }

   @Generated
   public float getDamage() {
      return this.damage;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }
}
