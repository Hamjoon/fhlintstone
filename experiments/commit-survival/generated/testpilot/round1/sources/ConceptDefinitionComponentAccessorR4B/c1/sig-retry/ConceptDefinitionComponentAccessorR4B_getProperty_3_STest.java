// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4B_getProperty_3_STest {

    /**
     * Builds the accessor with a mocked cache and a freshly created (empty) component.
     * The component type is resolved from the accessor's constructor so that the test
     * does not depend on the concrete model package of the underlying FHIR structure.
     */
    private ConceptDefinitionComponentAccessorR4B createAccessor() throws Exception {
        // The accessor is created with a (mocked) cache so that no external state is used.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?> targetConstructor = null;
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.isAssignableFrom(parameterTypes[0])) {
                targetConstructor = candidate;
                break;
            }
        }

        assertNotNull("The accessor must offer a constructor taking a cache and a component",
                targetConstructor);

        Class<?> componentType = targetConstructor.getParameterTypes()[1];

        Object component;
        try {
            Constructor<?> componentConstructor = componentType.getDeclaredConstructor();
            componentConstructor.setAccessible(true);
            component = componentConstructor.newInstance();
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException
                | InvocationTargetException e) {
            // Fall back to a mock if the component cannot be instantiated directly.
            component = Mockito.mock(componentType);
        }

        targetConstructor.setAccessible(true);
        return (ConceptDefinitionComponentAccessorR4B) targetConstructor.newInstance(cache, component);
    }

    @Test
    public void testGetProperty() throws Exception {
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor();

        // getProperty() must always deliver a usable, immutable list ...
        assertThat("getProperty() must never return null",
                accessor.getProperty(),
                Matchers.notNullValue());

        // ... and for a freshly created accessor without any concept properties it is empty.
        assertThat("A new accessor exposes no concept properties",
                accessor.getProperty(),
                Matchers.<Object>empty());

        // Calling it twice must stay stable (no side effects, same content).
        Object firstCall = accessor.getProperty();
        Object secondCall = accessor.getProperty();

        assertThat("getProperty() must be repeatable and side effect free",
                secondCall,
                Matchers.equalTo(firstCall));

        assertThat("getProperty() must still be empty on repeated calls",
                accessor.getProperty(),
                Matchers.<Object>empty());
    }
}
