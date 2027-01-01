// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.hl7.fhir.r5.model.StructureDefinition;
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

    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetBaseDefinition() {
        // given a structure definition that declares a base definition
        StructureDefinition definition = new StructureDefinition();
        definition.setBaseDefinition(BASE_DEFINITION);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(definition, cache);

        // when the base definition is requested
        Optional<String> baseDefinition = accessor.getBaseDefinition();

        // then it is returned as a present Optional carrying the declared value
        assertThat(baseDefinition, Matchers.notNullValue());
        assertThat(baseDefinition.isPresent(), Matchers.is(true));
        assertThat(baseDefinition, Matchers.equalTo(Optional.of(BASE_DEFINITION)));
        assertEquals(BASE_DEFINITION, baseDefinition.get());

        // and a definition without a base definition yields an empty Optional
        StructureDefinition definitionWithoutBase = new StructureDefinition();
        StructureDefinitionAccessorR5 accessorWithoutBase =
                new StructureDefinitionAccessorR5(definitionWithoutBase, cache);

        Optional<String> missingBaseDefinition = accessorWithoutBase.getBaseDefinition();
        assertThat(missingBaseDefinition, Matchers.notNullValue());
        assertThat(missingBaseDefinition.isPresent(), Matchers.is(false));
        assertThat(missingBaseDefinition, Matchers.equalTo(Optional.<String>empty()));
    }
}
