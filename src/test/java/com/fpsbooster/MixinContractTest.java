package com.fpsbooster;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Inspect bytecode without initializing Minecraft or requiring a graphics device. */
class MixinContractTest {
    private static final List<String> MIXINS = List.of("HudMixin", "MinecraftMixin",
            "EntityRenderDispatcherMixin", "BlockEntityRenderDispatcherMixin",
            "ParticleManagerMixin", "DebugScreenOverlayMixin");

    private static ClassNode read(String name) throws IOException {
        try (var stream = MixinContractTest.class.getResourceAsStream("/" + name + ".class")) {
            assertNotNull(stream, "Missing class: " + name);
            var node = new ClassNode();
            new ClassReader(stream).accept(node, ClassReader.SKIP_CODE);
            return node;
        }
    }

    private static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        var all = new ArrayList<AnnotationNode>();
        if (visible != null) all.addAll(visible);
        if (invisible != null) all.addAll(invisible);
        return all;
    }

    private static Object value(AnnotationNode annotation, String key) {
        for (int i = 0; i < annotation.values.size(); i += 2) {
            if (key.equals(annotation.values.get(i))) return annotation.values.get(i + 1);
        }
        throw new AssertionError("Missing annotation value: " + key);
    }

    @Test void everyInjectionMatchesTheActualMinecraftMethodArguments() throws IOException {
        for (String name : MIXINS) {
            var mixin = read("com/fpsbooster/mixin/" + name);
            var annotation = annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations).stream()
                    .filter(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;"))
                    .findFirst().orElseThrow();
            var targets = (List<?>) value(annotation, "value");
            var target = read(((Type) targets.getFirst()).getInternalName());
            int checked = 0;
            for (var handler : mixin.methods) {
                for (var inject : annotations(handler.visibleAnnotations, handler.invisibleAnnotations)) {
                    if (!inject.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")) continue;
                    var methods = (List<?>) value(inject, "method");
                    var args = new ArrayList<>(List.of(Type.getArgumentTypes(handler.desc)));
                    Type callback = args.removeLast();
                    assertTrue(callback.getClassName().startsWith("org.spongepowered.asm.mixin.injection.callback.CallbackInfo"));
                    for (var method : methods) {
                        String selector = (String) method;
                        var matches = target.methods.stream().filter(m ->
                                (m.name.equals(selector) || (m.name + m.desc).equals(selector))
                                && List.of(Type.getArgumentTypes(m.desc)).equals(args)).toList();
                        assertEquals(1, matches.size(), name + ": no unique compatible target " + selector);
                        assertEquals(Type.getReturnType(matches.getFirst().desc).getSort() == Type.VOID,
                                callback.getClassName().endsWith(".CallbackInfo"), name + ": callback return mismatch");
                        checked++;
                    }
                }
            }
            assertTrue(checked > 0, name + ": no injection was checked");
            for (var field : mixin.fields) {
                boolean shadow = annotations(field.visibleAnnotations, field.invisibleAnnotations).stream()
                        .anyMatch(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/Shadow;"));
                if (shadow) assertTrue(target.fields.stream().anyMatch(f -> f.name.equals(field.name)
                        && f.desc.equals(field.desc)), name + ": shadow field mismatch " + field.name);
            }
        }
    }
}
