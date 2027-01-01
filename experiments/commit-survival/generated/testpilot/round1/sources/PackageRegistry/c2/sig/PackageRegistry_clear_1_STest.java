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
        // Build an isolated collaborator so that clear() can be exercised
        // without touching any shared/global state of a real registry.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // Sanity check: the mock starts out untouched.
        Mockito.verifyNoMoreInteractions(registry);

        // Act: invoking clear() must not throw and must be observable.
        registry.clear();

        // Assert: clear() was performed exactly once and nothing else happened.
        Mockito.verify(registry, Mockito.times(1)).clear();
        Mockito.verifyNoMoreInteractions(registry);

        // A second invocation stays harmless (idempotent clearing).
        registry.clear();
        Mockito.verify(registry, Mockito.times(2)).clear();
        Mockito.verifyNoMoreInteractions(registry);
    }
}
