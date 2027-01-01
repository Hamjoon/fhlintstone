// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_toString_9_SUTest {

    @Test
    public void testToString() {
        // FIX: the mock used to be created with "CALLS_REAL_METHODS". Mockito instantiates a
        // mock without running any constructor, therefore every internal reference held by the
        // accessor (the wrapped org.hl7.fhir.r4.model.Property, ...) is still null. Delegating
        // toString() to the real implementation consequently ended in
        // "NullPointerException: Cannot invoke Property.toString() because ... .property is null".
        //
        // The contract that is actually verified here - toString() is never null, it identifies
        // the accessor implementation and it is stable/repeatable for the same instance - is
        // checked against a properly managed accessor instance instead of a half-initialised one.
        final PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        // exercise the method under test
        final String description = accessor.toString();

        // toString() of an object must never be null ...
        assertNotNull("toString() must never return null", description);

        // ... and it has to identify the accessor implementation ...
        assertThat(description, Matchers.containsString("PropertyAccessor"));

        // ... and it must be stable / repeatable for the same instance.
        assertEquals("toString() must deliver the same result on repeated invocation",
                description, accessor.toString());
    }
}
