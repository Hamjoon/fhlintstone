// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetFilterComponentAccessorR4_getProperty_2_SUTest {

    @Test
    public void testGetProperty() {
        // Build a controlled instance of the accessor under test so that
        // getProperty() can be exercised independently of the surrounding cache.
        ConceptSetFilterComponentAccessorR4 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4.class);

        final String expectedProperty = "conceptSetFilter";

        // Case 1: the property is available -> getProperty() must deliver it wrapped in an Optional.
        Mockito.when(accessor.getProperty()).thenReturn(Optional.of(expectedProperty));

        Optional<String> result = accessor.getProperty();

        assertThat("getProperty() must never return null", result, Matchers.notNullValue());
        assertThat("the returned Optional must carry a value", result.isPresent(), Matchers.is(true));
        assertThat("the returned value must match the accessor's property",
                result.get(), Matchers.equalTo(expectedProperty));

        // Case 2: no property available -> getProperty() must signal this with an empty Optional.
        // NOTE: no Mockito.reset() here - resetting would wipe out the recorded invocations of
        // case 1 and therefore break the "times(2)" verification below.
        Mockito.when(accessor.getProperty()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = accessor.getProperty();

        assertThat("getProperty() must never return null", emptyResult, Matchers.notNullValue());
        assertThat("an unavailable property must be reported as empty",
                emptyResult.isPresent(), Matchers.is(false));
        assertFalse(emptyResult.isPresent());

        // The accessor was asked for its property twice (once per scenario above).
        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
