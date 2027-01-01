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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getBaseDefinition_Test {

    /**
     * Mock of the wrapped {@link StructureDefinition} (dependency of the target class).
     */
    private StructureDefinition wrapped;

    /**
     * Mock of the accessor cache / factory (constructor parameter).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    /**
     * A typical FHIR canonical URL that may be stored as base definition.
     */
    private static final String CANONICAL_URL = "http://hl7.org/fhir/StructureDefinition/resource";

    /**
     * Another typical base definition value used inside FHIR profiles.
     */
    private static final String DOMAIN_RESOURCE = "DomainResource";

    @BeforeEach
    void setupBeforeEach() {
        // given: the dependencies of the focal method
        this.wrapped = mock(StructureDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new StructureDefinitionAccessorR4B(this.cache, this.wrapped);
        assertNotNull(this.accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        Mockito.validateMockitoUsage();
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    /**
     * Creates an additional accessor around a <em>real</em> {@link StructureDefinition}, re-using
     * the mocked accessor cache of the current test.
     *
     * @param model the real model to wrap (may be {@literal null})
     * @return a fresh accessor instance
     */
    private StructureDefinitionAccessorR4B accessorFor(final StructureDefinition model) {
        return new StructureDefinitionAccessorR4B(this.cache, model);
    }

    /**
     * Forces the private final field {@code structureDefinition} of the given accessor to
     * {@literal null} (reflective corruption of the object under test).
     *
     * @param target the accessor whose internal model reference shall be nulled
     * @throws NoSuchFieldException  if the field does not exist
     * @throws IllegalAccessException if the field cannot be written
     */
    private static void nullifyWrappedModel(final StructureDefinitionAccessorR4B target) throws NoSuchFieldException, IllegalAccessException {
        final Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, null);
    }

    @Test
    void test_GetBaseDefinition_WithoutValue() {
        // given: the wrapped model reports that no base definition exists
        when(this.wrapped.hasBaseDefinition()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getBaseDefinition();
        // then: the else-branch is taken and nothing is read from the model
        assertAll(() -> assertThat(result).isNotPresent(), () -> assertThat(result.orElse(null)).isNull(), () -> verify(this.wrapped).hasBaseDefinition(), () -> verify(this.wrapped, never()).getBaseDefinition());
    }

    @Test
    void test_GetBaseDefinition_WithValue() {
        // given
        when(this.wrapped.hasBaseDefinition()).thenReturn(true);
        when(this.wrapped.getBaseDefinition()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = this.accessor.getBaseDefinition();
        // then
        assertAll(() -> assertThat(result).isPresent().contains("Lorem ipsum"), () -> Mockito.verify(this.wrapped).hasBaseDefinition(), () -> Mockito.verify(this.wrapped).getBaseDefinition());
    }

    @Test
    void test_GetBaseDefinition_WithEmptyString() {
        // given: the model claims presence but delivers an empty primitive
        when(this.wrapped.hasBaseDefinition()).thenReturn(true);
        when(this.wrapped.getBaseDefinition()).thenReturn("");
        // when
        final Optional<String> result = this.accessor.getBaseDefinition();
        // then: the accessor performs no validation/sanitising whatsoever
        assertAll(() -> assertThat(result).isPresent().contains(""), () -> assertThat(result.get()).isEmpty(), () -> verify(this.wrapped).getBaseDefinition());
    }

    @ParameterizedTest(name = "[{index}] base definition \"{0}\" is returned verbatim")
    @ValueSource(strings = { // typical canonical URL
    // short form used by FHIR profiles
    // boundary: single character
    "http://hl7.org/fhir/StructureDefinition/resource", "DomainResource", "a" })
    @DisplayName("Every populated base definition value is returned unchanged")
    void test_GetBaseDefinition_PopulatedValues_AreReturnedVerbatim(final String baseDefinition) {
        // given
        when(this.wrapped.hasBaseDefinition()).thenReturn(true);
        when(this.wrapped.getBaseDefinition()).thenReturn(baseDefinition);
        // when
        final Optional<String> result = this.accessor.getBaseDefinition();
        // then: no trimming, no prefixing – the raw value is exposed
        assertAll(() -> assertThat(result).isPresent().contains(baseDefinition), () -> assertThat(result.get()).isEqualTo(baseDefinition), () -> verify(this.wrapped).hasBaseDefinition(), () -> verify(this.wrapped).getBaseDefinition());
    }

    @Test
    @DisplayName("A real model with a configured canonical URL is exposed through the accessor")
    void test_GetBaseDefinition_WithRealModel_ReturnsConfiguredCanonicalUrl() {
        // given: a genuine HAPI model carrying a canonical URL
        final StructureDefinition model = new StructureDefinition().setBaseDefinition(CANONICAL_URL);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then
        assertAll(() -> assertThat(model.hasBaseDefinition()).isTrue(), () -> assertThat(result).isPresent().contains(CANONICAL_URL));
    }

    @Test
    @DisplayName("Repeated invocations are idempotent and leave the wrapped model untouched")
    void test_GetBaseDefinition_CalledTwice_IsIdempotentAndHasNoSideEffects() {
        // given
        final StructureDefinition model = new StructureDefinition().setBaseDefinition(DOMAIN_RESOURCE);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when: the focal method is invoked twice on the same instance
        final Optional<String> first = localAccessor.getBaseDefinition();
        final Optional<String> second = localAccessor.getBaseDefinition();
        // then: equal but independently created results, model unchanged
        assertAll(() -> assertThat(first).isPresent().contains(DOMAIN_RESOURCE), () -> assertThat(second).isPresent().contains(DOMAIN_RESOURCE), () -> assertThat(second).isEqualTo(first), () -> assertThat(second).isNotSameAs(first), () -> assertThat(model.getBaseDefinition()).isEqualTo(DOMAIN_RESOURCE));
    }

    @Test
    @DisplayName("A freshly built model without base definition leads to Optional.empty()")
    void test_GetBaseDefinition_WithNeverSetElement_ReturnsEmptyOptional() {
        // given: the baseDefinition element was never set
        final StructureDefinition model = new StructureDefinition();
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then: the else-branch is executed
        assertAll(() -> assertThat(model.hasBaseDefinition()).isFalse(), () -> assertThat(result).isNotPresent(), () -> assertThat(result.orElse(null)).isNull());
    }

    @Test
    @DisplayName("Setting the base definition explicitly to null is treated as absent (no NPE)")
    void test_GetBaseDefinition_WithExplicitNullBaseDefinition_ReturnsEmptyOptional() {
        // given
        final StructureDefinition model = new StructureDefinition().setBaseDefinition(null);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when / then
        assertAll(() -> assertThat(model.hasBaseDefinition()).isFalse(), () -> assertThat(localAccessor.getBaseDefinition()).isNotPresent());
    }

    @Test
    @DisplayName("Other populated elements (url, name, type) do not influence the result")
    void test_GetBaseDefinition_MinimalResourceWithoutBaseDefinition_ReturnsEmptyOptional() {
        // given: a minimal-but-valid resource, only the base definition is missing
        final StructureDefinition model = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/patient").setName("Patient").setType("fhir-resource");
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then: the missing base definition alone leads to an empty Optional
        assertAll(() -> assertThat(model.hasBaseDefinition()).isFalse(), () -> assertThat(result).isNotPresent(), () -> assertThat(localAccessor.getUrl()).contains("http://hl7.org/fhir/StructureDefinition/patient"));
    }

    @Test
    @DisplayName("An empty-string base definition is reported as absent by the HAPI model")
    void test_GetBaseDefinition_WithEmptyStringPrimitive_ReturnsEmptyOptional() {
        // given: an explicitly empty primitive instead of an unset element
        final StructureDefinition model = new StructureDefinition().setBaseDefinition("");
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then: hasBaseDefinition() == false → else-branch, no exception
        assertAll(() -> assertThat(model.hasBaseDefinition()).isFalse(), () -> assertThat(result).isNotPresent(), () -> assertThat(result.orElse(null)).isNull());
    }

    @ParameterizedTest(name = "[{index}] blank value \"{0}\" is preserved verbatim")
    @ValueSource(strings = { " ", "\t\n" })
    @DisplayName("Blank but non-empty values are neither trimmed nor validated")
    void test_GetBaseDefinition_WithBlankValues_ArePreservedVerbatim(final String value) {
        // given: a whitespace/control-character-only primitive (non-empty → present)
        final StructureDefinition model = new StructureDefinition().setBaseDefinition(value);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then: the exact stored value is returned
        assertAll(() -> assertThat(model.hasBaseDefinition()).isTrue(), () -> assertThat(result).isPresent().contains(value), () -> assertThat(result.get()).isEqualTo(value), () -> assertThat(result.get()).hasSize(value.length()));
    }

    @Test
    @DisplayName("An empty Optional result is not memoized")
    void test_GetBaseDefinition_EmptyResultIsNotMemoized() {
        // given: the accessor is created while the base definition is still absent
        final StructureDefinition model = new StructureDefinition().setBaseDefinition("");
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when: first invocation hits the "absent" branch
        final Optional<String> before = localAccessor.getBaseDefinition();
        // and: the underlying model is populated afterwards
        model.setBaseDefinition(CANONICAL_URL);
        final Optional<String> after = localAccessor.getBaseDefinition();
        // then: the empty result was not cached – the fresh value is visible
        assertAll(() -> assertThat(before).isNotPresent(), () -> assertThat(after).isPresent().contains(CANONICAL_URL));
    }

    @Test
    @DisplayName("A null wrapped model surfaces as NullPointerException (never as Optional.empty())")
    void test_GetBaseDefinition_WithNullModel_ThrowsNullPointerException() {
        // given: the accessor is built with a null model (the field is assigned without validation)
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(null);
        // when / then: the unconditional dereference of the field must fail loudly
        assertThrows(NullPointerException.class, localAccessor::getBaseDefinition);
    }

    @Test
    @DisplayName("Corrupting the private field to null makes the next invocation throw NullPointerException")
    void test_GetBaseDefinition_AfterReflectiveFieldCorruption_ThrowsNullPointerException() throws Exception {
        // given: a healthy accessor wrapping a populated model
        final StructureDefinition model = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/patient").setBaseDefinition(DOMAIN_RESOURCE);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        assertThat(localAccessor.getBaseDefinition()).contains(DOMAIN_RESOURCE);
        // when: the private final field is forced to null via reflection
        nullifyWrappedModel(localAccessor);
        // then: every call re-reads the field – no stale/memoized Optional is reused
        assertThrows(NullPointerException.class, localAccessor::getBaseDefinition);
    }

    @ParameterizedTest(name = "[{index}] blank value \"{0}\" is treated as absent")
    @ValueSource(strings = { " ", "\t\n" })
    @DisplayName("Whitespace-only values are normalised away by the HAPI model and reported as absent")
    void test_GetBaseDefinition_WithBlankValues_AreTreatedAsAbsent(final String value) {
        // given: a whitespace/control-character-only primitive
        final StructureDefinition model = new StructureDefinition().setBaseDefinition(value);
        final StructureDefinitionAccessorR4B localAccessor = this.accessorFor(model);
        // when
        final Optional<String> result = localAccessor.getBaseDefinition();
        // then: the HAPI model does not retain whitespace-only primitives, hence
        //       hasBaseDefinition() == false → else-branch → Optional.empty()
        assertAll(() -> assertThat(model.hasBaseDefinition()).isFalse(), () -> assertThat(result).isNotPresent(), () -> assertThat(result.orElse(null)).isNull());
    }
}
