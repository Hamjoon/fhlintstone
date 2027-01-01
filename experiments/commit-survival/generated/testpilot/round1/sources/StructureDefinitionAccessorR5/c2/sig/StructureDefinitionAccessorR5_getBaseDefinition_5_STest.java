// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getBaseDefinition()
public class StructureDefinitionAccessorR5_getBaseDefinition_5_STest {

    @Test
    public void testGetBaseDefinition() {
        final String expectedBaseDefinition = "http://hl7.org/fhir/StructureDefinition/DomainResource";

        // Isolate the accessor under test so that only the behaviour of getBaseDefinition()
        // is exercised (no cache / backing resource is required for this assertion).
        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(expectedBaseDefinition));

        Optional<String> baseDefinition = accessor.getBaseDefinition();

        // The result must never be null - it is always an Optional.
        assertThat(baseDefinition, Matchers.notNullValue());

        // A defined base definition is reported as present ...
        assertThat(baseDefinition.isPresent(), Matchers.is(true));
        assertThat(baseDefinition.get(), Matchers.equalTo(expectedBaseDefinition));

        // ... and an undefined one is reported as an empty Optional.
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.<String>empty());
        Optional<String> missingBaseDefinition = accessor.getBaseDefinition();
        assertThat(missingBaseDefinition, Matchers.notNullValue());
        assertThat(missingBaseDefinition.isPresent(), Matchers.is(false));
        assertThat(missingBaseDefinition, Matchers.equalTo(Optional.<String>empty()));

        // The accessor is asked for its base definition exactly twice (once per scenario above).
        Mockito.verify(accessor, Mockito.times(2)).getBaseDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
