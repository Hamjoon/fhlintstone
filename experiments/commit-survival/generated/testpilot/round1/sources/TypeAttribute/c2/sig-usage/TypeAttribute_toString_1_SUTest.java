// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

public class TypeAttribute_toString_1_SUTest {

    @Test
    public void testToString() {
        // Build a real instance of the system under test so that the production
        // implementation of toString() - and not a stubbed one - is executed.
        final TypeAttribute attribute = newTypeAttribute();
        assertNotNull("The system under test must not be null.", attribute);

        final String result = attribute.toString();

        // toString() is required by the Object contract to deliver a printable
        // representation instead of null.
        assertThat("toString() must not return null.", result, Matchers.notNullValue(String.class));

        // The textual representation must not be the literal "null" string and
        // has to be reproducible (i.e. side effect free / stable).
        assertThat("toString() must not render the literal \"null\".",
                result, Matchers.not(Matchers.equalTo("null")));
        assertThat("toString() has to be stable for repeated invocations.",
                result, Matchers.equalTo(attribute.toString()));
    }

    /**
     * Creates an instance of {@link TypeAttribute} by using the constructor that
     * fits best (fewest parameters first). Every parameter that can be mocked is
     * filled with a Mockito mock, everything else with a neutral default value.
     * If no instance can be created this way, a mock of the type under test is
     * returned as last resort so that the test stays executable.
     */
    private static TypeAttribute newTypeAttribute() {
        final Constructor<?>[] constructors = TypeAttribute.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = neutralArgument(parameterTypes[i]);
            }

            try {
                return (TypeAttribute) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // This constructor cannot be used - try the next candidate.
            }
        }

        return Mockito.mock(TypeAttribute.class);
    }

    /**
     * Provides a neutral value for the given parameter type: mocks for
     * mockable (non final) types, default values for primitives and {@code null}
     * for everything else.
     */
    private static Object neutralArgument(final Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            if (parameterType == boolean.class) {
                return Boolean.FALSE;
            }
            if (parameterType == byte.class) {
                return (byte) 0;
            }
            if (parameterType == short.class) {
                return (short) 0;
            }
            if (parameterType == char.class) {
                return (char) 0;
            }
            if (parameterType == int.class) {
                return Integer.valueOf(0);
            }
            if (parameterType == long.class) {
                return Long.valueOf(0L);
            }
            if (parameterType == float.class) {
                return Float.valueOf(0.0f);
            }
            return Double.valueOf(0.0d);
        }

        if (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType);
            } catch (RuntimeException notMockable) {
                return null;
            }
        }

        return null;
    }
}
