package fathertoast.specialai.ai;

import fathertoast.specialai.SpecialAIMod;
import fathertoast.specialai.config.Config;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Watches a depacified mob and resets its aggression once it is no longer justified:
 * - When the player it is attacking dies (config option "depacify_reset_on_death"). Dead players
 *   remain in the world as valid targets, so vanilla would never drop them on its own.
 * - After the configured cooldown (config option "depacify_reset_cooldown") has passed without
 *   the mob being hit again. The cooldown restarts on every hit; 0 disables it.
 */
class
EntityAIDepacifyReset extends EntityAIBase
{
	// The owner of this AI.
	private final EntityCreature theEntity;
	
	public
	EntityAIDepacifyReset( EntityCreature entity )
	{
		theEntity = entity;
		// No mutex bits: this task may run alongside any other task.
		setMutexBits( AIHandler.BIT_NONE );
	}
	
	// Called once when the AI begins execution.
	@Override
	public
	void startExecuting( )
	{
		// Mobs that received an attack target without being hit themselves - e.g., mobs called
		// for help by another depacified mob - start their cooldown clock here. Mobs that were
		// hit already have their clock started by AIHandler.onLivingHurt. Inherently aggressive
		// mobs are excluded, since they are not subject to the cooldown.
		NBTTagCompound tag = SpecialAIMod.getTag( theEntity );
		if( !isAggressive( ) && tag.getLong( AIHandler.DEPACIFY_LAST_HIT_TAG ) == 0 ) {
			tag.setLong( AIHandler.DEPACIFY_LAST_HIT_TAG, theEntity.world.getTotalWorldTime( ) );
		}
	}
	
	// Returns whether this mob targets players on its own (aggressive depacify), as opposed to
	// only reacting to mobs that hit it or its allies.
	private
	boolean isAggressive( )
	{
		for( EntityAITasks.EntityAITaskEntry entry : theEntity.targetTasks.taskEntries.toArray( new EntityAITasks.EntityAITaskEntry[ 0 ] ) ) {
			if( entry.action instanceof EntityAINearestAttackableTarget )
				return true;
		}
		return false;
	}
	
	// Returns whether the AI should begin execution.
	@Override
	public
	boolean shouldExecute( )
	{
		// There is nothing to reset until the mob has an attack target.
		return theEntity.getAttackTarget( ) != null;
	}
	
	// Returns whether an in-progress EntityAIBase should continue executing.
	@Override
	public
	boolean shouldContinueExecuting( )
	{
		return theEntity.getAttackTarget( ) != null;
	}
	
	// Called every tick while this AI is executing.
	@Override
	public
	void updateTask( )
	{
		EntityLivingBase target = theEntity.getAttackTarget( );
		if( target == null )
			return;
		
		// Reset when the target player dies.
		if( Config.get( ).GENERAL.RESET_ON_DEATH && target instanceof EntityPlayer && target.getHealth( ) <= 0.0F ) {
			AIHandler.resetDepacifyAI( theEntity );
			return;
		}
		
		// Reset once the cooldown has passed since the last hit.
		int cooldownSeconds = Config.get( ).GENERAL.RESET_COOLDOWN;
		if( cooldownSeconds > 0 ) {
			NBTTagCompound tag     = SpecialAIMod.getTag( theEntity );
			long          lastHit = tag.getLong( AIHandler.DEPACIFY_LAST_HIT_TAG );
			if( lastHit > 0 && theEntity.world.getTotalWorldTime( ) - lastHit >= (long) cooldownSeconds * 20L ) {
				AIHandler.resetDepacifyAI( theEntity );
			}
		}
	}
}
