package mcjty.hazardous.data;

import mcjty.hazardous.setup.DoseSetup;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class PlayerHazardDataDispatcher {

    public static Optional<PlayerHazardData> getPlayerHazardData(Player player) {
        return Optional.of(player.getAttachedOrCreate(DoseSetup.PLAYER_HAZARD_DATA));
    }
}
