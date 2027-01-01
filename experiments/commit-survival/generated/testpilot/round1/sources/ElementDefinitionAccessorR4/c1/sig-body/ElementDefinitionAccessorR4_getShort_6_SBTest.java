// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getShort()
// @Override
//     public Optional<String> getShort() {
//         if (this.elementDefinition.hasShort()) {
//             return Optional.of(this.elementDefinition.getShort());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getShort_6_SBTest {

    @Test
    public void testGetShort() throws Exception {
        // given an element definition that carries a short
        ElementDefinition withShort = new ElementDefinition();
        withShort.setShort("A short description of the element");

        ElementDefinitionAccessorR4 accessorWithShort = createAccessor(withShort);

        // when asking for the short
        Optional<String> shortValue = accessorWithShort.getShort();

        // then the short is wrapped into an Optional
        assertTrue("getShort() must return a present Optional if the element has a short",
                shortValue.isPresent());
        assertEquals("A short description of the element", shortValue.get());

        // and given an element definition without a short
        ElementDefinition withoutShort = new ElementDefinition();

        // when asking for the short
        Optional<String> emptyShort = createAccessor(withoutShort).getShort();

        // then an empty Optional is returned
        assertFalse("getShort() must return an empty Optional if the element has no short",
                emptyShort.isPresent());
    }

    /**
     * Creates an {@link ElementDefinitionAccessorR4} around the given element definition,
     * supplying mocked values for any further required constructor arguments.
     */
    private static ElementDefinitionAccessorR4 createAccessor(ElementDefinition elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsElementDefinition = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (ElementDefinition.class.equals(parameterTypes[i])) {
                    arguments[i] = elementDefinition;
                    acceptsElementDefinition = true;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = mock(IAccessorCache.class);
                } else {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
            }

            if (acceptsElementDefinition) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException(
                "ElementDefinitionAccessorR4 provides no constructor accepting an ElementDefinition");
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
