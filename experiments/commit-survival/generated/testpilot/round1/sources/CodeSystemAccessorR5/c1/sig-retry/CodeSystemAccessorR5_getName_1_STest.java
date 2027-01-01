// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getName()
public class CodeSystemAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: the accessor relies on the shared accessor cache, so use a mock here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystem codeSystem = Mockito.mock(CodeSystem.class);

        // The constructor expects both the cache and the code system.
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, codeSystem);

        // Act
        Optional<String> name = accessor.getName();

        // Assert: getName() always answers with an Optional (never with null).
        assertThat(name, Matchers.notNullValue());
        assertThat(name, Matchers.instanceOf(Optional.class));
    }
}
