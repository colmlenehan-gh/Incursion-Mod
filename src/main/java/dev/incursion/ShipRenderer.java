package dev.incursion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

/** Original block-built spacecraft silhouette, using vanilla material references and mod block art. */
public final class ShipRenderer extends EntityRenderer<ShipEntity>{
 public ShipRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=1.5f;}
 private void part(PoseStack pose,MultiBufferSource buffers,int light,net.minecraft.world.level.block.Block block,float x,float y,float z,float sx,float sy,float sz){
  pose.pushPose();pose.translate(x,y,z);pose.scale(sx,sy,sz);Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);pose.popPose();
 }
 @Override public void render(ShipEntity ship,float yaw,float tickDelta,PoseStack pose,MultiBufferSource buffers,int light){
  part(pose,buffers,light,IncursionMod.SHIP_DOCK,-1.45f,0,-.8f,2.9f,.65f,1.8f);
  part(pose,buffers,light,Blocks.SMOOTH_QUARTZ,-.85f,.65f,-.5f,1.7f,.65f,1.35f);
  part(pose,buffers,light,Blocks.LIGHT_BLUE_STAINED_GLASS,-.6f,.87f,.1f,1.2f,.5f,.85f);
  part(pose,buffers,light,Blocks.POLISHED_DEEPSLATE,-1.8f,.1f,-.75f,.5f,.5f,1.4f);
  part(pose,buffers,light,Blocks.POLISHED_DEEPSLATE,1.3f,.1f,-.75f,.5f,.5f,1.4f);
  super.render(ship,yaw,tickDelta,pose,buffers,light);
 }
 @Override public ResourceLocation getTextureLocation(ShipEntity entity){return ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");}
}
