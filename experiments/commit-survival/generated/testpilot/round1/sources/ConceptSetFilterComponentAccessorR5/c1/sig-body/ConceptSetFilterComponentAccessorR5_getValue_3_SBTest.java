package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ConceptSetFilterComponentAccessorR5_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(cache);

        Field filterField = ConceptSetFilterComponentAccessorR5.class.getDeclaredField("filter");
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
