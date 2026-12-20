package me.micahcode.sweaty;

//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.fml.ModList;
*///?}

import java.util.Optional;

public final class Platform {
    private Platform() {
    }

    public static boolean isLoaded(String modId) {
        return modName(modId).isPresent();
    }

    public static Optional<String> modName(String modId) {
        //? if fabric {
        return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getName());
        //?} else {
        /*return Optional.ofNullable(ModList.get()).flatMap(mods -> mods.getModContainerById(modId)).map(mod -> mod.getModInfo().getDisplayName());
        *///?}
    }
}
