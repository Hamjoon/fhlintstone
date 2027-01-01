// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getBaseDefinition()
public class StructureDefinitionAccessorR4_getBaseDefinition_5_STest {

    @Test
    public void testGetBaseDefinition() {
        // given
        final String expectedBaseDefinition = "http://hl7.org/fhir/StructureDefinition/Patient";

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition(expectedBaseDefinition);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, accessorCache);

        // when
        Optional<String> baseDefinition = accessor.getBaseDefinition();

        // then
        assertThat("getBaseDefinition() must return a present value",
                baseDefinition, Matchers.notNullValue());
        assertThat(baseDefinition, Matchers.is(Matchers.equalTo(Optional.of(expectedBaseDefinition))));
        assertEquals(expectedBaseDefinition, baseDefinition.get());
    }
}
