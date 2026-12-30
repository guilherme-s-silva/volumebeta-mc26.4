package com.exemplo.volumebeta;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;

import java.util.Optional;

public final class VolumeBetaSounds {
    public static final String MOD_ID = "volumebeta";

    public static final Identifier BETA_POOL_ID =
            Identifier.fromNamespaceAndPath(MOD_ID, "music.beta_survival");
    public static final SoundEvent BETA_POOL_EVENT =
            SoundEvent.createVariableRangeEvent(BETA_POOL_ID);
    public static final Holder<SoundEvent> BETA_POOL_HOLDER =
            Holder.direct(BETA_POOL_EVENT);

    // minDelay = 1200 ticks (1 min), maxDelay = 3600 ticks (3 min)
    public static final Music SURVIVAL_BETA_MUSIC =
            new Music(BETA_POOL_HOLDER, 1200, 3600, false);

    private VolumeBetaSounds() {}

    public enum Track {
        BIOME_FEST("biome_fest", "Biome Fest", "music.biome_fest"),
        BLIND_SPOTS("blind_spots", "Blind Spots", "music.blind_spots"),
        HAUNT_MUSKIE("haunt_muskie", "Haunt Muskie", "music.haunt_muskie"),
        ARIA_MATH("aria_math", "Aria Math", "music.aria_math"),
        DREITON("dreiton", "Dreiton", "music.dreiton"),
        TASWELL("taswell", "Taswell", "music.taswell"),
        MUTATION("mutation", "Mutation", "music.mutation"),
        MOOG_CITY_2("moog_city_2", "Moog City 2", "music.moog_city_2"),
        BEGINNING_2("beginning_2", "Beginning 2", "music.beginning_2"),
        FLOATING_TREES("floating_trees", "Floating Trees", "music.floating_trees"),
        CONCRETE_HALLS("concrete_halls", "Concrete Halls", "music.concrete_halls"),
        DEAD_VOXEL("dead_voxel", "Dead Voxel", "music.dead_voxel"),
        WARMTH("warmth", "Warmth", "music.warmth"),
        BALLAD_OF_THE_CATS("ballad_of_the_cats", "Ballad of the Cats", "music.ballad_of_the_cats");

        private final String commandId;
        private final String displayName;
        private final SoundEvent soundEvent;

        Track(String commandId, String displayName, String soundPath) {
            this.commandId = commandId;
            this.displayName = displayName;
            this.soundEvent = SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath(MOD_ID, soundPath)
            );
        }

        public String commandId() {
            return commandId;
        }

        public String displayName() {
            return displayName;
        }

        public SoundEvent soundEvent() {
            return soundEvent;
        }

        public static Optional<Track> byCommandId(String id) {
            for (Track track : values()) {
                if (track.commandId.equalsIgnoreCase(id)) {
                    return Optional.of(track);
                }
            }
            return Optional.empty();
        }
    }
}