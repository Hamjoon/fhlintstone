/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_getDefinition_Test {

    /**
     * Shared (static) dependency of the target class: the accessor cache / factory.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped HAPI R4 model object.
     */
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4 accessor;

    @Mock
    private IAccessorCache unusedMockGuard;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only forwarded to the superclass constructor and is not
        // touched by getDefinition(), so a plain mock is sufficient and can be shared.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked wrapped Property returning a known definition
        property = mock(Property.class);
        when(property.getDefinition()).thenReturn("Lorem ipsum");
        // given: the accessor under test
        accessor = new PropertyAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Scenario data for {@link #testGetDefinitionReturnsConfiguredDefinition(String, String)}.
     *
     * <p>Covers the "normal case" (a typical FHIR element definition text), the "delegation
     * fidelity" case (embedded {@code \n}, {@code \t} and repeated spaces must survive verbatim)
     * as well as the degenerate {@code null} / empty results of the delegate.
     *
     * @return the definition strings configured on the wrapped {@link Property}
     */
    static Stream<Arguments> configuredDefinitions() {
        return Stream.of(Arguments.of("typical FHIR element definition", "Indicates the code(s) which are permitted to be used in the coded element."), Arguments.of("multi-line definition returned verbatim (line breaks, tabs, repeated spaces)", "The values for the identifier.\n\tSecond line is indented with a tab\nThird line   has   repeated   spaces\n"), Arguments.of("delegate returns null", null), Arguments.of("delegate returns an empty string", ""));
    }

    @Test
    void test_GetDefinition_ReturnsDefinitionOfWrappedProperty() {
        // when
        final var definition = accessor.getDefinition();
        // then
        assertNotNull(definition);
        assertTrue(definition.contains("Lorem ipsum"));
        assertEquals("Lorem ipsum", definition);
        verify(property).getDefinition();
    }

    @Test
    void test_GetDefinition_ReturnsNullIfWrappedPropertyHasNoDefinition() {
        // given
        final var emptyProperty = mock(Property.class);
        when(emptyProperty.getDefinition()).thenReturn(null);
        final var subject = new PropertyAccessorR4(cache, emptyProperty);
        // when
        final var definition = subject.getDefinition();
        // then
        assertNull(definition);
        verify(emptyProperty).getDefinition();
    }

    @Test
    void test_GetDefinition_ReturnsEmptyStringIfWrappedPropertyIsEmpty() {
        // given
        final var blankProperty = mock(Property.class);
        when(blankProperty.getDefinition()).thenReturn("");
        final var subject = new PropertyAccessorR4(cache, blankProperty);
        // when
        final var definition = subject.getDefinition();
        // then
        assertNotNull(definition);
        assertEquals("", definition);
        verify(blankProperty).getDefinition();
    }

    /**
     * Group: {@code testGetDefinitionReturnsConfiguredDefinition}.
     *
     * <p>{@code getDefinition()} must return exactly the definition string that is configured on
     * the wrapped {@link Property} - character for character, without trimming, normalising,
     * copying or any other post-processing.
     *
     * @param scenario   human readable description of the scenario (shown in the test name)
     * @param definition the definition returned by the wrapped {@link Property}
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("configuredDefinitions")
    void testGetDefinitionReturnsConfiguredDefinition(final String scenario, final String definition) {
        // given: the fixture created in setupBeforeEach() is functional. Calling it here also
        //        consumes the stubbing registered there (Mockito runs in strict mode).
        assertEquals("Lorem ipsum", accessor.getDefinition());
        // given: the wrapped property now returns the scenario specific definition
        when(property.getDefinition()).thenReturn(definition);
        // when
        final var actual = accessor.getDefinition();
        // then: the delegate result is passed through unchanged
        assertEquals(definition, actual);
        if (definition == null) {
            assertNull(actual);
        } else {
            assertNotNull(actual);
            // identical instance => no trimming / normalisation / copying happened
            assertSame(definition, actual);
            if (!definition.isEmpty()) {
                assertTrue(actual.contains(definition));
            }
        }
        // then: exactly one delegate call per accessor call (baseline call + scenario call)
        verify(property, times(2)).getDefinition();
    }

    /**
     * Group: {@code testGetDefinitionThrowsOnNullProperty}.
     *
     * <p>Exception scenario: the accessor is created with a {@code null} {@link Property}. Because
     * {@code getDefinition()} has to dereference {@code this.property}, a
     * {@link NullPointerException} must surface - either already while constructing the accessor
     * (if the constructor guards against {@code null}) or while invoking {@code getDefinition()}
     * (if the null reference is dereferenced lazily). A silent {@code null} return is not allowed.
     */
    @Test
    void testGetDefinitionThrowsOnNullProperty() {
        // given: the shared fixture works as expected (consumes the stubbing from setup)
        assertEquals("Lorem ipsum", accessor.getDefinition());
        // expect: neither construction nor the subsequent getDefinition() call may swallow the
        //         missing wrapped Property - a NullPointerException has to be propagated
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR4 brokenAccessor = new PropertyAccessorR4(cache, null);
            brokenAccessor.getDefinition();
        });
    }
}
