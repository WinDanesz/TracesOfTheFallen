package com.windanesz.tracesofthefallen.debug;

import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.server.timings.ForgeTimings;
import net.minecraftforge.server.timings.TimeTracker;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/** Headless tick profiler for the profileServer Gradle task. Does nothing unless -Dtotf.profile=true. */
public final class ProfileHarness {

	public static final String PROPERTY = "totf.profile";

	private static final int COPIES = Integer.getInteger("totf.profile.copies", 16);
	private static final int MOBS = Integer.getInteger("totf.profile.mobs", 6);
	private static final int WARMUP_TICKS = Integer.getInteger("totf.profile.warmup", 100);
	private static final int MEASURE_TICKS = Math.max(100, Integer.getInteger("totf.profile.ticks", 200));
	private static final int STARTUP_TICKS = 40;
	private static final int BASELINE_TICKS = 100;
	// Flag mod rows costing more than this many times the slowest vanilla reference
	private static final double SLOW_FACTOR = Double.parseDouble(System.getProperty("totf.profile.slowFactor", "3"));
	private static final Set<String> SKIP = new HashSet<>(Arrays.asList(System.getProperty("totf.profile.skip", "").split(",")));

	private static final String[] REFERENCE_BLOCKS = {"minecraft:furnace", "minecraft:hopper", "minecraft:beacon"};
	private static final String[] REFERENCE_MOBS = {"minecraft:zombie", "minecraft:villager", "minecraft:wolf"};

	private static final int CALL_PATH_DEPTH = 7;

	private static final int TE_Y = 180;
	private static final int PEN_Y = 180;
	private static final int PEN_SIZE = 8; // outer size including walls
	private static final int PEN_HEIGHT = 5; // interior height

	private enum Phase { STARTUP, BASELINE, WARMUP, MEASURE, DONE }

	private Phase phase = Phase.STARTUP;
	private int phaseTicks = 0;
	private long tickStart;
	private final TickStats baseline = new TickStats();
	private final TickStats measured = new TickStats();

	// Stack sampler: which mod method the server thread is in during the measured window
	private volatile boolean sampling = false;
	private Thread samplerThread;
	private int totalSamples = 0;
	private int modSamples = 0;
	private final Map<String, Integer> modFrameSamples = new java.util.HashMap<>();
	private final Map<String, Map<String, Integer>> modFrameTopFrames = new java.util.HashMap<>();

	private AxisAlignedBB teArea;
	private AxisAlignedBB penArea;
	private final Set<String> referenceIds = new HashSet<>();
	private final List<String> skipped = new ArrayList<>();
	private final Map<String, Integer> placed = new LinkedHashMap<>();

	public static boolean isEnabled() {
		return Boolean.getBoolean(PROPERTY);
	}

	public static void register() {
		TracesOfTheFallen.LOGGER.info("[profile] Headless profiler enabled: {} copies per block, {} mobs per type, {} measured ticks",
				COPIES, MOBS, MEASURE_TICKS);
		MinecraftForge.EVENT_BUS.register(new ProfileHarness());
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
		if (server == null || phase == Phase.DONE) return;
		WorldServer world = server.getWorld(0);

		if (event.phase == TickEvent.Phase.START) {
			// With no players online the world stops ticking entities and tile entities after 300 ticks
			world.resetUpdateEntityTick();
			tickStart = System.nanoTime();
			return;
		}

		long tickNanos = System.nanoTime() - tickStart;
		try {
			step(server, world, tickNanos);
		} catch (Throwable t) {
			TracesOfTheFallen.LOGGER.error("[profile] Profiling failed", t);
			StringWriter trace = new StringWriter();
			t.printStackTrace(new PrintWriter(trace));
			writeFile("report.md", "# TOTF tick profile\n\n**Profiling failed:**\n\n```\n" + trace + "```\n");
			finish(server);
		}
	}

