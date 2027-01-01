// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

public class ConceptDefinitionComponentAccessorR4_getCode_2_SBUTest {

    @Test
    public void testGetCode() {
        final IAccessorCache cache = mock(IAccessorCache.class);

        // --- Case 1: the wrapped concept carries a code -> the code is returned ---
        final CodeSystem.ConceptDefinitionComponent conceptWithCode =
                new CodeSystem.ConceptDefinitionComponent();
        conceptWithCode.setCode("1234-5");
        conceptWithCode.setDisplay("A display for the concept");

        final ConceptDefinitionComponentAccessorR4 accessorWithCode =
                new ConceptDefinitionComponentAccessorR4(conceptWithCode, cache);

        assertThat(accessorWithCode.getCode(), is(equalTo(Optional.of("1234-5"))));

        // --- Case 2: the wrapped concept has no code -> an empty Optional is returned ---
        final CodeSystem.ConceptDefinitionComponent conceptWithoutCode =
                new CodeSystem.ConceptDefinitionComponent();
        conceptWithoutCode.setDisplay("A display without any code");

        final ConceptDefinitionComponentAccessorR4 accessorWithoutCode =
                new ConceptDefinitionComponentAccessorR4(conceptWithoutCode, cache);

        assertThat(accessorWithoutCode.getCode(), is(equalTo(Optional.<String>empty())));
    }
}
