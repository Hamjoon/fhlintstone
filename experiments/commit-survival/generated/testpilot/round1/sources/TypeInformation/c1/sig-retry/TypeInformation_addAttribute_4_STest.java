package de.fhlintstone.generator.structuredefinition.intermediate;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertSame;

/**
 * Tests {@code TypeInformation#addAttribute(ITypeAttribute)}.
 *
 * <p>The constructor of {@code TypeInformation} requires a couple of parameters
 * (URI, IBaseResource, TypeName, ...) which are completely irrelevant for the behaviour
 * that is verified here. Therefore the object under test is created reflectively, using
 * harmless default values for all constructor parameters. This keeps the test independent
 * from the exact signature/imports of those collaborator types.</p>
 */
public class TypeInformation_addAttribute_4_STest {

    @Test
    public void testAddAttribute() throws Exception {
        // given
        TypeInformation typeInformation = newTypeInformation();
        ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);

        // the freshly created type information does not contain any attribute yet
        assertThat(typeInformation.getAttributes(), Matchers.<ITypeAttribute>empty());

        // when
        typeInformation.addAttribute(attribute);

        // then
        assertThat(typeInformation.getAttributes(), Matchers.hasSize(1));
        assertThat(typeInformation.getAttributes(), Matchers.hasItem(attribute));
        assertSame(attribute, typeInformation.getAttributes().get(0));
    }

    private static TypeInformation newTypeInformation() throws Exception {
        TypeInformation typeInformation = instantiate();
        ensureAttributeCollection(typeInformation);
        return typeInformation;
    }

    private static TypeInformation instantiate() throws Exception {
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                return (TypeInformation) constructor.newInstance(defaultsFor(constructor.getParameterTypes()));
            } catch (ReflectiveOperationException ignored) {
                // try the next available constructor
            }
        }
        // last resort: create an instance without invoking any constructor
        return Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object[] defaultsFor(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValueFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (Optional.class.equals(type)) {
            return Optional.empty();
        }
        if (URI.class.equals(type)) {
            return URI.create("StructureDefinition/Patient");
        }
        if (String.class.equals(type)) {
            return "Patient";
        }
        try {
            return Mockito.mock(type);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /**
     * Makes sure that the collection which holds the attributes is initialised, so that
     * {@code addAttribute} can add to it.
     */
    private static void ensureAttributeCollection(TypeInformation typeInformation) throws IllegalAccessException {
        for (Field field : TypeInformation.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !List.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            if (field.get(typeInformation) == null) {
                field.set(typeInformation, new ArrayList<ITypeAttribute>());
            }
        }
    }
}
