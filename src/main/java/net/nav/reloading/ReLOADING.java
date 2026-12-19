package net.nav.reloading;

import net.minecraft.world.dimension.DimensionType;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.DeathScreen;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import com.mojang.datafixers.util.Pair;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import io.netty.channel.DefaultChannelId;
import io.netty.channel.EventLoopGroup;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.WeakHashMap;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.BitmapFont;
import net.minecraft.client.font.BlankFont;
import net.minecraft.client.font.BuiltinEmptyGlyph;
import net.minecraft.client.font.Font;
import net.minecraft.client.font.FontFilterType;
import net.minecraft.client.font.FontManager;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.SpaceFont;
import net.minecraft.client.font.TrueTypeFont;
import net.minecraft.client.font.UnihexFont;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderStage;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.ReconfiguringScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.world.WorldCreator;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.WorldLoadingState;
import net.minecraft.client.render.BuiltChunkStorage;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.entity.EntityRenderers;
import net.minecraft.client.resource.ResourceIndex;
import net.minecraft.client.resource.SplashTextResourceSupplier;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.sound.OggAudioStream;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GuiAtlasManager;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteLoader;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.GeneratorOptionsHolder;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.encryption.NetworkEncryptionUtils;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.LifecycledResourceManagerImpl;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourceReload;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.server.DataPackContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.SaveLoading;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.JigsawJunction;
import net.minecraft.structure.StructureSet;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.collection.PackedIntegerArray;
import net.minecraft.util.collection.PaletteStorage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.DummyProfiler;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.StructureWeightSampler;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.storage.ChunkCompressionFormat;
import net.nav.reloading.mixin.Mixins.BiomeParametersAccess;
import net.nav.reloading.mixin.Mixins.LocalClientGroupAccess;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.SOFTHRTF;
import org.lwjgl.openal.SOFTOutputLimiter;
import org.lwjgl.openal.SOFTReopenDevice;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.FunctionProvider;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.util.Annotations;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

