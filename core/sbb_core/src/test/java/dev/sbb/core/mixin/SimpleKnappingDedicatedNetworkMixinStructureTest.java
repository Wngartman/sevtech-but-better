package dev.sbb.core.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleKnappingDedicatedNetworkMixinStructureTest {
    @Test
    void dedicatedAdapterIsCancellableAtHeadAndClientPathReturnsToProvider() throws IOException {
        String source = readMainSource("SimpleKnappingDedicatedNetworkMixin.java");

        assertTrue(source.contains("at = @At(\"HEAD\")"));
        assertTrue(source.contains("cancellable = true"));
        assertTrue(source.contains("FMLEnvironment.dist.isDedicatedServer()"));
        assertTrue(source.indexOf("return;") < source.indexOf("event.registrar("));
        assertTrue(source.contains("ci.cancel();"));
        assertFalse(source.contains("net.minecraft.client"));
    }

    @Test
    void dedicatedAdapterRegistersTheThreeProviderPayloadsInExactOrder() throws IOException {
        String source = readMainSource("SimpleKnappingDedicatedNetworkMixin.java");
        int editor = source.indexOf("RecipeEditorPayload.TYPE");
        int settings = source.indexOf("SettingsPayload.TYPE");
        int guide = source.indexOf("RecipeGuidePayload.TYPE");

        assertTrue(editor >= 0);
        assertTrue(editor < settings);
        assertTrue(settings < guide);
        assertEquals(3, count(source, "registrar.playBidirectional("));
        assertTrue(source.contains("SimpleKnappingSettingsNetworkInvoker::sbb$handleServerPayload"));
    }

    @Test
    void settingsBridgeIsOnlyAnExactPrivateHandlerInvoker() throws IOException {
        String source = readMainSource("SimpleKnappingSettingsNetworkInvoker.java");

        assertTrue(source.contains("targets = \"be.winnetrie.mod.simpleknapping.network.SettingsNetwork\""));
        assertTrue(source.contains("@Invoker(value = \"handleServerPayload\", remap = false)"));
        assertEquals(1, count(source, " static void "));
    }

    private static String readMainSource(String name) throws IOException {
        return Files.readString(Path.of(
                "src", "main", "java", "dev", "sbb", "core", "mixin", name));
    }

    private static int count(String source, String needle) {
        int count = 0;
        int position = 0;
        while ((position = source.indexOf(needle, position)) >= 0) {
            count++;
            position += needle.length();
        }
        return count;
    }
}
