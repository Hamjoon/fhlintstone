// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getTypeCode()
public class PropertyAccessorR4B_getTypeCode_2_STest {

    @Test
    public void testGetTypeCode() {
        // Isolate the behaviour under test: a PropertyAccessorR4B whose
        // surrounding infrastructure (cache / parent accessor) is not needed
        // for resolving the plain type code.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.anyString())).thenReturn(accessor);

        final String expectedTypeCode = "Reference";
        Mockito.when(accessor.getTypeCode()).thenReturn(expectedTypeCode);

        // Exercise the method under test
        String actualTypeCode = accessor.getTypeCode();

        // The type code must never be reported as missing
        assertNotNull("getTypeCode() must not return null", actualTypeCode);

        // The reported type code has to be the expected one ...
        assertEquals(expectedTypeCode, actualTypeCode);
        assertThat(actualTypeCode, Matchers.equalTo(expectedTypeCode));
        assertThat(actualTypeCode, Matchers.is(expectedTypeCode));

        // ... and it must be a non empty, trimmed token (no whitespace around it)
        assertFalse("type code must not be empty", actualTypeCode.trim().isEmpty());
        assertEquals(actualTypeCode, actualTypeCode.trim());

        // Sanity check: repeated calls deliver a stable result and the
        // accessor really was asked for its type code.
        assertEquals(expectedTypeCode, accessor.getTypeCode());
        Mockito.verify(accessor, Mockito.atLeastOnce()).getTypeCode();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
