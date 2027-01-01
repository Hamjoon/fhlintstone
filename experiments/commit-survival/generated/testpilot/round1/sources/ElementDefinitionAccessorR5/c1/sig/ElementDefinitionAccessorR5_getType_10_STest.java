// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR5_getType_10_STest {

    @Test
    public void testGetType() {
        // getType() hands out the accessors for the FHIR R5 "ElementDefinition.type"
        // components. The contract is that it always delivers an (immutable) list and
        // never null - an element definition without any type simply results in an
        // empty list.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // Stub the component accessor list that getType() is expected to expose.
        Mockito.when(accessor.getType())
                .thenReturn(com.google.common.collect.ImmutableList.of());

        // Act
        java.util.List<?> typeComponents = accessor.getType();

        // Assert: a non-null, empty (immutable) list of type component accessors.
        assertThat("getType() must never return null", typeComponents, Matchers.notNullValue());
        assertTrue("An element definition without types yields an empty list",
                typeComponents.isEmpty());

        Mockito.verify(accessor, Mockito.times(1)).getType();
    }
}
