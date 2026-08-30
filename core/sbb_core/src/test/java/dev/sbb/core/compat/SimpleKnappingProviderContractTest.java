package dev.sbb.core.compat;

import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleKnappingProviderContractTest {
    private static final long EXACT_PROVIDER_SIZE = 199_550L;
    private static final String EXACT_PROVIDER_SHA256 =
            "9e59e9532bc6e7cb5c4f5b5d39be9a15c6d81e6351a4f74ae6b0f3918446c9da";
    private static final String NETWORK_PACKAGE =
            "be/winnetrie/mod/simpleknapping/network/";

    @Test
    void compileAndTestClasspathUseTheExactAdmittedProviderJar() throws Exception {
        URL resource = providerResource("RecipeEditorNetwork.class");
        assertEquals("jar", resource.getProtocol());
        Path jar = Path.of(((JarURLConnection) resource.openConnection())
                .getJarFileURL().toURI());

        assertEquals(EXACT_PROVIDER_SIZE, Files.size(jar));
        assertEquals(EXACT_PROVIDER_SHA256, sha256(jar));
    }

    @Test
    void exactProviderExposesTheExpectedRegistrationEntryPointAndVersion() throws Exception {
        ClassContract contract = inspect("RecipeEditorNetwork.class");

        contract.assertMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "registerPayloads",
                "(Lnet/neoforged/neoforge/network/event/RegisterPayloadHandlersEvent;)V");
        assertEquals("recipe_editor_5", contract.constantField("NETWORK_VERSION"));
    }

    @Test
    void exactProviderRetainsAllThreeServerHandlersAndRegistrationHelpers() throws Exception {
        assertPrivateStaticHandler("RecipeEditorNetwork.class", "RecipeEditorPayload");
        assertPrivateStaticHandler("SettingsNetwork.class", "SettingsPayload");
        assertPrivateStaticHandler("RecipeGuideNetwork.class", "RecipeGuidePayload");

        assertPackageStaticRegistration("SettingsNetwork.class");
        assertPackageStaticRegistration("RecipeGuideNetwork.class");
    }

    @Test
    void exactProviderPayloadIdsMatchTheAdapterContractInRegistrationOrder() throws Exception {
        assertEquals(SimpleKnappingNetworkContract.PAYLOAD_IDS, List.of(
                payloadId("RecipeEditorPayload.class", "recipe_editor"),
                payloadId("SettingsPayload.class", "settings"),
                payloadId("RecipeGuidePayload.class", "recipe_guide")));
    }

    private static void assertPrivateStaticHandler(
            String classFile, String payloadClass) throws Exception {
        inspect(classFile).assertMethod(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC,
                "handleServerPayload",
                "(L" + NETWORK_PACKAGE + payloadClass
                        + ";Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V");
    }

    private static void assertPackageStaticRegistration(String classFile) throws Exception {
        inspect(classFile).assertMethod(
                Opcodes.ACC_STATIC,
                "register",
                "(Lnet/neoforged/neoforge/network/registration/PayloadRegistrar;)V");
    }

    private static String payloadId(String classFile, String path) throws Exception {
        ClassContract contract = inspect(classFile);
        assertTrue(contract.loadedStrings.contains("simpleknapping"));
        assertTrue(contract.loadedStrings.contains(path));
        return "simpleknapping:" + path;
    }

    private static ClassContract inspect(String classFile) throws IOException {
        URL resource = providerResource(classFile);
        try (var input = resource.openStream()) {
            ClassContract contract = new ClassContract();
            new ClassReader(input).accept(contract, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return contract;
        }
    }

    private static URL providerResource(String classFile) {
        URL resource = SimpleKnappingProviderContractTest.class.getClassLoader()
                .getResource(NETWORK_PACKAGE + classFile);
        assertNotNull(resource, "exact Simple Knapping provider must be on the test classpath");
        return resource;
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                digest.update(buffer, 0, read);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private record MethodContract(int access, String name, String descriptor) {
    }

    private static final class ClassContract extends ClassVisitor {
        private final List<MethodContract> methods = new ArrayList<>();
        private final List<String> loadedStrings = new ArrayList<>();
        private final java.util.Map<String, Object> constantFields = new java.util.HashMap<>();

        private ClassContract() {
            super(Opcodes.ASM9);
        }

        @Override
        public FieldVisitor visitField(
                int access, String name, String descriptor, String signature, Object value) {
            if (value != null) {
                constantFields.put(name, value);
            }
            return null;
        }

        @Override
        public MethodVisitor visitMethod(
                int access, String name, String descriptor, String signature, String[] exceptions) {
            methods.add(new MethodContract(access, name, descriptor));
            return new MethodVisitor(Opcodes.ASM9) {
                @Override
                public void visitLdcInsn(Object value) {
                    if (value instanceof String text) {
                        loadedStrings.add(text);
                    }
                }
            };
        }

        private Object constantField(String name) {
            return constantFields.get(name);
        }

        private void assertMethod(int exactVisibilityAndStaticAccess, String name, String descriptor) {
            int mask = Opcodes.ACC_PUBLIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_STATIC;
            MethodContract method = methods.stream()
                    .filter(candidate -> candidate.name.equals(name)
                            && candidate.descriptor.equals(descriptor))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "missing provider method " + name + descriptor));
            assertEquals(exactVisibilityAndStaticAccess, method.access & mask);
        }
    }
}
