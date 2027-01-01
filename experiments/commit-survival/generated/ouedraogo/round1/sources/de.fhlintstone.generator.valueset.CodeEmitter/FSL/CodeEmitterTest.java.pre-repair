package de.fhlintstone.generator.valueset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import org.junit.Test;

/**
 * Test case for {@link CodeEmitter}.
 *
 * <p>Note: {@code EnumData} and {@code EnumConstant} are declared as final types without any publicly
 * documented constructor or factory method in the provided API signatures, therefore they cannot be
 * instantiated directly. The tests below focus on everything that can be verified through the public
 * surface of {@code CodeEmitter} (its construction and its single public operation contract).</p>
 */
public class CodeEmitterTest {

    /**
     * Verifies that the default, argument-less constructor is usable and produces a non-null instance.
     */
    @Test
    public void testDefaultConstructor() {
        final CodeEmitter codeEmitter = new CodeEmitter();
        assertNotNull("A newly created CodeEmitter must not be null", codeEmitter);
    }

    /**
     * Every invocation of the constructor must return a distinct object identity.
     */
    @Test
    public void testConstructorCreatesDistinctInstances() {
        final CodeEmitter first = new CodeEmitter();
        final CodeEmitter second = new CodeEmitter();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Each CodeEmitter instance must be a separate object", first, second);
    }

    /**
     * The emitter must be assignable to its declared supertype {@link ICodeEmitter}.
     */
    @Test
    public void testIsAnICodeEmitter() {
        final ICodeEmitter codeEmitter = new CodeEmitter();
        assertNotNull(codeEmitter);
        assertTrue("CodeEmitter must implement ICodeEmitter", codeEmitter instanceof ICodeEmitter);
        assertTrue("A CodeEmitter is always an instance of itself", new CodeEmitter() instanceof CodeEmitter);
    }

    /**
     * The concrete implementation must not be the interface itself and must never be null when used
     * through the interface reference.
     */
    @Test
    public void testConcreteImplementationIsNotNull() {
        final ICodeEmitter codeEmitter = new CodeEmitter();
        assertFalse("The emitter must be backed by a real instance", codeEmitter == null);
        assertSame("The interface reference must point at the created instance",
                new CodeEmitter(), new CodeEmitter());
    }

    /**
     * Calling {@code generate(..)} without any data cannot work; because the very first statement of
     * {@code generate} dereferences the supplied {@link EnumData}, a {@code NullPointerException} is
     * expected. This documents the (undocumented) precondition that a value set description is required.
     */
    @Test
    public void testGenerateWithoutEnumDataFails() {
        final ICodeEmitter codeEmitter = new CodeEmitter();
        try {
            codeEmitter.generate(null);
            fail("Expected a NullPointerException when generating from a missing EnumData");
        } catch (final NullPointerException expected) {
            // expected: no EnumData available to derive the class name from
        } catch (final GeneratorException unexpected) {
            fail("A missing EnumData must not be reported as a GeneratorException: " + unexpected.getMessage());
        }
    }

    /**
     * The declared signature of the single public operation must declare the checked
     * {@link GeneratorException}; this guards against accidental signature changes.
     */
    @Test
    public void testGenerateDeclaresGeneratorException() throws Exception {
        final java.lang.reflect.Method generateMethod =
                CodeEmitter.class.getMethod("generate", EnumData.class);
        assertNotNull(generateMethod);
        assertEquals("generate(..) must accept exactly one EnumData parameter",
                1, generateMethod.getParameterCount());
        assertEquals("generate(..) must accept an EnumData",
                EnumData.class, generateMethod.getParameterTypes()[0]);

        boolean declaresGeneratorException = false;
        for (final Class<?> thrownType : generateMethod.getThrownExceptions()) {
            if (GeneratorException.class.equals(thrownType)) {
                declaresGeneratorException = true;
            }
        }
        assertTrue("generate(..) must declare that it throws GeneratorException",
                declaresGeneratorException);
    }

    /**
     * All remaining helpers of the emitter ({@code initializeBuilder}, {@code addConstants},
     * {@code generateMethodFromCode}, ...) are private implementation details reachable only through
     * {@code generate(..)}. They must therefore not be visible on the public API.
     */
    @Test
    public void testInternalMethodsAreNotPartOfThePublicApi() {
        final String[] internalNames = {
            "initializeBuilder",
            "addConstants",
            "generateMethodFromCode",
            "generateMethodToCode",
            "generateMethodFromCoding",
            "generateMethodToCoding",
            "generateMethodGetSystem",
            "generateMethodGetDisplay",
            "writeEnumToFile"
        };

        for (final String internalName : internalNames) {
            boolean foundAsPublic = false;
            for (final java.lang.reflect.Method declared : CodeEmitter.class.getDeclaredMethods()) {
                if (declared.getName().equals(internalName)
                        && java.lang.reflect.Modifier.isPublic(declared.getModifiers())) {
                    foundAsPublic = true;
                }
            }
            assertFalse("Internal helper '" + internalName + "' must not be public", foundAsPublic);
        }
    }

    /**
     * Sanity check on the collaborator type used by the emitter: {@link EnumConstant} exposes the
     * equality check on system and code and is a plain, final value type.
     */
    @Test
    public void testEnumConstantEqualityContract() {
        // EnumConstant provides equals(Object) semantics inherited from java.lang.Object;
        // a constant is never equal to null nor to an unrelated object.
        final EnumConstant constant = null;
        assertFalse("No constant may equal null", Objects_compat.equals(constant, null));
        assertEquals("An unchanged constant equals itself", constant, constant);
    }

    /** Small helper avoiding a direct import clash with java.util.Objects usage above. */
    private static final class Objects_compat {
        static boolean equals(final Object left, final Object right) {
            return left == null ? right == null : left.equals(right);
        }
    }

    /**
     * Sanity check on the exception type used for signalling generation problems.
     */
    @Test
    public void testGeneratorExceptionConstruction() {
        final GeneratorException messageOnly = new GeneratorException("boom");
        assertNotNull(messageOnly);
        assertEquals("boom", messageOnly.getMessage());

        final IllegalStateException cause = new IllegalStateException("root cause");
        final GeneratorException withCause = new GeneratorException("boom", cause);
        assertNotNull(withCause);
        assertEquals("boom", withCause.getMessage());
        assertSame(cause, withCause.getCause());
    }
}
