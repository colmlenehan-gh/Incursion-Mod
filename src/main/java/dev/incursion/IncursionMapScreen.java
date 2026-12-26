package dev.incursion;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Real client-side map; reads only the server's public snapshot, sends no gameplay commands. */
final class IncursionMapScreen extends Screen {
 private static final int[] COLOURS={0xff5eb98b,0xffd69a58,0xff589aba,0xff8fbd62,0xff97cbe0,0xffb594d9};
 private static final String[] THEME_KEYS={"green","cinder","tidal","grove","frost","forge"};
 IncursionMapScreen(){super(Component.translatable("screen.incursion_mod.map"));}
 @Override protected void init(){
  addRenderableWidget(Button.builder(Component.translatable("gui.incursion_mod.effects",IncursionClient.effects?"ON":"OFF"),b->{IncursionClient.effects=!IncursionClient.effects;IncursionClient.savePrefs();b.setMessage(Component.translatable("gui.incursion_mod.effects",IncursionClient.effects?"ON":"OFF"));}).bounds(width/2-104,height-29,100,20).build());
  addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width/2+4,height-29,100,20).build());
 }
 @Override public boolean isPauseScreen(){return false;}
 @Override public void render(GuiGraphics g,int mx,int my,float delta){
  g.fill(0,0,width,height,0xf00c1220);g.fill(8,8,width-8,height-36,0xff1a2539);
  g.drawCenteredString(font,title,width/2,14,0xffd9ebff);
  Snapshot s=IncursionClient.state;
  if(s==null){g.drawCenteredString(font,Component.translatable("gui.incursion_mod.no_data"),width/2,height/2,0xffc7cfdf);super.render(g,mx,my,delta);return;}
  String phase=Season.Phase.values()[Math.max(0,Math.min(Season.Phase.values().length-1,s.phase()))].name().replace('_',' ');
  long sec=Math.max(0,s.remaining()-(s.paused()?0:Math.min(2000,System.currentTimeMillis()-IncursionClient.received)))/1000;
  g.drawCenteredString(font,Component.literal(phase+" • "+String.format("%dd %02d:%02d:%02d",sec/86400,(sec/3600)%24,(sec/60)%60,sec%60)+(s.paused()?" • PAUSED":"")),width/2,27,0xffa6c4df);
  int cols=width>=460?3:2,rows=(s.worlds().size()+cols-1)/cols;int cellW=Math.max(92,(width-24)/cols),cellH=Math.max(20,Math.min(36,(height-79)/Math.max(1,rows)));
  int i=0;for(Snapshot.EarthView e:s.worlds()){
   int x=12+(i%cols)*cellW,y=43+(i/cols)*cellH;i++;if(y+cellH>height-36)break;
   int color=COLOURS[Math.floorMod(e.theme(),COLOURS.length)];int state=Math.max(0,Math.min(Season.EarthStatus.values().length-1,e.status()));
   g.fill(x,y,x+cellW-3,y+cellH-2,e.number()==s.earth()?0xff29405b:0xff202c42);g.fill(x,y,x+3,y+cellH-2,color);
   g.drawString(font,"Earth-"+e.name()+" #"+e.number(),x+6,y+3,0xffe6f1ff,false);
   if(cellH>=29)g.drawString(font,Component.translatable("theme.incursion_mod."+THEME_KEYS[Math.floorMod(e.theme(),6)]),x+6,y+13,color,false);
   g.drawString(font,Season.EarthStatus.values()[state].name()+" • "+e.population(),x+6,y+cellH-12,0xffa9b5c7,false);
  }
  super.render(g,mx,my,delta);
 }
}
