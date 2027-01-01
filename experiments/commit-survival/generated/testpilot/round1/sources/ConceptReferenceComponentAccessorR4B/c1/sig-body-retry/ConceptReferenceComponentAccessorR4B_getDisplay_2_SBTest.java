package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Verifies {@link ConceptReferenceComponentAccessorR4B#getDisplay()}.
 *
 * <p>The wrapped component is not addressed by a hard coded type: the component class
 * behind the accessor is resolved from the accessor's constructor signature
 * {@code (IAccessorCache, ConceptReferenceComponent)}, so the test does not depend on
 * the package the component class is declared in.</p>
 */
public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBTest {

    /** Returns the accessor constructor {@code (IAccessorCache, <component>)}. */
    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 2) {
                continue;
            }
            if ("ConceptReferenceComponent".equals(parameters[1].getSimpleName())) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        assertNotNull("ConceptReferenceComponentAccessorR4B must provide a (IAccessorCache, component) constructor",
                fallback);
        return fallback;
    }

    /**
     * Builds a component whose {@code hasDisplay()} answers {@code display != null}
     * and whose {@code getDisplay()} answers {@code display}.
     */
    private static Object newComponent(Class<?> componentType, String display) throws Exception {
        try {
            Object mock = Mockito.mock(componentType);
            Method hasDisplay = componentType.getMethod("hasDisplay");
            Method getDisplay = componentType.getMethod("getDisplay");

            Mockito.when((Boolean) hasDisplay.invoke(mock)).thenReturn(display != null);
            if (display != null) {
                Mockito.when((String) getDisplay.invoke(mock)).thenReturn(display);
            }
            return mock;
        } catch (RuntimeException notMockable) {
            Object real = componentType.getDeclaredConstructor().newInstance();
            if (display != null) {
                componentType.getMethod("setDisplay", String.class).invoke(real, display);
            }
            return real;
        }
    }

    @Test
    public void testGetDisplay() throws Exception {
        Constructor<?> constructor = accessorConstructor();
        Class<?> componentType = constructor.getParameterTypes()[1];
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the wrapped component carries a display -> Optional.of(display) ---
        Object componentWithDisplay = newComponent(componentType, "Headache");

        ConceptReferenceComponentAccessorR4B accessorWithDisplay =
                (ConceptReferenceComponentAccessorR4B) constructor.newInstance(cache, componentWithDisplay);

        Optional<String> displayResult = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", displayResult);
        assertTrue("A present display must be wrapped in an Optional", displayResult.isPresent());
        assertEquals("Headache", displayResult.get());
        assertThat(displayResult, Matchers.equalTo(Optional.of("Headache")));

        // --- Case 2: the wrapped component has no display -> Optional.empty() ---
        Object componentWithoutDisplay = newComponent(componentType, null);

        ConceptReferenceComponentAccessorR4B accessorWithoutDisplay =
                (ConceptReferenceComponentAccessorR4B) constructor.newInstance(cache, componentWithoutDisplay);

        Optional<String> emptyResult = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyResult);
        assertFalse("A missing display must result in an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
    }
}
