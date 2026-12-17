package com.hidratacion;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Bebida desechable: se consume entera, no deja botella vacia. */
public class DrinkItem extends Item {
    private final int thirst;
    private final float hydration;
    private final int food;
    private final float saturation;
    private final Supplier<List<MobEffectInstance>> effects;

    public DrinkItem(Item.Properties properties, int thirst, float hydration, int food, float saturation,
                     Supplier<List<MobEffectInstance>> effects) {
        super(properties);
        this.thirst = thirst;
        this.hydration = hydration;
        this.food = food;
        this.saturation = saturation;
        this.effects = effects;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            ThirstManager.drink(player, thirst, hydration);
            if (food > 0) {
                player.getFoodData().eat(food, saturation);
            }
            for (MobEffectInstance e : effects.get()) {
                player.addEffect(new MobEffectInstance(e));
            }
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        if (!(entity instanceof Player p) || !p.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String drops = thirst % 2 == 0 ? String.valueOf(thirst / 2) : String.valueOf(thirst / 2.0F);
        tooltip.add(Component.translatable("tooltip.hidratacion.thirst", drops).withStyle(ChatFormatting.AQUA));
    }
}
