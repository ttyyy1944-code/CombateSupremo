package dev.sugar.combatesupremo;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * Aerial mobility hook. It draws a chain trail and applies a server-authoritative
 * impulse in the direction the player is aiming, including downward.
 */
public final class HookBoostItem extends Item {
    private static final int COOLDOWN_TICKS = 28;
    private static final double FORWARD_BOOST = 1.75D;
    private static final double NEUTRAL_UP_BOOST = 1.05D;
    private static final double AIM_VERTICAL_BOOST = 2.45D;
    private static final double CHAIN_LENGTH = 7.0D;
    private static final int CHAIN_LINKS = 24;

    public HookBoostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getLookAngle().normalize();

        if (level.isClientSide()) {
            // Use the registered chain block dynamically; avoids version-specific
            // Blocks constants while rendering actual chain block particles.
            Block chainBlock = BuiltInRegistries.BLOCK.get(
                    Identifier.fromNamespaceAndPath("minecraft", "chain"))
                    .orElseThrow()
                    .value();
            BlockParticleOption chainParticle =
                    new BlockParticleOption(ParticleTypes.BLOCK, chainBlock.defaultBlockState());
            Vec3 start = player.getEyePosition().add(look.scale(0.30D));

            for (int i = 1; i <= CHAIN_LINKS; i++) {
                double distance = CHAIN_LENGTH * i / CHAIN_LINKS;
                Vec3 point = start.add(look.scale(distance));
                level.addParticle(chainParticle, point.x, point.y, point.z,
                        0.0D, 0.0D, 0.0D);
            }
        } else {
            double vertical;
            if (look.y > 0.25D) {
                // Aim up: strong upward launch.
                vertical = NEUTRAL_UP_BOOST + look.y * AIM_VERTICAL_BOOST;
            } else if (look.y < -0.25D) {
                // Aim down: deliberately pull the player downward.
                vertical = look.y * AIM_VERTICAL_BOOST;
            } else {
                // Aim level: still give the mace-combo lift.
                vertical = NEUTRAL_UP_BOOST;
            }

            Vec3 impulse = new Vec3(
                    look.x * FORWARD_BOOST,
                    vertical,
                    look.z * FORWARD_BOOST
            );

            // Server-authoritative velocity, then sync the exact motion to the
            // owning client. Do not rely on Entity.push() or inaccessible flags.
            player.setDeltaMovement(player.getDeltaMovement().add(impulse));
            player.fallDistance = 0.0F;

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(
                        new ClientboundSetEntityMotionPacket(serverPlayer));
            }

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
