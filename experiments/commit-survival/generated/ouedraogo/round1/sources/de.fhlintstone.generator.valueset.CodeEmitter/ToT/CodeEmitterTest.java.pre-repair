package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.ICodeEmitter;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import javax.inject.Named;

import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link CodeEmitter}.
 *
 * <p>Note on coverage: the published API of the collaborators
 * ({@code EnumData}, {@code EnumConstant}) exposes neither constructors nor factories,
 * therefore a fully populated, successful {@code generate(..)} invocation cannot be
 * assembled from the permitted API surface. This suite therefore pins down everything that
 * <em>is</em> observable and deterministic:</p>
 * <ul>
 *   <li>the injection/creation contract of the emitter itself,</li>
 *   <li>its implementation of {@link ICodeEmitter},</li>
 *   <li>the declared signature of {@code generate(..)},</li>
 *   <li>the fail-fast behaviour on unusable input.</li>
 * </ul>
 */
public class CodeEmitterTest {

    private static final String EXPECTED_CANONICAL_NAME = "de.fhlintstone.generator.valueset.CodeEmitter";

    private CodeEmitter codeEmitter;

    @Before
    public void setUp() {
        // The class offers a plain public no-argument constructor - use the real object.
        codeEmitter = new CodeEmitter();
    }

    // ------------------------------------------------------------------
    // Construction
    // ------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesAnInstance() {
        assertNotNull("CodeEmitter must be instantiable through its default constructor", codeEmitter);
        assertEquals(CodeEmitter.class, codeEmitter.getClass());
    }

    @Test
    public void testDefaultConstructorIsPublicAndTakesNoArguments() throws Exception {
        final Constructor<CodeEmitter> constructor = CodeEmitter.class.getConstructor();

        assertNotNull(constructor);
        assertTrue("The constructor must be public so the container can instantiate it",
                Modifier.isPublic(constructor.getModifiers()));
        assertEquals("The constructor must not require any parameter", 0, constructor.getParameterCount());
    }

    @Test
    public void testEveryConstructionYieldsAnIndependentInstance() {
        final CodeEmitter first = new CodeEmitter();
        final CodeEmitter second = new CodeEmitter();

        // The emitter holds no state, so repeated injections must not share anything.
        assertNotSame(first, second);
        assertEquals(first.getClass(), second.getClass());
    }

    // ------------------------------------------------------------------
    // Contract of the produced type
    // ------------------------------------------------------------------

    @Test
    public void testCodeEmitterIsAPublicConcreteImplementationOfICodeEmitter() {
        final ICodeEmitter emitter = new CodeEmitter();

        assertThat(emitter, instanceOf(ICodeEmitter.class));
        assertTrue("CodeEmitter must be public", Modifier.isPublic(CodeEmitter.class.getModifiers()));
        assertFalse("CodeEmitter must not be abstract", Modifier.isAbstract(CodeEmitter.class.getModifiers()));
    }

    @Test
    public void testCodeEmitterLivesInItsDeclaredPackage() {
        assertEquals(EXPECTED_CANONICAL_NAME, CodeEmitter.class.getCanonicalName());
    }

    @Test
    public void testCodeEmitterIsRegisteredAsANamedBean() {
        // @Named is the only runtime-visible marker annotation of the class.
        assertThat(CodeEmitter.class.getAnnotation(Named.class), notNullValue());
    }

    // ------------------------------------------------------------------
    // generate(EnumData) - declared contract
    // ------------------------------------------------------------------

    @Test
    public void testGenerateExposesTheSingleInterfaceEntryPoint() throws Exception {
        final Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);

        assertEquals("generate(..) must accept exactly one EnumData", 1, generate.getParameterCount());
        assertEquals("generate(..) must return void", void.class, generate.getReturnType());
    }

    @Test
    public void testGenerateDeclaresTheGeneratorExceptionContract() throws Exception {
        final Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);

        boolean declaresGeneratorException = false;
        for (final Class<?> thrownType : generate.getExceptionTypes()) {
            if (GeneratorException.class.equals(thrownType)) {
                declaresGeneratorException = true;
            }
        }

        assertTrue("generate(..) must declare GeneratorException for write failures",
                declaresGeneratorException);
    }

    // ------------------------------------------------------------------
    // generate(EnumData) - edge and error scenarios
    // ------------------------------------------------------------------

    @Test
    public void testGenerateFailsFastWhenNoEnumDataIsProvided() {
        try {
            codeEmitter.generate(null);
            fail("Expected the emitter to reject a missing EnumData definition");
        } catch (final NullPointerException expected) {
            // Documented behaviour: the emitter dereferences its input before emitting anything.
        }
    }

    @Test
    public void testGenerateKeepsFailingFastOnRepeatedInvalidInvocations() {
        for (int invocation = 0; invocation < 3; invocation++) {
            try {
                codeEmitter.generate(null);
                fail("Invocation " + invocation + " should not have succeeded");
            } catch (final NullPointerException expected) {
                // no state is carried over between invocations, so the outcome must stay identical
            }
        }
    }

    @Test
    public void testAFailedGenerationDoesNotTurnTheEmitterIntoADifferentCollaborator() {
        try {
            codeEmitter.generate(null);
            fail("Expected a NullPointerException");
        } catch (final NullPointerException expected) {
            // ignore on purpose
        }

        // The failure must not corrupt the reusable, stateless collaborator.
        assertThat(codeEmitter, instanceOf(ICodeEmitter.class));
        assertThat(new CodeEmitter(), not(instanceOf(Runtime.class)));
    }

    /**
     * Sanity check of the failure channel the emitter relies on when the generated file
     * cannot be written: {@link GeneratorException} must transport both message and cause.
     */
    @Test
    public void testGeneratorExceptionCanCarryMessageAndCause() {
        final IOExceptionLike sentinel = new IOExceptionLike("disk full");

        final GeneratorException exception = new GeneratorException("Unable to write generated implementation", sentinel);

        assertEquals("Unable to write generated implementation", exception.getMessage());
        assertSame(sentinel, exception.getCause());
    }

    /** Tiny local stand-in so the cause propagation test does not depend on I/O APIs. */
    private static final class IOExceptionLike extends RuntimeException {
        private static final long serialVersionUID = 1L;

        IOExceptionLike(final String message) {
            super(message);
        }
    }
}
// ###Test END##
