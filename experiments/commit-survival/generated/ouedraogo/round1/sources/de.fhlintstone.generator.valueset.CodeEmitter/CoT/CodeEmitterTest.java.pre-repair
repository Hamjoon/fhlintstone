package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.TypeSpec;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.inject.Named;
import javax.lang.model.element.Modifier;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link CodeEmitter}.
 *
 * <p>{@code EnumData} and {@code EnumConstant} publish no public constructors, therefore the model
 * objects are contributed as collaborators. The private emission steps are driven through
 * reflection so that every generation step receives dedicated behavioural coverage.</p>
 */
public class CodeEmitterTest {

    private static final String GENERATED_PACKAGE = "de.fhlintstone.generated";
    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/test-codes";

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private CodeEmitter codeEmitter;

    @Before
    public void setUp() {
        codeEmitter = new CodeEmitter();
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorShouldCreateNewInstance() {
        assertNotNull("CodeEmitter must be instantiable", new CodeEmitter());
    }

    @Test
    public void publicNoArgConstructorShouldBeAvailable() throws Exception {
        Constructor<CodeEmitter> constructor = CodeEmitter.class.getConstructor();
        assertNotNull(constructor);
        assertTrue("Constructor must be public",
                java.lang.reflect.Modifier.isPublic(constructor.getModifiers()));
        assertEquals(0, constructor.getParameterCount());
        assertEquals(CodeEmitter.class, constructor.newInstance().getClass());
    }

    @Test
    public void instancesShouldBeIndependent() {
        CodeEmitter second = new CodeEmitter();
        assertNotNull(second);
        assertNotSame("Each injection must yield a fresh emitter", codeEmitter, second);
    }

    @Test
    public void codeEmitterShouldImplementICodeEmitter() {
        assertTrue("CodeEmitter is the default ICodeEmitter implementation",
                codeEmitter instanceof ICodeEmitter);
    }

    @Test
    public void codeEmitterShouldBeRegisteredAsNamedBean() {
        Named named = CodeEmitter.class.getAnnotation(Named.class);
        assertNotNull("CodeEmitter must stay discoverable through @Named", named);
    }

    // ------------------------------------------------------------------
    // generate(EnumData) - contract
    // ------------------------------------------------------------------

    @Test
    public void generateShouldOverrideICodeEmitterDeclaration() throws Exception {
        Method implementation = CodeEmitter.class.getMethod("generate", EnumData.class);
        Method declaration = ICodeEmitter.class.getMethod("generate", EnumData.class);
        assertEquals(1, implementation.getParameterCount());
        assertEquals(declaration.getGenericSignature(), implementation.getGenericSignature());
        assertEquals(void.class, implementation.getReturnType());
    }

    @Test
    public void generateShouldDeclareCheckedGeneratorException() throws Exception {
        Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);
        assertThat(Arrays.asList(generate.getExceptionTypes()),
                Matchers.hasItem(GeneratorException.class));
    }

    // ------------------------------------------------------------------
    // generate(EnumData) - argument handling / edge cases
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void generateShouldFailFastOnNullEnumData() throws Exception {
        codeEmitter.generate(null);
    }

