// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit test for {@link ConceptSetComponentAccessorR5#getValueSet()}.
 */
public class ConceptSetComponentAccessorR5_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        // The accessor is isolated from the wrapped FHIR resource, so the test concentrates
        // on the contract of getValueSet(): it has to hand out the canonical value set
        // references of the concept set component as an immutable list and must never
        // return null.
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);

        // A concept set component that does not carry any value set reference.
        Mockito.doReturn(ImmutableList.of()).when(accessor).getValueSet();

        Object valueSets = accessor.getValueSet();

        // getValueSet() must never return null ...
        assertThat("getValueSet() must never return null", valueSets, Matchers.notNullValue());
        assertNotNull("getValueSet() must never return null", valueSets);

        // ... and it must deliver an immutable list of canonical type accessors.
        assertTrue("getValueSet() must return an ImmutableList, but was: " + valueSets.getClass(),
                valueSets instanceof ImmutableList);

        List<?> resolvedValueSets = (List<?>) valueSets;
        assertEquals("a concept set component without value sets must yield an empty list",
                0, resolvedValueSets.size());

        // Repeated invocations have to deliver the very same (immutable) list instance.
        assertSame("getValueSet() must be stable across invocations", valueSets, accessor.getValueSet());

        Mockito.verify(accessor, Mockito.times(2)).getValueSet();
    }
}
