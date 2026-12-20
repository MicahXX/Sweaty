package me.micahcode.sweaty.shield;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
//? if <26.4
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
//? if >=26.4
/*import net.minecraft.client.renderer.texture.TextureProvider2d;*/
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** The shield of the resource pack in light gray, because colors turn almost black on the dark wood. */
//? if <26.4 {
public final class ShieldTexture extends ReloadableTexture {
//?} else {
/*public final class ShieldTexture extends TextureProvider2d {
*///?}
    private static final int LEVELS = 10;
    private static final float DARKEST = 0.42f;
    private static final Set<Identifier> LOADED = new HashSet<>();

    private final Identifier source;
    private final float amount;

    private ShieldTexture(Identifier id, Identifier source, float amount) {
        //? if <26.4
        super(id);
        this.source = source;
        this.amount = amount;
    }

    public static Identifier get(Identifier sprite, float amount) {
        Identifier source = sprite.withPath(path -> "textures/" + path + ".png");
        int level = Math.round(Math.clamp(amount, 0, 1) * LEVELS);
        if (level == 0) return source;
        Identifier id = Identifier.fromNamespaceAndPath("sweaty", "shield/" + level + "/" + sprite.getNamespace() + "/" + sprite.getPath());
        if (LOADED.add(id)) {
            ShieldTexture texture = new ShieldTexture(id, source, level / (float) LEVELS);
            //? if <26.4
            Minecraft.getInstance().getTextureManager().registerAndLoad(id, texture);
            //? if >=26.4
            /*Minecraft.getInstance().getTextureManager().registerProvider(id, texture);*/
        }
        return id;
    }

    @Override
    //? if <26.4 {
    public TextureContents loadContents(ResourceManager resources) throws IOException {
    //?} else {
    /*public TextureContents prepareState(ResourceManager resources, Identifier id) throws IOException {
    *///?}
        TextureContents contents = TextureContents.load(resources, source);
        NativeImage image = contents.image();
        float brightest = 1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) brightest = Math.max(brightest, brightness(image.getPixel(x, y)));
        }
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixel(x, y);
                int gray = Math.round(255 * (DARKEST + (1 - DARKEST) * brightness(pixel) / brightest));
                int result = pixel & 0xFF000000;
                for (int shift = 0; shift < 24; shift += 8) {
                    int old = pixel >>> shift & 0xFF;
                    result |= Math.round(old + (gray - old) * amount) << shift;
                }
                image.setPixel(x, y, result);
            }
        }
        return contents;
    }

    private static float brightness(int pixel) {
        return pixel >>> 24 == 0 ? 0 : 0.3f * (pixel >>> 16 & 0xFF) + 0.59f * (pixel >>> 8 & 0xFF) + 0.11f * (pixel & 0xFF);
    }
}
