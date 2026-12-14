package jackiecrazy.footwork;

import jackiecrazy.footwork.api.FootworkAttributes;
import jackiecrazy.footwork.capability.action.ActionData;
import jackiecrazy.footwork.capability.goal.GoalCapabilityProvider;
import jackiecrazy.footwork.capability.timeslow.TimeSlowData;
import jackiecrazy.footwork.client.particle.FootworkParticles;
import jackiecrazy.footwork.client.render.ItemEntityRenderer;
import jackiecrazy.footwork.client.render.NothingRender;
import jackiecrazy.footwork.command.AttributizeCommand;
import jackiecrazy.footwork.command.SteveTimeCommand;
import jackiecrazy.footwork.command.UnRemoveCommand;
import jackiecrazy.footwork.compat.FootworkCompat;
import jackiecrazy.footwork.entity.FootworkEntities;
import jackiecrazy.footwork.entity.flyingweapon.FlyingItemEntity;
import jackiecrazy.footwork.items.FootworkItems;
import jackiecrazy.footwork.move.ActionSets;
import jackiecrazy.footwork.move.Macros;
import jackiecrazy.footwork.move.action.ActionRegistry;
import jackiecrazy.footwork.move.argument.ArgumentRegistry;
import jackiecrazy.footwork.move.condition.ConditionRegistry;
import jackiecrazy.footwork.move.filter.FilterRegistry;
import jackiecrazy.footwork.move.motionframe.FrameEffects;
import jackiecrazy.footwork.move.motionframe.MotionFrame;
import jackiecrazy.footwork.move.motionframe.MotionManager;
import jackiecrazy.footwork.move.motionframe.render.ItemPreTransforms;
import jackiecrazy.footwork.move.motionframe.render.RenderItemGroup;
import jackiecrazy.footwork.move.motionframe.render.RenderNode;
import jackiecrazy.footwork.potion.FootworkEffects;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.Random;

@Mod(Footwork.MODID)
public class Footwork {

    public static final String MODID = "footwork";
    public static final Random rand = new Random();
    public static final Logger LOGGER = LogManager.getLogger();
    public static File configDirPath;

    public static final DeferredRegister<EntityDataSerializer<?>> DATA_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, MODID);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

    static {
        DATA_SERIALIZERS.register("motion_frame", () -> MotionFrame.SERIALIZER);
        DATA_SERIALIZERS.register("motion_manager", () -> MotionManager.SERIALIZER);
        DATA_SERIALIZERS.register("flying_item_state", () -> FlyingItemEntity.STATESERIALIZER);
        DATA_SERIALIZERS.register("render_item_node", () -> RenderNode.ItemNode.SERIALIZER);
        DATA_SERIALIZERS.register("render_item_group", () -> RenderItemGroup.SERIALIZER);
        DATA_SERIALIZERS.register("frame_color", () -> FrameEffects.COLOR);
    }

    public Footwork(IEventBus bus, ModContainer modContainer) {
        bus.addListener(this::attribute);
        bus.addListener(this::onClientSetup);
        bus.addListener(this::processIMC);

        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(this::commands);

        FootworkAttributes.ATTRIBUTES.register(bus);
        FootworkEffects.EFFECTS.register(bus);
        FootworkEntities.ENTITIES.register(bus);
        FootworkParticles.PARTICLES.register(bus);
        FootworkItems.ITEMS.register(bus);
        DATA_SERIALIZERS.register(bus);

        ActionData.ATTACHMENT.getId();
        GoalCapabilityProvider.ATTACHMENT.getId();
        TimeSlowData.ATTACHMENT.getId();
        ATTACHMENTS.register(bus);

        ArgumentRegistry.ARGUMENTS.register(bus);
        ConditionRegistry.CONDITIONS.register(bus);
        ActionRegistry.ACTIONS.register(bus);
        FilterRegistry.FILTERS.register(bus);
    }

    private void attribute(EntityAttributeModificationEvent e) {
        for (EntityType<? extends LivingEntity> type : e.getTypes()) {
            if (!e.has(type, Attributes.FOLLOW_RANGE)) e.add(type, Attributes.FOLLOW_RANGE, 32);
            if (!e.has(type, Attributes.ATTACK_SPEED)) e.add(type, Attributes.ATTACK_SPEED);
            if (!e.has(type, Attributes.LUCK)) e.add(type, Attributes.LUCK);
            for (DeferredHolder<Attribute, ? extends Attribute> a : FootworkAttributes.ATTRIBUTES.getEntries()) {
                e.add(type, a);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onJsonListener(AddReloadListenerEvent event) {
        Macros.register(event);
        ActionSets.register(event, "action_sets");
        ItemPreTransforms.register(event);
    }

    public void onClientSetup(FMLClientSetupEvent event) {
        EntityRenderers.register(FootworkEntities.DUMMY.get(), NothingRender::new);
        EntityRenderers.register(FootworkEntities.WEAPON.get(), ItemEntityRenderer::new);
    }

    private void processIMC(final InterModProcessEvent event) {
        FootworkCompat.checkCompatStatus();
    }

    private void commands(final RegisterCommandsEvent event) {
        AttributizeCommand.register(event.getDispatcher());
        SteveTimeCommand.register(event.getDispatcher());
        UnRemoveCommand.register(event.getDispatcher());
    }
}
