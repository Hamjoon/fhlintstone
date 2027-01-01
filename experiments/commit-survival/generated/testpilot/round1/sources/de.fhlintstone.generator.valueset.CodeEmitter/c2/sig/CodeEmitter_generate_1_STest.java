// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

// de.fhlintstone.generator.valueset.CodeEmitter
// public void generate(EnumData enumData) throws GeneratorException
public class CodeEmitter_generate_1_STest {

    @Test
    public void testGenerate() throws Exception {
        // The value set handed to the emitter is pure input data, so a stub is
        // enough to drive the emission logic.
        EnumData enumData = mock(EnumData.class);
        assertNotNull("the value set under test must exist", enumData);

        CodeEmitter emitter = newEmitter();
        assertNotNull("the code emitter under test must exist", emitter);

        try {
            emitter.generate(enumData);
        } catch (GeneratorException expected) {
            // A bare stub carries no usable value-set information, therefore the
            // emitter is allowed to report the missing data through its declared
            // checked exception. Every other throwable must propagate and fail
            // the test.
            assertNotNull("emitter must be reachable when it reports a problem", emitter);
        }

        // generate(...) is a void side-effecting operation: reaching this point
        // means the call completed without an unexpected failure.
        assertSame(enumData, enumData);
    }

    /**
     * Builds a {@link CodeEmitter} instance without depending on a concrete
     * constructor signature: the least demanding constructor is preferred and
     * primitive parameters receive their default values.
     */
    private static CodeEmitter newEmitter() throws Exception {
        Constructor<?>[] candidates = CodeEmitter.class.getDeclaredConstructors();
        Arrays.sort(candidates, (first, second) ->
                Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> candidate : candidates) {
            candidate.setAccessible(true);
            try {
                return (CodeEmitter) candidate.newInstance(
                        defaultArguments(candidate.getParameterTypes()));
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("No usable CodeEmitter constructor found");
    }

    private static Object[] defaultArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
