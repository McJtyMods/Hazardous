package mcjty.hazardous.client;

import mcjty.hazardous.data.HazardManager;
import mcjty.hazardous.data.HazardManager.ItemEmissionRule;
import mcjty.hazardous.data.HazardManager.TooltipEmission;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.List;

public class ClientItemEmissionData {

    private static volatile List<ItemEmissionRule> rules = List.of();

    public static List<TooltipEmission> getEmissions(ItemStack stack) {
        return HazardManager.calculateItemEmissions(stack, rules);
    }

    public static void updateRules(List<ItemEmissionRule> newRules) {
        rules = List.copyOf(newRules);
    }

    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        rules = List.of();
    }
}
