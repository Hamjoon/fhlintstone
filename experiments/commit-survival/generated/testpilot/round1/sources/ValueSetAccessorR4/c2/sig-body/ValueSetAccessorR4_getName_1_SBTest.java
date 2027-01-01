package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class ValueSetAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // --- a value set that carries a name -----------------------------------
        final ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("A very nice value set");
        assertTrue(namedValueSet.hasName());

        final ValueSetAccessorR4 namedAccessor = newValueSetAccessor(namedValueSet);

        assertTrue("getName() must return a value for a named value set",
                namedAccessor.getName().isPresent());
        assertEquals("A very nice value set", namedAccessor.getName().get());
        assertThat(namedAccessor.getName(),
                Matchers.equalTo(Optional.of("A very nice value set")));

        // --- a value set without any name --------------------------------------
        final ValueSet unnamedValueSet = new ValueSet();
        assertFalse(unnamedValueSet.hasName());

        final ValueSetAccessorR4 unnamedAccessor = newValueSetAccessor(unnunnamedValueSetGuard(unnamedValueSet));

        assertFalse("getName() must be empty for a value set without a name",
                unnamedAccessor.getName().isPresent());
        assertThat(unnamedAccessor.getName(),
                Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Small guard so that the second value set is never modified accidentally.
     */
    private static ValueSet unnunnamedValueSetGuard(final ValueSet valueSet) {
        return valueSet;
    }

    /**
     * Creates the accessor for the given value set. The concrete constructor
     * signature (with or without an {@link de.fhlintstone.accessors.IAccessorCache})
     * is resolved dynamically so that the test stays independent of it.
     */
    private static ValueSetAccessorR4 newValueSetAccessor(final ValueSet valueSet) throws Exception {
        for (final Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsValueSet = false;
            boolean supported = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (ValueSet.class.isAssignableFrom(parameterType)) {
                    arguments[i] = valueSet;
                    acceptsValueSet = true;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == int.class) {
                    arguments[i] = Integer.valueOf(0);
                } else if (parameterType == long.class) {
                    arguments[i] = Long.valueOf(0L);
                } else {
                    supported = false;
                    break;
                }
            }

            if (supported && acceptsValueSet) {
                constructor.setAccessible(true);
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Unable to instantiate "
                + ValueSetAccessorR4.class.getName());
    }
}
