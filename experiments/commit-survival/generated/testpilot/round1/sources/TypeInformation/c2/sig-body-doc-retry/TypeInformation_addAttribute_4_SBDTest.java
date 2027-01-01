// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link TypeInformation#addAttribute(ITypeAttribute)}.
 */
public class TypeInformation_addAttribute_4_SBDTest {

    @Test
    public void testAddAttribute() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        // precondition: nothing has been added yet
        List<ITypeAttribute> attributesBefore = readAttributeList(typeInformation);
        assertTrue("no attribute should be registered before calling addAttribute",
                attributesBefore.isEmpty());

        // exercise
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);

        // the added attributes must be stored, in insertion order and without copying
        List<ITypeAttribute> attributesAfter = readAttributeList(typeInformation);
        assertThat("both attributes should have been added", attributesAfter, hasSize(2));
        assertSame("the first added attribute must be kept unchanged",
                firstAttribute, attributesAfter.get(0));
        assertSame("the second added attribute must be kept unchanged",
                secondAttribute, attributesAfter.get(1));
        assertThat(attributesAfter.get(0), sameInstance(firstAttribute));
        assertThat(attributesAfter.get(1), sameInstance(secondAttribute));
    }

    /**
     * Creates an instance of {@link TypeInformation} without relying on a fixed constructor
     * signature (the production class only offers an all-args constructor). All declared
     * constructors are tried, starting with the one having the fewest parameters; if none of
     * them can be invoked successfully the instance is allocated without running any
     * constructor at all.
     *
     * @return a usable type information instance
     * @throws Exception if no instance could be created
     */
    private static TypeInformation newTypeInformation() throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>(
                Arrays.asList(TypeInformation.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        Throwable lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i]);
                }
                TypeInformation instance = (TypeInformation) constructor.newInstance(arguments);
                ensureAttributeListIsInitialised(instance);
                return instance;
            } catch (Throwable throwable) {
                if (lastFailure == null) {
                    lastFailure = throwable;
                }
            }
        }

        // fallback: allocate the object without executing any constructor
        TypeInformation instance = allocateWithoutConstructor();
        ensureAttributeListIsInitialised(instance);
        if (lastFailure != null) {
            // keep the information available for debugging purposes
            System.err.println("could not invoke any constructor of TypeInformation: " + lastFailure);
        }
        return instance;
    }

    /**
     * Creates a reasonable value for a constructor parameter of the given type.
     *
     * @param type the type of the parameter
     * @return a value that can be passed to the constructor, never {@code null} for primitives
     */
    private static Object createArgument(Class<?> type) {
        if (type == URI.class) {
            return URI.create("http://hl7.org/fhir/StructureDefinition/test");
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
        }
        if (type.isPrimitive()) {
            return primitiveDefaultValue(type);
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            // fall through and try a plain instantiation
        }
        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * @param type a primitive type
     * @return the zero value of the given primitive type
     */
    private static Object primitiveDefaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    /**
     * Allocates an instance of {@link TypeInformation} without invoking any of its constructors.
     *
     * @return the freshly allocated instance
     * @throws Exception if the instance cannot be allocated
     */
    private static TypeInformation allocateWithoutConstructor() throws Exception {
        Class<?> reflectionFactoryClass = Class.forName("sun.reflect.ReflectionFactory");
        Method newReflectionFactory = reflectionFactoryClass.getDeclaredMethod("newReflectionFactory");
        newReflectionFactory.setAccessible(true);
        Object reflectionFactory = newReflectionFactory.invoke(null);

        Method newConstructorForSerialization = reflectionFactoryClass.getDeclaredMethod(
                "newConstructorForSerialization", Class.class, Constructor.class);
        newConstructorForSerialization.setAccessible(true);

        Constructor<?> objectConstructor = Object.class.getDeclaredConstructor();
        Constructor<?> serializationConstructor = (Constructor<?>) newConstructorForSerialization.invoke(
                reflectionFactory, TypeInformation.class, objectConstructor);
        serializationConstructor.setAccessible(true);
        return (TypeInformation) serializationConstructor.newInstance();
    }

    /**
     * Makes sure that the internal attribute list exists, which is not guaranteed when the
     * instance has been allocated without running a constructor.
     *
     * @param typeInformation the instance to inspect
     * @throws Exception if the internal state cannot be inspected or repaired
     */
    private static void ensureAttributeListIsInitialised(TypeInformation typeInformation) throws Exception {
        Field attributeListField = TypeInformation.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);
        if (attributeListField.get(typeInformation) == null) {
            attributeListField.set(typeInformation, new ArrayList<ITypeAttribute>());
        }
    }

    /**
     * Reads the internal attribute list of the given type information.
     *
     * @param typeInformation the type information to inspect
     * @return a snapshot of the currently registered attributes
     * @throws Exception if the internal state cannot be inspected
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeAttribute> readAttributeList(TypeInformation typeInformation) throws Exception {
        Field attributeListField = TypeInformation.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);
        Object value = attributeListField.get(typeInformation);
        assertNotNull("the attribute list must be initialised", value);
        return new ArrayList<ITypeAttribute>((List<ITypeAttribute>) value);
    }
}
