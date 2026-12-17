package com.hidratacion;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Cantimplora: guarda "aguas" (no cubos). Cada sorbo gasta 1 agua y llena 3 gotas de sed. */
public class CanteenItem extends Item {
    public static final int THIRST_PER_SIP = 6;
    private final CanteenTier tier;

    public CanteenItem(CanteenTier tier) {
        super(new Item.Properties().stacksTo(1).rarity(tier.rarity));
        this.tier = tier;
    }

    public CanteenTier tier() {
        return tier;
    }

    public static int getWater(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("Agua") : 0;
    }

    public static void setWater(ItemStack stack, int value) {
        stack.getOrCreateTag().putInt("Agua", Math.max(0, value));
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
        ItemStack stack = player.getItemInHand(hand);
        if (getWater(stack) <= 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.hidratacion.empty"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        int thirst = level.isClientSide ? ClientThirstData.thirst
                : ThirstManager.getThirst((ServerPlayer) player);
        if (thirst >= ThirstManager.MAX) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.hidratacion.not_thirsty"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            ThirstManager.drink(player, THIRST_PER_SIP, 3.0F);
            if (!player.getAbilities().instabuild) {
                setWater(stack, getWater(stack) - 1);
            }
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getWater(stack) / tier.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x3F76E4;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return tier == CanteenTier.DEFINITIVA;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hidratacion.water", getWater(stack), tier.capacity)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.hidratacion.sip").withStyle(ChatFormatting.GRAY));
    }
}
