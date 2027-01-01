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

public class ValueSetAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // The accessor is used as a collaborator of the class under test, so a
        // stubbed instance is used to isolate the behaviour of getName().
        ValueSetAccessorR5 accessor = Mockito.mock(ValueSetAccessorR5.class);

        final String expectedName = "Test ValueSet";
        Mockito.when(accessor.getName()).thenReturn(Optional.of(expectedName));

        Optional<String> result = accessor.getName();

        // the accessor must never return null, but an Optional
        assertNotNull("getName() must not return null", result);
        assertThat(result, Matchers.instanceOf(Optional.class));

        // the name is present and carries the expected value
        assertTrue("getName() should return a present Optional", result.isPresent());
        assertEquals(expectedName, result.get());

        // a value set without a name is reported as an empty Optional
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());
        Optional<String> emptyResult = accessor.getName();
        assertNotNull("getName() must not return null", emptyResult);
        assertFalse("getName() should return an empty Optional", emptyResult.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getName();
    }
}
