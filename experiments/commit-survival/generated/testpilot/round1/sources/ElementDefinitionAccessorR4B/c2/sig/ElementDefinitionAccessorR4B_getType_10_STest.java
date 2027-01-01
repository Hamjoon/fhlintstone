// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.FHIRAllTypes;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR4B_getType_10_STest {

    @Test
    public void testGetType() {
        // The accessor needs a cache to resolve/attach nested accessors.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Build a minimal ElementDefinition that carries exactly one type component.
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.addType(new TypeRefComponent(FHIRAllTypes.STRING));

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        // getType() must always deliver a (possibly empty) list, never null.
        assertNotNull("getType() must not return null", accessor.getType());

        // Every declared type component has to be exposed exactly once.
        assertThat("getType() must expose all declared type components",
                accessor.getType(), Matchers.hasSize(1));

        // The wrapped component accessors must be usable (not null) ...
        assertThat("the wrapped type component accessor must not be null",
                accessor.getType().get(0), Matchers.notNullValue());

        // ... and the returned list must be an immutable snapshot of the model.
        assertSame("repeated calls must return a stable view of the same type components",
                accessor.getType(), accessor.getType());
    }
}
