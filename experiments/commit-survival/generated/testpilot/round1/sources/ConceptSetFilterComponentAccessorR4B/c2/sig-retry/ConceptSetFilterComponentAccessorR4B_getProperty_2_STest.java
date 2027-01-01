package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR4B#getProperty()}.
 *
 * <p>The concrete type of the wrapped component does not live in this package, therefore it is
 * resolved reflectively (via the accessor's constructor) instead of being referenced by its simple
 * name. This keeps the test independent of the exact FHIR model package that is used, while the
 * behaviour under test stays the same.</p>
 */
public class ConceptSetFilterComponentAccessorR4B_getProperty_2_STest {

    private static final String EXPECTED_PROPERTY =
            "http://example.org/fhir/StructureDefinition/concept-set-filter-property";

    @Test
    public void testGetProperty() throws Exception {
        // --- case 1: the underlying component carries a property -------------------
        ConceptSetFilterComponentAccessorR4B accessor = accessorWithProperty(EXPECTED_PROPERTY);

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional", property);
        assertTrue("the configured property must be reported as present", property.isPresent());
        assertEquals("the accessor must return the property of the underlying component",
                EXPECTED_PROPERTY, property.get());

        // --- case 2: the underlying component has no property ----------------------
        ConceptSetFilterComponentAccessorR4B emptyAccessor = accessorWithProperty(null);

        Optional<String> emptyProperty = emptyAccessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional", emptyProperty);
        assertFalse("a missing property must be represented by an empty Optional",
                emptyProperty.isPresent());
    }

    // --- helpers -------------------------------------------------------------------

    /**
     * Creates the accessor around a mocked component whose {@code getProperty()} returns
     * {@code property} (or {@code null}, if {@code property} is {@code null}).
     */
    private static ConceptSetFilterComponentAccessorR4B accessorWithProperty(final String property)
            throws Exception {
        final Constructor<?> constructor = componentConstructor();
        final Class<?> componentClass = constructor.getParameterTypes()[0];

        final Object component = Mockito.mock(componentClass);
        Mockito.when(getPropertyMethod(componentClass).invoke(component)).thenReturn(property);

        return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(component);
    }

    private static Constructor<?> componentConstructor() {
        Constructor<?> fallback = null;
        for (final Constructor<?> constructor
                : ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            if (constructor.getParameterCount() != 1) {
                continue;
            }
            final Class<?> parameterType = constructor.getParameterTypes()[0];
            if (hasNoArgMethod(parameterType, "getProperty")) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("No suitable constructor found for "
                    + ConceptSetFilterComponentAccessorR4B.class.getName());
        }
        return fallback;
    }

    private static Method getPropertyMethod(final Class<?> type) throws NoSuchMethodException {
        final Method method = type.getMethod("getProperty");
        method.setAccessible(true);
        return method;
    }

    private static boolean hasNoArgMethod(final Class<?> type, final String name) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }
}
