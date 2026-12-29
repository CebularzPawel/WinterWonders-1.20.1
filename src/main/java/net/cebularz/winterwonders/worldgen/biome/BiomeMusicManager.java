package net.cebularz.winterwonders.worldgen.biome;

import net.cebularz.winterwonders.init.ModSounds;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class BiomeMusicManager {
    private static final Set<ServerPlayer> IN_WINTERFROST = Collections.newSetFromMap(new WeakHashMap<>());

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.level().getBiome(player.blockPosition()).is(WinterFrostBiome.WINTER_FROST)) {
                IN_WINTERFROST.remove(player);
            } else if (player.connection != null && IN_WINTERFROST.add(player)) {
                player.connection.send(new ClientboundStopSoundPacket(null, SoundSource.MUSIC));
                player.playNotifySound(ModSounds.BIOME_MUSIC.get(), SoundSource.MUSIC, 1.0F, 1.0F);
            }
        }
    }
}
