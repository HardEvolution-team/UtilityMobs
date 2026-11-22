package com.electrifiedded.utilitymobs.client;

import com.electrifiedded.utilitymobs.block.EntityJukeboxGolem;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Record music that follows a jukebox golem. */
@SideOnly(Side.CLIENT)
public class MovingSoundRecord extends MovingSound {
   private final EntityJukeboxGolem golem;
   private final String record;

   public MovingSoundRecord(EntityJukeboxGolem golem, String record, SoundEvent sound) {
      super(sound, SoundCategory.RECORDS);
      this.volume = 4.0F;
      this.pitch = 1.0F;
      this.repeat = false;
      this.repeatDelay = 0;
      this.golem = golem;
      this.xPosF = (float)golem.posX;
      this.yPosF = (float)golem.posY;
      this.zPosF = (float)golem.posZ;
      this.record = record;
   }

   @Override
   public void update() {
      if (!this.golem.isDead && this.golem.getRecord().equals(this.record)) {
         this.xPosF = (float)this.golem.posX;
         this.yPosF = (float)this.golem.posY;
         this.zPosF = (float)this.golem.posZ;
      } else {
         this.donePlaying = true;
      }
   }
}
