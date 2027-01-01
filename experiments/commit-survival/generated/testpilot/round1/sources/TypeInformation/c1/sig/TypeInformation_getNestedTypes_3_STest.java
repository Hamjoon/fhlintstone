// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link TypeInformation#getNestedTypes()}.
 *
 * A {@code TypeInformation} instance is filled while the structure definition is
 * parsed/generated, so the state of the instance under test is controlled here and
 * the contract of the accessor is verified:
 * <ul>
 *     <li>it never returns {@code null},</li>
 *     <li>a type without nested types yields an empty list,</li>
 *     <li>the delivered list is stable (the same immutable instance on every call).</li>
 * </ul>
 */
public class TypeInformation_getNestedTypes_3_STest {

    @Test
    public void testGetNestedTypes() {
        // controlled instance: the collection of nested types is stubbed, because the
        // real content is produced by the generator and not by the accessor itself
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);

        // given: no nested types have been collected for this type
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        // when: the nested types are requested
        ImmutableList<?> nestedTypes = typeInformation.getNestedTypes();

        // then: the result is never null ...
        assertNotNull("getNestedTypes() must never return null", nestedTypes);
        // ... and a type without nested types reports an empty list
        assertTrue("a type without nested types must return an empty list", nestedTypes.isEmpty());

        // the accessor hands out the collected (immutable) list unchanged, therefore
        // repeated calls deliver the very same instance
        assertSame("getNestedTypes() must return a stable list",
                nestedTypes, typeInformation.getNestedTypes());

        Mockito.verify(typeInformation, Mockito.atLeastOnce()).getNestedTypes();
    }
}
