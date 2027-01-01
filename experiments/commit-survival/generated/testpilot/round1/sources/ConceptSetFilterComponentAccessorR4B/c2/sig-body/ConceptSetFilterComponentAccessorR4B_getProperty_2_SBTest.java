package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

/**
 * Tests {@link ConceptSetFilterComponentAccessorR4B#getProperty()}.
 *
 * <p>{@code getProperty()} simply forwards to the wrapped concept set filter component:
 * if that component reports a property ({@code hasProperty() == true}) the property value is
 * returned as {@code Optional.of(...)}, otherwise {@code Optional.empty()} is returned.</p>
 */
public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SBTest {

    private static final String PROPERTY = "http://example.org/fhir/CodeSystem/test#someProperty";

    @Test
    public void testGetProperty() throws Exception {
        // Build the accessor around a stubbed concept set filter component so that both
        // branches of getProperty() can be exercised independently.
        Constructor<?> constructor = filterConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        int filterIndex = -1;

        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
            if (isFilter(parameterTypes[i])) {
                filterIndex = i;
            }
        }
        assertTrue("no constructor parameter provides the concept set filter", filterIndex >= 0);

        Class<?> filterType = parameterTypes[filterIndex];
        Object filter = arguments[filterIndex];

        ConceptSetFilterComponentAccessorR4B accessor =
                (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(arguments);
        assertNotNull("the accessor must be created", accessor);

        Method hasProperty = filterType.getMethod("hasProperty");
        Method getProperty = filterType.getMethod("getProperty");

        // 1) the wrapped filter carries no property -> Optional.empty()
        Mockito.when(hasProperty.invoke(filter)).thenReturn(false);
        assertEquals(Optional.empty(), accessor.getProperty());

        // 2) the wrapped filter carries a property -> Optional.of(property)
        Mockito.when(hasProperty.invoke(filter)).thenReturn(true);
        Mockito.when(getProperty.invoke(filter)).thenReturn(PROPERTY);
        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
    }

    /**
     * Returns the constructor of the accessor that receives the wrapped concept set filter component.
     */
    private static Constructor<?> filterConstructor() {
        for (Constructor<?> constructor : ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (isFilter(parameterType)) {
                    constructor.setAccessible(true);
                    return constructor;
                }
            }
        }
        throw new AssertionError("ConceptSetFilterComponentAccessorR4B does not accept a concept set filter");
    }

    /**
     * A concept set filter component is the type offering the no-arg methods used by
     * {@code getProperty()}: {@code hasProperty()} and {@code getProperty()}.
     */
    private static boolean isFilter(Class<?> type) {
        return hasNoArgMethod(type, "hasProperty") && hasNoArgMethod(type, "getProperty");
    }

    private static boolean hasNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }
}
