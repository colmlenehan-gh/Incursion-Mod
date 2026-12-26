package dev.incursion;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
public final class IncursionClient implements ClientModInitializer {
 static Snapshot state=null; static long received=0;
 static final ResourceLocation PLANET=ResourceLocation.fromNamespaceAndPath("incursion_mod","textures/gui/planet.png");
 @Override public void onInitializeClient(){
  ClientPlayNetworking.registerGlobalReceiver(Snapshot.TYPE,(payload,ctx)->ctx.client().execute(()->{state=payload;received=System.currentTimeMillis();}));
  ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->state=null);
  WorldRenderEvents.LAST.register(context->{
   Snapshot s=state;Minecraft mc=Minecraft.getInstance();if(s==null||mc.player==null||mc.level==null||s.earth()<=0||!mc.level.dimension().location().getNamespace().equals("incursion_mod")||!mc.level.dimension().location().getPath().startsWith("earth_"))return;
   if(s.phase()!=Season.Phase.INCURSION_FIRST_HALF.ordinal()&&s.phase()!=Season.Phase.INCURSION_SECOND_HALF.ordinal()&&s.phase()!=Season.Phase.MIDPOINT_EVENT.ordinal()&&s.ending()!=Season.Ending.HARMONY.ordinal())return;
   PoseStack stack=context.matrixStack();if(stack==null)return;
   long remain=Math.max(0,s.remaining()-(s.paused()?0:Math.min(2000,System.currentTimeMillis()-received)));
   float p=s.duration()>0?(float)Math.max(0,Math.min(1,1-remain/(double)s.duration())):0f;
   float size=1.5f+16f*p;if(s.ending()==Season.Ending.HARMONY.ordinal())size=3.0f;
   int mask=s.visibleEarthMask()&~(1<<(s.earth()-1));int count=Integer.bitCount(mask);if(count==0)return;
   RenderSystem.enableDepthTest();RenderSystem.depthMask(false);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();
   try{RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,PLANET);
   for(int i=0;i<count;i++){int earthNumber=Integer.numberOfTrailingZeros(mask);mask&=mask-1;stack.pushPose();try{double azimuth=2*Math.PI*i/count+Math.PI*(s.earth()%7)/7;float distance=64;float altitude=i<3?26:44+(i%3)*7;stack.translate((float)(Math.sin(azimuth)*distance),altitude,(float)(Math.cos(azimuth)*distance));stack.mulPose(context.camera().rotation());float r=i<3?size/(1+i*.5f):size*.19f;float red=1,green=1,blue=1;if(p>.75f&&s.ending()!=Season.Ending.HARMONY.ordinal()){green=1-.45f*(p-.75f)*4;blue=1-.15f*(p-.75f)*4;}if((s.damagedEarthMask()&(1<<earthNumber))!=0){green*=.65f;blue*=.65f;}RenderSystem.setShaderColor(red,green,blue,1);Matrix4f mat=stack.last().pose();BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);b.addVertex(mat,-r,-r,0).setUv(0,1);b.addVertex(mat,r,-r,0).setUv(1,1);b.addVertex(mat,r,r,0).setUv(1,0);b.addVertex(mat,-r,r,0).setUv(0,0);BufferUploader.drawWithShader(b.buildOrThrow());}finally{stack.popPose();}}
   }finally{RenderSystem.setShaderColor(1,1,1,1);RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
  });
 }
}
