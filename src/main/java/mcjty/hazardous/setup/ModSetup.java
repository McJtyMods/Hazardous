package mcjty.hazardous.setup;

import mcjty.hazardous.compat.LostCityCompat;
import mcjty.lib.setup.DefaultModSetup;

public class ModSetup extends DefaultModSetup {

    @Override
    protected void setupModCompat() {
        LostCityCompat.register();
    }
}
