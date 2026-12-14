package jackiecrazy.footwork.move.argument;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.move.argument.entity.*;
import jackiecrazy.footwork.move.argument.number.*;
import jackiecrazy.footwork.move.argument.resourcelocation.RegistryNameArgument;
import jackiecrazy.footwork.move.argument.resourcelocation.ResourceLocationArgument;
import jackiecrazy.footwork.move.argument.stack.EquippedItemArgument;
import jackiecrazy.footwork.move.argument.stack.RawItemStackArgument;
import jackiecrazy.footwork.move.argument.stack.TagItemArgument;
import jackiecrazy.footwork.move.argument.vector.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class ArgumentRegistry {
    public static final ResourceLocation REGISTRY_NAME = ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "arguments");
    public static final ResourceKey<Registry<ArgumentType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(REGISTRY_NAME);
    public static final DeferredRegister<ArgumentType<?>> ARGUMENTS = DeferredRegister.create(REGISTRY_KEY, Footwork.MODID);
    public static final Registry<ArgumentType<?>> REGISTRY = ARGUMENTS.makeRegistry(builder -> {});
    public static Supplier<Registry<ArgumentType<?>>> SUPPLIER = () -> REGISTRY;

    //entity//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Entity>> CASTER = ARGUMENTS.register("caster", () -> new SingletonArgumentType<>(CasterEntityArgument.class, CasterEntityArgument.INSTANCE));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Entity>> TARGET = ARGUMENTS.register("target", () -> new SingletonArgumentType<>(TargetEntityArgument.class, TargetEntityArgument.INSTANCE));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Entity>> ENTITY = ARGUMENTS.register("random_entity", () -> new ArgumentType<>(SelectorEntityArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Entity>> GET_ENTITY = ARGUMENTS.register("get_entity", () -> new ArgumentType<>(EntityArgument.Get.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Entity>> RAY_TRACE_ENTITY = ARGUMENTS.register("ray_trace_entity", () -> new ArgumentType<>(RayTraceEntityArgument.class));

    //numbers//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> NUMBER = ARGUMENTS.register("number", () -> new ArgumentType<>(FixedNumberArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> CURRENT_HEALTH = ARGUMENTS.register("resource", () -> new ArgumentType<>(ResourceArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> OPERATION = ARGUMENTS.register("operate", () -> new ArgumentType<>(OperateArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> ATTRIBUTE_VALUE = ARGUMENTS.register("attribute_value", () -> new ArgumentType<>(AttributeValueArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> DOT_PRODUCT = ARGUMENTS.register("dot_product", () -> new ArgumentType<>(DotProductArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> DISTANCE = ARGUMENTS.register("distance", () -> new ArgumentType<>(DistanceArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> GET_NUMBER = ARGUMENTS.register("get_number", () -> new ArgumentType<>(NumberArgument.Get.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> RANDOM = ARGUMENTS.register("random", () -> new ArgumentType<>(RandomNumberArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> PARENT_TIMER = ARGUMENTS.register("parent_timer", () -> new SingletonArgumentType<>(ParentTimerArgument.class, ParentTimerArgument.INSTANCE));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Double>> VECTOR_LENGTH = ARGUMENTS.register("vector_length", () -> new ArgumentType<>(VectorLengthArgument.class));

    //vectors//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> RAW_VEC = ARGUMENTS.register("vector", () -> new ArgumentType<>(RawVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> SUM = ARGUMENTS.register("sum_vector", () -> new ArgumentType<>(SumVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> ZERO = ARGUMENTS.register("zero_vector", () -> new SingletonArgumentType<>(RawVectorArgument.class, RawVectorArgument.ZERO));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> EYE_HEIGHT = ARGUMENTS.register("eye_height", () -> new ArgumentType<>(EyeHeightVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> EYE_POSITION = ARGUMENTS.register("eye_position", () -> new ArgumentType<>(EyePositionVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> LOOK = ARGUMENTS.register("look_vector", () -> new ArgumentType<>(LookVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> MULTIPLY_VEC = ARGUMENTS.register("multiply_vector", () -> new ArgumentType<>(MultiplyVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> CROSS_PRODUCT = ARGUMENTS.register("cross_product", () -> new ArgumentType<>(CrossProductArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> POSITION = ARGUMENTS.register("foot_position", () -> new ArgumentType<>(PositionVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> GET_VECTOR = ARGUMENTS.register("get_vector", () -> new ArgumentType<>(VectorArgument.Get.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> RAY_TRACE = ARGUMENTS.register("ray_trace", () -> new ArgumentType<>(RayTraceVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> CLAMP = ARGUMENTS.register("clamp_vector", () -> new ArgumentType<>(ClampedVectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<Vec3>> VELOCITY = ARGUMENTS.register("velocity", () -> new ArgumentType<>(VelocityVectorArgument.class));

    //resource location//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ResourceLocation>> RAW_RLOC = ARGUMENTS.register("resource_location", () -> new ArgumentType<>(ResourceLocationArgument.Raw.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ResourceLocation>> GET_RLOC = ARGUMENTS.register("get_resource_location", () -> new ArgumentType<>(ResourceLocationArgument.Get.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ResourceLocation>> REGISTRY_ARG = ARGUMENTS.register("registry_name", () -> new ArgumentType<>(RegistryNameArgument.class));

    //itemstack//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ItemStack>> RAW_ITEM = ARGUMENTS.register("itemstack", () -> new ArgumentType<>(RawItemStackArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ItemStack>> EQUIPPED_ITEM = ARGUMENTS.register("equipped_item", () -> new ArgumentType<>(EquippedItemArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<ItemStack>> TAG_ITEM = ARGUMENTS.register("item_with_tag", () -> new ArgumentType<>(TagItemArgument.class));

    //misc//
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<DamageSource>> DAMAGE = ARGUMENTS.register("damage", () -> new ArgumentType<>(DamageArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<List<Entity>>> SELECTOR = ARGUMENTS.register("selector", () -> new ArgumentType<>(SelectorArgument.class));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<?>> PARENT = ARGUMENTS.register("parent_data", () -> new SingletonArgumentType<>(ParentDataArgument.class, ParentDataArgument.INSTANCE));
    public static final DeferredHolder<ArgumentType<?>, ArgumentType<?>> CONTEXTUAL = ARGUMENTS.register("get_context", () -> new ArgumentType<>(ContextParameterArgument.class));
}
