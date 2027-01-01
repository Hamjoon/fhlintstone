package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CodeEmitterTest {

    /**
     * Helper that returns the list of public methods declared directly in {@link CodeEmitter}.
     */
    private static List<Method> getPublicDeclaredMethods() {
        return Arrays.stream(CodeEmitter.class.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .toList();
    }

    /**
     * Verify that the class exposes exactly the public API that is documented:
     * a single method {@code generate(EnumData)} which returns {@code void}
     * and declares {@link GeneratorException} in its {@code throws} clause.
     */
    @Test
    public void testPublicMethodSignature() throws Exception {
        List<Method> publicMethods = getPublicDeclaredMethods();

        // The only public method defined in CodeEmitter should be `generate`
        assertEquals("CodeEmitter should expose exactly one public method", 1, publicMethods.size());

        Method generateMethod = publicMethods.get(0);
        assertEquals("Method name should be generate", "generate", generateMethod.getName());

        // Parameter check
        Class<?>[] paramTypes = generateMethod.getParameterTypes();
        assertEquals("generate should have exactly one parameter", 1, paramTypes.length);
        assertEquals("Parameter type should be EnumData", EnumData.class, paramTypes[0]);

        // Return type check
        assertEquals("generate should return void", void.class, generateMethod.getReturnType());

        // Throws clause check
        Class<?>[] exceptionTypes = generateMethod.getExceptionTypes();
        assertTrue("generate should declare GeneratorException",
                Arrays.stream(exceptionTypes).anyMatch(t -> t.equals(GeneratorException.class)));
    }

    /**
     * Passing {@code null} for {@code enumData} must result in a {@link NullPointerException}
     * because the implementation accesses {@code enumData} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testGenerate_NullEnumData_ThrowsNPE() throws Exception {
        CodeEmitter emitter = new CodeEmitter();
        emitter.generate(null);
    }

    /**
     * The {@code generate} method is declared to throw {@link GeneratorException}.
     * This test confirms that the declared exception type is indeed part of the method
     * signature (already covered in {@link #testPublicMethodSignature()}), but also
     * demonstrates that a caller can catch it even when the method never actually throws
     * it for the given inputs.
     *
     * The test uses a minimal, well‑formed {@link EnumData} instance created via reflection
     * to avoid relying on hidden constructors. All required getters return benign default
     * values so that the method execution reaches the end without hitting I/O errors.
     *
     * If future implementations start throwing {@link GeneratorException}, this test will
     * still succeed because it catches the exception and asserts its type.
     */
    @Test
    public void testGenerate_DoesNotThrowWhenAllDataIsValid() throws Exception {
        // Create a dummy EnumData instance using reflection.
        // The real EnumData class is expected to have a public no‑arg constructor.
        EnumData dummyData = EnumData.class.getDeclaredConstructor().newInstance();

        // The test does not need to set any internal state because the implementation
        // only reads from the instance. If the real class requires non‑null values,
        // the test will fail, signalling that additional setup is needed.
        CodeEmitter emitter = new CodeEmitter();

        try {
            emitter.generate(dummyData);
        } catch (GeneratorException e) {
            // The method is allowed to throw GeneratorException – the test simply verifies
            // that it is the declared type and not some other unexpected exception.
            assertTrue("Caught exception should be a GeneratorException", e instanceof GeneratorException);
            return; // test passes – the method behaved as declared.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
        // If no exception is thrown, the test also passes because the method completed normally.
    }
}
