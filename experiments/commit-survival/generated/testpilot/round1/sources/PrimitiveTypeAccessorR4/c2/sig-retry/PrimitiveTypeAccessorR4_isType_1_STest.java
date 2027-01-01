// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR4_isType_1_STest {

    /**
     * Builds an instance of the accessor under test.
     * <p>
     * {@code PrimitiveTypeAccessorR4} is generic and does not offer a no-arg constructor:
     * it requires an {@link IAccessorCache} and a primitive type instance. Therefore the
     * dependencies are supplied as mocks (falling back to {@code null} if the second
     * parameter cannot be mocked) instead of calling a non-existing default constructor.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static PrimitiveTypeAccessorR4 createAccessor() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (Constructor<?> constructor : PrimitiveTypeAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }

            Object secondArgument = null;
            try {
                secondArgument = Mockito.mock(parameterTypes[1]);
            } catch (RuntimeException cannotBeMocked) {
                secondArgument = null;
            }

            constructor.setAccessible(true);
            try {
                return (PrimitiveTypeAccessorR4) constructor.newInstance(cache, secondArgument);
            } catch (ReflectiveOperationException withSecondArgumentFailed) {
                return (PrimitiveTypeAccessorR4) constructor.newInstance(cache, (Object) null);
            }
        }

        throw new IllegalStateException("PrimitiveTypeAccessorR4 offers no usable constructor.");
    }

    @Test
    public void testIsType() throws Exception {
        PrimitiveTypeAccessorR4 accessor = createAccessor();

        // A datatype instance that is not one of the primitive types handled by this
        // R4 accessor must not be reported as a supported type.
        PrimitiveDatatype unknownType = Mockito.mock(PrimitiveDatatype.class);
        assertFalse("An unknown PrimitiveDatatype must not be reported as supported type.",
                accessor.isType(unknownType));

        // The decision must not depend on the concrete instance that is handed in,
        // i.e. two different unsupported instances have to lead to the same result.
        PrimitiveDatatype anotherUnknownType = Mockito.mock(PrimitiveDatatype.class);
        assertEquals("The result must be independent of the concrete instance passed in.",
                accessor.isType(unknownType), accessor.isType(anotherUnknownType));
    }
}
