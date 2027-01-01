package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeSpec;
import com.palantir.javapoet.TypeSpec.Builder;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link CodeEmitter}. The tests use reflection to invoke the
 * private helper methods and Mockito to provide lightweight stubs for
 * {@link EnumData}, {@link EnumConstant} and {@link ClassName}.
 *
 * The goal is to verify that each private helper correctly mutates the
 * {@link TypeSpec.Builder} that will later be written to a file.
 */
public class CodeEmitterTest {

    /** Helper to obtain a private method by name and make it accessible. */
    private Method getPrivateMethod(String name, Class<?>... paramTypes) throws Exception {
        Method m = CodeEmitter.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m;
    }

    /** Creates a mock {@link ClassName} that behaves like a real one for the needed calls. */
    private ClassName mockClassName(String packageName, String simpleName) {
        ClassName cn = Mockito.mock(ClassName.class);
        Mockito.when(cn.packageName()).thenReturn(packageName);
        Mockito.when(cn.simpleName()).thenReturn(simpleName);
        Mockito.when(cn.canonicalName()).thenReturn(packageName + "." + simpleName);
        // The enumBuilder(ClassName) overload expects a ClassName that implements
        // com.palantir.javapoet.ClassName; the mock works because the method only
        // reads the name via toString() for the generated code.
        Mockito.when(cn.toString()).thenReturn(packageName + "." + simpleName);
        return cn;
    }

    /** Creates a mock {@link EnumConstant} with the supplied data. */
    private EnumConstant mockEnumConstant(String constantName,
                                            String code,
                                            String system,
                                            String display) {
        EnumConstant ec = Mockito.mock(EnumConstant.class);
        Mockito.when(ec.getConstantName()).thenReturn(constantName);
        Mockito.when(ec.getCode()).thenReturn(code);
        Mockito.when(ec.getSystem()).thenReturn(system);
        // getDisplay returns Optional<String>
        Mockito.when(ec.getDisplay()).thenReturn(java.util.Optional.ofNullable(display));
        return ec;
    }

    /** Creates a mock {@link EnumData} that supplies the minimal information required by the emitter. */
    private EnumData mockEnumData(ClassName className,
                                  String valueSetName,
                                  String valueSetURL,
                                  String outputPath,
                                  ClassName codingType,
                                  List<EnumConstant> constants,
                                  java.util.Optional<String> description) {
        EnumData ed = Mockito.mock(EnumData.class);
        Mockito.when(ed.getClassName()).thenReturn(className);
        Mockito.when(ed.getValueSetName()).thenReturn(valueSetName);
        Mockito.when(ed.getValueSetURL()).thenReturn(valueSetURL);
        Mockito.when(ed.getOutputPath()).thenReturn(outputPath);
        Mockito.when(ed.getCodingType()).thenReturn(codingType);
        Mockito.when(ed.getEnumConstants()).thenReturn(constants);
        Mockito.when(ed.getDescription()).thenReturn(description);
        return ed;
    }

    @Test
    public void testInitializeBuilderAddsGeneratedAnnotationAndJavadoc() throws Exception {
        CodeEmitter emitter = new CodeEmitter();

        ClassName cn = mockClassName("com.example", "MyEnum");
        EnumData enumData = mockEnumData(cn,
                "TestValueSet",
                "http://example.org/ValueSet/Test",
                "targetDir",
                cn, // coding type is irrelevant for this test
                new ArrayList<>(),
                java.util.Optional.of("A description"));

        Method initBuilder = getPrivateMethod("initializeBuilder", EnumData.class);
        Builder builder = (Builder) initBuilder.invoke(emitter, enumData);

        // Verify that the builder has a @Generated annotation
        List<AnnotationSpec> annotations = builder.build().annotationSpecs;
        assertThat(annotations, hasSize(greaterThanOrEqualTo(1)));
        boolean hasGenerated = annotations.stream()
                .anyMatch(a -> a.type.equals(Generated.class));
        assertTrue("Builder should contain @Generated annotation", hasGenerated);

        // Verify Javadoc contains the value set name and description
        String javadoc = builder.build().javadoc.toString();
        assertThat(javadoc, containsString("TestValueSet"));
        assertThat(javadoc, containsString("A description"));
    }

