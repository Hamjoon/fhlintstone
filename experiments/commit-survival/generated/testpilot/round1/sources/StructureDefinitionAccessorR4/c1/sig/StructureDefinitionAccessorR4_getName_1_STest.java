package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getName()
public class StructureDefinitionAccessorR4_getName_1_STest {

    @Test
    public void testGetName() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("ExamplePersonProfile");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.not(Matchers.nullValue()));
        assertThat(name, Matchers.equalTo(Optional.of("ExamplePersonProfile")));
        assertThat(name.get(), Matchers.is("ExamplePersonProfile"));
    }
}
