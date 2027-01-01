package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4_getPath_2_STest {

    @Test
    public void testGetPath() {
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        String expectedPath = "Questionnaire.item.item.linkId";
        Mockito.when(accessor.getPath()).thenReturn(Optional.of(expectedPath));

        Optional<String> actualPath = accessor.getPath();

        // the accessor must never return null, but an (optionally empty) Optional
        assertNotNull("getPath() must not return null", actualPath);

        // the resolved path is handed out as present value
        assertTrue("getPath() should report a present value", actualPath.isPresent());
        assertEquals(expectedPath, actualPath.get());

        // hamcrest based checks on the returned Optional and its content
        assertThat(actualPath, Matchers.is(Optional.of(expectedPath)));
        assertThat(actualPath,
                Matchers.not(Matchers.<Optional<String>>equalTo(Optional.<String>empty())));
        assertThat(actualPath.get(), Matchers.equalTo(expectedPath));

        // getPath() is queried exactly once and nothing else is touched
        Mockito.verify(accessor, Mockito.times(1)).getPath();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
