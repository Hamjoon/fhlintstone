package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link CodeEmitter}.
 *
 * The tests focus on the public {@code generate} method because all other
 * members are private implementation details.  The test builds a minimal
 * {@link EnumData} / {@link EnumConstant} model using Mockito, invokes the
 * generator and then inspects the generated Java source file.
 *
 * Edge‑cases covered:
 * <ul>
 *   <li>normal generation with a single constant</li>
 *   <li>generation when the enum has no constants</li>
 *   <li>wrapping of an {@link IOException} into a {@link GeneratorException}</li>
 * </ul>
 */
public class CodeEmitterTest {

    /** Temporary folder used for the generated source files. */
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Simple stand‑in for the FHIR {@code Coding} type used by the generator.
     * It only implements the methods that the generated code would call.
     */
    public static class DummyCoding {
        private final String system;
        private final String code;
        private final String display;

        public DummyCoding(String system, String code, String display) {
            this.system = system;
            this.code = code;
            this.display = display;
        }

        /** Mimics {@code Coding.is(String system, String code)} used in the generator. */
        public boolean is(String sys, String cd) {
            return this.system.equals(sys) && this.code.equals(cd);
        }

        // getters are not required for the tests but make debugging easier
        public String getSystem() { return system; }
        public String getCode()   { return code; }
        public String getDisplay(){ return display; }
    }

    /**
     * Helper that creates a mocked {@link EnumData} containing the supplied
     * constants and configuration.
     */
    private EnumData mockEnumData(String pkg, String enumName,
                                  String valueSetName, String valueSetUrl,
                                  Optional<String> description,
                                  List<EnumConstant> constants,
                                  File outputPath) {

        EnumData enumData = Mockito.mock(EnumData.class);
        ClassName className = ClassName.get(pkg, enumName);

        Mockito.when(enumData.getClassName()).thenReturn(className);
        Mockito.when(enumData.getValueSetName()).thenReturn(valueSetName);
        Mockito.when(enumData.getValueSetURL()).thenReturn(valueSetUrl);
        Mockito.when(enumData.getDescription()).thenReturn(description);
        Mockito.when(enumData.getEnumConstants()).thenReturn(constants);
        Mockito.when(enumData.getCodingType()).thenReturn(DummyCoding.class);
        Mockito.when(enumData.getOutputPath()).thenReturn(outputPath.getAbsolutePath());

        return enumData;
    }

    /**
     * Helper that creates a mocked {@link EnumConstant} with the supplied
     * attributes.
     */
    private EnumConstant mockEnumConstant(String constantName,
                                           String code,
                                           String system,
                                           Optional<String> display) {
        EnumConstant constant = Mockito.mock(EnumConstant.class);
        Mockito.when(constant.getConstantName()).thenReturn(constantName);
        Mockito.when(constant.getCode()).thenReturn(code);
        Mockito.when(constant.getSystem()).thenReturn(system);
        Mockito.when(constant.getDisplay()).thenReturn(display);
        return constant;
    }

    /** --------------------------------------------------------------
     *  Test that a normal enum with a single constant is written correctly.
     *  -------------------------------------------------------------- */
    @Test
    public void testGenerateCreatesFileWithConstant() throws Exception {
        // ----- arrange -------------------------------------------------
        File outputDir = tempFolder.newFolder("generated");
        EnumConstant constA = mockEnumConstant(
                "CONST_A", "a", "http://example.org", Optional.of("Display A"));
        EnumData enumData = mockEnumData(
                "com.example", "TestEnum",
                "TestValueSet", "http://example.org/ValueSet",
                Optional.of("Test description"),
                List.of(constA),
                outputDir);

        CodeEmitter emitter = new CodeEmitter();

        // ----- act ----------------------------------------------------
        emitter.generate(enumData);

        // ----- assert -------------------------------------------------
        File generatedFile = new File(outputDir,
                "com/example/TestEnum.java");
        assertTrue("Generated file should exist", generatedFile.isFile());

        String source = Files.readString(generatedFile.toPath());

        // basic structural checks
        assertThat(source, containsString("public enum TestEnum"));
        assertThat(source, containsString("CONST_A"));
        assertThat(source, containsString("\"a\""));
        assertThat(source, containsString("Display A"));
        assertThat(source, containsString("Test description"));
        // the generated methods must be present
        assertThat(source, containsString("public static TestEnum fromCode"));
        assertThat(source, containsString("public String toCode()"));
        assertThat(source, containsString("public static TestEnum fromCoding"));
        assertThat(source, containsString("public DummyCoding toCoding()"));
    }

    /** --------------------------------------------------------------
     *  Test generation when the enum contains no constants.
     *  -------------------------------------------------------------- */
    @Test
    public void testGenerateWithEmptyConstants() throws Exception {
        // ----- arrange -------------------------------------------------
        File outputDir = tempFolder.newFolder("empty");
        EnumData enumData = mockEnumData(
                "org.sample", "EmptyEnum",
                "EmptyValueSet", "http://example.org/Empty",
                Optional.empty(),
                Collections.emptyList(),
                outputDir);

        CodeEmitter emitter = new CodeEmitter();

        // ----- act ----------------------------------------------------
        emitter.generate(enumData);

        // ----- assert -------------------------------------------------
        File generatedFile = new File(outputDir,
                "org/sample/EmptyEnum.java");
        assertTrue(generatedFile.isFile());

        String source = Files.readString(generatedFile.toPath());
        assertThat(source, containsString("public enum EmptyEnum"));
        // No enum constants should be present – the enum body will start directly
        // with the generated methods (the first non‑whitespace character after the
        // opening brace should be a method declaration).
        assertThat(source, not(containsString("CONST_")));
        // still contains the generated methods
        assertThat(source, containsString("public static EmptyEnum fromCode"));
    }

    /** --------------------------------------------------------------
     *  Test that an {@link IOException} while writing the file is wrapped
     *  into a {@link GeneratorException}.
     *  -------------------------------------------------------------- */
    @Test(expected = GeneratorException.class)
    public void testGenerateIOExceptionIsWrapped() throws Exception {
        // ----- arrange -------------------------------------------------
        // Create a *file* (not a directory) and pass its path as the output path.
        // JavaPoet will try to treat it as a directory and therefore throw IOException.
        File notADirectory = tempFolder.newFile("not-a-dir");
        EnumConstant constB = mockEnumConstant(
                "CONST_B", "b", "http://example.org", Optional.of("Display B"));
        EnumData enumData = mockEnumData(
                "bad.pkg", "BadEnum",
                "BadValueSet", "http://example.org/Bad",
                Optional.empty(),
                List.of(constB),
                notADirectory); // <-- invalid output path

        CodeEmitter emitter = new CodeEmitter();

        // ----- act ----------------------------------------------------
        emitter.generate(enumData); // should throw GeneratorException
    }
}
