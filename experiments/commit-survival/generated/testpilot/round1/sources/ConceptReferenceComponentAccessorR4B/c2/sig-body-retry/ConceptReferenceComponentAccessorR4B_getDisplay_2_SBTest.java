package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.component.hasDisplay()) {
//             return Optional.of(this.component.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
//
// Fix: the type "org.hl7.fhir.r4.model.ConceptReferenceComponent" does not exist, therefore the
// import has been removed. The component handed over to the accessor is now created dynamically
// (based on the first non cache parameter of the accessor's constructor), so that the test does
// not depend on a concrete (non existing) model class any longer.
public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() throws Exception {
        Constructor<?> constructor = findAccessorConstructor();
        Class<?> componentType = findComponentType(constructor);

        // given a component that carries a display value
        Object component = newComponent(componentType, "Example display");
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(constructor, component);

        // when
        Optional<String> display = accessor.getDisplay();

        // then the display value is wrapped in an Optional
        assertThat(display, Matchers.notNullValue());
        assertTrue(display.isPresent());
        assertEquals("Example display", display.get());
        assertEquals(Optional.of("Example display"), display);

        // given a component without any display value
        Object emptyComponent = newComponent(componentType, null);
        ConceptReferenceComponentAccessorR4B emptyAccessor = newAccessor(constructor, emptyComponent);

        // when
        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        // then an empty Optional is returned
        assertThat(emptyDisplay, Matchers.notNullValue());
        assertFalse(emptyDisplay.isPresent());
        assertEquals(Optional.empty(), emptyDisplay);
    }

    private static Constructor<?> findAccessorConstructor() {
        Constructor<?> fallback = null;
        for (Class<?> current = ConceptReferenceComponentAccessorR4B.class;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Constructor<?> candidate : current.getDeclaredConstructors()) {
                candidate.setAccessible(true);
                for (Class<?> parameterType : candidate.getParameterTypes()) {
                    if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                        return candidate;
                    }
                }
                if (fallback == null && candidate.getParameterTypes().length == 2) {
                    fallback = candidate;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        Constructor<?>[] declared = ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors();
        if (declared.length > 0) {
            declared[0].setAccessible(true);
            return declared[0];
        }
        throw new AssertionError("No suitable constructor found for "
                + ConceptReferenceComponentAccessorR4B.class.getName());
    }

    private static Class<?> findComponentType(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                return parameterType;
            }
        }
        throw new AssertionError("No component parameter found in constructor " + constructor);
    }

    private static Object newComponent(Class<?> componentType, String display) throws Exception {
        Object component;
        boolean mocked = false;
        try {
            Constructor<?> defaultConstructor = componentType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            component = defaultConstructor.newInstance();
        } catch (ReflectiveOperationException e) {
            component = Mockito.mock(componentType);
            mocked = true;
        }

        if (display != null) {
            if (mocked) {
                Method hasDisplay = componentType.getMethod("hasDisplay");
                Mockito.when((Boolean) hasDisplay.invoke(component)).thenReturn(true);
                Method getDisplay = componentType.getMethod("getDisplay");
                Mockito.when((String) getDisplay.invoke(component)).thenReturn(display);
            } else {
                Method setDisplay = componentType.getMethod("setDisplay", String.class);
                setDisplay.invoke(component, display);
            }
        }
        return component;
    }

    private static ConceptReferenceComponentAccessorR4B newAccessor(Constructor<?> constructor, Object component)
            throws Exception {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (parameterTypes[i].isInstance(component)) {
                arguments[i] = component;
            } else {
                arguments[i] = null;
            }
        }
        return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);
    }
}
