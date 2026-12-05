package mcjty.hazardous.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class LostCityCompat {

    public static void register() {
    }

    public static boolean hasLostCities() {
        return false;
    }

    public static boolean isCity(Level level, BlockPos pos, Optional<String> style, List<String> buildings, List<String> multibuildings) {
        return false;
    }

    public static CityArea getCityArea(Level level, BlockPos pos, Optional<String> style) {
        return null;
    }

    public static List<CitySource> findCitySources(Level level, BlockPos pos, Optional<String> style,
                                                 List<String> buildings, List<String> multibuildings, int maxDistance) {
        return List.of();
    }

    public record CityArea(int searchRadiusBlocks) {
    }

    public record CitySource(double centerX, double centerZ, int falloffRange) {
    }
}
