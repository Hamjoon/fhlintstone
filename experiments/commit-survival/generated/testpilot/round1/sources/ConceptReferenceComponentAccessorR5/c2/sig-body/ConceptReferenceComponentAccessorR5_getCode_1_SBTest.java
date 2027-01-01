// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR5_getCode_1_SBTest {

    private static final String CODE = "urn:oid:2.16.756.5.3530.155.1.1.1";

    @Test
    public void testGetCode() throws Exception {
        // The component type the accessor delegates to (resolved without hard coding its name).
        Class<?> componentType = resolveComponentType();
        assertNotNull("Could not resolve the component type of ConceptReferenceComponentAccessorR5", componentType);

        // given: the underlying component carries a code
        Object component = Mockito.mock(componentType);
        stubComponent(componentType, component, true, CODE);

        ConceptReferenceComponentAccessorR5 accessor = newAccessor(componentType, component);

        // when / then
        Optional<String> code = accessor.getCode();
        assertThat("getCode() must report a value when the component has a code",
                code.isPresent(), Matchers.is(true));
        assertThat("getCode() must return the code of the component",
                code.get(), Matchers.is(CODE));

        // given: the underlying component carries no code at all
        Object emptyComponent = Mockito.mock(componentType);
        stubComponent(componentType, emptyComponent, false, null);

        ConceptReferenceComponentAccessorR5 emptyAccessor = newAccessor(componentType, emptyComponent);

        // when / then
        assertThat("getCode() must be empty when the component has no code",
                emptyAccessor.getCode(), Matchers.is(Optional.<String>empty()));
    }

    /** Stubs {@code hasCode()} and {@code getCode()} of the mocked component. */
    private static void stubComponent(Class<?> componentType, Object component, boolean hasCode, String code)
            throws Exception {
        Method hasCodeMethod = componentType.getMethod("hasCode");
        hasCodeMethod.setAccessible(true);
        Boolean hasCodeResult = (Boolean) hasCodeMethod.invoke(component);
        Mockito.when(hasCodeResult).thenReturn(hasCode);

        Method getCodeMethod = componentType.getMethod("getCode");
        getCodeMethod.setAccessible(true);
        String codeResult = (String) getCodeMethod.invoke(component);
        Mockito.when(codeResult).thenReturn(code);
    }

    /** Creates the accessor around the given (mocked) component. */
    private static ConceptReferenceComponentAccessorR5 newAccessor(Class<?> componentType, Object component)
            throws Exception {
        Constructor<?> best = null;
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            if (accepts(constructor.getParameterTypes(), componentType)
                    && (best == null || constructor.getParameterCount() < best.getParameterCount())) {
                best = constructor;
            }
        }

        if (best != null) {
            best.setAccessible(true);
            Class<?>[] parameterTypes = best.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(componentType)) {
                    arguments[i] = component;
                } else if (!parameterTypes[i].isPrimitive()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }
            return (ConceptReferenceComponentAccessorR5) best.newInstance(arguments);
        }

        // Fallback: no-argument constructor plus reflective injection of the component.
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                constructor.setAccessible(true);
                ConceptReferenceComponentAccessorR5 instance =
                        (ConceptReferenceComponentAccessorR5) constructor.newInstance();
                for (Field field : ConceptReferenceComponentAccessorR5.class.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && field.getType().isInstance(component)) {
                        field.setAccessible(true);
                        field.set(instance, component);
                        break;
                    }
                }
                return instance;
            }
        }

        throw new IllegalStateException("No usable constructor for ConceptReferenceComponentAccessorR5");
    }

    private static boolean accepts(Class<?>[] parameterTypes, Class<?> componentType) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isAssignableFrom(componentType)) {
                return true;
            }
        }
        return false;
    }

    private static Class<?> resolveComponentType() {
        for (Field field : ConceptReferenceComponentAccessorR5.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (readsCode(field.getType())) {
                return field.getType();
            }
        }
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (readsCode(parameterType)) {
                    return parameterType;
                }
            }
        }
        return null;
    }

    private static boolean readsCode(Class<?> type) {
        try {
            Method hasCode = type.getMethod("hasCode");
            Method getCode = type.getMethod("getCode");
            return (hasCode.getReturnType() == Boolean.TYPE || hasCode.getReturnType() == Boolean.class)
                    && getCode.getReturnType() == String.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
