// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

/**
 * Tests {@link ConceptSetFilterComponentAccessorR5#getProperty()}.
 *
 * <p>The accessor simply forwards the property of the wrapped concept set filter component:
 * <pre>
 * if (this.filter.hasProperty()) {
 *     return Optional.of(this.filter.getProperty());
 * } else {
 *     return Optional.empty();
 * }
 * </pre>
 * Therefore both branches (a component that declares a property and one that does not) are covered.
 */
public class ConceptSetFilterComponentAccessorR5_getProperty_2_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // real implementation, but without invoking the (unknown) production constructor
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // 1) the wrapped filter component declares a property -> its value is wrapped into an Optional
        installFilter(accessor, filterStub(true, "urn:oid:1.2.276.0.76.10#100"));

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null", property);
        assertTrue("the declared property must be reported", property.isPresent());
        assertThat(property, Matchers.equalTo(Optional.of("urn:oid:1.2.276.0.76.10#100")));

        // 2) the wrapped filter component does not declare a property -> empty Optional
        installFilter(accessor, filterStub(false, null));

        Optional<String> noProperty = accessor.getProperty();

        assertNotNull("getProperty() must never return null", noProperty);
        assertThat(noProperty, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(noProperty.isPresent());
    }

    /**
     * Creates a stub of the wrapped filter component answering {@code hasProperty()} with
     * {@code hasProperty} and {@code getProperty()} with {@code property}.
     *
     * <p>A custom {@link Answer} is used instead of {@code doReturn(..).when(mock)} because the
     * concrete type of the wrapped component is only known reflectively (and the previous
     * incomplete stubbing caused an {@code UnfinishedStubbingException}).
     */
    private static Object filterStub(final boolean hasProperty, final String property) {
        return Mockito.mock(filterType(), new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                String methodName = invocation.getMethod().getName();
                if ("hasProperty".equals(methodName)) {
                    return hasProperty;
                }
                if ("getProperty".equals(methodName)) {
                    return property;
                }
                if ("toString".equals(methodName)) {
                    return "filterStub[hasProperty=" + hasProperty + ", property=" + property + "]";
                }
                return defaultValue(invocation.getMethod().getReturnType());
            }
        });
    }

    /** Neutral default value for methods that are not explicitly stubbed. */
    private static Object defaultValue(final Class<?> returnType) {
        if (returnType == null || !returnType.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(returnType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(returnType)) {
            return (byte) 0;
        }
        if (short.class.equals(returnType)) {
            return (short) 0;
        }
        if (int.class.equals(returnType)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(returnType)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(returnType)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(returnType)) {
            return Double.valueOf(0d);
        }
        if (char.class.equals(returnType)) {
            return Character.valueOf('\u0000');
        }
        return null;
    }

    /** Injects the given filter component into the accessor under test. */
    private static void installFilter(final ConceptSetFilterComponentAccessorR5 accessor,
                                      final Object filter) throws Exception {
        Field field = filterField();
        field.setAccessible(true);
        field.set(accessor, filter);
    }

    private static Class<?> filterType() {
        return filterField().getType();
    }

    /** Locates the instance field holding the wrapped filter component (declared in the class or a super class). */
    private static Field filterField() {
        for (Class<?> type = ConceptSetFilterComponentAccessorR5.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("filter");
                if (!Modifier.isStatic(field.getModifiers())) {
                    return field;
                }
            } catch (NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        throw new IllegalStateException("No instance field 'filter' found in "
                + ConceptSetFilterComponentAccessorR5.class.getName());
    }
}
