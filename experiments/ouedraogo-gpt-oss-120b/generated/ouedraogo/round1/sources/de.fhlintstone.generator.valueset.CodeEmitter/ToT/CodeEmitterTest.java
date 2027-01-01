package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeSpec;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link CodeEmitter}. The tests focus on the public {@code generate}
 * method, exercising the normal path (valid data → file written) and the error path
 * (unable to write the file → {@link GeneratorException} thrown).
 *
 * <p>Because {@code EnumData} and {@code EnumConstant} are simple POJOs used only as
 * data carriers, they are mocked with Mockito – this complies with the restriction
 * that we must not mock abstract classes or interfaces of the library. All other
 * objects are created via real constructors.</p>
 */
public class CodeEmitterTest {

    /** Temporary directory used for generated source files. */
    private File tempDir;

    /** Instance under test. */
    private CodeEmitter emitter;

    /** Dummy coding class used to satisfy {@code EnumData#getCodingType()} expectations. */
    public static class DummyCoding {
        private final String system;
        private final String code;
        private final String display;

        public DummyCoding(String system, String code, String display) {
            this.system = system;
            this.code = code;
            this.display = display;
        }

        /** Returns {@code true} when both system and code match the supplied values. */
        public boolean is(String system, String code) {
            return this.system.equals(system) && this.code.equals(code);
        }

        @Override
        public String toString() {
            return String.format("DummyCoding[system=%s,code=%s,display=%s]",
                    system, code, display);
        }
    }

    @Before
    public void setUp() throws IOException {
        // Create a fresh temporary directory for each test run.
        tempDir = Files.createTempDirectory("code-emitter-test").toFile();
        emitter = new CodeEmitter();
    }

