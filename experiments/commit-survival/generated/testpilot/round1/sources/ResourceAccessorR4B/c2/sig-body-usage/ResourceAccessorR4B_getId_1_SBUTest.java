// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ResourceAccessorR4B_getId_1_SBUTest {

    @Test
    public void testGetId() throws Exception {
        // Create an instance of the accessor without running its constructor and
        // inject a mocked FHIR resource into its "resource" field.
        final ResourceAccessorR4B accessor =
                Mockito.mock(ResourceAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field resourceField = null;
        for (Class<?> type = ResourceAccessorR4B.class;
             type != null && resourceField == null;
             type = type.getSuperclass()) {
            try {
                resourceField = type.getDeclaredField("resource");
            } catch (NoSuchFieldException notDeclaredHere) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("ResourceAccessorR4B has no 'resource' field", resourceField);
        resourceField.setAccessible(true);

        final Class<?> resourceType = resourceField.getType();
        final Method hasIdMethod = resourceType.getMethod("hasId");
        final Method getIdMethod = resourceType.getMethod("getId");

        // 1) the wrapped resource does carry an id -> Optional.of(resource.getId())
        final Object resourceWithId = Mockito.mock(resourceType);
        Mockito.when((Boolean) hasIdMethod.invoke(resourceWithId)).thenReturn(Boolean.TRUE);
        Mockito.when((String) getIdMethod.invoke(resourceWithId)).thenReturn("Patient/123");
        resourceField.set(accessor, resourceWithId);

        final Optional<String> id = accessor.getId();
        assertNotNull("getId() must never return null", id);
        assertTrue("Expected the id to be present", id.isPresent());
        assertEquals("Patient/123", id.get());
        assertThat(accessor.getId(), Matchers.<Optional<String>>equalTo(Optional.of("Patient/123")));

        // 2) the wrapped resource carries no id -> Optional.empty()
        final Object resourceWithoutId = Mockito.mock(resourceType);
        Mockito.when((Boolean) hasIdMethod.invoke(resourceWithoutId)).thenReturn(Boolean.FALSE);
        resourceField.set(accessor, resourceWithoutId);

        final Optional<String> noId = accessor.getId();
        assertNotNull("getId() must never return null", noId);
        assertFalse("Expected the id to be absent", noId.isPresent());
        assertThat(accessor.getId(), Matchers.<Optional<String>>equalTo(Optional.empty()));
    }
}
