// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ValueSet;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class ValueSetAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // --- case 1: the wrapped ValueSet carries a name -------------------
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("LOINC Codes");

        ValueSetAccessorR4 accessor = createAccessor(namedValueSet);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional for a named ValueSet",
                name.isPresent());
        assertEquals("LOINC Codes", name.get());

        // --- case 2: the wrapped ValueSet has no name ---------------------
        ValueSet unnamedValueSet = new ValueSet();

        Optional<String> emptyName = createAccessor(unnamedValueSet).getName();

        assertThat(emptyName, Matchers.notNullValue());
        assertFalse("getName() should return an empty Optional for a ValueSet without name",
                emptyName.isPresent());
    }

    /**
     * Creates a {@link ValueSetAccessorR4} wrapping the given {@link ValueSet},
     * independently of the concrete constructor signature of the accessor.
     */
    private static ValueSetAccessorR4 createAccessor(ValueSet valueSet) throws Exception {
        for (Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && parameterTypes[0].isInstance(valueSet)) {
                constructor.setAccessible(true);
                Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = valueSet;
                for (int i = 1; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }

        // fallback: no-argument constructor plus reflective field injection
        Constructor<?> noArgConstructor = ValueSetAccessorR4.class.getDeclaredConstructor();
        noArgConstructor.setAccessible(true);
        ValueSetAccessorR4 accessor = (ValueSetAccessorR4) noArgConstructor.newInstance();
        Field field = ValueSetAccessorR4.class.getDeclaredField("valueSet");
        field.setAccessible(true);
        field.set(accessor, valueSet);
        return accessor;
    }
}