    @After
    public void tearDown() {
        // Recursively delete the temporary directory.
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Builds a minimal {@link EnumData} mock that returns the values required by
     * {@link CodeEmitter#generate(EnumData)}.
     *
     * @param className   the fully‑qualified name of the enum to be generated
     * @param constants   list of {@link EnumConstant} mocks representing enum values
     * @return a configured {@link EnumData} mock
     */
    private EnumData mockEnumData(ClassName className,
                                  List<EnumConstant> constants) {

        EnumData enumData = Mockito.mock(EnumData.class);

        // Basic metadata required by the emitter
        Mockito.when(enumData.getClassName()).thenReturn(className);
        Mockito.when(enumData.getValueSetName()).thenReturn("TestValueSet");
        Mockito.when(enumData.getValueSetURL()).thenReturn("http://example.org/fhir/ValueSet/Test");
        Mockito.when(enumData.getDescription()).thenReturn(Optional.of("A test value set"));
        Mockito.when(enumData.getCodingType()).thenReturn(ClassName.get(DummyCoding.class));
        Mockito.when(enumData.getOutputPath()).thenReturn(tempDir.getAbsolutePath());

        // The list of enum constants (already sorted by the emitter)
        Mockito.when(enumData.getEnumConstants()).thenReturn(constants);

        return enumData;
    }

    /**
     * Creates a mock {@link EnumConstant} with the supplied attributes.
     */
    private EnumConstant mockEnumConstant(String constantName,
                                           String system,
                                           String code,
                                           Optional<String> display) {

        EnumConstant constant = Mockito.mock(EnumConstant.class);
        Mockito.when(constant.getConstantName()).thenReturn(constantName);
        Mockito.when(constant.getSystem()).thenReturn(system);
        Mockito.when(constant.getCode()).thenReturn(code);
        Mockito.when(constant.getDisplay()).thenReturn(display);
        return constant;
    }

    /**
     * Verifies that a correctly populated {@link EnumData} results in a Java source
     * file that contains the expected enum declaration, constants and generated methods.
     */
    @Test
    public void testGenerateCreatesEnumFile() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – build a tiny value set with two constants.
        // ----------------------------------------------------------------------
        ClassName enumClassName = ClassName.get("com.example.generated", "TestEnum");

        EnumConstant constA = mockEnumConstant(
                "CONST_A",
                "http://example.org/fhir/System",
                "A",
                Optional.of("Alpha"));
        EnumConstant constB = mockEnumConstant(
                "CONST_B",
                "http://example.org/fhir/System",
                "B",
                Optional.empty());

        EnumData enumData = mockEnumData(enumClassName, List.of(constA, constB));

        // ----------------------------------------------------------------------
        // Act – generate the enum source file.
        // ----------------------------------------------------------------------
        emitter.generate(enumData);

        // ----------------------------------------------------------------------
        // Assert – a file was created in the temporary directory with the expected content.
        // ----------------------------------------------------------------------
        File generatedFile = new File(tempDir,
                "com/example/generated/TestEnum.java");
        assertTrue("Generated file should exist", generatedFile.isFile());

        String source = new String(Files.readAllBytes(generatedFile.toPath()));

        // Basic checks – the class name, package and constants must be present.
        assertThat(source, containsString("package com.example.generated;"));
        assertThat(source, containsString("public enum TestEnum"));
        assertThat(source, containsString("CONST_A"));
        assertThat(source, containsString("CONST_B"));

        // Verify that the generated methods contain the expected code strings.
        assertThat(source, containsString("public static TestEnum fromCode"));
        assertThat(source, containsString("case CONST_A: return \"A\""));
        assertThat(source, containsString("case CONST_B: return \"B\""));

        // The toCoding method must reference the dummy coding class.
        assertThat(source, containsString("new DummyCoding"));
    }

    /**
     * Ensures that {@link CodeEmitter#generate(EnumData)} propagates a
     * {@link GeneratorException} when the output directory cannot be written to.
     */
    @Test
    public void testGenerateThrowsGeneratorExceptionWhenWriteFails() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – use a directory that is not writable.
        // ----------------------------------------------------------------------
        File unwritableDir = new File(tempDir, "unwritable");
        assertTrue(unwritableDir.mkdir());
        // Remove write permission (platform‑dependent; best effort).
        unwritableDir.setWritable(false, false);

        ClassName enumClassName = ClassName.get("com.example", "BadEnum");
        EnumConstant constant = mockEnumConstant(
                "ONLY_ONE",
                "http://example.org/system",
                "X",
                Optional.of("Only"));
        EnumData enumData = mockEnumData(enumClassName, Collections.singletonList(constant));

        // Force the emitter to use the non‑writable directory.
        Mockito.when(enumData.getOutputPath()).thenReturn(unwritableDir.getAbsolutePath());

        // ----------------------------------------------------------------------
        // Act & Assert – a GeneratorException must be thrown.
        // ----------------------------------------------------------------------
        try {
            emitter.generate(enumData);
            fail("Expected GeneratorException because the output path is not writable");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(),
                    containsString("Unable to write generated implementation"));
            // The cause should be an IOException.
            assertThat(ex.getCause(), instanceOf(IOException.class));
        } finally {
            // Restore write permission so the temporary directory can be deleted.
            unwritableDir.setWritable(true, false);
        }
    }

    /**
     * Demonstrates that the generated {@code fromCode} method behaves correctly
     * for null, empty and unknown codes by compiling the generated source at runtime
     * and invoking the method via reflection.
     *
     * <p>This test goes beyond the simple file‑creation check and validates the
     * logical branches that {@code CodeEmitter} injects into the enum.</p>
     */
    @Test
    public void testGeneratedFromCodeLogic() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – generate a tiny enum with a single constant.
        // ----------------------------------------------------------------------
        ClassName enumClassName = ClassName.get("com.example.runtime", "RuntimeEnum");

        EnumConstant constant = mockEnumConstant(
                "SINGLE",
                "http://example.org/sys",
                "XYZ",
                Optional.of("Single"));
        EnumData enumData = mockEnumData(enumClassName, Collections.singletonList(constant));

        emitter.generate(enumData);

        // ----------------------------------------------------------------------
        // Compile the generated source in‑memory using the Java compiler API.
        // ----------------------------------------------------------------------
        File sourceFile = new File(tempDir,
                "com/example/runtime/RuntimeEnum.java");
        assertTrue(sourceFile.isFile());

        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        assertNotNull("JDK compiler not available", compiler);

        javax.tools.StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
        Iterable<? extends javax.tools.JavaFileObject> compilationUnits =
                fileManager.getJavaFileObjectsFromFiles(Collections.singletonList(sourceFile));

        // Compile to the same temporary directory (class files will land next to source).
        javax.tools.JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, null, null, null, compilationUnits);
        assertTrue("Compilation failed", task.call());

        // Load the compiled class with a URLClassLoader.
        java.net.URLClassLoader classLoader = java.net.URLClassLoader.newInstance(
                new java.net.URL[]{tempDir.toURI().toURL()});
        Class<?> generatedEnum = Class.forName("com.example.runtime.RuntimeEnum", true, classLoader);

        // ----------------------------------------------------------------------
        // Invoke the generated static fromCode method via reflection.
        // ----------------------------------------------------------------------
        java.lang.reflect.Method fromCode = generatedEnum.getMethod("fromCode", String.class);

        // null → null
        assertNull("null input should return null", fromCode.invoke(null, (Object) null));

        // empty string → null
        assertNull("empty input should return null", fromCode.invoke(null, ""));

        // known code → enum constant
        Object enumInstance = fromCode.invoke(null, "XYZ");
        assertNotNull("Known code should return an enum constant", enumInstance);
        assertEquals("Returned constant should be SINGLE", "SINGLE", enumInstance.toString());

        // unknown code → exception
        try {
            fromCode.invoke(null, "UNKNOWN");
            fail("Expected FHIRException for unknown code");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(org.hl7.fhir.exceptions.FHIRException.class));
        }
    }
}
