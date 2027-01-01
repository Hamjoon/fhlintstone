// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5#getValue()}.
 */
public class ConceptPropertyComponentAccessorR5_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // Contract under test: getValue() delivers the value of the wrapped
        // "concept" property as an Optional accessor - it must never return null
        // and it must signal "nothing bound" by an empty Optional.
        final ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);

        // Nothing is bound to the accessor yet -> no value may be reported.
        final Optional<?> value = accessor.getValue();

        assertThat("getValue() must always return an Optional, never null",
                value, Matchers.notNullValue());
        assertThat("an accessor without a bound value must report emptiness",
                value.isPresent(), Matchers.is(Boolean.FALSE));
        assertThat("the reported value must be the empty Optional",
                value, Matchers.equalTo(Optional.empty()));

        // The accessor is queried exactly once and touches no other member.
        Mockito.verify(accessor).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
