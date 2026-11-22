package com.electrifiedded.utilitymobs.ai;


import net.minecraft.entity.Entity;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityAIGolemTargetSelector implements com.google.common.base.Predicate<Entity> {
   public final EntityUtilityGolem golem;

   public EntityAIGolemTargetSelector(EntityUtilityGolem entity) {
      this.golem = entity;
   }

   @Override
   public boolean apply(Entity entity) {
      return this.golem.canAttack(entity);
   }
}
