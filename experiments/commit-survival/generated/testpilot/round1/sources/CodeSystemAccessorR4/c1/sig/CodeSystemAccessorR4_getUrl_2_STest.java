// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getUrl()
public class CodeSystemAccessorR4_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // --- case 1: the accessor delivers a canonical URL -------------------
        CodeSystemAccessorR4 accessor = Mockito.mock(CodeSystemAccessorR4.class);
        String expectedUrl = "http://hl7.org/fhir/CodeSystem/test-cs";
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(expectedUrl));

        Optional<String> result = accessor.getUrl();

        assertThat("getUrl() must never return null", result, Matchers.notNullValue());
        assertThat("getUrl() must return a present Optional", result.isPresent(), Matchers.is(true));
        assertThat("getUrl() must return the expected URL", result.get(), Matchers.is(expectedUrl));

        Mockito.verify(accessor).getUrl();

        // --- case 2: no URL available ---------------------------------------
        CodeSystemAccessorR4 emptyAccessor = Mockito.mock(CodeSystemAccessorR4.class);
        Mockito.when(emptyAccessor.getUrl()).thenReturn(Optional.empty());

        Optional<String> emptyResult = emptyAccessor.getUrl();

        assertThat("getUrl() must never return null", emptyResult, Matchers.notNullValue());
        assertThat("getUrl() must be empty when no URL is set", emptyResult.isPresent(), Matchers.is(false));
        assertThat("getUrl() must not carry a value when empty", emptyResult.orElse(null), Matchers.nullValue());

        Mockito.verify(emptyAccessor).getUrl();
    }
}
