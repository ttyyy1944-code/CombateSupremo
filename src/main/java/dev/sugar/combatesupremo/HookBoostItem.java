package dev.sugar.combatesupremo;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;

/**
 * Launches the player in the exact direction of the crosshair and draws
 * a visible chain-particle tether. The server owns the velocity change.
 */
public final class HookBoostItem extends Item {
    private static final int COOLDOWN_TICKS = 28;
    private static final double IMPULSE_STRENGTH = 2.75D;
    private static final double CHAIN_LENGTH = 6.5D;
    private static final int CHAIN_LINKS = 32;

    public HookBoostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        // Snapshot the exact look vector: pitch and yaw both affect the launch.
        Vec3 direction = player.getLookAngle().normalize();

        if (level.isClientSide()) {
            // Use metallic iron-bar block particles as chain-link debris. Minecraft's
            // 1.21.11 mappings do not expose Blocks.CHAIN. Draw the trail
            // in the direction the player is aiming.
            BlockParticleOption chainParticle =
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BARS.defaultBlockState());
            Vec3 start = player.getEyePosition().add(direction.scale(0.35D));

            for (int i = 1; i <= CHAIN_LINKS; i++) {
                double distance = CHAIN_LENGTH * i / CHAIN_LINKS;
                Vec3 point = start.add(direction.scale(distance));
                level.addParticle(
                        chainParticle,
                        point.x, point.y, point.z,
                        0.0D, 0.0D, 0.0D
                );
            }
        } else {
            // Apply a strong, direct launch along all three axes.
            // Looking up launches up; looking sideways launches sideways;
            // looking down launches down. No forced upward component.
            Vec3 impulse = direction.scale(IMPULSE_STRENGTH);
            player.setDeltaMovement(impulse);
            player.fallDistance = 0.0F;

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(
                        new ClientboundSetEntityMotionPacket(serverPlayer)
                );
            }

            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.CHAIN_HIT,
                    SoundSource.PLAYERS,
                    0.9F,
                    0.8F + level.getRandom().nextFloat() * 0.3F
            );
        }

        return InteractionResult.SUCCESS;
    }
}
