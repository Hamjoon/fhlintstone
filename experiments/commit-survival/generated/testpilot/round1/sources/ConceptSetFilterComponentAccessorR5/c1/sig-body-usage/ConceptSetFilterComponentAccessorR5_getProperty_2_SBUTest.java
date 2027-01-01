// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
     * Creates a stub of the wrapped filter component whose first call ({@code hasProperty()})
     * answers {@code hasProperty} and whose second call ({@code getProperty()}) answers {@code property}.
     */
    private static Object filterStub(final boolean hasProperty, final String property) {
        Object filter = Mockito.mock(filterType());
        Mockito.doReturn(hasProperty, property).when(filter);
        return filter;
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
