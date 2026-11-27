package com.electrifiedded.utilitymobs.compat;

import com.electrifiedded.archaiclib.jei.ArchaicJei;
import com.electrifiedded.archaiclib.jei.ArchaicJei.InfoEntry;
import com.electrifiedded.archaiclib.jei.ArchaicJei.Layer;
import com.electrifiedded.utilitymobs.ManualHelper;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** JEI/HEI pages: how to build every utility mob and what it does. Safe without JEI. */
public final class UMJei {

    private UMJei() {}

    private static final String P = "utilitymobs.jei.";

    private static ItemStack s(net.minecraft.block.Block b) {
        return new ItemStack(b);
    }

    private static ItemStack s(net.minecraft.item.Item i, int meta) {
        return new ItemStack(i, 1, meta);
    }

    private static final ItemStack[] PUMPKIN = {s(Blocks.PUMPKIN), s(Blocks.LIT_PUMPKIN)};
    private static final ItemStack[] FENCE = {s(Blocks.OAK_FENCE), s(Blocks.NETHER_BRICK_FENCE)};

    private static Function<World, Entity> make(String type, String name) {
        String cls = "com.electrifiedded.utilitymobs." + type + ".Entity" + name;
        return w -> {
            try {
                return (Entity) Class.forName(cls).getConstructor(World.class).newInstance(w);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        };
    }

    private static InfoEntry statsEntry(String type, String name, String hp, String armor, String dmg, String speed, String speedKey) {
        return new InfoEntry("entity.utilitymobs." + name + ".name").entity(make(type, name))
                .lines(P + speedKey + "|" + hp + "|" + armor + "|" + dmg + "|" + speed, P + name + ".desc");
    }

    // ---- golems: pumpkin on top ----

    private static InfoEntry golem(String name, ItemStack body, ItemStack arm, String hp, String ar, String dmg, String sp) {
        InfoEntry e = statsEntry("golem", name, hp, ar, dmg, sp, "stats");
        Layer l = arm == null
                ? new Layer(P + "front", "p", "b", "b").where('p', PUMPKIN).where('b', body)
                : new Layer(P + "front", " p ", "aba", " a ").where('p', PUMPKIN).where('b', body).where('a', arm);
        if (arm != null && ItemStack.areItemStacksEqual(arm, body)) {
            l = new Layer(P + "front", " p ", "bbb", " b ").where('p', PUMPKIN).where('b', body);
        }
        return e.layer(l).output(ManualHelper.manual("Golem"));
    }

    private static List<InfoEntry> golems() {
        List<InfoEntry> l = new ArrayList<>();
        ItemStack cobble = s(Blocks.COBBLESTONE);
        l.add(golem("StoneGolem", cobble, null, "10", "2", "2", "2.4"));
        l.add(golem("StoneLargeGolem", cobble, cobble, "16", "2", "3", "2"));
        l.add(new InfoEntry("entity.utilitymobs.SteamGolem.name").entity(make("golem", "SteamGolem"))
                .lines(P + "stats|40|2|7|2.5", P + "SteamGolem.desc")
                .layer(new Layer(P + "front", " p ", "cfc", " c ").where('p', PUMPKIN).where('f', s(Blocks.FURNACE)).where('c', cobble)));
        l.add(golem("ObsidianGolem", s(Blocks.OBSIDIAN), s(Blocks.OBSIDIAN), "100", "20", "2", "2.5"));
        l.add(golem("ArmorGolem", s(Blocks.IRON_BLOCK), null, "40", "15", "7", "2.8"));
        l.add(golem("GildedGolem", s(Blocks.GOLD_BLOCK), null, "20", "11", "5", "2.8"));
        l.add(golem("MelonGolem", s(Blocks.MELON_BLOCK), null, "4", "0", "0", "2"));
        l.add(golem("BoundSoul", s(Blocks.SOUL_SAND), null, "20", "*", "1+", "3"));
        l.add(new InfoEntry("entity.utilitymobs.Scarecrow.name").entity(make("golem", "Scarecrow"))
                .lines(P + "stats|20|0|1+|2.5", P + "Scarecrow.desc")
                .layer(new Layer(P + "front", " p ", "fwf", " f ").where('p', PUMPKIN).where('w', s(Blocks.WOOL)).where('f', s(Blocks.OAK_FENCE))));
        // upgrades of vanilla golems: build the vanilla golem, then right-click above its head holding a pumpkin
        l.add(new InfoEntry("entity.utilitymobs.UMIronGolem.name").entity(make("golem", "UMIronGolem"))
                .lines(P + "stats|100|0|17|2.5", P + "UMIronGolem.desc")
                .layer(new Layer(P + "vanilla_then", " p ", "iii", " i ").where('p', PUMPKIN).where('i', s(Blocks.IRON_BLOCK)))
                .extras(P + "convert_with", s(Blocks.PUMPKIN)));
        l.add(new InfoEntry("entity.utilitymobs.UMSnowGolem.name").entity(make("golem", "UMSnowGolem"))
                .lines(P + "stats|4|0|0|2", P + "UMSnowGolem.desc")
                .layer(new Layer(P + "vanilla_then", "p", "s", "s").where('p', PUMPKIN).where('s', s(Blocks.SNOW)))
                .extras(P + "convert_with", s(Blocks.PUMPKIN)));
        return l;
    }

    // ---- turrets: dispenser on a fence on a base block ----

    private static final ItemStack[] ALL_UPGRADES = {
            s(Items.DIAMOND, 0), s(Items.IRON_INGOT, 0), s(Items.FEATHER, 0), s(Items.SLIME_BALL, 0), s(Items.EGG, 0),
            s(Items.ENDER_PEARL, 0), s(Items.GUNPOWDER, 0), s(Items.SPIDER_EYE, 0), s(Items.FIRE_CHARGE, 0)};

    private static InfoEntry turret(String name, ItemStack[] fence, ItemStack base, String hp, String ar, String dmg, String rate, ItemStack... upgrades) {
        return statsEntry("turret", name, hp, ar, dmg, rate, "stats_turret")
                .layer(new Layer(P + "front", "d", "f", "b").where('d', s(Blocks.DISPENSER)).where('f', fence).where('b', base))
                .extras(P + "upgrades", upgrades.length == 0 ? ALL_UPGRADES : upgrades)
                .output(ManualHelper.manual("Turret"));
    }

    private static List<InfoEntry> turrets() {
        List<InfoEntry> l = new ArrayList<>();
        ItemStack[] nf = {s(Blocks.NETHER_BRICK_FENCE)};
        ItemStack[] basic = {s(Items.FEATHER, 0), s(Items.SLIME_BALL, 0), s(Items.ENDER_PEARL, 0), s(Items.SPIDER_EYE, 0)};
        l.add(turret("SnowTurret", FENCE, s(Blocks.SNOW), "20", "0", "0", "10", basic));
        l.add(turret("StoneTurret", FENCE, s(Blocks.COBBLESTONE), "20", "0", "4", "3.3"));
        l.add(turret("BrickTurret", FENCE, s(Blocks.STONEBRICK), "20", "0", "2", "5.7"));
        l.add(turret("ObsidianTurret", nf, s(Blocks.OBSIDIAN), "100", "20", "4", "3.3"));
        l.add(turret("FireballTurret", FENCE, s(Blocks.NETHERRACK), "20", "0", "4", "3.3",
                s(Items.FEATHER, 0), s(Items.SLIME_BALL, 0), s(Items.ENDER_PEARL, 0), s(Items.GUNPOWDER, 0), s(Items.SPIDER_EYE, 0), s(Items.FIRE_CHARGE, 0)));
        l.add(turret("GhastTurret", nf, s(Blocks.NETHER_BRICK), "20", "8", "6", "2", basic));
        l.add(turret("FireTurret", FENCE, s(Blocks.REDSTONE_BLOCK), "20", "0", "4", "3.3"));
        l.add(turret("SniperTurret", FENCE, s(Blocks.LAPIS_BLOCK), "20", "0", "6", "2.9"));
        l.add(turret("ShotgunTurret", FENCE, s(Blocks.IRON_BLOCK), "20", "12", "2x6", "3.3"));
        l.add(turret("GatlingTurret", FENCE, s(Blocks.GOLD_BLOCK), "20", "6", "1", "13.3"));
        l.add(turret("VolleyTurret", FENCE, s(Blocks.EMERALD_BLOCK), "20", "6", "3x6", "2.5"));
        l.add(turret("KillerTurret", FENCE, s(Blocks.DIAMOND_BLOCK), "20", "18", "6x?", "3.3"));
        return l;
    }

    // ---- block golems: skeleton skull on a utility block ----

    private static InfoEntry block(String name, ItemStack b, String hp, String ar) {
        return statsEntry("block", name, hp, ar, "-", "2.8", "stats")
                .layer(new Layer(P + "front", "s", "b").where('s', s(Items.SKULL, 0)).where('b', b))
                .output(ManualHelper.manual("Block"));
    }

    private static List<InfoEntry> blocks() {
        List<InfoEntry> l = new ArrayList<>();
        l.add(block("WorkbenchGolem", s(Blocks.CRAFTING_TABLE), "10", "0"));
        l.add(block("FurnaceGolem", s(Blocks.FURNACE), "10", "2"));
        l.add(block("AnvilGolem", s(Blocks.ANVIL), "10", "16"));
        l.add(block("LanternGolem", s(Blocks.LIT_PUMPKIN), "10", "0"));
        l.add(block("ChestGolem", s(Blocks.CHEST), "10", "0"));
        l.add(block("ChestTrappedGolem", s(Blocks.TRAPPED_CHEST), "10", "0"));
        l.add(block("ChestEnderGolem", s(Blocks.ENDER_CHEST), "10", "20"));
        l.add(block("JukeboxGolem", s(Blocks.JUKEBOX), "10", "0"));
        return l;
    }

    // ---- colossi: 5x4 wall + creeper head on the face of the top centre block ----

    private static InfoEntry colossus(String name, ItemStack b, String hp, String ar, String dmg, String sp) {
        return statsEntry("colossal", name, hp, ar, dmg, sp, "stats").entityScale(1F)
                .layer(new Layer(P + "colossus_wall", "#####", "#####", " ### ", " # # ").where('#', b))
                .layer(new Layer(P + "colossus_head", "  h  ", "     ", "     ", "     ").where('h', s(Items.SKULL, 4)))
                .output(ManualHelper.manual("Colossal"));
    }

    private static List<InfoEntry> colossi() {
        List<InfoEntry> l = new ArrayList<>();
        l.add(colossus("StoneColossus", s(Blocks.COBBLESTONE), "100", "2", "10", "1.5"));
        l.add(colossus("ObsidianColossus", s(Blocks.OBSIDIAN), "500", "20", "10", "1.5"));
        l.add(colossus("ArmorColossus", s(Blocks.IRON_BLOCK), "500", "0", "18", "2"));
        return l;
    }

    private static List<InfoEntry> controls() {
        List<InfoEntry> l = new ArrayList<>();
        l.add(new InfoEntry(P + "page.commands").icon(new ItemStack(Items.WRITABLE_BOOK))
                .extras(P + "items", new ItemStack(Items.BOOK), new ItemStack(Items.WRITABLE_BOOK), new ItemStack(Items.SHEARS))
                .lines(P + "page.commands.desc"));
        l.add(new InfoEntry(P + "page.upgrades").icon(new ItemStack(Blocks.DISPENSER))
                .extras(P + "upgrades", ALL_UPGRADES)
                .output(ManualHelper.manual("UPGRADE"))
                .lines(P + "page.upgrades.desc"));
        return l;
    }

    public static void register() {
        String mod = "Utility Mobs";
        ArchaicJei.registerInfoCategory(new ArchaicJei.InfoCategory("utilitymobs.golems", mod, P + "cat.golems", new ItemStack(Blocks.PUMPKIN), UMJei::golems));
        ArchaicJei.registerInfoCategory(new ArchaicJei.InfoCategory("utilitymobs.turrets", mod, P + "cat.turrets", new ItemStack(Blocks.DISPENSER), UMJei::turrets));
        ArchaicJei.registerInfoCategory(new ArchaicJei.InfoCategory("utilitymobs.blocks", mod, P + "cat.blocks", new ItemStack(Items.SKULL, 1, 0), UMJei::blocks));
        ArchaicJei.registerInfoCategory(new ArchaicJei.InfoCategory("utilitymobs.colossi", mod, P + "cat.colossi", new ItemStack(Items.SKULL, 1, 4), UMJei::colossi));
        ArchaicJei.registerInfoCategory(new ArchaicJei.InfoCategory("utilitymobs.help", mod, P + "cat.help", new ItemStack(Items.WRITABLE_BOOK), UMJei::controls));
    }
}
