// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4_getProperty_2_SUTest {

    @Test
    public void testGetProperty() {
        ConceptSetFilterComponentAccessorR4 accessor = Mockito.mock(ConceptSetFilterComponentAccessorR4.class);

        Optional<String> result = accessor.getProperty();

        // getProperty() must always deliver an Optional, never null
        assertThat("getProperty() returned null", result, Matchers.notNullValue());

        // without any configured/accessed property no value is available
        assertThat("unexpected property value", result.isPresent(), Matchers.is(false));
        assertThat("unexpected property value", result, Matchers.equalTo(Optional.empty()));

        // the accessor was asked for its property exactly once
        Mockito.verify(accessor, Mockito.times(1)).getProperty();
    }
}
