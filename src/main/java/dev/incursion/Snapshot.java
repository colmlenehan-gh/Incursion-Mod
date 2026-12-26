package dev.incursion;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record Snapshot(int earth,int earthCount,int phase,long remaining,long duration,boolean paused,int ending,int visibleEarthMask,int damagedEarthMask) implements CustomPacketPayload {
 public static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("incursion_mod","season_snapshot_v2"));
 public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC=StreamCodec.of((buf,s)->{buf.writeVarInt(s.earth);buf.writeVarInt(s.earthCount);buf.writeVarInt(s.phase);buf.writeLong(s.remaining);buf.writeLong(s.duration);buf.writeBoolean(s.paused);buf.writeVarInt(s.ending);buf.writeVarInt(s.visibleEarthMask);buf.writeVarInt(s.damagedEarthMask);},buf->new Snapshot(buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readLong(),buf.readLong(),buf.readBoolean(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt()));
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
