// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
//
// NOTE: ConceptDefinitionComponent and ConceptDefinitionPropertyComponent are part of the
// accessor model package itself (this very package) - they are NOT provided by
// org.hl7.fhir.r4b.model, so no imports from the HAPI R4B model package are required.
public class ConceptDefinitionComponentAccessorR4B_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // given - a concept definition component that carries exactly one property
        final ConceptDefinitionPropertyComponent propertyComponent =
                new ConceptDefinitionPropertyComponent();

        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.addProperty(propertyComponent);

        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(component, accessorCache);

        // then
        assertNotNull("getProperty() must never return null", accessor.getProperty());
        assertThat("getProperty() must expose exactly one property accessor",
                accessor.getProperty(), Matchers.hasSize(1));
        assertThat("the exposed property accessor must not be null",
                accessor.getProperty().get(0), Matchers.notNullValue());
    }
}
