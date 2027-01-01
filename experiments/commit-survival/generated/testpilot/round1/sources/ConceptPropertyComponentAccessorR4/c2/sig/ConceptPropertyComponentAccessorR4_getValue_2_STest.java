// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR4_getValue_2_STest {

    @Test
    public void testGetValue() {
        // given: an accessor that is backed by a mocked accessor cache and that
        // currently has no value available
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(null, cache);

        // when
        Optional<?> value = accessor.getValue();

        // then: getValue() always answers with an Optional (never with null) and,
        // because no value is set, it reports the absence of a value
        assertThat(value, Matchers.notNullValue());
        assertThat(value.isPresent(), Matchers.is(false));
    }
}
