package dev.sugar.combatesupremo;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A reusable aerial mobility tool. It launches the player in the look direction
 * and adds an upward impulse, so it works without a block to grapple.
 */
public final class HookBoostItem extends Item {
    private static final int COOLDOWN_TICKS = 28;
    private static final double FORWARD_BOOST = 1.45D;
    private static final double BASE_UPWARD_BOOST = 0.90D;
    private static final double AIM_UP_BOOST = 1.10D;

    public HookBoostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle().normalize();

            // Aim direction provides horizontal travel; upward force is always
            // present, with extra lift when the player aims toward the sky.
            double lift = BASE_UPWARD_BOOST + Math.max(0.0D, look.y) * AIM_UP_BOOST;
            Vec3 impulse = new Vec3(
                    look.x * FORWARD_BOOST,
                    lift + look.y * 0.45D,
                    look.z * FORWARD_BOOST
            );

            player.push(impulse.x, impulse.y, impulse.z);
            player.fallDistance = 0.0F;
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

            level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS,
                    0.85F,
                    0.75F + level.getRandom().nextFloat() * 0.25F
            );
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
