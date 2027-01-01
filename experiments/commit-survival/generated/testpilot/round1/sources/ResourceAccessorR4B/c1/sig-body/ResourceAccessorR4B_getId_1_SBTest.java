// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import org.mockito.Answers;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ResourceAccessorR4B
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.resource.hasId()) {
//             return Optional.of(this.resource.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ResourceAccessorR4B_getId_1_SBTest {

    /**
     * Tests {@link ResourceAccessorR4B#getId()}.
     *
     * <p>{@code getId()} delegates to the wrapped resource: it returns
     * {@code Optional.of(resource.getId())} while {@code resource.hasId()} is
     * {@code true} and {@code Optional.empty()} otherwise. Both branches are
     * covered here.</p>
     */
    @Test
    public void testGetId() throws Exception {
        // The accessor is created without running its constructor (the concrete
        // resource/cache types are not needed for this unit under test); every
        // call is answered by the real implementation.
        ResourceAccessorR4B accessor = Mockito.mock(ResourceAccessorR4B.class,
                Mockito.withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS));

        // Inject a mocked resource into the "resource" field used by getId().
        Field resourceField = findResourceField();
        resourceField.setAccessible(true);
        Class<?> resourceType = resourceField.getType();

        Object resource = Mockito.mock(resourceType);
        resourceField.set(accessor, resource);

        Method hasId = resourceType.getMethod("hasId");
        Method getId = resourceType.getMethod("getId");

        // --- case 1: the resource carries no id -> Optional.empty() ---
        Mockito.when(((Boolean) hasId.invoke(resource))).thenReturn(false);

        Optional<String> idWithoutId = accessor.getId();
        assertNotNull("getId() must never return null", idWithoutId);
        assertFalse("expected an empty Optional for a resource without id", idWithoutId.isPresent());

        // --- case 2: the resource carries an id -> Optional.of(id) ---
        Mockito.when(((Boolean) hasId.invoke(resource))).thenReturn(true);
        Mockito.when(((String) getId.invoke(resource))).thenReturn("resource-1");

        Optional<String> idWithId = accessor.getId();
        assertNotNull("getId() must never return null", idWithId);
        assertTrue("expected a present Optional for a resource with id", idWithId.isPresent());
        assertEquals("resource-1", idWithId.get());
        assertThat(idWithId, Matchers.is(Optional.of("resource-1")));
    }

    /**
     * Locates the {@code resource} field that backs {@code getId()}, also looking
     * up the class hierarchy in case the field is inherited.
     */
    private static Field findResourceField() throws NoSuchFieldException {
        for (Class<?> type = ResourceAccessorR4B.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("resource");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class up the hierarchy
            }
        }
        throw new NoSuchFieldException("ResourceAccessorR4B#resource");
    }
}
