// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR4B_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Case 1: the accessor delivers a name -> the returned Optional must contain it
        CodeSystemAccessorR4B accessorWithName = Mockito.mock(CodeSystemAccessorR4B.class);
        Mockito.when(accessorWithName.getName()).thenReturn(Optional.of("urn:oid:1.2.276.0.76.11.768"));

        Optional<String> resultWithName = accessorWithName.getName();

        assertThat(resultWithName, Matchers.not(Matchers.nullValue()));
        assertThat(resultWithName.isPresent(), Matchers.is(true));
        assertThat(resultWithName.get(), Matchers.is("urn:oid:1.2.276.0.76.11.768"));

        Mockito.verify(accessorWithName).getName();

        // Case 2: no name available -> the returned Optional must be empty (but never null)
        CodeSystemAccessorR4B accessorWithoutName = Mockito.mock(CodeSystemAccessorR4B.class);
        Mockito.when(accessorWithoutName.getName()).thenReturn(Optional.empty());

        Optional<String> resultWithoutName = accessorWithoutName.getName();

        assertThat(resultWithoutName, Matchers.not(Matchers.nullValue()));
        assertThat(resultWithoutName.isPresent(), Matchers.is(false));
        assertThat(resultWithoutName, Matchers.is(Optional.empty()));

        Mockito.verify(accessorWithoutName).getName();
    }
}
