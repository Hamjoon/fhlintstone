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
        ValueSetAccessorR5 accessorWithoutCompose = new ValueSetAccessorR5(valueSetWithoutCompose);

        // getCompose() must always deliver an Optional, never null
        assertThat("getCompose() must never return null",
                accessorWithoutCompose.getCompose(), Matchers.notNullValue());

        // ... and it must be empty as long as no compose component exists
        assertFalse("getCompose() must be empty when the ValueSet has no compose component",
                accessorWithoutCompose.getCompose().isPresent());

        // --- Case 2: a ValueSet carrying a compose component --------------------
        org.hl7.fhir.r5.model.ValueSet valueSetWithCompose = new org.hl7.fhir.r5.model.ValueSet();
        org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent composeComponent =
                new org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent();
        composeComponent.addInclude().setSystem("http://snomed.info/sct");
        valueSetWithCompose.addCompose(composeComponent);

        ValueSetAccessorR5 accessorWithCompose = new ValueSetAccessorR5(valueSetWithCompose);

        assertThat("getCompose() must never return null",
                accessorWithCompose.getCompose(), Matchers.notNullValue());

        // the compose component is available through the Optional
        assertTrue("getCompose() must be present when a compose component exists",
                accessorWithCompose.getCompose().isPresent());
        assertNotNull("the wrapped compose component accessor must not be null",
                accessorWithCompose.getCompose().get());

        // repeated invocations must deliver a stable result
        assertThat("getCompose() must return a consistent result on repeated calls",
                accessorWithCompose.getCompose(),
                Matchers.is(accessorWithCompose.getCompose()));
        assertEquals("getCompose() must always expose the very same accessor instance",
                accessorWithCompose.getCompose().get(),
                accessorWithCompose.getCompose().get());
    }
}
