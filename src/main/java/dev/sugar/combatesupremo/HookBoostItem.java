package dev.sugar.combatesupremo;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Aerial mobility hook: fires a visible chain and applies a real server-side
 * velocity impulse. It does not require a block to latch onto.
 */
public final class HookBoostItem extends Item {
    private static final int COOLDOWN_TICKS = 28;
    private static final double FORWARD_BOOST = 1.65D;
    private static final double BASE_UPWARD_BOOST = 1.15D;
    private static final double AIM_UP_BOOST = 1.20D;
    private static final double CHAIN_LENGTH = 6.0D;

    public HookBoostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getLookAngle().normalize();

        // Render chain links immediately on the client so the hook visibly fires.
        if (level.isClientSide()) {
            Vec3 start = player.getEyePosition().add(look.scale(0.35D));
            BlockParticleOption chainParticle =
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHAIN.defaultBlockState());
            int links = 18;
            for (int i = 1; i <= links; i++) {
                Vec3 point = start.add(look.scale(CHAIN_LENGTH * i / links));
                level.addParticle(chainParticle, point.x, point.y, point.z, 0.0D, 0.0D, 0.0D);
            }
        } else {
            double lift = BASE_UPWARD_BOOST + Math.max(0.0D, look.y) * AIM_UP_BOOST;
            Vec3 impulse = new Vec3(
                    look.x * FORWARD_BOOST,
                    lift + look.y * 0.45D,
                    look.z * FORWARD_BOOST
            );

            // Set velocity directly rather than Entity.push(), then explicitly
            // synchronize it to the controlling client for reliable movement.
            player.setDeltaMovement(player.getDeltaMovement().add(impulse));
            player.hasImpulse = true;
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }

            player.fallDistance = 0.0F;
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS,
                    0.85F,
                    0.75F + level.getRandom().nextFloat() * 0.25F
            );
        }

        return InteractionResult.SUCCESS;
    }
}
