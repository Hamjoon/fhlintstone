package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ElementTypeRefComponentAccessorR4B_getCode_1_SBUTest {

    private static final String EXPECTED_CODE = "type";

    @Test
    public void testGetCode() throws Exception {
        // given a type ref component that carries a code
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();
        typeRefComponent.setCode(EXPECTED_CODE);

        final ElementTypeRefComponentAccessorR4B accessor = newAccessor(typeRefComponent);

        // when the code is requested
        final Optional<String> code = accessor.getCode();

        // then the code is returned
        assertTrue("The code should be present.", code.isPresent());
        assertEquals(EXPECTED_CODE, code.get());

        // and given a type ref component without a code
        final ElementDefinition.TypeRefComponent withoutCode = new ElementDefinition.TypeRefComponent();

        // when the code is requested
        final Optional<String> missingCode = newAccessor(withoutCode).getCode();

        // then no code is returned
        assertFalse("The code should be absent.", missingCode.isPresent());
    }

    private static ElementTypeRefComponentAccessorR4B newAccessor(
            final ElementDefinition.TypeRefComponent typeRefComponent) throws Exception {
        for (final Constructor<?> constructor : ElementTypeRefComponentAccessorR4B.class.getConstructors()) {
            if (constructor.getParameterCount() == 0) {
                continue;
            }
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(typeRefComponent)) {
                    arguments[i] = typeRefComponent;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                } else {
                    arguments[i] = null;
                }
            }
            if (usable) {
                return (ElementTypeRefComponentAccessorR4B) constructor.newInstance(arguments);
            }
        }

        final ElementTypeRefComponentAccessorR4B accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        for (final Field field : ElementTypeRefComponentAccessorR4B.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().isInstance(typeRefComponent)) {
                continue;
            }
            field.setAccessible(true);
            field.set(accessor, typeRefComponent);
            return accessor;
        }
        throw new IllegalStateException("Could not create an ElementTypeRefComponentAccessorR4B.");
    }
}