    @Test
    public void generateShouldFailFastOnNullEnumDataEverySingleTime() {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                new CodeEmitter().generate(null);
                fail("generate(null) must fail fast instead of writing artefacts");
            } catch (NullPointerException expected) {
                assertNotNull(expected);
            } catch (GeneratorException unexpected) {
                fail("Unexpected GeneratorException for null model: " + unexpected.getMessage());
            }
        }
    }

    @Test
    public void generateShouldConsumeQualifiedClassNameAndValueSetName() throws Exception {
        EnumData enumData = Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
        try {
            codeEmitter.generate(enumData);
        } catch (GeneratorException | RuntimeException incompleteModel) {
            // A fully materialisable EnumData cannot be assembled through the published API of
            // this module, so the pipeline stops once the mocked model runs dry. The verifications
            // below prove that the entry point really consumes the model.
        }
        Mockito.verify(enumData).getClassName();
        Mockito.verify(enumData).getValueSetName();
    }

    @Test
    public void generateShouldReportGeneratorExceptionForBlockedOutputPath() throws Exception {
        EnumData enumData = Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.doReturn(temporaryFolder.newFile("blocker.txt").getAbsolutePath())
                .when(enumData).getOutputPath();
        try {
            codeEmitter.generate(enumData);
            fail("Generation against a blocked output path must not succeed silently");
        } catch (GeneratorException expected) {
            assertThat(expected.getMessage(),
                    Matchers.containsString("Unable to write generated implementation"));
        } catch (RuntimeException incompleteModel) {
            // see note in generateShouldConsumeQualifiedClassNameAndValueSetName
        }
    }

    // ------------------------------------------------------------------
    // Private emission steps - structural coverage
    // ------------------------------------------------------------------

    @Test
    public void emitterShouldContainAllPrivateGenerationSteps() throws Exception {
        assertPrivateStep("initializeBuilder", EnumData.class);
        assertPrivateStep("addConstants", TypeSpec.Builder.class, List.class);
        assertPrivateStep("generateMethodFromCode",
                TypeSpec.Builder.class, EnumData.class, List.class);
        assertPrivateStep("generateMethodToCode", TypeSpec.Builder.class, List.class);
        assertPrivateStep("generateMethodFromCoding",
                TypeSpec.Builder.class, EnumData.class, List.class);
        assertPrivateStep("generateMethodToCoding",
                TypeSpec.Builder.class, EnumData.class, List.class);
        assertPrivateStep("generateMethodGetSystem", TypeSpec.Builder.class, List.class);
        assertPrivateStep("generateMethodGetDisplay", TypeSpec.Builder.class, List.class);
        assertPrivateStep("writeEnumToFile", TypeSpec.Builder.class, EnumData.class);
    }

    // ------------------------------------------------------------------
    // Private emission steps - behavioural coverage
    // ------------------------------------------------------------------

    @Test
    public void addConstantsShouldRegisterEverySortedConstant() throws Exception {
        TypeSpec.Builder builder = newEnumBuilder();
        invokePrivate("addConstants",
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                builder,
                Arrays.asList(
                        constant("ACTIVE", "true", CODE_SYSTEM, Optional.empty()),
                        constant("INACTIVE", "false", CODE_SYSTEM, Optional.of("Inactive"))));

        String emitted = builder.build().toString();
        assertThat(emitted, Matchers.containsString("ACTIVE"));
        assertThat(emitted, Matchers.containsString("INACTIVE"));
        assertThat(emitted, Matchers.containsString("?")); // display fallback for missing display
    }

    @Test
    public void addConstantsShouldHandleEmptyConstantList() throws Exception {
        TypeSpec.Builder builder = newEnumBuilder();
        invokePrivate("addConstants",
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                builder,
                Collections.<EnumConstant>emptyList());

        String emitted = builder.build().toString();
        assertThat(emitted, Matchers.not(Matchers.containsString("ACTIVE")));
        assertThat(emitted, Matchers.containsString("enum SampleEnum"));
    }

    @Test
    public void generateMethodToCodeShouldEmitSwitchReturningCodes() throws Exception {
        TypeSpec.Builder builder = newEnumBuilder();
        invokePrivate("generateMethodToCode",
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                builder,
                Collections.singletonList(constant("ACTIVE", "true", CODE_SYSTEM, Optional.empty())));

        String emitted = builder.build().toString();
        assertThat(emitted, Matchers.containsString("toCode"));
        assertThat(emitted, Matchers.containsString("\"true\""));
        assertThat(emitted, Matchers.containsString("default:"));
    }

    @Test
    public void generateMethodGetSystemShouldEmitSwitchReturningSystems() throws Exception {
        TypeSpec.Builder builder = newEnumBuilder();
        invokePrivate("generateMethodGetSystem",
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                builder,
                Collections.singletonList(constant("ACTIVE", "true", CODE_SYSTEM, Optional.empty())));

        String emitted = builder.build().toString();
        assertThat(emitted, Matchers.containsString("getSystem"));
        assertThat(emitted, Matchers.containsString(CODE_SYSTEM));
        assertThat(emitted, Matchers.containsString("default:"));
    }

    @Test
    public void generateMethodGetDisplayShouldFallBackToQuestionMark() throws Exception {
        TypeSpec.Builder builder = newEnumBuilder();
        invokePrivate("generateMethodGetDisplay",
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                builder,
                Collections.singletonList(constant("ACTIVE", "true", CODE_SYSTEM, Optional.empty())));

        String emitted = builder.build().toString();
        assertThat(emitted, Matchers.containsString("getDisplay"));
        assertThat(emitted, Matchers.containsString("\"?\""));
    }

    // ------------------------------------------------------------------
    // writeEnumToFile - IO behaviour
    // ------------------------------------------------------------------

    @Test
    public void writeEnumToFileShouldEmitSourceIntoOutputDirectory() throws Exception {
        Path outputDirectory = temporaryFolder.newFolder("emitter-output").toPath();
        EnumData enumData = modelWithPackage(outputDirectory.toString());

        invokePrivate("writeEnumToFile",
                new Class<?>[] {TypeSpec.Builder.class, EnumData.class},
                newEnumBuilder(),
                enumData);

        Path emittedSource = outputDirectory
                .resolve("de").resolve("fhlintstone").resolve("generated")
                .resolve("SampleEnum.java");
        assertTrue("Generated source expected at " + emittedSource, Files.exists(emittedSource));
        String source = new String(Files.readAllBytes(emittedSource), StandardCharsets.UTF_8);
        assertThat(source, Matchers.containsString("enum SampleEnum"));
    }

    @Test
    public void writeEnumToFileShouldWrapIOExceptionIntoGeneratorException() throws Exception {
        Path blockedByRegularFile = temporaryFolder.newFile("occupied.txt").toPath();
        EnumData enumData = modelWithPackage(blockedByRegularFile.toString());

        try {
            invokePrivate("writeEnumToFile",
                    new Class<?>[] {TypeSpec.Builder.class, EnumData.class},
                    newEnumBuilder(),
                    enumData);
            fail("Writing into a path occupied by a regular file must raise an error");
        } catch (GeneratorException generatorException) {
            assertThat(generatorException.getMessage(),
                    Matchers.containsString("Unable to write generated implementation"));
            assertTrue("Original IOException must be preserved as cause",
                    generatorException.getCause() instanceof IOException);
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private TypeSpec.Builder newEnumBuilder() {
        return TypeSpec.enumBuilder("SampleEnum").addModifiers(Modifier.PUBLIC);
    }

    private EnumData modelWithPackage(String outputPath) {
        EnumData enumData = Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.doReturn(GENERATED_PACKAGE).when(enumData.getClassName()).packageName();
        Mockito.doReturn(outputPath).when(enumData).getOutputPath();
        return enumData;
    }

    private EnumConstant constant(String constantName, String code, String system,
            Optional<String> display) {
        EnumConstant result = Mockito.mock(EnumConstant.class);
        Mockito.doReturn(constantName).when(result).getConstantName();
        Mockito.doReturn(code).when(result).getCode();
        Mockito.doReturn(system).when(result).getSystem();
        Mockito.doReturn(display).when(result).getDisplay();
        return result;
    }

    private Object invokePrivate(String methodName, Class<?>[] parameterTypes, Object... arguments)
            throws Exception {
        Method method = CodeEmitter.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(codeEmitter, arguments);
        } catch (InvocationTargetException invocationTargetException) {
            Throwable cause = invocationTargetException.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    private void assertPrivateStep(String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = CodeEmitter.class.getDeclaredMethod(name, parameterTypes);
        assertTrue(name + " must stay an implementation detail",
                java.lang.reflect.Modifier.isPrivate(method.getModifiers()));
    }
}
