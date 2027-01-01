package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptReferenceComponentAccessorR5#getCode()}.
 *
 * <p>Fix: the previous version contained the import
 * {@code import org.hl7.fhir.r5.model.ConceptReferenceComponent;}, but no such class exists in the
 * FHIR R5 model. The component type used here is the one living in this very package
 * ({@code de.fhlintstone.accessors.model.ConceptReferenceComponent}), which is the type the
 * accessor under test is built upon - therefore the bogus import has been removed and the
 * component is referenced without an (incorrect) import.</p>
 */
public class ConceptReferenceComponentAccessorR5_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the component carries no coding at all -> Optional.empty() ---
        final ConceptReferenceComponent emptyComponent = new ConceptReferenceComponent();
        assertFalse("precondition: component must not have a code", emptyComponent.hasCode());

        final ConceptReferenceComponentAccessorR5 emptyAccessor =
                new ConceptReferenceComponentAccessorR5(emptyComponent, cache);

        final Optional<String> emptyResult = emptyAccessor.getCode();
        assertNotNull("getCode() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertFalse("an empty component must result in an empty Optional", emptyResult.isPresent());

        // --- case 2: the component carries a coding -> the code of that coding ---
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.addCoding(
                new Coding(
                        "http://terminology.hl7.org/CodeSystem/test-cs",
                        "test-code",
                        "A test code"));
        assertTrue("precondition: component must have a code", component.hasCode());

        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(component, cache);

        final Optional<String> result = accessor.getCode();
        assertNotNull("getCode() must never return null", result);
        assertThat(result, Matchers.equalTo(Optional.of("test-code")));
        assertTrue("the code must be present", result.isPresent());
        assertEquals("test-code", result.get());
    }
}
