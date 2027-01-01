// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4B_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // The accessor is created with a (mocked) cache so that no external state is used.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache);

        // getProperty() must always deliver a usable, immutable list ...
        assertThat("getProperty() must never return null",
                accessor.getProperty(),
                Matchers.notNullValue());

        // ... and for a freshly created accessor without any concept properties it is empty.
        assertThat("A new accessor exposes no concept properties",
                accessor.getProperty(),
                Matchers.<Object>empty());

        // Calling it twice must stay stable (no side effects, same content).
        assertThat("getProperty() must be repeatable and side effect free",
                accessor.getProperty(),
                Matchers.sameInstance(accessor.getProperty()));
    }
}
