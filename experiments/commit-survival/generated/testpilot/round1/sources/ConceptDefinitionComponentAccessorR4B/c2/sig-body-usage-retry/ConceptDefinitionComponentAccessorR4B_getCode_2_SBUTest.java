package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.Coding;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4B_getCode_2_SBUTest {

    @Test
    public void testGetCode() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: the underlying concept carries a code -> Optional holds that code.
        final Coding conceptWithCode = new Coding();
        conceptWithCode.setSystem("http://terminology.hl7.org/CodeSystem/test");
        conceptWithCode.setCode("CODE-42");

        final ConceptDefinitionComponentAccessorR4B accessorWithCode =
                new ConceptDefinitionComponentAccessorR4B(cache, conceptWithCode);

        final Optional<String> codeResult = accessorWithCode.getCode();
        assertThat(codeResult, Matchers.notNullValue());
        assertTrue(codeResult.isPresent());
        assertEquals("CODE-42", codeResult.get());

        // Case 2: the underlying concept has no code -> Optional.empty().
        final Coding conceptWithoutCode = new Coding();

        final ConceptDefinitionComponentAccessorR4B accessorWithoutCode =
                new ConceptDefinitionComponentAccessorR4B(cache, conceptWithoutCode);

        final Optional<String> emptyResult = accessorWithoutCode.getCode();
        assertThat(emptyResult, Matchers.is(Optional.empty()));
        assertFalse(emptyResult.isPresent());
    }
}
