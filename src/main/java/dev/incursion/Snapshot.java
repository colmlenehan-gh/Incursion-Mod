package dev.incursion;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

/** Public snapshot only. No roles, citizen names, honour, votes or other private fields. */
public record Snapshot(int earth,int earthCount,int phase,long remaining,long duration,boolean paused,int ending,int visibleEarthMask,int damagedEarthMask,List<EarthView> worlds) implements CustomPacketPayload {
 public record EarthView(int number,int name,int theme,int status,int population){}
 public Snapshot {worlds=List.copyOf(worlds);if(worlds.size()>15)throw new IllegalArgumentException("Too many Earths");}
 public static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("incursion_mod","season_snapshot_v3"));
 public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC=StreamCodec.of((buf,s)->{
  buf.writeVarInt(s.earth);buf.writeVarInt(s.earthCount);buf.writeVarInt(s.phase);buf.writeLong(s.remaining);buf.writeLong(s.duration);buf.writeBoolean(s.paused);buf.writeVarInt(s.ending);buf.writeVarInt(s.visibleEarthMask);buf.writeVarInt(s.damagedEarthMask);buf.writeVarInt(s.worlds.size());for(EarthView e:s.worlds){buf.writeVarInt(e.number);buf.writeVarInt(e.name);buf.writeVarInt(e.theme);buf.writeVarInt(e.status);buf.writeVarInt(e.population);}
 },buf->{int earth=buf.readVarInt(),count=buf.readVarInt(),phase=buf.readVarInt();long remaining=buf.readLong(),duration=buf.readLong();boolean paused=buf.readBoolean();int ending=buf.readVarInt(),visible=buf.readVarInt(),damaged=buf.readVarInt(),size=buf.readVarInt();if(size<0||size>15)throw new IllegalArgumentException("Invalid Earth snapshot count");List<EarthView> worlds=new ArrayList<>();for(int i=0;i<size;i++)worlds.add(new EarthView(buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt()));return new Snapshot(earth,count,phase,remaining,duration,paused,ending,visible,damaged,worlds);});
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
