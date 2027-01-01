// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getProperty_3_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // Arrange: build the accessor under test with a mocked accessor cache
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache);

        // Act
        Object properties = accessor.getProperty();

        // Assert: the accessor always hands out a (possibly empty) immutable list
        assertThat("getProperty() must never return null", properties, Matchers.notNullValue());
        assertThat("getProperty() must return a list of property components",
                properties, Matchers.instanceOf(java.util.List.class));

        java.util.List<?> propertyComponents = (java.util.List<?>) properties;
        for (Object propertyComponent : propertyComponents) {
            assertThat("every exposed property component must not be null",
                    propertyComponent, Matchers.notNullValue());
        }

        // A freshly created accessor carries no values, therefore no property components
        assertEquals("a new accessor exposes no property components", 0, propertyComponents.size());
    }
}
