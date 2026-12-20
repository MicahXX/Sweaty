plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge")
    }

    // Sources are written against 1.21.11. These are plain renames between versions, anything that
    // changes a signature uses //? if blocks in the source instead.
    replacements {
        // 26.1 renamed rendering to extracting render state
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
            replace("graphics.drawString(", "graphics.text(")
            replace("graphics.drawCenteredString(", "graphics.centeredText(")
            replace("graphics.renderFakeItem(", "graphics.fakeItem(")
            replace("graphics.renderItemDecorations(", "graphics.itemDecorations(")
            replace("graphics.renderOutline(", "graphics.outline(")
            replace("graphics().submitEntityRenderState(", "graphics().entity(")
            replace("\"renderEffects\"", "\"extractEffects\"")
            replace("\"renderCrosshair\"", "\"extractCrosshair\"")
            replace("\"renderFood\"", "\"extractFood\"")
            replace("components.PlayerFaceRenderer;", "components.PlayerFaceExtractor;")
            replace("PlayerFaceRenderer.draw(", "PlayerFaceExtractor.extractRenderState(")
            replace("net.minecraft.client.renderer.LightTexture;", "net.minecraft.util.LightCoordsUtil;")
            replace("LightTexture.FULL_BRIGHT", "LightCoordsUtil.FULL_BRIGHT")
            replace("net.minecraft.client.resources.model.Material;", "net.minecraft.client.resources.model.sprite.SpriteId;")
            replace("new Material(", "new SpriteId(")
            replace("entity/shield_base_nopattern", "entity/shield/shield_base_nopattern")
        }

        // 26.2 moved the open screen and toasts from Minecraft to Gui, and the HUD out of Gui
        string(current.parsed >= "26.2") {
            replace("minecraft.screen", "minecraft.gui.screen()")
            replace("minecraft.setScreen(", "minecraft.gui.setScreen(")
            replace("minecraft.getToastManager()", "minecraft.gui.toastManager()")
            replace("net.minecraft.client.gui.Gui;", "net.minecraft.client.gui.Hud;")
            replace("Gui.class", "Hud.class")
            replace("Gui.getMobEffectSprite(", "Hud.getMobEffectSprite(")
            replace("\"renderArmWithItem\"", "\"submitArmWithItem\"")
        }

        string(current.parsed >= "26.3") {
            replace("net.minecraft.client.renderer.ItemInHandRenderer;", "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;")
            replace("ItemInHandRenderer.class", "FirstPersonHandsAndItemsRenderer.class")
        }

        string(current.parsed >= "26.4") {
            replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
            replace("RenderPipelines.CROSSHAIR", "GuiPipeline.CROSSHAIR")
            replace("net.minecraft.client.renderer.RenderPipelines;", "net.minecraft.client.gui.GuiPipeline;")
            replace("RenderPipeline pipeline", "GuiPipeline pipeline")
            replace("RegisterGuiLayersEvent", "RegisterHudLayersEvent")
            replace("VanillaGuiLayers", "VanillaHudLayers")
        }
    }
}
