package tech.jarno.primitivestart.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.primitivestart.ModTags;
import tech.jarno.primitivestart.PrimitiveStart;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Turns the iron rule off: without {@code requireCopperForIron}, {@code #primitivestart:needs_copper_tool} loads as an
 * empty tag. The whole rule hangs on that tag, so every tool then mines what it mines in vanilla, on the client too,
 * because the server sends its tags to every player.
 */
@Mixin(TagLoader.class)
public abstract class TagLoaderMixin {

    @Shadow
    @Final
    private String directory;

    @Inject(method = "load", at = @At("RETURN"))
    private void primitivestart$emptyNeedsCopperTool(ResourceManager resourceManager, CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir) {
        if (directory.equals(TagManager.getTagDir(Registries.BLOCK)) && !PrimitiveStart.config().requireCopperForIron) {
            // Emptied and not removed, because the tags for what each tier can't mine refer to it
            cir.getReturnValue().replace(ModTags.NEEDS_COPPER_TOOL.location(), new ArrayList<>());
        }
    }
}
