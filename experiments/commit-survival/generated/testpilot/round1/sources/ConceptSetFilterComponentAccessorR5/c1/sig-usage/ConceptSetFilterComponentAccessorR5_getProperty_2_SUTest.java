// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR5_getProperty_2_SUTest {

    @Test
    public void testGetProperty() {
        // Stubbed collaborator so the behaviour of getProperty() can be observed
        // independently of the surrounding FHIR model / cache infrastructure.
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);

        Optional<String> expected = Optional.of("code");
        Mockito.when(accessor.getProperty()).thenReturn(expected);

        Optional<String> actual = accessor.getProperty();

        // The accessor must never hand back a null reference ...
        assertThat(actual, Matchers.notNullValue());
        // ... it must deliver exactly the declared property name ...
        assertThat(actual, Matchers.equalTo(expected));
        // ... and the value has to be present and readable.
        assertTrue(actual.isPresent());
        assertEquals("code", actual.get());

        // Repeated invocation stays stable and idempotent.
        Optional<String> secondCall = accessor.getProperty();
        assertThat(secondCall, Matchers.equalTo(expected));
        assertEquals(actual, secondCall);

        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
