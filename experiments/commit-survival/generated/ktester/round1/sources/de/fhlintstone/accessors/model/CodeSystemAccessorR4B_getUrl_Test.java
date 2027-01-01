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
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4B_getUrl_Test {

    /**
     * Dependency of the target class: the accessor cache (factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped (external) resource of the target class.
     */
    @Mock
    private CodeSystem wrapped;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the target class with its dependencies.
        assertNotNull(this.cache, "The accessor cache must be initialized.");
        assertNotNull(this.wrapped, "The wrapped CodeSystem must be initialized.");
        this.accessor = new CodeSystemAccessorR4B(this.cache, this.wrapped);
        assertNotNull(this.accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the object under test; the mocks are managed by JUnit/Mockito.
        this.accessor = null;
    }

    /**
     * Builds a dedicated accessor around a <b>real</b> {@link CodeSystem} instance, because the
     * test case descriptions work with concrete HAPI model objects instead of mocks.
     *
     * @param codeSystem the resource to wrap (never {@code null} here)
     * @return a freshly created accessor - never {@code null}
     */
    private CodeSystemAccessorR4B accessorWrapping(final CodeSystem codeSystem) {
        final CodeSystemAccessorR4B target = new CodeSystemAccessorR4B(this.cache, codeSystem);
        assertNotNull(target, "The accessor under test must be created.");
        return target;
    }

    /**
     * Test data provider for {@link #testGetUrlReturnsEmptyOptionalWhenUrlIsAbsent(String, CodeSystem)}.
     */
    static Stream<Arguments> codeSystemsWithoutUrl() {
        return Stream.of(// A freshly created CodeSystem has no url element at all.
        Arguments.of("freshly created CodeSystem without url", new CodeSystem()), // HAPI treats an explicitly assigned empty string as "not set".
        Arguments.of("explicitly assigned empty-string url", new CodeSystem().setUrl("")), // Clearing a previously set url switches the resource back to "url absent".
        Arguments.of("url cleared after having been set", new CodeSystem().setUrl("http://example.org/cs").setUrl((String) null)), // Other attributes must not influence the url lookup.
        Arguments.of("other elements populated, but no url", new CodeSystem().setName("Example").setDescription("Example description")));
    }

    @Test
    void test_GetUrl_WithoutUrl() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isEmpty();
        verify(this.wrapped).hasUrl();
        verify(this.wrapped, never()).getUrl();
    }

    @Test
    void test_GetUrl_WithUrl() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("Lorem ipsum");
        verify(this.wrapped).hasUrl();
        verify(this.wrapped).getUrl();
    }

    @Test
    void test_GetUrl_ReturnsNewOptionalInstance() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("http://example.com/CodeSystem/test");
        // when
        final Optional<String> first = this.accessor.getUrl();
        final Optional<String> second = this.accessor.getUrl();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("http://example.com/CodeSystem/test");
    }

    /**
     * Scenario: the underlying {@link CodeSystem} carries a url element, therefore {@code getUrl()}
     * must wrap it into a <i>present</i> {@link Optional} whose value equals the input byte-for-byte
     * (also for urls containing query strings and fragments).
     */
    @ParameterizedTest(name = "[{index}] url = \"{0}\"")
    @ValueSource(strings = { "http://example.org/fhir/CodeSystem/test-codes", "https://loinc.org/cs/2.70/version/2.70", "http://example.org/CodeSystem/x?a=1&b=2#frag" })
    void testGetUrlReturnsValueWhenUrlIsSet(final String url) {
        // given: a real resource with the url set
        final CodeSystem codeSystem = new CodeSystem().setUrl(url);
        final CodeSystemAccessorR4B target = accessorWrapping(codeSystem);
        // when
        final Optional<String> result = target.getUrl();
        // then: the optional is present and holds exactly the given url
        assertThat(result).as("The returned optional must be present.").isPresent();
        assertThat(result.get()).isEqualTo(url);
        assertThat(result).contains(url);
    }

    /**
     * Idempotency: repeated invocations on the same accessor instance always deliver an equal
     * present optional with the same value; no state is cached or mutated in between.
     */
    @ParameterizedTest(name = "[{index}] repeated invocations = {0}")
    @ValueSource(ints = { 1, 2, 3, 5 })
    void testGetUrlIsIdempotentAcrossRepeatedInvocations(final int invocations) {
        // given
        final String url = "urn:oid:1.2.3.4";
        final CodeSystemAccessorR4B target = accessorWrapping(new CodeSystem().setUrl(url));
        // when: invoke several times and remember the very first result
        Optional<String> first = null;
        for (int i = 0; i < invocations; i++) {
            final Optional<String> current = target.getUrl();
            // then: every single invocation delivers the same value
            assertThat(current).isPresent();
            assertThat(current).contains(url);
            if (first == null) {
                first = current;
            }
        }
        // and: an additional invocation still yields an equal (though new) optional instance
        assertThat(target.getUrl()).isEqualTo(first).isNotSameAs(first);
    }

    /**
     * All "no url available" variants: a fresh resource, an explicitly emptied url, a url that was
     * cleared again, and a resource that only carries unrelated elements. In all cases the accessor
     * must return {@link Optional#empty()} instead of {@code null} and must not throw.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("codeSystemsWithoutUrl")
    void testGetUrlReturnsEmptyOptionalWhenUrlIsAbsent(final String scenario, final CodeSystem codeSystem) {
        // given
        final CodeSystemAccessorR4B target = accessorWrapping(codeSystem);
        // when
        final Optional<String> result = target.getUrl();
        // then
        assertThat(result).as("Scenario '%s': must never return null.", scenario).isNotNull();
        assertThat(result).as("Scenario '%s'.", scenario).isEmpty();
        assertThat(result.isPresent()).as("Scenario '%s'.", scenario).isFalse();
    }

    /**
     * A resource carrying only an id (no url) must not cause any failure inside {@code getUrl()}.
     */
//     @Test
//     @DisplayName("getUrl() does not throw for a minimal resource that only carries an id")
//     void testGetUrlDoesNotThrowForMinimalResource() {
//         // given: only the logical id is set - no url, no name, no description
//         final CodeSystemAccessorR4B target = accessorWrapping(new CodeSystem().setId("cs-1"));
//         // when / then: no exception escapes the accessor ...
//         assertThatCode(target::getUrl).doesNotThrowAnyException();
//         // ... and the result is a well-defined empty optional
//         final Optional<String> result = target.getUrl();
//         assertThat(result).isNotNull();
//         assertThat(result).isEmpty();
//     }

    /**
     * Invalid input: a {@code null} resource must fail fast (at construction time or at the latest
     * during the lookup) instead of silently producing a misleading empty {@link Optional}.
     */
    @Test
    @DisplayName("A null wrapped CodeSystem fails fast instead of returning a misleading empty Optional")
    void testGetUrlFailsFastForNullCodeSystem() {
        // when: build the accessor with a null resource and perform the lookup
        final Throwable failure = catchThrowable(() -> {
            final CodeSystemAccessorR4B target = new CodeSystemAccessorR4B(this.cache, (CodeSystem) null);
            target.getUrl();
        });
        // then: the misuse is reported loudly with a runtime exception
        assertThat(failure).as("A null CodeSystem must not be handled silently.").isNotNull();
        assertThat(failure).isInstanceOf(RuntimeException.class);
    }
}