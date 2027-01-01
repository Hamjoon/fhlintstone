// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.codeSystem.hasDescription()) {
//             return Optional.of(this.codeSystem.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getDescription_3_SBTest {

    /**
     * Creates a CodeSystemAccessorR5 instance.
     * <p>
     * The production constructor requires an {@code IAccessorCache} plus the wrapped
     * {@link CodeSystem}. Since the exact cache type/package is not part of the tested
     * contract, the matching constructor is resolved reflectively and a mock is created
     * for its first parameter. This keeps the test independent of the concrete cache type.
     */
    private static CodeSystemAccessorR5 createAccessor(CodeSystem codeSystem) {
        for (Constructor<?> constructor : CodeSystemAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && CodeSystem.class.isAssignableFrom(parameterTypes[1])) {
                try {
                    Object cache = Mockito.mock(parameterTypes[0]);
                    return (CodeSystemAccessorR5) constructor.newInstance(cache, codeSystem);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(
                            "Unable to instantiate CodeSystemAccessorR5", e);
                }
            }
        }
        throw new IllegalStateException(
                "No constructor (cache, CodeSystem) found on CodeSystemAccessorR5");
    }

    @Test
    public void testGetDescription() {
        // --- case 1: the wrapped code system does have a description ---
        CodeSystem codeSystemWithDescription = Mockito.mock(CodeSystem.class);
        Mockito.when(codeSystemWithDescription.hasDescription()).thenReturn(true);
        Mockito.when(codeSystemWithDescription.getDescription())
                .thenReturn("A code system used for unit testing purposes");

        CodeSystemAccessorR5 accessorWithDescription =
                createAccessor(codeSystemWithDescription);

        Optional<String> description = accessorWithDescription.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present when the code system has one",
                description.isPresent());
        assertThat(description.get(),
                Matchers.equalTo("A code system used for unit testing purposes"));

        // the underlying value must be read from the wrapped code system
        Mockito.verify(codeSystemWithDescription).hasDescription();
        Mockito.verify(codeSystemWithDescription).getDescription();

        // --- case 2: the wrapped code system has no description ---
        CodeSystem codeSystemWithoutDescription = Mockito.mock(CodeSystem.class);
        Mockito.when(codeSystemWithoutDescription.hasDescription()).thenReturn(false);

        CodeSystemAccessorR5 accessorWithoutDescription =
                createAccessor(codeSystemWithoutDescription);

        Optional<String> emptyDescription = accessorWithoutDescription.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("description must be empty when the code system has none",
                emptyDescription.isPresent());

        // getDescription() must not be evaluated when there is no description
        Mockito.verify(codeSystemWithoutDescription, Mockito.never()).getDescription();
    }
}
