package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class CodeEmitterTest {

    /** Simple stand‑in for the FHIR Coding class used by the generator. */
    public static class DummyCoding {
        private final String system;
        private final String code;
        private final String display;

        public DummyCoding(String system, String code, String display) {
            this.system = system;
            this.code = code;
            this.display = display;
        }

        /** Returns true when both system and code match the supplied arguments. */
        public boolean is(String sys, String cod) {
            return system.equals(sys) && code.equals(cod);
        }

        @Override
        public String toString() {
            return String.format("DummyCoding[system=%s, code=%s, display=%s]",
                    system, code, display);
        }
    }

    /**
     * Verifies that {@link CodeEmitter#generate(EnumData)} creates a Java source file
     * containing the expected enum declaration, constants, and generated methods.
     */
    @Test
    public void testGenerateCreatesFileWithExpectedContent() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – temporary output directory and mock model objects
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("codeemitter-test");
        Path outputFile = tempDir.resolve("MyEnum.java");
        String outputPath = outputFile.toString();

        // ClassName for the enum that will be generated
        ClassName enumClassName = ClassName.get("com.example", "MyEnum");
        // ClassName for the dummy Coding type used in the generated code
        ClassName codingClassName = ClassName.get("com.example", "DummyCoding");

        // Mock EnumData – only the methods accessed by CodeEmitter are stubbed
        EnumData enumData = mock(EnumData.class);
        when(enumData.getClassName()).thenReturn(enumClassName);
        when(enumData.getValueSetName()).thenReturn("TestValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://example.org/valueset");
        when(enumData.getDescription()).thenReturn(Optional.empty());
        when(enumData.getOutputPath()).thenReturn(outputPath);
        when(enumData.getCodingType()).thenReturn(codingClassName);

        // Two constants – deliberately supplied in reverse alphabetical order
        EnumConstant constantTwo = mock(EnumConstant.class);
        when(constantTwo.getConstantName()).thenReturn("TWO");
        when(constantTwo.getCode()).thenReturn("2");
        when(constantTwo.getSystem()).thenReturn("sys");
        when(constantTwo.getDisplay()).thenReturn(Optional.empty());

        EnumConstant constantOne = mock(EnumConstant.class);
        when(constantOne.getConstantName()).thenReturn("ONE");
        when(constantOne.getCode()).thenReturn("1");
        when(constantOne.getSystem()).thenReturn("sys");
        when(constantOne.getDisplay()).thenReturn(Optional.of("One"));

        // The generator sorts the constants by name, so we feed them unsorted
        when(enumData.getEnumConstants()).thenReturn(List.of(constantTwo, constantOne));

        CodeEmitter emitter = new CodeEmitter();

        // -----------------------------------------------------------------
        // Act – generate the enum source file
        // -----------------------------------------------------------------
        emitter.generate(enumData);

        // -----------------------------------------------------------------
        // Assert – the file exists and contains expected fragments
        // -----------------------------------------------------------------
        assertTrue("Generated file should exist", Files.isRegularFile(outputFile));

        String source = Files.readString(outputFile);

        // basic structural checks
        assertThat(source, containsString("public enum MyEnum"));
        assertThat(source, containsString("ONE"));
        assertThat(source, containsString("TWO"));

        // constants must be sorted alphabetically (ONE before TWO)
        int idxOne = source.indexOf("ONE");
        int idxTwo = source.indexOf("TWO");
        assertTrue("Enum constant ONE should appear before TWO in the source", idxOne < idxTwo);

        // verify that the generated fromCode method contains the expected if‑blocks
        assertThat(source, containsString("if (\"1\".equals(codeString))"));
        assertThat(source, containsString("return ONE"));
        assertThat(source, containsString("if (\"2\".equals(codeString))"));
        assertThat(source, containsString("return TWO"));

        // verify that the toCode method contains the expected case statements
        assertThat(source, containsString("case ONE: return \"1\""));
        assertThat(source, containsString("case TWO: return \"2\""));

        // verify that the toCoding method creates a DummyCoding instance with the right arguments
        assertThat(source, containsString(
                "case ONE: return new DummyCoding(\"sys\", \"1\", \"One\")"));
        assertThat(source, containsString(
                "case TWO: return new DummyCoding(\"sys\", \"2\", \"?\")"));
    }

    /**
     * Ensures that a {@link GeneratorException} is thrown when the generator cannot write
     * the generated source file (simulated by supplying a path that points to an existing regular file).
     */
    @Test
    public void testGenerateThrowsGeneratorExceptionOnIOException() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a regular file and use its path as the "output directory"
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("codeemitter-bad", ".txt");
        String badOutputPath = tempFile.toString(); // JavaFile.writeTo expects a directory

        ClassName enumClassName = ClassName.get("com.example", "BadEnum");
        ClassName codingClassName = ClassName.get("com.example", "DummyCoding");

        EnumData enumData = mock(EnumData.class);
        when(enumData.getClassName()).thenReturn(enumClassName);
        when(enumData.getValueSetName()).thenReturn("BadValueSet");
        when(enumData.getValueSetURL()).thenReturn("http://example.org/bad");
        when(enumData.getDescription()).thenReturn(Optional.empty());
        when(enumData.getOutputPath()).thenReturn(badOutputPath);
        when(enumData.getCodingType()).thenReturn(codingClassName);
        when(enumData.getEnumConstants()).thenReturn(List.of()); // no constants needed

        CodeEmitter emitter = new CodeEmitter();

        // -----------------------------------------------------------------
        // Act & Assert – generate should wrap the IOException in GeneratorException
        // -----------------------------------------------------------------
        try {
            emitter.generate(enumData);
            fail("Expected GeneratorException to be thrown because the output path is not a directory");
        } catch (GeneratorException ex) {
            // Verify that the cause is an IOException
            assertThat(ex.getCause(), instanceOf(IOException.class));
            // The message should contain the canonical name of the enum and the bad path
            assertThat(ex.getMessage(), containsString("BadEnum"));
            assertThat(ex.getMessage(), containsString(badOutputPath));
        }
    }
}
