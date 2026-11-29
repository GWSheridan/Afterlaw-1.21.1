package io.github.gwsheridan.afterlaw.game;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.BiConsumer;

public final class PlumbGauge extends Item {
    private final BiConsumer<ServerPlayer, SurveyReport> send;

    public PlumbGauge(BiConsumer<ServerPlayer, SurveyReport> send) {
        super(new Properties().stacksTo(1));
        this.send = send;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (!SurveyServer.launch(serverPlayer, send)) {
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this, 8);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.afterlaw.plumb_gauge.hint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.afterlaw.plumb_gauge.bands").withStyle(ChatFormatting.GRAY));
    }
}
