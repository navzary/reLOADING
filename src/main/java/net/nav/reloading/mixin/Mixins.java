package net.nav.reloading.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.nav.reloading.ReLOADING.PortalPreload;
import net.minecraft.world.dimension.PortalManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.entity.Entity;
import net.minecraft.block.Portal;
import net.minecraft.client.network.ClientTagLoader;
import net.minecraft.block.NetherPortalBlock;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.RunArgs;
import net.minecraft.client.font.Font;
import net.minecraft.client.font.FontFilterType;
import net.minecraft.client.font.FontManager;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.UnihexFont;
import net.minecraft.client.gl.GlDebug;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderStage;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.pack.ResourcePackOrganizer;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.EditWorldScreen;
import net.minecraft.client.gui.screen.world.OptimizeWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.main.Main;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.WorldLoadingState;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.realms.gui.screen.BuyRealmsScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.client.realms.gui.screen.RealmsUploadScreen;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltChunkStorage;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.client.render.chunk.BlockBufferAllocatorStorage;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkRendererRegion;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.client.render.chunk.SectionBuilder;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderers;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;
import net.minecraft.client.resource.ResourceReloadLogger;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.AsyncTexture;
import net.minecraft.client.texture.GuiAtlasManager;
import net.minecraft.client.texture.MipmapHelper;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteLoader;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.texture.atlas.AtlasLoader;
import net.minecraft.client.texture.atlas.AtlasSource;
import net.minecraft.client.texture.atlas.DirectoryAtlasSource;
import net.minecraft.client.texture.atlas.FilterAtlasSource;
import net.minecraft.client.texture.atlas.PalettedPermutationsAtlasSource;
import net.minecraft.client.texture.atlas.SingleAtlasSource;
import net.minecraft.client.texture.atlas.UnstitchAtlasSource;
import net.minecraft.client.util.Icons;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.Monitor;
import net.minecraft.client.util.VideoMode;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.loot.LootDataType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.ClientConnection;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.ReloadableRegistries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.LifecycledResourceManager;
import net.minecraft.resource.LifecycledResourceManagerImpl;
import net.minecraft.resource.ProfiledResourceReload;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourceReload;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.SimpleResourceReload;
import net.minecraft.resource.SinglePreparationResourceReloader;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.server.DataPackContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.SaveLoading;
import net.minecraft.server.ServerAdvancementLoader;
import net.minecraft.server.ServerMetadata;
import net.minecraft.server.ServerNetworkIo;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.server.world.ServerChunkLoadingManager;
import net.minecraft.server.world.ServerEntityManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.structure.StructureSet;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashMemoryReserve;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PlayerSaveHandler;
import net.minecraft.world.SaveProperties;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.SessionLock;
import net.minecraft.world.storage.ChunkCompressionFormat;
import net.minecraft.world.storage.ChunkDataAccess;
import net.minecraft.world.storage.EntityChunkDataAccess;
import net.minecraft.world.storage.RegionBasedStorage;
import net.minecraft.world.storage.RegionFile;
import net.nav.reloading.ReLOADING;
import net.nav.reloading.ReLOADING.AfterMenu;
import net.nav.reloading.ReLOADING.ApplyFrames;
import net.nav.reloading.ReLOADING.AtlasReuse;
import net.nav.reloading.ReLOADING.BackgroundSaves;
import net.nav.reloading.ReLOADING.BiomeBlend;
import net.nav.reloading.ReLOADING.BlockShapes;
import net.nav.reloading.ReLOADING.ChunkBuffers;
import net.nav.reloading.ReLOADING.CpuWork;
import net.nav.reloading.ReLOADING.CreateWorldWarmup;
import net.nav.reloading.ReLOADING.DataFixerStart;
import net.nav.reloading.ReLOADING.DeferredTextures;
import net.nav.reloading.ReLOADING.EarlyStartup;
import net.nav.reloading.ReLOADING.EarlyUiManagers;
import net.nav.reloading.ReLOADING.FaceCulling;
import net.nav.reloading.ReLOADING.GlyphLoading;
import net.nav.reloading.ReLOADING.GpuAtlas;
import net.nav.reloading.ReLOADING.InitialScreens;
import net.nav.reloading.ReLOADING.KeptChunkMeshes;
import net.nav.reloading.ReLOADING.LaunchWarmup;
import net.nav.reloading.ReLOADING.MenuWarmup;
import net.nav.reloading.ReLOADING.MinimalMenuUi;
import net.nav.reloading.ReLOADING.ModelIds;
import net.nav.reloading.ReLOADING.ResourcePackSelection;
import net.nav.reloading.ReLOADING.PackSources;
import net.nav.reloading.ReLOADING.ParallelChunkSaves;
import net.nav.reloading.ReLOADING.ParallelDecode;
import net.nav.reloading.ReLOADING.PreparedImage;
import net.nav.reloading.ReLOADING.PreparedReload;
import net.nav.reloading.ReLOADING.ReloadDisplay;
import net.nav.reloading.ReLOADING.ReloadMetadata;
import net.nav.reloading.ReLOADING.ReloadSound;
import net.nav.reloading.ReLOADING.ReloadThreads;
import net.nav.reloading.ReLOADING.ReloadWork;
import net.nav.reloading.ReLOADING.RenderTasks;
import net.nav.reloading.ReLOADING.RetiredResources;
import net.nav.reloading.ReLOADING.Settings;
import net.nav.reloading.ReLOADING.ShaderPlan;
import net.nav.reloading.ReLOADING.SoundReload;
import net.nav.reloading.ReLOADING.SpawnSearch;
import net.nav.reloading.ReLOADING.StartupBackdrop;
import net.nav.reloading.ReLOADING.StartupDiagnostics;
import net.nav.reloading.ReLOADING.StartupPacks;
import net.nav.reloading.ReLOADING.StartupPhases;
import net.nav.reloading.ReLOADING.StartupReload;
import net.nav.reloading.ReLOADING.StartupShapes;
import net.nav.reloading.ReLOADING.StrongholdPrecompute;
import net.nav.reloading.ReLOADING.MixinPlugin.Synchronized;
import net.nav.reloading.ReLOADING.TerrainSkip;
import net.nav.reloading.ReLOADING.TextureCompletion;
import net.nav.reloading.ReLOADING.TrackedResources;
import net.nav.reloading.ReLOADING.UnihexReader;
import net.nav.reloading.ReLOADING.WindowBackdrop;
import net.nav.reloading.ReLOADING.WorldLoading;
import net.nav.reloading.ReLOADING.LastView;
import net.nav.reloading.ReLOADING.WorldWarmup;
import net.nav.reloading.ReLOADING.WorldgenWarmup;
import net.nav.reloading.ReLOADING.ZipCopies;
import net.nav.reloading.ReLOADING.ZipIndex;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;
import org.objectweb.asm.Opcodes;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Mixins {
	@Mixin({SimpleResourceReload.class, ProfiledResourceReload.class}) abstract static class ApplyListenerMixin {
		@WrapOperation(method = {"method_18368", "method_18355"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourceReloader;reload(Lnet/minecraft/resource/ResourceReloader$Synchronizer;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;Lnet/minecraft/util/profiler/Profiler;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;")) private static CompletableFuture<Void> scope(ResourceReloader listener, ResourceReloader.Synchronizer sync, ResourceManager manager, Profiler prepareProfiler, Profiler applyProfiler, Executor prepare, Executor apply, Operation<CompletableFuture<Void>> original) {
			Executor scoped = ApplyFrames.executor(apply);
			return EarlyStartup.track(listener, MinimalMenuUi.reuseStartup(listener, manager, sync, scoped, (uiSync, uiApply) -> original.call(listener, uiSync, manager, prepareProfiler, applyProfiler, prepare, uiApply)));
		}
	}
	@Mixin(targets = "net.minecraft.client.RunArgs$Directories") abstract static class AssetIndexMixin {
		@WrapOperation(method = "getAssetDir", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/ResourceIndex;buildFileSystem(Ljava/nio/file/Path;Ljava/lang/String;)Ljava/nio/file/Path;")) private Path preparedIndex(Path directory, String index, Operation<Path> original) {
			Path prepared = LaunchWarmup.assetIndex(directory, index);
			return prepared != null ? prepared : original.call(directory, index);
		}
	}
	@Mixin(AsyncTexture.class) abstract static class AsyncTextureMixin implements TextureCompletion {
		@Unique private CompletableFuture<Void> complete = CompletableFuture.completedFuture(null);
		@Override public CompletableFuture<Void> reloading$textureCompletion() {return complete;}
		@Shadow @Nullable private CompletableFuture<?> future;
		@Override public boolean reloading$textureIdle() {return future == null;}
		@WrapOperation(method = "registerTexture", at = @At(value = "INVOKE", remap = false, target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;")) private <T> CompletableFuture<T> loadOnReloadThreads(Supplier<T> load, Executor executor, Operation<CompletableFuture<T>> original) {
			Executor reload = ReloadThreads.reloadPool();
			return original.call(load, reload != null ? reload : executor);
		}
		@WrapOperation(method = "registerTexture", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenRunAsync(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", remap = false)) private CompletableFuture<Void> trackUpload(CompletableFuture<?> prepared, Runnable upload, Executor executor, Operation<CompletableFuture<Void>> original) {
			return complete = original.call(prepared, upload, executor);
		}
	}
	@Mixin(AtlasLoader.class) abstract static class AtlasSourcesMixin {
		@Shadow @Final private List<AtlasSource> sources;
		@Inject(method = "loadSources", at = @At("HEAD")) private void validate(ResourceManager manager, CallbackInfoReturnable<?> cir) {
			if (manager instanceof TrackedResources tracked) {
				Set<Class<?>> supported = Set.of(DirectoryAtlasSource.class, SingleAtlasSource.class, FilterAtlasSource.class, UnstitchAtlasSource.class, PalettedPermutationsAtlasSource.class);
				if (sources.stream().anyMatch(source -> !supported.contains(source.getClass()))) tracked.trackable = false;
			}
		}
	}
	@Mixin(SpriteAtlasTexture.class) abstract static class AtlasTextureMixin extends AbstractTexture implements AtlasReuse.State {
		@Unique private volatile AtlasReuse.Baseline baseline;
		@Unique private boolean prefilled;
		@Unique private GpuAtlas staged;
		@Override public AtlasReuse.Baseline reloading$baseline() {return baseline;}
		@Override public void reloading$baseline(AtlasReuse.Baseline baseline) {this.baseline = baseline;}
		@Shadow private Sprite missingSprite;
		@Inject(method = "<init>", at = @At("RETURN")) private void register(Identifier id, CallbackInfo ci) {
			SpriteAtlasTexture previous = AtlasReuse.ATLASES.put(id, (SpriteAtlasTexture)(Object)this);
			if (previous != null) AtlasReuse.SHARED.add(id);
		}
		@WrapMethod(method = "upload") private void upload(SpriteLoader.StitchResult data, Operation<Void> original) {
			if (AtlasReuse.REUSED.remove(data) == (Object)this || missingSprite != null && data.missing() == missingSprite) return;
			AtlasReuse.Baseline pending = AtlasReuse.PENDING.remove(data);
			GpuAtlas staged = GpuAtlas.take(data);
			int previous = glId;
			prefilled = staged != null && staged.texture() != -1;
			this.staged = prefilled ? staged : null;
			if (prefilled) glId = staged.texture();
			try {
				original.call(data);
				if (prefilled) {
					staged.adopted();
					if (previous != -1) {
						for (int unit = 0; unit < 12; unit++) {
							if (RenderSystem.getShaderTexture(unit) == previous) RenderSystem.setShaderTexture(unit, glId);
						}
						TextureUtil.releaseTextureId(previous);
					}
				}
				baseline = pending;
			} catch (RuntimeException | Error failure) {
				if (prefilled) glId = previous;
				throw failure;
			}
			finally {
				prefilled = false;
				this.staged = null;
				if (staged != null) staged.close();
			}
		}
		@WrapOperation(method = "upload", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/TextureUtil;prepareImage(IIII)V")) private void allocated(int id, int mip, int width, int height, Operation<Void> original) {
			if (prefilled) bindTexture();
			else original.call(id, mip, width, height);
		}
		@WrapOperation(method = "upload", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/Sprite;upload()V")) private void uploaded(Sprite sprite, Operation<Void> original) {
			if (!prefilled) original.call(sprite);
		}
		@WrapOperation(method = "upload", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/Sprite;createAnimation()Lnet/minecraft/client/texture/Sprite$TickableAnimation;")) private Sprite.TickableAnimation preparedAnimation(Sprite sprite, Operation<Sprite.TickableAnimation> original) {
			return staged != null ? staged.animation(sprite) : original.call(sprite);
		}
		@WrapOperation(method = "clear", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", remap = false)) private void retire(List<Object> items, Consumer<Object> close, Operation<Void> original) {
			if (prefilled) items.forEach(item -> RetiredResources.add(() -> close.accept(item)));
			else original.call(items, close);
		}
		@Inject(method = "clear", at = @At("HEAD")) private void invalidate(CallbackInfo ci) {baseline = null;}
	}
	final static class BiomeBlendMixin {
		@Mixin(SectionBuilder.class) abstract static class Build {
			@WrapMethod(method = "build") private SectionBuilder.RenderData sharedBiomes(ChunkSectionPos section, ChunkRendererRegion region, VertexSorter sorter, BlockBufferAllocatorStorage allocators, Operation<SectionBuilder.RenderData> original) {
				BiomeBlend.begin();
				try {return original.call(section, region, sorter, allocators);}
				finally {BiomeBlend.end();}
			}
		}
		@Mixin(ClientWorld.class) abstract static class Colors {
			@SuppressWarnings("unchecked") @WrapOperation(method = "calculateColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getBiome(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/registry/entry/RegistryEntry;")) private RegistryEntry<Biome> sharedBiome(ClientWorld world, BlockPos pos, Operation<RegistryEntry<Biome>> original) {
				BiomeBlend.Table table = BiomeBlend.active();
				if (table == null) return original.call(world, pos);
				long key = pos.asLong();
				Object cached = table.get(key);
				if (cached != null) return (RegistryEntry<Biome>)cached;
				RegistryEntry<Biome> biome = original.call(world, pos);
				table.put(key, biome);
				return biome;
			}
		}
	}
	@Mixin(VanillaBiomeParameters.class) public interface BiomeParametersAccess {
		@Invoker("writeOverworldBiomeParameters") void reloading$writeOverworld(Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> parameters);
	}
	final static class ChunkBuffersMixin {
		@Mixin(BuiltChunkStorage.class) abstract static class Storage {
			@WrapMethod(method = "createChunks") private void deferBuffers(ChunkBuilder builder, Operation<Void> original) {
				ChunkBuffers.deferring = true;
				try {original.call(builder);}
				finally {ChunkBuffers.deferring = false;}
			}
		}
		@Mixin(VertexBuffer.class) abstract static class Buffer {
			@Shadow private int vertexBufferId;
			@Shadow private int indexBufferId;
			@Shadow private int vertexArrayId;
			@Unique private boolean deferred;
			@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glGenBuffers()I")) private int bufferLater(Operation<Integer> original) {
				if (!ChunkBuffers.deferring) return original.call();
				deferred = true;
				return 0;
			}
			@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glGenVertexArrays()I")) private int arrayLater(Operation<Integer> original) {
				if (!ChunkBuffers.deferring) return original.call();
				deferred = true;
				return 0;
			}
			@Inject(method = "bind", at = @At("HEAD")) private void create(CallbackInfo ci) {
				if (!deferred) return;
				deferred = false;
				if (vertexBufferId == 0) vertexBufferId = GlStateManager._glGenBuffers();
				if (indexBufferId == 0) indexBufferId = GlStateManager._glGenBuffers();
				if (vertexArrayId == 0) vertexArrayId = GlStateManager._glGenVertexArrays();
			}
			@Inject(method = "close", at = @At("HEAD")) private void neverCreated(CallbackInfo ci) {
				if (!deferred) return;
				deferred = false;
				if (vertexBufferId == 0) vertexBufferId = -1;
				if (indexBufferId == 0) indexBufferId = -1;
				if (vertexArrayId == 0) vertexArrayId = -1;
			}
		}
	}
	@Mixin(MinecraftClient.class) abstract static class ClientMixin {
		@Shadow private boolean finishedLoading;
		@Unique private EarlyUiManagers earlyUi;
		@Shadow @Final private FontManager fontManager;
		@Unique private List<String> backgroundSelection;
		@Unique private Runnable windowIcon;
		@Unique private long lastFrameEnd;
		@Inject(method = "<init>", at = @At("HEAD")) private static void bootstrapMode(RunArgs args, CallbackInfo ci) {
			MinimalMenuUi.bootstrapAllowed = !args.quickPlay.isEnabled();
			StartupShapes.bootstrapped();
		}
		@Inject(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;options:Lnet/minecraft/client/option/GameOptions;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)) private void optionsLoaded(CallbackInfo ci) {
			StartupBackdrop.prepareBeforeWindow((MinecraftClient)(Object)this);
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackManager;scanPacks()V")) private void reusePackScan(ResourcePackManager manager, Operation<Void> original) {
			StartupBackdrop.awaitPrepared();
			if (!StartupPacks.prepared(manager)) original.call(manager);
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/GameOptions;addResourcePackProfilesToManager(Lnet/minecraft/resource/ResourcePackManager;)V")) private void reusePackSelection(GameOptions options, ResourcePackManager manager, Operation<Void> original) {
			List<String> preselected = StartupBackdrop.awaitPrepared();
			if (!StartupPacks.prepared(manager) || !options.resourcePacks.equals(preselected)) original.call(options, manager);
		}
		@Inject(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;textureManager:Lnet/minecraft/client/texture/TextureManager;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)) private void firstBackground(CallbackInfo ci) {
			MinecraftClient client = (MinecraftClient)(Object)this;
			backgroundSelection = List.copyOf(client.getResourcePackManager().getEnabledIds());
			StartupBackdrop.show(client);
			ResourceManager resources = StartupPacks.view(client.getResourceManager());
			MinimalMenuUi.prefetch(client.getLanguageManager(), resources);
			if (resources != null) earlyUi = EarlyUiManagers.prepare(client.getTextureManager(), resources);
			finishWindowIcon();
		}
		@WrapOperation(method = "<init>", at = @At(value = "NEW", target = "(Lnet/minecraft/client/texture/TextureManager;)Lnet/minecraft/client/font/FontManager;")) private FontManager reuseEarlyFonts(TextureManager textures, Operation<FontManager> original) {
			return earlyUi == null ? original.call(textures) : earlyUi.fonts();
		}
		@WrapOperation(method = "<init>", at = @At(value = "NEW", target = "(Lnet/minecraft/client/texture/TextureManager;)Lnet/minecraft/client/texture/GuiAtlasManager;")) private GuiAtlasManager reuseEarlyGui(TextureManager textures, Operation<GuiAtlasManager> original) {
			EarlyUiManagers prepared = earlyUi;
			earlyUi = null;
			return prepared == null ? original.call(textures) : prepared.gui();
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/Window;setIcon(Lnet/minecraft/resource/ResourcePack;Lnet/minecraft/client/util/Icons;)V")) private void deferWindowIcon(Window window, ResourcePack resources, Icons icons, Operation<Void> original) {
			if (!MinimalMenuUi.bootstrapAllowed) {
				original.call(window, resources, icons); return;
			}
			windowIcon = () -> {
				try {original.call(window, resources, icons);}
				catch (Exception failure) {
					ReLOADING.LOG.warn("[reLOADING] Cannot set the window icon", failure);}
			};
		}
		@Unique private void finishWindowIcon() {
			Runnable icon = windowIcon; windowIcon = null;
			if (icon != null) icon.run();
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackManager;createResourcePacks()Ljava/util/List;")) private List<ResourcePack> reuseStartupPacks(ResourcePackManager manager, Operation<List<ResourcePack>> original) {
			List<ResourcePack> selected = StartupPacks.selected();
			return selected == null || !List.copyOf(manager.getEnabledIds()).equals(backgroundSelection) ? original.call(manager) : selected;
		}
		@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ReloadableResourceManagerImpl;reload(Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/CompletableFuture;Ljava/util/List;)Lnet/minecraft/resource/ResourceReload;", shift = At.Shift.AFTER)) private void prepareMenuBeforeTail(CallbackInfo ci) {
			MinimalMenuUi.prepare((MinecraftClient)(Object)this, fontManager);
		}
		@Inject(method = "<init>", at = @At("TAIL")) private void constructed(RunArgs args, CallbackInfo ci) {
			EarlyStartup.constructed = !args.quickPlay.isEnabled();
			MinecraftClient client = (MinecraftClient)(Object)this;
			if (EarlyStartup.menuStable()) EarlyStartup.tryOpen(client, () -> finishedLoading = false);
		}
		@Inject(method = "render", at = @At("HEAD")) private void frame(CallbackInfo ci) {
			MinecraftClient client = (MinecraftClient)(Object)this;
			RenderTasks.frame();
			boolean opening = EarlyStartup.needsFirstMenuFrame(client);
			ApplyFrames.presentFirstMenu(client);
			if (!opening) {
				RetiredResources.release(false);
				ReloadWork.frame();
			}
			ReloadDisplay.tick(client);
			if (EarlyStartup.menuStable()) EarlyStartup.tryOpen(client, () -> finishedLoading = false);
			EarlyStartup.tick(client);
			prepareForScreen(client);
		}
		@Unique private static void prepareForScreen(MinecraftClient client) {
			Screen screen = client.currentScreen;
			if (screen instanceof MultiplayerScreen || screen instanceof ConnectScreen || screen instanceof RealmsMainScreen) StartupShapes.prepare();
			if (screen instanceof CreateWorldScreen create) CreateWorldWarmup.createScreen(create);
			else WorldgenWarmup.stop();
			if (screen instanceof SelectWorldScreen) {
				WorldWarmup.prepare(WorldWarmupMixin.Network::reloading$defaultChannel);
				CreateWorldWarmup.worldList(client);
			} else if (screen instanceof TitleScreen) CreateWorldWarmup.title(client);
		}
		@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;limitDisplayFPS(I)V", remap = false)) private void applyDuringFrameWait(int fps, Operation<Void> original) {
			MinecraftClient client = (MinecraftClient)(Object)this;
			if (fps > 0 && lastFrameEnd != 0L && !EarlyStartup.needsFirstMenuFrame(client)) {
				ReloadWork.idle(lastFrameEnd + 1_000_000_000L / fps - 1_000_000L);
			}
			original.call(fps);
			lastFrameEnd = System.nanoTime();
		}
		@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/Window;swapBuffers()V", shift = At.Shift.AFTER)) private void menuPresented(CallbackInfo ci) {
			if (EarlyStartup.needsFirstMenuFrame((MinecraftClient)(Object)this)) {
				EarlyStartup.menuPresented();
			}
		}
		@Shadow @Nullable private CompletableFuture<Void> resourceReloadFuture;
		@Shadow @Final private ResourcePackManager resourcePackManager;
		@Unique private CompletableFuture<Void> rescanning;
		@Unique private boolean rescanned;
		@Unique private boolean rescanAgain;
		@WrapMethod(method = "reloadResources()Ljava/util/concurrent/CompletableFuture;") private CompletableFuture<Void> rescanOnWorker(Operation<CompletableFuture<Void>> original) {
			MinecraftClient client = (MinecraftClient)(Object)this;
			if (rescanning != null) {rescanAgain = true; return rescanning;}
			if (!client.isFinishedLoading() || !client.isOnThread() || resourceReloadFuture != null || ReloadDisplay.inFlight() != null || client.getOverlay() != null) return original.call();
			CompletableFuture<Void> result = new CompletableFuture<>();
			rescanning = result;
			rescanAgain = false;
			PreparedReload.Scan packs = (PreparedReload.Scan)resourcePackManager;
			CompletableFuture.supplyAsync(packs::reloading$findProfiles, Util.getIoWorkerExecutor()).thenAcceptAsync(found -> {
				if (!rescanAgain) packs.reloading$scanWith(found);
			}, RenderTasks::execute).thenRunAsync(() -> PreparedReload.open(resourcePackManager), Util.getIoWorkerExecutor()).whenCompleteAsync((done, failure) -> {
				rescanning = null;
				if (failure != null) ReLOADING.LOG.warn("[reLOADING] Cannot rescan resource packs in the background, rescanning normally", failure);
				rescanned = failure == null && !rescanAgain;
				if (!rescanned) PreparedReload.discard();
				try {
					original.call().whenComplete((value, problem) -> {
						if (problem != null) result.completeExceptionally(problem); else result.complete(null);
					});
				} catch (RuntimeException | Error problem) {
					result.completeExceptionally(problem);
				} finally {rescanned = false; PreparedReload.discard();}
			}, RenderTasks::execute);
			return result;
		}
		@WrapOperation(method = "reloadResources(ZLnet/minecraft/client/MinecraftClient$LoadingContext;)Ljava/util/concurrent/CompletableFuture;", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackManager;scanPacks()V")) private void scanOnce(ResourcePackManager manager, Operation<Void> original) {
			if (rescanned) {rescanned = false; return;}
			original.call(manager);
		}
		@WrapOperation(method = "reloadResources(ZLnet/minecraft/client/MinecraftClient$LoadingContext;)Ljava/util/concurrent/CompletableFuture;", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackManager;createResourcePacks()Ljava/util/List;")) private List<ResourcePack> packsOpenedEarly(ResourcePackManager manager, Operation<List<ResourcePack>> original) {
			List<ResourcePack> early = PreparedReload.takePacks(manager);
			return early != null ? early : original.call(manager);
		}
		@Inject(method = "joinWorld", at = @At("HEAD")) private void shapesBeforeWorld(CallbackInfo ci) {StartupShapes.await();}
		@Inject(method = "close", at = @At("HEAD")) private void beforeClose(CallbackInfo ci) {StartupBackdrop.close(); MenuWarmup.clear(); ReloadSound.close(); RetiredResources.release(true);}
		@Inject(method = "close", at = @At("TAIL")) private void afterClose(CallbackInfo ci) {LastView.awaitExitWrite();}
	}
	@Mixin(ResourcePackManager.class) abstract static class ResourcePackScanMixin implements PreparedReload.Scan {
		@Unique private Map<String, ResourcePackProfile> found;
		@Shadow public abstract void scanPacks();
		@Shadow protected abstract Map<String, ResourcePackProfile> providePackProfiles();
		@Override public Map<String, ResourcePackProfile> reloading$findProfiles() {return providePackProfiles();}
		@Override public void reloading$scanWith(Map<String, ResourcePackProfile> found) {
			this.found = found;
			try {scanPacks();}
			finally {this.found = null;}
		}
		@WrapOperation(method = "scanPacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackManager;providePackProfiles()Ljava/util/Map;")) private Map<String, ResourcePackProfile> alreadyFound(ResourcePackManager manager, Operation<Map<String, ResourcePackProfile>> original) {
			return found != null ? found : original.call(manager);
		}
	}
	final static class CreateWorldWarmupMixin {
		@Mixin(CreateWorldScreen.class) abstract static class Create {
			@WrapOperation(method = "create(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/gui/screen/Screen;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/world/CreateWorldScreen;showMessage(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/text/Text;)V")) private static void silentWhilePreparing(MinecraftClient client, Text text, Operation<Void> original) {
				if (!CreateWorldWarmup.capturing()) original.call(client, text);
			}
			@WrapOperation(method = "create(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/gui/screen/Screen;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/SaveLoading;load(Lnet/minecraft/server/SaveLoading$ServerConfig;Lnet/minecraft/server/SaveLoading$LoadContextSupplier;Lnet/minecraft/server/SaveLoading$SaveApplierFactory;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;")) private static CompletableFuture<?> preparedDataPacks(SaveLoading.ServerConfig config, SaveLoading.LoadContextSupplier<?> context, SaveLoading.SaveApplierFactory<?, ?> applier, Executor prepare, Executor apply, Operation<CompletableFuture<?>> original) {
				return CreateWorldWarmup.load(config, applyOn -> original.call(config, context, applier, CreateWorldWarmup.capturing() ? CreateWorldWarmup.PREPARE : prepare, applyOn), apply);
			}
		}
		@Mixin(SaveLoading.class) abstract static class Loading {
			@WrapOperation(method = "method_42097", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/DataPackContents;refresh()V")) private static void refreshOnUse(DataPackContents contents, Operation<Void> original) {
				if (!CreateWorldWarmup.defer(contents)) original.call(contents);
			}
		}
	}
	final static class EarlyMenuRenderingMixin {
		@Mixin(targets = "net.minecraft.client.render.RenderLayer$MultiPhase") public abstract static class Layer extends RenderLayer implements EarlyStartup.Layer {
			@Shadow @Final private MultiPhaseParameters phases;
			private Layer(String name, VertexFormat format, VertexFormat.DrawMode mode, int size, boolean crumbling, boolean translucent, Runnable begin, Runnable end) {super(name, format, mode, size, crumbling, translucent, begin, end);}
			@Override public ImmutableList<RenderPhase> reloading$phases() {
				return ((EarlyStartup.Phases)(Object)phases).reloading$phases();
			}
		}
		@Mixin(targets = "net.minecraft.client.render.RenderLayer$MultiPhaseParameters") public interface Phases extends EarlyStartup.Phases {
			@Override @Accessor("phases") ImmutableList<RenderPhase> reloading$phases();
		}
		@Mixin(targets = "net.minecraft.client.render.RenderPhase$ShaderProgram") public interface Program extends EarlyStartup.Program {
			@Override @Accessor("supplier") Optional<Supplier<ShaderProgram>> reloading$supplier();
		}
		@Mixin(RenderLayer.class) abstract static class Layers {
			@Inject(method = "draw", at = @At("HEAD"), cancellable = true) private void unreadyProgram(BuiltBuffer buffer, CallbackInfo ci) {
				if (EarlyStartup.missingProgram((RenderLayer)(Object)this)) {
					buffer.close();
					ci.cancel();
				}
			}
		}
		@Mixin(VertexBuffer.class) abstract static class Vertices {
			@Inject(method = "draw(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/gl/ShaderProgram;)V", at = @At("HEAD"), cancellable = true) private void unreadyProgram(Matrix4f view, Matrix4f projection, ShaderProgram shader, CallbackInfo ci) {
				if (shader == null && EarlyStartup.menuUnready()) ci.cancel();
			}
		}
		@Mixin(DrawContext.class) abstract static class Gui {
			@Inject(method = "drawGuiTexture*", at = @At("HEAD"), cancellable = true) private void unreadySprites(CallbackInfo ci) {
				if (EarlyStartup.menuUnready() && !EarlyStartup.guiReady) ci.cancel();
			}
		}
	}
	final static class EarlyPreviewMixin {
		@Mixin(DrawContext.class) abstract static class Items {
			@Inject(method = "drawItem*", at = @At("HEAD"), cancellable = true) private void waitForItemModels(CallbackInfo ci) {if (EarlyStartup.pending() || ApplyFrames.presenting) ci.cancel();}
		}
		@Mixin(EntityRenderDispatcher.class) abstract static class Entities {
			@Inject(method = "render", at = @At("HEAD"), cancellable = true) private void waitForEntityModels(CallbackInfo ci) {if (EarlyStartup.pending() || ApplyFrames.presenting) ci.cancel();}
		}
	}
	final static class FactoryFramesMixin {
		@Mixin({EntityRenderers.class, BlockEntityRendererFactories.class}) abstract static class Factories {
			@WrapOperation(method = {"reloadEntityRenderers", "reloadPlayerRenderers", "reload"}, at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V", remap = false)) private static void betweenFactories(Map<Object, Object> entries, BiConsumer<Object, Object> action, Operation<Void> original) {
				original.call(entries, ApplyFrames.boundary(action));
			}
		}
		@Mixin(ModelLoader.class) abstract static class Models {
			@WrapOperation(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V", remap = false)) private void betweenModels(Map<Object, Object> models, BiConsumer<Object, Object> action, Operation<Void> original) {
				original.call(models, ApplyFrames.boundary(action));
			}
		}
	}
	@Mixin(MinecraftServer.class) abstract static class FaviconMixin {
		@Shadow private Optional<ServerMetadata.Favicon> loadFavicon() {throw new AssertionError();}
		@Unique private CompletableFuture<Optional<ServerMetadata.Favicon>> favicon;
		@WrapOperation(method = "runServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;setupServer()Z")) private boolean readFaviconAlongside(MinecraftServer server, Operation<Boolean> original) {
			try {favicon = CompletableFuture.supplyAsync(this::loadFavicon, Util.getIoWorkerExecutor());}
			catch (RuntimeException ignored) {favicon = null;}
			return original.call(server);
		}
		@WrapOperation(method = "runServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;loadFavicon()Ljava/util/Optional;")) private Optional<ServerMetadata.Favicon> readFavicon(MinecraftServer server, Operation<Optional<ServerMetadata.Favicon>> original) {
			CompletableFuture<Optional<ServerMetadata.Favicon>> reading = favicon;
			favicon = null;
			if (reading != null) {
				try {return reading.join();}
				catch (RuntimeException ignored) {}
			}
			return original.call(server);
		}
	}
	final static class FontLoadingMixin {
		@Mixin(FontManager.class) abstract static class Manager {
			@Shadow private static Set<FontFilterType> getActiveFilters(GameOptions options) {throw new AssertionError();}
			@WrapMethod(method = "insertFont") private void warm(List<Font.FontFilterPair> fonts, Font.FontFilterPair fallback, Operation<Void> original) {
				GlyphLoading.warm(fonts, fallback);
				GlyphLoading.prepare(Lists.reverse(fonts), getActiveFilters(MinecraftClient.getInstance().options));
			}
		}
		@Mixin(FontStorage.class) abstract static class Storage {
			@Shadow @Final private Int2ObjectMap<IntList> charactersByWidth;
			@Unique private volatile List<Font> widthsFrom;
			@WrapMethod(method = "applyFilters") private List<Font> select(List<Font.FontFilterPair> fonts, Set<FontFilterType> filters, Operation<List<Font>> original) {
				GlyphLoading.Selection selection = GlyphLoading.select(fonts, filters);
				widthsFrom = selection.allowed();
				return selection.used();
			}
			@Inject(method = "getObfuscatedGlyphRenderer", at = @At("HEAD")) private void widthsOnDemand(CallbackInfoReturnable<GlyphRenderer> cir) {
				List<Font> providers = widthsFrom;
				if (providers == null) return;
				widthsFrom = null;
				GlyphLoading.widths(providers, charactersByWidth);
			}
		}
	}
	@Mixin(Heightmap.class) abstract static class HeightmapMixin {
		@Inject(method = "populateHeightmaps", at = @At("HEAD"), cancellable = true) private static void nothingMissing(Chunk chunk, Set<Heightmap.Type> types, CallbackInfo ci) {
			if (types.isEmpty()) ci.cancel();
		}
	}
	@Mixin(MinecraftClient.class) abstract static class InitialScreensMixin {
		@Shadow @Final private CompletableFuture<ProfileResult> gameProfileFuture;
		@WrapMethod(method = "createInitScreens") private void profileBetweenFrames(List<Function<Runnable, Screen>> screens, Operation<Void> original) {
			if (!InitialScreens.defer(gameProfileFuture, () -> {
				MinecraftClient client = (MinecraftClient)(Object)this;
				List<Function<Runnable, Screen>> required = new ArrayList<>();
				original.call(required);
				Screen previous = client.currentScreen;
				Runnable next = () -> {
					client.setScreen(previous);
					InitialScreens.pending = false;
				};
				for (int index = required.size() - 1; index >= 0; index--) {
					Screen screen = required.get(index).apply(next);
					next = () -> client.setScreen(screen);
				}
				if (required.isEmpty()) InitialScreens.pending = false;
				else next.run();
			})) original.call(screens);
		}
		@WrapOperation(method = "getGameProfile", at = @At(value = "INVOKE", remap = false, target = "Ljava/util/concurrent/CompletableFuture;join()Ljava/lang/Object;")) private Object profileWithoutWaiting(CompletableFuture<?> profile, Operation<Object> original) {
			if (!profile.isDone() && ((MinecraftClient)(Object)this).isOnThread()) return null;
			return original.call(profile);
		}
	}
	final static class KeptChunkMeshesMixin {
		@Mixin(WorldRenderer.class) abstract static class Renderer {
			@Shadow @Final private MinecraftClient client;
			@Shadow private ClientWorld world;
			@Shadow private BuiltChunkStorage chunks;
			@Unique private boolean keeping;
			@WrapOperation(method = "reload()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/BuiltChunkStorage;clear()V")) private void keepInsteadOfClearing(BuiltChunkStorage storage, Operation<Void> original) {
				keeping = KeptChunkMeshes.keep(client, storage, world);
				if (!keeping) original.call(storage);
			}
			@WrapOperation(method = "reload()V", at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V", remap = false)) private void keepGlobalBlockEntities(Set<?> blockEntities, Operation<Void> original) {
				if (!keeping) original.call(blockEntities);
			}
			@WrapOperation(method = "reload()V", at = @At(value = "NEW", target = "(Lnet/minecraft/client/render/chunk/ChunkBuilder;Lnet/minecraft/world/World;ILnet/minecraft/client/render/WorldRenderer;)Lnet/minecraft/client/render/BuiltChunkStorage;")) private BuiltChunkStorage keptStorage(ChunkBuilder builder, World world, int viewDistance, WorldRenderer renderer, Operation<BuiltChunkStorage> original) {
				boolean kept = keeping;
				keeping = false;
				return kept ? KeptChunkMeshes.kept(chunks) : original.call(builder, world, viewDistance, renderer);
			}
			@Inject(method = "setWorld", at = @At("HEAD")) private void worldChanges(ClientWorld world, CallbackInfo ci) {
				KeptChunkMeshes.worldSet(client, world);
				if (world == null) DeferredTextures.flush(client);
			}
		}
		@Mixin(SpriteAtlasTexture.class) public interface Atlas extends KeptChunkMeshes.AtlasAccess {
			@Override @Accessor("sprites") Map<Identifier, Sprite> reloading$sprites();
		}
		@Mixin(BuiltChunkStorage.class) public interface Storage extends KeptChunkMeshes.StorageAccess {
			@Override @Accessor("chunks") ChunkBuilder.BuiltChunk[] reloading$chunks();
			@Override @Accessor("world") World reloading$world();
			@Override @Accessor("viewDistance") int reloading$viewDistance();
		}
	}
	@Mixin(Keyboard.class) abstract static class KeyboardLockMixin {
		@Inject(method = "onKey", at = @At("HEAD"), cancellable = true) private void lockedMenu(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
			if (action == GLFW.GLFW_RELEASE || key == GLFW.GLFW_KEY_F11) return;
			if (MinecraftClient.getInstance().currentScreen instanceof EarlyStartup.MenuInputLock menu && menu.reloading$inputLocked()) ci.cancel();
		}
	}
	@Mixin(ClientConnection.class) public interface LocalClientGroupAccess {
		@Accessor("LOCAL_CLIENT_IO_GROUP") static Supplier<?> reloading$localClientGroup() {throw new AssertionError();}
	}
	@Mixin(Main.class) abstract static class MainMixin {
		@Inject(method = "main", at = @At("HEAD"), remap = false) private static void launchWarmup(String[] args, CallbackInfo ci) {LaunchWarmup.start(args);}
		@WrapOperation(method = "main", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/crash/CrashReport;initCrashReport()V", remap = true)) private static void onlyReserveMemory(Operation<Void> original) {CrashMemoryReserve.reserveMemory();}
		@WrapOperation(method = "main", remap = false, at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/datafixer/Schemas;optimize(Ljava/util/Set;)Ljava/util/concurrent/CompletableFuture;")) private static CompletableFuture<?> schemasAlongsideBootstrap(Set<DSL.TypeReference> types, Operation<CompletableFuture<?>> original) {
			return DataFixerStart.start(() -> original.call(types));
		}
	}
	@Mixin(TitleScreen.class) abstract static class TitleControlsMixin implements EarlyStartup.MenuInputLock {
		@Shadow private boolean doBackgroundFade;
		@Unique private long waitStart;
		@Unique private boolean open;
		@Unique private final Set<ClickableWidget> hidden = Collections.newSetFromMap(new IdentityHashMap<>());
		@Inject(method = "render", at = @At("HEAD")) private void hideControlsUntilReady(CallbackInfo ci) {
			doBackgroundFade = false;
			TitleScreen screen = (TitleScreen)(Object)this;
			if (open) return;
			long now = System.nanoTime();
			if (waitStart == 0L) waitStart = now;
			boolean timedOut = now - waitStart > 3_000_000_000L;
			if (!EarlyStartup.menuStable() && !timedOut) {
				for (Element child : screen.children()) {
					if (child instanceof ClickableWidget widget && widget.visible) {widget.visible = false; hidden.add(widget);}
				}
				return;
			}
			open = true;
			for (ClickableWidget widget : hidden) widget.visible = true;
			hidden.clear();
		}
		@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I")) private int textWithControls(DrawContext context, TextRenderer renderer, String text, int x, int y, int color, Operation<Integer> original) {
			return open ? original.call(context, renderer, text, x, y, color) : 0;
		}
		@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V")) private void splashWithControls(SplashTextRenderer splash, DrawContext context, int width, TextRenderer renderer, int alpha, Operation<Void> original) {
			if (open) original.call(splash, context, width, renderer, alpha);
		}
		@Override public boolean reloading$inputLocked() {
			return !open;
		}
	}
	@Mixin(GameRenderer.class) abstract static class MenuTextProgramsMixin implements MinimalMenuUi.Programs {
		@Shadow @Final private Map<String, ShaderProgram> programs;
		@Unique private static ResourceFactory startupFactory;
		@Unique private static Map<String, ShaderProgram> startupPrograms;
		@Shadow private static ShaderProgram renderTypeTextIntensityProgram;
		@Shadow private static ShaderProgram renderTypeTextSeeThroughProgram;
		@Shadow private static ShaderProgram renderTypeTextIntensitySeeThroughProgram;
		@Shadow private static ShaderProgram renderTypeTextBackgroundProgram;
		@Shadow private static ShaderProgram renderTypeTextBackgroundSeeThroughProgram;
		@Shadow private static ShaderProgram renderTypeGuiTextHighlightProgram;
		@Override public void reloading$menuTextPrograms(ResourceFactory factory) {
			startupFactory = factory;
			startupPrograms = programs;
		}
		@Inject(method = {"loadPrograms", "close"}, at = @At("TAIL")) private void releaseStartupFactory(CallbackInfo ci) {
			startupFactory = null;
			startupPrograms = null;
		}
		@Unique private static ShaderProgram startupProgram(String name, VertexFormat format) {
			if (startupFactory == null) return null;
			try {
				ShaderProgram shader = new ShaderProgram(startupFactory, name, format);
				startupPrograms.put(name, shader);
				return shader;
			} catch (IOException failure) {throw new UncheckedIOException(failure);}
		}
		@Inject(method = "getRenderTypeTextIntensityProgram", at = @At("HEAD")) private static void lazyTextIntensity(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeTextIntensityProgram == null) renderTypeTextIntensityProgram = startupProgram("rendertype_text_intensity", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT);
		}
		@Inject(method = "getRenderTypeTextSeeThroughProgram", at = @At("HEAD")) private static void lazyTextSeeThrough(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeTextSeeThroughProgram == null) renderTypeTextSeeThroughProgram = startupProgram("rendertype_text_see_through", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT);
		}
		@Inject(method = "getRenderTypeTextIntensitySeeThroughProgram", at = @At("HEAD")) private static void lazyTextIntensitySeeThrough(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeTextIntensitySeeThroughProgram == null) renderTypeTextIntensitySeeThroughProgram = startupProgram("rendertype_text_intensity_see_through", VertexFormats.POSITION_COLOR_TEXTURE_LIGHT);
		}
		@Inject(method = "getRenderTypeTextBackgroundProgram", at = @At("HEAD")) private static void lazyTextBackground(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeTextBackgroundProgram == null) renderTypeTextBackgroundProgram = startupProgram("rendertype_text_background", VertexFormats.POSITION_COLOR_LIGHT);
		}
		@Inject(method = "getRenderTypeTextBackgroundSeeThroughProgram", at = @At("HEAD")) private static void lazyTextBackgroundSeeThrough(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeTextBackgroundSeeThroughProgram == null) renderTypeTextBackgroundSeeThroughProgram = startupProgram("rendertype_text_background_see_through", VertexFormats.POSITION_COLOR_LIGHT);
		}
		@Inject(method = "getRenderTypeGuiTextHighlightProgram", at = @At("HEAD")) private static void lazyGuiTextHighlight(CallbackInfoReturnable<ShaderProgram> cir) {
			if (renderTypeGuiTextHighlightProgram == null) renderTypeGuiTextHighlightProgram = startupProgram("rendertype_gui_text_highlight", VertexFormats.POSITION_COLOR);
		}
	}
	@Mixin(Block.class) abstract static class FaceCullingMixin {
		@WrapMethod(method = "shouldDrawSide") private static boolean cachedFace(BlockState state, BlockView world, BlockPos pos, Direction side, BlockPos otherPos, Operation<Boolean> original) {
			BlockState other = world.getBlockState(otherPos);
			if (state.isSideInvisible(other, side)) return false;
			if (!other.isOpaque()) return true;
			int known = FaceCulling.cached(state, other, side);
			if (known >= 0) return known == 1;
			boolean drawn = original.call(state, world, pos, side, otherPos);
			FaceCulling.store(state, other, side, drawn);
			return drawn;
		}
	}
	final static class ModelIdsMixin {
		@Mixin(AbstractBlock.AbstractBlockState.class) abstract static class State implements ModelIds {
			@Unique private ModelIdentifier modelId;
			@Override public ModelIdentifier reloading$modelId() {return modelId;}
			@Override public void reloading$modelId(ModelIdentifier id) {modelId = id;}
		}
		@Mixin(BlockModels.class) abstract static class Ids {
			@WrapMethod(method = "getModelId(Lnet/minecraft/util/Identifier;Lnet/minecraft/block/BlockState;)Lnet/minecraft/client/util/ModelIdentifier;") private static ModelIdentifier cachedId(Identifier id, BlockState state, Operation<ModelIdentifier> original) {
				ModelIds cache = (ModelIds)state;
				ModelIdentifier known = cache.reloading$modelId();
				if (known != null && known.id().equals(id)) return known;
				ModelIdentifier made = original.call(id, state);
				cache.reloading$modelId(made);
				return made;
			}
		}
	}
	@Mixin(Monitor.class) abstract static class MonitorModesMixin {
		@Shadow public abstract void populateVideoModes();
		@Unique private boolean queried;
		@Unique private boolean onlyCurrent;
		@WrapOperation(method = "populateVideoModes", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwGetVideoModes(J)Lorg/lwjgl/glfw/GLFWVidMode$Buffer;", remap = false)) private GLFWVidMode.Buffer currentModeFirst(long monitor, Operation<GLFWVidMode.Buffer> original) {
			GLFWVidMode current = queried ? null : GLFW.glfwGetVideoMode(monitor);
			queried = true;
			onlyCurrent = current != null;
			return onlyCurrent ? GLFWVidMode.create(current.address(), 1) : original.call(monitor);
		}
		@Inject(method = "findClosestVideoMode", at = @At("HEAD")) private void closest(Optional<VideoMode> mode, CallbackInfoReturnable<VideoMode> cir) {
			if (mode.isPresent()) readAll();
		}
		@Inject(method = {"findClosestVideoModeIndex", "getVideoMode", "getVideoModeCount"}, at = @At("HEAD")) private void listUsed(CallbackInfoReturnable<?> cir) {readAll();}
		@Unique private void readAll() {if (onlyCurrent) populateVideoModes();}
	}
	@Mixin(Mouse.class) abstract static class MouseMixin {
		@Shadow @Final private MinecraftClient client;
		@Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true) private void overlayClick(CallbackInfo ci) {
			if (client.currentScreen instanceof EarlyStartup.MenuInputLock menu && menu.reloading$inputLocked()) ci.cancel();
		}
	}
	@Mixin(MultipartModelComponent.class) abstract static class MultipartPredicatesMixin {
		@Unique private volatile Map.Entry<Object, Predicate<?>> predicate;
		@WrapMethod(method = "getPredicate") @SuppressWarnings({"rawtypes", "unchecked"}) private Predicate cachedPredicate(StateManager manager, Operation<Predicate> original) {
			Map.Entry<Object, Predicate<?>> known = predicate;
			if (known != null && known.getKey() == manager) return known.getValue();
			Predicate made = original.call(manager);
			predicate = Map.entry(manager, made);
			return made;
		}
	}
	@Mixin(NativeImage.class) abstract static class NativeUploadMixin implements WindowBackdrop.Pixels {
		@Shadow private long pointer;
		@Override public long reloading$address() {
			if (pointer == 0) throw new IllegalStateException("Image is already closed");
			return pointer;
		}
		@WrapMethod(method = "loadFromTextureImage(IZ)V") private void opaqueInPlace(int level, boolean removeAlpha, Operation<Void> original) {
			NativeImage image = (NativeImage)(Object)this;
			if (!removeAlpha || image.getFormat() != NativeImage.Format.RGBA) {
				original.call(level, removeAlpha);
				return;
			}
			original.call(level, false);
			long address = pointer + 3, end = pointer + 4L * image.getWidth() * image.getHeight();
			for (; address < end; address += 4) MemoryUtil.memPutByte(address, (byte)0xFF);
		}
		@WrapMethod(method = "upload(IIIIIIIZZZZ)V") private void tiles(int level, int x, int y, int skipX, int skipY, int width, int height, boolean blur, boolean clamp, boolean mipmap, boolean close, Operation<Void> original) {
			GpuAtlas plan = GpuAtlas.COLLECTING.get();
			if (plan == null) {original.call(level, x, y, skipX, skipY, width, height, blur, clamp, mipmap, close); return;}
			if (close) throw new IllegalStateException("Unsupported atlas source closes its input image");
			int channels = ((NativeImage)(Object)this).getFormat().getChannelCount();
			int tileWidth = Math.min(width, 512);
			int tileHeight = Math.max(1, 262144 / Math.max(1, tileWidth * channels));
			for (int row = 0; row < height; row += tileHeight) {
				for (int column = 0; column < width; column += tileWidth) {
					int sx = column, sy = row;
					int w = Math.min(tileWidth, width - column), h = Math.min(tileHeight, height - row);
					plan.add(() -> {
						plan.bind();
						original.call(level, x + sx, y + sy, skipX + sx, skipY + sy, w, h, blur, clamp, mipmap, false);
					});
				}
			}
		}
	}
	@Mixin(GameOptions.class) abstract static class OptionsMixin {
		@WrapOperation(method = "refreshResourcePacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;reloadResources()Ljava/util/concurrent/CompletableFuture;")) private CompletableFuture<Void> skip(MinecraftClient client, Operation<CompletableFuture<Void>> original) {
			return ResourcePackSelection.UNCHANGED.get() ? CompletableFuture.completedFuture(null) : original.call(client);
		}
	}
	@Mixin(ResourcePackOrganizer.class) abstract static class PackOrganizerMixin {
		@Shadow @Final private ResourcePackManager resourcePackManager;
		@Shadow @Final private List<ResourcePackProfile> enabledPacks;
		@Unique private List<String> initial;
		@Inject(method = "<init>", at = @At("RETURN")) private void snapshot(CallbackInfo ci) {initial = enabledPacks.stream().map(ResourcePackProfile::getId).toList();}
		@WrapMethod(method = "apply") private void apply(Operation<Void> original) {
			boolean previous = ResourcePackSelection.UNCHANGED.get();
			boolean local = resourcePackManager == MinecraftClient.getInstance().getResourcePackManager();
			ResourcePackSelection.UNCHANGED.set(local && initial.equals(enabledPacks.stream().map(ResourcePackProfile::getId).toList()));
			try {original.call();}
			finally {ResourcePackSelection.UNCHANGED.set(previous);}
		}
	}
	@Mixin(ServerChunkLoadingManager.class) abstract static class EndlessUnloadMixin {
		@ModifyExpressionValue(method = "unloadChunks", at = @At(value = "INVOKE", remap = false, target = "Ljava/util/Queue;size()I")) private int countQueuedUnloads(int queued, @Share("unloads") LocalIntRef unloads) {
			unloads.set(queued);
			return queued;
		}
		@WrapOperation(method = "unloadChunks", at = @At(value = "INVOKE", ordinal = 1, remap = false, target = "Ljava/util/function/BooleanSupplier;getAsBoolean()Z")) private boolean retryUnloadsNextTick(BooleanSupplier keepTicking, Operation<Boolean> original, @Share("unloads") LocalIntRef unloads) {
			int remaining = unloads.get();
			unloads.set(remaining - 1);
			return remaining > 0 && original.call(keepTicking);
		}
	}
	final static class ParallelChunkSavesMixin {
		@Mixin(ServerChunkLoadingManager.class) abstract static class Manager {
			@Shadow @Final ServerWorld world;
			@WrapOperation(method = "save(Lnet/minecraft/world/chunk/Chunk;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerChunkLoadingManager;setNbt(Lnet/minecraft/util/math/ChunkPos;Lnet/minecraft/nbt/NbtCompound;)Ljava/util/concurrent/CompletableFuture;")) private CompletableFuture<Void> compressWhileStopping(ServerChunkLoadingManager self, ChunkPos pos, NbtCompound nbt, Operation<CompletableFuture<Void>> original) {
				CompletableFuture<Void> stored = original.call(self, pos, nbt);
				if (!world.getServer().isRunning()) ParallelChunkSaves.compress(nbt, stored);
				return stored;
			}
		}
		@Mixin(RegionBasedStorage.class) abstract static class Region {
			@Shadow protected abstract RegionFile getRegionFile(ChunkPos pos) throws IOException;
			@WrapMethod(method = "write(Lnet/minecraft/util/math/ChunkPos;Lnet/minecraft/nbt/NbtCompound;)V") private void writeCompressed(ChunkPos pos, @Nullable NbtCompound nbt, Operation<Void> original) throws IOException {
				ByteBuffer bytes = null;
				RegionFileAccess file = null;
				if (nbt != null) {
					file = (RegionFileAccess)getRegionFile(pos);
					bytes = ParallelChunkSaves.take(nbt, file.reloading$compressionFormat());
				}
				if (bytes == null) original.call(pos, nbt);
				else file.reloading$writeChunk(pos, bytes);
			}
		}
		@Mixin(RegionFile.class) public interface RegionFileAccess {
			@Accessor("compressionFormat") ChunkCompressionFormat reloading$compressionFormat();
			@Invoker("writeChunk") void reloading$writeChunk(ChunkPos pos, ByteBuffer bytes) throws IOException;
		}
	}
	final static class ParallelDecodeMixin {
		private static final String APPLY = "apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V";
		private static final String PARSE = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;";
		@Mixin(value = RecipeManager.class, priority = 500) abstract static class Recipes {
			@Shadow @Final private RegistryWrapper.WrapperLookup registryLookup;
			@WrapMethod(method = APPLY) private void decodeTogether(Map<Identifier, JsonElement> recipes, ResourceManager manager, Profiler profiler, Operation<Void> original) {
				RegistryWrapper.WrapperLookup registries = registryLookup;
				ParallelDecode.decodeInParallel(Recipe.CODEC, recipes, () -> {
					RegistryOps<JsonElement> ops = registries.getOps(JsonOps.INSTANCE);
					return (id, json) -> Recipe.CODEC.parse(ops, json);
				}, () -> original.call(recipes, manager, profiler));
			}
			@WrapOperation(method = APPLY, at = @At(value = "INVOKE", remap = false, target = PARSE)) private DataResult<?> decoded(Codec<?> codec, DynamicOps<?> ops, Object element, Operation<DataResult<?>> original) {
				return ParallelDecode.take(codec, element, () -> original.call(codec, ops, element));
			}
		}
		@Mixin(value = ServerAdvancementLoader.class, priority = 500) abstract static class Advancements {
			@Shadow @Final private RegistryWrapper.WrapperLookup registryLookup;
			@WrapMethod(method = APPLY) private void decodeTogether(Map<Identifier, JsonElement> advancements, ResourceManager manager, Profiler profiler, Operation<Void> original) {
				RegistryWrapper.WrapperLookup registries = registryLookup;
				ParallelDecode.decodeInParallel(Advancement.CODEC, advancements, () -> {
					RegistryOps<JsonElement> ops = registries.getOps(JsonOps.INSTANCE);
					return (id, json) -> Advancement.CODEC.parse(ops, json);
				}, () -> original.call(advancements, manager, profiler));
			}
			@WrapOperation(method = "method_20723", at = @At(value = "INVOKE", remap = false, target = PARSE)) private DataResult<?> decoded(Codec<?> codec, DynamicOps<?> ops, Object element, Operation<DataResult<?>> original) {
				return ParallelDecode.take(codec, element, () -> original.call(codec, ops, element));
			}
		}
		@Mixin(value = ReloadableRegistries.class, priority = 500) abstract static class LootTables {
			@WrapOperation(method = "method_58279", at = @At(value = "INVOKE", remap = false, target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V")) private static void decodeTogether(Map<Identifier, JsonElement> elements, BiConsumer<Identifier, JsonElement> loop, Operation<Void> original, @Local(argsOnly = true) LootDataType<?> type, @Local(argsOnly = true) RegistryOps<JsonElement> ops) {
				Codec<?> codec = type.codec();
				RegistryWrapper.WrapperLookup registries = ((Ops)ops).reloading$infoGetter() instanceof CachedInfo cached ? cached.reloading$registries() : null;
				if (registries == null) {original.call(elements, loop); return;}
				ParallelDecode.decodeInParallel(type, elements, () -> {
					RegistryOps<JsonElement> own = registries.getOps(JsonOps.INSTANCE);
					return (id, json) -> codec.parse(own, json);
				}, () -> original.call(elements, loop));
			}
		}
		@Mixin(value = LootDataType.class, priority = 500) abstract static class LootParse {
			@WrapOperation(method = "parse", at = @At(value = "INVOKE", remap = false, target = PARSE)) private DataResult<?> decoded(Codec<?> codec, DynamicOps<?> ops, Object element, Operation<DataResult<?>> original) {
				return ParallelDecode.take(this, element, () -> original.call(codec, ops, element));
			}
		}
		@Mixin(RegistryOps.class) public interface Ops {
			@Accessor("registryInfoGetter") RegistryOps.RegistryInfoGetter reloading$infoGetter();
		}
		@Mixin(targets = "net.minecraft.registry.RegistryOps$CachedRegistryInfoGetter") public interface CachedInfo {
			@Accessor("registriesLookup") RegistryWrapper.WrapperLookup reloading$registries();
		}
	}
	@Mixin(SinglePreparationResourceReloader.class) abstract static class ShaderPrepareMixin {
		@WrapOperation(method = "reload", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", remap = false)) private CompletableFuture<Object> prepareShaders(Supplier<Object> prepare, Executor worker, Operation<CompletableFuture<Object>> original, @Local(argsOnly = true) ResourceManager manager) {
			if ((Object)this instanceof ShaderPlan.Holder shaders) shaders.reloading$shaderPlan(null);
			CompletableFuture<Object> result = original.call(prepare, worker);
			ReloadWork active = ReloadWork.current;
			Executor render = active != null && !active.isFinished() ? active : null;
			if (render != null && (Object)this instanceof ShaderPlan.Holder shaders) {
				return result.thenCompose(value -> {
					ShaderPlan.prepared((ResourceFactory)value, manager);
					return ShaderPlan.compile((ResourceFactory)value, render).thenApply(plan -> {
						shaders.reloading$shaderPlan(plan); return value;
					});
				});
			}
			return result;
		}
		@WrapOperation(method = "reload", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenAcceptAsync(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", remap = false)) private CompletableFuture<Void> installShaders(CompletableFuture<Object> ready, Consumer<Object> action, Executor executor, Operation<CompletableFuture<Void>> original) {
			if ((Object)this instanceof ShaderPlan.Holder shaders) {
				return original.call(ready, (Consumer<Object>)value -> {
					ShaderPlan plan = shaders.reloading$shaderPlan();
					shaders.reloading$shaderPlan(null);
					if (plan != null) plan.install(() -> action.accept(value));
					else action.accept(value);
				}, executor);
			}
			return original.call(ready, action, executor);
		}
	}
	@Mixin(GameRenderer.class) abstract static class ProgressRenderMixin {
		@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;draw()V")) private void progress(CallbackInfo ci, @Local DrawContext context) {
			ReloadDisplay.render(context);
		}
	}
	final static class QuitAccessors {
		@Mixin(MinecraftServer.class) public interface Server extends BackgroundSaves.ServerAccess {
			@Override @Accessor("session") LevelStorage.Session reloading$session();
			@Override @Accessor("running") void reloading$setRunning(boolean running);
		}
		@Mixin(LevelStorage.class) public interface Summaries {
			@Invoker("readSummary") LevelSummary reloading$readSummary(LevelStorage.LevelSave save, boolean locked);
		}
		@Mixin(MinecraftClient.class) public interface Client extends BackgroundSaves.ClientAccess {
			@Override @Invoker("render") void reloading$render(boolean tick);
		}
		@Mixin(Screen.class) public interface Tooltip {
			@Invoker("setTooltip") void reloading$tooltip(Text text);
		}
		@Mixin(LevelProperties.class) public interface Properties {
			@Accessor("levelInfo") LevelInfo reloading$levelInfo();
		}
		@Mixin(LevelInfo.class) public interface Info {
			@Mutable @Accessor("name") void reloading$setName(String name);
		}
		@Mixin(EntityChunkDataAccess.class) public interface EntityStorage {
			@Accessor("world") ServerWorld reloading$world();
		}
	}
	@Mixin(MinecraftClient.class) abstract static class QuitClientMixin {
		@Redirect(method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/integrated/IntegratedServer;isStopping()Z")) private boolean saveInBackground(IntegratedServer server) {
			BackgroundSaves.detach(server);
			return true;
		}
		@WrapWithCondition(method = "reset", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;render(Z)V")) private boolean skipSavingScreen(MinecraftClient client, boolean tick, Screen screen) {
			return !TerrainSkip.hidden && !(screen instanceof MessageScreen && screen.getTitle().equals(Text.translatable("menu.savingLevel")));
		}
		@WrapWithCondition(method = "reset", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V")) private boolean noDimensionScreen(MinecraftClient client, Screen screen) {return !TerrainSkip.hidden;}
		@Inject(method = "stop", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;disconnect()V", shift = At.Shift.AFTER)) private void finishSavesOnExit(CallbackInfo ci) {BackgroundSaves.exit();}
		@Inject(method = "printCrashReport(Lnet/minecraft/client/MinecraftClient;Ljava/io/File;Lnet/minecraft/util/crash/CrashReport;)V", at = @At("HEAD")) private static void finishSavesOnCrash(CallbackInfo ci) {BackgroundSaves.exit();}
	}
	@Mixin(targets = "net.minecraft.client.main.Main$2") abstract static class QuitShutdownMixin {
		@Inject(method = "run", at = @At("TAIL"), remap = false) private void finishSavesOnShutdown(CallbackInfo ci) {BackgroundSaves.shutdown();}
	}
	final static class QuitScreensMixin {
		@Mixin(IntegratedServerLoader.class) abstract static class Loader {
			@Shadow @Final private LevelStorage storage;
			@Inject(method = "start(Ljava/lang/String;Ljava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true) private void joinAfterSave(String name, Runnable onCancel, CallbackInfo ci) {
				BackgroundSaves.saving(storage.getSavesDirectory().resolve(name)).ifPresent(server -> BackgroundSaves.await(server, ci));
				if (ci.isCancelled()) onCancel.run();
			}
		}
		@Mixin(EditWorldScreen.class) abstract static class Edit {
			@Shadow @Final private LevelStorage.Session storageSession;
			@Inject(method = {"method_54595", "method_54596"}, at = @At("HEAD"), remap = false, cancellable = true) private void editAfterSave(CallbackInfo ci) {
				BackgroundSaves.saving(storageSession).ifPresent(server -> BackgroundSaves.await(server, ci));
			}
		}
		@Mixin(OptimizeWorldScreen.class) abstract static class Optimize {
			@Inject(method = "create", at = @At("HEAD")) private static void optimizeAfterSave(MinecraftClient client, BooleanConsumer callback, DataFixer fixer, LevelStorage.Session session, boolean eraseCache, CallbackInfoReturnable<OptimizeWorldScreen> cir) {
				BackgroundSaves.saving(session).ifPresent(BackgroundSaves::await);
			}
		}
		@Mixin(RealmsUploadScreen.class) abstract static class Realms {
			@Inject(method = "tarGzipArchive", at = @At("HEAD")) private void uploadAfterSave(File directory, CallbackInfoReturnable<File> cir) {
				BackgroundSaves.saving(directory.toPath()).ifPresent(BackgroundSaves::await);
			}
		}
	}
	@Mixin(ServerEntityManager.class) abstract static class QuitEntitiesMixin {
		@Shadow @Final private ChunkDataAccess<?> dataAccess;
		@ModifyExpressionValue(method = "flush", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/LongSet;isEmpty()Z", remap = false)) private boolean skipDeletedEntities(boolean empty) {
			return empty || dataAccess instanceof QuitAccessors.EntityStorage storage && BackgroundSaves.isDeleted(storage.reloading$world().getServer());
		}
	}
	@Mixin(MinecraftServer.class) abstract static class QuitServerMixin {
		@Inject(method = "exit", at = @At("RETURN")) private void saved(CallbackInfo ci) {
			if ((Object)this instanceof IntegratedServer server) BackgroundSaves.finished(server);
		}
		@WrapWithCondition(method = "shutdown", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerManager;saveAllPlayerData()V")) private boolean skipDeletedPlayers(PlayerManager players) {return !BackgroundSaves.isDeleted((MinecraftServer)(Object)this);}
		@Inject(method = "save", cancellable = true, at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;")) private void skipDeletedWorld(CallbackInfoReturnable<Boolean> cir) {
			if (!BackgroundSaves.isDeleted((MinecraftServer)(Object)this)) return;
			cir.setReturnValue(false);
		}
	}
	@Mixin(LevelStorage.Session.class) abstract static class QuitSessionMixin implements BackgroundSaves.SessionAccess {
		@Shadow @Final private String directoryName;
		@Shadow @Final private SessionLock lock;
		@Shadow @Final private LevelStorage.LevelSave directory;
		@Override public boolean reloading$lockValid() {return lock.isValid();}
		@Override public Path reloading$path() {return directory.path();}
		@Synchronized @Shadow public abstract PlayerSaveHandler createSaveHandler();
		@Synchronized @Shadow public abstract @Nullable LevelSummary getLevelSummary(Dynamic<?> dynamic);
		@Synchronized @Shadow protected abstract @Nullable Dynamic<?> readLevelProperties(boolean old);
		@Synchronized @Shadow public abstract void backupLevelDataFile(DynamicRegistryManager registries, SaveProperties properties, @Nullable NbtCompound player);
		@Synchronized @Shadow public abstract long createBackup() throws IOException;
		@Synchronized @Shadow public abstract void deleteSessionLock() throws IOException;
		@Synchronized @Shadow protected abstract void save(Consumer<NbtCompound> processor) throws IOException;
		@Synchronized @Shadow public abstract void close() throws IOException;
		@Inject(method = "createBackup", at = @At("HEAD")) private void backupAfterSave(CallbackInfoReturnable<Long> cir) {
			BackgroundSaves.saving((LevelStorage.Session)(Object)this).ifPresent(BackgroundSaves::await);
		}
		@Inject(method = "save(Ljava/lang/String;)V", at = @At("TAIL")) private void renameSaving(String name, CallbackInfo ci) {
			BackgroundSaves.saving((LevelStorage.Session)(Object)this).ifPresent(server -> {
				if (server.getSaveProperties() instanceof QuitAccessors.Properties properties)
					((QuitAccessors.Info)(Object)properties.reloading$levelInfo()).reloading$setName(name);
			});
		}
		@Inject(method = "backupLevelDataFile(Lnet/minecraft/registry/DynamicRegistryManager;Lnet/minecraft/world/SaveProperties;Lnet/minecraft/nbt/NbtCompound;)V", at = @At("HEAD"), cancellable = true) private void skipDeletedLevelData(CallbackInfo ci) {
			if (BackgroundSaves.isDeleted((LevelStorage.Session)(Object)this)) ci.cancel();
		}
		@Inject(method = "deleteSessionLock", at = @At("TAIL")) private void deletedWhileSaving(CallbackInfo ci) {
			BackgroundSaves.markDeleted((LevelStorage.Session)(Object)this);
			LastView.forget(LastView.singleplayerKey(directoryName));
		}
		@WrapWithCondition(method = "close", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/SessionLock;close()V")) private boolean keepServerLock(SessionLock lock) {return BackgroundSaves.releaseLock((LevelStorage.Session)(Object)this);}
		@Inject(method = "checkValid", at = @At("HEAD")) private void unsynchronizedAccess(CallbackInfo ci) {
			if (Thread.holdsLock(this)) return;
			BackgroundSaves.saving((LevelStorage.Session)(Object)this).ifPresent(server -> {
				ReLOADING.LOG.warn("[reLOADING] Something used the world \"{}\" while it was still saving", directoryName);
				if (!server.isOnThread()) BackgroundSaves.await(server);
			});
		}
	}
	@Mixin(LevelStorage.class) abstract static class QuitStorageMixin {
		@Shadow @Final private Path savesDirectory;
		@Inject(method = {"createSession", "createSessionWithoutSymlinkCheck"}, require = 2, at = @At("HEAD")) private void settleBeforeOpen(String name, CallbackInfoReturnable<LevelStorage.Session> cir) {
			BackgroundSaves.saving(savesDirectory.resolve(name)).ifPresent(BackgroundSaves::await);
		}
		@Inject(method = "method_43418", remap = false, at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"), cancellable = true) private void listSaving(LevelStorage.LevelSave save, CallbackInfoReturnable<LevelSummary> cir) {
			Optional<LevelStorage.Session> borrowed = BackgroundSaves.borrow(save.path());
			if (borrowed.isPresent()) {
				try (LevelStorage.Session session = borrowed.get()) {cir.setReturnValue(session.getLevelSummary(session.readLevelProperties()));}
				catch (Exception failure) {
					ReLOADING.LOG.error("[reLOADING] Cannot read the summary of a saving world", failure);}
				return;
			}
			boolean locked;
			try {locked = SessionLock.isLocked(save.path());}
			catch (Exception ignored) {return;}
			try {cir.setReturnValue(((QuitAccessors.Summaries)this).reloading$readSummary(save, locked));}
			catch (RuntimeException failure) {}
		}
	}
	@Mixin(WorldListWidget.WorldEntry.class) abstract static class QuitWorldEntryMixin {
		@Shadow @Final private SelectWorldScreen screen;
		@Shadow @Final private MinecraftClient client;
		@Shadow @Final LevelSummary level;
		@WrapOperation(method = {"edit", "recreate"}, require = 2, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelStorage;createSession(Ljava/lang/String;)Lnet/minecraft/world/level/storage/LevelStorage$Session;")) private LevelStorage.Session editSaving(LevelStorage storage, String name, Operation<LevelStorage.Session> original) {
			return BackgroundSaves.borrow(storage.getSavesDirectory().resolve(name)).orElseGet(() -> original.call(storage, name));
		}
		@WrapOperation(method = "delete", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelStorage;createSessionWithoutSymlinkCheck(Ljava/lang/String;)Lnet/minecraft/world/level/storage/LevelStorage$Session;")) private LevelStorage.Session deleteSaving(LevelStorage storage, String name, Operation<LevelStorage.Session> original) {
			return BackgroundSaves.borrow(storage.getSavesDirectory().resolve(name)).orElseGet(() -> original.call(storage, name));
		}
		@Inject(method = "edit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/toast/SystemToast;addWorldAccessFailureToast(Lnet/minecraft/client/MinecraftClient;Ljava/lang/String;)V")) private void backToList(CallbackInfo ci) {client.setScreen(screen);}
		@Inject(method = "render", at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER, target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I")) private void savingTime(DrawContext context, int index, int y, int x, int width, int height, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo ci) {
			if (!BackgroundSaves.isActive()) return;
			BackgroundSaves.Saving saving = BackgroundSaves.find(client.getLevelStorage().getSavesDirectory().resolve(level.getName()));
			if (saving == null) return;
			String time = saving.elapsed() + " \u231B";
			int textWidth = client.textRenderer.getWidth(time);
			int textX = x + width - textWidth - 4, textY = y + 1;
			context.drawText(client.textRenderer, time, textX, textY, -6939106, false);
			if (mouseX >= textX && mouseX < textX + textWidth && mouseY >= textY && mouseY < textY + client.textRenderer.fontHeight)
				((QuitAccessors.Tooltip)screen).reloading$tooltip(Text.translatable("menu.savingLevel"));
		}
	}
	@Mixin(AccessibilityOptionsScreen.class) abstract static class NoMonochromeLogoMixin {
		@ModifyReturnValue(method = "getOptions", at = @At("RETURN")) private static SimpleOption<?>[] withoutLogoOption(SimpleOption<?>[] options) {return Arrays.stream(options).filter(option -> option != MinecraftClient.getInstance().options.getMonochromeLogo()).toArray(SimpleOption<?>[]::new);}
	}
	@Mixin(MinecraftClient.class) abstract static class ReloadDisplayMixin {
		@Inject(method = "setOverlay", at = @At("HEAD"), cancellable = true) private void detach(Overlay overlay, CallbackInfo ci) {
			MinecraftClient client = (MinecraftClient)(Object)this;
			if (overlay instanceof SplashOverlay splash && client.isFinishedLoading()) {
				ReloadDisplay.active = splash;
				ci.cancel();
			}
		}
		@ModifyExpressionValue(method = {"reloadResources(ZLnet/minecraft/client/MinecraftClient$LoadingContext;)Ljava/util/concurrent/CompletableFuture;", "render"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;overlay:Lnet/minecraft/client/gui/screen/Overlay;")) private Overlay reloadGuard(Overlay original) {
			return original == null && ReloadDisplay.inFlight() != null ? ReloadDisplay.inFlight() : original;
		}
	}
	@Mixin(ReloadableResourceManagerImpl.class) abstract static class ReloadManagerMixin {
		@Shadow @Final private ResourceType type;
		@Unique private LifecycledResourceManager retiring;
		@WrapOperation(method = "reload", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/LifecycledResourceManager;close()V")) private void closeAfterOpening(LifecycledResourceManager previous, Operation<Void> original) {
			if (retiring != null) original.call(retiring);
			retiring = previous;
		}
		@WrapOperation(method = "reload", at = @At(value = "NEW", target = "(Lnet/minecraft/resource/ResourceType;Ljava/util/List;)Lnet/minecraft/resource/LifecycledResourceManagerImpl;")) private LifecycledResourceManagerImpl startupSnapshot(ResourceType type, List<ResourcePack> packs, Operation<LifecycledResourceManagerImpl> original) {
			try {
				LifecycledResourceManagerImpl prepared = PreparedReload.takeManager(type, packs);
				if (prepared == null) prepared = StartupPacks.take((ResourceManager)this, type, packs);
				return prepared != null ? prepared : original.call(type, packs);
			} finally {
				LifecycledResourceManager previous = retiring;
				retiring = null;
				if (previous != null) previous.close();
			}
		}
		@WrapOperation(method = "reload", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/SimpleResourceReload;start(Lnet/minecraft/resource/ResourceManager;Ljava/util/List;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/CompletableFuture;Z)Lnet/minecraft/resource/ResourceReload;")) private ResourceReload pace(ResourceManager manager, List<ResourceReloader> reloaders, Executor prepare, Executor apply, CompletableFuture<Unit> initial, boolean profiled, Operation<ResourceReload> original) {
			if (type != ResourceType.CLIENT_RESOURCES) return original.call(manager, reloaders, prepare, apply, initial, profiled);
			MinecraftClient client = MinecraftClient.getInstance();
			boolean inWorld = client.world != null && client.isFinishedLoading() && client.isOnThread();
			Executor preparation = ReloadThreads.prepare(prepare, inWorld);
			ReloadWork work = new ReloadWork(apply);
			StartupPhases phases = !client.isFinishedLoading() && !EarlyStartup.started ? new StartupPhases() : null;
			ResourceReload result;
			StartupPhases.offer(phases);
			try {result = original.call(manager, reloaders, preparation, work, initial, profiled);}
			catch (Throwable failure) {StartupPhases.offer(null); throw failure;}
			if (inWorld) ReloadThreads.renderPriority(true);
			boolean startup = !client.isFinishedLoading();
			if (phases != null) {
				result = new StartupReload(result, phases, rest -> SimpleResourceReload.create(manager, rest, preparation, work, initial), work::nextFrame, () -> EarlyStartup.menuReady = true);
			}
			if (startup) {
				EarlyStartup.started = true;
				EarlyStartup.completion = result.whenComplete();
			}
			work.startQueueing();
			result.whenComplete().whenComplete((value, failure) -> {
				MinimalMenuUi.releaseStartup(manager);
				if (inWorld) RenderTasks.execute(() -> ReloadThreads.renderPriority(false));
				work.finish(failure == null);
				if (startup) AfterMenu.open();
			});
			return result;
		}
	}
	@Mixin(LifecycledResourceManagerImpl.class) abstract static class ResourceFramesMixin {
		@Inject(method = {"getResource", "getAllResources", "findResources", "findAllResources"}, at = @At("RETURN")) private void menuReadBoundary(CallbackInfoReturnable<?> cir) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client != null && client.world == null) ApplyFrames.resourceCheckpoint();
		}
	}
	@Mixin(Resource.class) abstract static class ResourceReaderMixin {
		@Shadow public abstract InputStream getInputStream() throws IOException;
		@Inject(method = "getReader", at = @At("HEAD"), cancellable = true) private void compactReader(CallbackInfoReturnable<BufferedReader> cir) throws IOException {
			String text;
			try (InputStream input = getInputStream()) {text = readText(input);}
			cir.setReturnValue(new BufferedReader(new StringReader(text), Math.clamp(text.length(), 16, 8192)));
		}
		@Unique private static String readText(InputStream input) throws IOException {
			int hint = input.available();
			byte[] buffer = new byte[hint > 0 && hint < (1 << 26) ? hint + 1 : 1024];
			int length = 0;
			while (true) {
				int read = input.read(buffer, length, buffer.length - length);
				if (read < 0) break;
				length += read;
				if (length == buffer.length) buffer = Arrays.copyOf(buffer, buffer.length * 2);
			}
			return new String(buffer, 0, length, StandardCharsets.UTF_8);
		}
	}
	@Mixin(ConnectScreen.class) abstract static class ServerEntryMixin {
		@WrapMethod(method = "connect(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;ZLnet/minecraft/client/network/CookieStorage;)V") private static void connectWhenReady(Screen parent, MinecraftClient client, ServerAddress address, ServerInfo info, boolean quickPlay, CookieStorage cookies, Operation<Void> original) {
			CreateWorldWarmup.settle();
			if (!EarlyStartup.deferEntry(() -> original.call(parent, client, address, info, quickPlay, cookies))) {
				original.call(parent, client, address, info, quickPlay, cookies);
			}
		}
	}
	@Mixin(ShaderProgram.class) abstract static class ShaderBindMixin {
		@Unique private final Object2IntOpenHashMap<String> samplerLocations = new Object2IntOpenHashMap<>();
		@Unique private int samplerProgram;
		@WrapOperation(method = "bind", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/GlUniform;getUniformLocation(ILjava/lang/CharSequence;)I")) private int cachedSamplerLocation(int program, CharSequence name, Operation<Integer> original) {
			if (program != samplerProgram) {samplerLocations.clear(); samplerProgram = program;}
			String key = name.toString();
			if (samplerLocations.containsKey(key)) return samplerLocations.getInt(key);
			int location = original.call(program, name);
			samplerLocations.put(key, location);
			return location;
		}
	}
	@Mixin(targets = "net.minecraft.client.render.GameRenderer$1") abstract static class ShaderListenerMixin implements ShaderPlan.Holder {
		@Unique private volatile ShaderPlan plan;
		@Override public ShaderPlan reloading$shaderPlan() {return plan;}
		@Override public void reloading$shaderPlan(ShaderPlan plan) {this.plan = plan;}
	}
	final static class ShaderProgramsMixin {
		@Mixin(GameRenderer.class) abstract static class Programs {
			@Shadow @Final private Map<String, ShaderProgram> programs;
			@WrapOperation(method = "loadPrograms", at = @At(value = "NEW", target = "(Lnet/minecraft/resource/ResourceFactory;Ljava/lang/String;Lnet/minecraft/client/render/VertexFormat;)Lnet/minecraft/client/gl/ShaderProgram;")) private ShaderProgram compiled(ResourceFactory factory, String name, VertexFormat format, Operation<ShaderProgram> original) {
				ShaderPlan plan = ShaderPlan.CURRENT.get();
				if (plan == null) return original.call(factory, name, format);
				ShaderProgram kept = plan.reusable(programs, name, format);
				if (kept != null) return kept;
				ShaderProgram program = plan.take(name, format);
				return program != null ? program : original.call(factory, name, format);
			}
			@WrapOperation(method = "loadPrograms", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", ordinal = 0, remap = false)) private void stagesAlreadyReleased(List<ShaderStage> stages, Consumer<ShaderStage> action, Operation<Void> original) {
				if (ShaderPlan.CURRENT.get() == null) original.call(stages, action);
			}
			@WrapOperation(method = "loadPrograms", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;clearPrograms()V")) private void keepUnchanged(GameRenderer self, Operation<Void> original) {
				ShaderPlan plan = ShaderPlan.CURRENT.get();
				if (plan == null) {original.call(self); return;}
				for (ShaderProgram program : programs.values()) if (!plan.keeps(program)) program.close();
				programs.clear();
			}
			@Inject(method = "loadPrograms", at = @At("TAIL")) private void loaded(CallbackInfo ci) {ShaderPlan.loaded();}
		}
	}
	final static class SoundContextMixin {
		@Mixin(SoundManager.class) abstract static class Manager {
			@WrapOperation(method = "apply(Lnet/minecraft/client/sound/SoundManager$SoundList;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundSystem;reloadSounds()V")) private void resourceUpdate(SoundSystem system, Operation<Void> original) {
				boolean previous = SoundReload.RESOURCE.get();
				SoundReload.RESOURCE.set(true);
				try {original.call(system);}
				finally {SoundReload.RESOURCE.set(previous);}
			}
		}
		@Mixin(SoundEngine.class) public interface Engine {
			@Accessor("devicePointer") long reloading$device();
		}
		@Mixin(SoundSystem.class) abstract static class System {
			@Shadow @Final private GameOptions settings;
			@Shadow @Final private SoundEngine soundEngine;
			@Shadow private boolean started;
			@Unique private boolean initialized;
			@Unique private String device;
			@Unique private boolean directional;
			@Unique private boolean keepContext;
			@Unique private final SoundReload.Retry retry = new SoundReload.Retry();
			@Unique private boolean automatic;
			@Unique private CompletableFuture<Void> early;
			@Unique private String earlyDevice;
			@Unique private boolean earlyDirectional;
			@Inject(method = "<init>", at = @At("TAIL")) private void initEarly(CallbackInfo ci) {
				String device = settings.getSoundDevice().getValue();
				String specifier = device.isEmpty() ? null : device;
				boolean directional = settings.getDirectionalAudio().getValue();
				earlyDevice = specifier;
				earlyDirectional = directional;
				SoundEngine engine = soundEngine;
				early = CompletableFuture.runAsync(() -> engine.init(specifier, directional), task -> {
					Thread.ofPlatform().name("reLOADING-sound-init").daemon().start(task);
				});
			}
			@WrapMethod(method = "reloadSounds") private void reuseContext(Operation<Void> original) {
				String device = settings.getSoundDevice().getValue();
				if (device.isEmpty()) device = null;
				boolean directional = settings.getDirectionalAudio().getValue();
				if (!SoundReload.RESOURCE.get() && started && initialized && SoundReload.reopen(((Engine) soundEngine).reloading$device(), device, directional)) {
					if (!soundEngine.isDeviceUnavailable()) {
						ReLOADING.LOG.info("[reLOADING] OpenAL moved to device {}", soundEngine.getCurrentDeviceName());
						if (device == null) soundEngine.updateDeviceSpecifier();
						this.device = device;
						this.directional = directional;
						return;
					}
					ReLOADING.LOG.info("[reLOADING] OpenAL moved to a device that is not connected, restarting sound instead");
				}
				boolean previous = keepContext;
				keepContext = SoundReload.RESOURCE.get() && started && initialized && Objects.equals(device, this.device) && directional == this.directional && !soundEngine.isDeviceUnavailable();
				try {original.call();}
				finally {
					keepContext = previous;
					if (started) retry.started();
					else {
						if (!retry.waiting() && Settings.INSTANCE.silenceAudioRetries) ReLOADING.LOG.info("[reLOADING] Sound is off until an audio device can be opened; it is retried when the audio devices or the default device change and every 10 seconds while a device is connected, and failed automatic retries are not logged (silenceAudioRetries in reLOADING.txt)");
						retry.failed(soundEngine);
					}
				}
			}
			@Unique private boolean logsRetry() {return !(retry.waiting() && Settings.INSTANCE.silenceAudioRetries);}
			@WrapMethod(method = "shouldReloadSounds") private boolean paceRetries(Operation<Boolean> original) {
				if (!started && retry.waiting()) return retry.due(soundEngine);
				return original.call();
			}
			@WrapOperation(method = "tick(Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundSystem;reloadSounds()V")) private void automaticRetry(SoundSystem system, Operation<Void> original) {
				automatic = true;
				try {original.call(system);}
				finally {automatic = false;}
			}
			@WrapWithCondition(method = "reloadSounds", at = @At(value = "INVOKE", remap = false, target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;)V")) private boolean logMissing(Logger logger, String message, Object sound) {return !automatic || logsRetry();}
			@WrapWithCondition(method = "start", at = @At(value = "INVOKE", remap = false, target = "Lorg/slf4j/Logger;error(Lorg/slf4j/Marker;Ljava/lang/String;Ljava/lang/Throwable;)V")) private boolean logFailed(Logger logger, Marker marker, String message, Throwable failure) {return !automatic || logsRetry();}
			@WrapOperation(method = "stop", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundEngine;close()V")) private void retainDevice(SoundEngine engine, Operation<Void> original) {
				if (!keepContext) original.call(engine);
			}
			@WrapOperation(method = "start", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundEngine;init(Ljava/lang/String;Z)V")) private void retainContext(SoundEngine engine, String device, boolean directional, Operation<Void> original) {
				if (!keepContext) {
					CompletableFuture<Void> early = this.early;
					this.early = null;
					if (early != null && Objects.equals(device, earlyDevice) && directional == earlyDirectional) {
						try {early.join();}
						catch (CompletionException failure) {
							throw failure.getCause() instanceof RuntimeException problem ? problem : failure;
						}
					} else {
						if (early != null) {
							try {early.join(); engine.close();}
							catch (RuntimeException ignored) {}
						}
						original.call(engine, device, directional);
					}
					this.device = device;
					this.directional = directional;
					initialized = true;
				}
			}
		}
	}
	@Mixin(SplashOverlay.class) abstract static class SplashMixin implements ReloadDisplay.Control {
		@Shadow @Final private MinecraftClient client;
		@Shadow @Final private ResourceReload reload;
		@Shadow @Final private Consumer<Optional<Throwable>> exceptionHandler;
		@Unique private boolean handled;
		@Unique private float progress;
		@Inject(method = "<init>", at = @At("RETURN")) private void attach(CallbackInfo ci) {
			if (!client.isFinishedLoading()) EarlyStartup.capture(() -> exceptionHandler.accept(Optional.empty()));
		}
		@WrapMethod(method = "render") private void bar(DrawContext context, int mouseX, int mouseY, float delta, Operation<Void> original) {
			if (reloading$finishIfComplete()) return;
			int width = context.getScaledWindowWidth();
			progress = Math.max(progress, Math.min(0.99F, reload.getProgress()));
			context.fill(0, 0, width, 2, 0xb0000000);
			context.fill(0, 0, Math.round(width * progress), 2, 0xffff0000);
		}
		@Override public boolean reloading$finishIfComplete() {
			if (handled) return true;
			if (reload.isComplete()) {
				handled = true;
				Optional<Throwable> error;
				try {reload.throwException(); error = Optional.empty();}
				catch (Throwable failure) {error = Optional.of(failure);}
				SplashOverlay previous = ReloadDisplay.completing;
				ReloadDisplay.completing = (SplashOverlay)(Object)this;
				try {
					ReloadDisplay.finish((SplashOverlay)(Object)this, client);
					exceptionHandler.accept(error);
				} finally {ReloadDisplay.completing = previous;}
				return true;
			}
			return false;
		}
		@Inject(method = "pausesGame", at = @At("HEAD"), cancellable = true) private void unpause(CallbackInfoReturnable<Boolean> cir) {cir.setReturnValue(false);}
	}
	@Mixin(MipmapHelper.class) abstract static class MipmapMixin {}
	@Mixin(SpriteLoader.class) abstract static class SpriteLoaderMixin {
		@WrapOperation(method = "method_45840", at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V", remap = false)) private static void parallelMipmaps(Collection<Sprite> sprites, Consumer<Sprite> action, Operation<Void> original) {
			if (CpuWork.POOL.getParallelism() > 1 && sprites.size() >= 8) CpuWork.forEach(sprites, action);
			else original.call(sprites, action);
		}
		@Shadow @Final private Identifier id;
		@WrapMethod(method = "load(Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/Identifier;ILjava/util/concurrent/Executor;Ljava/util/Collection;)Ljava/util/concurrent/CompletableFuture;") private CompletableFuture<SpriteLoader.StitchResult> selective(ResourceManager manager, Identifier definition, int mip, Executor worker, Collection<ResourceMetadataReader<?>> readers, Operation<CompletableFuture<SpriteLoader.StitchResult>> original) {
			if (MinimalMenuUi.loading && RenderSystem.isOnRenderThread())
				return original.call(manager, definition, mip, worker, readers);
			ReloadWork active = ReloadWork.current;
			Executor render = active != null && !active.startup && !active.isFinished() ? active : null;
			Executor preparation = CpuWork.POOL;
			SpriteAtlasTexture atlas = AtlasReuse.SHARED.contains(id) ? null : AtlasReuse.ATLASES.get(id);
			List<ResourceMetadataReader<?>> metadata = List.copyOf(readers);
			AtlasReuse.Baseline old = atlas == null ? null : ((AtlasReuse.State)atlas).reloading$baseline();
			return CompletableFuture.supplyAsync(() -> {
				if (old != null && old.definition().equals(definition) && old.mipLevel() == mip && old.readers().equals(metadata)) {
					try {
						if (new TrackedResources(manager).matches(old.probes()) && ((AtlasReuse.State)atlas).reloading$baseline() == old) {
							SpriteLoader.StitchResult data = old.sprites();
							SpriteLoader.StitchResult reused = new SpriteLoader.StitchResult(data.width(), data.height(), data.mipLevel(), data.missing(), data.regions(), CompletableFuture.completedFuture(null));
							AtlasReuse.REUSED.put(reused, atlas);
							return CompletableFuture.completedFuture(reused);
						}
					} catch (RuntimeException failure) {}
				}
				TrackedResources tracked = new TrackedResources(manager);
				return original.call(tracked, definition, mip, preparation, readers).thenApply(cpu -> {
					SpriteLoader.StitchResult result = GpuAtlas.stage(cpu, render);
					List<TrackedResources.Probe> probes = tracked.probes();
					if (tracked.trackable) AtlasReuse.PENDING.put(result, new AtlasReuse.Baseline(definition, mip, metadata, probes, result));
					return result;
				});
			}, preparation).thenCompose(future -> future);
		}
	}
	@Mixin(MinecraftClient.class) abstract static class StartupCompletionMixin {
		@WrapOperation(method = "method_29338", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;checkGameData()V")) private void deferValidation(MinecraftClient client, Operation<Void> original) {
			if (!EarlyStartup.opening) original.call(client);
		}
		@WrapOperation(method = "method_29338", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/ResourceReloadLogger;finish()V")) private void deferFullCompletion(ResourceReloadLogger logger, Operation<Void> original) {
			if (!EarlyStartup.opening) original.call(logger);
		}
	}
	@Mixin(GLX.class) abstract static class StartupDiagnosticsMixin {
		@Inject(method = "_init", at = @At("HEAD"), cancellable = true, remap = false) private static void backgroundCpuInfo(int debugVerbosity, boolean debugSync, CallbackInfo ci) {
			StartupDiagnostics.start();
			GlDebug.enableDebug(debugVerbosity, debugSync);
			ci.cancel();
		}
		@Inject(method = "_getCpuInfo", at = @At("HEAD"), cancellable = true, remap = false) private static void cpuInfo(CallbackInfoReturnable<String> cir) {
			String text = StartupDiagnostics.description();
			if (text != null) cir.setReturnValue(text);
		}
	}
	@Mixin(SimpleResourceReload.class) abstract static class StartupPhasesMixin {
		@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0) private static List<ResourceReloader> constructed(List<ResourceReloader> listeners) {return StartupPhases.sortPending(listeners);}
	}
	@Mixin(AbstractBlock.AbstractBlockState.class) abstract static class StartupShapesMixin {
		@WrapOperation(method = "initShapeCache", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;hasDynamicBounds()Z")) private boolean cacheAfterStartup(Block block, Operation<Boolean> original) {
			return original.call(block) || StartupShapes.defer((BlockState)(Object)this);
		}
		@WrapMethod(method = "initShapeCache") private void oneAtATime(Operation<Void> original) {synchronized (BlockShapes.LOCK) {original.call();}}
	}
	final static class StrongholdMixin {
		@Mixin(StructurePlacementCalculator.class) abstract static class Calculator {
			@Shadow @Final private BiomeSource biomeSource;
			@Shadow @Final private long concentricRingSeed;
			@WrapMethod(method = "calculateConcentricsRingPlacementPos") private CompletableFuture<List<ChunkPos>> precomputed(RegistryEntry<StructureSet> structureSet, ConcentricRingsStructurePlacement placement, Operation<CompletableFuture<List<ChunkPos>>> original) {
				return StrongholdPrecompute.positions((StructurePlacementCalculator)(Object)this, concentricRingSeed, biomeSource, structureSet, () -> original.call(structureSet, placement));
			}
			@WrapOperation(method = "calculateConcentricsRingPlacementPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Util;getMainWorkerExecutor()Ljava/util/concurrent/ExecutorService;")) private ExecutorService searchThreads(Operation<ExecutorService> original) {
				return StrongholdPrecompute.searchExecutor(original.call());
			}
		}
		@Mixin(ChunkGenerator.class) abstract static class Generator {
			@Inject(method = "createStructurePlacementCalculator", at = @At("RETURN")) private void remember(CallbackInfoReturnable<StructurePlacementCalculator> cir) {
				StrongholdPrecompute.created(cir.getReturnValue(), (ChunkGenerator)(Object)this);
			}
		}
		@Mixin(MinecraftServer.class) abstract static class Server {
			@WrapOperation(method = "setupSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/source/util/MultiNoiseUtil$MultiNoiseSampler;findBestSpawnPosition()Lnet/minecraft/util/math/BlockPos;")) private static BlockPos searchedSpawn(MultiNoiseUtil.MultiNoiseSampler sampler, Operation<BlockPos> original, @Local(argsOnly = true) ServerWorld world) {
				BlockPos searched = SpawnSearch.take(world);
				return searched != null ? searched : original.call(sampler);
			}
		}
	}
	final static class TerrainSkipMixin {
		@Mixin(WorldLoadingState.class) abstract static class State implements TerrainSkip.StateAccess {
			@Unique private volatile boolean chunksComing;
			@Inject(method = "handleChunksComingPacket", at = @At("TAIL")) private void coming(CallbackInfo ci) {chunksComing = true;}
			@Override public boolean reloading$chunksComing() {return chunksComing;}
		}
		@Mixin(ClientPlayNetworkHandler.class) public interface Handler extends TerrainSkip.HandlerAccess {
			@Override @Accessor("worldLoadingState") @Nullable WorldLoadingState reloading$worldLoadingState();
		}
		@Mixin(DownloadingTerrainScreen.class) abstract static class Screen {
			@Shadow public abstract void close();
			@Inject(method = "tick", at = @At("HEAD"), cancellable = true) private void skipWait(CallbackInfo ci) {
				if (!TerrainSkip.canClose()) return;
				close();
				ci.cancel();
			}
		}
		@Mixin(ClientPlayNetworkHandler.class) abstract static class Respawn {
			@WrapMethod(method = "onPlayerRespawn") private void hideDimensionScreen(PlayerRespawnS2CPacket packet, Operation<Void> original) {
				if (!MinecraftClient.getInstance().isOnThread()) {original.call(packet); return;}
				TerrainSkip.hidden = TerrainSkip.canHide();
				try {original.call(packet);}
				finally {TerrainSkip.hidden = false;}
			}
			@WrapWithCondition(method = "startWorldLoading", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V")) private boolean noDimensionScreen(MinecraftClient client, net.minecraft.client.gui.screen.Screen screen) {return !TerrainSkip.hidden;}
		}
	}
	@Mixin(PortalManager.class) abstract static class PortalPreloadMixin {
		@Shadow private Portal portal;
		@Shadow private BlockPos pos;
		@Shadow private int ticksInPortal;
		@Unique private boolean preloaded;
		@Inject(method = "tick", at = @At("RETURN")) private void preloadDestination(ServerWorld world, Entity entity, boolean canUsePortals, CallbackInfoReturnable<Boolean> cir) {
			if (preloaded || ticksInPortal <= 0 || !(entity instanceof ServerPlayerEntity) || !(portal instanceof NetherPortalBlock)) return;
			int delay = portal.getPortalDelay(world, entity);
			if (ticksInPortal < delay - PortalPreload.LEAD_TICKS) return;
			preloaded = true;
			PortalPreload.start(world, entity, pos, delay);
		}
	}
	@Mixin(targets = "net.minecraft.client.texture.ResourceTexture$TextureData") abstract static class TextureDataMixin {
		@WrapOperation(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImage;read(Ljava/io/InputStream;)Lnet/minecraft/client/texture/NativeImage;")) private static NativeImage decoded(InputStream stream, Operation<NativeImage> original, @Local(argsOnly = true) ResourceManager manager, @Local(argsOnly = true) Identifier id) {
			PreparedImage prepared = PreparedImage.CURRENT.get();
			NativeImage image = prepared == null ? null : prepared.take(id);
			NativeImage warmed = MenuWarmup.take(manager, id);
			if (image == null) image = warmed;
			else if (warmed != null) warmed.close();
			return image != null ? image : original.call(stream);
		}
	}
	@Mixin(TextureManager.class) abstract static class TextureManagerMixin implements MinimalMenuUi.Textures {
		@Shadow @Final private Map<Identifier, AbstractTexture> textures;
		@Shadow @Final private ResourceManager resourceContainer;
		@Unique private final Map<Identifier, ResourceManager> fresh = new HashMap<>();
		@Unique private ResourceManager loading;
		@Unique private boolean fresh(Identifier id, ResourceManager manager) {return manager != null && fresh.get(id) == manager;}
		@Unique private void menuLoad(ResourceManager resources, Identifier id) {
			ResourceManager source = resources == resourceContainer ? loading : resources;
			AbstractTexture texture = textures.get(id);
			if (texture != null && !(texture instanceof ResourceTexture)) return;
			ResourceTexture target = texture == null ? new ResourceTexture(id) : (ResourceTexture)texture;
			try {target.load(resources);}
			catch (IOException failure) {
				if (texture == null) {target.clearGlId(); target.close();}
				throw new UncheckedIOException(failure);
			}
			textures.put(id, target);
			fresh.put(id, source);
		}
		@Override public void reloading$menuTexture(ResourceManager resources, Identifier id) {
			if (textures.get(id) == null) {
				ResourceTexture texture = new ResourceTexture(id);
				((TextureManager)(Object)this).registerTexture(id, texture);
				if (textures.get(id) == texture) fresh.put(id, loading);
			} else if (!fresh(id, resources == resourceContainer ? loading : resources)) menuLoad(resources, id);
		}
		@WrapMethod(method = "method_18166") private void registerOnce(Identifier id, AsyncTexture texture, Operation<Void> original) {
			if (textures.get(id) == texture && fresh(id, loading)) return;
			original.call(id, texture);
			if (textures.get(id) == texture) fresh.put(id, loading);
		}
		@Unique private CompletableFuture<Void> install(TextureManager self, AbstractTexture texture, Identifier id, Executor apply, CompletableFuture<PreparedImage> image) {
			return image.thenCompose(prepared -> CompletableFuture.runAsync(() -> {
				if (textures.get(id) == texture) prepared.install(() -> self.registerTexture(id, texture));
			}, apply).whenComplete((value, failure) -> prepared.close()));
		}
		@WrapMethod(method = "reload") private CompletableFuture<Void> textureSteps(ResourceReloader.Synchronizer sync, ResourceManager manager, Profiler prepareProfiler, Profiler applyProfiler, Executor prepare, Executor apply, Operation<CompletableFuture<Void>> original) {
			TextureManager self = (TextureManager)(Object)this;
			loading = manager;
			Map<Identifier, CompletableFuture<PreparedImage>> images = new HashMap<>();
			MinecraftClient client = MinecraftClient.getInstance();
			if (RenderSystem.isOnRenderThread() && client.isFinishedLoading() && client.world == null) textures.forEach((id, texture) -> {
				if (texture.getClass() == ResourceTexture.class || texture.getClass() == AsyncTexture.class) images.put(id, PreparedImage.start(manager, id, prepare));
			});
			return TitleScreen.loadTexturesAsync(self, prepare).thenCompose(sync::whenPrepared).thenApplyAsync(unused -> {
				MissingSprite.getMissingSpriteTexture();
				BuyRealmsScreen.refreshImages(resourceContainer);
				List<Map.Entry<Identifier, AbstractTexture>> entries = new ArrayList<>(textures.size());
				textures.forEach((id, texture) -> {
					if (fresh(id, manager)) return;
					entries.add(Map.entry(id, texture));
					if (texture.getClass() == ResourceTexture.class) images.computeIfAbsent(id, missing -> PreparedImage.start(manager, missing, prepare));
				});
				fresh.clear();
				loading = null;
				return entries;
			}, apply).thenComposeAsync(entries -> {
				List<CompletableFuture<Void>> installs = new ArrayList<>(entries.size());
				for (Map.Entry<Identifier, AbstractTexture> entry : entries) {
					CompletableFuture<Void> install;
					try {install = entry(self, entry.getKey(), entry.getValue(), manager, apply, images.get(entry.getKey()));}
					catch (RuntimeException failure) {install = CompletableFuture.failedFuture(failure);}
					installs.add(install);
				}
				return CompletableFuture.allOf(installs.toArray(CompletableFuture[]::new));
			}, apply);
		}
		@Unique private CompletableFuture<Void> entry(TextureManager self, Identifier id, AbstractTexture texture, ResourceManager manager, Executor apply, @Nullable CompletableFuture<PreparedImage> image) {
			if (textures.get(id) != texture) return CompletableFuture.completedFuture(null);
			if (texture == MissingSprite.getMissingSpriteTexture() && !id.equals(MissingSprite.getMissingSpriteId())) {
				textures.remove(id, texture);
				return CompletableFuture.completedFuture(null);
			}
			if (image != null && (texture.getClass() == ResourceTexture.class || texture instanceof TextureCompletion loading && loading.reloading$textureIdle())) return install(self, texture, id, apply, image);
			if (texture instanceof TextureCompletion && MinecraftClient.getInstance().world != null) {
				DeferredTextures.add(self, id, texture);
				return CompletableFuture.completedFuture(null);
			}
			return CompletableFuture.runAsync(() -> texture.registerTexture(self, manager, id, apply), apply).thenCompose(value -> texture instanceof TextureCompletion tracked ? tracked.reloading$textureCompletion() : CompletableFuture.completedFuture(null));
		}
	}
	@Mixin({MultipartUnbakedModel.class, WeightedUnbakedModel.class}) abstract static class UnbakedModelsMixin {
		@Unique private Collection<?> dependencies;
		@Unique private boolean parentsSet;
		@WrapMethod(method = "getModelDependencies") @SuppressWarnings({"rawtypes", "unchecked"}) private Collection dependencies(Operation<Collection> original) {
			Collection<?> known = dependencies;
			if (known == null) dependencies = known = Collections.unmodifiableSet(new LinkedHashSet<>(original.call()));
			return known;
		}
		@WrapMethod(method = "setParents") @SuppressWarnings("rawtypes") private void parentsOnce(Function resolver, Operation<Void> original) {
			if (parentsSet) return;
			original.call(resolver);
			parentsSet = true;
		}
	}
	@Mixin(UnihexFont.class) abstract static class UnihexMixin {
		@WrapMethod(method = "readLines") private static void readHex(InputStream input, UnihexFont.BitmapGlyphConsumer consumer, Operation<Void> original) throws IOException {
			UnihexReader.read(input, consumer);
		}
	}
	@Mixin(Window.class) abstract static class WindowBackdropMixin {
		@Shadow @Final private long handle;
		@Shadow private boolean fullscreen;
		@Shadow private int width;
		@Shadow private int height;
		@Shadow private int x;
		@Shadow private int y;
		@Unique private boolean centered;
		@Inject(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/client/util/Window;handle:J", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)) private void centerWindow(CallbackInfo ci) {
			if (fullscreen || !MinimalMenuUi.bootstrapAllowed || GLFW.glfwGetPlatform() == GLFW.GLFW_PLATFORM_WAYLAND) return;
			long monitor = GLFW.glfwGetPrimaryMonitor();
			GLFWVidMode mode = monitor == 0 ? null : GLFW.glfwGetVideoMode(monitor);
			if (mode == null) return;
			int[] mx = new int[1], my = new int[1], w = new int[1], h = new int[1];
			int[] left = new int[1], top = new int[1], right = new int[1], bottom = new int[1];
			GLFW.glfwGetMonitorPos(monitor, mx, my);
			GLFW.glfwGetWindowSize(handle, w, h);
			GLFW.glfwGetWindowFrameSize(handle, left, top, right, bottom);
			int outerW = w[0] + left[0] + right[0], outerH = h[0] + top[0] + bottom[0];
			centered = true;
			GLFW.glfwSetWindowPos(handle, mx[0] + (mode.width() - outerW) / 2 + left[0], my[0] + (mode.height() - outerH) / 2 + top[0]);
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL;createCapabilities()Lorg/lwjgl/opengl/GLCapabilities;", remap = false)) private GLCapabilities paintBeforeFullDiscovery(Operation<GLCapabilities> original) {
			if (MinimalMenuUi.bootstrapAllowed) {
				StartupBackdrop.awaitPrepared();
				WindowBackdrop.showBeforeGl(handle);
			}
			return original.call();
		}
		@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL;createCapabilities()Lorg/lwjgl/opengl/GLCapabilities;", shift = At.Shift.AFTER, remap = false)) private void firstPanoramaPaint(CallbackInfo ci) {
			WindowBackdrop.show(handle);
		}
		@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/Window;updateWindowRegion()V")) private void keepCenteredWindow(Window window, Operation<Void> original) {
			if (centered && !fullscreen && GLFW.glfwGetWindowMonitor(handle) == 0) {
				int[] ax = new int[1], ay = new int[1], aw = new int[1], ah = new int[1];
				GLFW.glfwGetWindowPos(handle, ax, ay);
				GLFW.glfwGetWindowSize(handle, aw, ah);
				if (aw[0] == width && ah[0] == height) {
					x = ax[0];
					y = ay[0];
					return;
				}
			}
			original.call(window);
			if (WindowBackdrop.presented) WindowBackdrop.repaint(handle);
		}
	}
	@Mixin(WorldListWidget.WorldEntry.class) abstract static class WaitingWorldMixin {
		@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelSummary;getDisplayName()Ljava/lang/String;")) private String waitingName(LevelSummary level, Operation<String> original) {return level.getName().equals(EarlyStartup.pendingWorld) ? "Waiting for resources..." : original.call(level);}
	}
	@Mixin(CreateWorldScreen.class) abstract static class NewWorldEntryMixin {
		@WrapMethod(method = "createLevel") private void createWhenReady(Operation<Void> original) {
			if (!EarlyStartup.deferEntry(() -> original.call())) original.call();
		}
	}
	@Mixin(IntegratedServerLoader.class) abstract static class WorldEntryMixin {
		@WrapMethod(method = "start(Ljava/lang/String;Ljava/lang/Runnable;)V") private void waitForRenderer(String name, Runnable cancelled, Operation<Void> original) {
			CreateWorldWarmup.settle();
			if (EarlyStartup.deferEntry(() -> original.call(name, cancelled))) EarlyStartup.pendingWorld = name;
			else original.call(name, cancelled);
		}
		@WrapMethod(method = "createAndStart") private void createWhenReady(String name, LevelInfo info, GeneratorOptions generator, Function<DynamicRegistryManager, DimensionOptionsRegistryHolder> dimensions, Screen parent, Operation<Void> original) {
			CreateWorldWarmup.settleForCreation();
			if (!EarlyStartup.deferEntry(() -> original.call(name, info, generator, dimensions, parent))) original.call(name, info, generator, dimensions, parent);
		}
		@WrapOperation(method = "load(Lnet/minecraft/server/SaveLoading$DataPacks;Lnet/minecraft/server/SaveLoading$LoadContextSupplier;Lnet/minecraft/server/SaveLoading$SaveApplierFactory;)Ljava/lang/Object;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/SaveLoading;load(Lnet/minecraft/server/SaveLoading$ServerConfig;Lnet/minecraft/server/SaveLoading$LoadContextSupplier;Lnet/minecraft/server/SaveLoading$SaveApplierFactory;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;")) private CompletableFuture<?> loadRegistriesOffThread(SaveLoading.ServerConfig config, SaveLoading.LoadContextSupplier<?> context, SaveLoading.SaveApplierFactory<?, ?> applier, Executor prepare, Executor apply, Operation<CompletableFuture<?>> original) {
			return WorldLoading.offRenderThread(() -> original.call(config, context, applier, prepare, apply));
		}
		@WrapOperation(method = "load(Lnet/minecraft/server/SaveLoading$DataPacks;Lnet/minecraft/server/SaveLoading$LoadContextSupplier;Lnet/minecraft/server/SaveLoading$SaveApplierFactory;)Ljava/lang/Object;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;runTasks(Ljava/util/function/BooleanSupplier;)V")) private void drawWhileLoading(MinecraftClient client, BooleanSupplier done, Operation<Void> original) {
			WorldLoading.waitDrawing(client, done, () -> original.call(client, done));
		}
	}
	final static class WorldFlowMixin {
		@Mixin(MinecraftClient.class) abstract static class Client {
			@Shadow @Nullable private IntegratedServer server;
			@Shadow @Nullable public Screen currentScreen;
			@Redirect(method = "startIntegratedServer", at = @At(value = "INVOKE", target = "Ljava/lang/Thread;sleep(J)V", remap = false)) private void wakeWhenLoaded(long millis) throws InterruptedException {
				long deadline = System.nanoTime() + millis * 1_000_000L;
				IntegratedServer loading = server;
				while (loading != null && !loading.isLoading() && System.nanoTime() < deadline) {
					LockSupport.parkNanos(500_000L);
					if (Thread.interrupted()) throw new InterruptedException();
				}
			}
			@WrapMethod(method = "joinWorld") private void terrainOfOldWorld(ClientWorld world, DownloadingTerrainScreen.WorldEntryReason reason, Operation<Void> original) {
				TerrainSkip.joining = true;
				try {original.call(world, reason);}
				finally {TerrainSkip.joining = false;}
			}
			@Inject(method = "render", at = @At("HEAD")) private void checkTerrainEveryFrame(CallbackInfo ci) {
				if (currentScreen instanceof DownloadingTerrainScreen terrain) terrain.tick();
			}
		}
	}
	final static class LastViewMixin {
		@Mixin(MinecraftClient.class) abstract static class Client {
			@Inject(method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V", at = @At("HEAD")) private void capture(CallbackInfo ci) {
				LastView.capture((MinecraftClient)(Object)this);
			}
			@Inject(method = "setScreen", at = @At("HEAD")) private void screen(@Nullable Screen screen, CallbackInfo ci) {LastView.onScreen(screen);}
			@Inject(method = "stop", at = @At("HEAD")) private void stopping(CallbackInfo ci) {LastView.onStop();}
		}
		@Mixin(ChatHud.class) abstract static class Chat {
			@Inject(method = "render", at = @At("HEAD"), cancellable = true) private void hideInPicture(CallbackInfo ci) {
				if (LastView.hidesChat()) ci.cancel();
			}
		}
		@Mixin({Screen.class, MessageScreen.class, DownloadingTerrainScreen.class}) abstract static class Background {
			@Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true) private void lastView(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
				if (LastView.renderBackground((Screen)(Object)this, context)) ci.cancel();
			}
		}
		@Mixin(IntegratedServerLoader.class) abstract static class Singleplayer {
			@Inject(method = "start(Ljava/lang/String;Ljava/lang/Runnable;)V", at = @At("HEAD")) private void begin(String name, Runnable onCancel, CallbackInfo ci) {
				LastView.begin(LastView.singleplayerKey(name));
			}
		}
		@Mixin(ConnectScreen.class) abstract static class Multiplayer {
			@Inject(method = "connect(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;ZLnet/minecraft/client/network/CookieStorage;)V", at = @At("HEAD")) private static void begin(Screen parent, MinecraftClient client, ServerAddress address, @Nullable ServerInfo info, boolean quickPlay, @Nullable CookieStorage cookies, CallbackInfo ci) {
				LastView.begin(LastView.serverKey(address, info));
			}
		}
	}
	@Mixin(MinecraftServer.class) abstract static class WorldShapesMixin {
		@Inject(method = "loadWorld", at = @At("HEAD")) private void shapesBeforeWorlds(CallbackInfo ci) {BlockShapes.await();}
	}
	final static class WorldStartMixin {
		@Mixin(MinecraftServer.class) abstract static class Start {
			@WrapOperation(method = "prepareStartRegion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/GameRules;getInt(Lnet/minecraft/world/GameRules$Key;)I")) private int noSpawnWait(GameRules rules, GameRules.Key<GameRules.IntRule> key, Operation<Integer> original) {
				return key != GameRules.SPAWN_CHUNK_RADIUS || Settings.INSTANCE.waitForSpawnChunks ? original.call(rules, key) : 0;
			}
			@WrapOperation(method = "prepareStartRegion", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Util;getMeasuringTimeNano()J")) private long noFixedPauses(Operation<Long> original) {
				long now = original.call();
				return Settings.INSTANCE.waitForSpawnChunks ? now : now - 10_000_000L;
			}
		}
	}
	final static class WorldWarmupMixin {
		@Mixin(ServerNetworkIo.class) public interface Network {
			@Accessor("DEFAULT_CHANNEL") static Supplier<?> reloading$defaultChannel() {throw new AssertionError();}
		}
		@Mixin(MinecraftServer.class) abstract static class Keys {
			@WrapOperation(method = "generateKeyPair", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/encryption/NetworkEncryptionUtils;generateServerKeyPair()Ljava/security/KeyPair;")) private KeyPair preparedKeys(Operation<KeyPair> original) {
				KeyPair prepared = WorldWarmup.takeKeys();
				return prepared != null ? prepared : original.call();
			}
		}
		@Mixin(DataPackContents.class) abstract static class Shapes {
			@WrapOperation(method = "refresh", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Blocks;refreshShapeCache()V")) private void reuseShapes(Operation<Void> original) {BlockShapes.refresh(original::call);}
			@Inject(method = "refresh", at = @At("HEAD")) private void countRefresh(CallbackInfo ci) {CreateWorldWarmup.refreshed();}
		}
		@Mixin(ClientTagLoader.class) abstract static class ServerShapes {
			@WrapOperation(method = "onStaticTagsLoaded", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Blocks;refreshShapeCache()V")) private static void forgetShapes(Operation<Void> original) {BlockShapes.refreshForServer(original::call);}
		}
	}
	@Mixin(NoiseChunkGenerator.class) public interface WorldgenAccess extends WorldgenWarmup.Generator {
		@Override @Accessor("fluidLevelSampler") Supplier<AquiferSampler.FluidLevelSampler> reloading$fluidLevels();
		@Override @Invoker("populateBiomes") void reloading$populateBiomes(Blender blender, NoiseConfig config, StructureAccessor structures, Chunk chunk);
		@Override @Invoker("populateNoise") Chunk reloading$populateNoise(Blender blender, StructureAccessor structures, NoiseConfig config, Chunk chunk, int minimumCellY, int cellHeight);
	}
	final static class WorldgenLoopsMixin {
		@Mixin(targets = "net.minecraft.world.gen.surfacebuilder.MaterialRules$SequenceBlockStateRule") abstract static class Rules {}
		@Mixin(targets = "net.minecraft.world.gen.ChainedBlockSource") abstract static class Sources {}
		@Mixin(targets = "net.minecraft.util.collection.Weighting") abstract static class Weights {}
	}
	@Mixin(targets = "net.minecraft.world.chunk.PalettedContainer") abstract static class SaveBuffersMixin {}
	@Mixin(targets = "net.minecraft.resource.ZipResourcePack$ZipFileWrapper") abstract static class ZipCloseMixin {
		@Shadow private ZipFile zip;
		@Inject(method = "close", at = @At("HEAD")) private void release(CallbackInfo ci) {if (zip != null) {ZipIndex.release(zip); ZipCopies.closed(zip);}}
	}
	@Mixin(ZipResourcePack.class) abstract static class ZipPackMixin implements PackSources.ZipOrigin {
		@Unique private volatile String archivePath;
		@Unique private Object archiveKey;
		@Unique private long archiveGeneration = -1;
		@Override public synchronized Object reloading$sourceKey() {
			if (archivePath == null) return null;
			if (archiveGeneration != PackSources.generation) {
				archiveKey = PackSources.archive(archivePath, appendOverlayPrefix(""));
				archiveGeneration = PackSources.generation;
			}
			return archiveKey;
		}
		@Shadow protected abstract String appendOverlayPrefix(String path);
		@WrapOperation(method = {"openFile", "findResources"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/InputSupplier;create(Ljava/util/zip/ZipFile;Ljava/util/zip/ZipEntry;)Lnet/minecraft/resource/InputSupplier;")) private InputSupplier<InputStream> metadata(ZipFile zip, ZipEntry entry, Operation<InputSupplier<InputStream>> original) {
			if (archivePath == null) archivePath = zip.getName();
			ReloadWork work = ReloadWork.current;
			return work != null && !work.isFinished() ? () -> work.isFinished() ? zip.getInputStream(entry) : ReloadMetadata.open(zip, entry) : original.call(zip, entry);
		}
		@WrapMethod(method = "toPath") private static String path(ResourceType type, Identifier id, Operation<String> original) {
			return type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath();
		}
		@WrapOperation(method = "findResources", at = @At(value = "INVOKE", target = "Ljava/util/zip/ZipFile;entries()Ljava/util/Enumeration;")) private Enumeration<? extends ZipEntry> files(ZipFile zip, Operation<Enumeration<? extends ZipEntry>> original, @Local(argsOnly = true) ResourceType type, @Local(argsOnly = true, ordinal = 0) String namespace, @Local(argsOnly = true, ordinal = 1) String path) {
			String prefix = appendOverlayPrefix(type.getDirectory() + "/" + namespace + "/") + path + "/";
			return ZipIndex.of(zip).under(prefix);
		}
		@WrapOperation(method = "getNamespaces", at = @At(value = "INVOKE", target = "Ljava/util/zip/ZipFile;entries()Ljava/util/Enumeration;")) private Enumeration<? extends ZipEntry> namespaces(ZipFile zip, Operation<Enumeration<? extends ZipEntry>> original, @Local(argsOnly = true) ResourceType type) {
			String root = appendOverlayPrefix(type.getDirectory() + "/");
			return ZipIndex.of(zip).namespaces(root);
		}
	}
	@Mixin(InputSupplier.class) interface ZipReadsMixin {}
}