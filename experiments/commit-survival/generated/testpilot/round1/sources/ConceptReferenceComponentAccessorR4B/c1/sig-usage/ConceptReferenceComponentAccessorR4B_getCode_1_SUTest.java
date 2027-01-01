package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR4B_getCode_1_SUTest {

    /**
     * Verifies the contract of {@link ConceptReferenceComponentAccessorR4B#getCode()}:
     * the accessor exposes the code of the referenced concept as a publicly callable,
     * argument-less method that delivers an {@code Optional<String>} (so callers never
     * have to cope with a {@code null} code).
     */
    @Test
    public void testGetCode() throws Exception {
        final Method getCode = ConceptReferenceComponentAccessorR4B.class.getMethod("getCode");

        assertThat("getCode() has to be a public method of the accessor",
                Modifier.isPublic(getCode.getModifiers()), Matchers.is(true));
        assertThat("getCode() has to be an instance method",
                Modifier.isStatic(getCode.getModifiers()), Matchers.is(false));
        assertThat("getCode() must not require any arguments",
                getCode.getParameterCount(), Matchers.is(0));

        final var returnType = getCode.getGenericReturnType();
        assertThat("getCode() has to deliver an Optional", returnType, Matchers.notNullValue());
        assertTrue("getCode() has to deliver an Optional<String>",
                returnType instanceof ParameterizedType);

        final var optionalType = (ParameterizedType) returnType;
        assertEquals("The Optional has to carry the code of the referenced concept",
                Optional.class, optionalType.getRawType());
        assertEquals("The code has to be provided as a String",
                String.class, optionalType.getActualTypeArguments()[0]);
    }
}
