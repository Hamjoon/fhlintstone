// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR5_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // given a concept definition carrying exactly one property
        ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        ConceptDefinitionComponent.ConceptPropertyComponent property =
                new ConceptDefinitionComponent.ConceptPropertyComponent();
        property.setSystem("http://terminology.hl7.org/CodeSystem/test-system");
        property.setCode("test-code");
        component.addProperty(property);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(component, cache);

        // when / then the single property is exposed as an accessor
        assertThat(accessor.getProperty(), is(notNullValue()));
        assertThat(accessor.getProperty(), hasSize(1));

        // a definition without any property yields an empty (but never null) list
        ConceptDefinitionComponent emptyComponent = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                new ConceptDefinitionComponentAccessorR5(emptyComponent, cache);

        assertThat(emptyAccessor.getProperty(), is(notNullValue()));
        assertThat(emptyAccessor.getProperty(), hasSize(0));
    }
}
