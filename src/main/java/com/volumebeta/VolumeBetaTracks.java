package com.volumebeta;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VolumeBetaTracks {

    public static final String MOD_ID = "volumebeta";

    public record Track(String id, String displayName, SoundEvent soundEvent, Holder<SoundEvent> soundHolder) {
        public Music toMusic(int minDelay, int maxDelay, boolean replaceCurrent) {
            return new Music(soundHolder, minDelay, maxDelay, replaceCurrent);
        }
    }

    public static final List<Track> ALL_TRACKS = List.of(
            // Creative
            create("biome_fest", "Biome Fest"),
            create("blind_spots", "Blind Spots"),
            create("haunt_muskie", "Haunt Muskie"),
            create("aria_math", "Aria Math"),
            create("dreiton", "Dreiton"),
            create("taswell", "Taswell"),
            // Menu
            create("mutation", "Mutation"),
            create("moog_city_2", "Moog City 2"),
            create("beginning_2", "Beginning 2"),
            create("floating_trees", "Floating Trees"),
            // Nether
            create("concrete_halls", "Concrete Halls"),
            create("dead_voxel", "Dead Voxel"),
            create("warmth", "Warmth"),
            create("ballad_of_the_cats", "Ballad of the Cats"),
            // End / Credits
            create("the_end", "The End"),
            create("alpha", "Alpha")
    );

    private static final Map<String, Track> BY_ID = new LinkedHashMap<>();

    static {
        for (Track track : ALL_TRACKS) {
            BY_ID.put(track.id(), track);
        }
    }

    private VolumeBetaTracks() {}

    private static Track create(String id, String displayName) {
        // Caso sua versão use ResourceLocation em vez de Identifier, substitua a linha abaixo
        Identifier location = Identifier.fromNamespaceAndPath(MOD_ID, id);
        SoundEvent event = SoundEvent.createVariableRangeEvent(location);
        return new Track(id, displayName, event, Holder.direct(event));
    }

    public static Track getById(String id) {
        return BY_ID.get(id);
    }

    public static Track pickRandom(RandomSource random, Track exclude) {
        if (ALL_TRACKS.size() <= 1) {
            return ALL_TRACKS.getFirst();
        }
        Track chosen;
        do {
            chosen = ALL_TRACKS.get(random.nextInt(ALL_TRACKS.size()));
        } while (chosen == exclude);
        return chosen;
    }
}