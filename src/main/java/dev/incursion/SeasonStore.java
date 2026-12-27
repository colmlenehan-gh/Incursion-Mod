package dev.incursion;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import org.slf4j.Logger;
public final class SeasonStore {
 static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 final Path path; final Logger logger;
 SeasonStore(Path path,Logger logger){this.path=path;this.logger=logger;}
 Season load(){if(!Files.exists(path))return new Season();try{Season s=GSON.fromJson(Files.readString(path),Season.class);if(s==null||s.schema!=1)throw new IOException("Unknown schema");s.config.validate();return s;}catch(Exception e){throw new IllegalStateException("Incursion data is invalid; refusing to overwrite: "+path,e);}}
 void save(Season s){try{Files.createDirectories(path.getParent());Path tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(s),StandardCharsets.UTF_8);try{Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}}catch(IOException e){logger.error("Incursion save failed",e);throw new IllegalStateException("Incursion save failed",e);}}
 static Season.Config config(Path path){try{if(Files.exists(path)){Season.Config c=GSON.fromJson(Files.readString(path),Season.Config.class);c.validate();return c;}Season.Config c=Season.Config.actionDefaults();Files.createDirectories(path.getParent());Files.writeString(path,GSON.toJson(c));return c;}catch(Exception e){throw new IllegalStateException("Invalid Incursion configuration",e);}}

 static void saveConfig(Path path,Season.Config config){try{config.validate();String value=GSON.toJson(config);if(Files.exists(path)&&Files.readString(path).equals(value))return;Files.createDirectories(path.getParent());Path temp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(temp,value,StandardCharsets.UTF_8);try{Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}}catch(IOException e){throw new IllegalStateException("Incursion configuration save failed",e);}}

 /** State snapshots are deliberately separate from Minecraft chunk saves. */
 String snapshot(Season s){try{Path dir=path.getParent().resolve("incursion-snapshots");Files.createDirectories(dir);String filename="season-"+System.currentTimeMillis()+"-"+java.util.UUID.randomUUID().toString().substring(0,8)+".json";Path target=dir.resolve(filename);Files.writeString(target,GSON.toJson(s),StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);return filename;}catch(IOException e){throw new IllegalStateException("Incursion snapshot failed",e);}}
 Season readSnapshot(String name){if(!name.matches("season-[0-9]+-[a-f0-9]{8}[.]json"))throw new IllegalArgumentException("Invalid snapshot filename");try{Path target=path.getParent().resolve("incursion-snapshots").resolve(name);Season s=GSON.fromJson(Files.readString(target),Season.class);if(s==null||s.schema!=1)throw new IOException("Unknown snapshot schema");s.config.validate();return s;}catch(Exception e){throw new IllegalArgumentException("Cannot read validated snapshot",e);}}
}
