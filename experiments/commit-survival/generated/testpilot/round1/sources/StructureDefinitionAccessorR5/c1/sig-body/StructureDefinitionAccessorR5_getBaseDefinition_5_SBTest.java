// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getBaseDefinition()
// @Override
//     public Optional<String> getBaseDefinition() {
//         if (this.structureDefinition.hasBaseDefinition()) {
//             return Optional.of(this.structureDefinition.getBaseDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getBaseDefinition_5_SBTest {

    private static final String BASE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/DomainResource";

    @Test
    public void testGetBaseDefinition() throws Exception {
        // --- case 1: the underlying StructureDefinition carries a baseDefinition ---
        StructureDefinition withBaseDefinition = new StructureDefinition();
        withBaseDefinition.setBaseDefinition(BASE_DEFINITION_URL);

        assertTrue("precondition: baseDefinition must be reported as present",
                withBaseDefinition.hasBaseDefinition());

        StructureDefinitionAccessorR5 accessorWithBaseDefinition = newAccessor(withBaseDefinition);

        Optional<String> result = accessorWithBaseDefinition.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", result);
        assertThat("a present baseDefinition must be wrapped into the Optional",
                result.isPresent(), Matchers.is(true));
        assertThat("the Optional must carry the baseDefinition of the StructureDefinition",
                result.get(), Matchers.equalTo(BASE_DEFINITION_URL));
        assertThat(result, Matchers.equalTo(Optional.of(BASE_DEFINITION_URL)));

        // --- case 2: the underlying StructureDefinition has no baseDefinition ---
        StructureDefinition withoutBaseDefinition = new StructureDefinition();

        assertFalse("precondition: no baseDefinition must be reported as absent",
                withoutBaseDefinition.hasBaseDefinition());

        StructureDefinitionAccessorR5 accessorWithoutBaseDefinition = newAccessor(withoutBaseDefinition);

        Optional<String> emptyResult = accessorWithoutBaseDefinition.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", emptyResult);
        assertThat("a missing baseDefinition must be mapped to Optional.empty()",
                emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the accessor around the given {@link StructureDefinition}. The concrete constructor
     * signature of the generated accessor (model only, or model plus an {@link IAccessorCache})
     * is resolved reflectively so that the behaviour under test stays independent of it.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition)
            throws Exception {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(structureDefinition)) {
                    arguments[i] = structureDefinition;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = accessorCache;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (Throwable cannotMock) {
                        usable = false;
                        break;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            try {
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable rejected) {
                // try the next candidate constructor
            }
        }

        throw new IllegalStateException("Could not instantiate StructureDefinitionAccessorR5");
    }
}
