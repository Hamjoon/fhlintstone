// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // Arrange: the accessor needs an accessor cache to resolve its referenced concepts
        // and the referenced component itself.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(cache);

        // Act
        Optional<String> display = accessor.getDisplay();

        // Assert: getDisplay() always delivers an Optional (never null) ...
        assertThat("getDisplay() must never return null", display, Matchers.notNullValue());
        assertThat("getDisplay() must return an Optional", display, Matchers.instanceOf(Optional.class));

        // ... and whenever a display text is available it must be a meaningful, non blank value.
        display.ifPresent(value ->
                assertThat("available display text must not be blank", value.trim(), Matchers.not(Matchers.emptyString())));

        // The accessor stays usable, repeated calls deliver a consistent result.
        Optional<String> displayAgain = accessor.getDisplay();
        assertThat(displayAgain, Matchers.notNullValue());
        assertThat(displayAgain, Matchers.equalTo(display));
    }

    /**
     * Builds the accessor under test using its (IAccessorCache, component) constructor.
     * The concrete component type is resolved from the constructor signature so that the
     * test does not depend on the exact (possibly nested) component class name.
     */
    private static ConceptReferenceComponentAccessorR4B newAccessor(final IAccessorCache cache) {
        try {
            for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length != 2 || !IAccessorCache.class.isAssignableFrom(parameterTypes[0])) {
                    continue;
                }
                constructor.setAccessible(true);
                Object component = newValue(parameterTypes[1]);
                return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(cache, component);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new AssertionError("Unable to create ConceptReferenceComponentAccessorR4B", e);
        }
        throw new AssertionError("No (IAccessorCache, ...) constructor found on ConceptReferenceComponentAccessorR4B");
    }

    private static Object newValue(final Class<?> type) {
        if (type.isInterface() || type.isPrimitive() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (ReflectiveOperationException e) {
            return Mockito.mock(type);
        }
    }
}
