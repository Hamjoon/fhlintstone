// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

// de.fhlintstone.accessors.model.ResourceAccessorR4B
// public Optional<String> getId()
public class ResourceAccessorR4B_getId_1_STest {

    private static final String RESOURCE_ID = "resource-id";

    @Test
    public void testGetId() throws Exception {
        ResourceAccessorR4B accessor = newResourceAccessor();

        Optional<String> id = accessor.getId();

        // getId() is part of the accessor contract and must always deliver an
        // Optional (empty when no identifier is available, never null).
        assertThat("getId() must never return null", id, is(notNullValue()));
    }

    /**
     * Builds a usable {@link ResourceAccessorR4B} instance without depending on one
     * concrete constructor signature: every declared constructor is tried with
     * harmless placeholder arguments, the first one that can be invoked wins.
     * <p>
     * Constructors requiring more arguments are tried first, and every non primitive
     * parameter receives a meaningful placeholder (a mocked {@link Resource} for the
     * wrapped FHIR resource, a plain string for {@code String}, ...). Passing {@code null}
     * for the wrapped resource made {@code getId()} dereference a null reference, which is
     * exactly what this placeholder avoids.
     */
    private static ResourceAccessorR4B newResourceAccessor() throws ReflectiveOperationException {
        Constructor<?>[] constructors = ResourceAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount).reversed());

        ReflectiveOperationException lastFailure = null;

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }

            try {
                ResourceAccessorR4B accessor = (ResourceAccessorR4B) constructor.newInstance(arguments);
                ensureResourceIsPresent(accessor);
                return accessor;
            } catch (ReflectiveOperationException e) {
                lastFailure = e;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("ResourceAccessorR4B does not declare any constructor");
    }

    /**
     * Safety net: if the accessor keeps the wrapped resource in a field and that field is
     * still {@code null} (e.g. a constructor without arguments was used), fill it with a
     * mock so that {@code getId()} can be exercised without a {@link NullPointerException}.
     */
    private static void ensureResourceIsPresent(ResourceAccessorR4B accessor) {
        if (accessor == null) {
            return;
        }
        for (Field field : ResourceAccessorR4B.class.getDeclaredFields()) {
            if (!Resource.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (field.get(accessor) == null) {
                    field.set(accessor, Mockito.mock(field.getType()));
                }
            } catch (RuntimeException | IllegalAccessException ignored) {
                // not critical - the constructor based instantiation already worked
            }
        }
    }

    private static Object sampleValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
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
        if (type == double.class) {
            return 0.0d;
        }
        if (type == String.class) {
            return RESOURCE_ID;
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        return mock(type);
    }

    /**
     * Creates a mock for any non primitive type; for the wrapped FHIR resource the mock is
     * prepared so that {@code hasId()} / {@code getId()} deliver a stable answer.
     */
    private static Object mock(Class<?> type) {
        try {
            Object mock = Mockito.mock(type);
            if (Resource.class.isAssignableFrom(type)) {
                Resource resource = (Resource) mock;
                Mockito.when(resource.hasId()).thenReturn(true);
                Mockito.when(resource.getId()).thenReturn(RESOURCE_ID);
            }
            return mock;
        } catch (Throwable t) {
            // e.g. final classes without the inline mock maker - fall back to null
            return null;
        }
    }
}
