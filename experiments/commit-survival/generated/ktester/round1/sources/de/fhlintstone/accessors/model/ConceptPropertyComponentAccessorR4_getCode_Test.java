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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.CodeType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("deprecation")
class ConceptPropertyComponentAccessorR4_getCode_Test {

    /**
     * Test fixture value used for the wrapped concept property code.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Mock of the wrapped FHIR R4 model object.
     */
    @Mock
    private ConceptPropertyComponent property;

    /**
     * Mock of the accessor cache (accessor factory) dependency.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptPropertyComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a wrapped concept property component together with its cache
        accessor = new ConceptPropertyComponentAccessorR4(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state survives a test case
        accessor = null;
    }

    /**
     * Provides model elements whose {@code code} element is considered "not present" by HAPI's
     * {@code hasCode()} implementation.
     */
    static Stream<Arguments> propertiesWithoutCode() {
        return Stream.of(Arguments.of("code element was never set", new ConceptPropertyComponent()), Arguments.of("code element was explicitly set to null", new ConceptPropertyComponent().setCode((String) null)), Arguments.of("code element was set to an empty string", new ConceptPropertyComponent().setCode("")));
    }

    /**
     * Provides special code values: a blank-but-non empty string, a non ASCII / Unicode value and
     * a value assigned through the primitive type instance overload of the setter.
     */
//     static Stream<Arguments> specialCodeProperties() {
//         return Stream.of(Arguments.of("blank but non empty value", new ConceptPropertyComponent().setCode(" "), " "), Arguments.of("non-ASCII / Unicode value", new ConceptPropertyComponent().setCode("\u00e4\u00f6\u00fc-\u4e2d\u6587"), "\u00e4\u00f6\u00fc-\u4e2d\u6587"), Arguments.of("value assigned via primitive type instance", new ConceptPropertyComponent().setCode(new CodeType("deprecated")), "deprecated"));
//     }

    @Test
    @DisplayName("getCode() returns an empty Optional if the wrapped property has no code")
    void test_GetCode_WithoutValue() {
        // GIVEN
        when(property.hasCode()).thenReturn(false);
        // WHEN
        final Optional<String> code = accessor.getCode();
        // THEN
        assertThat(code).isEmpty();
        verify(property, never()).getCode();
    }

    @Test
    @DisplayName("getCode() returns the code of the wrapped property if present")
    void test_GetCode_WithValue() {
        // GIVEN
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(LOREM_IPSUM);
        // WHEN
        final Optional<String> code = accessor.getCode();
        // THEN
        assertThat(code).isPresent();
        assertThat(code).contains(LOREM_IPSUM);
        assertThat(code.get()).isEqualTo(LOREM_IPSUM);
    }

