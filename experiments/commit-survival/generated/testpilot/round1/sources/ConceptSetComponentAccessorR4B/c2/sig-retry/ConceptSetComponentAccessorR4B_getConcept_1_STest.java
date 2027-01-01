package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR4B_getConcept_1_STest {

    @Test
    public void testGetConcept() throws Exception {
        // Arrange: a concept set component that carries no <concept> entries at all.
        ConceptSetComponentAccessorR4B accessor = newAccessorForEmptyComponent();

        // Act
        List<?> concepts = accessor.getConcept();

        // Assert: the accessor must always hand out a list (never null) ...
        assertNotNull("getConcept() must never return null", concepts);
        assertThat(concepts, Matchers.instanceOf(List.class));

        // ... which is empty as long as the wrapped component has no concept references ...
        assertTrue("an empty component must yield no concept accessors", concepts.isEmpty());

        // ... and repeated calls deliver the very same, stable result.
        assertEquals(concepts, accessor.getConcept());
    }

    /**
     * Builds an accessor around a freshly created, completely empty component.
     *
     * <p>The concrete component type is resolved reflectively from the accessor's own
     * constructor signature, so this test does not depend on being able to name that
     * model class at compile time.</p>
     */
    private static ConceptSetComponentAccessorR4B newAccessorForEmptyComponent() throws Exception {
        Constructor<?> ctor = findComponentConstructor();
        Class<?>[] params = ctor.getParameterTypes();

        Object component = newEmptyComponent(params[0]);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Object[] args = (params.length == 2)
                ? new Object[] { component, cache }
                : new Object[] { component };

        return (ConceptSetComponentAccessorR4B) ctor.newInstance(args);
    }

    private static Object newEmptyComponent(Class<?> componentType) {
        try {
            Constructor<?> noArg = componentType.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Exception e) {
            // Fall back to a stub if the component cannot be instantiated directly.
            return Mockito.mock(componentType);
        }
    }

    private static Constructor<?> findComponentConstructor() {
        Constructor<?> twoArgFallback = null;

        for (Constructor<?> c : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            c.setAccessible(true);
            Class<?>[] params = c.getParameterTypes();

            if (params.length == 2 && IAccessorCache.class.isAssignableFrom(params[1])) {
                return c;
            }
            if (params.length == 2 && twoArgFallback == null) {
                twoArgFallback = c;
            }
        }

        if (twoArgFallback != null) {
            return twoArgFallback;
        }

        Constructor<?>[] all = ConceptSetComponentAccessorR4B.class.getDeclaredConstructors();
        if (all.length > 0) {
            all[0].setAccessible(true);
            return all[0];
        }

        throw new IllegalStateException("ConceptSetComponentAccessorR4B exposes no usable constructor");
    }
}
