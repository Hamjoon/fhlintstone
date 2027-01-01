package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConceptPropertyComponentAccessorR5_getCode_1_SBTest {

    /**
     * The single argument constructor of the accessor - its parameter type is the
     * property type the accessor works on.
     */
    private static Constructor<?> propertyConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor :
                ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() != 1) {
                continue;
            }
            if (Modifier.isPublic(constructor.getModifiers())) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        if (fallback != null) {
            fallback.setAccessible(true);
            return fallback;
        }
        throw new IllegalStateException("No single argument constructor found on "
                + ConceptPropertyComponentAccessorR5.class.getName());
    }

    /**
     * Creates a mock of the property type the accessor expects. The concrete type is
     * derived from the constructor signature, therefore no import of that type is needed.
     */
    private static Object mockProperty(final boolean hasCode, final String code) throws Exception {
        Class<?> propertyType = propertyConstructor().getParameterTypes()[0];
        return Mockito.mock(propertyType, (InvocationOnMock invocation) -> {
            switch (invocation.getMethod().getName()) {
                case "hasCode":
                    return hasCode;
                case "getCode":
                    return code;
                default:
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    private static ConceptPropertyComponentAccessorR5 accessorFor(Object property) throws Exception {
        return (ConceptPropertyComponentAccessorR5) propertyConstructor().newInstance(property);
    }

    @Test
    public void testGetCode() throws Exception {
        // given a property that carries a code
        Object property = mockProperty(true, "urn:oid:1.2.276.0.39804050470123");

        ConceptPropertyComponentAccessorR5 accessor = accessorFor(property);

        // when
        Optional<String> code = accessor.getCode();

        // then the code of the property is returned
        assertTrue("getCode() must return a value if the property has a code", code.isPresent());
        assertEquals("urn:oid:1.2.276.0.39804050470123", code.get());

        // and a property without a code leads to an empty optional
        Object propertyWithoutCode = mockProperty(false, null);

        ConceptPropertyComponentAccessorR5 emptyAccessor = accessorFor(propertyWithoutCode);

        Optional<String> emptyCode = emptyAccessor.getCode();

        assertFalse("getCode() must be empty if the property has no code", emptyCode.isPresent());
        assertEquals(Optional.empty(), emptyCode);
    }
}
