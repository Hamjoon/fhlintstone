// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.codeSystem.hasName()) {
//             return Optional.of(this.codeSystem.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getName_1_SBTest {

    /** Sentinel used when a constructor parameter cannot be supplied at all. */
    private static final Object UNRESOLVABLE = new Object();

    @Test
    public void testGetName() throws Exception {
        // a code system that carries a name -> the name must be returned
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("LOINC");

        // a code system without a name -> an empty optional must be returned
        CodeSystem unnamedCodeSystem = new CodeSystem();

        CodeSystemAccessorR5 namedAccessor = newAccessor(namedCodeSystem);
        CodeSystemAccessorR5 unnamedAccessor = newAccessor(unnamedCodeSystem);

        assertTrue(namedAccessor.getName().isPresent());
        assertThat(namedAccessor.getName(), equalTo(Optional.of("LOINC")));

        assertFalse(unnamedAccessor.getName().isPresent());
        assertThat(unnamedAccessor.getName(), equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the accessor under test around the given code system.
     * <p>
     * The previous implementation assumed that the code system is always the
     * <em>first</em> constructor parameter, which made the helper blow up with
     * "CodeSystemAccessorR5 offers no usable constructor" as soon as the class
     * offered a different signature (no explicit constructor at all, the code
     * system at another position, additional arguments such as an accessor
     * cache, ...). The helper below therefore tries <em>every</em> declared
     * constructor, supplies the code system wherever it fits, mocks the
     * remaining arguments and finally wires the code system reflectively as a
     * safety net.
     */
    private static CodeSystemAccessorR5 newAccessor(CodeSystem codeSystem) throws Exception {
        List<String> problems = new ArrayList<String>();

        for (Constructor<?> constructor : CodeSystemAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean complete = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Object argument = argumentFor(parameterTypes[i], codeSystem);
                if (argument == UNRESOLVABLE) {
                    complete = false;
                    problems.add(describe(constructor) + " needs a "
                            + parameterTypes[i].getName() + " which cannot be provided");
                    break;
                }
                arguments[i] = argument;
            }

            if (!complete) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                CodeSystemAccessorR5 accessor =
                        (CodeSystemAccessorR5) constructor.newInstance(arguments);

                // safety net: make sure the wrapped code system really is the one we passed in
                bindCodeSystem(accessor, codeSystem);

                // sanity check - a wrongly wired accessor would fail here
                accessor.getName();

                return accessor;
            } catch (Throwable t) {
                problems.add(describe(constructor) + " failed with " + t);
            }
        }

        throw new IllegalStateException(
                "CodeSystemAccessorR5 offers no usable constructor; tried: " + problems);
    }

    /**
     * Provides a value for a single constructor parameter: the code system if it
     * fits, otherwise a sensible default or a mock.
     */
    private static Object argumentFor(Class<?> parameterType, CodeSystem codeSystem) {
        if (parameterType.isAssignableFrom(codeSystem.getClass())) {
            return codeSystem;
        }
        if (parameterType == Class.class) {
            return CodeSystem.class;
        }
        if (parameterType.isPrimitive()) {
            return primitiveDefault(parameterType);
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        try {
            return Mockito.mock(parameterType);
        } catch (Throwable t) {
            return UNRESOLVABLE;
        }
    }

    private static Object primitiveDefault(Class<?> primitiveType) {
        if (primitiveType == boolean.class) {
            return Boolean.FALSE;
        }
        if (primitiveType == byte.class) {
            return (byte) 0;
        }
        if (primitiveType == short.class) {
            return (short) 0;
        }
        if (primitiveType == int.class) {
            return 0;
        }
        if (primitiveType == long.class) {
            return 0L;
        }
        if (primitiveType == char.class) {
            return (char) 0;
        }
        if (primitiveType == float.class) {
            return 0f;
        }
        if (primitiveType == double.class) {
            return 0d;
        }
        return UNRESOLVABLE;
    }

    /** Writes the code system into every instance field that can hold it. */
    private static void bindCodeSystem(CodeSystemAccessorR5 accessor, CodeSystem codeSystem) {
        for (Class<?> type = accessor.getClass();
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                if (!field.getType().isAssignableFrom(codeSystem.getClass())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, codeSystem);
                } catch (Throwable ignored) {
                    // the constructor did the right thing anyway
                }
            }
        }
    }

    private static String describe(Constructor<?> constructor) {
        return "CodeSystemAccessorR5" + Arrays.toString(constructor.getParameterTypes());
    }
}
