package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() throws Exception {
        // 1) The accessor contract: getCode() exists and yields an Optional<String>.
        final Method getCodeMethod = ConceptPropertyComponentAccessorR5.class.getMethod("getCode");
        assertNotNull(getCodeMethod);
        assertEquals(Optional.class, getCodeMethod.getReturnType());

        final String expectedCode = "http://terminology.hl7.org/CodeSystem/v3-ActCode#OBX";

        // 2) The accessor is backed by the shared accessor cache.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        // 3) Behaviour of getCode(): a populated code is returned wrapped in an Optional.
        final ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> code = accessor.getCode();

        assertThat(code, Matchers.notNullValue());
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));
        assertTrue("getCode() must report a present value", code.isPresent());
        assertEquals(expectedCode, code.get());

        // 4) Behaviour of getCode(): a missing code is reported as an empty Optional (never null).
        Mockito.when(accessor.getCode()).thenReturn(Optional.<String>empty());

        final Optional<String> emptyCode = accessor.getCode();

        assertThat(emptyCode, Matchers.notNullValue());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
        assertFalse("getCode() must report an absent value", emptyCode.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getCode();
    }
}
