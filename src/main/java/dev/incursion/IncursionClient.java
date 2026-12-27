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
 static boolean jumpWasPressed;static long lastJump; static Snapshot state=null; static long received=0;static boolean effects=true;
 static java.nio.file.Path prefs(){return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("incursion_client.properties");}
 static void loadPrefs(){try{var p=new java.util.Properties();if(java.nio.file.Files.exists(prefs()))try(var in=java.nio.file.Files.newInputStream(prefs())){p.load(in);}effects=Boolean.parseBoolean(p.getProperty("effects","true"));}catch(java.io.IOException ignored){}}
 static void savePrefs(){try{var p=new java.util.Properties();p.setProperty("effects",Boolean.toString(effects));java.nio.file.Files.createDirectories(prefs().getParent());try(var out=java.nio.file.Files.newOutputStream(prefs())){p.store(out,"Incursion accessibility settings");}}catch(java.io.IOException ignored){}}
 static final ResourceLocation PLANET=ResourceLocation.fromNamespaceAndPath("incursion_mod","textures/gui/planet.png");
 @Override public void onInitializeClient(){
  loadPrefs();
  var mapKey=net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(new net.minecraft.client.KeyMapping("key.incursion_mod.map",com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_M,"key.categories.incursion_mod"));
  var actionKey=net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(new net.minecraft.client.KeyMapping("key.incursion_mod.actions",com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_I,"key.categories.incursion_mod"));
  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc->{while(mapKey.consumeClick())if(mc.player!=null)mc.setScreen(new IncursionMapScreen());while(actionKey.consumeClick())if(mc.player!=null&&state!=null)mc.player.connection.sendCommand("incursion");if(mc.player==null||mc.screen!=null){jumpWasPressed=false;lastJump=0;return;}boolean down=mc.options.keyJump.isDown();if(down&&!jumpWasPressed){long now=System.currentTimeMillis();boolean relic=mc.player.getMainHandItem().is(IncursionMod.MJOLNIR)||mc.player.getOffhandItem().is(IncursionMod.MJOLNIR)||mc.player.getMainHandItem().is(IncursionMod.STORMAXE)||mc.player.getOffhandItem().is(IncursionMod.STORMAXE);if(state!=null&&relic&&!mc.player.onGround()&&now-lastJump<=450){mc.player.connection.sendCommand("incursion flight");lastJump=0;}else lastJump=now;}jumpWasPressed=down;});
  net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((graphics,delta)->{Snapshot s=state;if(!effects||s==null||s.earth()<=0||s.duration()<=0||s.phase()!=Season.Phase.INCURSION_SECOND_HALF.ordinal())return;float progress=(float)Math.max(0,Math.min(1,1-s.remaining()/(double)s.duration()));if(progress>.8f){int alpha=(int)((progress-.8f)*120);graphics.fill(0,0,graphics.guiWidth(),graphics.guiHeight(),alpha<<24|0x50202a);}});
  net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(IncursionMod.SHIP_TYPE,ShipRenderer::new);
  net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(IncursionMod.RELIC_TYPE,net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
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
   for(int i=0;i<count;i++){int earthNumber=Integer.numberOfTrailingZeros(mask);mask&=mask-1;stack.pushPose();try{double azimuth=2*Math.PI*i/count+Math.PI*(s.earth()%7)/7;float distance=64;float altitude=i<3?26:44+(i%3)*7;stack.translate((float)(Math.sin(azimuth)*distance),altitude,(float)(Math.cos(azimuth)*distance));stack.mulPose(context.camera().rotation());float r=i<3?size/(1+i*.5f):size*.19f;float red=1,green=1,blue=1;if(effects&&p>.75f&&s.ending()!=Season.Ending.HARMONY.ordinal()){green=1-.45f*(p-.75f)*4;blue=1-.15f*(p-.75f)*4;}if((s.damagedEarthMask()&(1<<earthNumber))!=0){green*=.65f;blue*=.65f;}RenderSystem.setShaderColor(red,green,blue,1);Matrix4f mat=stack.last().pose();BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);b.addVertex(mat,-r,-r,0).setUv(0,1);b.addVertex(mat,r,-r,0).setUv(1,1);b.addVertex(mat,r,r,0).setUv(1,0);b.addVertex(mat,-r,r,0).setUv(0,0);BufferUploader.drawWithShader(b.buildOrThrow());}finally{stack.popPose();}}
   }finally{RenderSystem.setShaderColor(1,1,1,1);RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
  });
 }
}
