// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ValueSetComposeComponentAccessorR4_getExclude_2_STest {

    @Test
    public void testGetExclude() {
        // given a compose component without any excluded concept
        final ValueSet valueSet = new ValueSet();
        final ValueSetComposeComponent composeComponent = valueSet.addCompose();

        // the accessor needs an accessor cache plus the wrapped compose component
        final ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(null, composeComponent);

        // then the accessor delivers an empty - but never null - list of accessors
        final List<?> excludeWithoutEntries = accessor.getExclude();
        assertThat(excludeWithoutEntries, is(notNullValue()));
        assertTrue("getExclude() must be empty while no concept is excluded",
                excludeWithoutEntries.isEmpty());

        // and when two concepts are marked as excluded ...
        final ValueSet.ConceptSetComponent firstExcluded = composeComponent.addExclude();
        firstExcluded.addConcept().setCode("excluded-code-1").setDisplay("Excluded Code 1");

        final ValueSet.ConceptSetComponent secondExcluded = composeComponent.addExclude();
        secondExcluded.addConcept().setCode("excluded-code-2");

        assertEquals(2, composeComponent.getExclude().size());

        // ... every excluded concept is exposed as its own accessor
        final List<?> exclude = accessor.getExclude();
        assertThat(exclude, is(notNullValue()));
        assertEquals("one accessor per excluded concept expected", 2, exclude.size());
        for (Object each : exclude) {
            assertNotNull("getExclude() must not contain null entries", each);
        }

        // the delivered list mirrors the current state of the wrapped component
        composeComponent.getExclude().remove(0);
        assertEquals(1, accessor.getExclude().size());
    }
}
