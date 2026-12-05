package mcjty.hazardous.client;

import mcjty.hazardous.data.PlayerHazardData;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public class ClientData {
    private static Map<Identifier, Double> doseValues = new HashMap<>();
    static Map<Identifier, Double> radiationValues = new HashMap<>();
    private static Map<Identifier, PlayerHazardData.ResistancePillStatus> resistancePillStatuses = new HashMap<>();

    public static void setDoseValues(Map<Identifier, Double> doseValues) {
        ClientData.doseValues = doseValues;
    }

    public static Map<Identifier, Double> getDoseValues() {
        return doseValues;
    }

    public static void setRadiationValues(Map<Identifier, Double> radiationValues) {
        ClientData.radiationValues = radiationValues;
    }

    public static Map<Identifier, Double> getRadiationValues() {
        return radiationValues;
    }

    public static void setResistancePillStatuses(Map<Identifier, PlayerHazardData.ResistancePillStatus> resistancePillStatuses) {
        ClientData.resistancePillStatuses = resistancePillStatuses;
    }

    public static Map<Identifier, PlayerHazardData.ResistancePillStatus> getResistancePillStatuses() {
        return resistancePillStatuses;
    }
}
