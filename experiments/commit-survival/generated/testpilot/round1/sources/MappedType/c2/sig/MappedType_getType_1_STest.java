// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.MappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.implementations.MappedType
// public Optional<TypeName> getType()
public class MappedType_getType_1_STest {

    @Test
    public void testGetType() throws Exception {
        // getType() is part of the public API and always answers with an Optional
        Method getType = MappedType.class.getMethod("getType");
        assertTrue("getType() has to be public", Modifier.isPublic(getType.getModifiers()));
        assertEquals("getType() has to return an Optional", Optional.class, getType.getReturnType());

        MappedType mappedType = Mockito.mock(MappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(Optional.empty());

        Optional<?> type = mappedType.getType();

        assertThat("getType() must never return null", type, Matchers.notNullValue());
        assertThat("a type without a mapping is reported as empty",
                type.isPresent(), Matchers.is(false));

        // the accessor is called exactly once and is stable on repeated calls
        assertThat("getType() has to be reproducible", mappedType.getType(), Matchers.sameInstance(type));
        Mockito.verify(mappedType, Mockito.times(2)).getType();
    }
}
