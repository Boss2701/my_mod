package ru.boss2701.bandage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** Клиент сообщает серверу, что игрок начал или прервал перевязку. */
public final class BandageNetwork {
    public record UseBandage(boolean holding) {
        static final StreamCodec<RegistryFriendlyByteBuf, UseBandage> CODEC = StreamCodec.of(
                (buf, msg) -> buf.writeBoolean(msg.holding()),
                buf -> new UseBandage(buf.readBoolean()));
    }

    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(BandageMod.MODID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    static void init() {
        CHANNEL.messageBuilder(UseBandage.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(UseBandage.CODEC)
                .consumerMainThread((msg, context) -> BandageServer.handle(context.getSender(), msg.holding()))
                .add();
        CHANNEL.build();
    }

    static void send(boolean holding) {
        CHANNEL.send(new UseBandage(holding), PacketDistributor.SERVER.noArg());
    }
}
