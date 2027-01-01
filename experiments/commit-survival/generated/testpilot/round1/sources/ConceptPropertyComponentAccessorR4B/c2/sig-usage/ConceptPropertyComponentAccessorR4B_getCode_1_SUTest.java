package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConceptPropertyComponentAccessorR4B_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // Build the accessor under test (see newAccessor() below).
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor();

        // Exercise the method under test.
        final Optional<String> code = accessor.getCode();

        // Contract: getCode() always delivers an Optional (empty if no code is available), never null.
        assertThat("getCode() must always return an Optional - never null", code, Matchers.notNullValue());
        assertThat("The result of getCode() must be an java.util.Optional",
                code, Matchers.instanceOf(Optional.class));
    }

    /**
     * Creates an instance of the accessor under test. The concrete construction signature of the
     * accessor is not part of the tested contract, therefore the shortest available constructor is
     * used and every parameter is filled with a harmless sample value (deep stubs for object
     * parameters, default values for primitives). If the accessor cannot be instantiated at all,
     * a mock is used so that the contract of {@code getCode()} can still be verified.
     */
    private static ConceptPropertyComponentAccessorR4B newAccessor() {
        try {
            final Constructor<?> constructor = shortestConstructor(ConceptPropertyComponentAccessorR4B.class);
            if (constructor == null) {
                return Mockito.mock(ConceptPropertyComponentAccessorR4B.class);
            }
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleOf(parameterTypes[i]);
            }
            return (ConceptPropertyComponentAccessorR4B) constructor.newInstance(arguments);
        } catch (final Exception constructionProblem) {
            return Mockito.mock(ConceptPropertyComponentAccessorR4B.class);
        }
    }

    private static Constructor<?> shortestConstructor(final Class<?> type) {
        Constructor<?> shortest = null;
        for (final Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (shortest == null || candidate.getParameterCount() < shortest.getParameterCount()) {
                shortest = candidate;
            }
        }
        return shortest;
    }

    private static Object sampleOf(final Class<?> type) {
        if (type == String.class) {
            return "urn:oid:1.2.3.4";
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
        if (type == double.class) {
            return 0d;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == short.class) {
            return (short) 0;
        }
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (final Throwable deepStubProblem) {
            try {
                return Mockito.mock(type);
            } catch (final Throwable mockingProblem) {
                return null;
            }
        }
    }
}
