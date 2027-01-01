// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getName()
public class ValueSetAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ValueSet carries a name -------------------
        final org.hl7.fhir.r5.model.ValueSet namedValueSet =
                Mockito.mock(org.hl7.fhir.r5.model.ValueSet.class);
        Mockito.when(namedValueSet.hasName()).thenReturn(true);
        Mockito.when(namedValueSet.getName()).thenReturn("Example ValueSet Name");

        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, namedValueSet);

        final Optional<String> name = accessor.getName();

        assertThat(name, Matchers.not(Matchers.nullValue()));
        assertThat(name.isPresent(), Matchers.is(true));
        assertThat(name.get(), Matchers.equalTo("Example ValueSet Name"));

        // --- case 2: the wrapped ValueSet has no name ----------------------
        final org.hl7.fhir.r5.model.ValueSet unnamedValueSet =
                Mockito.mock(org.hl7.fhir.r5.model.ValueSet.class);
        Mockito.when(unnamedValueSet.hasName()).thenReturn(false);

        final ValueSetAccessorR5 accessorWithoutName =
                new ValueSetAccessorR5(cache, unnamedValueSet);

        final Optional<String> emptyName = accessorWithoutName.getName();

        assertThat(emptyName, Matchers.not(Matchers.nullValue()));
        assertThat(emptyName, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyName.isPresent());

        Mockito.verify(namedValueSet).hasName();
        Mockito.verify(namedValueSet).getName();
        Mockito.verify(unnamedValueSet).hasName();
        Mockito.verify(unnamedValueSet, Mockito.never()).getName();
    }
}
