// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType)
// @Override
//     public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) {
//         logger.entry(theElementType);
//         try {
//             return logger.exit(Optional.ofNullable(get().getElementDefinition(theElementType)));
//         } catch (final Exception e) {
//             logger.debug("Unable to load element definition for {}", theElementType, e);
//             return logger.exit(Optional.empty());
//         }
//     }
public class ContextProvider_getElementDefinition_5_SBTest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testGetElementDefinition() {
        // The provider under test - a plain instance is enough, since the lookup is
        // delegated to the (statically resolved) current context/engine.
        ContextProvider contextProvider = new ContextProvider();

        // A plain "null" literal is ambiguous, because both
        // getElementDefinition(String) and getElementDefinition(Class<? extends IBase>)
        // accept it. Casting the literal to the (raw) Class type makes the argument
        // applicable for the Class overload only - a raw Class is not convertible to
        // String - so the ambiguity disappears without having to name the (package
        // private / otherwise not imported) IBase type.
        Class<?> ignored = null; // keeps the intent readable, not used for the call
        Class rawElementType = null;

        // In a bare unit test no process engine / context is available, therefore the
        // delegated lookup cannot deliver a definition. The implementation must swallow
        // the resulting exception and report "nothing found" instead of propagating it.
        Optional<?> elementDefinition = contextProvider.getElementDefinition(rawElementType);

        // The contract is: never null, and - without a live context - an empty result.
        assertThat(elementDefinition, Matchers.notNullValue());
        assertThat(elementDefinition.isPresent(), Matchers.is(false));
        assertThat(elementDefinition, Matchers.equalTo(Optional.empty()));
    }
}
