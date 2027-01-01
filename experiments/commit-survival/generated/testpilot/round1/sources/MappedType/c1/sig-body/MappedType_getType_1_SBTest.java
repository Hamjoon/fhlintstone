// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.MappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Optional;

// de.fhlintstone.accessors.implementations.MappedType
// public Optional<TypeName> getType()
// @Override
//     public Optional<TypeName> getType() {
//         return this.preferredType.isPresent() ? this.preferredType : this.frameworkType;
//     }
public class MappedType_getType_1_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Create an instance without running a (unknown) constructor, but keep the real behaviour.
        MappedType mappedType = Mockito.mock(MappedType.class, Mockito.CALLS_REAL_METHODS);

        Field preferredTypeField = MappedType.class.getDeclaredField("preferredType");
        Field frameworkTypeField = MappedType.class.getDeclaredField("frameworkType");
        preferredTypeField.setAccessible(true);
        frameworkTypeField.setAccessible(true);

        Class<?> typeNameClass = componentTypeOf(preferredTypeField);
        Object preferredType = create(typeNameClass);
        Object frameworkType = create(typeNameClass);

        // Both types present: the preferred type is returned.
        preferredTypeField.set(mappedType, Optional.of(preferredType));
        frameworkTypeField.set(mappedType, Optional.of(frameworkType));

        Optional<?> type = mappedType.getType();
        assertThat(type.isPresent(), Matchers.is(true));
        assertSame(preferredType, type.get());

        // No preferred type: fall back to the framework type.
        preferredTypeField.set(mappedType, Optional.empty());

        type = mappedType.getType();
        assertThat(type.isPresent(), Matchers.is(true));
        assertSame(frameworkType, type.get());

        // Neither type present: the result is empty.
        frameworkTypeField.set(mappedType, Optional.empty());

        assertThat(mappedType.getType().isPresent(), Matchers.is(false));
    }

    /** Resolves the component type of a {@code Optional<...>} field. */
    private static Class<?> componentTypeOf(Field optionalField) {
        Type fieldType = optionalField.getGenericType();
        if (fieldType instanceof ParameterizedType) {
            Type component = ((ParameterizedType) fieldType).getActualTypeArguments()[0];
            if (component instanceof WildcardType) {
                WildcardType wildcard = (WildcardType) component;
                Type[] lowerBounds = wildcard.getLowerBounds();
                component = lowerBounds.length > 0 ? lowerBounds[0] : wildcard.getUpperBounds()[0];
            }
            if (component instanceof Class) {
                return (Class<?>) component;
            }
        }
        throw new IllegalStateException("Cannot determine the component type of " + optionalField);
    }

    /** Creates a usable instance of the resolved type (mocked, or built via its no-arg constructor). */
    private static Object create(Class<?> typeNameClass) {
        try {
            return Mockito.mock(typeNameClass);
        } catch (RuntimeException cannotMock) {
            try {
                Constructor<?> constructor = typeNameClass.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (ReflectiveOperationException cannotInstantiate) {
                throw new IllegalStateException(cannotInstantiate);
            }
        }
    }
}
