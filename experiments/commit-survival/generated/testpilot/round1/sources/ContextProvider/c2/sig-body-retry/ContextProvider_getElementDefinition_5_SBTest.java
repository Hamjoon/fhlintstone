// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
    public void testGetElementDefinition() {
        final ContextProvider contextProvider = new ContextProvider();

        // A bare "null" literal is ambiguous between getElementDefinition(String) and
        // getElementDefinition(Class<? extends IBase>). Using a raw Class reference makes
        // the invocation unambiguous: only the Class overload accepts it.
        @SuppressWarnings("rawtypes")
        final Class elementType = null;

        // In this isolated unit test no process/engine context is bound to the current
        // thread, therefore the delegated lookup cannot deliver any definition. The
        // provider is expected to swallow the resulting exception and to fall back to
        // an empty Optional instead of letting the exception escape.
        final Optional<?> elementDefinition = contextProvider.getElementDefinition(elementType);

        assertThat("getElementDefinition(...) must never return null",
                elementDefinition, Matchers.notNullValue());

        assertThat("Without an available context no element definition can be resolved",
                elementDefinition.isPresent(), Matchers.is(false));

        // the lookup is side effect free, hence repeated invocations behave identically
        assertThat(contextProvider.getElementDefinition(elementType), Matchers.equalTo(elementDefinition));
    }
}
