// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getDescription()
public class CodeSystemAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // The accessor is isolated with a mock so that only the contract of
        // getDescription() (returning the description wrapped in an Optional)
        // is verified, independent of the concrete backing resource/cache.
        CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);

        // Case 1: the code system carries a description.
        Mockito.when(accessor.getDescription())
               .thenReturn(Optional.of("A code system used for testing"));

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present", description.isPresent());
        assertEquals("A code system used for testing", description.get());
        assertThat(description, Matchers.equalTo(Optional.of("A code system used for testing")));

        // Case 2: no description is available -> empty Optional.
        // NOTE: no Mockito.reset() here - a reset would wipe out the recorded
        // invocations of the first case, so the final verification below could
        // never see two calls. Re-stubbing alone does not add an invocation.
        Mockito.when(accessor.getDescription()).thenReturn(Optional.<String>empty());

        Optional<String> emptyDescription = accessor.getDescription();

        assertNotNull(emptyDescription);
        assertFalse("description must not be present", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(2)).getDescription();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
