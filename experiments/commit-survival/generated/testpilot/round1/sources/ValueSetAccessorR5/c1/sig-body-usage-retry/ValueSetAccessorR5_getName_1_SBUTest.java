package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // --- case 1: the underlying value set carries a name -------------------
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Local Value Set Name");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, namedValueSet);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertThat(name.isPresent(), Matchers.is(true));
        assertThat(name.get(), Matchers.equalTo("Local Value Set Name"));

        // --- case 2: the underlying value set has no name ----------------------
        ValueSet unnamedValueSet = new ValueSet();

        ValueSetAccessorR5 unnamedAccessor = new ValueSetAccessorR5(cache, unnamedValueSet);

        Optional<String> emptyName = unnamedAccessor.getName();
        Optional<String> expectedEmpty = Optional.empty();

        assertThat(emptyName, Matchers.notNullValue());
        assertThat(emptyName, Matchers.equalTo(expectedEmpty));
    }
}
