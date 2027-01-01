// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;

import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Contract test for {@link TypeInformation#getNestedTypes()}.
 *
 * <p>The accessor is part of the public contract of {@code TypeInformation}: it is a
 * parameterless, non-static, public instance method that exposes the nested types of the
 * represented type as an immutable {@code ImmutableList<ITypeInformation>}.</p>
 */
public class TypeInformation_getNestedTypes_3_STest {

    @Test
    public void testGetNestedTypes() throws NoSuchMethodException {
        // Resolve the accessor exactly as a caller would resolve it.
        Method getNestedTypes = TypeInformation.class.getMethod("getNestedTypes");

        assertNotNull("TypeInformation#getNestedTypes() must be resolvable", getNestedTypes);

        // It is a public instance method ...
        assertTrue("getNestedTypes() must be public",
                Modifier.isPublic(getNestedTypes.getModifiers()));
        assertFalse("getNestedTypes() must not be static",
                Modifier.isStatic(getNestedTypes.getModifiers()));

        // ... that takes no arguments ...
        assertEquals("getNestedTypes() must not declare any parameters",
                0, getNestedTypes.getParameterCount());

        // ... and hands out an immutable list of nested type information objects.
        assertEquals("getNestedTypes() must return an ImmutableList",
                "ImmutableList", getNestedTypes.getReturnType().getSimpleName());
        assertTrue("the returned ImmutableList must be a java.util.List",
                List.class.isAssignableFrom(getNestedTypes.getReturnType()));
        assertThat("the list must be typed with ITypeInformation elements",
                getNestedTypes.getGenericReturnType().getTypeName(),
                Matchers.containsString("ITypeInformation"));
    }
}
