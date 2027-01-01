// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR4_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        // The accessor needs an accessor cache for creating nested accessors.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the ElementDefinition carries no pattern at all ---------
        ElementDefinition withoutPattern = new ElementDefinition();
        withoutPattern.setId("ElementDefinition.withoutPattern");
        withoutPattern.setPath("Patient.name");

        ElementDefinitionAccessorR4 accessorWithoutPattern =
                new ElementDefinitionAccessorR4(withoutPattern, cache);

        Optional<?> resultWithoutPattern = accessorWithoutPattern.getPattern();

        // getPattern() must always deliver an Optional (never null) ...
        assertNotNull("getPattern() must never return null", resultWithoutPattern);
        assertThat(resultWithoutPattern, Matchers.instanceOf(Optional.class));
        // ... and it must be empty as long as no pattern is defined.
        assertFalse("getPattern() must be empty if no pattern is defined",
                resultWithoutPattern.isPresent());
        assertEquals("getPattern() must be Optional.empty() if no pattern is defined",
                Optional.empty(), resultWithoutPattern);

        // --- Case 2: the ElementDefinition defines a pattern -----------------
        ElementDefinition withPattern = new ElementDefinition();
        withPattern.setId("ElementDefinition.withPattern");
        withPattern.setPath("Patient.name.family");
        withPattern.setPattern(new StringType("Doe"));

        ElementDefinitionAccessorR4 accessorWithPattern =
                new ElementDefinitionAccessorR4(withPattern, cache);

        Optional<?> resultWithPattern = accessorWithPattern.getPattern();

        assertNotNull("getPattern() must never return null", resultWithPattern);
        assertThat(resultWithPattern, Matchers.instanceOf(Optional.class));
        assertTrue("getPattern() must be present if a pattern is defined",
                resultWithPattern.isPresent());
        // Repeated calls have to stay stable (no side effects, no state loss).
        assertEquals("getPattern() must deliver a stable result",
                resultWithPattern, accessorWithPattern.getPattern());
    }
}
