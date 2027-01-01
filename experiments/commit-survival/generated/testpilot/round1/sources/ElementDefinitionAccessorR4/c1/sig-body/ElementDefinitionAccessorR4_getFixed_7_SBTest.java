package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class ElementDefinitionAccessorR4_getFixed_7_SBTest {

    @Test
    public void testGetFixed() {
        // --- element definition that does have a fixed value -------------------
        // deep stubs make sure that elementDefinition.getFixed() returns a
        // non null value without the test having to know the concrete type
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        // the cache hands out a mock for every accessor type that is requested
        IAccessorCache cache = Mockito.mock(IAccessorCache.class,
                invocation -> Mockito.mock((Class<?>) invocation.getArgument(1)));

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(elementDefinition, cache);

        Optional<?> result = accessor.getFixed();

        assertThat("getFixed() must return a present Optional when the element definition has a fixed value",
                result.isPresent(), Matchers.is(true));
        assertNotNull("the accessor wrapped in the Optional must not be null", result.orElse(null));

        Mockito.verify(elementDefinition).hasFixed();
        Mockito.verify(elementDefinition).getFixed();

        // --- element definition without a fixed value --------------------------
        ElementDefinition withoutFixed = Mockito.mock(ElementDefinition.class);
        Mockito.when(withoutFixed.hasFixed()).thenReturn(false);

        ElementDefinitionAccessorR4 emptyAccessor = new ElementDefinitionAccessorR4(withoutFixed, cache);

        assertFalse("getFixed() must return an empty Optional when the element definition has no fixed value",
                emptyAccessor.getFixed().isPresent());
        Mockito.verify(withoutFixed, Mockito.never()).getFixed();
    }
}
