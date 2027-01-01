// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class ValueSetAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // a value set that carries a name -> getName() must return that name
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Blood Pressure Value Set");
        assertTrue(namedValueSet.hasName());

        // a value set without a name -> getName() must return an empty Optional
        ValueSet unnamedValueSet = new ValueSet();
        assertFalse(unnamedValueSet.hasName());

        IAccessorCache cache = mock(IAccessorCache.class);

        ValueSetAccessorR4 namedAccessor = newAccessor(namedValueSet, cache);
        assertNotNull(namedAccessor);
        Optional<String> namedResult = namedAccessor.getName();
        assertTrue(namedResult.isPresent());
        assertEquals(Optional.of("Blood Pressure Value Set"), namedResult);
        assertEquals("Blood Pressure Value Set", namedResult.get());

        ValueSetAccessorR4 unnamedAccessor = newAccessor(unnamedValueSet, cache);
        assertNotNull(unnamedAccessor);
        Optional<String> unnamedResult = unnamedAccessor.getName();
        assertFalse(unnamedResult.isPresent());
        assertEquals(Optional.empty(), unnamedResult);
    }

    /**
     * Builds the accessor under test. The concrete constructor signature of the
     * accessor (with or without an {@link IAccessorCache}) is resolved reflectively
     * so that the behaviour of {@code getName()} can be verified independently of it.
     */
    private static ValueSetAccessorR4 newAccessor(ValueSet valueSet, IAccessorCache cache) throws Exception {
        Constructor<?>[] constructors = ValueSetAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors, (a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> type = parameterTypes[i];
                if (type.isAssignableFrom(ValueSet.class)) {
                    arguments[i] = valueSet;
                } else if (type.isAssignableFrom(IAccessorCache.class)) {
                    arguments[i] = cache;
                } else if (!type.isPrimitive()) {
                    try {
                        arguments[i] = mock(type);
                    } catch (RuntimeException ex) {
                        usable = false;
                        break;
                    }
                } else {
                    usable = false;
                    break;
                }
            }

            if (!usable) {
                continue;
            }

            constructor.setAccessible(true);
            try {
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                // fall through and try the next candidate constructor
            }
        }

        throw new AssertionError("Unable to instantiate " + ValueSetAccessorR4.class.getName());
    }
}
