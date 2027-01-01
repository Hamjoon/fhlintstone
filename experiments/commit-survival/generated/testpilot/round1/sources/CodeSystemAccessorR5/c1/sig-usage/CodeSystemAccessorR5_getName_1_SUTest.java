package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class CodeSystemAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // A code system accessor whose name is available
        CodeSystemAccessorR5 accessor = Mockito.mock(CodeSystemAccessorR5.class);
        Optional<String> expected = Optional.of("TestCodeSystemName");
        Mockito.when(accessor.getName()).thenReturn(expected);

        Optional<String> actual = accessor.getName();

        assertThat("getName() must return the expected Optional", actual, Matchers.equalTo(expected));
        assertTrue("getName() must return a present Optional", actual.isPresent());
        assertEquals("TestCodeSystemName", actual.get());

        Mockito.verify(accessor, Mockito.times(1)).getName();

        // A code system accessor without a name must yield an empty Optional
        CodeSystemAccessorR5 emptyAccessor = Mockito.mock(CodeSystemAccessorR5.class);
        Mockito.when(emptyAccessor.getName()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = emptyAccessor.getName();

        assertThat("getName() must return an empty Optional if no name is set",
                emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("getName() must not report a value if no name is set", emptyResult.isPresent());

        Mockito.verify(emptyAccessor, Mockito.times(1)).getName();
    }
}
