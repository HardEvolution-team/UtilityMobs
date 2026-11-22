package com.electrifiedded.utilitymobs.ai;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget.Sorter;

public class EntityAIGolemTarget extends EntityAINearestAttackableTarget<EntityLivingBase> {
   private final Sorter sorter;
   private final EntityAIGolemTargetSelector golemSelector;
   public final EntityUtilityGolem golem;
   public EntityLivingBase targetEntity;

   public EntityAIGolemTarget(EntityUtilityGolem entity) {
      super(entity, EntityLivingBase.class, 0, true, false, null);
      this.golem = entity;
      this.sorter = new Sorter(entity);
      this.golemSelector = new EntityAIGolemTargetSelector(entity);
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      double range = this.getTargetDistance();
      List<EntityLivingBase> entityList = this.golem
         .world
         .getEntitiesWithinAABB(EntityLivingBase.class, this.golem.getEntityBoundingBox().grow(range, range, range), e -> this.golemSelector.apply(e));
      Collections.sort(entityList, this.sorter);
      if (entityList.isEmpty()) {
         this.targetEntity = null;
         return false;
      } else {
         this.targetEntity = entityList.get(0);
         return true;
      }
   }

   @Override
   public void startExecuting() {
      this.golem.setAttackTarget(this.targetEntity);
   }
}
