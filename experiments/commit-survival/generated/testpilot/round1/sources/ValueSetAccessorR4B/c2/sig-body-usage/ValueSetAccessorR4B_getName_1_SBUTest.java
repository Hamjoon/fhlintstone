// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Tests for {@link ValueSetAccessorR4B#getName()}.
 */
public class ValueSetAccessorR4B_getName_1_SBUTest {

    private static final String VALUE_SET_NAME = "http://example.org/fhir/ValueSet/color-absent";

    @Test
    public void testGetName() throws Exception {
        // given: a ValueSet that does carry a name
        Object namedValueSet = newValueSet(VALUE_SET_NAME);
        ValueSetAccessorR4B accessor = newAccessor(namedValueSet);

        // when: the name is requested from the accessor
        Optional<String> name = accessor.getName();

        // then: the name of the wrapped ValueSet is returned
        assertTrue("getName() must return a value if the ValueSet has a name", name.isPresent());
        assertThat(name.get(), Matchers.equalTo(VALUE_SET_NAME));

        // and: a ValueSet without a name is reported as an empty Optional
        ValueSetAccessorR4B unnamedAccessor = newAccessor(newValueSet(null));
        assertThat(unnamedAccessor.getName(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates a fresh (empty) ValueSet instance of the type that is wrapped by the accessor.
     *
     * @param name the name to set on the ValueSet or <code>null</code> to leave it unset
     */
    private static Object newValueSet(String name) throws Exception {
        Class<?> valueSetType = valueSetField().getType();
        Object valueSet = valueSetType.getDeclaredConstructor().newInstance();
        if (name != null) {
            Method setName = valueSetType.getMethod("setName", String.class);
            setName.invoke(valueSet, name);
        }
        return valueSet;
    }

    /**
     * Builds an accessor for the given ValueSet, supplying a mocked collaborator (e.g. the
     * {@link IAccessorCache}) for every further constructor argument.
     */
    private static ValueSetAccessorR4B newAccessor(Object valueSet) throws Exception {
        try {
            for (Constructor<?> constructor : ValueSetAccessorR4B.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (parameterTypes[i].isInstance(valueSet)) {
                        arguments[i] = valueSet;
                    } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                        arguments[i] = Mockito.mock(IAccessorCache.class);
                    } else if (parameterTypes[i].isInterface()) {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } else {
                        usable = false;
                        break;
                    }
                }
                if (!usable) {
                    continue;
                }
                constructor.setAccessible(true);
                return (ValueSetAccessorR4B) constructor.newInstance(arguments);
            }
        } catch (Exception ignored) {
            // fall back to an accessor instance that is wired up without running a constructor
        }
        return newAccessorWithoutConstructor(valueSet);
    }

    private static ValueSetAccessorR4B newAccessorWithoutConstructor(Object valueSet) throws Exception {
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        Field field = valueSetField();
        field.setAccessible(true);
        field.set(accessor, valueSet);
        return accessor;
    }

    /**
     * Locates the field that holds the wrapped ValueSet inside the accessor (searching the whole
     * class hierarchy).
     */
    private static Field valueSetField() {
        for (Class<?> type = ValueSetAccessorR4B.class; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("valueSet");
            } catch (NoSuchFieldException e) {
                // continue with the next class of the hierarchy
            }
        }
        throw new IllegalStateException("Could not determine the ValueSet held by " + ValueSetAccessorR4B.class.getName());
    }
}
