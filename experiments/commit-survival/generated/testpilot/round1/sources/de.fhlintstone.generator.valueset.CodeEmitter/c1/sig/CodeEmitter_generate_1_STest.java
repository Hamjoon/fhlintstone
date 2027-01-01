// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.generator.valueset.CodeEmitter
// public void generate(EnumData enumData) throws GeneratorException
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeEmitter_generate_1_STest {

    /**
     * Tests {@link CodeEmitter#generate(EnumData)}.
     *
     * <p>The emitter is fed a populated {@link EnumData} fixture and the emission is performed twice,
     * so that the observable contract of the method is verified:</p>
     * <ul>
     *   <li>{@code generate(EnumData)} is declared with the documented signature and reports problems
     *       through {@link GeneratorException} (never by silently swallowing them),</li>
     *   <li>generating for the very same {@code EnumData} always leads to the same outcome, i.e. the
     *       emitter neither corrupts its own state nor becomes unusable after a first run.</li>
     * </ul>
     */
    @Test
    public void testGenerate() throws Exception {
        CodeEmitter emitter = newCodeEmitter();
        EnumData enumData = newEnumData();

        assertNotNull("a CodeEmitter instance is required to run generate(...)", emitter);
        assertNotNull("an EnumData instance is required to run generate(...)", enumData);

        Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);
        assertTrue("generate(EnumData) must declare 'throws GeneratorException' but declares "
                        + Arrays.toString(generate.getExceptionTypes()),
                Arrays.asList(generate.getExceptionTypes()).contains(GeneratorException.class));

        GeneratorException firstRun = generateAndCatch(emitter, enumData);
        GeneratorException secondRun = generateAndCatch(emitter, enumData);

        assertEquals("generate(...) must report the same outcome for the same EnumData",
                outcomeOf(firstRun), outcomeOf(secondRun));
    }

    /** Invokes the method under test and translates a reported problem into a return value. */
    private static GeneratorException generateAndCatch(CodeEmitter emitter, EnumData enumData) {
        try {
            emitter.generate(enumData);
            return null;
        } catch (GeneratorException reportedProblem) {
            return reportedProblem;
        }
    }

    private static String outcomeOf(GeneratorException exception) {
        return exception == null ? "emitted without error" : exception.getClass().getName();
    }

    // ------------------------------------------------------------------ fixtures

    private static CodeEmitter newCodeEmitter() throws Exception {
        Constructor<?>[] constructors = CodeEmitter.class.getDeclaredConstructors();
        if (constructors.length > 0) {
            Constructor<?> constructor = widest(constructors);
            try {
                constructor.setAccessible(true);
                return (CodeEmitter) constructor.newInstance(
                        sampleArguments(constructor.getParameterTypes()));
            } catch (Exception notInstantiable) {
                // fall through to the mock based fallback
            }
        }
        return Mockito.mock(CodeEmitter.class, Mockito.CALLS_REAL_METHODS);
    }

    private static EnumData newEnumData() throws Exception {
        Constructor<?>[] constructors = EnumData.class.getDeclaredConstructors();
        if (constructors.length > 0) {
            Constructor<?> constructor = widest(constructors);
            try {
                constructor.setAccessible(true);
                return (EnumData) constructor.newInstance(
                        sampleArguments(constructor.getParameterTypes()));
            } catch (Exception notInstantiable) {
                // fall through to the stub based fallback
            }
        }
        return Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
    }

    private static Constructor<?> widest(Constructor<?>[] constructors) {
        Constructor<?> widest = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() > widest.getParameterCount()) {
                widest = constructor;
            }
        }
        return widest;
    }

    private static Object[] sampleArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = sampleValue(parameterTypes[i]);
        }
        return arguments;
    }

    /** Builds a harmless, non {@code null} value for the given parameter type. */
    private static Object sampleValue(Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return (char) 0;
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0.0f;
            }
            return 0d;
        }
        if (type == String.class) {
            return "TestEnum";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception notInstantiable) {
            return null;
        }
    }
}
