package de.fhlintstone.generator.valueset;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link CodeEmitter}.
 *
 * <p>Only the public surface of the class is exercised:
 * <ul>
 *   <li>{@code public CodeEmitter()}</li>
 *   <li>{@code public void generate(EnumData) throws GeneratorException}</li>
 * </ul>
 * All private emitters ({@code initializeBuilder}, {@code addConstants},
 * {@code generateMethodFromCode}, {@code generateMethodToCode}, {@code generateMethodFromCoding},
 * {@code generateMethodToCoding}, {@code generateMethodGetSystem}, {@code generateMethodGetDisplay},
 * {@code writeEnumToFile}) are covered indirectly through {@code generate(...)} and by asserting on
 * the emitted Java source.
 */
public class CodeEmitterTest {

    private static final String GENERATED_PACKAGE = "de.fhlintstone.generated";
    private static final String VALUE_SET_NAME = "Administrative Gender";
    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/administrative-gender";

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private CodeEmitter codeEmitter;

    @Before
    public void setUp() {
        codeEmitter = new CodeEmitter();
    }

    // ---------------------------------------------------------------------------------------------
    // Fixtures
    // ---------------------------------------------------------------------------------------------

    /**
     * Builds an {@link EnumConstant} test double. The published API exposes no constructor for
     * {@code EnumConstant}, therefore a Mockito double is the only viable fixture.
     */
    private static EnumConstant enumConstant(
            String constantName, String code, String system, Optional<String> display) {
        EnumConstant constant = mock(EnumConstant.class);
        Mockito.when(constant.getConstantName()).thenReturn(constantName);
        Mockito.when(constant.getCode()).thenReturn(code);
        Mockito.when(constant.getSystem()).thenReturn(system);
        Mockito.doReturn(display).when(constant).getDisplay();
        return constant;
    }

    /**
     * Builds an {@link EnumData} test double. Again no public constructor/factory is published, so a
     * Mockito double is used; every stubbed accessor is one that {@code CodeEmitter} itself calls.
     */
    private static EnumData enumData(
            String packageName, String simpleName, String outputPath, List<EnumConstant> constants) {
        EnumData data = mock(EnumData.class);
        Mockito.doReturn(ClassName.get(packageName, simpleName)).when(data).getClassName();
        Mockito.doReturn(VALUE_SET_NAME).when(data).getValueSetName();
        Mockito.doReturn(VALUE_SET_URL).when(data).getValueSetURL();
        Mockito.doReturn(Optional.empty()).when(data).getDescription();
        Mockito.doReturn(constants).when(data).getEnumConstants();
        Mockito.doReturn(ClassName.get("org.hl7.fhir.r4.model", "Coding")).when(data).getCodingType();
        Mockito.doReturn(outputPath).when(data).getOutputPath();
        return data;
    }

    private String readGeneratedSource(File outputDirectory, String packageName, String simpleName)
            throws IOException {
        File generated = new File(outputDirectory, packageName.replace('.', '/') + "/" + simpleName + ".java");
        assertTrue("Generated source file must exist: " + generated, generated.isFile());
        return Files.readString(generated.toPath());
    }

    // ---------------------------------------------------------------------------------------------
    // Basic functionality
    // ---------------------------------------------------------------------------------------------

    /** Public constructor: produces a usable emitter bound to the {@link ICodeEmitter} contract. */
    @Test
    public void constructorCreatesEmittingInstance() {
        CodeEmitter emitter = new CodeEmitter();

        assertNotNull("CodeEmitter instance must be created", emitter);
        assertTrue("CodeEmitter must be an ICodeEmitter", emitter instanceof ICodeEmitter);
    }

