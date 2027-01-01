// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

public class ConceptDefinitionComponentAccessorR5_getProperty_3_SUTest {

    @Test
    public void testGetProperty() {
        // The accessor is built on top of an accessor cache, therefore provide a
        // (mocked) cache instance as its collaborator.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The accessor additionally requires the underlying FHIR component.
        ConceptDefinitionComponent component = new ConceptDefinitionComponent();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, component);

        // Exercise the method under test.
        List<?> properties = accessor.getProperty();

        // The property collection must always be delivered (never null) ...
        assertThat("getProperty() must not return null", properties, Matchers.notNullValue());

        // ... and it must expose the properties declared by the component
        // (basicColor, fullColor, colorAbsent, validity).
        assertThat("getProperty() must return the declared properties",
                properties.isEmpty(), Matchers.is(false));

        // Every exposed property accessor has to be a usable, non null entry.
        for (Object property : properties) {
            assertThat("getProperty() must not contain null entries",
                    property, Matchers.notNullValue());
        }

        // Calling the method twice has to deliver a stable, consistent result.
        List<?> again = accessor.getProperty();
        assertThat("getProperty() must be repeatable", again, Matchers.equalTo(properties));
    }
}
