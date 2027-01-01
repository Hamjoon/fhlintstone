// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getName()
public class ValueSetAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // given
        final String expectedName = "Test ValueSet Name";
        ValueSet valueSet = new ValueSet();
        valueSet.setName(expectedName);

        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(valueSet);

        // when
        Optional<String> actualName = accessor.getName();

        // then
        assertThat(actualName.isPresent(), Matchers.is(true));
        assertThat(actualName.get(), Matchers.equalTo(expectedName));
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(expectedName)));
    }
}
