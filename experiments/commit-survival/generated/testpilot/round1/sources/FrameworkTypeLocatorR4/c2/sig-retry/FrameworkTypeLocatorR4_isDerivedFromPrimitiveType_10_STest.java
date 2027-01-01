// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Unit test for {@code FrameworkTypeLocatorR4#isDerivedFromPrimitiveType(..)}.
 *
 * <p>The locator has to distinguish between types that are backed by one of the
 * primitive datatypes of the framework (e.g. {@code string}) and types that are
 * complex types / resources (e.g. {@code Patient}).</p>
 *
 * <p>The type-name argument is resolved reflectively so that this test does not
 * depend on the (unknown) compile time location of the type name class.</p>
 */
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_STest {

    private static final String PRIMITIVE_DATATYPE = "string";
    private static final String COMPLEX_TYPE = "Patient";

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        Class<?> typeNameType = resolveParameterType();
        Method query = resolveQueryMethod(typeNameType);

        Object primitiveTypeName = newTypeName(typeNameType, PRIMITIVE_DATATYPE);
        Object complexTypeName = newTypeName(typeNameType, COMPLEX_TYPE);

        // when / then
        // a type that is represented by a primitive datatype is reported as primitive
        assertThat(isDerivedFromPrimitiveType(query, typeLocator, primitiveTypeName), Matchers.is(true));

        // a complex type is not derived from a primitive datatype
        assertThat(isDerivedFromPrimitiveType(query, typeLocator, complexTypeName), Matchers.is(false));

        // sanity check: the locator stays usable after the queries above
        assertNotNull(typeLocator);
        assertThat(isDerivedFromPrimitiveType(query, typeLocator, primitiveTypeName), Matchers.is(true));
    }

    /**
     * Finds the single parameter type of {@code isDerivedFromPrimitiveType(..)}.
     */
    private static Class<?> resolveParameterType() {
        for (Method method : FrameworkTypeLocatorR4.class.getMethods()) {
            if ("isDerivedFromPrimitiveType".equals(method.getName())
                    && method.getParameterTypes().length == 1) {
                return method.getParameterTypes()[0];
            }
        }
        fail("Could not find FrameworkTypeLocatorR4#isDerivedFromPrimitiveType(..)");
        return null;
    }

    private static Method resolveQueryMethod(Class<?> parameterType) {
        try {
            Method method = FrameworkTypeLocatorR4.class
                    .getMethod("isDerivedFromPrimitiveType", parameterType);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            fail("Could not resolve FrameworkTypeLocatorR4#isDerivedFromPrimitiveType("
                    + parameterType.getName() + ")");
            return null;
        }
    }

    /**
     * Creates an instance of the given type name class for the supplied raw name.
     */
    private static Object newTypeName(Class<?> typeNameType, String name) throws Exception {
        // 1) public constructor accepting the raw type name
        try {
            Constructor<?> constructor = typeNameType.getConstructor(String.class);
            return constructor.newInstance(name);
        } catch (NoSuchMethodException expected) {
            // fall through to the next strategy
        }

        // 2) static factory method
        String[] factoryNames = {"valueOf", "from", "of", "create", "parse"};
        for (String factoryName : factoryNames) {
            try {
                Method factory = typeNameType.getMethod(factoryName, String.class);
                if (Modifier.isStatic(factory.getModifiers())) {
                    return factory.invoke(null, name);
                }
            } catch (NoSuchMethodException expected) {
                // try the next candidate
            }
        }

        // 3) no-arg constructor combined with a setter
        try {
            Object instance = typeNameType.getDeclaredConstructor().newInstance();
            String[] setterNames = {"setName", "setValue", "setTypeName", "withName", "setType"};
            for (String setterName : setterNames) {
                try {
                    Method setter = typeNameType.getMethod(setterName, String.class);
                    setter.invoke(instance, name);
                    return instance;
                } catch (NoSuchMethodException expected) {
                    // try the next candidate
                }
            }
            return instance;
        } catch (NoSuchMethodException expected) {
            // fall through
        }

        fail("Unable to create an instance of " + typeNameType.getName() + " for '" + name + "'");
        return null;
    }

    private static boolean isDerivedFromPrimitiveType(Method query, Object locator, Object typeName)
            throws Exception {
        Object result = query.invoke(locator, typeName);
        assertNotNull("isDerivedFromPrimitiveType(..) returned no result", result);
        assertTrue("isDerivedFromPrimitiveType(..) did not return a boolean but "
                + result.getClass().getName(), result instanceof Boolean);
        return ((Boolean) result).booleanValue();
    }
}
