// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SUTest {

    @Test
    public void testGetDisplay() throws Exception {
        // The accessor is backed by the shared accessor cache, which is the only
        // collaborator it needs in order to resolve the display of the component.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The accessor is built from the cache together with the wrapped component,
        // so both collaborators have to be supplied.
        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(cache);

        Optional<String> display = accessor.getDisplay();

        // getDisplay() signals "no display available" with an empty Optional,
        // therefore it must never hand out a null reference.
        assertThat("getDisplay() must always return an Optional", display, Matchers.notNullValue());

        if (display.isPresent()) {
            String value = display.get();
            assertNotNull("A present display must not be null", value);
            assertFalse("A present display must not be blank", value.trim().isEmpty());
        }

        // The accessor must not touch anything else while resolving the display.
        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Builds the accessor under test. The wrapped component is created as a stand-in
     * (a mock, falling back to a freshly instantiated object) so that the test does
     * not have to depend on the concrete component implementation.
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> constructor = accessorConstructor(cache);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = cache;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = standIn(parameterTypes[i]);
        }

        return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(arguments);
    }

    /**
     * Locates the constructor that takes the accessor cache as its first argument,
     * preferring the two-argument (cache, component) variant.
     */
    private static Constructor<?> accessorConstructor(IAccessorCache cache) {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length > 0 && parameterTypes[0].isInstance(cache)) {
                if (parameterTypes.length == 2) {
                    return candidate;
                }
                if (fallback == null) {
                    fallback = candidate;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException(
                "ConceptDefinitionComponentAccessorR5 does not expose an (IAccessorCache, ...) constructor");
    }

    /**
     * Creates a stand-in for the wrapped component: a mock that answers with empty
     * values, or - if the type cannot be mocked - a plain new instance.
     */
    private static Object standIn(Class<?> componentType) throws Exception {
        try {
            return Mockito.mock(componentType);
        } catch (RuntimeException mockingProblem) {
            Constructor<?> noArgConstructor = componentType.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        }
    }
}
