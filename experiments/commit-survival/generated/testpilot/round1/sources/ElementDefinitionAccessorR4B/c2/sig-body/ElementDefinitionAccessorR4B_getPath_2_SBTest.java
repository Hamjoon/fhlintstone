// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        // the accessor needs a cache, which is not used by getPath() -> a mock is sufficient
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ElementDefinition does have a path -------------------
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.given");

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        Optional<String> path = accessor.getPath();

        assertThat("getPath() must never return null", path, Matchers.notNullValue());
        assertThat("getPath() must be present when the element has a path",
                path.isPresent(), Matchers.is(true));
        assertThat("getPath() must return the path of the wrapped element",
                path.get(), Matchers.is("Patient.name.given"));

        // --- case 2: the wrapped ElementDefinition has no path ------------------------
        ElementDefinition emptyDefinition = new ElementDefinition();
        assertFalse("precondition: no path set", emptyDefinition.hasPath());

        ElementDefinitionAccessorR4B emptyAccessor =
                new ElementDefinitionAccessorR4B(emptyDefinition, accessorCache);

        Optional<String> emptyPath = emptyAccessor.getPath();

        assertThat("getPath() must never return null", emptyPath, Matchers.notNullValue());
        assertThat("getPath() must return an empty Optional when the element has no path",
                emptyPath, Matchers.is(Optional.empty()));
        assertThat("getPath() must not report a value when the element has no path",
                emptyPath.isPresent(), Matchers.is(false));
    }
}
