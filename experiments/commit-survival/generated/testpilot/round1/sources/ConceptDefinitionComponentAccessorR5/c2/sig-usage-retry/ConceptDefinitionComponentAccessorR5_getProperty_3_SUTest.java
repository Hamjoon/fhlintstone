// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getProperty_3_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // Arrange: build the accessor under test with a mocked accessor cache
        // and a mocked backing component (the constructor needs both arguments)
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptDefinitionComponent component = Mockito.mock(ConceptDefinitionComponent.class);
        Mockito.when(component.getProperty()).thenReturn(new ArrayList<>());

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, component);

        // Act
        Object properties = accessor.getProperty();

        // Assert: the accessor always hands out a (possibly empty) immutable list
        assertThat("getProperty() must never return null", properties, Matchers.notNullValue());
        assertThat("getProperty() must return a list of property components",
                properties, Matchers.instanceOf(List.class));

        List<?> propertyComponents = (List<?>) properties;
        for (Object propertyComponent : propertyComponents) {
            assertThat("every exposed property component must not be null",
                    propertyComponent, Matchers.notNullValue());
        }

        // A freshly created accessor carries no values, therefore no property components
        assertEquals("a new accessor exposes no property components", 0, propertyComponents.size());
    }
}
