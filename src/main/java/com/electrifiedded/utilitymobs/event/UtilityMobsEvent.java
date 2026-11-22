package com.electrifiedded.utilitymobs.event;

import com.electrifiedded.utilitymobs.TickHandler;

public abstract class UtilityMobsEvent {
   public UtilityMobsEvent() {
      TickHandler.register(this);
   }

   public abstract void execute();
}
