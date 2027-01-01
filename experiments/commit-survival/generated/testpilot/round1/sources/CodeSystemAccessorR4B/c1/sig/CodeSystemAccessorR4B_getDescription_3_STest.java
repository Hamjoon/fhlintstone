// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getDescription()
public class CodeSystemAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        final String expectedDescription = "This code system defines the codes used for the status of an order.";

        CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of(expectedDescription));

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("a described code system must yield a present Optional", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));

        Mockito.verify(accessor).getDescription();
    }
}
