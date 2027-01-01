package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotSame;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4B#getExclude()}.
 */
public class ValueSetComposeComponentAccessorR4B_getExclude_2_STest {

    @Test
    public void testGetExclude() {
        // The accessor needs an accessor cache to build (and cache) the nested accessors.
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Build a compose component that contains two excluded concept set components.
        final ValueSet.ValueComposeComponent compose = new ValueSet.ValueComposeComponent();

        final ValueSet.ConceptSetComponent firstExcluded = new ValueSet.ConceptSetComponent();
        firstExcluded.setExclude(true);
        compose.addExclude(firstExcluded);

        final ValueSet.ConceptSetComponent secondExcluded = new ValueSet.ConceptSetComponent();
        secondExcluded.setExclude(true);
        compose.addExclude(secondExcluded);

        final ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(compose, accessorCache);

        final ImmutableList<?> exclude = accessor.getExclude();

        // Every excluded concept set component is exposed as its own accessor.
        assertThat(exclude, Matchers.notNullValue());
        assertThat(exclude, Matchers.hasSize(2));
        assertThat(exclude.get(0), Matchers.notNullValue());
        assertThat(exclude.get(1), Matchers.notNullValue());
        assertNotSame(exclude.get(0), exclude.get(1));
    }
}
