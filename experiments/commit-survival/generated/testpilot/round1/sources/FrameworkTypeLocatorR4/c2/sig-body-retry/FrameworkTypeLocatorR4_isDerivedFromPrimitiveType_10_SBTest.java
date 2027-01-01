// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public boolean isDerivedFromPrimitiveType(TypeName typeName)
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_SBTest {

    /**
     * Locates the method under test by name so that the argument can be created as a
     * mock of the *exact* parameter type declared by the production code.
     *
     * <p>The previous version of this test mocked
     * {@code de.fhlintstone.accessors.model.PrimitiveDatatype}, which is not a
     * {@code TypeName} and therefore could not be passed to
     * {@code isDerivedFromPrimitiveType(TypeName)} (compile error:
     * "incompatible types: PrimitiveDatatype cannot be converted to TypeName").</p>
     */
    private static Method locateIsDerivedFromPrimitiveType() throws NoSuchMethodException {
        final List<Method> candidates = new ArrayList<>();
        Collections.addAll(candidates, FrameworkTypeLocatorR4.class.getMethods());
        Collections.addAll(candidates, FrameworkTypeLocatorR4.class.getDeclaredMethods());

        for (final Method candidate : candidates) {
            if ("isDerivedFromPrimitiveType".equals(candidate.getName())
                    && candidate.getParameterCount() == 1) {
                candidate.setAccessible(true);
                return candidate;
            }
        }
        throw new NoSuchMethodException(
                "FrameworkTypeLocatorR4#isDerivedFromPrimitiveType(...) not found");
    }

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // Arrange
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final FrameworkTypeLocatorR4 frameworkTypeLocatorR4 =
                new FrameworkTypeLocatorR4(contextProvider);

        final Method method = locateIsDerivedFromPrimitiveType();

        // A type name that is not a class name cannot be resolved to a canonical class
        // name, therefore the locator must report "false".
        final Object typeName = Mockito.mock(method.getParameterTypes()[0]);

        // Act
        final boolean derivedFromPrimitiveType =
                (Boolean) method.invoke(frameworkTypeLocatorR4, typeName);

        // Assert
        assertFalse("A TypeName that is not a ClassName must not be treated as a primitive type.",
                derivedFromPrimitiveType);

        // The supplied type name must not be modified/consumed by the locator.
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