public final class ReLOADING {
	public static final Logger LOG = LoggerFactory.getLogger("reLOADING");
	static boolean sameInstances(List<?> a, List<?> b) {
		if (a.size() != b.size()) return false;
		for (int index = 0; index < a.size(); index++) if (a.get(index) != b.get(index)) return false;
		return true;
	}
	public final static class AfterMenu {
		private static final Queue<Runnable> WAITING = new ArrayDeque<>();
		private static boolean open, running;
		public static synchronized void run(Runnable task) {
			WAITING.add(task);
			if (open) runWaiting();
		}
		public static synchronized void open() {
			if (open) return;
			open = true;
			runWaiting();
		}
		private static void runWaiting() {
			if (running || WAITING.isEmpty()) return;
			running = true;
			Thread.ofPlatform().name("reLOADING-after-menu").daemon().priority(Thread.MIN_PRIORITY).start(AfterMenu::work);
		}
		private static void work() {
			while (true) {
				Runnable task;
				synchronized (AfterMenu.class) {
					task = WAITING.poll();
					if (task == null) {running = false; return;}
				}
				try {task.run();}
				catch (Throwable failure) {
					if (failure instanceof VirtualMachineError fatal) throw fatal;
				}
			}
		}
	}
	public final static class ApplyFrames {
		private static int depth;
		private static int atomicDepth;
		private static long lastFrame;
		private static long checkpointDelay = 33_333_333L;
		private static boolean failed;
		public static boolean presenting;
		private static boolean firstFrameAttempted;
		public static void reset() {failed = false; checkpointDelay = 33_333_333L;}
		public static void run(Runnable task) {
			if (depth++ == 0) lastFrame = System.nanoTime();
			try {task.run();}
			finally {depth--;}
		}
		public static Executor executor(Executor executor) {
			return task -> executor.execute(() -> {
				if (RenderSystem.isOnRenderThread()) run(task);
				else task.run();
			});
		}
		public static <K, V> BiConsumer<K, V> boundary(BiConsumer<K, V> action) {
			return (key, value) -> {
				if (!RenderSystem.isOnRenderThread()) {action.accept(key, value); return;}
				atomicDepth++;
				try {action.accept(key, value);}
				finally {atomicDepth--;}
				checkpoint();
			};
		}
		public static void resourceCheckpoint() {if (atomicDepth == 0) checkpoint();}
		public static void checkpoint() {
			if (depth == 0 || presenting || failed || !RenderSystem.isOnRenderThread() || System.nanoTime() - lastFrame < checkpointDelay) return;
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null || client.gameRenderer == null || client.getWindow() == null || client.getWindow().getHandle() == 0 || client.skipGameRender) return;
			presenting = true;
			long drawingStart = System.nanoTime();
			try {present(client);}
			catch (RuntimeException | LinkageError failure) {
				failed = true;
				LOG.warn("[reLOADING] Cannot draw a frame during the reload, continuing without extra frames", failure);
			}
			finally {
				lastFrame = System.nanoTime();
				checkpointDelay = Math.clamp((lastFrame - drawingStart) * 9, 33_333_333L, 100_000_000L);
				presenting = false;
			}
		}
		public static void presentFirstMenu(MinecraftClient client) {
			if (firstFrameAttempted || presenting || !EarlyStartup.needsFirstMenuFrame(client) || client.world != null || client.getOverlay() != null || !(client.currentScreen instanceof EarlyStartup.MenuInputLock)) return;
			Runnable swap = () -> GLFW.glfwSwapBuffers(client.getWindow().getHandle());
			firstFrameAttempted = true;
			presenting = true;
			Matrix4fStack modelView = null;
			try {
				modelView = (Matrix4fStack)RenderSystem.getModelViewStack().clone();
				RenderSystem.setShaderFogStart(Float.MAX_VALUE);
				withRenderSystemState(() -> draw(client, swap));
				EarlyStartup.menuPresented();
			} catch (CloneNotSupportedException | RuntimeException | LinkageError failure) {
				LOG.warn("[reLOADING] Cannot show the menu early, continuing normally", failure);
			} finally {
				try {if (modelView != null) restoreModelView(modelView);}
				finally {presenting = false;}
			}
		}
		private static void restoreModelView(Matrix4fStack saved) {
			ArrayDeque<Matrix4f> frames = new ArrayDeque<>();
			frames.push(new Matrix4f(saved));
			while (true) {
				try {saved.popMatrix();}
				catch (IllegalStateException ignored) {break;}
				frames.push(new Matrix4f(saved));
			}
			Matrix4fStack target = RenderSystem.getModelViewStack().clear();
			while (!frames.isEmpty()) {
				target.set(frames.pop());
				if (!frames.isEmpty()) target.pushMatrix();
			}
			RenderSystem.applyModelViewMatrix();
		}
		private static void present(MinecraftClient client) {
			withState(() -> draw(client, () -> client.getWindow().swapBuffers()));
		}
		private static void draw(MinecraftClient client, Runnable swap) {
			client.getFramebuffer().beginWrite(true);
			RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
			client.mouse.tick();
			client.gameRenderer.render(client.getRenderTickCounter(), client.isFinishedLoading() && !EarlyStartup.pending());
			client.getFramebuffer().endWrite();
			client.getFramebuffer().draw(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight());
			swap.run();
		}
		private static void withState(Runnable drawing) {
			int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
			int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
			int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
			int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
			boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), blend = GL11.glIsEnabled(GL11.GL_BLEND);
			boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
			boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
			int depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
			int srcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB), dstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
			int srcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA), dstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
			int[] colorMask = new int[4]; GL11.glGetIntegerv(GL11.GL_COLOR_WRITEMASK, colorMask);
			int[] viewport = new int[4]; GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
			int[] scissorBox = new int[4]; GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, scissorBox);
			try {withRenderSystemState(drawing);}
			finally {
				GlStateManager._glUseProgram(program);
				if (depthTest) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
				if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
				if (cull) RenderSystem.enableCull(); else RenderSystem.disableCull();
				RenderSystem.colorMask(colorMask[0] != 0, colorMask[1] != 0, colorMask[2] != 0, colorMask[3] != 0);
				RenderSystem.depthMask(depthWrite);
				RenderSystem.depthFunc(depthFunc);
				RenderSystem.blendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
				if (scissor) RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
				else RenderSystem.disableScissor();
				RenderSystem.activeTexture(active);
				GlStateManager._bindTexture(texture == 0 || GL11.glIsTexture(texture) ? texture : 0);
				GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw == 0 || GL30.glIsFramebuffer(draw) ? draw : 0);
				GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read == 0 || GL30.glIsFramebuffer(read) ? read : 0);
				RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
			}
		}
		private static void withRenderSystemState(Runnable drawing) {
			Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
			var sorting = RenderSystem.getVertexSorting();
			Matrix4f textureMatrix = new Matrix4f(RenderSystem.getTextureMatrix());
			ShaderProgram shader = RenderSystem.getShader();
			int[] shaderTextures = new int[12];
			for (int index = 0; index < shaderTextures.length; index++) shaderTextures[index] = RenderSystem.getShaderTexture(index);
			float[] color = RenderSystem.getShaderColor().clone();
			try {drawing.run();}
			finally {
				RenderSystem.setProjectionMatrix(projection, sorting);
				RenderSystem.setTextureMatrix(textureMatrix);
				RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
				RenderSystem.setShader(() -> shader);
				for (int index = 0; index < shaderTextures.length; index++) RenderSystem.setShaderTexture(index, shaderTextures[index]);
			}
		}
	}
	public final static class AtlasReuse {
		public interface State {
			Baseline reloading$baseline();
			void reloading$baseline(Baseline baseline);
		}
		public record Baseline(Identifier definition, int mipLevel, List<ResourceMetadataReader<?>> readers, List<TrackedResources.Probe> probes, SpriteLoader.StitchResult sprites) {}
		public static final Map<Identifier, SpriteAtlasTexture> ATLASES = new ConcurrentHashMap<>();
		public static final Set<Identifier> SHARED = ConcurrentHashMap.newKeySet();
		public static final Map<SpriteLoader.StitchResult, Baseline> PENDING = Collections.synchronizedMap(new IdentityHashMap<>());
		public static final Map<SpriteLoader.StitchResult, SpriteAtlasTexture> REUSED = Collections.synchronizedMap(new IdentityHashMap<>());
		public static void finish(boolean success) {
			if (!success) ATLASES.values().forEach(atlas -> ((State)atlas).reloading$baseline(null));
			PENDING.clear(); REUSED.clear(); TrackedResources.clearCaches();
		}
	}
	public final static class BackgroundSaves {
		public interface ServerAccess {LevelStorage.Session reloading$session(); void reloading$setRunning(boolean running);}
		public interface SessionAccess {boolean reloading$lockValid(); Path reloading$path();}
		public interface ClientAccess {void reloading$render(boolean tick);}
		public static final class Saving {
			public final IntegratedServer server;
			public final LevelStorage.Session session;
			public final Path path;
			public final long started = System.nanoTime();
			public volatile boolean deleted;
			Saving(IntegratedServer server, LevelStorage.Session session, Path path) {
				this.server = server;
				this.session = session;
				this.path = path;
			}
			public String elapsed() {
				long seconds = Math.round((System.nanoTime() - started) / 1.0e9);
				return seconds < 60 ? seconds + "s" : seconds / 60 + "min " + seconds % 60 + "s";
			}
		}
		private static final Map<IntegratedServer, Saving> BY_SERVER = new ConcurrentHashMap<>();
		private static final Map<LevelStorage.Session, Saving> BY_SESSION = new ConcurrentHashMap<>();
		private static final Map<Path, Saving> BY_PATH = new ConcurrentHashMap<>();
		private static final Map<LevelStorage.Session, Integer> BORROWED = new IdentityHashMap<>();
		static Path key(Path path) {return path.toAbsolutePath().normalize();}
		public static void detach(IntegratedServer server) {
			LevelStorage.Session session = ((ServerAccess)server).reloading$session();
			Saving saving = new Saving(server, session, key(((SessionAccess)session).reloading$path()));
			BY_SERVER.put(server, saving);
			BY_SESSION.put(session, saving);
			BY_PATH.put(saving.path, saving);
		}
		public static void finished(IntegratedServer server) {
			Saving saving = BY_SERVER.get(server);
			if (saving == null) return;
			if (saving.deleted) deleteLeftovers(saving.path);
			BY_SERVER.remove(server);
			BY_SESSION.remove(saving.session, saving);
			BY_PATH.remove(saving.path, saving);
		}
		private static void deleteLeftovers(Path world) {
			if (Files.exists(world.resolve("level.dat"))) return;
			try {FileUtils.deleteDirectory(world.toFile());}
			catch (IOException | RuntimeException failure) {LOG.warn("[reLOADING] Cannot remove what is left of the deleted world {}", world, failure);}
		}
		public static boolean isActive() {return !BY_SERVER.isEmpty();}
		public static Collection<IntegratedServer> servers() {return List.copyOf(BY_SERVER.keySet());}
		public static Optional<IntegratedServer> saving(LevelStorage.Session session) {
			Saving saving = BY_SESSION.get(session);
			return saving == null ? Optional.empty() : Optional.of(saving.server);
		}
		public static Optional<IntegratedServer> saving(Path path) {
			return Optional.ofNullable(find(path)).map(saving -> saving.server);
		}
		public static @Nullable Saving find(Path path) {return BY_PATH.isEmpty() ? null : BY_PATH.get(key(path));}
		public static boolean isDeleted(MinecraftServer server) {
			Saving saving = BY_SERVER.get(server);
			return saving != null && saving.deleted;
		}
		public static boolean isDeleted(LevelStorage.Session session) {
			Saving saving = BY_SESSION.get(session);
			return saving != null && saving.deleted;
		}
		public static void markDeleted(LevelStorage.Session session) {
			Saving saving = BY_SESSION.get(session);
			if (saving != null) saving.deleted = true;
		}
		public static Optional<LevelStorage.Session> borrow(Path path) {
			Saving saving = find(path);
			if (saving == null) return Optional.empty();
			synchronized (saving.session) {
				if (!((SessionAccess)saving.session).reloading$lockValid()) return Optional.empty();
				synchronized (BORROWED) {BORROWED.merge(saving.session, 1, Integer::sum);}
				return Optional.of(saving.session);
			}
		}
		public static boolean releaseLock(LevelStorage.Session session) {
			synchronized (BORROWED) {
				if (!BORROWED.containsKey(session)) return true;
				BORROWED.computeIfPresent(session, (key, count) -> count > 1 ? count - 1 : null);
				return false;
			}
		}
		public static void await(IntegratedServer server) {await(List.of(server), null);}
		public static void await(IntegratedServer server, @Nullable CallbackInfo cancellable) {await(List.of(server), cancellable);}
		public static void awaitAll() {await(servers(), null);}
		public static void await(Collection<IntegratedServer> servers, @Nullable CallbackInfo cancellable) {
			if (servers.isEmpty()) return;
			MinecraftClient client = MinecraftClient.getInstance();
			if (!client.isOnThread()) {
				for (IntegratedServer server : servers) {
					if (Thread.currentThread() == server.getThread())
						throw new IllegalStateException("A saving world cannot wait for itself");
				}
				client.submit(() -> await(servers, null)).join();
				return;
			}
			servers.forEach(server -> server.getThread().setPriority(Thread.MAX_PRIORITY));
			Thread.yield();
			String names = String.join("\" & \"", servers.stream().map(server -> server.getSaveProperties().getLevelName()).toList());
			Text message = Text.literal("Waiting for \"" + names + "\" to finish saving...");
			Screen previous = client.currentScreen;
			try {
				client.setScreen(new SaveWaitScreen(message, cancellable));
				while (servers.stream().anyMatch(BackgroundSaves::stillSaving) && (cancellable == null || !cancellable.isCancelled())) ((ClientAccess)client).reloading$render(false);
			} finally {
				client.setScreenAndRender(previous);
			}
		}
		private static boolean stillSaving(IntegratedServer server) {
			if (!BY_SERVER.containsKey(server)) return false;
			if (server.getThread().isAlive()) return true;
			LOG.warn("[reLOADING] The world \"{}\" stopped unexpectedly while saving", server.getSaveProperties().getLevelName());
			finished(server);
			return false;
		}
		public static void exit() {
			stopAll();
			try {
				awaitAll();
			} catch (Throwable failure) {
				LOG.error("[reLOADING] Cannot wait for worlds saving in the background, waiting for each one directly", failure);
				joinAll();
			}
		}
		public static void shutdown() {stopAll(); joinAll();}
		private static void stopAll() {
			for (IntegratedServer server : servers()) {
				try {((ServerAccess)server).reloading$setRunning(false);}
				catch (Throwable failure) {LOG.error("[reLOADING] Cannot stop the world \"{}\"", server.getSaveProperties().getLevelName(), failure);}
			}
		}
		private static void joinAll() {
			for (IntegratedServer server : servers()) {
				try {server.getThread().join();}
				catch (Throwable failure) {LOG.error("[reLOADING] Cannot wait for the world \"{}\" to finish saving", server.getSaveProperties().getLevelName(), failure);}
			}
		}
	}
	public final static class BiomeBlend {
		private static final int BITS = 13;
		private static final int SIZE = 1 << BITS;
		public static final class Table {
			private final long[] keys = new long[SIZE];
			private final int[] stamps = new int[SIZE];
			private final Object[] values = new Object[SIZE];
			private int generation;
			private boolean active;
			public @Nullable Object get(long key) {
				int slot = slot(key);
				return stamps[slot] == generation && keys[slot] == key ? values[slot] : null;
			}
			public void put(long key, Object value) {
				int slot = slot(key);
				keys[slot] = key;
				values[slot] = value;
				stamps[slot] = generation;
			}
			private static int slot(long key) {return (int)((key * 0x9E3779B97F4A7C15L) >>> (64 - BITS));}
		}
		private static final ThreadLocal<Table> TABLES = ThreadLocal.withInitial(Table::new);
		public static void begin() {
			Table table = TABLES.get();
			table.active = true;
			if (++table.generation == 0) {
				Arrays.fill(table.stamps, 0);
				table.generation = 1;
			}
		}
		public static void end() {
			Table table = TABLES.get();
			table.active = false;
			Arrays.fill(table.values, null);
		}
		public static @Nullable Table active() {
			Table table = TABLES.get();
			return table.active ? table : null;
		}
	}
	public final static class BlockShapes {
		public static final Object LOCK = new Object();
		private static volatile Map<String, IntArrayList> lastTags;
		private static final ThreadLocal<Boolean> DETACHED = ThreadLocal.withInitial(() -> false);
		private static volatile CompletableFuture<Void> building = CompletableFuture.completedFuture(null);
		private static final AtomicReference<Runnable> DEFERRED = new AtomicReference<>();
		public static void detached(Runnable refresh) {
			DETACHED.set(true);
			try {refresh.run();}
			finally {DETACHED.set(false);}
		}
		public static void startDeferred() {
			Runnable build = DEFERRED.getAndSet(null);
			if (build == null) return;
			Thread.ofPlatform().name("reLOADING-block-shapes").daemon().priority(Thread.NORM_PRIORITY - 1).start(build);
		}
		public static void await() {
			CompletableFuture<Void> current = building;
			startDeferred();
			current.handle((unused, failure) -> null).join();
		}
		public static synchronized void refreshForServer(Runnable original) {
			await();
			lastTags = null;
			original.run();
		}
		public static synchronized void refresh(Runnable original) {
			await();
			StartupShapes.beforeFullRebuild();
			Map<String, IntArrayList> tags;
			try {tags = snapshot();}
			catch (RuntimeException failure) {
				lastTags = null;
				original.run();
				return;
			}
			if (tags.equals(lastTags)) return;
			lastTags = tags;
			if (DETACHED.get()) {
				CompletableFuture<Void> build = new CompletableFuture<>();
				DEFERRED.set(() -> {
					try {original.run(); build.complete(null);}
					catch (Throwable failure) {
						lastTags = null;
						LOG.warn("[reLOADING] Block shape cache build failed", failure);
						build.completeExceptionally(failure);
					}
				});
				building = build;
				return;
			}
			try {original.run();}
			catch (RuntimeException | Error failure) {lastTags = null; throw failure;}
		}
		private static Map<String, IntArrayList> snapshot() {
			Map<String, IntArrayList> tags = new HashMap<>();
			add(tags, "block/", Registries.BLOCK);
			add(tags, "fluid/", Registries.FLUID);
			return tags;
		}
		private static <T> void add(Map<String, IntArrayList> into, String prefix, Registry<T> registry) {
			registry.streamTagsAndEntries().forEach(pair -> {
				Identifier id = pair.getFirst().id();
				IntArrayList members = new IntArrayList(pair.getSecond().size());
				pair.getSecond().forEach(entry -> members.add(registry.getRawId(entry.value())));
				IntArrays.unstableSort(members.elements(), 0, members.size());
				into.put(prefix + id, members);
			});
		}
	}
	public final static class ChunkBuffers {
		public static boolean deferring;
	}
	public final static class CpuWork {
		private static final AtomicInteger NAMES = new AtomicInteger();
		private static final Set<Thread> THREADS = Collections.newSetFromMap(new WeakHashMap<>());
		private static volatile boolean boosted;
		public static final ForkJoinPool POOL = new ForkJoinPool(Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() - 2)), pool -> {
			ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool);
			thread.setName("reLOADING-worker-" + NAMES.getAndIncrement());
			thread.setContextClassLoader(CpuWork.class.getClassLoader());
			thread.setPriority(boosted ? Thread.NORM_PRIORITY : Thread.NORM_PRIORITY - 1);
			synchronized (THREADS) {THREADS.add(thread);}
			return thread;
		}, null, false);
		public static void boost(boolean on) {
			boosted = on;
			int priority = on ? Thread.NORM_PRIORITY : Thread.NORM_PRIORITY - 1;
			synchronized (THREADS) {for (Thread thread : THREADS) if (thread.isAlive()) thread.setPriority(priority);}
		}
		@SuppressWarnings("unchecked") public static <T> void forEach(Collection<T> values, Consumer<? super T> action) {
			Object[] entries = values.toArray();
			POOL.invoke(new Part(0, entries.length, Math.max(8, entries.length / (POOL.getParallelism() * 4)), (first, end) -> {
				for (int index = first; index < end; index++) action.accept((T)entries[index]);
			}));
		}
		@FunctionalInterface public interface Range {void run(int first, int end);}
		public static void split(int count, int batch, Range action) {
			Part all = new Part(0, count, batch, action);
			if (ForkJoinTask.inForkJoinPool()) all.invoke();
			else POOL.invoke(all);
		}
		private static final class Part extends RecursiveAction {
			private final int first, end, batch;
			private final Range action;
			Part(int first, int end, int batch, Range action) {this.first = first; this.end = end; this.batch = batch; this.action = action;}
			@Override protected void compute() {
				if (end - first <= batch) {action.run(first, end); return;}
				int middle = (first + end) >>> 1;
				Part left = new Part(first, middle, batch, action);
				left.fork();
				Throwable failure = null;
				try {new Part(middle, end, batch, action).compute();}
				catch (RuntimeException | Error problem) {failure = problem;}
				try {left.join();}
				catch (RuntimeException | Error problem) {
					if (failure == null) failure = problem;
					else if (failure != problem) failure.addSuppressed(problem);
				}
				if (failure instanceof RuntimeException problem) throw problem;
				if (failure instanceof Error problem) throw problem;
			}
		}
	}
	public final static class CreateWorldWarmup {
		private record Ready(Object options, DataPackContents contents, int refreshedAt) {}
		private record Warm(List<String> packs, CompletableFuture<Ready> ready, Gate gate) {}
		private static final class Gate {
			private final CompletableFuture<Void> refreshed = new CompletableFuture<>();
			private boolean cancelled, refreshing;
			synchronized boolean beginRefresh() {
				if (cancelled) return false;
				refreshing = true;
				return true;
			}
			void endRefresh() {refreshed.complete(null);}
			synchronized CompletableFuture<Void> cancel() {
				cancelled = true;
				return refreshing ? refreshed : CompletableFuture.completedFuture(null);
			}
		}
		private static final class Captured extends RuntimeException {
			final Warm warm;
			Captured(Warm warm) {super(null, null, false, false); this.warm = warm;}
		}
		private static final ThreadLocal<Boolean> CAPTURING = ThreadLocal.withInitial(() -> false);
		private static final ThreadLocal<Boolean> DEFERRING = ThreadLocal.withInitial(() -> false);
		private static final ExecutorService APPLY = Executors.newSingleThreadExecutor(task -> Thread.ofPlatform().name("reLOADING-world-data").daemon().unstarted(() -> {
			DEFERRING.set(true);
			task.run();
		}));
		private static final AtomicInteger REFRESHES = new AtomicInteger();
		private static final List<Thread> PREPARE_THREADS = new CopyOnWriteArrayList<>();
		public static final ExecutorService PREPARE = Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors() / 2), task -> {
			Thread thread = Thread.ofPlatform().name("reLOADING-world-data-" + PREPARE_THREADS.size()).daemon().priority(Thread.MIN_PRIORITY).unstarted(task);
			thread.setContextClassLoader(CreateWorldWarmup.class.getClassLoader());
			PREPARE_THREADS.add(thread);
			return thread;
		});
		private static void raisePriority() {for (Thread thread : PREPARE_THREADS) thread.setPriority(Thread.NORM_PRIORITY);}
		private static void lowerPriority() {for (Thread thread : PREPARE_THREADS) thread.setPriority(Thread.MIN_PRIORITY);}
		private static volatile DataPackContents deferred;
		private static volatile CompletableFuture<Warm> pending;
		private static volatile boolean disabled;
		public static void worldList(MinecraftClient client) {
			forgetScreen();
			start(client);
		}
		private static void start(MinecraftClient client) {
			if (disabled || pending != null || EarlyStartup.pendingEntry != null || client.world != null || BackgroundSaves.isActive() || !(EarlyStartup.MENU_PRESENTED.isDone() || EarlyStartup.completion.isDone())) return;
			CompletableFuture<Warm> result = new CompletableFuture<>();
			pending = result;
			Thread thread = Thread.ofPlatform().name("reLOADING-create-world").daemon().priority(Thread.NORM_PRIORITY - 1).unstarted(() -> capture(client, result));
			thread.setContextClassLoader(CreateWorldWarmup.class.getClassLoader());
			thread.start();
		}
		private static void capture(MinecraftClient client, CompletableFuture<Warm> result) {
			CAPTURING.set(true);
			try {
				CreateWorldScreen.create(client, null);
				disabled = true;
			} catch (Captured done) {
				result.complete(done.warm);
			} catch (Throwable failure) {
				disabled = true;
				LOG.warn("[reLOADING] World creation is not prepared: its preparation failed", failure);
			} finally {
				result.complete(null);
			}
		}
		private static boolean editingSeed(CreateWorldScreen screen) {
			Element focused = screen.getFocused();
			while (focused instanceof ParentElement parent && parent.getFocused() != null) focused = parent.getFocused();
			if (!(focused instanceof TextFieldWidget field)) return false;
			if (field.getMessage().getContent() instanceof TranslatableTextContent text && "selectWorld.enterSeed".equals(text.getKey())) return true;
			String seed = screen.getWorldCreator().getSeed();
			return !seed.isEmpty() && seed.equals(field.getText());
		}
		public static boolean capturing() {return CAPTURING.get();}
		public static CompletableFuture<?> load(SaveLoading.ServerConfig config, Function<Executor, CompletableFuture<?>> start, Executor vanillaApply) {
			List<String> packs = List.copyOf(config.dataPacks().manager().getEnabledIds());
			if (capturing()) {
				deferred = null;
				Gate gate = new Gate();
				lowerPriority();
				CompletableFuture<?> loading = start.apply(APPLY);
				throw new Captured(new Warm(packs, loading.thenApply(options -> {
					DataPackContents contents = deferred;
					deferred = null;
					if (!gate.beginRefresh()) throw new CancellationException();
					try {BlockShapes.detached(contents::refresh);}
					finally {gate.endRefresh();}
					return new Ready(options, contents, REFRESHES.get());
				}), gate));
			}
			Warm warm = take();
			if (warm != null && warm.packs().equals(packs)) {
				try {
					if (!warm.ready().isDone()) raisePriority();
					Ready ready = warm.ready().join();
					if (ready.refreshedAt() != REFRESHES.get()) ready.contents().refresh();
					return CompletableFuture.completedFuture(ready.options());
				} catch (Exception failure) {
					LOG.warn("[reLOADING] Cannot use the prepared Create World screen, loading data packs normally", failure);
				}
			}
			return start.apply(vanillaApply);
		}
		private static Warm take() {
			CompletableFuture<Warm> current = pending;
			pending = null;
			return current == null ? null : current.join();
		}
		private record Choice(GeneratorOptionsHolder holder, ChunkGenerator generator, long seed) {
			Choice(GeneratorOptionsHolder holder, long seed) {this(holder, holder.selectedDimensions().getChunkGenerator(), seed);}
			@Override public boolean equals(Object other) {return other instanceof Choice choice && choice.generator == generator && choice.seed == seed;}
			@Override public int hashCode() {return System.identityHashCode(generator) * 31 + Long.hashCode(seed);}
		}
		private static volatile Choice precomputed;
		private static Choice applied;
		private static Screen shown;
		private static int shownFrames;
		public static void createScreen(CreateWorldScreen screen) {
			if (screen != shown) {shown = screen; shownFrames = 0;}
			if (++shownFrames < 2) return;
			BlockShapes.startDeferred();
			Choice choice;
			try {
				WorldCreator creator = screen.getWorldCreator();
				GeneratorOptionsHolder holder = creator.getGeneratorOptionsHolder();
				choice = new Choice(holder, GeneratorOptions.parseSeed(creator.getSeed()).orElse(holder.generatorOptions().getSeed()));
			} catch (RuntimeException failure) {
				return;
			}
			if (choice.equals(applied) || (applied != null && editingSeed(screen))) return;
			applied = choice;
			WorldgenWarmup.start(choice.holder(), choice.generator(), choice.seed());
			if (!choice.equals(precomputed)) precompute(choice);
		}
		private static void precompute(Choice choice) {
			precomputed = choice;
			Thread.ofPlatform().name("reLOADING-strongholds").daemon().start(() -> StrongholdPrecompute.start(choice.holder(), choice.seed()));
		}
		private static void forgetScreen() {
			shown = null;
			if (applied == null && precomputed == null) return;
			applied = precomputed = null;
			StrongholdPrecompute.discard();
		}
		public static void title(MinecraftClient client) {
			forgetScreen();
			if (EarlyStartup.completion.isDone()) start(client);
		}
		public static void settle() {
			WorldgenWarmup.stop();
			CompletableFuture<Warm> current = pending;
			pending = null;
			if (current != null) {
				if (current.isDone()) {
					Warm warm = current.getNow(null);
					if (warm != null) warm.gate().cancel().join();
				} else {
					current.thenAccept(warm -> {if (warm != null) warm.gate().cancel();});
				}
			}
			BlockShapes.await();
			forgetScreen();
			StrongholdPrecompute.discard();
		}
		public static void settleForCreation() {
			WorldgenWarmup.stop();
			Warm warm = take();
			if (warm != null) warm.ready().handle((ready, failure) -> null).join();
			forgetScreen();
			StrongholdPrecompute.discard();
		}
		public static void refreshed() {REFRESHES.incrementAndGet();}
		public static boolean defer(DataPackContents contents) {
			if (!DEFERRING.get()) return false;
			deferred = contents;
			return true;
		}
	}
	public final static class DataFixerStart {
		public static CompletableFuture<?> start(Supplier<CompletableFuture<?>> optimize) {
			if (Runtime.getRuntime().availableProcessors() < 4) return optimize.get();
			try {
				ClassLoader loader = DataFixerStart.class.getClassLoader();
				for (Class<?> type : new Class<?>[]{Util.class, MathHelper.class, NbtOps.class, StringNbtReader.class}) Class.forName(type.getName(), true, loader);
			} catch (ClassNotFoundException | LinkageError ignored) {
				return optimize.get();
			}
			CompletableFuture<Object> result = new CompletableFuture<>();
			Thread.ofPlatform().name("reLOADING-datafixer").daemon().start(() -> {
				try {
					CompletableFuture<?> optimized = optimize.get();
					optimized.whenComplete((value, failure) -> {
						if (failure != null) result.completeExceptionally(failure);
						else result.complete(value);
					});
				} catch (Throwable failure) {
					LOG.error("[reLOADING] Building the data fixer schemas failed", failure);
					result.completeExceptionally(failure);
					if (failure instanceof VirtualMachineError fatal) throw fatal;
				}
			});
			return result;
		}
	}
	public final static class DeferredTextures {
		private record Pending(TextureManager manager, AbstractTexture texture) {}
		private static final Map<Identifier, Pending> PENDING = new LinkedHashMap<>();
		public static void add(TextureManager manager, Identifier id, AbstractTexture texture) {
			PENDING.put(id, new Pending(manager, texture));
		}
		public static void flush(MinecraftClient client) {
			Map<Identifier, Pending> pending = new LinkedHashMap<>(PENDING);
			PENDING.clear();
			pending.forEach((id, entry) -> {
				if (entry.manager().getOrDefault(id, null) != entry.texture()) return;
				try {entry.texture().registerTexture(entry.manager(), client.getResourceManager(), id, client);}
				catch (RuntimeException failure) {LOG.warn("[reLOADING] Cannot reload {} after leaving the world", id, failure);}
			});
		}
	}
	public final static class EarlyStartup {
		public interface MenuInputLock {boolean reloading$inputLocked();}
		public interface Layer {ImmutableList<RenderPhase> reloading$phases();}
		public interface Phases {ImmutableList<RenderPhase> reloading$phases();}
		public interface Program {Optional<Supplier<ShaderProgram>> reloading$supplier();}
		public static boolean menuUnready() {return started && !menuReady;}
		public static boolean missingProgram(RenderLayer layer) {
			if (!menuUnready() || !(layer instanceof Layer access)) return false;
			for (RenderPhase phase : access.reloading$phases()) {
				if (phase instanceof Program program) {
					Optional<Supplier<ShaderProgram>> supplier = program.reloading$supplier();
					return supplier.isPresent() && supplier.get().get() == null;
				}
			}
			return false;
		}
		public static boolean menuStable() {return MinimalMenuUi.ready || menuReady;}
		public static boolean opening;
		public static boolean constructed;
		public static volatile boolean menuReady;
		public static volatile boolean guiReady;
		public static boolean started;
		private static boolean attempted;
		public static CompletableFuture<?> completion = CompletableFuture.completedFuture(null);
		private static Runnable open;
		private static Runnable pendingEntry;
		public static String pendingWorld;
		private static Screen entryScreen;
		private static int readyAssets;
		static int menuBit(ResourceReloader listener) {
			return listener instanceof LanguageManager ? 1 : listener instanceof TextureManager ? 2 : listener instanceof FontManager ? 4 : listener instanceof SplashTextResourceSupplier ? 8 : listener instanceof GuiAtlasManager ? 16 : listener instanceof ShaderPlan.Holder ? 32 : 0;
		}
		public static CompletableFuture<Void> track(ResourceReloader listener, CompletableFuture<Void> future) {
			if (menuReady) return future;
			int bit = menuBit(listener);
			if (bit == 0) return future;
			return future.thenRun(() -> {
				synchronized (EarlyStartup.class) {
					readyAssets |= bit;
					if (bit == 16) guiReady = true;
					if (readyAssets == 63) menuReady = true;
				}
			});
		}
		public static void capture(Runnable callback) {if (open == null && !attempted) open = callback;}
		public static boolean needsFirstMenuFrame(MinecraftClient client) {
			return constructed && !MENU_PRESENTED.isDone() && menuStable() && client.currentScreen != null && !client.skipGameRender;
		}
		public static final CompletableFuture<Void> MENU_PRESENTED = new CompletableFuture<>();
		public static void menuPresented() {
			MENU_PRESENTED.complete(null);
			WindowBackdrop.releaseSources();
			AfterMenu.run(EarlyStartup::initializeRendererFactories);
			AfterMenu.open();
		}
		private static void initializeRendererFactories() {
			ClassLoader loader = EarlyStartup.class.getClassLoader();
			for (Class<?> type : new Class<?>[]{EntityRenderers.class, BlockEntityRendererFactories.class}) {
				try {Class.forName(type.getName(), true, loader);}
				catch (ClassNotFoundException | LinkageError failure) {}
			}
		}
		public static boolean pending() {return InitialScreens.pending || started && !completion.isDone();}
		public static void tryOpen(MinecraftClient client, Runnable rollback) {
			if (!constructed || attempted || open == null) return;
			attempted = true;
			if (client.isFinishedLoading()) {open = null; return;}
			opening = true;
			try {
				ApplyFrames.run(open);
				if (client.isFinishedLoading() && client.currentScreen != null && client.getOverlay() instanceof SplashOverlay splash) {
					client.setOverlay(null);
					client.setOverlay(splash);
				}
			} catch (RuntimeException failure) {
				rollback.run();
				LOG.warn("[reLOADING] Early menu initialization failed, waiting for the full reload", failure);
			} finally {opening = false; open = null;}
		}
		private static boolean loading(MinecraftClient client) {return pending() || ReloadDisplay.inFlight() != null || client.getOverlay() instanceof SplashOverlay;}
		public static boolean deferEntry(Runnable action) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (!loading(client)) return false;
			entryScreen = client.currentScreen;
			pendingEntry = action;
			pendingWorld = null;
			return true;
		}
		public static void tick(MinecraftClient client) {
			InitialScreens.frame();
			if (pendingEntry == null || loading(client)) return;
			Runnable action = pendingEntry;
			pendingEntry = null;
			pendingWorld = null;
			if (client.currentScreen == entryScreen) action.run();
			entryScreen = null;
		}
	}
	public record EarlyUiManagers(FontManager fonts, GuiAtlasManager gui) {
		public static EarlyUiManagers prepare(TextureManager textures, ResourceManager resources) {
			FontManager fonts = new FontManager(textures);
			MinimalMenuUi.prefetch(fonts, resources);
			GuiAtlasManager gui = new GuiAtlasManager(textures);
			MinimalMenuUi.prefetch(gui, resources);
			return new EarlyUiManagers(fonts, gui);
		}
	}
	public final static class FaceCulling {
		private static final int SIZE = 4096, MASK = SIZE - 1;
		private static final class Table {
			final Object[] self = new Object[SIZE], other = new Object[SIZE];
			final byte[] side = new byte[SIZE];
			final byte[] drawn = new byte[SIZE];
		}
		private static final ThreadLocal<Table> TABLES = ThreadLocal.withInitial(Table::new);
		private static int slot(BlockState self, BlockState other, Direction side) {
			int hash = System.identityHashCode(self) * 31 + System.identityHashCode(other);
			hash = hash * 7 + side.ordinal();
			return (hash ^ (hash >>> 16)) & MASK;
		}
		public static int cached(BlockState self, BlockState other, Direction side) {
			Table table = TABLES.get();
			int slot = slot(self, other, side);
			if (table.self[slot] == self && table.other[slot] == other && table.side[slot] == side.ordinal()) return table.drawn[slot];
			return -1;
		}
		public static void store(BlockState self, BlockState other, Direction side, boolean drawn) {
			Table table = TABLES.get();
			int slot = slot(self, other, side);
			table.self[slot] = self;
			table.other[slot] = other;
			table.side[slot] = (byte)side.ordinal();
			table.drawn[slot] = (byte)(drawn ? 1 : 0);
		}
	}
	public final static class GlyphLoading {
		private static final Map<Font, IntSet> PROVIDED = Collections.synchronizedMap(new WeakHashMap<>());
		private static IntSet provided(Font font) {
			if (!listed(font)) return font.getProvidedGlyphs();
			IntSet glyphs = PROVIDED.get(font);
			if (glyphs == null) {
				glyphs = font.getProvidedGlyphs();
				PROVIDED.put(font, glyphs);
			}
			return glyphs;
		}
		public static void warm(List<Font.FontFilterPair> fonts, Font.FontFilterPair fallback) {
			fonts.add(0, fallback);
			boolean onDemand = false;
			for (Font.FontFilterPair pair : fonts) onDemand |= !exact(pair.provider()) && pair.provider().getClass() != BlankFont.class;
			if (!onDemand) return;
			Pending remaining = new Pending();
			fonts.forEach(pair -> remaining.addAll(provided(pair.provider())));
			remaining.remove(32);
			for (int index = fonts.size() - 1; index >= 0 && !remaining.isEmpty(); index--) {
				Font provider = fonts.get(index).provider();
				if (!listed(provider)) {
					for (int codepoint = remaining.next(0); codepoint >= 0; codepoint = remaining.next(codepoint + 1)) {
						if (provider.getGlyph(codepoint) != null) remaining.remove(codepoint);
					}
					continue;
				}
				for (IntIterator it = provided(provider).iterator(); it.hasNext(); ) {
					int codepoint = it.nextInt();
					if (remaining.has(codepoint) && provider.getGlyph(codepoint) != null) remaining.remove(codepoint);
				}
			}
		}
		public record Selection(List<Font> used, List<Font> allowed) {}
		public static Selection select(List<Font.FontFilterPair> fonts, Set<FontFilterType> filters) {
			synchronized (PREPARED) {
				for (int index = 0; index < PREPARED.size(); index++) {
					Prepared prepared = PREPARED.get(index);
					if (prepared.matches(fonts, filters)) {
						PREPARED.remove(index);
						return prepared.selection();
					}
				}
			}
			return compute(fonts, filters);
		}
		public static void prepare(List<Font.FontFilterPair> fonts, Set<FontFilterType> filters) {
			Prepared prepared = new Prepared(List.copyOf(fonts), Set.copyOf(filters), compute(fonts, filters));
			synchronized (PREPARED) {
				if (PREPARED.size() >= 32) PREPARED.remove(0);
				PREPARED.add(prepared);
			}
		}
		private record Prepared(List<Font.FontFilterPair> fonts, Set<FontFilterType> filters, Selection selection) {
			boolean matches(List<Font.FontFilterPair> other, Set<FontFilterType> otherFilters) {
				return sameInstances(fonts, other) && filters.equals(otherFilters);
			}
		}
		private static final List<Prepared> PREPARED = new ArrayList<>();
		private static Selection compute(List<Font.FontFilterPair> fonts, Set<FontFilterType> filters) {
			List<Font> allowed = new ArrayList<>();
			for (Font.FontFilterPair pair : fonts) if (pair.filter().isAllowed(filters)) allowed.add(pair.provider());
			Set<Font> used = new HashSet<>();
			assign(allowed, used, null);
			return new Selection(allowed.stream().filter(used::contains).toList(), List.copyOf(allowed));
		}
		public static void widths(List<Font> allowed, Int2ObjectMap<IntList> widths) {
			assign(allowed, null, widths);
		}
		private static void assign(List<Font> allowed, Set<Font> used, Int2ObjectMap<IntList> widths) {
			Pending remaining = new Pending();
			for (Font provider : allowed) remaining.addAll(provided(provider));
			for (Font provider : allowed) {
				if (remaining.isEmpty()) break;
				if (!listed(provider)) {
					for (int codepoint = remaining.next(0); codepoint >= 0; codepoint = remaining.next(codepoint + 1)) {
						claim(provider, codepoint, remaining, used, widths);
					}
					continue;
				}
				if (widths == null && exact(provider)) {
					boolean claimed = false;
					for (IntIterator it = provided(provider).iterator(); it.hasNext(); ) {
						int codepoint = it.nextInt();
						if (remaining.has(codepoint)) {remaining.remove(codepoint); claimed = true;}
					}
					if (claimed && used != null) used.add(provider);
					continue;
				}
				for (IntIterator it = provided(provider).iterator(); it.hasNext(); ) {
					int codepoint = it.nextInt();
					if (remaining.has(codepoint)) claim(provider, codepoint, remaining, used, widths);
				}
			}
		}
		private static boolean exact(Font font) {
			Class<?> type = font.getClass();
			return type == BitmapFont.class || type == UnihexFont.class || type == SpaceFont.class;
		}
		private static void claim(Font provider, int codepoint, Pending remaining, Set<Font> used, Int2ObjectMap<IntList> widths) {
			Glyph glyph = provider.getGlyph(codepoint);
			if (glyph == null) return;
			remaining.remove(codepoint);
			if (used != null) used.add(provider);
			if (widths != null && glyph != BuiltinEmptyGlyph.MISSING) widths.computeIfAbsent(MathHelper.ceil(glyph.getAdvance(false)), unused -> new IntArrayList()).add(codepoint);
		}
		private static final class Pending {
			private final long[] words = new long[(Character.MAX_CODE_POINT >>> 6) + 1];
			private int count;
			void addAll(IntSet codepoints) {
				for (IntIterator it = codepoints.iterator(); it.hasNext(); ) {
					int codepoint = it.nextInt();
					if (codepoint < 0 || codepoint > Character.MAX_CODE_POINT) continue;
					long bit = 1L << codepoint;
					if ((words[codepoint >>> 6] & bit) == 0) {words[codepoint >>> 6] |= bit; count++;}
				}
			}
			boolean has(int codepoint) {
				return codepoint >= 0 && codepoint <= Character.MAX_CODE_POINT && (words[codepoint >>> 6] & (1L << codepoint)) != 0;
			}
			void remove(int codepoint) {
				if (!has(codepoint)) return;
				words[codepoint >>> 6] &= ~(1L << codepoint);
				count--;
			}
			boolean isEmpty() {return count == 0;}
			int next(int from) {
				int word = from >>> 6;
				if (from < 0 || word >= words.length) return -1;
				long bits = words[word] & (-1L << from);
				while (bits == 0) {
					if (++word == words.length) return -1;
					bits = words[word];
				}
				return (word << 6) + Long.numberOfTrailingZeros(bits);
			}
		}
		private static boolean listed(Font font) {return exact(font) || font.getClass() == TrueTypeFont.class;}
	}
	public final static class GpuAtlas {
		public static final ThreadLocal<GpuAtlas> COLLECTING = new ThreadLocal<>();
		private static final Map<SpriteLoader.StitchResult, GpuAtlas> STAGED = Collections.synchronizedMap(new IdentityHashMap<>());
		private final List<Runnable> transfers = new ArrayList<>();
		private final Map<Sprite, Sprite.TickableAnimation> animations = new IdentityHashMap<>();
		private volatile boolean closed;
		private int texture = -1;
		private boolean adopted;
		private volatile boolean ready;
		public static SpriteLoader.StitchResult stage(SpriteLoader.StitchResult source, Executor render) {
			if (render == null) return source;
			GpuAtlas plan = new GpuAtlas();
			CompletableFuture<Void> ready = source.readyForUpload().thenCompose(unused -> CompletableFuture.supplyAsync(() -> {
				COLLECTING.set(plan);
				try {source.regions().values().forEach(Sprite::upload);}
				finally {COLLECTING.remove();}
				List<Runnable> steps = new ArrayList<>();
				steps.add(() -> plan.allocate(source));
				for (int mip = 1; mip <= source.mipLevel(); mip++) {
					int level = mip;
					steps.add(() -> plan.allocateLevel(source, level));
				}
				steps.addAll(plan.transfers);
				for (Sprite sprite : source.regions().values()) steps.add(() -> {
					if (plan.closed) throw new CancellationException();
					plan.animations.put(sprite, sprite.createAnimation());
				});
				return steps;
			}, CpuWork.POOL).thenCompose(steps -> StepSequence.run(steps, render)).thenCompose(value -> plan.awaitGpu(render)).handle((value, failure) -> {
				if (failure != null) {
					if (plan.closed) throw new CompletionException(failure);
					render.execute(plan::close);
					LOG.warn("[reLOADING] Cannot upload textures in steps, uploading them normally", failure);
				}
				return null;
			}));
			SpriteLoader.StitchResult staged = new SpriteLoader.StitchResult(source.width(), source.height(), source.mipLevel(), source.missing(), source.regions(), ready);
			STAGED.put(staged, plan);
			return staged;
		}
		public static GpuAtlas take(SpriteLoader.StitchResult data) {return STAGED.remove(data);}
		public int texture() {return ready && !closed ? texture : -1;}
		public void adopted() {adopted = true;}
		public Sprite.TickableAnimation animation(Sprite sprite) {return animations.remove(sprite);}
		public void add(Runnable transfer) {transfers.add(transfer);}
		public void bind() {
			if (closed) throw new CancellationException();
			RenderSystem.activeTexture(GL13.GL_TEXTURE0);
			GlStateManager._bindTexture(texture);
		}
		private void allocate(SpriteLoader.StitchResult data) {
			if (closed) throw new CancellationException();
			texture = TextureNames.next();
			bind();
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, data.mipLevel());
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, data.mipLevel());
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, 0.0F);
			allocateLevel(data, 0);
		}
		private void allocateLevel(SpriteLoader.StitchResult data, int level) {
			bind();
			GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA, Math.max(1, data.width() >> level), Math.max(1, data.height() >> level), 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, null);
		}
		private CompletableFuture<Void> awaitGpu(Executor render) {
			CompletableFuture<Void> done = new CompletableFuture<>();
			render.execute(() -> {
				GL11.glFlush();
				afterFrames(render, done, 2);
			});
			return done;
		}
		private void afterFrames(Executor render, CompletableFuture<Void> done, int frames) {
			if (closed) {done.completeExceptionally(new CancellationException()); return;}
			if (frames == 0) {ready = true; done.complete(null); return;}
			if (render instanceof ReloadWork reload) reload.nextFrame(() -> afterFrames(render, done, frames - 1));
			else render.execute(() -> afterFrames(render, done, frames - 1));
		}
		public void close() {
			if (closed) return;
			closed = true;
			if (!adopted && texture != -1) TextureUtil.releaseTextureId(texture);
			animations.values().forEach(animation -> {if (animation != null) animation.close();});
			animations.clear();
			texture = -1;
		}
		public static void discardAll(Executor render) {
			List<GpuAtlas> pending;
			synchronized (STAGED) {pending = List.copyOf(STAGED.values()); STAGED.clear();}
			if (!pending.isEmpty()) render.execute(() -> pending.forEach(GpuAtlas::close));
		}
	}
	public final static class InitialScreens {
		public static boolean pending;
		private static CompletableFuture<?> waiting;
		private static Runnable show;
		public static boolean defer(CompletableFuture<?> profile, Runnable action) {
			if (!EarlyStartup.opening || profile.isDone()) return false;
			pending = true;
			waiting = profile;
			show = action;
			return true;
		}
		public static void frame() {
			if (waiting == null || !waiting.isDone()) return;
			Runnable action = show;
			waiting = null;
			show = null;
			action.run();
		}
	}
	public final static class KeptChunkMeshes {
		public interface AtlasAccess {Map<Identifier, Sprite> reloading$sprites();}
		public interface StorageAccess {ChunkBuilder.BuiltChunk[] reloading$chunks(); World reloading$world(); int reloading$viewDistance();}
		private static long builtAgainst;
		public static boolean keep(MinecraftClient client, BuiltChunkStorage storage, ClientWorld world) {
			long before = builtAgainst;
			long now = layout(client);
			builtAgainst = now;
			if (now == 0 || before != now) return false;
			StorageAccess access = (StorageAccess)storage;
			return access.reloading$world() == world && access.reloading$viewDistance() == client.options.getClampedViewDistance();
		}
		public static BuiltChunkStorage kept(BuiltChunkStorage storage) {
			for (ChunkBuilder.BuiltChunk chunk : ((StorageAccess)storage).reloading$chunks()) chunk.scheduleRebuild(false);
			return storage;
		}
		public static void worldSet(MinecraftClient client, ClientWorld world) {builtAgainst = world == null ? 0 : layout(client);}
		private static long layout(MinecraftClient client) {
			try {
				SpriteAtlasTexture atlas = client.getBakedModelManager().getAtlas(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE);
				Map<Identifier, Sprite> sprites = ((AtlasAccess)atlas).reloading$sprites();
				if (sprites.isEmpty()) return 0;
				long hash = sprites.size();
				for (Map.Entry<Identifier, Sprite> entry : sprites.entrySet()) {
					Sprite sprite = entry.getValue();
					long each = entry.getKey().hashCode();
					each = each * 31 + Float.floatToIntBits(sprite.getMinU());
					each = each * 31 + Float.floatToIntBits(sprite.getMaxU());
					each = each * 31 + Float.floatToIntBits(sprite.getMinV());
					each = each * 31 + Float.floatToIntBits(sprite.getMaxV());
					hash += each * 0x9E3779B97F4A7C15L;
				}
				return hash == 0 ? 1 : hash;
			} catch (RuntimeException | LinkageError ignored) {
				return 0;
			}
		}
	}
	public final static class LaunchWarmup {
		private record AssetIndex(Path directory, String name, CompletableFuture<Path> view) {}
		private static final List<String> NATIVE_CLASSES = List.of("org.lwjgl.system.MemoryUtil", "org.lwjgl.glfw.GLFW", "org.lwjgl.stb.STBImage", "org.lwjgl.openal.ALC", "com.sun.jna.Native");
		private static volatile AssetIndex assetIndex;
		public static void start(String[] args) {
			String name = option(args, "--assetIndex");
			AssetIndex index = null;
			if (name != null) {
				String assets = option(args, "--assetsDir"), game = option(args, "--gameDir");
				File folder = assets != null ? new File(assets) : new File(game != null ? game : ".", "assets/");
				assetIndex = index = new AssetIndex(folder.toPath(), name, new CompletableFuture<>());
			}
			AssetIndex prepared = index;
			Thread.ofPlatform().name("reLOADING-launch-warmup").daemon().start(() -> run(prepared));
		}
		public static Path assetIndex(Path directory, String name) {
			AssetIndex prepared = assetIndex;
			if (prepared == null || !prepared.directory().equals(directory) || !prepared.name().equals(name)) return null;
			assetIndex = null;
			try {return prepared.view().join();}
			catch (RuntimeException failure) {return null;}
		}
		private static void run(AssetIndex index) {
			if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) {
				ClassLoader loader = LaunchWarmup.class.getClassLoader();
				for (String name : NATIVE_CLASSES) {
					try {Class.forName(name, true, loader);}
					catch (ClassNotFoundException | LinkageError failure) {}
				}
				try {MemoryUtil.getAllocator();}
				catch (RuntimeException | LinkageError failure) {}
			}
			if (index != null) {
				try {index.view().complete(ResourceIndex.buildFileSystem(index.directory(), index.name()));}
				catch (Throwable failure) {
					if (failure instanceof VirtualMachineError fatal) throw fatal;
					index.view().completeExceptionally(failure);
				}
			}
			List<ModContainer> mods = new ArrayList<>(FabricLoader.getInstance().getAllMods());
			mods.sort((a, b) -> Boolean.compare(!a.getMetadata().getId().equals("minecraft"), !b.getMetadata().getId().equals("minecraft")));
			for (ModContainer mod : mods) {
				if (mod.getMetadata().getType().equals("builtin") && !mod.getMetadata().getId().equals("minecraft")) continue;
				try {mod.getRootPaths();}
				catch (RuntimeException | LinkageError failure) {}
			}
		}
		private static String option(String[] args, String name) {
			for (int index = 0; index < args.length; index++) {
				if (args[index].equals(name) && index + 1 < args.length) return args[index + 1];
				if (args[index].startsWith(name + "=")) return args[index].substring(name.length() + 1);
			}
			return null;
		}
	}
	public final static class LoopRewrites {
		private static final String LIST = "java/util/List";
		private static final String ITERATOR = "java/util/Iterator";
		public static void indexListLoops(ClassNode owner) {
			for (MethodNode method : owner.methods) {
				List<MethodInsnNode> iterators = new ArrayList<>();
				for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
					if (instruction instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEINTERFACE && call.owner.equals(LIST) && call.name.equals("iterator") && call.desc.equals("()Ljava/util/Iterator;")) iterators.add(call);
				}
				for (MethodInsnNode iterator : iterators) indexLoop(method, iterator);
			}
		}
		private static void indexLoop(MethodNode method, MethodInsnNode iteratorCall) {
			if (!(nextReal(iteratorCall) instanceof VarInsnNode store) || store.getOpcode() != Opcodes.ASTORE) return;
			int slot = store.var;
			if (!(nextReal(store) instanceof VarInsnNode loadForCheck) || !isLoad(loadForCheck, slot)) return;
			if (!(nextReal(loadForCheck) instanceof MethodInsnNode hasNext) || !isIteratorCall(hasNext, "hasNext", "()Z")) return;
			if (!(nextReal(hasNext) instanceof JumpInsnNode exit) || exit.getOpcode() != Opcodes.IFEQ) return;
			if (!(nextReal(exit) instanceof VarInsnNode loadForNext) || !isLoad(loadForNext, slot)) return;
			if (!(nextReal(loadForNext) instanceof MethodInsnNode next) || !isIteratorCall(next, "next", "()Ljava/lang/Object;")) return;
			for (AbstractInsnNode instruction = next.getNext(); instruction != null; instruction = instruction.getNext()) {
				if (instruction instanceof VarInsnNode variable && variable.var == slot) {
					if (variable.getOpcode() == Opcodes.ASTORE) break;
					return;
				}
				if (instruction instanceof IincInsnNode increment && increment.var == slot) return;
			}
			AbstractInsnNode head = store.getNext();
			while (head != null && !(head instanceof LabelNode) && head != loadForCheck) head = head.getNext();
			if (!(head instanceof LabelNode)) return;
			int list = method.maxLocals, index = list + 1;
			method.maxLocals += 2;
			InsnList start = new InsnList();
			start.add(new VarInsnNode(Opcodes.ASTORE, list));
			start.add(new InsnNode(Opcodes.ICONST_0));
			start.add(new VarInsnNode(Opcodes.ISTORE, index));
			method.instructions.insertBefore(iteratorCall, start);
			method.instructions.remove(iteratorCall);
			method.instructions.remove(store);
			InsnList check = new InsnList();
			check.add(new VarInsnNode(Opcodes.ILOAD, index));
			check.add(new VarInsnNode(Opcodes.ALOAD, list));
			check.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, LIST, "size", "()I", true));
			check.add(new JumpInsnNode(Opcodes.IF_ICMPGE, exit.label));
			method.instructions.insertBefore(loadForCheck, check);
			method.instructions.remove(loadForCheck);
			method.instructions.remove(hasNext);
			method.instructions.remove(exit);
			InsnList element = new InsnList();
			element.add(new VarInsnNode(Opcodes.ALOAD, list));
			element.add(new VarInsnNode(Opcodes.ILOAD, index));
			element.add(new IincInsnNode(index, 1));
			element.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, LIST, "get", "(I)Ljava/lang/Object;", true));
			method.instructions.insertBefore(loadForNext, element);
			method.instructions.remove(loadForNext);
			method.instructions.remove(next);
			if (method.localVariables != null)
				method.localVariables.removeIf((LocalVariableNode local) -> local.index == slot && local.desc.equals("L" + ITERATOR + ";"));
		}
		public static boolean reuseSerializeBuffer(ClassNode owner) {
			MethodNode match = null;
			IntInsnNode creation = null;
			for (MethodNode method : owner.methods) {
				List<IntInsnNode> arrays = new ArrayList<>();
				boolean fills = false, remaps = false;
				for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
					if (instruction instanceof IntInsnNode array && array.getOpcode() == Opcodes.NEWARRAY && array.operand == Opcodes.T_INT) arrays.add(array);
					if (instruction instanceof MethodInsnNode call && call.desc.equals("([I)V")) fills = true;
					if (instruction instanceof MethodInsnNode call && call.desc.startsWith("([ILjava/util/function/IntUnaryOperator;")) remaps = true;
				}
				if (arrays.size() != 1 || !fills || !remaps || method.desc.endsWith(")Lcom/mojang/serialization/DataResult;")) continue;
				if (match != null) return false;
				match = method;
				creation = arrays.get(0);
			}
			if (match == null) return false;
			match.instructions.set(creation, new MethodInsnNode(Opcodes.INVOKESTATIC, SAVE_BUFFERS, "ints", "(I)[I", false));
			MethodInsnNode read = null, remap = null;
			int reads = 0, remaps = 0;
			for (AbstractInsnNode instruction = match.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
				if (!(instruction instanceof MethodInsnNode call)) continue;
				if (call.getOpcode() == Opcodes.INVOKEINTERFACE && call.desc.equals("([I)V")) {read = call; reads++;}
				if (call.getOpcode() == Opcodes.INVOKESTATIC && call.desc.equals("([ILjava/util/function/IntUnaryOperator;)V")) {remap = call; remaps++;}
			}
			if (reads == 1 && remaps == 1) {
				match.instructions.set(read, new MethodInsnNode(Opcodes.INVOKESTATIC, SAVE_BUFFERS, "indices", "(L" + read.owner + ";[I)V", false));
				match.instructions.set(remap, new MethodInsnNode(Opcodes.INVOKESTATIC, SAVE_BUFFERS, "remap", remap.desc, false));
			}
			packWithSaveBuffers(match);
			return true;
		}
		private static void packWithSaveBuffers(MethodNode method) {
			MethodInsnNode init = null;
			int inits = 0;
			for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
				if (instruction instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESPECIAL && call.name.equals("<init>") && call.desc.equals("(II[I)V")) {init = call; inits++;}
			}
			if (inits != 1) return;
			TypeInsnNode creation = null;
			int creations = 0;
			for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
				if (instruction instanceof TypeInsnNode type && type.getOpcode() == Opcodes.NEW && type.desc.equals(init.owner)) {creation = type; creations++;}
			}
			if (creations != 1) return;
			AbstractInsnNode dup = nextReal(creation);
			if (dup == null || dup.getOpcode() != Opcodes.DUP) return;
			method.instructions.remove(dup);
			method.instructions.remove(creation);
			method.instructions.set(init, new MethodInsnNode(Opcodes.INVOKESTATIC, SAVE_BUFFERS, "pack", "(II[I)L" + init.owner + ";", false));
		}
		private static final String SAVE_BUFFERS = "net/nav/reloading/ReLOADING$SaveBuffers";
		private static boolean isLoad(VarInsnNode instruction, int slot) {return instruction.getOpcode() == Opcodes.ALOAD && instruction.var == slot;}
		private static boolean isIteratorCall(MethodInsnNode call, String name, String desc) {
			return call.getOpcode() == Opcodes.INVOKEINTERFACE && call.owner.equals(ITERATOR) && call.name.equals(name) && call.desc.equals(desc);
		}
		private static AbstractInsnNode nextReal(AbstractInsnNode instruction) {
			AbstractInsnNode next = instruction.getNext();
			while (next != null && next.getOpcode() < 0) next = next.getNext();
			return next;
		}
	}
	public final static class MenuWarmup {
		public static final List<Identifier> TEXTURES = textures();
		private static final Map<Identifier, CompletableFuture<NativeImage>> IMAGES = new ConcurrentHashMap<>();
		private static final Map<Identifier, ResourcePack> ORIGINS = new ConcurrentHashMap<>();
		private static final Set<CompletableFuture<NativeImage>> READERS = ConcurrentHashMap.newKeySet();
		private static ResourceManager selectedFrom;
		private static List<CompletableFuture<NativeImage>> selectedImages = List.of();
		private static CompletableFuture<NativeImage> track(CompletableFuture<NativeImage> future) {
			READERS.add(future);
			future.whenComplete((image, failure) -> READERS.remove(future));
			return future;
		}
		private static List<Identifier> textures() {
			List<Identifier> result = new ArrayList<>();
			result.add(Identifier.ofVanilla("textures/gui/title/minecraft.png"));
			result.add(Identifier.ofVanilla("textures/gui/title/edition.png"));
			result.add(Identifier.ofVanilla("textures/gui/title/background/panorama_overlay.png"));
			for (int face = 0; face < 6; face++) result.add(Identifier.ofVanilla("textures/gui/title/background/panorama_" + face + ".png"));
			return List.copyOf(result);
		}
		public static synchronized void menu(ResourceManager resources) {
			if (selectedFrom != resources) {
				selectedImages = List.copyOf(prepare(resources, TEXTURES));
				selectedFrom = resources;
			}
		}
		public static synchronized CompletableFuture<Void> uploadMenu(ResourceManager resources, Consumer<Identifier> upload, Executor render) {
			menu(resources);
			List<CompletableFuture<Void>> uploads = new ArrayList<>();
			for (int index = 0; index < TEXTURES.size(); index++) {
				Identifier id = TEXTURES.get(index);
				uploads.add(selectedImages.get(index).thenRunAsync(() -> upload.accept(id), render));
			}
			return CompletableFuture.allOf(uploads.toArray(CompletableFuture[]::new));
		}
		private static List<CompletableFuture<NativeImage>> prepare(ResourceManager resources, List<Identifier> ids) {
			List<CompletableFuture<NativeImage>> ready = new ArrayList<>();
			for (Identifier id : ids) {
				Resource selected = resources.getResource(id).orElse(null);
				CompletableFuture<NativeImage> image = IMAGES.get(id);
				if (selected == null) {
					if (image != null) discard(image);
					IMAGES.remove(id); ORIGINS.remove(id);
					ready.add(CompletableFuture.completedFuture(null));
					continue;
				}
				if (image == null || ORIGINS.get(id) != selected.getPack()) {
					if (image != null) discard(image);
					image = track(CompletableFuture.supplyAsync(() -> {
						try (InputStream stream = selected.getInputStream()) {return NativeImage.read(stream);}
						catch (IOException | RuntimeException failure) {return null;}
					}, CpuWork.POOL));
					IMAGES.put(id, image);
					ORIGINS.put(id, selected.getPack());
				}
				ready.add(image);
			}
			return ready;
		}
		public static NativeImage take(ResourceManager resources, Identifier id) {
			CompletableFuture<NativeImage> future;
			ResourcePack origin;
			synchronized (MenuWarmup.class) {
				future = IMAGES.remove(id);
				origin = ORIGINS.remove(id);
			}
			if (future == null) return null;
			boolean same = resources.getResource(id).map(resource -> resource.getPack() == origin).orElse(false);
			if (same && !RenderSystem.isOnRenderThread()) {
				try {return future.join();}
				catch (CompletionException failure) {return null;}
			}
			if (same && future.isDone() && !future.isCompletedExceptionally()) return future.getNow(null);
			discard(future);
			return null;
		}
		public static void settle() {
			CompletableFuture.allOf(READERS.toArray(CompletableFuture[]::new)).handle((unused, failure) -> null).join();
		}
		static void discard(CompletableFuture<NativeImage> future) {
			future.thenAccept(image -> {if (image != null) image.close();});
		}
		static synchronized NativeImage windowImage(Identifier id) {
			CompletableFuture<NativeImage> image = IMAGES.get(id);
			return image == null ? null : image.join();
		}
		static synchronized ResourcePack windowOrigin(Identifier id) {return ORIGINS.get(id);}
		public static synchronized void clear() {
			IMAGES.values().forEach(MenuWarmup::discard);
			IMAGES.clear();
			ORIGINS.clear();
			selectedFrom = null;
			selectedImages = List.of();
		}
	}
	public final static class MinimalMenuUi {
		public interface Programs {void reloading$menuTextPrograms(ResourceFactory resources);}
		public interface Textures {void reloading$menuTexture(ResourceManager resources, Identifier id);}
		public static boolean loading;
		public static boolean ready;
		public static boolean bootstrapAllowed;
		private record PreparedUi(ResourceManager resources, CompletableFuture<Void> completion) {}
		private static final Map<ResourceReloader, PreparedUi> PREPARED = new IdentityHashMap<>();
		private static final Map<ResourceReloader, PreparedUi> PENDING_RELOAD = new IdentityHashMap<>();
		private static final ConcurrentLinkedQueue<Runnable> EARLY_UPLOADS = new ConcurrentLinkedQueue<>();
		private static volatile Thread waitingForUi;
		private static void enqueueEarly(Runnable upload) {
			EARLY_UPLOADS.add(upload);
			Thread waiting = waitingForUi;
			if (waiting != null) LockSupport.unpark(waiting);
		}
		private static final ResourceReloader.Synchronizer IMMEDIATE = new ResourceReloader.Synchronizer() {
			@Override public <T> CompletableFuture<T> whenPrepared(T value) {return CompletableFuture.completedFuture(value);}
		};
		static ResourceManager startupResources(ResourceReloader listener, ResourceManager fallback) {
			synchronized (PREPARED) {
				PreparedUi prepared = PREPARED.get(listener);
				return prepared == null ? fallback : prepared.resources();
			}
		}
		private static boolean canPrepare(ResourceReloader listener) {
			return bootstrapAllowed && !EarlyStartup.constructed && RenderSystem.isOnRenderThread() && (listener instanceof LanguageManager || listener instanceof FontManager || listener instanceof GuiAtlasManager);
		}
		public static void prefetch(ResourceReloader listener, ResourceManager resources) {
			if (resources == null || ready || !canPrepare(listener)) return;
			synchronized (PREPARED) {
				if (PREPARED.containsKey(listener) || PENDING_RELOAD.containsKey(listener)) return;
			}
			Class<?> type = listener.getClass();
			if (type != LanguageManager.class && type != FontManager.class && type != GuiAtlasManager.class) return;
			boolean previous = loading;
			loading = true;
			try {
				CompletableFuture<Void> future = listener.reload(IMMEDIATE, resources, DummyProfiler.INSTANCE, DummyProfiler.INSTANCE, Util.getMainWorkerExecutor(), MinimalMenuUi::enqueueEarly);
				PreparedUi prepared = new PreparedUi(resources, future);
				synchronized (PREPARED) {
					PREPARED.put(listener, prepared);
					PENDING_RELOAD.put(listener, prepared);
				}
			} catch (RuntimeException failure) {
				LOG.warn("[reLOADING] Cannot start early UI preparation, using the initial reload", failure);
			} finally {loading = previous;}
		}
		public static void settleStartup(ResourceManager resources) {
			List<CompletableFuture<Void>> futures = new ArrayList<>();
			synchronized (PREPARED) {
				for (Map<ResourceReloader, PreparedUi> cache : List.of(PREPARED, PENDING_RELOAD)) {
					cache.entrySet().removeIf(entry -> {
						if (entry.getValue().resources() != resources) return false;
						futures.add(entry.getValue().completion()); return true;
					});
				}
			}
			if (futures.isEmpty()) return;
			try {await(futures, new ConcurrentLinkedQueue<>());}
			catch (RuntimeException failure) {}
		}
		public static void releaseStartup(ResourceManager resources) {
			synchronized (PREPARED) {
				PREPARED.values().removeIf(prepared -> prepared.resources() == resources);
				PENDING_RELOAD.values().removeIf(prepared -> prepared.resources() == resources);
			}
		}
		public static CompletableFuture<Void> reuseStartup(ResourceReloader listener, ResourceManager resources, ResourceReloader.Synchronizer sync, Executor apply, BiFunction<ResourceReloader.Synchronizer, Executor, CompletableFuture<Void>> start) {
			PreparedUi early;
			synchronized (PREPARED) {early = PENDING_RELOAD.remove(listener);}
			if (early != null && early.resources() != resources) {settleStartup(early.resources()); early = null;}
			if (early == null && !canPrepare(listener)) return start.apply(sync, apply);
			boolean previous = loading;
			CompletableFuture<Void> prepared;
			loading = true;
			try {prepared = early != null ? early.completion() : start.apply(IMMEDIATE, MinimalMenuUi::enqueueEarly);}
			finally {loading = previous;}
			synchronized (PREPARED) {
				if (!ready) PREPARED.put(listener, new PreparedUi(resources, prepared));
			}
			return prepared.thenCompose(unused -> sync.whenPrepared(Unit.INSTANCE)).thenRunAsync(() -> {}, apply);
		}
		public static void prepare(MinecraftClient client, FontManager fonts) {
			if (!bootstrapAllowed || ready || loading || client.isFinishedLoading()) return;
			loading = true;
			try {
				ResourceManager resources = startupResources(fonts, client.getResourceManager());
				CompletableFuture<Void> textures = MenuWarmup.uploadMenu(resources, id -> ((Textures)client.getTextureManager()).reloading$menuTexture(resources, id), MinimalMenuUi::enqueueEarly);
				prepareTogether(List.of(client.getLanguageManager(), fonts, client.getGuiAtlasManager()), resources, Util.getMainWorkerExecutor(), () -> ((Programs)client.gameRenderer).reloading$menuTextPrograms(resources), textures);
				EarlyStartup.guiReady = true;
				ready = true;
			} catch (RuntimeException failure) {
				LOG.warn("[reLOADING] Cannot prepare the menu early, waiting for the full reload", failure);
			} finally {loading = false; MenuWarmup.clear();}
		}
		static void prepareTogether(List<ResourceReloader> listeners, ResourceManager resources, Executor workers, Runnable renderWork, CompletableFuture<Void> textures) {
			Thread owner = Thread.currentThread();
			ConcurrentLinkedQueue<Runnable> uploads = new ConcurrentLinkedQueue<>();
			Executor apply = task -> {uploads.add(task); LockSupport.unpark(owner);};
			List<CompletableFuture<Void>> futures = new ArrayList<>();
			futures.add(textures);
			RuntimeException setupFailure = null;
			try {
				for (ResourceReloader listener : listeners) {
					PreparedUi prepared;
					synchronized (PREPARED) {prepared = PREPARED.remove(listener);}
					if (prepared != null && prepared.resources() == resources) {
						futures.add(prepared.completion());
					} else {
						CompletableFuture<Void> future = listener.reload(IMMEDIATE, resources, DummyProfiler.INSTANCE, DummyProfiler.INSTANCE, workers, apply);
						futures.add(future);
						synchronized (PREPARED) {
							PENDING_RELOAD.put(listener, new PreparedUi(resources, future));
						}
					}
				}
				renderWork.run();
			} catch (RuntimeException failure) {setupFailure = failure;}
			await(futures, uploads);
			if (setupFailure != null) throw setupFailure;
		}
		private static void await(List<CompletableFuture<Void>> futures, ConcurrentLinkedQueue<Runnable> uploads) {
			CompletableFuture<Void> done = CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
			Thread previous = waitingForUi;
			waitingForUi = Thread.currentThread();
			try {
				while (!done.isDone() || !uploads.isEmpty() || !EARLY_UPLOADS.isEmpty()) {
					Runnable upload = EARLY_UPLOADS.poll();
					if (upload == null) upload = uploads.poll();
					if (upload != null) upload.run();
					else LockSupport.parkNanos(1_000_000L);
				}
			} finally {waitingForUi = previous;}
			done.join();
		}
	}
	public final static class MixinPlugin implements IMixinConfigPlugin {
		@Target(ElementType.METHOD) public @interface Synchronized {}
		@Override public void onLoad(String mixinPackage) {}
		@Override public String getRefMapperConfig() {return null;}
		@Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {return true;}
		@Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
		@Override public List<String> getMixins() {return null;}
		@Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
		@Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
			if (mixinClassName.endsWith("$SaveBuffersMixin")) {
				if (!LoopRewrites.reuseSerializeBuffer(targetClass)) LOG.warn("[reLOADING] {}: chunk save buffer not reused (unexpected bytecode)", targetClassName);
				return;
			}
			if (mixinClassName.endsWith("$WorldgenLoopsMixin$Rules") || mixinClassName.endsWith("$WorldgenLoopsMixin$Sources") || mixinClassName.endsWith("$WorldgenLoopsMixin$Weights")) {
				LoopRewrites.indexListLoops(targetClass);
				return;
			}
			if (mixinClassName.endsWith("$MipmapMixin")) {
				for (MethodNode method : targetClass.methods) {
					String curve = method.desc.equals("(IIIIZ)I") ? "plain" : method.desc.equals("(IIIII)I") ? "rounded" : null;
					if (curve == null) continue;
					for (AbstractInsnNode node : method.instructions) {
						if (node instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC && call.owner.equals("java/lang/Math") && call.name.equals("pow") && call.desc.equals("(DD)D")) {
							call.owner = "net/nav/reloading/ReLOADING$MipmapCurve";
							call.name = curve;
						}
					}
				}
				return;
			}
			if (mixinClassName.endsWith("$ZipReadsMixin")) {
				int count = 0;
				for (MethodNode method : targetClass.methods) {
					for (AbstractInsnNode node : method.instructions) {
						if (node instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC && call.owner.equals("java/nio/file/Files") && call.name.equals("newInputStream") && call.desc.equals("(Ljava/nio/file/Path;[Ljava/nio/file/OpenOption;)Ljava/io/InputStream;")) {
							call.owner = "net/nav/reloading/ReLOADING$ZipCopies";
							count++;
						}
					}
				}
				if (count != 1) LOG.warn("[reLOADING] Resource path reads: expected 1 stream opening in {}, redirected {}", targetClassName, count);
				return;
			}
			if (!mixinClassName.endsWith("$QuitSessionMixin")) return;
			for (MethodNode method : targetClass.methods) {
				if ((method.access & Opcodes.ACC_STATIC) == 0 && Annotations.getInvisible(method, Synchronized.class) != null)
					method.access |= Opcodes.ACC_SYNCHRONIZED;
			}
		}
	}
	public final static class MipmapCurve {
		private static final double POWER = 0.45454545454545453;
		private static final int LOWEST = Float.floatToIntBits(0x1p-19F) >>> 16, SIZE = (Float.floatToIntBits(1.0F) >>> 16) - LOWEST + 1;
		private static final double[] VALUES = new double[256];
		static {for (int level = 0; level < 256; level++) VALUES[level] = (level + 0.5) / 255.0;}
		private static final MipmapCurve PLAIN = new MipmapCurve(false), ROUNDED = new MipmapCurve(true);
		public static double plain(double value, double power) {return PLAIN.pow(value, power);}
		public static double rounded(double value, double power) {return ROUNDED.pow(value, power);}
		private final byte[] levels = new byte[SIZE];
		private final float[] borders = new float[SIZE];
		private MipmapCurve(boolean rounded) {
			for (int index = 0; index < SIZE; index++) {
				int low = (LOWEST + index) << 16, high = low + 0xFFFF;
				int level = exact(low, rounded);
				levels[index] = (byte)level;
				borders[index] = Float.POSITIVE_INFINITY;
				if (index == SIZE - 1 || exact(high, rounded) == level) continue;
				while (low + 1 < high) {
					int middle = (low + high) >>> 1;
					if (exact(middle, rounded) == level) low = middle;
					else high = middle;
				}
				borders[index] = Float.intBitsToFloat(high);
			}
		}
		private static int exact(int bits, boolean rounded) {
			double result = Math.pow(Float.intBitsToFloat(bits), POWER);
			return (int)((rounded ? (float)result : result) * 255.0);
		}
		private double pow(double value, double power) {
			float input = (float)value;
			int index = (Float.floatToRawIntBits(input) >>> 16) - LOWEST;
			if (index < 0 || index >= SIZE || input > 1.0F || power != POWER) return Math.pow(value, power);
			int level = levels[index] & 255;
			return VALUES[input >= borders[index] ? level + 1 : level];
		}
	}
	public interface ModelIds {
		ModelIdentifier reloading$modelId();
		void reloading$modelId(ModelIdentifier id);
	}
	public final static class ResourcePackSelection {
		public static final ThreadLocal<Boolean> UNCHANGED = ThreadLocal.withInitial(() -> false);
	}
	public final static class PackSources {
		public interface ZipOrigin {Object reloading$sourceKey();}
		private record Archive(Path path, String overlay, long size, Object modified, String fileKey) {}
		private record Builtin(String id) {}
		public static volatile long generation;
		public static Object archive(String file, String overlay) {
			try {
				Path path = Path.of(file).toRealPath();
				BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
				return new Archive(path, overlay, attrs.size(), attrs.lastModifiedTime(), String.valueOf(attrs.fileKey()));
			} catch (IOException | RuntimeException failure) {return null;}
		}
		public static Object key(Resource resource) {
			if (resource.getClass() != Resource.class) return null;
			ResourcePack pack = resource.getPack();
			if (pack instanceof ZipOrigin origin) return origin.reloading$sourceKey();
			return pack.getClass() == DefaultResourcePack.class ? new Builtin(pack.getId()) : null;
		}
	}
	public final static class ParallelChunkSaves {
		private static final AtomicInteger NAMES = new AtomicInteger();
		private static final int THREADS = Math.clamp(Runtime.getRuntime().availableProcessors() - 2, 1, 8);
		private static final ForkJoinPool POOL = new ForkJoinPool(THREADS, pool -> {
			ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool);
			thread.setName("reLOADING-save-" + NAMES.getAndIncrement());
			return thread;
		}, null, true);
		private static final Map<NbtCompound, byte[]> COMPRESSED = Collections.synchronizedMap(new IdentityHashMap<>());
		public static void compress(NbtCompound nbt, CompletableFuture<Void> stored) {
			if (THREADS == 1) return;
			POOL.execute(() -> {
				if (stored.isDone()) return;
				byte[] bytes = encode(nbt);
				if (bytes == null) return;
				COMPRESSED.put(nbt, bytes);
				stored.whenComplete((done, failure) -> COMPRESSED.remove(nbt));
			});
		}
		private static byte[] encode(NbtCompound nbt) {
			try {
				ChunkCompressionFormat format = ChunkCompressionFormat.getCurrentFormat();
				ByteArrayOutputStream buffer = new ByteArrayOutputStream(8192);
				buffer.write(new byte[]{0, 0, 0, 0, (byte)format.getId()});
				try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(format.wrap(buffer)))) {NbtIo.writeCompound(nbt, out);}
				byte[] bytes = buffer.toByteArray();
				ByteBuffer.wrap(bytes).putInt(0, bytes.length - 5 + 1);
				return bytes;
			} catch (IOException | RuntimeException failure) {
				return null;
			}
		}
		public static @Nullable ByteBuffer take(NbtCompound nbt, ChunkCompressionFormat format) {
			byte[] bytes = COMPRESSED.remove(nbt);
			return bytes == null || bytes[4] != (byte)format.getId() ? null : ByteBuffer.wrap(bytes);
		}
	}
	public final static class ParallelDecode {
		private static final int BATCH = 32;
		private record Failure(Throwable thrown) {}
		private record Batch(Object owner, Map<Object, Object> results) {}
		private static final ThreadLocal<Batch> CURRENT = new ThreadLocal<>();
		public static <K, V> void decodeInParallel(Object owner, Map<K, V> elements, Supplier<BiFunction<K, V, ?>> decoders, Runnable loader) {
			if (elements.size() < 2 * BATCH) {loader.run(); return;}
			Object[] keys = new Object[elements.size()], values = new Object[keys.length], results = new Object[keys.length];
			int count = 0;
			for (Map.Entry<K, V> entry : elements.entrySet()) {
				keys[count] = entry.getKey();
				values[count++] = entry.getValue();
			}
			CpuWork.split(values.length, BATCH, (first, end) -> {
				BiFunction<K, V, ?> decoder = decoders.get();
				for (int index = first; index < end; index++) {
					try {results[index] = decoder.apply(uncheckedCast(keys[index]), uncheckedCast(values[index]));}
					catch (Throwable failure) {results[index] = new Failure(failure);}
				}
			});
			Map<Object, Object> prepared = new IdentityHashMap<>(values.length * 2);
			for (int index = 0; index < values.length; index++) if (results[index] != null) prepared.put(values[index], results[index]);
			Batch previous = CURRENT.get();
			CURRENT.set(new Batch(owner, prepared));
			try {loader.run();}
			finally {
				if (previous != null) CURRENT.set(previous);
				else CURRENT.remove();
			}
		}
		public static <R> R take(Object owner, Object element, Supplier<R> decode) {
			Batch batch = CURRENT.get();
			if (batch != null && batch.owner() == owner) {
				Object result = batch.results().remove(element);
				if (result instanceof Failure failure) throw sneaky(failure.thrown());
				if (result != null) return uncheckedCast(result);
			}
			return decode.get();
		}
		@SuppressWarnings("unchecked") private static <T> T uncheckedCast(Object value) {return (T)value;}
		@SuppressWarnings("unchecked") private static <T extends Throwable> T sneaky(Throwable failure) throws T {throw (T)failure;}
	}
	public final static class PreparedImage implements AutoCloseable {
		public static final ThreadLocal<PreparedImage> CURRENT = new ThreadLocal<>();
		private final Identifier id;
		private final NativeImage image;
		private boolean taken;
		private PreparedImage(Identifier id, NativeImage image) {this.id = id; this.image = image;}
		public static PreparedImage read(ResourceManager manager, Identifier id) {
			try (InputStream in = manager.getResourceOrThrow(id).getInputStream()) {
				return new PreparedImage(id, NativeImage.read(in));
			} catch (IOException failure) {
				return new PreparedImage(id, null);
			}
		}
		public static CompletableFuture<PreparedImage> start(ResourceManager manager, Identifier id, Executor worker) {
			CompletableFuture<PreparedImage> image = CompletableFuture.supplyAsync(() -> read(manager, id), worker);
			ReloadWork work = ReloadWork.current;
			if (work != null) work.images.add(image);
			return image;
		}
		public NativeImage take(Identifier id) {
			if (taken || image == null || !this.id.equals(id)) return null;
			taken = true;
			return image;
		}
		public void install(Runnable action) {
			CURRENT.set(this);
			try {action.run();}
			finally {CURRENT.remove(); close();}
		}
		@Override public void close() {if (image != null) image.close();}
	}
	public final static class PortalPreload {
		public static final int LEAD_TICKS = 100;
		private static final int RADIUS = 4;
		private static final ChunkTicketType<ChunkPos> TICKET = ChunkTicketType.create("reloading_portal", Comparator.comparingLong(ChunkPos::toLong), 200);
		private static final Map<ServerWorld, BlockPos> LAST_PORTAL = Collections.synchronizedMap(new WeakHashMap<>());
		public static void start(ServerWorld from, Entity entity, BlockPos portal, int delay) {
			if (!Settings.INSTANCE.preloadPortalDestination) return;
			LAST_PORTAL.put(from, portal.toImmutable());
			boolean toOverworld = from.getRegistryKey() == World.NETHER;
			ServerWorld to = from.getServer().getWorld(toOverworld ? World.OVERWORLD : World.NETHER);
			if (to == null || delay < 10) return;
			double scale = DimensionType.getCoordinateScaleFactor(from.getDimension(), to.getDimension());
			BlockPos target = to.getWorldBorder().clamp(entity.getX() * scale, entity.getY(), entity.getZ() * scale);
			BlockPos known = LAST_PORTAL.get(to);
			int search = toOverworld ? 128 : 16;
			if (known != null && Math.abs(known.getX() - target.getX()) <= search && Math.abs(known.getZ() - target.getZ()) <= search) target = known;
			int radius = Math.min(RADIUS, from.getServer().getPlayerManager().getViewDistance());
			ChunkPos.stream(new ChunkPos(target), radius).forEach(chunk -> to.getChunkManager().addTicket(TICKET, chunk, 0, chunk));
		}
	}
	public final static class PreparedReload {
		public interface Scan {
			Map<String, ResourcePackProfile> reloading$findProfiles();
			void reloading$scanWith(Map<String, ResourcePackProfile> found);
		}
		private static List<ResourcePack> packs;
		private static LifecycledResourceManagerImpl manager;
		private static boolean packsTaken;
		private static Collection<ResourcePackProfile> source;
		public static void open(ResourcePackManager packManager) {
			Collection<ResourcePackProfile> enabled = packManager.getEnabledProfiles();
			List<ResourcePack> selected = List.copyOf(packManager.createResourcePacks());
			if (packManager.getEnabledProfiles() != enabled) {selected.forEach(ResourcePack::close); return;}
			try {manager = new LifecycledResourceManagerImpl(ResourceType.CLIENT_RESOURCES, selected);}
			catch (RuntimeException | LinkageError failure) {
				selected.forEach(ResourcePack::close);
				return;
			}
			source = enabled;
			packs = selected;
			packsTaken = false;
		}
		public static List<ResourcePack> takePacks(ResourcePackManager packManager) {
			if (packs == null || packsTaken || packManager.getEnabledProfiles() != source) return null;
			packsTaken = true;
			return new ArrayList<>(packs);
		}
		public static LifecycledResourceManagerImpl takeManager(ResourceType type, List<ResourcePack> selected) {
			if (manager == null || type != ResourceType.CLIENT_RESOURCES || !sameInstances(packs, selected)) return null;
			LifecycledResourceManagerImpl result = manager;
			forget();
			return result;
		}
		public static void discard() {
			if (manager != null && !packsTaken) manager.close();
			forget();
		}
		private static void forget() {manager = null; packs = null; source = null; packsTaken = false;}
	}
	public final static class ReloadDisplay {
		public interface Control {boolean reloading$finishIfComplete();}
		public static SplashOverlay active;
		public static SplashOverlay completing;
		public static SplashOverlay inFlight() {return active != null ? active : completing;}
		public static void tick(MinecraftClient client) {
			SplashOverlay splash = active;
			if (splash == null && client.getOverlay() instanceof SplashOverlay initial) splash = initial;
			if (splash instanceof Control control) ApplyFrames.run(control::reloading$finishIfComplete);
		}
		public static void render(DrawContext context) {if (active != null) active.render(context, 0, 0, 0);}
		public static void finish(SplashOverlay splash, MinecraftClient client) {
			if (active == splash) active = null;
			else if (client.getOverlay() == splash) client.setOverlay(null);
		}
	}
	public final static class ReloadMetadata {
		private static final int MAX_FILE = 256 * 1024;
		private static final long MAX_TOTAL = 32L * 1024 * 1024;
		private static final AtomicLong RESERVED = new AtomicLong();
		private static final Map<ZipFile, Map<String, byte[]>> CACHED = Collections.synchronizedMap(new WeakHashMap<>());
		public static void clear() {synchronized (CACHED) {CACHED.clear(); RESERVED.set(0);}}
		public static InputStream open(ZipFile zip, ZipEntry entry) throws IOException {
			String name = entry.getName();
			long size = entry.getSize();
			if (size < 0 || size > MAX_FILE || !(name.endsWith(".json") || name.endsWith(".mcmeta") || name.endsWith(".jem") || name.endsWith(".jpm") || name.endsWith(".properties"))) return ZipCopies.open(zip, entry);
			Map<String, byte[]> cache;
			synchronized (CACHED) {cache = CACHED.computeIfAbsent(zip, unused -> new ConcurrentHashMap<>());}
			byte[] cached = cache.get(name);
			if (cached != null) {
				zip.size();
				return new ByteArrayInputStream(cached);
			}
			long charge = size + 128L + name.length() * 2L;
			if (RESERVED.addAndGet(charge) > MAX_TOTAL) {RESERVED.addAndGet(-charge); return ZipCopies.open(zip, entry);}
			byte[] read = new byte[(int)size];
			boolean exact;
			try (InputStream input = ZipCopies.open(zip, entry)) {exact = input.readNBytes(read, 0, read.length) == read.length && input.read() < 0;}
			catch (IOException | RuntimeException failure) {RESERVED.addAndGet(-charge); throw failure;}
			if (!exact) {RESERVED.addAndGet(-charge); return ZipCopies.open(zip, entry);}
			if (cache.putIfAbsent(name, read) != null) RESERVED.addAndGet(-charge);
			return new ByteArrayInputStream(read);
		}
	}
	public final static class ReloadSound {
		private static final int RATE = 44100;
		private static final int MAX_BYTES = RATE * 4 * 30;
		private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 2, true, false);
		private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("reLOADING notification sound").daemon().factory());
		private static volatile boolean closed;
		private static volatile boolean noOutput;
		private static volatile SourceDataLine playing;
		private static boolean played;
		private static String cachedName;
		private static byte[] cachedSound;
		public static synchronized void completed() {
			Settings config = Settings.INSTANCE;
			if (closed || noOutput || config.soundFile.isBlank() || config.soundVolume <= 0 || played && config.soundOnlyOnStartup) return;
			played = true;
			AUDIO.execute(() -> {
				if (closed) return;
				try {
					SourceDataLine output;
					try {
						output = AudioSystem.getSourceDataLine(FORMAT);
						output.open(FORMAT);
					} catch (IllegalArgumentException | LineUnavailableException | SecurityException failure) {
						noOutput = true;
						LOG.warn("[reLOADING] Reload notification sound is off for this session: no audio output ({})", failure.getMessage());
						return;
					}
					try (SourceDataLine line = output) {
						playing = line;
						if (closed) return;
						byte[] source = read(config.soundFile.strip());
						byte[] samples = adjust(source, config.soundVolume, config.soundPitch);
						if (closed) return;
						line.start();
						int offset = 0;
						while (!closed && offset < samples.length) {
							int written = line.write(samples, offset, Math.min(4096, samples.length - offset));
							if (written <= 0) break;
							offset += written;
						}
						if (!closed) line.drain();
					} finally {playing = null;}
				} catch (Exception failure) {
					if (!closed) LOG.warn("[reLOADING] Cannot play reload notification, check soundFile in reLOADING.txt", failure);
				}
			});
		}
		private static byte[] read(String name) throws Exception {
			Identifier id = name.matches("^[A-Za-z]:[\\\\/].*") ? null : Identifier.tryParse(name);
			if (id != null && name.indexOf(':') > 0) {
				if (name.equals(cachedName)) return cachedSound;
				try (InputStream input = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(id).getInputStream()) {cachedSound = decodeOgg(input);}
				cachedName = name;
				return cachedSound;
			}
			Path file = Path.of(name);
			if (!file.isAbsolute()) file = FabricLoader.getInstance().getConfigDir().resolve(file);
			if (name.toLowerCase(Locale.ROOT).endsWith(".ogg")) {
				try (InputStream input = Files.newInputStream(file)) {return decodeOgg(input);}
			}
			try (AudioInputStream input = AudioSystem.getAudioInputStream(file.toFile()); AudioInputStream pcm = AudioSystem.getAudioInputStream(FORMAT, input)) {
				byte[] bytes = pcm.readNBytes(MAX_BYTES + 4);
				if (bytes.length > MAX_BYTES) throw new IOException("Notification sound exceeds 30 seconds");
				return bytes;
			}
		}
		static byte[] decodeOgg(InputStream input) throws Exception {
			try (OggAudioStream ogg = new OggAudioStream(input)) {
				var buffer = ogg.read(MAX_BYTES + 4);
				if (buffer.remaining() > MAX_BYTES) throw new IOException("Notification sound is too large");
				byte[] bytes = new byte[buffer.remaining()];
				buffer.get(bytes);
				AudioFormat format = ogg.getFormat();
				try (AudioInputStream decoded = new AudioInputStream(new ByteArrayInputStream(bytes), format, bytes.length / format.getFrameSize()); AudioInputStream pcm = AudioSystem.getAudioInputStream(FORMAT, decoded)) {
					byte[] converted = pcm.readNBytes(MAX_BYTES + 4);
					if (converted.length > MAX_BYTES) throw new IOException("Notification sound exceeds 30 seconds");
					return converted;
				}
			}
		}
		static byte[] adjust(byte[] source, float volume, float pitch) {
			int frames = source.length / 4;
			byte[] output = new byte[(int)Math.ceil(frames / (double)pitch) * 4];
			for (int frame = 0; frame < output.length / 4; frame++) {
				double position = frame * (double)pitch;
				int first = Math.min(frames - 1, (int)position), next = Math.min(frames - 1, first + 1);
				double fraction = position - first;
				for (int channel = 0; channel < 2; channel++) {
					int a = sample(source, first * 4 + channel * 2), b = sample(source, next * 4 + channel * 2);
					put(output, frame * 4 + channel * 2, (short)Math.round((a + (b - a) * fraction) * volume));
				}
			}
			return output;
		}
		private static int sample(byte[] bytes, int offset) {return (short)((bytes[offset] & 255) | bytes[offset + 1] << 8);}
		private static void put(byte[] bytes, int offset, short sample) {bytes[offset] = (byte)sample; bytes[offset + 1] = (byte)(sample >> 8);}
		public static synchronized void close() {
			closed = true;
			SourceDataLine line = playing;
			if (line != null) line.close();
			AUDIO.shutdownNow();
		}
	}
	public final static class ReloadThreads {
		private static ForkJoinPool pool;
		private static final AtomicInteger NAMES = new AtomicInteger();
		private static int boosted;
		private static int previousPriority = Thread.NORM_PRIORITY;
		public static Executor prepare(Executor vanilla, boolean inWorld) {
			if (inWorld) return pool();
			return MinecraftClient.getInstance().isFinishedLoading() ? vanilla : CpuWork.POOL;
		}
		private static synchronized ForkJoinPool pool() {
			if (pool == null) {
				int threads = Math.max(2, Runtime.getRuntime().availableProcessors() - 3);
				pool = new ForkJoinPool(threads, owner -> {
					ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(owner);
					thread.setName("reLOADING-reload-" + NAMES.getAndIncrement());
					thread.setContextClassLoader(ReloadThreads.class.getClassLoader());
					return thread;
				}, (thread, failure) -> LOG.error("[reLOADING] Unexpected error in {}", thread.getName(), failure), true);
			}
			return pool;
		}
		public static synchronized Executor reloadPool() {
			ReloadWork work = ReloadWork.current;
			return pool != null && work != null && !work.isFinished() ? pool : null;
		}
		public static void renderPriority(boolean raise) {
			Thread render = Thread.currentThread();
			if (raise) {
				if (boosted++ == 0) {previousPriority = render.getPriority(); render.setPriority(Thread.MAX_PRIORITY - 1); CpuWork.boost(true);}
			} else if (--boosted == 0) {render.setPriority(previousPriority); CpuWork.boost(false);}
		}
	}
	public final static class RenderTasks {
		private static final ConcurrentLinkedQueue<Runnable> TASKS = new ConcurrentLinkedQueue<>();
		public static void execute(Runnable task) {
			if (MinecraftClient.getInstance().isOnThread()) task.run();
			else TASKS.add(task);
		}
		public static void frame() {
			Runnable task;
			while ((task = TASKS.poll()) != null) task.run();
		}
	}
	public final static class ReloadWork implements Executor {
		private static final List<ReloadWork> ACTIVE = new ArrayList<>();
		private static final long APPLY_BUDGET_NANOS = 3_000_000L;
		public static ReloadWork current;
		private final ConcurrentLinkedQueue<Runnable> tasks = new ConcurrentLinkedQueue<>();
		private final ConcurrentLinkedQueue<Runnable> nextFrame = new ConcurrentLinkedQueue<>();
		private final ConcurrentLinkedQueue<CompletableFuture<PreparedImage>> images = new ConcurrentLinkedQueue<>();
		private final Executor vanilla;
		public final boolean startup = !MinecraftClient.getInstance().isFinishedLoading();
		private volatile boolean finished;
		private boolean queueing;
		private static volatile Thread idler;
		public ReloadWork(Executor vanilla) {
			PackSources.generation++;
			ApplyFrames.reset();
			ReloadMetadata.clear();
			TrackedResources.clearCaches();
			this.vanilla = vanilla;
			synchronized (ACTIVE) {ACTIVE.add(this);}
			current = this;
		}
		@Override public void execute(Runnable work) {
			synchronized (this) {
				if (!finished && (queueing || !MinecraftClient.getInstance().isOnThread())) {tasks.add(work); wake(); return;}
			}
			vanilla.execute(work);
		}
		private static void wake() {
			Thread waiting = idler;
			if (waiting != null) LockSupport.unpark(waiting);
		}
		public void nextFrame(Runnable task) {
			synchronized (this) {
				if (!finished) {nextFrame.add(task); return;}
			}
			vanilla.execute(task);
		}
		public boolean isFinished() {return finished;}
		public synchronized void startQueueing() {queueing = true;}
		private static final long LONG_STEP_NANOS = 8_000_000L;
		private static boolean frameFull;
		public static void frame() {
			frameFull = false;
			List<ReloadWork> queues;
			synchronized (ACTIVE) {queues = List.copyOf(ACTIVE);}
			for (ReloadWork queue : queues) {
				Runnable deferred;
				while ((deferred = queue.nextFrame.poll()) != null) queue.tasks.add(deferred);
			}
			long until = System.nanoTime() + APPLY_BUDGET_NANOS;
			int count = 0;
			for (ReloadWork queue : queues) {
				Runnable task;
				while (count < 2048 && (task = queue.tasks.poll()) != null) {
					if (runTimed(task)) {frameFull = true; return;}
					count++;
					if (System.nanoTime() >= until) return;
				}
			}
		}
		public static void idle(long deadline) {
			Thread self = Thread.currentThread();
			while (true) {
				List<ReloadWork> queues;
				synchronized (ACTIVE) {
					if (ACTIVE.isEmpty()) return;
					queues = List.copyOf(ACTIVE);
				}
				boolean ran = false;
				for (ReloadWork queue : queues) {
					Runnable task;
					while (!frameFull && System.nanoTime() < deadline && (task = queue.tasks.poll()) != null) {
						if (runTimed(task)) frameFull = true;
						ran = true;
					}
				}
				long left = deadline - System.nanoTime();
				if (left <= 0L || frameFull) return;
				if (ran) continue;
				idler = self;
				try {
					boolean quiet;
					synchronized (ACTIVE) {quiet = ACTIVE.equals(queues) && ACTIVE.stream().allMatch(queue -> queue.tasks.isEmpty());}
					if (quiet) LockSupport.parkNanos(left);
				} finally {idler = null;}
			}
		}
		private static boolean runTimed(Runnable task) {
			long start = System.nanoTime();
			task.run();
			return System.nanoTime() - start >= LONG_STEP_NANOS;
		}
		public void finish(boolean success) {
			synchronized (this) {finished = true;}
			Runnable remaining;
			while ((remaining = tasks.poll()) != null) vanilla.execute(remaining);
			while ((remaining = nextFrame.poll()) != null) vanilla.execute(remaining);
			synchronized (ACTIVE) {ACTIVE.remove(this);}
			wake();
			for (CompletableFuture<PreparedImage> image : images) image.thenAccept(PreparedImage::close);
			images.clear();
			GpuAtlas.discardAll(vanilla);
			ShaderPlan.discardAll(vanilla);
			AtlasReuse.finish(success);
			ReloadMetadata.clear();
			if (success) ReloadSound.completed();
		}
	}
	public final static class RetiredResources {
		private static final ConcurrentLinkedQueue<Runnable> PENDING = new ConcurrentLinkedQueue<>();
		public static void add(Runnable close) {PENDING.add(close);}
		public static void release(boolean all) {
			long until = System.nanoTime() + 1_000_000L;
			Runnable close;
			int count = 0;
			while ((close = PENDING.poll()) != null) {
				try {close.run();}
				catch (RuntimeException failure) {LOG.warn("[reLOADING] Cannot free old texture data", failure);}
				if (!all && (++count >= 32 || System.nanoTime() >= until)) return;
			}
		}
	}
	public final static class SaveBuffers {
		private static final class Buffers {
			int[] blocks = new int[0], biomes = new int[0];
			final int[] memo = new int[MEMO_SIZE], memoStamps = new int[MEMO_SIZE];
			int stamp;
			boolean uniform;
		}
		private static final int MEMO_SIZE = 256;
		private static final ThreadLocal<Buffers> BUFFERS = ThreadLocal.withInitial(Buffers::new);
		public static int[] ints(int size) {
			Buffers buffers = BUFFERS.get();
			if (buffers.blocks.length == size) return buffers.blocks;
			if (buffers.biomes.length == size) return buffers.biomes;
			if (size == 4096) return buffers.blocks = new int[size];
			if (size == 64) return buffers.biomes = new int[size];
			return new int[size];
		}
		public static void indices(PaletteStorage storage, int[] out) {
			Buffers buffers = BUFFERS.get();
			buffers.uniform = storage.getElementBits() == 0;
			if (!buffers.uniform) storage.writePaletteIndices(out);
		}
		public static void remap(int[] values, IntUnaryOperator remap) {
			Buffers buffers = BUFFERS.get();
			if (buffers.uniform) {
				buffers.uniform = false;
				remap.applyAsInt(0);
				return;
			}
			int[] memo = buffers.memo, stamps = buffers.memoStamps;
			if (++buffers.stamp == Integer.MAX_VALUE) {Arrays.fill(stamps, 0); buffers.stamp = 1;}
			int stamp = buffers.stamp, last = -1, lastResult = -1;
			for (int index = 0; index < values.length; index++) {
				int value = values[index];
				if (value >= MEMO_SIZE) {
					if (value != last) {last = value; lastResult = remap.applyAsInt(value);}
					values[index] = lastResult;
				} else if (stamps[value] == stamp) values[index] = memo[value];
				else {stamps[value] = stamp; values[index] = memo[value] = remap.applyAsInt(value);}
			}
		}
		public static PackedIntegerArray pack(int bits, int size, int[] values) {
			int perLong = 64 / bits;
			long mask = (1L << bits) - 1L;
			long[] words = new long[(size + perLong - 1) / perLong];
			int index = 0;
			for (int word = 0; word < words.length; word++) {
				int count = Math.min(perLong, size - index);
				long packed = 0L;
				for (int k = 0, shift = 0; k < count; k++, shift += bits) packed |= (values[index + k] & mask) << shift;
				words[word] = packed;
				index += count;
			}
			return new PackedIntegerArray(bits, size, words);
		}
	}
	public final static class SaveWaitScreen extends MessageScreen {
		private final @Nullable CallbackInfo cancellable;
		public SaveWaitScreen(Text text, @Nullable CallbackInfo cancellable) {
			super(text);
			this.cancellable = cancellable;
		}
		@Override protected void init() {
			super.init();
			if (cancellable != null) addDrawableChild(ButtonWidget.builder(ScreenTexts.BACK, button -> close()).dimensions(width - 105, height - 25, 100, 20).build());
		}
		@Override public boolean shouldCloseOnEsc() {return cancellable != null;}
		@Override public void close() {
			super.close();
			if (cancellable != null) cancellable.cancel();
		}
	}
	final static class SafeFiles {
		interface Writer {void write(Path path) throws IOException;}
		static void write(Path file, Writer writer) throws IOException {
			Files.createDirectories(file.getParent());
			Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
			writer.write(temporary);
			try {Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);}
			catch (AtomicMoveNotSupportedException ignored) {Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);}
		}
	}
	public final static class Settings {
		public static final Settings INSTANCE = load();
		public String soundFile = "minecraft:sounds/random/orb.ogg";
		public float soundVolume = 0.7F;
		public float soundPitch = 1.0F;
		public boolean soundOnlyOnStartup = true;
		public boolean waitForSpawnChunks = false;
		public boolean silenceAudioRetries = true;
		public boolean hideDimensionScreen = true;
		public boolean preloadPortalDestination = true;
		private static Settings load() {
			Path path = FabricLoader.getInstance().getConfigDir().resolve("reLOADING.txt");
			Settings value = new Settings();
			String text;
			try {
				text = Files.exists(path) ? Files.readString(path) : "";
			} catch (IOException | RuntimeException failure) {
				LOG.warn("[reLOADING] Cannot read reLOADING.txt, using the defaults", failure);
				return value;
			}
			Map<String, Field> fields = new LinkedHashMap<>();
			for (Field field : Settings.class.getDeclaredFields()) if (!Modifier.isStatic(field.getModifiers())) fields.put(field.getName(), field);
			Settings defaults = new Settings();
			Set<String> found = new HashSet<>();
			Set<String> unknown = new LinkedHashSet<>();
			Set<String> invalid = new LinkedHashSet<>();
			for (String line : (text.startsWith("\uFEFF") ? text.substring(1) : text).lines().map(String::strip).toList()) {
				if (line.isEmpty() || line.startsWith("#")) continue;
				int split = line.indexOf('=');
				String name = (split < 0 ? line : line.substring(0, split)).strip();
				Field field = fields.get(name);
				if (field == null) {unknown.add(name); continue;}
				found.add(name);
				Object read = split < 0 ? null : parse(field.getType(), line.substring(split + 1).strip());
				try {
					if (read == null) {invalid.add(name); field.set(value, field.get(defaults));}
					else {invalid.remove(name); field.set(value, read);}
				} catch (IllegalAccessException impossible) {throw new IllegalStateException(impossible);}
			}
			value.soundVolume = Math.clamp(value.soundVolume, 0, 1);
			value.soundPitch = Math.clamp(value.soundPitch, 0.25F, 4);
			if (!unknown.isEmpty()) LOG.warn("[reLOADING] reLOADING.txt: ignoring unknown setting {}", String.join(", ", unknown));
			if (!invalid.isEmpty()) LOG.warn("[reLOADING] reLOADING.txt: invalid value for {}, using the default until it is fixed", String.join(", ", invalid));
			List<String> missing = new ArrayList<>();
			for (Field field : fields.values()) {
				if (found.contains(field.getName())) continue;
				try {missing.add(field.getName() + "=" + field.get(defaults));}
				catch (IllegalAccessException impossible) {throw new IllegalStateException(impossible);}
			}
			if (!missing.isEmpty()) {
				String separator = text.contains("\r\n") ? "\r\n" : text.contains("\n") ? "\n" : System.lineSeparator();
				String added = (text.isEmpty() || text.endsWith("\n") ? "" : separator) + String.join(separator, missing) + separator;
				try {SafeFiles.write(path, temporary -> Files.writeString(temporary, text + added));}
				catch (IOException | RuntimeException failure) {LOG.warn("[reLOADING] Cannot update reLOADING.txt", failure);}
			}
			return value;
		}
		private static @Nullable Object parse(Class<?> type, String text) {
			if (type == String.class) return text;
			if (type == boolean.class) return text.equalsIgnoreCase("true") ? Boolean.TRUE : text.equalsIgnoreCase("false") ? Boolean.FALSE : null;
			if (type == float.class) {
				try {
					float number = Float.parseFloat(text);
					return Float.isFinite(number) ? number : null;
				} catch (NumberFormatException failure) {return null;}
			}
			throw new IllegalStateException("No reader for setting type " + type);
		}
	}
	public final static class ShaderPlan {
		public interface Holder {
			ShaderPlan reloading$shaderPlan();
			void reloading$shaderPlan(ShaderPlan plan);
		}
		public static final ThreadLocal<ShaderPlan> CURRENT = new ThreadLocal<>();
		private record Spec(String name, VertexFormat format) {}
		private static final List<Spec> SPECS = List.of(new Spec("particle", VertexFormats.POSITION_TEXTURE_COLOR_LIGHT), new Spec("position", VertexFormats.POSITION), new Spec("position_color", VertexFormats.POSITION_COLOR), new Spec("position_color_lightmap", VertexFormats.POSITION_COLOR_LIGHT), new Spec("position_color_tex_lightmap", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT), new Spec("position_tex", VertexFormats.POSITION_TEXTURE), new Spec("position_tex_color", VertexFormats.POSITION_TEXTURE_COLOR), new Spec("rendertype_solid", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_cutout_mipped", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_cutout", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_translucent", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_translucent_moving_block", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_armor_cutout_no_cull", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_solid", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_cutout", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_cutout_no_cull", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_cutout_no_cull_z_offset", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_item_entity_translucent_cull", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_translucent_cull", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_translucent", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_translucent_emissive", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_smooth_cutout", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_beacon_beam", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_entity_decal", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_no_outline", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_shadow", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_entity_alpha", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_eyes", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_energy_swirl", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL), new Spec("rendertype_leash", VertexFormats.POSITION_COLOR_LIGHT), new Spec("rendertype_water_mask", VertexFormats.POSITION), new Spec("rendertype_outline", VertexFormats.POSITION_TEXTURE_COLOR), new Spec("rendertype_armor_entity_glint", VertexFormats.POSITION_TEXTURE), new Spec("rendertype_glint_translucent", VertexFormats.POSITION_TEXTURE), new Spec("rendertype_glint", VertexFormats.POSITION_TEXTURE), new Spec("rendertype_entity_glint", VertexFormats.POSITION_TEXTURE), new Spec("rendertype_entity_glint_direct", VertexFormats.POSITION_TEXTURE), new Spec("rendertype_text", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT), new Spec("rendertype_text_background", VertexFormats.POSITION_COLOR_LIGHT), new Spec("rendertype_text_intensity", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT), new Spec("rendertype_text_see_through", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT), new Spec("rendertype_text_background_see_through", VertexFormats.POSITION_COLOR_LIGHT), new Spec("rendertype_text_intensity_see_through", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT), new Spec("rendertype_lightning", VertexFormats.POSITION_COLOR), new Spec("rendertype_tripwire", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_end_portal", VertexFormats.POSITION), new Spec("rendertype_end_gateway", VertexFormats.POSITION), new Spec("rendertype_clouds", VertexFormats.POSITION_TEXTURE_COLOR_NORMAL), new Spec("rendertype_lines", VertexFormats.LINES), new Spec("rendertype_crumbling", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL), new Spec("rendertype_gui", VertexFormats.POSITION_COLOR), new Spec("rendertype_gui_overlay", VertexFormats.POSITION_COLOR), new Spec("rendertype_gui_text_highlight", VertexFormats.POSITION_COLOR), new Spec("rendertype_gui_ghost_recipe_overlay", VertexFormats.POSITION_COLOR), new Spec("rendertype_breeze_wind", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL));
		private static final Set<ShaderPlan> PENDING = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
		private final Map<String, ShaderProgram> programs = new HashMap<>();
		private static final Map<ResourceFactory, byte[]> DIGESTS = Collections.synchronizedMap(new WeakHashMap<>());
		private static volatile byte[] installed;
		private byte[] digest;
		private boolean reuse;
		private final Set<ShaderProgram> reused = Collections.newSetFromMap(new IdentityHashMap<>());
		public static void prepared(ResourceFactory factory, ResourceManager manager) {
			try {
				Map<Identifier, Resource> files = manager.findResources("shaders", id -> true);
				MessageDigest sha = MessageDigest.getInstance("SHA-256");
				List<Identifier> ids = new ArrayList<>(files.keySet());
				ids.sort(null);
				byte[] separator = {0};
				for (Identifier id : ids) {
					sha.update(id.toString().getBytes(StandardCharsets.UTF_8));
					sha.update(separator);
					try (InputStream in = files.get(id).getInputStream()) {sha.update(in.readAllBytes());}
					sha.update(separator);
				}
				DIGESTS.put(factory, sha.digest());
			} catch (IOException | RuntimeException | NoSuchAlgorithmException failure) {}
		}
		public static void loaded() {if (CURRENT.get() == null) installed = null;}
		public ShaderProgram reusable(Map<String, ShaderProgram> current, String name, VertexFormat format) {
			if (!reuse) return null;
			ShaderProgram existing = current.get(name);
			if (existing == null || existing.getFormat() != format) return null;
			reused.add(existing);
			return existing;
		}
		public boolean keeps(ShaderProgram program) {return reused.contains(program);}
		public static CompletableFuture<ShaderPlan> compile(ResourceFactory resources, Executor executor) {
			ShaderPlan plan = new ShaderPlan();
			plan.digest = DIGESTS.get(resources);
			byte[] current = installed;
			if (plan.digest != null && current != null && Arrays.equals(plan.digest, current)) {
				plan.reuse = true;
				PENDING.add(plan);
				return CompletableFuture.completedFuture(plan);
			}
			ReloadWork owner = ReloadWork.current;
			List<Runnable> steps = new ArrayList<>();
			steps.add(() -> {
				if (owner.isFinished()) throw new CancellationException();
				List<ShaderStage> old = new ArrayList<>(ShaderStage.Type.FRAGMENT.getLoadedShaders().values());
				old.addAll(ShaderStage.Type.VERTEX.getLoadedShaders().values());
				old.forEach(ShaderStage::release);
			});
			for (Spec spec : SPECS) steps.add(() -> {
				if (owner.isFinished()) throw new CancellationException();
				try {plan.programs.put(spec.name(), new ShaderProgram(resources, spec.name(), spec.format()));}
				catch (IOException failure) {throw new UncheckedIOException(failure);}
			});
			return StepSequence.run(steps, executor).handle((unused, failure) -> {
				if (failure != null) {
					plan.programs.values().forEach(ShaderProgram::close);
					throw new CompletionException(failure);
				}
				PENDING.add(plan);
				return plan;
			});
		}
		private static final Map<String, VertexFormat> FORMATS = SPECS.stream().collect(Collectors.toUnmodifiableMap(Spec::name, Spec::format));
		public ShaderProgram take(String name, VertexFormat format) {
			return FORMATS.get(name) == format ? programs.remove(name) : null;
		}
		public void install(Runnable apply) {
			PENDING.remove(this);
			CURRENT.set(this);
			boolean done = false;
			try {apply.run(); done = true;}
			finally {
				installed = done ? digest : null;
				CURRENT.remove();
				programs.values().forEach(ShaderProgram::close);
				programs.clear();
				reused.clear();
			}
		}
		public static void discardAll(Executor render) {
			List<ShaderPlan> abandoned;
			synchronized (PENDING) {abandoned = List.copyOf(PENDING); PENDING.clear();}
			if (!abandoned.isEmpty()) render.execute(() -> abandoned.forEach(plan -> {
				plan.programs.values().forEach(ShaderProgram::close);
				plan.programs.clear();
			}));
		}
	}
	public final static class SoundReload {
		public static final ThreadLocal<Boolean> RESOURCE = ThreadLocal.withInitial(() -> false);
		private static final long PROBE_NANOS = 1_000_000_000L;
		private static final long RETRY_NANOS = 10_000_000_000L;
		public static boolean reopen(long device, String preferred, boolean directional) {
			if (device == 0 || ALC.getCapabilities().alcReopenDeviceSOFT == 0 || !ALC10.alcIsExtensionPresent(device, "ALC_SOFT_reopen_device")) return false;
			boolean hrtf = ALC10.alcIsExtensionPresent(device, "ALC_SOFT_HRTF") && ALC10.alcGetInteger(device, SOFTHRTF.ALC_NUM_HRTF_SPECIFIERS_SOFT) > 0;
			try (MemoryStack stack = MemoryStack.stackPush()) {
				IntBuffer attributes = stack.mallocInt(7);
				if (hrtf) attributes.put(SOFTHRTF.ALC_HRTF_SOFT).put(directional ? ALC10.ALC_TRUE : ALC10.ALC_FALSE).put(SOFTHRTF.ALC_HRTF_ID_SOFT).put(0);
				attributes.put(SOFTOutputLimiter.ALC_OUTPUT_LIMITER_SOFT).put(ALC10.ALC_TRUE).put(0).flip();
				for (String name : Stream.of(preferred, SoundEngine.findAvailableDeviceSpecifier(), null).skip(preferred == null ? 1 : 0).distinct().toList()) {
					if (SOFTReopenDevice.alcReopenDeviceSOFT(device, name, attributes)) return true;
					ALC10.alcGetError(device);
				}
			}
			return false;
		}
		public static final class Retry {
			private record Devices(List<String> names, @Nullable String fallback) {
				static Devices of(SoundEngine engine) {return new Devices(engine.getSoundDevices(), SoundEngine.findAvailableDeviceSpecifier());}
			}
			private record Probe(int failure, Devices devices) {}
			private final AtomicReference<Probe> probed = new AtomicReference<>();
			private final AtomicBoolean probing = new AtomicBoolean();
			private int failure;
			private Devices failedDevices;
			private long failedAt;
			private long probedAt;
			public boolean waiting() {return failedDevices != null;}
			public void started() {failedDevices = null;}
			public void failed(SoundEngine engine) {
				failure++;
				failedDevices = Devices.of(engine);
				failedAt = probedAt = System.nanoTime();
			}
			public boolean due(SoundEngine engine) {
				long now = System.nanoTime();
				if (now - probedAt >= PROBE_NANOS && probing.compareAndSet(false, true)) {
					probedAt = now;
					int mine = failure;
					try {
						Util.getIoWorkerExecutor().execute(() -> {
							try {probed.set(new Probe(mine, Devices.of(engine)));}
							finally {probing.set(false);}
						});
					} catch (RejectedExecutionException closing) {probing.set(false);}
				}
				Probe latest = probed.get();
				if (latest == null || latest.failure() != failure) return false;
				if (!latest.devices().equals(failedDevices)) return true;
				return !latest.devices().names().isEmpty() && now - failedAt >= RETRY_NANOS;
			}
		}
	}
	public final static class SpawnSearch {
		private record Prepared(long seed, Object settings, CompletableFuture<BlockPos> position) {}
		private static volatile Prepared prepared;
		static void compute(long seed, Object settings, NoiseConfig config) {
			Prepared mine = new Prepared(seed, settings, new CompletableFuture<>());
			prepared = mine;
			try {
				mine.position().complete(config.getMultiNoiseSampler().findBestSpawnPosition());
			} catch (RuntimeException | LinkageError failure) {
				mine.position().completeExceptionally(failure);
			}
		}
		static void discard() {prepared = null;}
		public static BlockPos take(ServerWorld world) {
			Prepared ready = prepared;
			if (ready == null || ready.seed() != world.getSeed() || !(world.getChunkManager().getChunkGenerator() instanceof NoiseChunkGenerator noise) || noise.getSettings().value() != ready.settings()) return null;
			prepared = null;
			try {
				return ready.position().join();
			} catch (RuntimeException failure) {
				return null;
			}
		}
	}
	public final static class StartupBackdrop {
		private static CompletableFuture<List<String>> preparing = CompletableFuture.completedFuture(null);
		public static void prepareBeforeWindow(MinecraftClient client) {
			if (!MinimalMenuUi.bootstrapAllowed) return;
			WindowBackdrop.prepareLibraries();
			CompletableFuture<List<String>> result = new CompletableFuture<>();
			preparing = result;
			Thread thread = Thread.ofPlatform().name("reLOADING-startup-packs").daemon().unstarted(() -> {
				try {
					client.getResourcePackManager().scanPacks();
					client.options.addResourcePackProfilesToManager(client.getResourcePackManager());
					ResourceManager resources = StartupPacks.prepare(client.getResourcePackManager());
					MenuWarmup.menu(resources);
					result.complete(List.copyOf(client.options.resourcePacks));
				} catch (Throwable failure) {
					StartupPacks.close();
					MenuWarmup.clear();
					LOG.warn("[reLOADING] Cannot prepare selected packs before the window, keeping normal pack discovery", failure);
					result.complete(null);
				}
			});
			thread.setContextClassLoader(StartupBackdrop.class.getClassLoader());
			thread.start();
		}
		public static List<String> awaitPrepared() {return preparing.join();}
		public static void show(MinecraftClient client) {
			if (!MinimalMenuUi.bootstrapAllowed) return;
			try {
				ResourceManager resources = StartupPacks.bind(client.getResourceManager(), client.getResourcePackManager());
				MenuWarmup.menu(resources);
				if (!WindowBackdrop.presented || !WindowBackdrop.matches(resources)) WindowBackdrop.repaint(client.getWindow().getHandle());
			} catch (RuntimeException | LinkageError failure) {
				LOG.warn("[reLOADING] Cannot present the early panorama, continuing normal menu initialization", failure);
			}
		}
		public static void close() {MenuWarmup.settle(); StartupPacks.close();}
	}
	public final static class StartupDiagnostics {
		private static volatile CompletableFuture<String> description;
		public static void start() {
			CompletableFuture<String> result = new CompletableFuture<>();
			description = result;
			AfterMenu.run(() -> {
				String text = "<unknown>";
				try {
					text = windowsDescription();
					if (text == null) {
						CentralProcessor cpu = new SystemInfo().getHardware().getProcessor();
						text = describe(cpu.getLogicalProcessorCount(), cpu.getProcessorIdentifier().getName());
					}
				} catch (Throwable ignored) {
				}
				result.complete(text);
			});
		}
		private static String windowsDescription() {
			if (!Platform.isWindows()) return null;
			String name = Advapi32Util.registryGetStringValue(WinReg.HKEY_LOCAL_MACHINE, "HARDWARE\\DESCRIPTION\\System\\CentralProcessor\\0", "ProcessorNameString");
			return describe(Runtime.getRuntime().availableProcessors(), name);
		}
		private static String describe(int logicalProcessors, String name) {
			return String.format(Locale.ROOT, "%dx %s", logicalProcessors, name).replaceAll("\\s+", " ");
		}
		public static String description() {
			CompletableFuture<String> result = description;
			return result == null ? null : result.getNow("<unknown>");
		}
	}
	public final static class StartupPacks {
		private static List<ResourcePack> packs;
		private static LifecycledResourceManagerImpl resources;
		private static ResourceManager owner;
		private static ResourcePackManager selectedBy;
		private static List<String> selection;
		public static LifecycledResourceManagerImpl prepare(ResourcePackManager manager) {
			LifecycledResourceManagerImpl prepared = begin(null, manager.createResourcePacks());
			selectedBy = manager;
			selection = List.copyOf(manager.getEnabledIds());
			return prepared;
		}
		public static boolean prepared(ResourcePackManager manager) {
			return resources != null && selectedBy == manager;
		}
		public static LifecycledResourceManagerImpl bind(ResourceManager manager, ResourcePackManager packManager) {
			if (prepared(packManager) && selection.equals(List.copyOf(packManager.getEnabledIds())) && owner == null) {
				owner = manager;
				return resources;
			}
			close();
			return begin(manager, packManager.createResourcePacks());
		}
		private static LifecycledResourceManagerImpl begin(ResourceManager manager, List<ResourcePack> selected) {
			owner = manager;
			packs = List.copyOf(selected);
			try {return resources = new LifecycledResourceManagerImpl(ResourceType.CLIENT_RESOURCES, packs);}
			catch (RuntimeException | LinkageError failure) {
				for (ResourcePack pack : packs) {
					try {pack.close();}
					catch (RuntimeException closeFailure) {failure.addSuppressed(closeFailure);}
				}
				packs = null; owner = null;
				throw failure;
			}
		}
		public static List<ResourcePack> selected() {return packs;}
		public static ResourceManager view(ResourceManager manager) {return owner == manager ? resources : null;}
		public static LifecycledResourceManagerImpl take(ResourceManager manager, ResourceType type, List<ResourcePack> selected) {
			if (owner != manager || type != ResourceType.CLIENT_RESOURCES) return null;
			LifecycledResourceManagerImpl result = resources;
			boolean same = sameInstances(packs, selected);
			if (!same) {
				MinimalMenuUi.settleStartup(resources);
				MenuWarmup.settle();
				for (ResourcePack pack : packs) if (selected.stream().noneMatch(current -> current == pack)) pack.close();
			}
			forget();
			return same ? result : null;
		}
		public static void close() {
			if (resources != null) {MinimalMenuUi.settleStartup(resources); MenuWarmup.settle(); resources.close();}
			forget();
		}
		private static void forget() {packs = null; resources = null; owner = null; selectedBy = null; selection = null;}
	}
	public final static class StartupPhases {
		private static volatile @Nullable StartupPhases pending;
		private volatile @Nullable List<ResourceReloader> remaining;
		public static void offer(@Nullable StartupPhases phases) {pending = phases;}
		public static void withdraw(StartupPhases phases) {if (pending == phases) pending = null;}
		public static List<ResourceReloader> sortPending(List<ResourceReloader> listeners) {
			StartupPhases phases = pending;
			if (phases == null || listeners.stream().noneMatch(listener -> listener instanceof ShaderPlan.Holder)) return listeners;
			pending = null;
			List<ResourceReloader> menu = new ArrayList<>(), rest = new ArrayList<>();
			for (ResourceReloader listener : listeners) {
				if (EarlyStartup.menuBit(listener) != 0) menu.add(listener);
				else rest.add(listener);
			}
			phases.remaining = List.copyOf(rest);
			return menu;
		}
	}
	public final static class StartupReload implements ResourceReload {
		private final ResourceReload menu;
		private final StartupPhases phases;
		private volatile ResourceReload rest;
		private final CompletableFuture<?> completion;
		public StartupReload(ResourceReload menu, StartupPhases phases, Function<List<ResourceReloader>, ResourceReload> startRest, Executor render, Runnable menuReady) {
			this.menu = menu;
			this.phases = phases;
			CompletableFuture<?> menuDone = menu.whenComplete().thenRun(menuReady);
			CompletableFuture<?> started = CompletableFuture.anyOf(menuDone, EarlyStartup.MENU_PRESENTED).thenComposeAsync(unused -> {
				StartupPhases.withdraw(phases);
				List<ResourceReloader> listeners = phases.remaining;
				if (listeners == null) return CompletableFuture.completedFuture(null);
				ResourceReload next = startRest.apply(listeners);
				rest = next;
				return next.whenComplete();
			}, render);
			completion = CompletableFuture.allOf(menuDone, started);
		}
		@Override public CompletableFuture<?> whenComplete() {return completion;}
		@Override public float getProgress() {
			ResourceReload next = rest;
			if (next != null) return 0.2F + next.getProgress() * 0.8F;
			return phases.remaining == null ? menu.getProgress() : menu.getProgress() * 0.2F;
		}
	}
	public final static class StartupShapes {
		private static volatile boolean deferring = true;
		private static List<BlockState> deferred = new ArrayList<>(32768);
		private static final AtomicBoolean CLAIMED = new AtomicBoolean(), STARTED = new AtomicBoolean();
		private static final CompletableFuture<Void> BUILT = new CompletableFuture<>();
		public static boolean defer(BlockState state) {
			if (!deferring) return false;
			synchronized (StartupShapes.class) {
				if (!deferring) return false;
				deferred.add(state);
				return true;
			}
		}
		public static void bootstrapped() {
			stopDeferring();
			boolean none;
			synchronized (StartupShapes.class) {none = deferred == null || deferred.isEmpty();}
			if (none && CLAIMED.compareAndSet(false, true)) {
				synchronized (StartupShapes.class) {deferred = null;}
				BUILT.complete(null);
			}
		}
		public static void prepare() {
			if (deferring || CLAIMED.get() || !STARTED.compareAndSet(false, true)) return;
			Thread.ofPlatform().name("reLOADING-startup-shapes").daemon().priority(Thread.MIN_PRIORITY).start(StartupShapes::build);
		}
		public static void await() {
			stopDeferring();
			build();
			BUILT.join();
		}
		public static void beforeFullRebuild() {
			stopDeferring();
			if (CLAIMED.compareAndSet(false, true)) {
				synchronized (StartupShapes.class) {deferred = null;}
				BUILT.complete(null);
			} else BUILT.join();
		}
		private static void stopDeferring() {
			synchronized (StartupShapes.class) {deferring = false;}
		}
		private static void build() {
			if (!CLAIMED.compareAndSet(false, true)) return;
			List<BlockState> states;
			synchronized (StartupShapes.class) {states = deferred; deferred = null;}
			try {
				for (BlockState state : states) state.initShapeCache();
			} catch (RuntimeException | LinkageError failure) {
				LOG.warn("[reLOADING] Cannot build the block shape caches skipped during startup", failure);
			} finally {
				BUILT.complete(null);
			}
		}
	}
	public final static class StrongholdPrecompute {
		private record Key(long seed, RegistryEntry<?> settings, Set<?> biomes, RegistryEntry<?> structureSet) {}
		private static final ThreadLocal<Integer> PRECOMPUTING = new ThreadLocal<>();
		private static volatile int generation;
		private static final Map<StructurePlacementCalculator, ChunkGenerator> GENERATORS = Collections.synchronizedMap(new WeakHashMap<>());
		private static final class Search {
			final int generation;
			volatile boolean needed;
			CompletableFuture<List<ChunkPos>> positions;
			Search(int generation, boolean needed) {this.generation = generation; this.needed = needed;}
		}
		private static final Map<Key, Search> READY = new HashMap<>();
		public static void start(GeneratorOptionsHolder holder, long seed) {
			int mine;
			synchronized (StrongholdPrecompute.class) {mine = ++generation; READY.clear();}
			try {
				ChunkGenerator generator = holder.selectedDimensions().getChunkGenerator();
				if (!(generator instanceof NoiseChunkGenerator noise)) return;
				DynamicRegistryManager registries = holder.getCombinedRegistryManager();
				NoiseConfig config = NoiseConfig.create(noise.getSettings().value(), registries.getWrapperOrThrow(RegistryKeys.NOISE_PARAMETERS), seed);
				StructurePlacementCalculator calculator = generator.createStructurePlacementCalculator(registries.getWrapperOrThrow(RegistryKeys.STRUCTURE_SET), config, seed);
				PRECOMPUTING.set(mine);
				try {calculator.tryCalculate();}
				finally {PRECOMPUTING.remove();}
				if (mine == generation) SpawnSearch.compute(seed, noise.getSettings().value(), config);
			} catch (RuntimeException | LinkageError failure) {}
		}
		public static void created(StructurePlacementCalculator calculator, ChunkGenerator generator) {
			GENERATORS.put(calculator, generator);
		}
		public static synchronized void discard() {
			generation++;
			READY.clear();
			SpawnSearch.discard();
		}
		public static CompletableFuture<List<ChunkPos>> positions(StructurePlacementCalculator calculator, long seed, BiomeSource biomes, RegistryEntry<StructureSet> structureSet, Supplier<CompletableFuture<List<ChunkPos>>> original) {
			Key key = key(calculator, seed, biomes, structureSet);
			Integer precomputing = PRECOMPUTING.get();
			if (precomputing != null) {
				Search search = new Search(precomputing, false);
				search.positions = onSearchThreads(search, original);
				synchronized (StrongholdPrecompute.class) {if (key != null && precomputing == generation) READY.put(key, search);}
				return search.positions;
			}
			CompletableFuture<List<ChunkPos>> ready = key == null ? null : claim(key);
			if (ready != null && !ready.isCompletedExceptionally()) {
				whileWaiting(ready);
				return ready;
			}
			CompletableFuture<List<ChunkPos>> computing = onSearchThreads(new Search(0, true), original);
			whileWaiting(computing);
			return computing;
		}
		private static synchronized CompletableFuture<List<ChunkPos>> claim(Key key) {
			Search search = READY.remove(key);
			if (search == null) return null;
			search.needed = true;
			return search.positions;
		}
		private static final ThreadLocal<Search> SEARCH = new ThreadLocal<>();
		private static ExecutorService searchThreads;
		private static CompletableFuture<List<ChunkPos>> onSearchThreads(Search search, Supplier<CompletableFuture<List<ChunkPos>>> original) {
			SEARCH.set(search);
			try {return original.get();}
			finally {SEARCH.remove();}
		}
		public static ExecutorService searchExecutor(ExecutorService vanilla) {
			Search search = SEARCH.get();
			if (search == null) return vanilla;
			return search.needed ? searchThreads() : new Discardable(searchThreads(), search);
		}
		private static final class Discardable extends AbstractExecutorService {
			private final ExecutorService delegate;
			private final Search search;
			Discardable(ExecutorService delegate, Search search) {this.delegate = delegate; this.search = search;}
			@Override public void execute(Runnable task) {delegate.execute(() -> {if (generation == search.generation || search.needed) task.run();});}
			@Override public void shutdown() {}
			@Override public List<Runnable> shutdownNow() {return List.of();}
			@Override public boolean isShutdown() {return false;}
			@Override public boolean isTerminated() {return false;}
			@Override public boolean awaitTermination(long timeout, TimeUnit unit) {return false;}
		}
		private static int boosted;
		private static void whileWaiting(CompletableFuture<?> positions) {
			if (positions.isDone()) return;
			synchronized (StrongholdPrecompute.class) {
				ThreadPoolExecutor pool = (ThreadPoolExecutor)searchThreads();
				if (boosted++ == 0) {
					int all = Math.max(1, Runtime.getRuntime().availableProcessors());
					pool.setMaximumPoolSize(Math.max(all, pool.getMaximumPoolSize()));
					pool.setCorePoolSize(all);
					synchronized (SEARCH_THREADS) {for (Thread thread : SEARCH_THREADS) thread.setPriority(Thread.NORM_PRIORITY);}
				}
			}
			positions.whenComplete((done, failure) -> {
				synchronized (StrongholdPrecompute.class) {
					if (--boosted > 0) return;
					ThreadPoolExecutor pool = (ThreadPoolExecutor)searchThreads();
					pool.setCorePoolSize(SEARCH_THREADS_DEFAULT);
					pool.setMaximumPoolSize(SEARCH_THREADS_DEFAULT);
					synchronized (SEARCH_THREADS) {for (Thread thread : SEARCH_THREADS) thread.setPriority(Thread.NORM_PRIORITY - 1);}
				}
			});
		}
		private static final int SEARCH_THREADS_DEFAULT = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
		private static final Set<Thread> SEARCH_THREADS = Collections.newSetFromMap(new WeakHashMap<>());
		private static synchronized ExecutorService searchThreads() {
			if (searchThreads == null) {
				int threads = SEARCH_THREADS_DEFAULT;
				AtomicInteger number = new AtomicInteger();
				ThreadPoolExecutor pool = new ThreadPoolExecutor(threads, threads, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), task -> {
					Thread thread = Thread.ofPlatform().name("reLOADING-stronghold-search-" + number.incrementAndGet()).daemon().unstarted(task);
					synchronized (StrongholdPrecompute.class) {thread.setPriority(boosted > 0 ? Thread.NORM_PRIORITY : Thread.NORM_PRIORITY - 1);}
					synchronized (SEARCH_THREADS) {SEARCH_THREADS.add(thread);}
					return thread;
				});
				pool.allowCoreThreadTimeOut(true);
				searchThreads = pool;
			}
			return searchThreads;
		}
		private static Key key(StructurePlacementCalculator calculator, long seed, BiomeSource biomes, RegistryEntry<StructureSet> structureSet) {
			if (!(GENERATORS.get(calculator) instanceof NoiseChunkGenerator noise)) return null;
			return new Key(seed, noise.getSettings(), Set.copyOf(biomes.getBiomes()), structureSet);
		}
	}
	public final static class TerrainSkip {
		public interface StateAccess {boolean reloading$chunksComing();}
		public interface HandlerAccess {@Nullable WorldLoadingState reloading$worldLoadingState();}
		public static boolean joining;
		public static boolean hidden;
		public static boolean canHide() {
			MinecraftClient client = MinecraftClient.getInstance();
			return Settings.INSTANCE.hideDimensionScreen && client.world != null && (client.currentScreen == null || client.currentScreen instanceof DeathScreen || client.currentScreen instanceof DeathScreen.TitleScreenConfirmScreen);
		}
		public static boolean canClose() {
			MinecraftClient client = MinecraftClient.getInstance();
			if (joining || client.world == null || client.player == null) return false;
			ClientPlayNetworkHandler handler = client.getNetworkHandler();
			if (handler == null) return false;
			WorldLoadingState state = ((HandlerAccess)handler).reloading$worldLoadingState();
			return state != null && ((StateAccess)state).reloading$chunksComing();
		}
	}
	public interface TextureCompletion {
		CompletableFuture<Void> reloading$textureCompletion();
		boolean reloading$textureIdle();
	}
	final static class TextureNames {
		private static final int[] NAMES = new int[256];
		private static int left;
		static int next() {
			if (left == 0) {
				GlStateManager._genTextures(NAMES);
				left = NAMES.length;
			}
			return NAMES[--left];
		}
	}
	public final static class TrackedResources implements ResourceManager {
		private static final Map<ResourceManager, Cache> CACHES = Collections.synchronizedMap(new WeakHashMap<>());
		private record StackKey(Identifier id, boolean all) {}
		private record PayloadKey(ResourcePack pack, Identifier id) {
			@Override public boolean equals(Object other) {return other instanceof PayloadKey key && pack == key.pack && id.equals(key.id);}
			@Override public int hashCode() {return 31 * System.identityHashCode(pack) + id.hashCode();}
		}
		private static final class Cache {
			final Map<StackKey, byte[]> stacks = new ConcurrentHashMap<>(8192);
			final Map<PayloadKey, byte[]> payloads = new ConcurrentHashMap<>(1024);
		}
		private record Recorded(Query query, List<Identifier> ids) {}
		private final ResourceManager delegate;
		private final Cache cache;
		private final List<Recorded> queries = Collections.synchronizedList(new ArrayList<>());
		public volatile boolean trackable = true;
		public record Query(Identifier id, String directory, Predicate<Identifier> predicate, boolean all) {
			private List<Identifier> ids(ResourceManager manager) {
				if (id != null) return List.of(id);
				return sorted(all ? manager.findAllResources(directory, predicate).keySet() : manager.findResources(directory, predicate).keySet());
			}
			private byte[] fingerprint(ResourceManager manager, Cache cache, List<Identifier> ids) {
				MessageDigest digest = digest();
				for (Identifier input : ids) {
					put(digest, input.toString());
					digest.update(stack(manager, cache, input, all));
					if (!input.getPath().endsWith(".mcmeta")) digest.update(stack(manager, cache, input.withSuffixedPath(".mcmeta"), true));
				}
				return digest.digest();
			}
		}
		public record Probe(Query query, byte[] fingerprint) {}
		public TrackedResources(ResourceManager manager) {
			delegate = manager;
			synchronized (CACHES) {cache = CACHES.computeIfAbsent(manager, key -> new Cache());}
		}
		public static void clearCaches() {CACHES.clear();}
		public boolean matches(List<Probe> old) {
			for (Probe probe : old) {
				Query query = probe.query();
				if (!MessageDigest.isEqual(probe.fingerprint(), query.fingerprint(delegate, cache, query.ids(delegate)))) return false;
			}
			return !old.isEmpty();
		}
		public List<Probe> probes() {
			if (!trackable) return List.of();
			List<Recorded> snapshot;
			synchronized (queries) {snapshot = List.copyOf(queries);}
			List<Probe> result = new ArrayList<>(snapshot.size());
			try {
				for (Recorded input : snapshot) result.add(new Probe(input.query(), input.query().fingerprint(delegate, cache, input.ids())));
			} catch (RuntimeException failure) {
				trackable = false;
			}
			return trackable ? List.copyOf(result) : List.of();
		}
		private static List<Identifier> sorted(Set<Identifier> ids) {return ids.stream().sorted(Comparator.comparing(Identifier::toString)).toList();}
		private void record(Query query, List<Identifier> ids) {if (trackable) queries.add(new Recorded(query, ids));}
		private Resource track(Identifier id, Resource source) {
			if (!trackable) return source;
			if (source.getClass() != Resource.class) {trackable = false; return source;}
			if (PackSources.key(source) != null) return source;
			PayloadKey key = new PayloadKey(source.getPack(), id);
			return new Resource(source.getPack(), source::getInputStream, source::getMetadata) {
				@Override public InputStream getInputStream() throws IOException {
					InputStream input = source.getInputStream();
					return cache.payloads.containsKey(key) ? input : new HashingInput(input, key);
				}
			};
		}
		@Override public Optional<Resource> getResource(Identifier id) {
			Optional<Resource> result = delegate.getResource(id);
			record(new Query(id, null, null, false), List.of(id));
			return result.map(resource -> track(id, resource));
		}
		@Override public List<Resource> getAllResources(Identifier id) {
			List<Resource> result = delegate.getAllResources(id);
			if (!trackable) return result;
			record(new Query(id, null, null, true), List.of(id));
			return result.stream().map(resource -> track(id, resource)).toList();
		}
		@Override public Map<Identifier, Resource> findResources(String path, Predicate<Identifier> predicate) {
			Map<Identifier, Resource> result = delegate.findResources(path, predicate);
			if (!trackable) return result;
			record(new Query(null, path, predicate, false), sorted(result.keySet()));
			Map<Identifier, Resource> tracked = new HashMap<>(result.size());
			result.forEach((id, resource) -> tracked.put(id, track(id, resource)));
			return tracked;
		}
		@Override public Map<Identifier, List<Resource>> findAllResources(String path, Predicate<Identifier> predicate) {
			Map<Identifier, List<Resource>> result = delegate.findAllResources(path, predicate);
			if (!trackable) return result;
			record(new Query(null, path, predicate, true), sorted(result.keySet()));
			Map<Identifier, List<Resource>> tracked = new HashMap<>(result.size());
			result.forEach((id, resources) -> tracked.put(id, resources.stream().map(resource -> track(id, resource)).toList()));
			return tracked;
		}
		@Override public Set<String> getAllNamespaces() {trackable = false; return delegate.getAllNamespaces();}
		@Override public Stream<ResourcePack> streamResourcePacks() {trackable = false; return delegate.streamResourcePacks();}
		private final class HashingInput extends FilterInputStream {
			private final PayloadKey key;
			private MessageDigest hash = digest(), marked;
			private boolean done, broken, closed;
			HashingInput(InputStream input, PayloadKey key) {super(input); this.key = key;}
			private void finish() {if (!done && !broken) {cache.payloads.putIfAbsent(key, hash.digest()); done = true;}}
			@Override public int read() throws IOException {
				int value = in.read();
				if (value < 0) finish(); else if (!done) hash.update((byte)value);
				return value;
			}
			@Override public int read(byte[] bytes, int offset, int length) throws IOException {
				int count = in.read(bytes, offset, length);
				if (count < 0) finish(); else if (!done) hash.update(bytes, offset, count);
				return count;
			}
			@Override public long skip(long amount) throws IOException {
				byte[] buffer = new byte[(int)Math.min(8192, Math.max(1, amount))];
				long skipped = 0;
				while (skipped < amount) {
					int count = read(buffer, 0, (int)Math.min(buffer.length, amount - skipped));
					if (count < 0) break;
					if (count == 0) {if (read() < 0) break; skipped++;} else skipped += count;
				}
				return skipped;
			}
			@Override public synchronized void mark(int limit) {
				in.mark(limit);
				try {marked = (MessageDigest)hash.clone();}
				catch (CloneNotSupportedException failure) {marked = null; trackable = false;}
			}
			@Override public synchronized void reset() throws IOException {
				in.reset();
				try {
					if (marked == null) {broken = true; trackable = false;}
					else {hash = (MessageDigest)marked.clone(); done = false;}
				} catch (CloneNotSupportedException failure) {broken = true; trackable = false;}
			}
			@Override public void close() throws IOException {
				if (closed) return;
				closed = true;
				try {
					if (!done) skip(Long.MAX_VALUE);
				} catch (IOException failure) {broken = true; trackable = false;}
				finally {in.close();}
			}
		}
		private static byte[] stack(ResourceManager manager, Cache cache, Identifier id, boolean all) {
			StackKey key = new StackKey(id, all);
			byte[] known = cache.stacks.get(key);
			if (known != null) return known;
			byte[] computed = computeStack(manager, cache, id, all);
			known = cache.stacks.putIfAbsent(key, computed);
			return known != null ? known : computed;
		}
		private static byte[] computeStack(ResourceManager manager, Cache cache, Identifier id, boolean all) {
			MessageDigest digest = digest();
			List<Resource> resources = all ? manager.getAllResources(id) : manager.getResource(id).map(List::of).orElse(List.of());
			put(digest, Integer.toString(resources.size()));
			for (Resource resource : resources) {
				put(digest, resource.getPackId());
				Object origin = PackSources.key(resource);
				if (origin != null) {
					put(digest, "pack-origin");
					put(digest, origin.toString());
					continue;
				}
				put(digest, "content-fallback");
				PayloadKey payload = new PayloadKey(resource.getPack(), id);
				byte[] content = cache.payloads.get(payload);
				if (content == null) {
					try (InputStream input = resource.getInputStream()) {
						MessageDigest bytes = digest();
						byte[] buffer = new byte[16384];
						int length;
						while ((length = input.read(buffer)) != -1) bytes.update(buffer, 0, length);
						content = bytes.digest();
					} catch (IOException failure) {throw new UncheckedIOException(failure);}
					byte[] raced = cache.payloads.putIfAbsent(payload, content);
					if (raced != null) content = raced;
				}
				digest.update(content);
			}
			return digest.digest();
		}
		private static void put(MessageDigest digest, String text) {
			byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
			digest.update((byte)(bytes.length >>> 24)); digest.update((byte)(bytes.length >>> 16));
			digest.update((byte)(bytes.length >>> 8)); digest.update((byte)bytes.length); digest.update(bytes);
		}
		private static MessageDigest digest() {
			try {return MessageDigest.getInstance("SHA-256");}
			catch (NoSuchAlgorithmException failure) {throw new AssertionError(failure);}
		}
	}
	public final static class UnihexReader {
		private static final byte[] DIGITS = new byte[256];
		static {
			Arrays.fill(DIGITS, (byte)-1);
			for (int digit = 0; digit < 16; digit++) DIGITS[digit < 10 ? '0' + digit : 'A' + digit - 10] = (byte)digit;
		}
		public static void read(InputStream input, UnihexFont.BitmapGlyphConsumer consumer) throws IOException {
			Bytes bytes = new Bytes(input);
			byte[] line = new byte[128];
			for (int number = 0; ; number++) {
				int size = bytes.until(':', line);
				if (size == 0 && bytes.eof) return;
				if (bytes.eof || size < 4 || size > 6) throw new IllegalArgumentException("Invalid entry at line " + number + ": expected 4, 5 or 6 hex digits followed by a colon");
				int codepoint = hex(line, 0, size, number);
				size = bytes.until('\n', line);
				if (size != 32 && size != 64 && size != 96 && size != 128) throw new IllegalArgumentException("Invalid entry at line " + number + ": expected hex number describing (8,16,24,32) x 16 bitmap, followed by a new line");
				int digits = size / 16;
				UnihexFont.BitmapGlyph glyph;
				if (digits == 2) {
					byte[] rows = new byte[16];
					for (int row = 0; row < 16; row++) rows[row] = (byte)hex(line, row * digits, digits, number);
					glyph = new Narrow(rows);
				} else if (digits == 4) {
					short[] rows = new short[16];
					for (int row = 0; row < 16; row++) rows[row] = (short)hex(line, row * digits, digits, number);
					glyph = new Medium(rows);
				} else {
					int[] rows = new int[16];
					for (int row = 0; row < 16; row++) rows[row] = hex(line, row * digits, digits, number) << (32 - digits * 4);
					glyph = new Wide(rows, digits * 4);
				}
				consumer.accept(codepoint, glyph);
			}
		}
		private static int hex(byte[] bytes, int start, int count, int line) {
			int result = 0;
			for (int index = start; index < start + count; index++) {
				int digit = DIGITS[bytes[index] & 255];
				if (digit < 0) throw new IllegalArgumentException("Invalid entry at line " + line + ": expected hex digit, got " + (char)bytes[index]);
				result = result << 4 | digit;
			}
			return result;
		}
		private record Narrow(byte[] rows) implements UnihexFont.BitmapGlyph {
			@Override public int getPixels(int row) {return rows[row] << 24;}
			@Override public int bitWidth() {return 8;}
		}
		private record Medium(short[] rows) implements UnihexFont.BitmapGlyph {
			@Override public int getPixels(int row) {return rows[row] << 16;}
			@Override public int bitWidth() {return 16;}
		}
		private record Wide(int[] rows, int bitWidth) implements UnihexFont.BitmapGlyph {
			@Override public int getPixels(int row) {return rows[row];}
		}
		private static final class Bytes {
			private final InputStream input;
			private final byte[] buffer = new byte[8192];
			private int position;
			private int limit;
			private boolean eof;
			private Bytes(InputStream input) {this.input = input;}
			private int next() throws IOException {
				if (position == limit) {
					limit = input.read(buffer);
					position = 0;
					if (limit < 0) {limit = 0; return -1;}
				}
				return buffer[position++] & 255;
			}
			private int until(int delimiter, byte[] line) throws IOException {
				int size = 0;
				for (int value; (value = next()) >= 0; ) {
					if (value == delimiter) return size;
					if (size < line.length) line[size] = (byte)value;
					size++;
				}
				eof = true;
				return size;
			}
		}
	}
	public final static class StepSequence {
		public static CompletableFuture<Void> run(List<Runnable> steps, Executor executor) {
			CompletableFuture<Void> future = CompletableFuture.completedFuture(null);
			for (Runnable step : steps) future = future.thenRunAsync(step, executor);
			return future;
		}
	}
	public final static class WindowBackdrop {
		public interface Pixels {long reloading$address();}
		private static final String VERTEX = """
            #version 150
            in vec3 Position;
            in vec2 UV0;
            uniform mat4 ProjMat;
            uniform mat4 ModelViewMat;
            out vec2 texCoord;
            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                texCoord = UV0;
            }
            """;
		private static final String FRAGMENT = """
            #version 150
            uniform sampler2D Sampler0;
            in vec2 texCoord;
            out vec4 fragColor;
            void main() {
                fragColor = texture(Sampler0, texCoord);
            }
            """;
		private static final float[] POSITIONS = {-1,-1,1, -1,1,1, 1,1,1, 1,-1,1, 1,-1,1, 1,1,1, 1,1,-1, 1,-1,-1, 1,-1,-1, 1,1,-1, -1,1,-1, -1,-1,-1, -1,-1,-1, -1,1,-1, -1,1,1, -1,-1,1, -1,-1,-1, -1,-1,1, 1,-1,1, 1,-1,-1, -1,1,1, -1,1,-1, 1,1,-1, 1,1,1};
		private static final Set<String> CORE = Set.of("OpenGL11", "OpenGL12", "OpenGL13", "OpenGL14", "OpenGL15", "OpenGL20", "OpenGL21", "OpenGL30", "OpenGL31", "OpenGL32");
		private static final IntFunction<PointerBuffer> BUFFERS = BufferUtils::createPointerBuffer;
		private static volatile MethodHandle coreCapabilities;
		private static boolean glPrepared;
		private static synchronized void prepareGl() {
			if (glPrepared) return;
			glPrepared = true;
			try {
				coreCapabilities = MethodHandles.privateLookupIn(GLCapabilities.class, MethodHandles.lookup()).findConstructor(GLCapabilities.class, MethodType.methodType(void.class, FunctionProvider.class, Set.class, boolean.class, IntFunction.class));
			} catch (ReflectiveOperationException | RuntimeException failure) {}
		}
		public static void showBeforeGl(long window) {
			prepareGl();
			MethodHandle constructor = coreCapabilities;
			if (constructor == null) return;
			GLCapabilities previous;
			try {previous = GL.getCapabilities();}
			catch (IllegalStateException ignored) {previous = null;}
			try {
				GLCapabilities core = (GLCapabilities)constructor.invokeExact(GL.getFunctionProvider(), CORE, true, BUFFERS);
				if (!core.OpenGL32) return;
				GL.setCapabilities(core);
				show(window);
			} catch (Throwable failure) {
				if (failure instanceof VirtualMachineError fatal) throw fatal;
			} finally {GL.setCapabilities(previous);}
		}
		private static int shader(int type, String source) throws IOException {
			int shader = GL20.glCreateShader(type);
			GL20.glShaderSource(shader, source); GL20.glCompileShader(shader);
			if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) != GL11.GL_TRUE) {
				String error = GL20.glGetShaderInfoLog(shader); GL20.glDeleteShader(shader);
				throw new IOException("Cannot compile startup panorama: " + error);
			}
			return shader;
		}
		private static int program() throws IOException {
			int vertex = shader(GL20.GL_VERTEX_SHADER, VERTEX), fragment = 0, program = 0;
			try {
				fragment = shader(GL20.GL_FRAGMENT_SHADER, FRAGMENT); program = GL20.glCreateProgram();
				GL20.glAttachShader(program, vertex); GL20.glAttachShader(program, fragment);
				GL20.glBindAttribLocation(program, 0, "Position"); GL20.glBindAttribLocation(program, 1, "UV0");
				GL30.glBindFragDataLocation(program, 0, "fragColor");
				GL20.glLinkProgram(program);
				if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) != GL11.GL_TRUE)
					throw new IOException("Cannot link startup panorama: " + GL20.glGetProgramInfoLog(program));
				return program;
			} catch (IOException | RuntimeException | Error failure) {
				if (program != 0) GL20.glDeleteProgram(program);
				throw failure;
			} finally {
				GL20.glDeleteShader(vertex);
				if (fragment != 0) GL20.glDeleteShader(fragment);
			}
		}
		public static boolean presented;
		private static final Map<Identifier, ResourcePack> SOURCES = new HashMap<>();
		public static void prepareLibraries() {
			CompletableFuture.runAsync(() -> {
				for (String name : new String[]{"GLCapabilities", "GL11", "GL11C", "GL13", "GL13C", "GL14", "GL14C", "GL15", "GL15C", "GL20", "GL20C", "GL30", "GL30C"}) {
					try {Class.forName("org.lwjgl.opengl." + name, false, WindowBackdrop.class.getClassLoader());}
					catch (ClassNotFoundException | LinkageError failure) {}
				}
				prepareGl();
			}, CpuWork.POOL);
		}
		public static boolean matches(ResourceManager resources) {
			if (SOURCES.size() != 6) return false;
			return SOURCES.entrySet().stream().allMatch(entry -> resources.getResource(entry.getKey()).map(resource -> resource.getPack() == entry.getValue()).orElse(false));
		}
		public static void releaseSources() {SOURCES.clear();}
		public static void show(long window) {if (!presented) repaint(window);}
		public static void repaint(long window) {
			if (!MinimalMenuUi.bootstrapAllowed) return;
			int[] width = new int[1], height = new int[1];
			GLFW.glfwGetFramebufferSize(window, width, height);
			if (width[0] > 0 && height[0] > 0) draw(width[0], height[0], () -> GLFW.glfwSwapBuffers(window));
		}
		static void draw(int width, int height, Runnable swap) {
			boolean oldBlend = GL11.glIsEnabled(GL11.GL_BLEND), oldDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
			boolean oldCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
			int oldProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
			int oldVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
			int oldBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
			int oldUnpackBuffer = GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
			int oldActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			int oldTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			int[] viewport = new int[4]; GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
			int[] unpack = new int[4];
			int[] unpackKeys = {GL11.GL_UNPACK_ALIGNMENT, GL11.GL_UNPACK_ROW_LENGTH, GL11.GL_UNPACK_SKIP_PIXELS, GL11.GL_UNPACK_SKIP_ROWS};
			for (int i = 0; i < 4; i++) unpack[i] = GL11.glGetInteger(unpackKeys[i]);
			int program = 0, vao = 0, buffer = 0;
			Map<String, Integer> textures = new HashMap<>();
			try {
				Matrix4f projectionMatrix = new Matrix4f().setPerspective(1.4835298F, width / (float)height, 0.05F, 10);
				Matrix4f viewMatrix = new Matrix4f().rotationX((float)Math.PI).rotateX(10 * 0.017453292F);
				FrustumIntersection frustum = new FrustumIntersection(new Matrix4f(projectionMatrix).mul(viewMatrix));
				boolean[] visible = new boolean[6];
				Map<String, NativeImage> images = new HashMap<>();
				for (int face = 0; face < 6; face++) {
					visible[face] = visible(frustum, face);
					if (!visible[face]) continue;
					Identifier id = MenuWarmup.TEXTURES.get(3 + face);
					images.put(id.getPath(), MenuWarmup.windowImage(id));
				}
				if (images.values().stream().anyMatch(value -> value == null)) return;
				program = program();
				GL30.glBindVertexArray(vao = GL30.glGenVertexArrays());
				GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer = GL15.glGenBuffers());
				GL20.glEnableVertexAttribArray(0); GL20.glEnableVertexAttribArray(1);
				GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 20, 0L);
				GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, 20, 12L);
				GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
				GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
				GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
				GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
				GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
				for (Map.Entry<String, NativeImage> entry : images.entrySet()) {
					NativeImage pixels = entry.getValue();
					int texture = GL11.glGenTextures(); textures.put(entry.getKey(), texture);
					GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
					GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
					GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
					GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
					GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
					GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, pixels.getWidth(), pixels.getHeight(), 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, ((Pixels)(Object)pixels).reloading$address());
				}
				GL11.glViewport(0, 0, width, height);
				GL20.glUseProgram(program);
				GL20.glUniform1i(GL20.glGetUniformLocation(program, "Sampler0"), 0);
				int projection = GL20.glGetUniformLocation(program, "ProjMat");
				int model = GL20.glGetUniformLocation(program, "ModelViewMat");
				GL20.glUniformMatrix4fv(projection, false, projectionMatrix.get(new float[16]));
				GL20.glUniformMatrix4fv(model, false, viewMatrix.get(new float[16]));
				GL11.glDisable(GL11.GL_DEPTH_TEST); GL11.glDisable(GL11.GL_CULL_FACE); GL11.glDisable(GL11.GL_BLEND);
				for (int face = 0; face < 6; face++) {
					if (!visible[face]) continue;
					float[] quad = new float[20];
					for (int corner = 0; corner < 4; corner++) {
						System.arraycopy(POSITIONS,(face * 4 + corner) * 3, quad, corner * 5, 3);
						quad[corner * 5 + 3] = corner >= 2 ? 1 : 0;
						quad[corner * 5 + 4] = corner == 1 || corner == 2 ? 1 : 0;
					}
					draw(textures.get("textures/gui/title/background/panorama_" + face + ".png"), quad);
				}
				swap.run();
				presented = true;
				SOURCES.clear();
				for (Identifier id : MenuWarmup.TEXTURES.subList(3, 9)) {
					ResourcePack pack = MenuWarmup.windowOrigin(id);
					if (pack != null) SOURCES.put(id, pack);
				}
			} catch (IOException | RuntimeException | LinkageError failure) {
				LOG.warn("[reLOADING] Cannot present the initial panorama, continuing normal initialization", failure);
			} finally {
				if (oldBlend) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
				if (oldDepth) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
				if (oldCull) GL11.glEnable(GL11.GL_CULL_FACE); else GL11.glDisable(GL11.GL_CULL_FACE);
				for (int texture : textures.values()) GL11.glDeleteTextures(texture);
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, oldTexture); GL13.glActiveTexture(oldActive);
				GL30.glBindVertexArray(oldVao); GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, oldBuffer);
				GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, oldUnpackBuffer);
				GL20.glUseProgram(oldProgram);
				GL11.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
				for (int i = 0; i < 4; i++) GL11.glPixelStorei(unpackKeys[i], unpack[i]);
				if (buffer != 0) GL15.glDeleteBuffers(buffer);
				if (vao != 0) GL30.glDeleteVertexArrays(vao);
				if (program != 0) GL20.glDeleteProgram(program);
			}
		}
		private static boolean visible(FrustumIntersection frustum, int face) {
			float[] bounds = {Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY};
			for (int vertex = 0; vertex < 4; vertex++) for (int axis = 0; axis < 3; axis++) {
				float value = POSITIONS[(face * 4 + vertex) * 3 + axis];
				bounds[axis] = Math.min(bounds[axis], value);
				bounds[axis + 3] = Math.max(bounds[axis + 3], value);
			}
			return frustum.testAab(bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5]);
		}
		private static void draw(int texture, float[] vertices) {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
			GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STREAM_DRAW);
			GL11.glDrawArrays(GL11.GL_TRIANGLE_FAN, 0, 4);
		}
	}
	public final static class WorldLoading {
		public static CompletableFuture<?> offRenderThread(Supplier<CompletableFuture<?>> load) {
			CompletableFuture<CompletableFuture<?>> started = new CompletableFuture<>();
			Thread thread = Thread.ofPlatform().name("reLOADING-world-load").daemon().unstarted(() -> {
				try {started.complete(load.get());}
				catch (Throwable failure) {started.completeExceptionally(failure);}
			});
			thread.setContextClassLoader(WorldLoading.class.getClassLoader());
			thread.start();
			return started.thenCompose(future -> future);
		}
		public static void waitDrawing(MinecraftClient client, BooleanSupplier done, Runnable vanilla) {
			if (client.world != null || client.currentScreen == null) {
				vanilla.run();
				return;
			}
			BackgroundSaves.ClientAccess access = (BackgroundSaves.ClientAccess)client;
			while (!done.getAsBoolean()) {
				long until = System.nanoTime() + STEP_BUDGET_NANOS;
				client.runTasks(() -> done.getAsBoolean() || client.getTaskCount() == 0 || System.nanoTime() >= until);
				if (done.getAsBoolean()) return;
				access.reloading$render(false);
			}
		}
		private static final long STEP_BUDGET_NANOS = 8_000_000L;
	}
	public final static class LastView {
		private static final int MAX_SIZE = 2560;
		private static final Identifier TEXTURE = Identifier.of("reloading", "last_view");
		private static final Path DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("reLOADING mod").resolve("Last Views");
		private record Captured(String key, NativeImage image, CompletableFuture<Void> written) {}
		private static @Nullable Captured latest;
		private static boolean active;
		private static @Nullable CompletableFuture<NativeImage> source;
		private static @Nullable NativeImageBackedTexture texture;
		private static int textureWidth, textureHeight;
		private static volatile boolean stopping;
		private static boolean capturingHud;
		public static boolean hidesChat() {return capturingHud;}
		public static void onStop() {stopping = true;}
		private static volatile CompletableFuture<Void> exitWrite = CompletableFuture.completedFuture(null);
		public static void awaitExitWrite() {exitWrite.join();}
		public static void capture(MinecraftClient client) {
			if (client.world == null) return;
			end();
			if (client.player == null) return;
			if (!RenderSystem.isOnRenderThread() || client.getOverlay() != null) return;
			String key = currentKey(client);
			if (key == null) return;
			NativeImage image;
			Framebuffer framebuffer = client.getFramebuffer();
			Window window = client.getWindow();
			Matrix4fStack modelView = RenderSystem.getModelViewStack();
			boolean pushed = false;
			try {
				framebuffer.beginWrite(true);
				RenderSystem.viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
				RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
				RenderSystem.enableCull();
				client.gameRenderer.renderWorld(client.getRenderTickCounter());
				RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
				RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, (float)(window.getFramebufferWidth() / window.getScaleFactor()), (float)(window.getFramebufferHeight() / window.getScaleFactor()), 0, 1000, 21000), VertexSorter.BY_Z);
				modelView.pushMatrix();
				pushed = true;
				modelView.translation(0, 0, -11000);
				RenderSystem.applyModelViewMatrix();
				DiffuseLighting.enableGuiDepthLighting();
				DrawContext context = new DrawContext(client, client.getBufferBuilders().getEntityVertexConsumers());
				capturingHud = true;
				client.inGameHud.render(context, client.getRenderTickCounter());
				context.draw();
				image = ScreenshotRecorder.takeScreenshot(framebuffer);
			} catch (Throwable failure) {
				LOG.warn("[reLOADING] Cannot capture the last view of the world", failure);
				return;
			} finally {
				capturingHud = false;
				if (pushed) {
					modelView.popMatrix();
					RenderSystem.applyModelViewMatrix();
				}
				framebuffer.endWrite();
			}
			image = limitSize(image);
			NativeImage saved = image;
			Path file = file(key);
			CompletableFuture<Void> written = stopping ? CompletableFuture.runAsync(() -> write(saved, file), task -> Thread.ofPlatform().name("reLOADING-last-view-write").start(task)) : CompletableFuture.runAsync(() -> write(saved, file), Util.getIoWorkerExecutor());
			if (stopping) exitWrite = written;
			Captured previous = latest;
			latest = new Captured(key, saved, written);
			if (previous != null) previous.written().whenComplete((done, failure) -> previous.image().close());
		}
		private static NativeImage limitSize(NativeImage image) {
			int width = image.getWidth(), height = image.getHeight();
			int longest = Math.max(width, height);
			if (longest <= MAX_SIZE) return image;
			double scale = (double)MAX_SIZE / longest;
			NativeImage smaller = new NativeImage(Math.max(1, (int)Math.round(width * scale)), Math.max(1, (int)Math.round(height * scale)), false);
			try {
				image.resizeSubRectTo(0, 0, width, height, smaller);
				image.close();
				return smaller;
			} catch (RuntimeException failure) {
				smaller.close();
				return image;
			}
		}
		private static void write(NativeImage image, Path file) {
			try {
				SafeFiles.write(file, image::writeTo);
			} catch (IOException | RuntimeException failure) {
				LOG.warn("[reLOADING] Cannot save the last view picture {}", file, failure);
			}
		}
		private static @Nullable String currentKey(MinecraftClient client) {
			IntegratedServer server = client.getServer();
			if (server != null) return singleplayerKey(((BackgroundSaves.ServerAccess)server).reloading$session().getDirectoryName());
			ServerInfo info = client.getCurrentServerEntry();
			if (info == null || info.isRealm()) return null;
			return serverKey(info.address);
		}
		public static String singleplayerKey(String directoryName) {return "sp:" + directoryName;}
		public static String serverKey(String address) {return "mp:" + address.trim().toLowerCase(Locale.ROOT);}
		public static String serverKey(ServerAddress address, @Nullable ServerInfo info) {
			return info != null ? serverKey(info.address) : serverKey(address.getAddress() + ":" + address.getPort());
		}
		public static void begin(String key) {
			end();
			Captured captured = latest;
			if (captured != null && captured.key().equals(key)) {
				latest = null;
				source = captured.written().handle((done, failure) -> captured.image());
			} else {
				Path file = file(key);
				if (!Files.isRegularFile(file)) return;
				source = CompletableFuture.supplyAsync(() -> read(file), Util.getIoWorkerExecutor());
			}
			active = true;
		}
		private static @Nullable NativeImage read(Path file) {
			try (InputStream input = Files.newInputStream(file)) {return NativeImage.read(input);}
			catch (IOException | RuntimeException failure) {
				return null;
			}
		}
		public static void onScreen(@Nullable Screen screen) {
			if (active && !isLoadingScreen(screen)) end();
		}
		public static boolean isLoadingScreen(Screen screen) {
			return screen instanceof LevelLoadingScreen || screen instanceof DownloadingTerrainScreen || screen instanceof MessageScreen || screen instanceof ProgressScreen || screen instanceof ConnectScreen || screen instanceof ReconfiguringScreen;
		}
		public static boolean renderBackground(Screen screen, DrawContext context) {
			if (!active || !isLoadingScreen(screen) || !ensureTexture()) return false;
			paint(context, screen.width, screen.height);
			return true;
		}
		private static void paint(DrawContext context, int width, int height) {
			if (width <= 0 || height <= 0) return;
			int regionWidth = textureWidth, regionHeight = textureHeight;
			if ((long)textureWidth * height > (long)textureHeight * width) regionWidth = Math.max(1, Math.round((float)textureHeight * width / height));
			else regionHeight = Math.max(1, Math.round((float)textureWidth * height / width));
			float u = (textureWidth - regionWidth) / 2F, v = (textureHeight - regionHeight) / 2F;
			context.drawTexture(TEXTURE, 0, 0, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		}
		private static boolean ensureTexture() {
			if (texture != null) return true;
			CompletableFuture<NativeImage> pending = source;
			if (pending == null || !pending.isDone()) return false;
			source = null;
			NativeImage image = pending.isCompletedExceptionally() ? null : pending.join();
			if (image == null) {active = false; return false;}
			try {
				NativeImageBackedTexture uploaded = new NativeImageBackedTexture(image);
				uploaded.setFilter(true, false);
				uploaded.bindTexture();
				GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
				GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
				MinecraftClient.getInstance().getTextureManager().registerTexture(TEXTURE, uploaded);
				texture = uploaded;
				textureWidth = image.getWidth();
				textureHeight = image.getHeight();
				return true;
			} catch (RuntimeException failure) {
				LOG.warn("[reLOADING] Cannot show the last view picture", failure);
				image.close();
				active = false;
				return false;
			}
		}
		public static void end() {
			active = false;
			CompletableFuture<NativeImage> pending = source;
			source = null;
			if (pending != null) pending.thenAccept(image -> {if (image != null) image.close();});
			NativeImageBackedTexture shown = texture;
			texture = null;
			if (shown != null) {
				MinecraftClient.getInstance().getTextureManager().destroyTexture(TEXTURE);
				shown.close();
			}
		}
		public static void forget(String key) {
			MinecraftClient.getInstance().execute(() -> {
				Captured captured = latest;
				CompletableFuture<Void> written = CompletableFuture.completedFuture(null);
				if (captured != null && captured.key().equals(key)) {
					latest = null;
					written = captured.written();
					written.whenComplete((done, failure) -> captured.image().close());
				}
				Path file = file(key);
				written.handleAsync((done, failure) -> {
					try {Files.deleteIfExists(file);}
					catch (IOException problem) {}
					return null;
				}, Util.getIoWorkerExecutor());
			});
		}
		private static Path file(String key) {
			String readable = key.replaceAll("[^A-Za-z0-9._-]+", "_");
			if (readable.length() > 48) readable = readable.substring(0, 48);
			try {
				byte[] hash = MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8));
				return DIRECTORY.resolve(readable + "-" + HexFormat.of().formatHex(hash, 0, 4) + ".png");
			} catch (NoSuchAlgorithmException ignored) {
				return DIRECTORY.resolve(readable + ".png");
			}
		}
	}
	public final static class WorldWarmup {
		private static boolean networkStarted;
		private static CompletableFuture<KeyPair> nextKeys;
		public static synchronized void prepare(Supplier<? extends Supplier<?>> network) {
			if (networkStarted && nextKeys != null) return;
			boolean withNetwork = !networkStarted;
			networkStarted = true;
			CompletableFuture<KeyPair> keys = nextKeys = new CompletableFuture<>();
			EarlyStartup.completion.whenComplete((unused, failure) -> {
				Thread.ofPlatform().name("reLOADING-world-warmup").daemon().priority(Thread.MIN_PRIORITY).start(() -> warm(withNetwork ? network : null, keys));
			});
		}
		private static void warm(Supplier<? extends Supplier<?>> network, CompletableFuture<KeyPair> keys) {
			if (network != null) {
				try {
					network.get().get();
					DefaultChannelId.newInstance();
					if (LocalClientGroupAccess.reloading$localClientGroup().get() instanceof EventLoopGroup loops)
						loops.next().submit(() -> {}).syncUninterruptibly();
					ClassLoader loader = WorldWarmup.class.getClassLoader();
					for (String name : new String[]{"io.netty.bootstrap.Bootstrap", "io.netty.channel.local.LocalChannel", "io.netty.channel.local.LocalAddress", "io.netty.channel.local.LocalServerChannel"}) Class.forName(name, true, loader);
				}
				catch (RuntimeException | LinkageError | ClassNotFoundException failure) {}
			}
			try {keys.complete(NetworkEncryptionUtils.generateServerKeyPair());}
			catch (Exception failure) {keys.completeExceptionally(failure);}
			if (network != null) warmBiomeSearch();
		}
		private static void warmBiomeSearch() {
			try {
				List<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> entries = new ArrayList<>(8192);
				((BiomeParametersAccess)(Object)new VanillaBiomeParameters()).reloading$writeOverworld(entries::add);
				for (int round = 0; round < 2; round++) new MultiNoiseUtil.Entries<>(entries);
			} catch (RuntimeException | LinkageError failure) {}
		}
		public static KeyPair takeKeys() {
			CompletableFuture<KeyPair> prepared;
			synchronized (WorldWarmup.class) {
				prepared = nextKeys;
				nextKeys = null;
			}
			if (prepared == null || !prepared.isDone() || prepared.isCompletedExceptionally()) return null;
			return prepared.join();
		}
	}
	public final static class WorldgenWarmup {
		public interface Generator {
			Supplier<AquiferSampler.FluidLevelSampler> reloading$fluidLevels();
			void reloading$populateBiomes(Blender blender, NoiseConfig config, StructureAccessor structures, Chunk chunk);
			Chunk reloading$populateNoise(Blender blender, StructureAccessor structures, NoiseConfig config, Chunk chunk, int minimumCellY, int cellHeight);
		}
		private static final long BUDGET_NANOS = 2_000_000_000L;
		private record Target(Object settingsKey, NoiseChunkGenerator generator, DynamicRegistryManager registries, long seed) {}
		private static final Set<Object> COMPLETED = ConcurrentHashMap.newKeySet();
		private static volatile Thread thread;
		private static Target next;
		private static Object current;
		private static volatile boolean stop;
		private static volatile boolean disabled;
		public static synchronized void start(GeneratorOptionsHolder holder, ChunkGenerator generator, long seed) {
			if (disabled || !(generator instanceof NoiseChunkGenerator noise)) return;
			Object key = noise.getSettings().getKey().<Object>map(k -> k).orElse(noise.getSettings());
			if (COMPLETED.contains(key) || key.equals(current)) return;
			next = new Target(key, noise, holder.getCombinedRegistryManager(), seed);
			if (thread != null) {stop = true; return;}
			Thread worker = Thread.ofPlatform().name("reLOADING-worldgen-warmup").daemon().priority(Thread.NORM_PRIORITY - 1).unstarted(WorldgenWarmup::loop);
			thread = worker;
			worker.start();
		}
		public static void stop() {
			if (thread == null) return;
			synchronized (WorldgenWarmup.class) {
				next = null;
				stop = true;
			}
		}
		private static void loop() {
			while (true) {
				Target target;
				synchronized (WorldgenWarmup.class) {
					target = next;
					next = null;
					if (target == null) {thread = null; current = null; return;}
					current = target.settingsKey();
					stop = false;
				}
				if (run(target)) COMPLETED.add(target.settingsKey());
			}
		}
		private static boolean run(Target target) {
			long deadline = System.nanoTime() + BUDGET_NANOS;
			try {
				SplittableRandom random = new SplittableRandom(target.seed());
				NoiseConfig config = NoiseConfig.create(target.generator().getSettings().value(), target.registries().getWrapperOrThrow(RegistryKeys.NOISE_PARAMETERS), target.seed());
				Registry<Biome> biomes = target.registries().get(RegistryKeys.BIOME);
				int helpers = Math.clamp(Runtime.getRuntime().availableProcessors() / 4 - 1, 0, 2);
				List<Thread> started = new ArrayList<>(helpers);
				for (int helper = 0; helper < helpers; helper++) {
					SplittableRandom own = random.split();
					started.add(Thread.ofPlatform().name("reLOADING-worldgen-warmup-" + (helper + 2)).daemon().start(() -> generate(target.generator(), config, biomes, own, deadline)));
				}
				generate(target.generator(), config, biomes, random, deadline);
				for (Thread helper : started) helper.join();
				return !stop && !disabled;
			} catch (InterruptedException | RuntimeException | LinkageError failure) {
				disable(failure);
				return false;
			}
		}
		private static synchronized void disable(Throwable failure) {
			if (disabled) return;
			disabled = true;
			LOG.warn("[reLOADING] World generation is not warmed up: its preparation failed", failure);
		}
		private static void generate(NoiseChunkGenerator generator, NoiseConfig config, Registry<Biome> biomes, SplittableRandom random, long deadline) {
			try {
				while (!disabled && !stop && System.nanoTime() < deadline) generate(generator, config, biomes, new ChunkPos(random.nextInt(-256, 256), random.nextInt(-256, 256)));
			} catch (RuntimeException | LinkageError failure) {
				disable(failure);
			}
		}
		private static void generate(NoiseChunkGenerator generator, NoiseConfig config, Registry<Biome> biomes, ChunkPos position) {
			Generator access = (Generator)(Object)generator;
			ChunkGeneratorSettings settings = generator.getSettings().value();
			GenerationShapeConfig shape = settings.generationShapeConfig();
			int cell = shape.verticalCellBlockCount();
			ProtoChunk chunk = new ProtoChunk(position, UpgradeData.NO_UPGRADE_DATA, HeightLimitView.create(shape.minimumY(), shape.height()), biomes, null);
			Blender blender = Blender.getNoBlending();
			StructureWeightSampler structures = new StructureWeightSampler(new ObjectArrayList<StructureWeightSampler.Piece>().iterator(), new ObjectArrayList<JigsawJunction>().iterator());
			chunk.getOrCreateChunkNoiseSampler(target -> ChunkNoiseSampler.create(target, config, structures, settings, access.reloading$fluidLevels().get(), blender));
			access.reloading$populateBiomes(blender, config, null, chunk);
			access.reloading$populateNoise(blender, null, config, chunk, Math.floorDiv(shape.minimumY(), cell), Math.floorDiv(shape.height(), cell));
		}
	}
	public final static class ZipCopies {
		private static final int COPIES = Math.clamp(Runtime.getRuntime().availableProcessors() / 4, 1, 4);
		private static final int HOT = 64;
		private static final Map<FileSystem, Archive> ARCHIVES = new ConcurrentHashMap<>();
		private static final AtomicInteger NEXT = new AtomicInteger();
		private static final ThreadLocal<Integer> SLOT = ThreadLocal.withInitial(() -> NEXT.getAndIncrement() % (COPIES + 1));
		public static InputStream newInputStream(Path path, OpenOption... options) throws IOException {
			FileSystem system = path.getFileSystem();
			if (options.length == 0 && path.isAbsolute() && "jar".equals(system.provider().getScheme()) && system.isOpen()) {
				FileSystem copy = ARCHIVES.computeIfAbsent(system, unused -> new Archive(system, null)).copy(SLOT.get());
				if (copy != null) {
					try {return Files.newInputStream(copy.getPath(path.toString()));}
					catch (IOException | RuntimeException failure) {}
				}
			}
			return Files.newInputStream(path, options);
		}
		private static final Map<ZipFile, Archive> PACKS = new ConcurrentHashMap<>();
		public static InputStream open(ZipFile zip, ZipEntry entry) throws IOException {
			FileSystem copy = PACKS.computeIfAbsent(zip, unused -> new Archive(null, zip)).copy(SLOT.get());
			if (copy != null && !entry.isDirectory()) {
				try {
					Path path = copy.getPath("/" + entry.getName());
					if (Files.size(path) == entry.getSize()) return Files.newInputStream(path);
				} catch (IOException | RuntimeException failure) {}
			}
			return zip.getInputStream(entry);
		}
		public static void closed(ZipFile zip) {
			Archive archive = PACKS.remove(zip);
			if (archive == null) return;
			archive.closed = true;
			Thread.ofVirtual().name("reLOADING-zip-close").start(archive::close);
		}
		private static final class Archive {
			private final FileSystem original;
			private final ZipFile pack;
			private final AtomicInteger reads = new AtomicInteger();
			private volatile FileSystem[] copies;
			private volatile boolean closed;
			Archive(FileSystem original, ZipFile pack) {this.original = original; this.pack = pack;}
			FileSystem copy(int slot) {
				FileSystem[] ready = copies;
				if (ready == null) {
					if (reads.incrementAndGet() == HOT) {
						Thread.ofPlatform().name("reLOADING-zip-copies").daemon().start(this::open);
					}
					return null;
				}
				return slot == 0 || slot > ready.length || closed ? null : ready[slot - 1];
			}
			void close() {
				FileSystem[] opened = copies;
				if (opened != null) for (FileSystem system : opened) {
					try {system.close();} catch (IOException | RuntimeException ignored) {}
				}
			}
			private void open() {
				FileSystem[] opened = new FileSystem[0];
				try {
					if (pack != null) opened = openCopies(Path.of(pack.getName()));
					else {
						String root = original.getRootDirectories().iterator().next().toUri().toString();
						int separator = root.indexOf("!/");
						if (root.startsWith("jar:file:") && separator > 0) opened = openCopies(Path.of(URI.create(root.substring(4, separator))));
					}
				} catch (RuntimeException ignored) {}
				copies = opened;
				if (pack != null) {
					try {pack.size();} catch (IllegalStateException ignored) {PACKS.remove(pack, this); closed = true;}
				}
				if (closed) close();
			}
			private static FileSystem[] openCopies(Path archive) {
				FileSystem[] systems = new FileSystem[COPIES];
				int count = 0;
				try {
					for (; count < COPIES; count++) systems[count] = FileSystems.newFileSystem(archive, Map.of());
					return systems;
				} catch (IOException | RuntimeException failure) {
					for (int index = 0; index < count; index++) {
						try {systems[index].close();} catch (IOException | RuntimeException ignored) {}
					}
					return new FileSystem[0];
				}
			}
		}
	}
	public final static class ZipIndex {
		private static final Map<ZipFile, CompletableFuture<ZipIndex>> OPEN = new WeakHashMap<>();
		private static final Map<String, ZipIndex> BY_FILE = new ConcurrentHashMap<>();
		private final ZipEntry[] entries;
		private final Map<String, List<ZipEntry>> namespaces = new ConcurrentHashMap<>();
		private ZipIndex(ZipFile zip) {
			entries = Collections.list(zip.entries()).toArray(ZipEntry[]::new);
			Arrays.parallelSort(entries, BY_NAME);
		}
		private static final Comparator<ZipEntry> BY_NAME = Comparator.comparing(ZipEntry::getName);
		public static ZipIndex of(ZipFile zip) {
			CompletableFuture<ZipIndex> future;
			boolean build;
			synchronized (OPEN) {
				future = OPEN.get(zip);
				build = future == null || future.isCompletedExceptionally();
				if (build) {future = new CompletableFuture<>(); OPEN.put(zip, future);}
			}
			if (build) build(zip, future);
			return future.join();
		}
		private static void build(ZipFile zip, CompletableFuture<ZipIndex> future) {
			try {
				String file = fileKey(zip);
				ZipIndex index = file == null ? null : BY_FILE.get(file);
				if (index == null) {
					index = new ZipIndex(zip);
					if (file != null) {
						BY_FILE.keySet().removeIf(key -> key.startsWith(zip.getName() + '\0'));
						BY_FILE.put(file, index);
					}
				}
				future.complete(index);
			}
			catch (RuntimeException | Error failure) {future.completeExceptionally(failure);}
		}
		private static String fileKey(ZipFile zip) {
			File file = new File(zip.getName());
			long size = file.length(), modified = file.lastModified();
			return size == 0 || modified == 0 ? null : zip.getName() + '\0' + size + '\0' + modified;
		}
		public static void release(ZipFile zip) {synchronized (OPEN) {OPEN.remove(zip);}}
		private int lowerBound(String path) {
			int low = 0, high = entries.length;
			while (low < high) {
				int middle = (low + high) >>> 1;
				if (entries[middle].getName().compareTo(path) < 0) low = middle + 1;
				else high = middle;
			}
			return low;
		}
		public Enumeration<ZipEntry> under(String prefix) {
			return new Enumeration<>() {
				private int next = lowerBound(prefix);
				public boolean hasMoreElements() {return next < entries.length && entries[next].getName().startsWith(prefix);}
				public ZipEntry nextElement() {
					if (!hasMoreElements()) throw new NoSuchElementException();
					return entries[next++];
				}
			};
		}
		public Enumeration<ZipEntry> namespaces(String root) {
			return Collections.enumeration(namespaces.computeIfAbsent(root, key -> {
				List<ZipEntry> firsts = new ArrayList<>();
				for (int next = lowerBound(key); next < entries.length && entries[next].getName().startsWith(key); ) {
					firsts.add(entries[next]);
					String path = entries[next].getName();
					int slash = path.indexOf('/', key.length());
					next = slash < 0 ? next + 1 : lowerBound(path.substring(0, slash) + '0');
				}
				return firsts;
			}));
		}
	}
}