    @Test
    public void testAddConstantsAddsEnumConstants() throws Exception {
        CodeEmitter emitter = new CodeEmitter();

        // Prepare two constants
        EnumConstant c1 = mockEnumConstant("FIRST", "code1", "system1", "Display1");
        EnumConstant c2 = mockEnumConstant("SECOND", "code2", "system2", "Display2");
        List<EnumConstant> constants = List.of(c1, c2);

        // Builder for a dummy enum
        Builder builder = TypeSpec.enumBuilder("DummyEnum").addModifiers(javax.lang.model.element.Modifier.PUBLIC).build().toBuilder();

        Method addConstants = getPrivateMethod("addConstants", Builder.class, List.class);
        addConstants.invoke(emitter, builder, constants);

        // After adding, the enum should contain two constants
        TypeSpec spec = builder.build();
        assertThat(spec.enumConstants, hasSize(2));
        assertThat(spec.enumConstants.keySet(), containsInAnyOrder("FIRST", "SECOND"));
    }

    @Test
    public void testGenerateMethodFromCodeAddsMethod() throws Exception {
        CodeEmitter emitter = new CodeEmitter();

        // Mock EnumData required for method signature
        ClassName enumClass = mockClassName("com.example", "MyEnum");
        EnumData enumData = mockEnumData(enumClass,
                "TestVS",
                "http://example.org/VS",
                "targetDir",
                enumClass,
                new ArrayList<>(),
                java.util.Optional.empty());

        // Two constants for the switch logic
        EnumConstant c1 = mockEnumConstant("ALPHA", "A", "sys", "Alpha");
        EnumConstant c2 = mockEnumConstant("BETA", "B", "sys", "Beta");
        List<EnumConstant> sortedConstants = List.of(c1, c2);

        Builder builder = TypeSpec.enumBuilder(enumClass).addModifiers(javax.lang.model.element.Modifier.PUBLIC).build().toBuilder();

        Method genFromCode = getPrivateMethod("generateMethodFromCode", Builder.class, EnumData.class, List.class);
        genFromCode.invoke(emitter, builder, enumData, sortedConstants);

        // Verify the method exists
        boolean hasMethod = builder.build().methodSpecs.stream()
                .anyMatch(m -> m.name.equals("fromCode"));
        assertTrue("Enum should contain a fromCode method", hasMethod);
    }

    @Test
    public void testWriteEnumToFileCreatesFile() throws Exception {
        CodeEmitter emitter = new CodeEmitter();

        // Use a temporary directory as output path
        File tempDir = Files.createTempDirectory("codeemitter-test").toFile();
        tempDir.deleteOnExit();
        String outputPath = tempDir.getAbsolutePath();

        // Mock EnumData with minimal data
        ClassName enumClass = mockClassName("com.example", "GeneratedEnum");
        EnumData enumData = mockEnumData(enumClass,
                "VS",
                "http://example.org/vs",
                outputPath,
                enumClass,
                new ArrayList<>(),
                java.util.Optional.empty());

        // Empty builder (no constants)
        Builder builder = TypeSpec.enumBuilder(enumClass).addModifiers(javax.lang.model.element.Modifier.PUBLIC).build().toBuilder();

        Method writeMethod = getPrivateMethod("writeEnumToFile", Builder.class, EnumData.class);
        // Should not throw
        writeMethod.invoke(emitter, builder, enumData);

        // Verify a .java file has been written
        File generatedFile = new File(outputPath, "com/example/GeneratedEnum.java");
        assertTrue("Generated Java file should exist", generatedFile.isFile());
        // Basic sanity: file should contain the enum name
        String content = Files.readString(generatedFile.toPath());
        assertThat(content, containsString("enum GeneratedEnum"));
    }

    @Test
    public void testWriteEnumToFileHandlesIOException() throws Exception {
        CodeEmitter emitter = new CodeEmitter();

        // Create a path that points to a file (not a directory) to force IOException
        File tempFile = Files.createTempFile("notadir", ".txt").toFile();
        tempFile.deleteOnExit();
        String badPath = tempFile.getAbsolutePath();

        ClassName enumClass = mockClassName("com.example", "BadEnum");
        EnumData enumData = mockEnumData(enumClass,
                "VS",
                "http://example.org/vs",
                badPath, // not a directory
                enumClass,
                new ArrayList<>(),
                java.util.Optional.empty());

        Builder builder = TypeSpec.enumBuilder(enumClass).addModifiers(javax.lang.model.element.Modifier.PUBLIC).build().toBuilder();

        Method writeMethod = getPrivateMethod("writeEnumToFile", Builder.class, EnumData.class);
        try {
            writeMethod.invoke(emitter, builder, enumData);
            fail("Expected GeneratorException due to IOException");
        } catch (java.lang.reflect.InvocationTargetException ex) {
            assertTrue(ex.getCause() instanceof GeneratorException);
            assertThat(ex.getCause().getMessage(),
                    containsString("Unable to write generated implementation"));
        }
    }
}
