package io.github.joelyeen.mekanismfabric.compat.fml.scan;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/** The annotations found in one mod, read straight from its class files with ASM. */
public final class ModFileScanData {

    /** Only annotations whose descriptor starts with this are kept, to keep scanning cheap. */
    private static final String ANNOTATION_PREFIX = "Lmekanism/";

    /**
     * @param memberName the field name, the method name plus descriptor, or the class name for a type annotation
     */
    public record AnnotationData(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {
    }

    private final List<AnnotationData> annotations = new ArrayList<>();
    private final IModFileInfo info;

    private ModFileScanData(IModFileInfo info) {
        this.info = info;
    }

    public List<AnnotationData> getAnnotations() {
        return annotations;
    }

    public List<IModFileInfo> getIModInfoData() {
        return List.of(info);
    }

    public static ModFileScanData scan(ModContainer container) {
        ModFileScanData data = new ModFileScanData(new IModFileInfo(container.getMetadata().getId()));
        for (Path root : container.getRootPaths()) {
            try (Stream<Path> files = Files.walk(root)) {
                files.filter(path -> path.toString().endsWith(".class")).forEach(path -> data.scanClass(path));
            } catch (IOException e) {
                throw new IllegalStateException("Failed to scan " + root, e);
            }
        }
        return data;
    }

    private void scanClass(Path path) {
        try (InputStream stream = Files.newInputStream(path)) {
            new ClassReader(stream).accept(new ClassVisitor(Opcodes.ASM9) {
                private Type clazz;

                @Override
                public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                    clazz = Type.getObjectType(name);
                }

                @Override
                public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                    return annotation(descriptor, ElementType.TYPE, clazz, clazz.getClassName());
                }

                @Override
                public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                    return new FieldVisitor(Opcodes.ASM9) {
                        @Override
                        public AnnotationVisitor visitAnnotation(String annotationDescriptor, boolean visible) {
                            return annotation(annotationDescriptor, ElementType.FIELD, clazz, name);
                        }
                    };
                }

                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override
                        public AnnotationVisitor visitAnnotation(String annotationDescriptor, boolean visible) {
                            return annotation(annotationDescriptor, ElementType.METHOD, clazz, name + descriptor);
                        }
                    };
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }

    private AnnotationVisitor annotation(String descriptor, ElementType target, Type clazz, String member) {
        if (!descriptor.startsWith(ANNOTATION_PREFIX)) {
            return null;
        }
        Map<String, Object> values = new LinkedHashMap<>();
        annotations.add(new AnnotationData(Type.getType(descriptor), target, clazz, member, values));
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override
            public void visit(String name, Object value) {
                values.put(name, value);
            }

            @Override
            public void visitEnum(String name, String enumDescriptor, String value) {
                values.put(name, new ModAnnotation.EnumHolder(enumDescriptor, value));
            }

            @Override
            public AnnotationVisitor visitArray(String name) {
                List<Object> list = new ArrayList<>();
                values.put(name, list);
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override
                    public void visit(String ignored, Object value) {
                        list.add(value);
                    }

                    @Override
                    public void visitEnum(String ignored, String enumDescriptor, String value) {
                        list.add(new ModAnnotation.EnumHolder(enumDescriptor, value));
                    }
                };
            }
        };
    }
}
