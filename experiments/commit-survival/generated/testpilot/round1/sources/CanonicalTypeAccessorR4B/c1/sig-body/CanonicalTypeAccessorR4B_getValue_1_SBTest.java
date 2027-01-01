package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class CanonicalTypeAccessorR4B_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        final String expectedValue = "http://fhlintstone.de/StructureDefinition/patient";
        // switch which can be flipped in order to exercise both branches of getValue()
        final boolean[] valuePresent = { true };

        // stub for the collaborator that is held in the "canonicalType" field
        Answer<Object> canonicalTypeBehaviour = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String methodName = invocation.getMethod().getName();
                if ("hasValue".equals(methodName)) {
                    return valuePresent[0];
                }
                if ("getValue".equals(methodName)) {
                    return valuePresent[0] ? expectedValue : null;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };

        // instance under test, real method implementations are used
        CanonicalTypeAccessorR4B accessor = Mockito.withSettings()
                .defaultAnswer(Mockito.CALLS_REAL_METHODS)
                .mock(CanonicalTypeAccessorR4B.class);

        // locate the "canonicalType" field (also checking the super classes)
        Class<?> declaringType = CanonicalTypeAccessorR4B.class;
        Field canonicalTypeField = null;
        while (canonicalTypeField == null && declaringType != null) {
            try {
                canonicalTypeField = declaringType.getDeclaredField("canonicalType");
            } catch (NoSuchFieldException e) {
                declaringType = declaringType.getSuperclass();
            }
        }
        assertNotNull("The accessor has to hold the canonical type", canonicalTypeField);
        canonicalTypeField.setAccessible(true);
        canonicalTypeField.set(accessor,
                Mockito.withSettings().defaultAnswer(canonicalTypeBehaviour).mock(canonicalTypeField.getType()));

        // 1) the canonical type carries a value -> the value is wrapped
        Optional<String> result = accessor.getValue();
        assertThat("getValue() must wrap the value of the canonical type",
                result, Matchers.equalTo(Optional.of(expectedValue)));
        assertThat("getValue() must not return an empty result",
                result.isPresent(), Matchers.is(true));
        assertEquals(expectedValue, result.get());

        // 2) the canonical type carries no value -> an empty Optional is returned
        valuePresent[0] = false;
        Optional<String> emptyResult = accessor.getValue();
        assertThat("getValue() must be empty if the canonical type has no value",
                emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyResult.isPresent());
    }
}
