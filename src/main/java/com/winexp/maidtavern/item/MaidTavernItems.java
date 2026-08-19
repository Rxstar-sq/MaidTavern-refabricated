package com.winexp.maidtavern.item;

import com.google.common.collect.ImmutableSet;
import com.winexp.maidtavern.MaidTavern;
import com.winexp.maidtavern.maid.brewing.BrewingList;
import com.winexp.maidtavern.maid.brewing.StorageBinding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.UnaryOperator;

public class MaidTavernItems {
    public static final DataComponentType<BrewingList> BREWING_LIST_DATA = registerComponentType("brewing_list", builder -> builder
            .persistent(BrewingList.CODEC)
            .networkSynchronized(BrewingList.STREAM_CODEC));

    public static final DataComponentType<StorageBinding> STORAGE_BINDING_DATA = registerComponentType("storage_binding", builder -> builder
            .persistent(StorageBinding.CODEC)
            .networkSynchronized(StorageBinding.STREAM_CODEC));

    public static final DataComponentType<StorageBinding.Type> STORAGE_BINDING_TYPE_DATA = registerComponentType("storage_binding_type", builder -> builder
            .persistent(StorageBinding.Type.CODEC)
            .networkSynchronized(StorageBinding.Type.STREAM_CODEC));

    public static final DataComponentType<ImmutableSet<BlockPos>> BARREL_POSITIONS_DATA = registerComponentType("barrel_positions", builder -> builder
            .persistent(BlockPos.CODEC.listOf().xmap(ImmutableSet::copyOf, List::copyOf))
            .networkSynchronized(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()).map(ImmutableSet::copyOf, List::copyOf)));

    public static final Item BREWING_LIST = register("brewing_list",
            new BrewingListItem(new Item.Properties()
                    .component(BREWING_LIST_DATA, BrewingList.DEFAULT)
                    .stacksTo(1)));

    public static final Item STORAGE_BINDING_TOOL = register("storage_binding_tool",
            new StorageBindingToolItem(new Item.Properties()
                    .component(STORAGE_BINDING_DATA, StorageBinding.EMPTY)
                    .component(STORAGE_BINDING_TYPE_DATA, StorageBinding.Type.INGREDIENTS)
                    .stacksTo(1)));

    public static final Item BARREL_SELECTION_TOOL = register("barrel_selection_tool",
            new BarrelSelectionToolItem(new Item.Properties()
                    .component(BARREL_POSITIONS_DATA, ImmutableSet.of())
                    .stacksTo(1)));

    private static <T> DataComponentType<T> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<T>> builderFunc) {
        DataComponentType.Builder<T> builder = DataComponentType.builder();
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                ResourceLocation.fromNamespaceAndPath(MaidTavern.MOD_ID, name),
                builderFunc.apply(builder).build());
    }

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(MaidTavern.MOD_ID, name), item);
    }

    public static void register() {
        // 静态字段初始化即完成注册
    }
}
