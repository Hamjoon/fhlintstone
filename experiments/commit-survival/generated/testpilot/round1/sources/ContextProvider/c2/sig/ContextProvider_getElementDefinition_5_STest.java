// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

import de.fhlintstone.process.ContextProvider;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextProvider_getElementDefinition_5_STest {

    @Test
    public void testGetElementDefinition() {
        // Arrange: a freshly created provider knows nothing about custom elements yet.
        ContextProvider contextProvider = new ContextProvider();

        // Any element type can be queried; the signature is
        // Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase>)
        @SuppressWarnings({ "unchecked", "rawtypes" })
        Class<?> elementType = Object.class;

        // Act
        Optional<?> definition = contextProvider.getElementDefinition((Class) elementType);

        // Assert: the contract guarantees a (possibly empty) Optional, never null.
        assertThat("getElementDefinition must never return null", definition, Matchers.notNullValue());

        // The lookup is a pure query: repeating it must not break the provider
        // and must deliver a usable result again.
        Optional<?> definitionAgain = contextProvider.getElementDefinition((Class) elementType);
        assertThat("repeated lookups must stay consistent", definitionAgain, Matchers.notNullValue());

        // If a definition was found, it must be the very same registered definition instance.
        if (definition.isPresent()) {
            assertThat(definitionAgain, Matchers.is(definition));
        } else {
            assertFalse("an unknown element type must yield an empty Optional", definitionAgain.isPresent());
        }
    }
}
