package net.liukrast.multipart;

import net.liukrast.multipart.compat.create.CreateCompat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * Loads the compatibility with other mods.
 * <p><b>Internal use only.</b></p>
 */
@Mod("multipart_api")
public class MultipartAPIMod {
    public MultipartAPIMod(IEventBus bus) {
        if (ModList.get().isLoaded("create")) CreateCompat.init(bus);
    }
}
