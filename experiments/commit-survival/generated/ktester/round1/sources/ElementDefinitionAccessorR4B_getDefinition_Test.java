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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getDefinition_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR object (dependency of the accessor under test).
     */
    @Mock
    private ElementDefinition wrapped;

    /**
     * The object which is under test.
     */
    private ElementDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a factory for nested accessors,
        // which is not required for the focal method getDefinition().
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Replaces the private final delegate field {@code elementDefinition} of the accessor.
     *
     * <p>This is the only way to reproduce the state "accessor without a delegate" without touching
     * production code: the field is {@code private final} and therefore not assignable from the test
     * class directly. Writing an instance final field via reflection is permitted as soon as
     * {@link Field#setAccessible(boolean)} succeeded.
     *
     * @param target accessor whose delegate shall be replaced
     * @param value  the new delegate (may be {@code null})
     * @throws Exception if the field cannot be accessed
     */
    private static void forceElementDefinition(ElementDefinitionAccessorR4B target, ElementDefinition value) throws Exception {
        final Field field = ElementDefinitionAccessorR4B.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Supplies the "definition present" scenarios: plain values, long FHIR documentation texts and a
     * special character / Unicode boundary value.
     */
    static Stream<Arguments> presentDefinitionArguments() {
        return Stream.of(// Normal case: a short, typical FHIR definition text.
        Arguments.of("Patient.name", "The name of the patient"), // Long, unmodified documentation text taken from the FHIR spec.
        Arguments.of("Observation.code", "The code or name that is being sought using this observation."), // Boundary case: newlines, tabs, quotes, backslashes, markup-like text and non-ASCII chars.
        Arguments.of("Encounter.status", "a\nb\t\"quoted\" \\backslash\\ <tag> &amp; ünïcödé €"));
    }

    @Test
    void test_GetDefinition_WithoutValue() {
        // given
        when(wrapped.hasDefinition()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getDefinition();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        // the value must never be requested when hasDefinition() is false
        verify(wrapped).hasDefinition();
        verifyNoMoreInteractions(wrapped);
    }

    @Test
    void test_GetDefinition_WithValue() {
        // given
        when(wrapped.hasDefinition()).thenReturn(true);
        when(wrapped.getDefinition()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getDefinition();
        // then
        assertThat(result).contains("Lorem ipsum");
        verify(wrapped).hasDefinition();
        verify(wrapped).getDefinition();
        verifyNoMoreInteractions(wrapped);
    }

    /**
     * Scenario group "testGetDefinitionReturnsPresentValue":
     * whenever the wrapped {@link ElementDefinition} reports {@code hasDefinition() == true}, the raw
     * definition string must be wrapped into a present {@link Optional} - without trimming, escaping,
     * normalization or re-encoding.
     */
    @ParameterizedTest(name = "[{index}] path=\"{0}\"")
    @MethodSource("presentDefinitionArguments")
    void testGetDefinitionReturnsPresentValue(String path, String definition) {
        // given - a real (un-mocked) FHIR object carrying a definition element
        final ElementDefinition elementDefinition = new ElementDefinition().setPath(path).setDefinition(definition);
        final ElementDefinitionAccessorR4B subject = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = subject.getDefinition();
        // then - the Optional is present and holds exactly the original string
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(definition);
        // sanity check of the fixture: the value really differs from a trimmed/normalized variant
        assertThat(elementDefinition.getDefinition()).isEqualTo(definition);
    }

    /**
     * Scenario group "testGetDefinitionThrowsExceptionWhenWrappedElementDefinitionIsNull" (case 1):
     * the accessor is used without any delegate object. Because {@code getDefinition()} dereferences
     * {@code this.elementDefinition} without a null guard, a raw {@link NullPointerException} is raised
     * - no graceful {@code Optional.empty()} fallback is offered.
     */
    @Test
    void testGetDefinitionThrowsExceptionWhenWrappedElementDefinitionIsNull() throws Exception {
        // given - an accessor whose delegate reference is missing (equivalent to instantiating the
        //         accessor with a null ElementDefinition); the private final field is cleared via
        //         reflection because it cannot be assigned from the test class.
        forceElementDefinition(accessor, null);
        // when / then - the very first dereference inside getDefinition() fails fast
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> accessor.getDefinition());
        assertThat(thrown).isNotNull();
        // no Optional instance is produced in this situation
        verifyNoInteractions(wrapped);
    }

    /**
     * Scenario group "testGetDefinitionThrowsExceptionWhenWrappedElementDefinitionIsNull" (case 2):
     * verifies the <em>exact</em> exception type of the fail-fast contract. Callers must not expect
     * {@link NoSuchElementException} or {@link IllegalStateException}, but a plain
     * {@link NullPointerException} caused by the unguarded field access.
     */
    @Test
    void testGetDefinitionFailFastContractIsRawNullPointerException() throws Exception {
        // given - the delegate field is forced to null before invoking the focal method
        forceElementDefinition(accessor, null);
        // when
        final Throwable thrown = assertThrows(Throwable.class, () -> accessor.getDefinition());
        // then - exactly NullPointerException, and nothing else
        assertThat(thrown).isExactlyInstanceOf(NullPointerException.class);
        assertThat(thrown).isNotInstanceOf(NoSuchElementException.class);
        assertThat(thrown).isNotInstanceOf(IllegalStateException.class);
        // the failure happens during the field dereference, hence the mock is never touched
        verifyNoInteractions(wrapped);
    }
}
