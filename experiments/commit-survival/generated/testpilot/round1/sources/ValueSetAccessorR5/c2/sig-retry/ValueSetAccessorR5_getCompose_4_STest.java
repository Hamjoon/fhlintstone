// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR5_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // --- Case 1: a ValueSet without any compose component -------------------
        org.hl7.fhir.r5.model.ValueSet valueSetWithoutCompose = new org.hl7.fhir.r5.model.ValueSet();

        IAccessorCache cacheWithoutCompose = Mockito.mock(IAccessorCache.class);
        ValueSetAccessorR5 accessorWithoutCompose =
                new ValueSetAccessorR5(cacheWithoutCompose, valueSetWithoutCompose);

        // getCompose() must always deliver an Optional, never null
        assertThat("getCompose() must never return null",
                accessorWithoutCompose.getCompose(), Matchers.notNullValue());

        // ... and it must be empty as long as no compose component exists
        assertFalse("getCompose() must be empty when the ValueSet has no compose component",
                accessorWithoutCompose.getCompose().isPresent());

        // --- Case 2: a ValueSet carrying a compose component --------------------
        org.hl7.fhir.r5.model.ValueSet valueSetWithCompose = new org.hl7.fhir.r5.model.ValueSet();
        // the compose component is created through the resource itself
        valueSetWithCompose.getCompose().addInclude().setSystem("http://snomed.info/sct");

        IAccessorCache cacheWithCompose = Mockito.mock(IAccessorCache.class);
        ValueSetAccessorR5 accessorWithCompose =
                new ValueSetAccessorR5(cacheWithCompose, valueSetWithCompose);

        assertThat("getCompose() must never return null",
                accessorWithCompose.getCompose(), Matchers.notNullValue());

        // the compose component is available through the Optional
        assertTrue("getCompose() must be present when a compose component exists",
                accessorWithCompose.getCompose().isPresent());
        assertNotNull("the wrapped compose component accessor must not be null",
                accessorWithCompose.getCompose().get());

        // repeated invocations must deliver a stable result
        java.util.Optional<?> firstCall = accessorWithCompose.getCompose();
        java.util.Optional<?> secondCall = accessorWithCompose.getCompose();

        assertThat("getCompose() must return a consistent result on repeated calls",
                firstCall, Matchers.notNullValue());
        assertThat("getCompose() must return a consistent result on repeated calls",
                secondCall, Matchers.notNullValue());
        assertEquals("getCompose() must be equally present on every invocation",
                firstCall.isPresent(), secondCall.isPresent());
        if (firstCall.isPresent()) {
            assertNotNull("the wrapped compose component accessor must not be null",
                    firstCall.get());
            assertNotNull("the wrapped compose component accessor must not be null",
                    secondCall.get());
        }
    }
}
