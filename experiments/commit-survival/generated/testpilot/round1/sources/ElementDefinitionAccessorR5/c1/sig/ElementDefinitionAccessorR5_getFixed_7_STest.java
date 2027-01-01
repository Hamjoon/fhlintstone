// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getFixed()
public class ElementDefinitionAccessorR5_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // the accessor needs a cache in order to hand out (cached) nested accessors
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // an element definition that does not carry any fixed[x] value
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.family");

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, accessorCache);

        // getFixed() must always deliver an Optional (never null) ...
        assertThat(accessor.getFixed(), Matchers.notNullValue());

        // ... and since no fixed value has been defined on the element,
        // the returned Optional has to be empty.
        assertThat(accessor.getFixed().isPresent(), Matchers.is(false));
    }
}
