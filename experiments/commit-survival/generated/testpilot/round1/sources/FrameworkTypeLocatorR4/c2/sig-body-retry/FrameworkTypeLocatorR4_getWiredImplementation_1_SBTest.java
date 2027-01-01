// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * FIX: the previous revision imported {@code com.squareup.javapoet.TypeName}.
 * That package is not available on the test class path, so the test could not be
 * compiled ("package com.squareup.javapoet does not exist").
 *
 * The behaviour under test does not require the concrete type token: it only requires
 * that a wired URI yields a value, that the mapping is stable/idempotent, that the
 * FHIRPath alias resolves to the very same value and that an unmapped URI yields no
 * value. Therefore the returned value is handled generically (Object / Optional<?>),
 * which keeps the test independent of any third party type representation.
 */
public class FrameworkTypeLocatorR4_getWiredImplementation_1_SBTest {

    private static final String STRUCTURE_DEFINITION_STRING =
            "http://hl7.org/fhir/StructureDefinition/string";
    private static final String FHIR_PATH_SYSTEM_STRING =
            "http://hl7.org/fhirpath/System.String";
    private static final String VALUE_SET_ADMINISTRATIVE_GENDER =
            "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String NOT_WIRED =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    /**
     * The locator is only used as a carrier for the (static) curated mapping,
     * therefore a mock delegating to the real implementation is sufficient.
     */
    private static FrameworkTypeLocatorR4 newCut() {
        final FrameworkTypeLocatorR4 cut = Mockito.mock(FrameworkTypeLocatorR4.class);
        Mockito.when(cut.getWiredImplementation(Mockito.anyString())).thenCallRealMethod();
        return cut;
    }

    @Test
    public void testGetWiredImplementation() {
        final FrameworkTypeLocatorR4 cut = newCut();

        // --- wired primitive type -------------------------------------------------
        final Object stringType = cut.getWiredImplementation(STRUCTURE_DEFINITION_STRING);
        assertThat("a wired resource URI must yield a result", stringType, Matchers.notNullValue());
        assertTrue("the result must carry a value", carriesValue(stringType));
        assertFalse("the wired type must not be void", isVoid(stringType));

        // the very same URI resolves to the very same type when called twice
        assertEquals("the same URI must resolve to the same type",
                stringType, cut.getWiredImplementation(STRUCTURE_DEFINITION_STRING));

        // --- equivalent FHIRPath type resolves to the same Java type ---------------
        final Object fhirPathStringType = cut.getWiredImplementation(FHIR_PATH_SYSTEM_STRING);
        assertEquals("the FHIRPath alias must resolve to the same type",
                stringType, fhirPathStringType);

        // --- wired value set -------------------------------------------------------
        final Object genderType = cut.getWiredImplementation(VALUE_SET_ADMINISTRATIVE_GENDER);
        assertThat("a wired value set must yield a result", genderType, Matchers.notNullValue());
        assertTrue("the value set result must carry a value", carriesValue(genderType));
        assertNotEquals("the value set must map to a different type than the primitive string",
                stringType, genderType);

        // --- not wired -------------------------------------------------------------
        final Object unwired = cut.getWiredImplementation(NOT_WIRED);
        assertFalse("an unmapped URI must not carry a value", carriesValue(unwired));
        if (unwired instanceof Optional) {
            assertFalse("an unmapped URI must yield an empty Optional",
                    ((Optional<?>) unwired).isPresent());
        }

        // --- sanity check on the untouched mock behaviour --------------------------
        assertNull("sanity: an unstubbed mock call returns null",
                Mockito.mock(FrameworkTypeLocatorR4.class).getWiredImplementation(NOT_WIRED));
    }

    /** True if the returned value (directly or wrapped in an Optional) is present. */
    private static boolean carriesValue(final Object result) {
        if (result == null) {
            return false;
        }
        if (result instanceof Optional) {
            return ((Optional<?>) result).isPresent();
        }
        return true;
    }

    /** Unwraps an Optional, if necessary. */
    private static Object unwrap(final Object result) {
        if (result instanceof Optional) {
            final Optional<?> optional = (Optional<?>) result;
            return optional.isPresent() ? optional.get() : null;
        }
        return result;
    }

    /** True if nothing or the "void" type token was returned. */
    private static boolean isVoid(final Object result) {
        final Object value = unwrap(result);
        return value == null || "void".equals(String.valueOf(value));
    }
}