    /**
     * Covers the normal path: the underlying {@link ConceptPropertyComponent} holds a non empty
     * {@code code} element, therefore {@code getCode()} must return a present {@link Optional}
     * carrying exactly that value (no trimming, no transformation).
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @ValueSource(strings = { // canonical FHIR style code
    "http://hl7.org/fhir/concept-properties#status", // simple short identifier
    "active", // URI / OID style code with dots and colons
    "urn:oid:1.2.276.0.76.11.489" })
    @DisplayName("getCode() wraps a present code into a present Optional")
    void test_GetCode_ReturnsWrappedCodeWhenPresent(final String code) {
        // GIVEN: a real model element whose code element is populated
        final ConceptPropertyComponent realProperty = new ConceptPropertyComponent().setCode(code);
        final ConceptPropertyComponentAccessorR4 localAccessor = new ConceptPropertyComponentAccessorR4(cache, realProperty);
        // WHEN
        final Optional<String> result = localAccessor.getCode();
        // THEN: the very same value is reported inside a present Optional
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
        assertThat(result.get()).isSameAs(code);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("propertiesWithoutCode")
    @DisplayName("getCode() returns an empty Optional whenever the wrapped property carries no code")
    void test_GetCode_ReturnsEmptyWhenCodeAbsent(final String description, final ConceptPropertyComponent realProperty) {
        // GIVEN: an accessor wrapping a component without a usable code
        final ConceptPropertyComponentAccessorR4 localAccessor = new ConceptPropertyComponentAccessorR4(cache, realProperty);
        // WHEN
        final Optional<String> result = localAccessor.getCode();
        // THEN: an empty Optional is returned - never null and never Optional.of(null)
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialCodeProperties")
    @DisplayName("getCode() preserves special code values verbatim")
    void test_GetCode_HandlesSpecialAndWhitespaceValues(final String description, final ConceptPropertyComponent realProperty, final String expectedCode) {
        // GIVEN
        final ConceptPropertyComponentAccessorR4 localAccessor = new ConceptPropertyComponentAccessorR4(cache, realProperty);
        // WHEN
        final Optional<String> result = localAccessor.getCode();
        // THEN: the value is neither trimmed nor transformed nor treated as absent
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expectedCode);
    }

    @Test
    @DisplayName("getCode() reflects later mutations of the wrapped component (no caching)")
    void test_GetCode_ReflectsStateChangesOnSameAccessor() {
        // SCENARIO 1: repeated invocations deliver the same value, clearing the code empties it
        final ConceptPropertyComponent statusProperty = new ConceptPropertyComponent().setCode("status");
        final ConceptPropertyComponentAccessorR4 statusAccessor = new ConceptPropertyComponentAccessorR4(cache, statusProperty);
        assertThat(statusAccessor.getCode()).contains("status");
        assertThat(statusAccessor.getCode()).contains("status");
        // equivalent to clearing the code element
        statusProperty.setCode((String) null);
        assertThat(statusAccessor.getCode()).isEmpty();
        // SCENARIO 2: an initially absent code becomes present once the element is populated
        final ConceptPropertyComponent experimentalProperty = new ConceptPropertyComponent();
        final ConceptPropertyComponentAccessorR4 experimentalAccessor = new ConceptPropertyComponentAccessorR4(cache, experimentalProperty);
        assertThat(experimentalAccessor.getCode()).isEmpty();
        experimentalProperty.setCode("experimental");
        assertThat(experimentalAccessor.getCode()).contains("experimental");
        // SCENARIO 3: overwriting the code exposes the most recently set value
        final ConceptPropertyComponent overwrittenProperty = new ConceptPropertyComponent().setCode("first");
        final ConceptPropertyComponentAccessorR4 overwrittenAccessor = new ConceptPropertyComponentAccessorR4(cache, overwrittenProperty);
        overwrittenProperty.setCode("second");
        assertThat(overwrittenAccessor.getCode()).contains("second");
    }

    @Test
    @DisplayName("getCode() never returns null and equivalent accessors expose equal Optionals")
    void test_GetCode_ContractSemantics() {
        // PART 1: the returned Optional is never null and supports functional chaining
        final ConceptPropertyComponentAccessorR4 accessorWithCode = new ConceptPropertyComponentAccessorR4(cache, new ConceptPropertyComponent().setCode("status"));
        final ConceptPropertyComponentAccessorR4 accessorWithoutCode = new ConceptPropertyComponentAccessorR4(cache, new ConceptPropertyComponent());
        final Optional<String> present = accessorWithCode.getCode();
        assertThat(present).isNotNull();
        assertThat(present.orElse(null)).isEqualTo("status");
        assertThat(present.orElseGet(() -> "fallback")).isEqualTo("status");
        assertThat(present.map(String::toUpperCase)).contains("STATUS");
        assertThat(present.filter("status"::equals)).contains("status");
        assertThat(present.filter("other"::equals)).isEmpty();
        final Optional<String> absent = accessorWithoutCode.getCode();
        assertThat(absent).isNotNull();
        assertThat(absent.orElse("fallback")).isEqualTo("fallback");
        assertThat(absent.isPresent()).isFalse();
        // PART 2: @EqualsAndHashCode(callSuper = true) makes equivalent accessors comparable and
        // identical underlying codes must produce equal Optional results
        final ConceptPropertyComponentAccessorR4 first = new ConceptPropertyComponentAccessorR4(cache, new ConceptPropertyComponent().setCode("status"));
        final ConceptPropertyComponentAccessorR4 second = new ConceptPropertyComponentAccessorR4(cache, new ConceptPropertyComponent().setCode("status"));
        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
        assertThat(first.getCode()).isEqualTo(second.getCode());
        assertThat(first.getCode()).contains("status");
    }
}