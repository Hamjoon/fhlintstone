// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.codeSystem.hasName()) {
//             return Optional.of(this.codeSystem.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // a code system that carries a name -> the name must be returned
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("LOINC");

        // a code system without a name -> an empty optional must be returned
        CodeSystem unnamedCodeSystem = new CodeSystem();

        CodeSystemAccessorR5 namedAccessor = newAccessor(namedCodeSystem);
        CodeSystemAccessorR5 unnamedAccessor = newAccessor(unnamedCodeSystem);

        assertTrue(namedAccessor.getName().isPresent());
        assertThat(namedAccessor.getName(), equalTo(Optional.of("LOINC")));

        assertFalse(unnamedAccessor.getName().isPresent());
        assertThat(unnamedAccessor.getName(), equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the accessor under test around the given code system. Any further
     * constructor arguments (e.g. the accessor cache) are supplied as mocks,
     * because {@code getName()} only evaluates the wrapped code system.
     */
    private static CodeSystemAccessorR5 newAccessor(CodeSystem codeSystem) throws Exception {
        for (Constructor<?> constructor : CodeSystemAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && parameterTypes[0].isAssignableFrom(codeSystem.getClass())) {
                constructor.setAccessible(true);
                Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = codeSystem;
                for (int i = 1; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                return (CodeSystemAccessorR5) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("CodeSystemAccessorR5 offers no usable constructor");
    }
}
