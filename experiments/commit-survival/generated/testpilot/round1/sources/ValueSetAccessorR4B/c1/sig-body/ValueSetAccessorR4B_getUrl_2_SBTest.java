package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValueSetAccessorR4B_getUrl_2_SBTest {

    @Test
    public void testGetUrl() {
        final String expectedUrl = "http://www.whoping.de/fhir/ValueSet/example";

        // --- case 1: the underlying value set carries a url -------------------
        ValueSet valueSetWithUrl = new ValueSet();
        valueSetWithUrl.setUrl(expectedUrl);
        assertTrue("precondition: the value set must have a url", valueSetWithUrl.hasUrl());

        ValueSetAccessorR4B accessorWithUrl = new ValueSetAccessorR4B(valueSetWithUrl);

        Optional<String> resultWithUrl = accessorWithUrl.getUrl();
        assertTrue("getUrl() must return a present Optional when the value set has a url",
                resultWithUrl.isPresent());
        assertEquals(expectedUrl, resultWithUrl.get());
        assertEquals(Optional.of(expectedUrl), resultWithUrl);

        // --- case 2: the underlying value set has no url ----------------------
        ValueSet valueSetWithoutUrl = new ValueSet();
        assertFalse("precondition: the value set must not have a url", valueSetWithoutUrl.hasUrl());

        ValueSetAccessorR4B accessorWithoutUrl = new ValueSetAccessorR4B(valueSetWithoutUrl);

        Optional<String> resultWithoutUrl = accessorWithoutUrl.getUrl();
        assertFalse("getUrl() must return an empty Optional when the value set has no url",
                resultWithoutUrl.isPresent());
        assertEquals(Optional.empty(), resultWithoutUrl);
    }
}
