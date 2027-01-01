// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4#getCode()}.
 */
public class ElementTypeRefComponentAccessorR4_getCode_1_SUTest {

    /** The code that is assigned to the wrapped element and must be handed out by the accessor. */
    private static final String CODE = "http://example.org/CodeSystem/element-types#sample";

    @Test
    public void testGetCode() throws Exception {
        // ElementTypeRefComponentAccessorR4 is a null safe wrapper around the matching HAPI FHIR R4
        // element, therefore the wrapped element type is derived from the accessor's constructor
        // signature (the smallest constructor that accepts the wrapped element is used).
        final Constructor<?> constructor = Arrays
                .stream(ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors())
                .filter(candidate -> Arrays.stream(candidate.getParameterTypes())
                        .anyMatch(ElementTypeRefComponentAccessorR4_getCode_1_SUTest::isWrappedElementType))
                .min(Comparator.comparingInt((Constructor<?> candidate) -> candidate.getParameterCount()))
                .orElseThrow(() -> new AssertionError("No constructor accepting the wrapped element was found."));
        constructor.setAccessible(true);

        final Class<?> elementType = Arrays.stream(constructor.getParameterTypes())
                .filter(ElementTypeRefComponentAccessorR4_getCode_1_SUTest::isWrappedElementType)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No wrapped element type was found."));

        // Arrange: the wrapped element carries the code that is expected to be returned.
        final Object element = elementType.getDeclaredConstructor().newInstance();
        final Method setCode = elementType.getMethod("setCode", String.class);
        setCode.invoke(element, CODE);

        // Remaining constructor arguments (e.g. the accessor cache) are replaced by mocks.
        final Object[] arguments = Arrays.stream(constructor.getParameterTypes())
                .map(type -> isWrappedElementType(type) ? element : Mockito.mock(type))
                .toArray();

        final ElementTypeRefComponentAccessorR4 sut =
                (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);

        // Act
        final Optional<String> code = sut.getCode();

        // Assert
        assertThat("The assigned code must be returned as an Optional.",
                code, Matchers.equalTo(Optional.of(CODE)));
    }

    /**
     * @param type the type of a constructor parameter
     * @return {@code true} if the parameter is the wrapped HAPI element and not a service type such
     *         as the {@link IAccessorCache} or a simple value type.
     */
    private static boolean isWrappedElementType(final Class<?> type) {
        return !IAccessorCache.class.isAssignableFrom(type)
                && !type.isPrimitive()
                && !type.isEnum()
                && !CharSequence.class.isAssignableFrom(type)
                && !Number.class.isAssignableFrom(type)
                && !Boolean.class.isAssignableFrom(type)
                && !Optional.class.isAssignableFrom(type);
    }
}
