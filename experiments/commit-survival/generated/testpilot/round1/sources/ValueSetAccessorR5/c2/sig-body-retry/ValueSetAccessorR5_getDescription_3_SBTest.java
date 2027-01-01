package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.valueSet.hasDescription()) {
//             return Optional.of(this.valueSet.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getDescription_3_SBTest {

    /**
     * The accessor requires an {@code IAccessorCache} plus the {@link ValueSet}.
     * The cache is created reflectively so that this test does not depend on the
     * concrete package/name of the cache type - it only matters that the accessor
     * is constructed with two arguments (cache first, value set second).
     */
    private static ValueSetAccessorR5 newAccessor(ValueSet valueSet) {
        try {
            Constructor<?> chosen = null;
            for (Constructor<?> candidate : ValueSetAccessorR5.class.getDeclaredConstructors()) {
                Class<?>[] params = candidate.getParameterTypes();
                if (params.length == 2 && params[1].isAssignableFrom(valueSet.getClass())) {
                    chosen = candidate;
                    break;
                }
            }
            if (chosen == null) {
                throw new IllegalStateException(
                        "No constructor (cache, ValueSet) found on " + ValueSetAccessorR5.class.getName());
            }
            chosen.setAccessible(true);

            Object[] args = new Object[2];
            Class<?> cacheType = chosen.getParameterTypes()[0];
            if (cacheType.isInterface() || !Modifier.isFinal(cacheType.getModifiers())) {
                try {
                    args[0] = Mockito.mock(cacheType);
                } catch (Throwable t) {
                    args[0] = null;
                }
            } else {
                args[0] = null;
            }
            args[1] = valueSet;

            return (ValueSetAccessorR5) chosen.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not instantiate ValueSetAccessorR5", e);
        }
    }

    @Test
    public void testGetDescription() {
        // --- case 1: the value set carries a description -------------------
        ValueSet valueSetWithDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithDescription.hasDescription()).thenReturn(true);
        Mockito.when(valueSetWithDescription.getDescription()).thenReturn("A short value set description");

        ValueSetAccessorR5 accessor = newAccessor(valueSetWithDescription);

        Optional<String> description = accessor.getDescription();

        assertTrue("description should be present", description.isPresent());
        assertEquals("A short value set description", description.get());
        assertThat(description, is(equalTo(Optional.of("A short value set description"))));

        // --- case 2: the value set has no description ----------------------
        ValueSet valueSetWithoutDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithoutDescription.hasDescription()).thenReturn(false);

        ValueSetAccessorR5 emptyAccessor = newAccessor(valueSetWithoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertFalse("description should be absent", emptyDescription.isPresent());
        assertThat(emptyDescription, is(equalTo(Optional.<String>empty())));

        // the accessor must never read the description itself when none exists
        Mockito.verify(valueSetWithoutDescription, Mockito.never()).getDescription();
    }
}
