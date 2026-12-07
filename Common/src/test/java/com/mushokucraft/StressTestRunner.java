package com.mushokucraft;

import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator;
import com.mushokucraft.combat.SwordStyle;
import com.mushokucraft.data.MasteryCalculator;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.dungeon.DungeonType;
import com.mushokucraft.dungeon.gen.DungeonLayoutGenerator;
import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.SpellRank;
import com.mushokucraft.magic.circle.MagicCirclePattern;
import com.mushokucraft.magic.circle.MagicCirclePatterns;
import com.mushokucraft.magic.circle.MagicCircleRegistry;
import com.mushokucraft.network.*;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;

import java.util.*;
import java.util.concurrent.*;

/**
 * Comprehensive verification and stress-test suite for MushokuCraft Common systems.
 */
public class StressTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(boolean cond, String msg) {
        if (!cond) {
            failed++;
            System.err.println("[FAIL] " + msg);
            throw new AssertionError("Assertion failed: " + msg);
        }
        passed++;
    }

    public static void main(String[] args) throws Exception {
        long t0 = System.currentTimeMillis();
        System.out.println("=== MushokuCraft Full Verification & Stress Test ===");

        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();

        testPacketCodecsStress();
        testPlayerMasteryDataStress();
        testMagicCirclesStress();
        testMasteryCalculatorStress();
        testDungeonLayoutGeneratorStress();
        testAlchemyConcurrencyStress();

        long elapsed = System.currentTimeMillis() - t0;
        System.out.printf("=== ALL TESTS COMPLETE in %d ms | Assertions passed: %d, failed: %d ===%n",
                elapsed, passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    @SuppressWarnings("unchecked")
    private static <B extends io.netty.buffer.ByteBuf, T> T roundTrip(StreamCodec<B, T> codec, T value, boolean friendly) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            codec.encode((B) buf, value);
            T decoded = codec.decode((B) buf);
            check(buf.readableBytes() == 0, "Unread trailing bytes after decoding " + value.getClass().getSimpleName());
            return decoded;
        } finally {
            buf.release();
        }
    }

    private static void testPacketCodecsStress() {
        System.out.println("[1/6] Stress-testing all 32 Network Packet StreamCodecs (10,000+ round-trips)...");
        Random rng = new Random(42L);
        String[] sampleStrings = {"", "sword_god", "Меч Дракона", "a".repeat(64), "🔥Water & Wind!@#$%"};

        for (int i = 0; i < 400; i++) {
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("mushokucraft", "spell_" + (i % 50));
            BlockPos pos = new BlockPos(rng.nextInt(-30000000, 30000000), rng.nextInt(-64, 320), rng.nextInt(-30000000, 30000000));
            String s = sampleStrings[i % sampleStrings.length];
            byte[] grid = new byte[MagicCirclePattern.TOTAL_PIXELS];
            rng.nextBytes(grid);
            UUID uuid = new UUID(rng.nextLong(), rng.nextLong());

            check(roundTrip(CancelCastPacket.STREAM_CODEC, new CancelCastPacket(), true) != null, "CancelCastPacket");
            check(roundTrip(ReleaseChargePacket.STREAM_CODEC, new ReleaseChargePacket(), true) != null, "ReleaseChargePacket");
            check(roundTrip(ToggleAirCushionPacket.STREAM_CODEC, new ToggleAirCushionPacket(), true) != null, "ToggleAirCushionPacket");
            check(roundTrip(ToggleToukiPacket.STREAM_CODEC, new ToggleToukiPacket(), true) != null, "ToggleToukiPacket");
            check(roundTrip(TriggerParryPacket.STREAM_CODEC, new TriggerParryPacket(), true) != null, "TriggerParryPacket");

            var ce = new CastEndedPacket(i % 4);
            check(roundTrip(CastEndedPacket.STREAM_CODEC, ce, true).equals(ce), "CastEndedPacket");

            var cs = new CastSpellPacket(rl);
            check(roundTrip(CastSpellPacket.STREAM_CODEC, cs, true).equals(cs), "CastSpellPacket");

            var cst = new CastStartedPacket(rl, i * 3, (i % 2 == 0) ? -1 : i);
            check(roundTrip(CastStartedPacket.STREAM_CODEC, cst, true).equals(cst), "CastStartedPacket");

            var chs = new ChangeStancePacket(s);
            check(roundTrip(ChangeStancePacket.STREAM_CODEC, chs, true).equals(chs), "ChangeStancePacket");

            float qScore = (i == 0) ? Float.NaN : rng.nextFloat();
            var cb = new CompleteBrewingPacket(pos, qScore);
            var cbDec = roundTrip(CompleteBrewingPacket.STREAM_CODEC, cb, false);
            check(cbDec.pos().equals(pos), "CompleteBrewingPacket pos");

            var cci = new ConsumeCanvasInkPacket((i & 1) == 0);
            check(roundTrip(ConsumeCanvasInkPacket.STREAM_CODEC, cci, false).equals(cci), "ConsumeCanvasInkPacket");

            var dp = new DiscoverPlantPacket(rl, i & 0x3F, i % 6);
            check(roundTrip(DiscoverPlantPacket.STREAM_CODEC, dp, false).equals(dp), "DiscoverPlantPacket");

            var fb = new FailBrewingPacket(pos, (i & 1) == 1);
            check(roundTrip(FailBrewingPacket.STREAM_CODEC, fb, false).equals(fb), "FailBrewingPacket");

            var fw = new ForgeWeaponPacket("katana", s, rng.nextFloat());
            check(roundTrip(ForgeWeaponPacket.STREAM_CODEC, fw, true).equals(fw), "ForgeWeaponPacket");

            var ic = new InscribeCanvasPacket(grid, (i & 1) == 0);
            var icDec = roundTrip(InscribeCanvasPacket.STREAM_CODEC, ic, false);
            check(Arrays.equals(icDec.gridData(), grid) && icDec.isMainHand() == ic.isMainHand(), "InscribeCanvasPacket");

            var lsr = new LearnSpellResultPacket((i & 1) == 0, rl);
            check(roundTrip(LearnSpellResultPacket.STREAM_CODEC, lsr, true).equals(lsr), "LearnSpellResultPacket");

            var lss = new LearnSpellSyncPacket(rl, 120, 45);
            check(roundTrip(LearnSpellSyncPacket.STREAM_CODEC, lss, true).equals(lss), "LearnSpellSyncPacket");

            var mg = new MasteryGainedPacket(rng.nextFloat());
            check(roundTrip(MasteryGainedPacket.STREAM_CODEC, mg, true).equals(mg), "MasteryGainedPacket");

            var qr = new QteResultPacket(i % 3, (i & 1) == 1);
            check(roundTrip(QteResultPacket.STREAM_CODEC, qr, true).equals(qr), "QteResultPacket");

            var qt = new QteTriggerPacket("z", 1.25f, 0.8f, 0.4f, i % 2, 2.3f);
            check(roundTrip(QteTriggerPacket.STREAM_CODEC, qt, true).equals(qt), "QteTriggerPacket");

            var scd = new SaveCanvasDraftPacket(grid, i, (i & 1) == 0);
            var scdDec = roundTrip(SaveCanvasDraftPacket.STREAM_CODEC, scd, false);
            check(Arrays.equals(scdDec.gridData(), grid) && scdDec.spentInkSacs() == i, "SaveCanvasDraftPacket");

            List<ResourceLocation> ing = List.of(rl, ResourceLocation.fromNamespaceAndPath("minecraft", "poppy"));
            var sb = new StartBrewingPacket(pos, i % 4, ing);
            check(roundTrip(StartBrewingPacket.STREAM_CODEC, sb, false).equals(sb), "StartBrewingPacket");

            var sc = new StartChargePacket(rl);
            check(roundTrip(StartChargePacket.STREAM_CODEC, sc, true).equals(sc), "StartChargePacket");

            var sf = new StartForgingPacket("greatsword", s);
            check(roundTrip(StartForgingPacket.STREAM_CODEC, sf, true).equals(sf), "StartForgingPacket");

            var sls = new StartLearnSpellPacket(rl);
            check(roundTrip(StartLearnSpellPacket.STREAM_CODEC, sls, true).equals(sls), "StartLearnSpellPacket");

            var sac = new SyncAirCushionPacket(i, (i & 1) == 0);
            check(roundTrip(SyncAirCushionPacket.STREAM_CODEC, sac, false).equals(sac), "SyncAirCushionPacket");

            var scs = new SyncCauldronStatePacket(pos, (i & 1) == 0, (i & 2) == 0, 0xFF336699, (i & 4) == 0, ing);
            check(roundTrip(SyncCauldronStatePacket.STREAM_CODEC, scs, false).equals(scs), "SyncCauldronStatePacket");

            CompoundTag nbt = new CompoundTag();
            nbt.putFloat("Mana", 123.5f);
            nbt.putString("Name", s);
            var sfm = new SyncFullMasteryPacket(nbt);
            check(roundTrip(SyncFullMasteryPacket.STREAM_CODEC, sfm, true).equals(sfm), "SyncFullMasteryPacket");

            var smc = new SyncMagicCirclesPacket(rng.nextLong(), i % 25);
            check(roundTrip(SyncMagicCirclesPacket.STREAM_CODEC, smc, false).equals(smc), "SyncMagicCirclesPacket");

            var sm = new SyncManaPacket(rng.nextFloat() * 1000f, 1000f);
            check(roundTrip(SyncManaPacket.STREAM_CODEC, sm, true).equals(sm), "SyncManaPacket");

            var src = new SyncRemoteCastPacket(uuid, rl, 80, (i & 1) == 0);
            check(roundTrip(SyncRemoteCastPacket.STREAM_CODEC, src, true).equals(src), "SyncRemoteCastPacket");

            var st = new SyncToukiPacket(i, (i & 1) == 1);
            check(roundTrip(SyncToukiPacket.STREAM_CODEC, st, true).equals(st), "SyncToukiPacket");

            var swg = new SyncWaterGodDomePacket((i & 1) == 0, 3, (i & 2) == 0, 7.5f, 100.25, 64.0, -250.75);
            check(roundTrip(SyncWaterGodDomePacket.STREAM_CODEC, swg, true).equals(swg), "SyncWaterGodDomePacket");
        }
    }

    private static void testPlayerMasteryDataStress() {
        System.out.println("[2/6] Stress-testing PlayerMasteryData NBT, NaN/Inf guards & edge cases (2,000+ iterations)...");
        Random rng = new Random(1337L);

        // Edge-case NaN/Infinity/negative guards
        PlayerMasteryData edge = new PlayerMasteryData();
        edge.setMaxMana(100f);
        edge.setMana(50f);
        check(!edge.consumeMana(-10f), "Negative mana consume rejected");
        check(!edge.consumeMana(Float.NaN), "NaN mana consume rejected");
        check(edge.getMana() == 50f, "Mana unchanged after invalid consume");
        edge.regenMana(Float.NaN, 100f);
        edge.regenMana(-50f, 100f);
        check(edge.getMana() == 50f, "Mana unchanged after invalid regen");
        edge.setMana(Float.NaN);
        check(Float.isFinite(edge.getMana()) && edge.getMana() == 0f, "NaN setMana clamped to 0");
        edge.setMaxMana(Float.POSITIVE_INFINITY);
        check(Float.isFinite(edge.getMaxMana()), "Infinite maxMana sanitized");
        edge.setSchoolMastery(MagicSchool.FIRE, Float.NaN);
        check(Float.isFinite(edge.getSchoolMastery(MagicSchool.FIRE)), "NaN school mastery sanitized");
        ResourceLocation fireId = ResourceLocation.fromNamespaceAndPath("mushokucraft", "fireball");
        edge.setSpellMastery(fireId, Float.NaN);
        check(Float.isFinite(edge.getSpellMastery(fireId)), "NaN spell mastery sanitized");

        // Corrupted NBT resilience
        CompoundTag badTag = new CompoundTag();
        CompoundTag badSpells = new CompoundTag();
        badSpells.putFloat("INVALID RESOURCE LOCATION!!", 0.5f);
        badSpells.putFloat("mushokucraft:waterball", 0.75f);
        badTag.put("SpellMastery", badSpells);
        badTag.putString("activeStance", "NON_EXISTENT_STYLE");
        badTag.putInt("SoulAnchorX", 10);
        badTag.putInt("SoulAnchorY", 64);
        badTag.putInt("SoulAnchorZ", -20);
        badTag.putString("SoulAnchorDim", "INVALID DIM!!!");
        edge.deserializeNBT(null, badTag);
        check(edge.getSpellMastery(ResourceLocation.fromNamespaceAndPath("mushokucraft", "waterball")) == 0.75f, "Valid spell survived bad NBT");
        check(edge.getActiveStance() == null, "Invalid stance fell back to null");
        check(!edge.hasSoulAnchor(), "Invalid SoulAnchorDim cleared safely");

        // Round-trip stress across 2000 random profiles
        for (int i = 0; i < 2000; i++) {
            PlayerMasteryData d = new PlayerMasteryData();
            d.setMaxMana(100f + rng.nextFloat() * 5000f);
            d.setMana(rng.nextFloat() * d.getMaxMana());
            d.setManaRegenRate(rng.nextFloat() * 0.5f);
            for (MagicSchool sch : MagicSchool.values()) {
                if (sch != MagicSchool.SWORD_ARTS) {
                    d.setSchoolMastery(sch, rng.nextFloat());
                }
            }
            d.setSwordGodMastery(rng.nextFloat());
            d.setWaterGodMastery(rng.nextFloat());
            d.setNorthGodMastery(rng.nextFloat());
            d.setActiveStance(SwordStyle.values()[i % SwordStyle.values().length]);
            d.setSpellMastery(ResourceLocation.fromNamespaceAndPath("mushokucraft", "spell_" + (i % 20)), rng.nextFloat());
            d.studyCircle(ResourceLocation.fromNamespaceAndPath("mushokucraft", "teleportation"));
            d.studyPlantTrait(ResourceLocation.fromNamespaceAndPath("minecraft", "poppy"));
            d.setSoulAnchor(new BlockPos(i, 64, -i), ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"));

            CompoundTag saved = d.serializeNBT(null);
            PlayerMasteryData loaded = new PlayerMasteryData();
            loaded.deserializeNBT(null, saved);

            check(Math.abs(loaded.getMana() - d.getMana()) < 1e-4f, "Mana round-trip");
            check(Math.abs(loaded.getMaxMana() - d.getMaxMana()) < 1e-4f, "MaxMana round-trip");
            check(loaded.getActiveStance() == d.getActiveStance(), "ActiveStance round-trip");
            check(loaded.getSoulAnchorPos().equals(d.getSoulAnchorPos()), "SoulAnchorPos round-trip");
            check(loaded.isCircleStudied(ResourceLocation.fromNamespaceAndPath("mushokucraft", "teleportation")), "Circle round-trip");
        }
    }

    private static void testMagicCirclesStress() {
        System.out.println("[3/6] Stress-testing MagicCirclePatterns & MagicCircleRegistry across 2,000 seeds...");
        List<ResourceLocation> types = MagicCircleRegistry.getAllIdsSorted();
        int poolSize = MagicCirclePatterns.getAllPatterns().size();
        check(poolSize >= types.size(), "Pattern pool (" + poolSize + ") >= registered types (" + types.size() + ")");

        long[] specialSeeds = {0L, 1L, -1L, Long.MIN_VALUE, Long.MAX_VALUE, 123456789012345L};
        Random rng = new Random(99L);

        for (int i = 0; i < 2000; i++) {
            long seed = (i < specialSeeds.length) ? specialSeeds[i] : rng.nextLong();
            Set<Integer> usedIndices = new HashSet<>();
            for (ResourceLocation typeId : types) {
                int idx = MagicCirclePatterns.getPatternIndexForSeed(seed, typeId);
                check(idx >= 0 && idx < poolSize, "Pattern index in range for seed " + seed);
                check(usedIndices.add(idx), "Collision-free pattern index in seed " + seed);

                MagicCirclePattern p = MagicCirclePatterns.getPatternForSeed(seed, typeId);
                check(p != null && p.countFilled() > 0, "Pattern non-empty");
                // NBT + ByteBuf round trip on first 100
                if (i < 100) {
                    MagicCirclePattern copy = MagicCirclePattern.load(p.save());
                    check(copy.matches(p), "Pattern NBT round-trip");
                }
            }
        }
    }

    private static void testMasteryCalculatorStress() {
        System.out.println("[4/6] Stress-testing MasteryCalculator formulas (20,000+ combinations)...");
        Random rng = new Random(777L);
        SpellRank[] ranks = SpellRank.values();
        for (int i = 0; i < 20000; i++) {
            float baseCost = rng.nextFloat() * 500f;
            float schoolM = rng.nextFloat();
            float spellM = rng.nextFloat();
            int tier = 1 + (i % 6);
            float curMax = 10f + rng.nextFloat() * 100000f;
            float curMana = rng.nextFloat() * curMax;
            float spent = rng.nextFloat() * 1000f;
            SpellRank rank = ranks[i % ranks.length];

            float effCost = MasteryCalculator.calculateEffectiveManaCost(baseCost, schoolM);
            double succ = MasteryCalculator.calculateSpellSuccessChance(spellM, schoolM);
            float qteSpeed = MasteryCalculator.calculateQteSpeedModifier(schoolM, tier);
            float qteTarget = MasteryCalculator.calculateQteTargetSize(tier);
            float qteSize = MasteryCalculator.calculateQteSizeModifier(schoolM);
            float growth = MasteryCalculator.calculateMaxManaGrowth(spent, rank, curMana, curMax);
            float regen = MasteryCalculator.calculateManaRegenPerSecond(0.05f, curMax);

            check(Float.isFinite(effCost) && effCost >= 0f, "effCost finite >= 0");
            check(Double.isFinite(succ) && succ >= 0.0 && succ <= 1.0, "succ in [0,1]");
            check(Float.isFinite(qteSpeed) && qteSpeed >= 0.2f, "qteSpeed >= 0.2");
            check(Float.isFinite(qteTarget) && qteTarget >= 0.3f, "qteTarget >= 0.3");
            check(Float.isFinite(qteSize) && qteSize >= 1.0f, "qteSize >= 1.0");
            check(Float.isFinite(growth) && growth >= 0f, "growth finite >= 0");
            check(Float.isFinite(regen) && regen >= 0f, "regen finite >= 0");
        }
    }

    private static void testDungeonLayoutGeneratorStress() {
        System.out.println("[5/6] Stress-testing DungeonLayoutGenerator (400 x 3-floor dungeons)...");
        Random rng = new Random(2026L);
        for (int i = 0; i < 400; i++) {
            DungeonType type = (i % 2 == 0) ? DungeonType.TELEPORTATION : DungeonType.BARRIER;
            long seed = rng.nextLong();
            List<DungeonLayoutGenerator.FloorPlan> floors = DungeonLayoutGenerator.generate3Floors(type, seed, 200, 140, 80);
            check(floors.size() == 3, "3 floors generated");
            for (int f = 0; f < 3; f++) {
                DungeonLayoutGenerator.FloorPlan fp = floors.get(f);
                check(fp.floorNumber == f + 1, "Floor number matches");
                check(fp.cells[fp.entranceX][fp.entranceZ].type == DungeonLayoutGenerator.RoomType.ENTRANCE, "Entrance cell valid");
                check(fp.cells[fp.exitX][fp.exitZ].type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT, "Exit cell valid");
                int used = 0;
                for (int x = 0; x < fp.cols; x++) {
                    for (int z = 0; z < fp.rows; z++) {
                        if (fp.cells[x][z].type != DungeonLayoutGenerator.RoomType.UNUSED) used++;
                    }
                }
                check(used >= 5, "Floor has >= 5 rooms (got " + used + ")");
            }
        }
    }

    private static void testAlchemyConcurrencyStress() throws Exception {
        System.out.println("[6/6] Stress-testing AlchemyPlants & WorldSeedAlchemyGenerator...");
        List<AlchemyPlant> plants = AlchemyPlants.getAll();
        check(plants.size() == 23, "All 23 alchemy plants registered");

        if (!com.mushokucraft.init.ModEffects.MANA_BOOST.isPresent()) {
            System.out.println("  (DeferredRegister ModEffects not bound in pure :Common classpath; skipping full effect-holder gen, verifying plant catalog & thread-safe lookup)");
            Set<ResourceLocation> ids = new HashSet<>();
            for (AlchemyPlant plant : plants) {
                check(ids.add(plant.getId()), "Unique plant id: " + plant.getId());
                check(AlchemyPlants.getById(plant.getId()) == plant, "Lookup by id");
            }
            return;
        }

        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Void>> futures = new ArrayList<>();
        WorldSeedAlchemyGenerator.clearCache();

        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futures.add(pool.submit(() -> {
                for (int s = 0; s < 500; s++) {
                    long seed = (s * 7919L) ^ 0xCAFEBABEL;
                    for (AlchemyPlant plant : plants) {
                        PlantAlchemyProperties props = WorldSeedAlchemyGenerator.getProperties(seed, plant);
                        check(props != null && props.getOptimalHeat() != null, "Non-null props for " + plant.getId());
                        check(props.getManaCostToInfuse() >= 20.0f, "Valid mana cost");
                    }
                }
                return null;
            }));
        }

        for (Future<Void> f : futures) {
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        // Determinism check across seeds
        for (AlchemyPlant plant : plants) {
            PlantAlchemyProperties p1 = WorldSeedAlchemyGenerator.getProperties(12345L, plant);
            WorldSeedAlchemyGenerator.clearCache();
            PlantAlchemyProperties p2 = WorldSeedAlchemyGenerator.getProperties(12345L, plant);
            check(p1.getLiquidColor() == p2.getLiquidColor() && p1.getOptimalHeat() == p2.getOptimalHeat(),
                    "Deterministic alchemy properties across cache clears");
        }
    }
}
