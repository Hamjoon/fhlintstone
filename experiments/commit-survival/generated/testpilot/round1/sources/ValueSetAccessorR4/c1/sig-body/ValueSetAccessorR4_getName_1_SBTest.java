// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ValueSetAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() {
        // given: a value set that does carry a name
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Vital Signs Value Set");
        assertTrue(namedValueSet.hasName());

        // given: a value set that does not carry a name
        ValueSet unnamedValueSet = new ValueSet();
        assertFalse(unnamedValueSet.hasName());

        // when
        Optional<String> nameOfNamed = newAccessor(namedValueSet).getName();
        Optional<String> nameOfUnnamed = newAccessor(unnamedValueSet).getName();

        // then: the existing name is wrapped into an Optional
        assertNotNull(nameOfNamed);
        assertTrue(nameOfNamed.isPresent());
        assertEquals("Vital Signs Value Set", nameOfNamed.get());
        assertThat(nameOfNamed, Matchers.equalTo(Optional.of("Vital Signs Value Set")));

        // then: a missing name results in an empty Optional
        assertNotNull(nameOfUnnamed);
        assertFalse(nameOfUnnamed.isPresent());
        assertThat(nameOfUnnamed, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds a {@link ValueSetAccessorR4} around the given value set, supplying a mocked
     * {@link IAccessorCache} whenever the accessor expects one.
     */
    private static ValueSetAccessorR4 newAccessor(ValueSet valueSet) {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            boolean acceptsValueSet = false;
            boolean supported = true;
            for (Class<?> parameterType : parameterTypes) {
                if (parameterType.isInstance(valueSet)) {
                    acceptsValueSet = true;
                } else if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                    supported = false;
                    break;
                }
            }
            if (supported && acceptsValueSet) {
                chosen = candidate;
                break;
            }
        }
        assertNotNull("No suitable constructor found for ValueSetAccessorR4", chosen);
        try {
            chosen.setAccessible(true);
            Class<?>[] parameterTypes = chosen.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = parameterTypes[i].isInstance(valueSet)
                        ? valueSet
                        : Mockito.mock(parameterTypes[i]);
            }
            return (ValueSetAccessorR4) chosen.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to instantiate ValueSetAccessorR4", e);
        }
    }
}
