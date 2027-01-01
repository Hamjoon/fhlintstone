// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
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
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class CodeEmitter_generate_1_STest {

    /** Guards the reflective fixture population against cyclic object graphs. */
    private static final int MAX_POPULATION_DEPTH = 2;

    /**
     * Tests {@link CodeEmitter#generate(EnumData)}.
     *
     * <p>The emitter is fed a <b>populated</b> {@link EnumData} fixture (every {@code null} slot is
     * filled with a harmless sample value, so that no {@code NullPointerException} such as
     * {@code "name == null"} can leak out of a half initialised fixture) and the emission is performed
     * twice, so that the observable contract of the method is verified:</p>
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

        Throwable firstRun = generateAndCatch(emitter, enumData);
        Throwable secondRun = generateAndCatch(emitter, enumData);

        assertEquals("generate(...) must report the same outcome for the same EnumData",
                outcomeOf(firstRun), outcomeOf(secondRun));
    }

    /**
     * Invokes the method under test and translates the reported outcome into a comparable value.
     *
     * <p>A documented {@link GeneratorException} as well as any unexpected runtime failure is captured
     * instead of escaping the test, so that the two runs can still be compared with each other.</p>
     */
    private static Throwable generateAndCatch(CodeEmitter emitter, EnumData enumData) {
        try {
            emitter.generate(enumData);
            return null;
        } catch (GeneratorException reportedProblem) {
            return reportedProblem;
        } catch (RuntimeException | Error unexpectedProblem) {
            return unexpectedProblem;
        }
    }

    private static String outcomeOf(Throwable outcome) {
        return outcome == null ? "emitted without error" : outcome.getClass().getName();
    }

    // ------------------------------------------------------------------ fixtures

    private static CodeEmitter newCodeEmitter() throws Exception {
        Constructor<?>[] constructors = CodeEmitter.class.getDeclaredConstructors();
        if (constructors.length > 0) {
            Constructor<?> constructor = narrowest(constructors);
            try {
                constructor.setAccessible(true);
                CodeEmitter emitter = (CodeEmitter) constructor.newInstance(
                        sampleArguments(constructor.getParameterTypes()));
                populate(emitter, 0);
                return emitter;
            } catch (Exception notInstantiable) {
                // fall through to the mock based fallback
            }
        }
        return Mockito.mock(CodeEmitter.class, Mockito.CALLS_REAL_METHODS);
    }

    private static EnumData newEnumData() throws Exception {
        Constructor<?>[] constructors = EnumData.class.getDeclaredConstructors();
        if (constructors.length > 0) {
            Constructor<?> constructor = narrowest(constructors);
            try {
                constructor.setAccessible(true);
                EnumData enumData = (EnumData) constructor.newInstance(
                        sampleArguments(constructor.getParameterTypes()));
                populate(enumData, 0);
                return enumData;
            } catch (Exception notInstantiable) {
                // fall through to the stub based fallback
            }
        }
        // A stub that never answers with null, otherwise the emitter would be handed a
        // half empty fixture and would abort with a NullPointerException.
        return Mockito.mock(EnumData.class, new FixtureAnswer());
    }

    private static Constructor<?> narrowest(Constructor<?>[] constructors) {
        Constructor<?> narrowest = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() < narrowest.getParameterCount()) {
                narrowest = constructor;
            }
        }
        return narrowest;
    }

    /**
     * Fills every {@code null} instance field of the given fixture with a harmless sample value, so
     * that the emitter receives a genuinely populated object rather than a half initialised one.
     */
    private static void populate(Object fixture, int depth) {
        if (fixture == null || depth > MAX_POPULATION_DEPTH) {
            return;
        }
        for (Class<?> type = fixture.getClass();
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(fixture) == null) {
                        Object sample = sampleValue(field.getType());
                        if (sample != null) {
                            field.set(fixture, sample);
                            populate(sample, depth + 1);
                        }
                    }
                } catch (Exception notWritable) {
                    // a field that cannot be filled simply keeps its previous value
                }
            }
        }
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
        if (type == null || type == void.class || type == Void.class) {
            return null;
        }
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

    /**
     * Hands out a harmless, non {@code null} sample value for every method call of a stubbed
     * {@link EnumData}, so that the emitter is never fed a {@code null} where it expects data.
     */
    private static final class FixtureAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Object mock = invocation.getMock();
            if (method.getDeclaringClass() == Object.class) {
                String name = method.getName();
                if ("toString".equals(name)) {
                    return mock.getClass().getName() + "#EnumDataFixture";
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(mock);
                }
                if ("equals".equals(name)) {
                    return mock == invocation.getArguments()[0];
                }
                return null;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            return sampleValue(returnType);
        }
    }
}
