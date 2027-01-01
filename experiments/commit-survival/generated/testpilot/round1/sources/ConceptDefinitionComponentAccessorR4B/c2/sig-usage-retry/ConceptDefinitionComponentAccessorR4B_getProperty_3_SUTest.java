package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.List;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // the accessor is created through its cache, therefore a (mocked) cache is sufficient here
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the accessor additionally requires the model component it decorates
        ConceptDefinitionComponentAccessorR4B accessor = newAccessor(cache);

        // when the accessor is asked for its properties ...
        List<?> properties = accessor.getProperty();

        // ... it must never hand out null, but a (possibly empty) list of property accessors
        assertThat("getProperty() must always return a list of property accessors",
                properties, Matchers.notNullValue());

        // the delivered properties must be stable, i.e. repeated calls return the same amount of entries
        assertEquals("repeated calls of getProperty() must return the same properties",
                properties.size(), accessor.getProperty().size());
    }

    /**
     * Creates the accessor under test. The constructor expects the cache <em>and</em> the
     * decorated model component, so both arguments are supplied here. The component is
     * created in a way that does not depend on the concrete FHIR model package/version.
     */
    private static ConceptDefinitionComponentAccessorR4B newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> constructor = cacheAwareConstructor();
        constructor.setAccessible(true);
        return (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(cache,
                newComponent(constructor.getParameterTypes()[1]));
    }

    private static Constructor<?> cacheAwareConstructor() {
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.equals(parameterTypes[0])) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "ConceptDefinitionComponentAccessorR4B provides no (IAccessorCache, ...) constructor");
    }

    private static Object newComponent(Class<?> componentType) {
        try {
            // an empty model component is enough - the test only inspects the property list
            return componentType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            // interfaces or abstract model types cannot be instantiated -> fall back to a mock
            return Mockito.mock(componentType, Mockito.RETURNS_SMART_NULLS);
        }
    }
}
