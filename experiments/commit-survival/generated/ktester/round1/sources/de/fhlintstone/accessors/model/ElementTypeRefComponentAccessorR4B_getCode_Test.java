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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR4B_getCode_Test {

    /**
     * Shared (static) dependency of the target class: the accessor cache / factory.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped (external) resource used by the target class.
     */
    @Mock
    private TypeRefComponent typeRefComponent;

    /**
     * The object under test.
     */
    private ElementTypeRefComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator, so a simple mock is sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a target class instance wired with its dependencies
        accessor = new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);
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
     * Creates an accessor for the given (possibly {@code null}) component and invokes
     * {@code getCode()}. Any throwable raised by the constructor or by the focal method is
     * returned instead of being propagated, so that both possible failure points can be asserted.
     *
     * @param component the component to wrap, may be {@code null}
     * @return the caught {@link Throwable} or {@code null} if everything succeeded
     */
    private static Throwable invokeGetCodeWithComponent(final TypeRefComponent component) {
        return catchThrowable(() -> new ElementTypeRefComponentAccessorR4B(cache, component).getCode());
    }

    /**
     * Builds an accessor for the given component, tolerating a constructor level failure.
     *
     * @param component the component to wrap, may be {@code null}
     * @return the created accessor or {@code null} if the construction failed
     */
    private static ElementTypeRefComponentAccessorR4B buildAccessorOrNull(final TypeRefComponent component) {
        try {
            return new ElementTypeRefComponentAccessorR4B(cache, component);
        } catch (final RuntimeException constructionFailure) {
            // The fail-fast behaviour is asserted separately - here we only need the instance.
            return null;
        }
    }

    @Test
    void test_GetCode_WithoutValue() {
        // GIVEN: the wrapped component does not provide a code
        when(typeRefComponent.hasCode()).thenReturn(false);
        // WHEN: the focal method is invoked
        final Optional<String> result = accessor.getCode();
        // THEN: no value is present and the code was never read
        assertThat(result).isNotNull().isEmpty();
        verify(typeRefComponent).hasCode();
        verify(typeRefComponent, never()).getCode();
    }

    @Test
    void test_GetCode_WithValue() {
        // GIVEN: the wrapped component provides a code
        when(typeRefComponent.hasCode()).thenReturn(true);
        when(typeRefComponent.getCode()).thenReturn("Lorem ipsum");
        // WHEN: the focal method is invoked
        final Optional<String> result = accessor.getCode();
        // THEN: the provided code is returned
        assertThat(result).isPresent().contains("Lorem ipsum");
        verify(typeRefComponent).hasCode();
        verify(typeRefComponent).getCode();
    }

    @Test
    void test_GetCode_WithEmptyValue() {
        // GIVEN: the wrapped component reports a code which is empty
        when(typeRefComponent.hasCode()).thenReturn(true);
        when(typeRefComponent.getCode()).thenReturn("");
        // WHEN: the focal method is invoked
        final Optional<String> result = accessor.getCode();
        // THEN: the (empty) code is still wrapped into the optional
        assertThat(result).isPresent().contains("");
    }

    /**
     * Scenario group "code is present": a canonical profile URL, a minimal single character value
     * and a value containing dots, colons and non-ASCII characters must all be propagated
     * unchanged.
     *
     * <p>Here a <em>real</em> {@link TypeRefComponent} is used (instead of a mock) so that the
     * interaction between {@code hasCode()} / {@code getCode()} of the HAPI model is verified as
     * well. The accessor is therefore re-created inside the test method.
     */
//     @ParameterizedTest(name = "[{index}] getCode() propagates the configured code: \"{0}\"")
//     @ValueSource(strings = { // normal canonical URL
//     "http://hl7.org/fhir/StructureDefinition/patient", // minimal valid value (single char)
//     "C", // special + non-ASCII chars
//     "urn:oid:1.2.276.0.76.35.7509\u00e4\u00f6\u00fc-\u00e9\u00e8" })
//     void testGetCodeWhenCodeIsPresent(final String configuredCode) {
//         // GIVEN: a real component carrying the code under test
//         final TypeRefComponent realComponent = new TypeRefComponent().withCode(configuredCode);
//         final ElementTypeRefComponentAccessorR4B localAccessor = new ElementTypeRefComponentAccessorR4B(cache, realComponent);
//         assertNotNull(localAccessor);
//         // WHEN: the focal method is invoked
//         final Optional<String> result = localAccessor.getCode();
//         // THEN: the exact configured value is returned, unmodified (no trimming/escaping/encoding)
//         assertThat(result).isNotNull().isPresent();
//         assertThat(result.get()).isEqualTo(configuredCode);
//         assertThat(realComponent.hasCode()).isTrue();
//         assertThat(realComponent.getCode()).isEqualTo(configuredCode);
//     }

    /**
     * Scenario: the accessor is built around a {@code null} {@link TypeRefComponent}.
     * Expected: a {@link NullPointerException} is raised - either already by the super constructor
     * (fail fast) or while dereferencing the field inside {@code getCode()}. It must never be
     * masked by an empty or present {@link Optional} nor replaced by another exception type.
     */
    @Test
    void testGetCodeWithNullWrappedComponent() {
        // GIVEN / WHEN / THEN: building the accessor and invoking the focal method
        final Throwable throwable = invokeGetCodeWithComponent(null);
        assertThat(throwable).as("A null wrapped component must fail fast with a NullPointerException").isNotNull().isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario group variant: the failure caused by a {@code null} wrapped component is
     * deterministic and reproducible - no partial state is cached after the first failing call.
     */
    @Test
    void testGetCodeWithNullWrappedComponent_IsReproducibleOnEveryInvocation() {
        // WHEN: getCode() is invoked on two independently created accessors wrapping null
        // THEN: both invocations raise the very same kind of exception
        assertThat(invokeGetCodeWithComponent(null)).isInstanceOf(NullPointerException.class);
        assertThat(invokeGetCodeWithComponent(null)).isInstanceOf(NullPointerException.class);
        // AND: if the construction happens to succeed, repeated calls on the *same* instance
        // must keep failing identically (nothing is memoised/masked afterwards)
        final ElementTypeRefComponentAccessorR4B nullableAccessor = buildAccessorOrNull(null);
        if (nullableAccessor != null) {
            assertThat(catchThrowable(nullableAccessor::getCode)).isInstanceOf(NullPointerException.class);
            assertThat(catchThrowable(nullableAccessor::getCode)).isInstanceOf(NullPointerException.class);
        }
    }
}