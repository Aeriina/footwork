package jackiecrazy.footwork.move.filter;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.utils.ActionJsonAdapters;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class FilterRegistry {
    public static final ResourceLocation REGISTRY_NAME = ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "filters");
    public static final ResourceKey<Registry<FilterType>> REGISTRY_KEY = ResourceKey.createRegistryKey(REGISTRY_NAME);
    public static final DeferredRegister<FilterType> FILTERS = DeferredRegister.create(REGISTRY_KEY, Footwork.MODID);
    public static final Registry<FilterType> REGISTRY = FILTERS.makeRegistry(builder -> {});
    public static Supplier<Registry<FilterType>> SUPPLIER = () -> REGISTRY;

    public static final DeferredHolder<FilterType, FilterType> NONE = FILTERS.register("none", () -> (SingletonFilterType) a -> NoFilter.INSTANCE);
    public static final DeferredHolder<FilterType, FilterType> RANDOM = FILTERS.register("random", () -> (SingletonFilterType) a -> RandomFilter.INSTANCE);
    public static final DeferredHolder<FilterType, FilterType> CONDITION = FILTERS.register("condition", () -> (a) -> ActionJsonAdapters.gson.fromJson(a, ConditionFilter.class));
}