	private void step(MinecraftServer server, WorldServer world, long tickNanos) {
		phaseTicks++;
		switch (phase) {
			case STARTUP:
				if (phaseTicks >= STARTUP_TICKS) next(Phase.BASELINE);
				break;
			case BASELINE:
				baseline.add(tickNanos);
				if (phaseTicks >= BASELINE_TICKS) {
					setUp(server, world);
					next(Phase.WARMUP);
				}
				break;
			case WARMUP:
				if (phaseTicks >= WARMUP_TICKS) {
					TimeTracker.TILE_ENTITY_UPDATE.reset();
					TimeTracker.ENTITY_UPDATE.reset();
					int seconds = MEASURE_TICKS / 20 + 120;
					TimeTracker.TILE_ENTITY_UPDATE.enable(seconds);
					TimeTracker.ENTITY_UPDATE.enable(seconds);
					startSampler(Thread.currentThread());
					next(Phase.MEASURE);
				}
				break;
			case MEASURE:
				measured.add(tickNanos);
				if (phaseTicks >= MEASURE_TICKS) {
					stopSampler();
					writeReport(world);
					finish(server);
				}
				break;
			default:
				break;
		}
	}

	private void next(Phase phase) {
		TracesOfTheFallen.LOGGER.info("[profile] {} -> {}", this.phase, phase);
		this.phase = phase;
		this.phaseTicks = 0;
	}

