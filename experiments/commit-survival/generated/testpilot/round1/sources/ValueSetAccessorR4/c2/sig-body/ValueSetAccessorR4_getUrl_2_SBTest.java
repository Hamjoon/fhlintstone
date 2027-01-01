package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValueSetAccessorR4_getUrl_2_SBTest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/test-value-set";

    @Test
    public void testGetUrl() throws Exception {
        // --- value set that carries a url -------------------------------------
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(VALUE_SET_URL);
        assertTrue("precondition: the value set must have a url", valueSet.hasUrl());

        Optional<String> url = newAccessor(valueSet).getUrl();

        assertTrue("getUrl() must return a value if the value set has a url", url.isPresent());
        assertEquals(VALUE_SET_URL, url.get());

        // --- value set without a url ------------------------------------------
        ValueSet valueSetWithoutUrl = new ValueSet();
        assertFalse("precondition: the value set must not have a url", valueSetWithoutUrl.hasUrl());

        Optional<String> noUrl = newAccessor(valueSetWithoutUrl).getUrl();

        assertFalse("getUrl() must be empty if the value set has no url", noUrl.isPresent());
        assertEquals(Optional.empty(), noUrl);
    }

    /**
     * Builds the accessor under test around the given FHIR value set. Any further
     * constructor argument (e.g. an accessor cache) is satisfied with a mock so that
     * the test does not depend on the concrete constructor signature.
     */
    private static ValueSetAccessorR4 newAccessor(ValueSet valueSet) throws Exception {
        for (Constructor<?> constructor : ValueSetAccessorR4.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean takesValueSet = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(valueSet)) {
                    arguments[i] = valueSet;
                    takesValueSet = true;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    arguments[i] = null;
                }
            }
            if (takesValueSet) {
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No public ValueSetAccessorR4 constructor accepting a ValueSet found");
    }
}
