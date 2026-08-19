package com.winexp.maidtavern.command;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.winexp.maidtavern.entity.MaidTavernEntities;
import com.winexp.maidtavern.maid.brewing.BrewingList;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * Fabric 版说明：原 NeoForge 版使用 EnumArgument，Fabric 无内置实现，改用字符串参数并手动解析。
 */
public class MaidTavernCommand {
    private static int orderPolicy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        if (!(EntityArgument.getEntity(context, "maid") instanceof EntityMaid maid)) {
            source.sendFailure(Component.literal("选择的实体不是女仆"));
            return 0;
        }
        BrewingList.OrderPolicy orderPolicy;
        try {
            orderPolicy = BrewingList.OrderPolicy.valueOf(StringArgumentType.getString(context, "order_policy").toUpperCase());
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("无效的 order_policy，可选: rotation / random"));
            return 0;
        }
        BrewingList brewingList = maid.getBrain().getMemory(MaidTavernEntities.BREWING_LIST).orElse(null);
        if (brewingList == null) {
            source.sendFailure(Component.literal("女仆没有酿造列表"));
            return 0;
        }
        brewingList = new BrewingList.Builder(brewingList).orderPolicy(orderPolicy).build();
        maid.getBrain().setMemory(MaidTavernEntities.BREWING_LIST, brewingList);

        return 1;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("maidtavern").then(
                literal("order_policy")
                        .then(
                                argument("maid", EntityArgument.entity())
                                        .then(
                                                argument("order_policy", StringArgumentType.word())
                                                        .executes(MaidTavernCommand::orderPolicy)
                                        )
                        )
                )
        );
    }
}
