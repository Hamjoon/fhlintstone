package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ConceptSetFilterComponentAccessorR5_getValue_3_SBTest {

    /**
     * Searches the given field in the whole class hierarchy.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Builds the accessor with the required constructor
     * (IAccessorCache, &lt;component&gt;) without needing a compile time
     * dependency on the concrete component type.
     */
    private static ConceptSetFilterComponentAccessorR5 createAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : ConceptSetFilterComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 2 && IAccessorCache.class.equals(params[0])) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            throw new NoSuchMethodException(
                    "No constructor (IAccessorCache, ...) found on "
                            + ConceptSetFilterComponentAccessorR5.class.getName());
        }
        chosen.setAccessible(true);

        Class<?> componentType = chosen.getParameterTypes()[1];
        Object component = Mockito.mock(componentType);

        return (ConceptSetFilterComponentAccessorR5) chosen.newInstance(cache, component);
    }

    @Test
    public void testGetValue() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR5 accessor = createAccessor(cache);

        Field filterField = findField(ConceptSetFilterComponentAccessorR5.class, "filter");
        filterField.setAccessible(true);
        Class<?> filterType = filterField.getType();

        Method hasValueMethod = filterType.getMethod("hasValue");
        Method getValueMethod = filterType.getMethod("getValue");

        // Case 1: the filter holds no value -> Optional.empty()
        Object emptyFilter = Mockito.mock(filterType);
        Mockito.when((Boolean) hasValueMethod.invoke(emptyFilter)).thenReturn(false);
        filterField.set(accessor, emptyFilter);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.empty()));

        // Case 2: the filter holds a value -> Optional.of(value)
        Object valueFilter = Mockito.mock(filterType);
        Mockito.when((Boolean) hasValueMethod.invoke(valueFilter)).thenReturn(true);
        Mockito.when((String) getValueMethod.invoke(valueFilter)).thenReturn("filter-value");
        filterField.set(accessor, valueFilter);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of("filter-value")));
    }
}
