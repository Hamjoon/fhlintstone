// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link BaseAccessorR4B#children()}.
 *
 * children() simply forwards every child of the wrapped base accessor through
 * the accessor cache, requesting an {@link IPropertyAccessor} for each of them.
 *
 * Important: the wrapped base reports its children as FHIR
 * {@link Property}s - the accessors are only handed out by the cache. Putting
 * accessors into the list reported by the base leads to a
 * {@link ClassCastException}, because children() casts every element of
 * base.children() to {@link Property} before asking the cache for it.
 */
public class BaseAccessorR4B_children_2_SBTest {

    @Test
    public void testChildren() throws Exception {
        // --- the children that the wrapped base accessor reports -------------
        Property baseChild1 = Mockito.mock(Property.class);
        Property baseChild2 = Mockito.mock(Property.class);
        List<Object> baseChildren = Arrays.asList(baseChild1, baseChild2);

        // --- the accessors the cache resolves those children to --------------
        IPropertyAccessor child1 = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor child2 = Mockito.mock(IPropertyAccessor.class);
        Deque<IPropertyAccessor> remaining = new ArrayDeque<>(Arrays.asList(child1, child2));

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any())).thenAnswer(invocation -> {
            for (Object argument : invocation.getArguments()) {
                if (argument == baseChild1) {
                    return child1;
                }
                if (argument == baseChild2) {
                    return child2;
                }
            }
            // defensive fallback: hand out the next expected accessor
            return remaining.poll();
        });

        // --- instance under test: real implementation, injected collaborators -
        BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field baseField = findField(BaseAccessorR4B.class, "base");
        assertNotNull("BaseAccessorR4B is expected to hold a 'base' field", baseField);
        baseField.setAccessible(true);

        Object base = Mockito.mock(baseField.getType());
        Method childrenMethod = baseField.getType().getMethod("children");
        Mockito.when(childrenMethod.invoke(base)).thenReturn(baseChildren);
        baseField.set(accessor, base);

        Field cacheField = findFieldOfType(BaseAccessorR4B.class, IAccessorCache.class);
        if (cacheField != null) {
            cacheField.setAccessible(true);
            cacheField.set(accessor, cache);
        }

        // --- exercise --------------------------------------------------------
        List<IPropertyAccessor> children = accessor.children();

        // --- verify ----------------------------------------------------------
        assertThat(children, Matchers.contains(child1, child2));
        assertEquals(2, children.size());
        Mockito.verify(cache, Mockito.times(2)).getAccessor(Mockito.any(), Mockito.any());
    }

    /**
     * Looks a declared field up in the given type and all of its super classes.
     */
    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // keep searching in the next super class
            }
        }
        return null;
    }

    /**
     * Looks the first field of the given (or a sub-) type up in the hierarchy.
     */
    private static Field findFieldOfType(Class<?> type, Class<?> fieldType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (fieldType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }
}
