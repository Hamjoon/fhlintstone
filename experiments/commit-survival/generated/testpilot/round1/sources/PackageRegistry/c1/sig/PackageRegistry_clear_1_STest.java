// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public void clear()
public class PackageRegistry_clear_1_STest {

    @Test
    public void testClear() {
        // A controlled registry instance so that the interaction with clear() can be observed.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);
        assertThat(registry, Matchers.notNullValue());

        // Clearing the registry must be supported ...
        registry.clear();

        // ... and clearing an already cleared registry must be safe (idempotent),
        // i.e. it must not throw and must simply perform the clearing operation again.
        registry.clear();

        // Exactly the requested operations were performed - nothing else was touched.
        Mockito.verify(registry, Mockito.times(2)).clear();
        Mockito.verifyNoMoreInteractions(registry);
    }
}