	private void startSampler(Thread serverThread) {
		sampling = true;
		samplerThread = new Thread(() -> {
			while (sampling) {
				sample(serverThread.getStackTrace());
				java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);
			}
		}, "TOTF profile sampler");
		samplerThread.setDaemon(true);
		samplerThread.start();
	}

	private void stopSampler() {
		sampling = false;
		if (samplerThread != null) {
			try {
				samplerThread.join(2000);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		}
	}

	// Sampler thread only
	private void sample(StackTraceElement[] stack) {
		if (stack.length == 0) return;
		totalSamples++;
		for (StackTraceElement frame : stack) {
			String cls = frame.getClassName();
			if (cls.startsWith("com.windanesz.tracesofthefallen.") && !cls.startsWith(ProfileHarness.class.getName())) {
				modSamples++;
				String modFrame = shortName(cls) + "." + frame.getMethodName() + ":" + frame.getLineNumber();
				// The time is often in vanilla code the mod frame calls, so keep the path below it (callee side)
				int index = java.util.Arrays.asList(stack).indexOf(frame);
				StringBuilder path = new StringBuilder();
				for (int i = index - 1, n = 0; i >= 0 && n < CALL_PATH_DEPTH; i--, n++) {
					if (path.length() > 0) path.append(" > ");
					path.append(shortName(stack[i].getClassName())).append('.').append(stack[i].getMethodName());
				}
				if (index - 1 - CALL_PATH_DEPTH >= 0) {
					path.append(" > … > ").append(shortName(stack[0].getClassName())).append('.').append(stack[0].getMethodName());
				}
				String topFrame = path.length() == 0 ? "(self)" : path.toString();
				modFrameSamples.merge(modFrame, 1, Integer::sum);
				modFrameTopFrames.computeIfAbsent(modFrame, k -> new java.util.HashMap<>()).merge(topFrame, 1, Integer::sum);
				return;
			}
		}
	}

	private static String shortName(String className) {
		return className.substring(className.lastIndexOf('.') + 1);
	}

	private void finish(MinecraftServer server) {
		stopSampler();
		phase = Phase.DONE;
		TimeTracker.TILE_ENTITY_UPDATE.reset();
		TimeTracker.ENTITY_UPDATE.reset();
		server.initiateShutdown();
	}

	// ------------------------------------------------------------------ setup

	private void setUp(MinecraftServer server, WorldServer world) {
		GameRules rules = world.getGameRules();
		rules.setOrCreateGameRule("doMobSpawning", "false");
		rules.setOrCreateGameRule("doDaylightCycle", "false");
		rules.setOrCreateGameRule("doWeatherCycle", "false");
		server.setDifficultyForAllWorlds(EnumDifficulty.NORMAL);

		BlockPos spawn = world.getSpawnPoint();
		placeTileEntities(world, new BlockPos(spawn.getX() - 40, TE_Y, spawn.getZ() + 16));
		spawnMobs(world, new BlockPos(spawn.getX() - 40, PEN_Y, spawn.getZ() - 64));
		TracesOfTheFallen.LOGGER.info("[profile] Placed {}", placed);
	}

	private void placeTileEntities(WorldServer world, BlockPos origin) {
		List<Block> blocks = new ArrayList<>();
		for (Block block : ForgeRegistries.BLOCKS) {
			ResourceLocation id = block.getRegistryName();
			if (id != null && TracesOfTheFallen.MODID.equals(id.getNamespace()) && !SKIP.contains(id.toString())
					&& block.hasTileEntity(block.getDefaultState())) {
				blocks.add(block);
			}
		}
		for (String ref : REFERENCE_BLOCKS) {
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ref));
			if (block != null) {
				blocks.add(block);
				referenceIds.add(ref);
			}
		}

		int columns = 40;
		int index = 0;
		for (Block block : blocks) {
			String id = String.valueOf(block.getRegistryName());
			IBlockState state = block.getDefaultState();
			int ok = 0;
			for (int copy = 0; copy < COPIES; copy++) {
				BlockPos pos = origin.add((index % columns) * 2, 0, (index / columns) * 2);
				index++;
				world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 2);
				world.setBlockState(pos, state, 2);
				TileEntity te = world.getTileEntity(pos);
				if (!(te instanceof ITickable)) {
					world.setBlockToAir(pos);
					if (copy == 0) skipped.add(id + " (tile entity does not tick)");
					break;
				}
				try {
					// One manual update, so a block that crashes when placed bare is skipped instead of crashing the run
					((ITickable) te).update();
					ok++;
				} catch (Throwable t) {
					world.removeTileEntity(pos);
					world.setBlockToAir(pos);
					skipped.add(id + " (update threw " + t + ")");
					break;
				}
			}
			if (ok > 0) placed.put(id, ok);
		}
		int rows = (index + columns - 1) / columns;
		teArea = new AxisAlignedBB(origin.add(-1, -1, -1), origin.add(columns * 2 + 1, 2, rows * 2 + 1));
	}

	private void spawnMobs(WorldServer world, BlockPos origin) {
		List<EntityEntry> entries = new ArrayList<>();
		for (EntityEntry entry : ForgeRegistries.ENTITIES) {
			ResourceLocation id = entry.getRegistryName();
			if (id != null && TracesOfTheFallen.MODID.equals(id.getNamespace()) && !SKIP.contains(id.toString())
					&& EntityLiving.class.isAssignableFrom(entry.getEntityClass())) {
				entries.add(entry);
			}
		}
		for (String ref : REFERENCE_MOBS) {
			EntityEntry entry = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(ref));
			if (entry != null) {
				entries.add(entry);
				referenceIds.add(ref);
			}
		}

		Random random = new Random(1234);
		int columns = 6;
		for (int i = 0; i < entries.size(); i++) {
			EntityEntry entry = entries.get(i);
			String id = String.valueOf(entry.getRegistryName());
			BlockPos corner = origin.add((i % columns) * PEN_SIZE, 0, (i / columns) * PEN_SIZE);
			buildPen(world, corner);

			int ok = 0;
			for (int n = 0; n < MOBS; n++) {
				try {
					Entity entity = entry.newInstance(world);
					double x = corner.getX() + 1.5 + random.nextDouble() * (PEN_SIZE - 3);
					double z = corner.getZ() + 1.5 + random.nextDouble() * (PEN_SIZE - 3);
					entity.setLocationAndAngles(x, corner.getY() + 1, z, random.nextFloat() * 360F, 0F);
					EntityLiving living = (EntityLiving) entity;
					living.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entity)), null);
					living.enablePersistence();
					if (world.spawnEntity(entity)) ok++;
				} catch (Throwable t) {
					skipped.add(id + " (spawn threw " + t + ")");
					break;
				}
			}
			if (ok > 0) placed.put(id, ok);
		}
		int rows = (entries.size() + columns - 1) / columns;
		penArea = new AxisAlignedBB(origin, origin.add(columns * PEN_SIZE, PEN_HEIGHT + 2, rows * PEN_SIZE));
	}

	// Dark so undead don't burn
	private void buildPen(WorldServer world, BlockPos corner) {
		for (int x = 0; x < PEN_SIZE; x++) {
			for (int z = 0; z < PEN_SIZE; z++) {
				boolean wall = x == 0 || z == 0 || x == PEN_SIZE - 1 || z == PEN_SIZE - 1;
				world.setBlockState(corner.add(x, 0, z), Blocks.STONE.getDefaultState(), 2);
				world.setBlockState(corner.add(x, PEN_HEIGHT + 1, z), Blocks.STONE.getDefaultState(), 2);
				for (int y = 1; y <= PEN_HEIGHT; y++) {
					world.setBlockState(corner.add(x, y, z), wall ? Blocks.BARRIER.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
				}
			}
		}
	}

	// ----------------------------------------------------------------- report

	private void writeReport(WorldServer world) {
		Map<String, Row> rows = new LinkedHashMap<>();
		// Inside the test areas: the controlled comparison. Outside: mod things that world generation or natural
		// spawning put near spawn, which can be the real hot spots (e.g. mobs stuck somewhere)
		Map<String, Row> outside = new LinkedHashMap<>();
		List<ForgeTimings<TileEntity>> teTimings = TimeTracker.TILE_ENTITY_UPDATE.getTimingData();
		List<ForgeTimings<Entity>> entityTimings = TimeTracker.ENTITY_UPDATE.getTimingData();
		for (boolean inArea : new boolean[]{true, false}) {
			Map<String, Row> target = inArea ? rows : outside;
			collect(target, "Block", teTimings, te -> {
				if (te.isInvalid()) return null;
				boolean in = teArea.contains(new net.minecraft.util.math.Vec3d(te.getPos()).add(0.5, 0.5, 0.5));
				ResourceLocation key = world.getBlockState(te.getPos()).getBlock().getRegistryName();
				if (in != inArea || key == null || (!inArea && !TracesOfTheFallen.MODID.equals(key.getNamespace()))) return null;
				return key.toString();
			});
			collect(target, "Mob", entityTimings, e -> {
				if (e.isDead) return null;
				boolean in = penArea.contains(e.getPositionVector());
				ResourceLocation key = EntityList.getKey(e);
				if (in != inArea || key == null || (!inArea && !TracesOfTheFallen.MODID.equals(key.getNamespace()))) return null;
				return key.toString();
			});
		}

		double refBlock = 0, refMob = 0;
		for (Row row : rows.values()) {
			if (!row.reference) continue;
			if (row.kind.equals("Block")) refBlock = Math.max(refBlock, row.avgMicros());
			else refMob = Math.max(refMob, row.avgMicros());
		}

		List<Row> sorted = new ArrayList<>(rows.values());
		sorted.sort((a, b) -> Double.compare(b.avgMicros(), a.avgMicros()));

		StringBuilder md = new StringBuilder();
		StringBuilder csv = new StringBuilder("kind,id,reference,instances,avg_us_per_instance,worst_us,total_us_per_tick,slow\n");
		md.append("# TOTF tick profile\n\n");
		md.append(String.format(Locale.ROOT, "- Server tick (mean / worst): empty world **%.2f / %.2f ms**, with test setup **%.2f / %.2f ms** (%d ticks)%n",
				baseline.meanMillis(), baseline.worstMillis(), measured.meanMillis(), measured.worstMillis(), measured.count));
		md.append(String.format(Locale.ROOT, "- Setup: %d copies per ticking block, %d mobs per type, %d warmup ticks%n", COPIES, MOBS, WARMUP_TICKS));
		md.append(String.format(Locale.ROOT, "- Rows marked **SLOW** cost over %.0fx the slowest vanilla reference of their kind (block %.2f µs, mob %.2f µs)%n%n",
				SLOW_FACTOR, refBlock, refMob));
		md.append("| | Kind | Id | Instances | µs / instance / tick | Worst single update µs | Total µs / tick |\n");
		md.append("|---|---|---|---:|---:|---:|---:|\n");
		int slowCount = 0;
		for (Row row : sorted) {
			double ref = row.kind.equals("Block") ? refBlock : refMob;
			boolean slow = !row.reference && ref > 0 && row.avgMicros() > ref * SLOW_FACTOR;
			if (slow) slowCount++;
			String flag = row.reference ? "ref" : slow ? "**SLOW**" : "";
			md.append(String.format(Locale.ROOT, "| %s | %s | `%s` | %d | %.2f | %.1f | %.1f |%n",
					flag, row.kind, row.id, row.instances, row.avgMicros(), row.worstMicros(), row.totalMicrosPerTick()));
			csv.append(String.format(Locale.ROOT, "%s,%s,%s,%d,%.3f,%.3f,%.3f,%s%n",
					row.kind, row.id, row.reference, row.instances, row.avgMicros(), row.worstMicros(), row.totalMicrosPerTick(), slow));
		}
		md.append("\n## Mod blocks and mobs outside the test area\n\n");
		md.append("Placed by world generation or natural spawns around spawn, so counts vary per world. Sorted by total cost.\n\n");
		if (outside.isEmpty()) {
			md.append("None.\n");
		} else {
			md.append("| Kind | Id | Instances | µs / instance / tick | Worst single update µs | Total µs / tick | Densest chunks (x y z, count) |\n");
			md.append("|---|---|---:|---:|---:|---:|---|\n");
			outside.values().stream()
					.sorted((a, b) -> Double.compare(b.totalMicrosPerTick(), a.totalMicrosPerTick()))
					.forEach(row -> md.append(String.format(Locale.ROOT, "| %s | `%s` | %d | %.2f | %.1f | %.1f | %s |%n",
							row.kind, row.id, row.instances, row.avgMicros(), row.worstMicros(), row.totalMicrosPerTick(), row.densest(3))));
		}

		md.append("\n## Hot mod code\n\n");
		md.append(String.format(Locale.ROOT, "Stack samples every ~1 ms during the measured ticks: %d total, %d (%.1f%%) inside mod code. "
				+ "Each row is the innermost mod frame on the stack and the method actually running at that moment.%n%n",
				totalSamples, modSamples, totalSamples == 0 ? 0 : 100.0 * modSamples / totalSamples));
		md.append("| Samples | % of mod | Mod frame | Call path below it (most common) |\n|---:|---:|---|---|\n");
		modFrameSamples.entrySet().stream()
				.sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
				.limit(25)
				.forEach(e -> {
					String top = modFrameTopFrames.get(e.getKey()).entrySet().stream()
							.sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
							.limit(3)
							.map(t -> t.getValue() + "× `" + t.getKey() + "`")
							.reduce((a, b) -> a + "<br>" + b).orElse("");
					md.append(String.format(Locale.ROOT, "| %d | %.1f | `%s` | %s |%n",
							e.getValue(), 100.0 * e.getValue() / Math.max(1, modSamples), e.getKey(), top));
				});

		if (!skipped.isEmpty()) {
			md.append("\n## Not profiled\n\n");
			for (String s : skipped) md.append("- ").append(s).append('\n');
		}
		md.append("\nSLOW_COUNT=").append(slowCount).append('\n');

		writeFile("report.md", md.toString());
		writeFile("report.csv", csv.toString());
		TracesOfTheFallen.LOGGER.info("[profile] Report written, {} slow rows", slowCount);
	}

	private <T> void collect(Map<String, Row> rows, String kind, List<ForgeTimings<T>> timings, Function<T, String> idOf) {
		for (ForgeTimings<T> timing : timings) {
			T object = timing.getObject().get();
			if (object == null) continue;
			String id = idOf.apply(object);
			if (id == null) continue;
			Row row = rows.computeIfAbsent(kind + "|" + id, k -> new Row(kind, id, referenceIds.contains(id)));
			// Raw data is a ring buffer of the last 100 update times in ns; slot 100 is the write index
			int[] raw = timing.getRawTimingData();
			long sum = 0;
			int samples = 0;
			int worst = 0;
			for (int i = 0; i < 100 && i < raw.length; i++) {
				if (raw[i] <= 0) continue;
				sum += raw[i];
				samples++;
				worst = Math.max(worst, raw[i]);
			}
			if (samples == 0) continue;
			row.instances++;
			BlockPos at = object instanceof TileEntity ? ((TileEntity) object).getPos()
					: object instanceof Entity ? new BlockPos((Entity) object) : null;
			if (at != null) {
				row.chunkCounts.merge(new net.minecraft.util.math.ChunkPos(at), 1, Integer::sum);
				row.sampleY.putIfAbsent(new net.minecraft.util.math.ChunkPos(at), at.getY());
			}
			row.sumOfAveragesNanos += (double) sum / samples;
			row.worstNanos = Math.max(row.worstNanos, worst);
		}
	}

	private void writeFile(String name, String content) {
		File dir = new File(System.getProperty("totf.profile.out", "totf-profile"));
		try {
			Files.createDirectories(dir.toPath());
			Files.write(new File(dir, name).toPath(), content.getBytes(StandardCharsets.UTF_8));
		} catch (IOException e) {
			TracesOfTheFallen.LOGGER.error("[profile] Could not write " + name, e);
		}
	}

	private static final class Row {
		final String kind;
		final String id;
		final boolean reference;
		int instances;
		double sumOfAveragesNanos;
		int worstNanos;
		final Map<net.minecraft.util.math.ChunkPos, Integer> chunkCounts = new java.util.HashMap<>();
		final Map<net.minecraft.util.math.ChunkPos, Integer> sampleY = new java.util.HashMap<>();

		String densest(int limit) {
			return chunkCounts.entrySet().stream()
					.sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
					.limit(limit)
					.map(e -> String.format(Locale.ROOT, "%d %d %d (%d)", e.getKey().getXStart() + 8,
							sampleY.get(e.getKey()), e.getKey().getZStart() + 8, e.getValue()))
					.reduce((a, b) -> a + "; " + b).orElse("");
		}

		Row(String kind, String id, boolean reference) {
			this.kind = kind;
			this.id = id;
			this.reference = reference;
		}

		double avgMicros() {
			return instances == 0 ? 0 : sumOfAveragesNanos / instances / 1000.0;
		}

		double worstMicros() {
			return worstNanos / 1000.0;
		}

		double totalMicrosPerTick() {
			return sumOfAveragesNanos / 1000.0;
		}
	}

	private static final class TickStats {
		long totalNanos;
		long worstNanos;
		int count;

		void add(long nanos) {
			totalNanos += nanos;
			worstNanos = Math.max(worstNanos, nanos);
			count++;
		}

		double meanMillis() {
			return count == 0 ? 0 : totalNanos / (double) count / 1_000_000.0;
		}

		double worstMillis() {
			return worstNanos / 1_000_000.0;
		}
	}
}
