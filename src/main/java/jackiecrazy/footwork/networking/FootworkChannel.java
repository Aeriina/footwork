package jackiecrazy.footwork.networking;

import jackiecrazy.footwork.Footwork;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Footwork.MODID)
public class FootworkChannel {
    private static final String PROTOCOL_VERSION = "1";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(Footwork.MODID).versioned(PROTOCOL_VERSION);
        registrar.playToClient(
                UpdateTimeSlowPacket.TYPE,
                UpdateTimeSlowPacket.STREAM_CODEC,
                UpdateTimeSlowPacket::handle
        );
        registrar.playToServer(
                AnimationTesterSavePacket.TYPE,
                AnimationTesterSavePacket.STREAM_CODEC,
                AnimationTesterSavePacket::handle
        );
        registrar.playToClient(
                SyncItemDataPacket.TYPE,
                SyncItemDataPacket.STREAM_CODEC,
                SyncItemDataPacket::handle
        );
        registrar.playToClient(
                SyncTagDataPacket.TYPE,
                SyncTagDataPacket.STREAM_CODEC,
                SyncTagDataPacket::handle
        );
    }
}
