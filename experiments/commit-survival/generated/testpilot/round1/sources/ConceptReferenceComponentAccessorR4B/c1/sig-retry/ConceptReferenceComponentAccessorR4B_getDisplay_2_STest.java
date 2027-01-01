// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getDisplay()
public class ConceptReferenceComponentAccessorR4B_getDisplay_2_STest {

    @Test
    public void testGetDisplay() throws Exception {
        // Arrange: determine the component type the accessor expects (it is not visible
        // to this test class, therefore it is resolved from the accessor's constructor)
        Class<?> componentType = resolveComponentType();
        assertNotNull("Could not determine the component type of the accessor", componentType);

        Object component = Mockito.mock(componentType);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final String expectedDisplay = "Reference to the requested concept";
        Method getDisplayOnComponent = findNoArgMethod(componentType, "getDisplay");
        assertNotNull("The component type must provide a getDisplay() method", getDisplayOnComponent);
        Mockito.when(getDisplayOnComponent.invoke(component)).thenReturn(expectedDisplay);

        // Act: wrap the component in the R4B accessor and read the display
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(component, cache);

        Optional<String> display = accessor.getDisplay();

        // Assert: the display is handed out as a present Optional carrying the component's value
        assertNotNull("getDisplay() must never return null", display);
        assertThat(display, Matchers.equalTo(Optional.of(expectedDisplay)));
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.equalTo(expectedDisplay));

        // The accessor simply forwards the value, so the underlying component is queried
        Mockito.verify(component, Mockito.atLeastOnce()).toString(); // sanity check on the mock
        Mockito.verifyNoMoreInteractions(cache);
    }

    private static Class<?> resolveComponentType() {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (Class<?> parameterType : parameterTypes) {
                if (!IAccessorCache.class.isAssignableFrom(parameterType)
                        && !parameterType.isPrimitive()
                        && !Class.class.equals(parameterType)) {
                    return parameterType;
                }
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterTypes().length == 0
                    && !Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }
}