    /** Public generate(): happy path - a complete enum source is written to the output directory. */
    @Test
    public void generateWritesEnumSourceWithAllAccessors() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("sources");
        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "AdministrativeGender",
                outputDirectory.getAbsolutePath(),
                List.of(
                        enumConstant("FEMALE", "female", CODE_SYSTEM, Optional.of("Female")),
                        enumConstant("MALE", "male", CODE_SYSTEM, Optional.of("Male"))));

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "AdministrativeGender");

        // type declaration + provenance annotation + class javadoc
        assertThat(source, containsString("public enum AdministrativeGender"));
        assertThat(source, containsString("@Generated("));
        assertThat(source, containsString("fhlintstone"));
        assertThat(source, containsString("Representation of the HL7 FHIR ValueSet " + VALUE_SET_NAME + "."));
        assertThat(source, containsString(VALUE_SET_URL));

        // generated accessors
        assertThat(source, containsString("static AdministrativeGender fromCode(String codeString"));
        assertThat(source, containsString("throws FHIRException"));
        assertThat(source, containsString("public String toCode()"));
        assertThat(source, containsString("fromCoding(Coding coding"));
        assertThat(source, containsString("public Coding toCoding()"));
        assertThat(source, containsString("public String getSystem()"));
        assertThat(source, containsString("public String getDisplay()"));

        // constants and their payload
        assertThat(source, containsString("MALE"));
        assertThat(source, containsString("FEMALE"));
        assertThat(source, containsString("\"male\""));
        assertThat(source, containsString("\"female\""));
        assertThat(source, containsString("\"Male\""));
        assertThat(source, containsString("\"Female\""));
        assertThat(source, containsString(CODE_SYSTEM));

        // defensive branches of the generated code
        assertThat(source, containsString("return null;"));
        assertThat(source, containsString("throw new FHIRException"));
        assertThat(source, containsString("Unexpected enum value"));
    }

    // ---------------------------------------------------------------------------------------------
    // Edge cases
    // ---------------------------------------------------------------------------------------------

    /** Constants are ordered by {@code getConstantName()}, independent of the input order. */
    @Test
    public void generateSortsConstantsAlphabetically() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("sorted");
        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "SortedEnum",
                outputDirectory.getAbsolutePath(),
                List.of(
                        enumConstant("B_VALUE", "b-code", CODE_SYSTEM, Optional.of("B")),
                        enumConstant("A_VALUE", "a-code", CODE_SYSTEM, Optional.of("A"))));

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "SortedEnum");
        int firstA = source.indexOf("A_VALUE");
        int firstB = source.indexOf("B_VALUE");

        assertTrue("A_VALUE must be emitted", firstA >= 0);
        assertTrue("B_VALUE must be emitted", firstB >= 0);
        assertTrue("A_VALUE must be emitted before B_VALUE", firstA < firstB);
    }

    /** An empty value set must still yield compilable fallback logic instead of failing. */
    @Test
    public void generateWithoutConstantsStillEmitsFallbackMethods() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("empty");
        EnumData enumData = enumData(
                GENERATED_PACKAGE, "EmptyEnum", outputDirectory.getAbsolutePath(), List.of());

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "EmptyEnum");
        assertThat(source, containsString("public enum EmptyEnum"));
        assertThat(source, containsString("return null;"));
        assertThat(source, containsString("throw new FHIRException"));
        assertThat(source, containsString("default:"));
        assertThat(source, containsString("return \"?\";"));
        assertThat(source, containsString("Unknown " + VALUE_SET_NAME + " code %s"));
        assertThat(source, containsString("Unknown " + VALUE_SET_NAME + " coding %s"));
    }

    /** Missing display text falls back to the "?" placeholder in javadoc and in getDisplay(). */
    @Test
    public void generateHandlesMissingDisplay() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("no-display");
        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "NoDisplayEnum",
                outputDirectory.getAbsolutePath(),
                List.of(enumConstant("NO_DISPLAY", "nd", CODE_SYSTEM, Optional.empty())));

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "NoDisplayEnum");
        assertThat(source, containsString("(?)"));
        assertThat(source, containsString("return \"?\";"));
    }

    /** A value set description is appended to the generated javadoc when present. */
    @Test
    public void generateIncludesValueSetDescriptionAsJavadoc() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("description");
        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "DescribedEnum",
                outputDirectory.getAbsolutePath(),
                List.of(enumConstant("ONLY_ONE", "oo", CODE_SYSTEM, Optional.of("Only one"))));
        Mockito.doReturn(Optional.of("Codes for administrative gender.")).when(enumData).getDescription();

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "DescribedEnum");
        assertThat(source, containsString("Codes for administrative gender."));
        assertThat(source, containsString("ONLY_ONE"));
    }

    /** Quotes / special characters inside code, system or display must be escaped, not break emission. */
    @Test
    public void generateEscapesSpecialCharactersInDisplay() throws Exception {
        File outputDirectory = temporaryFolder.newFolder("escaping");
        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "EscapedEnum",
                outputDirectory.getAbsolutePath(),
                List.of(enumConstant("QUOTED", "q", CODE_SYSTEM, Optional.of("Say \"quoted\" now"))));

        codeEmitter.generate(enumData);

        String source = readGeneratedSource(outputDirectory, GENERATED_PACKAGE, "EscapedEnum");
        assertThat(source, containsString("public enum EscapedEnum"));
        assertThat(source, containsString("Say \\\"quoted\\\" now"));
    }

    // ---------------------------------------------------------------------------------------------
    // Error scenarios
    // ---------------------------------------------------------------------------------------------

    /** Un-writable output path must be reported as a {@link GeneratorException} carrying the cause. */
    @Test
    public void generateThrowsGeneratorExceptionWhenSourceCannotBeWritten() throws Exception {
        // a regular file cannot act as a parent directory -> mkdirs()/createDirectories() fails
        File blockingFile = temporaryFolder.newFile("blocking-file.txt");
        String impossibleOutputPath = blockingFile.getAbsolutePath() + File.separator + "nested";

        EnumData enumData = enumData(
                GENERATED_PACKAGE,
                "BrokenEnum",
                impossibleOutputPath,
                List.of(enumConstant("WHATEVER", "w", CODE_SYSTEM, Optional.of("Whatever"))));

        try {
            codeEmitter.generate(enumData);
            fail("Expected a GeneratorException when the generated source cannot be written");
        } catch (GeneratorException exception) {
            assertThat(exception.getMessage(), containsString("Unable to write generated implementation"));
            assertThat(exception.getMessage(), containsString(GENERATED_PACKAGE + ".BrokenEnum"));
            assertThat(exception.getMessage(), containsString(impossibleOutputPath));
            assertTrue(
                    "The underlying IOException must be preserved as cause",
                    exception.getCause() instanceof IOException);
        }
    }

    /** Documented behaviour: a null payload is not tolerated and surfaces as a NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void generateWithNullEnumDataFails() throws Exception {
        codeEmitter.generate(null);
    }
}
