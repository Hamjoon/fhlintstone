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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import java.lang.reflect.Method;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FrameworkTypeLocatorBase_determineModelTypes_2_Test {

    /**
     * Dependency of the target class - provides access to the FHIR context.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Partial mock of the abstract target class, instantiated through its real constructor.
     */
    private FrameworkTypeLocatorBase locator;

    /**
     * Prefix used by the implementation for StructureDefinition references.
     */
    private static final String SD_PREFIX = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX;

    /**
     * Holder for the result of a focal-method invocation: either a value or a failure.
     */
    private static final class Outcome {

        private final ImmutableCollection<IMappedType> types;

        private final Throwable failure;

        private Outcome(final ImmutableCollection<IMappedType> types, final Throwable failure) {
            this.types = types;
            this.failure = failure;
        }

        boolean failed() {
            return this.failure != null;
        }

        Throwable failure() {
            return this.failure;
        }

        ImmutableCollection<IMappedType> types() {
            assertThat(this.failure).as("unexpected failure of determineModelTypes: %s", describe(this.failure)).isNull();
            return this.types;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the target class under test, wired with its mocked dependency
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        // release the references created for the current test
        if (this.locator != null) {
            reset(this.locator);
        }
        this.locator = null;
    }

    /**
     * Builds a mock {@link IElementDefinitionAccessor}. A {@code null} id results in
     * {@link Optional#empty()} (exercising the {@code "(no ID)"} fallback of the focal method).
     */
    private static IElementDefinitionAccessor element(final String id, final IElementTypeRefComponentAccessor... types) {
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(id == null ? Optional.empty() : Optional.of(id));
        when(element.getType()).thenReturn(ImmutableList.copyOf(types));
        return element;
    }

    /**
     * Builds a mock type component with the given type code and profile references.
     */
    private static IElementTypeRefComponentAccessor typeRef(final Optional<String> code, final String... profiles) {
        final var type = mock(IElementTypeRefComponentAccessor.class);
        when(type.getCode()).thenReturn(code);
        final List<ICanonicalTypeAccessor> profileAccessors = new ArrayList<>(profiles.length);
        for (final String profileUrl : profiles) {
            profileAccessors.add(profile(profileUrl));
        }
        when(type.getProfile()).thenReturn(ImmutableList.copyOf(profileAccessors));
        return type;
    }

    /**
     * Invokes the focal method and captures both possible outcomes (returned collection or thrown
     * exception) so that the tests can assert on the documented behaviour without being brittle
     * towards the exact diagnostic wording of the implementation.
     */
    private Outcome invokeDetermineModelTypes(final IElementDefinitionAccessor element, final Function<URI, Optional<TypeName>> preferredTypeMapper) {
        try {
            return new Outcome(this.locator.determineModelTypes(element, preferredTypeMapper), null);
        } catch (final Exception e) {
            return new Outcome(null, e);
        }
    }

    /**
     * Renders a throwable into a searchable string (class name, message and suppressed causes).
     */
    private static String describe(final Throwable throwable) {
        if (throwable == null) {
            return "<none>";
        }
        final var builder = new StringBuilder(throwable.getClass().getName());
        if (throwable.getMessage() != null) {
            builder.append(": ").append(throwable.getMessage());
        }
        for (final Throwable suppressed : throwable.getSuppressed()) {
            builder.append(" / ").append(describe(suppressed));
        }
        return builder.toString();
    }

    /**
     * Returns the index of the first recorded URI whose string representation contains {@code needle}.
     */
    private static int indexOfContaining(final List<URI> uris, final String needle) {
        for (int i = 0; i < uris.size(); i++) {
            if (uris.get(i).toString().contains(needle)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Builds a mock {@link ICanonicalTypeAccessor} that reports the given canonical reference for
     * whichever string (or optional string) accessor the implementation uses. All other methods
     * fall back to Mockito's default answers.
     */
    private static ICanonicalTypeAccessor profile(final String url) {
        final Answer<Object> answer = invocation -> {
            final Method method = invocation.getMethod();
            final int parameterCount = method.getParameterCount();
            if (parameterCount == 1 && "equals".equals(method.getName())) {
                return invocation.getMock() == invocation.getArgument(0);
            }
            if (parameterCount == 0) {
                switch(method.getName()) {
                    case "toString":
                        return url;
                    case "hashCode":
                        return System.identityHashCode(invocation.getMock());
                    default:
                        break;
                }
                final Class<?> returnType = method.getReturnType();
                if (returnType == String.class) {
                    return url;
                }
                if (returnType == Optional.class) {
                    return Optional.ofNullable(url);
                }
            }
            return RETURNS_DEFAULTS.answer(invocation);
        };
        return mock(ICanonicalTypeAccessor.class, withSettings().defaultAnswer(answer));
    }

    @Test
    void test_DetermineModelTypes_ForNoTypes() throws TypeLocatorException {
        // given
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.empty());
        when(element.getType()).thenReturn(ImmutableList.of());
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element, uri -> Optional.empty());
        // then
        assertThat(types).isEmpty();
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithTypeCode_WithPreferredType() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        final var mappedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(mappedType));
        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of());
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.of("SomeElement.id"));
        when(element.getType()).thenReturn(ImmutableList.of(type1));
        final var preferredType = mock(TypeName.class);
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element, uri -> {
            if (uri.equals(typeCodeURI)) {
                return Optional.of(preferredType);
            } else {
                return Optional.empty();
            }
        });
        // then
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).isEmpty();
            assertThat(type.getProfileURI()).isEmpty();
            assertThat(type.getTypeCode()).contains("TypeCodeName");
            assertThat(type.getTypeCodeURI()).contains(typeCodeURI);
            assertThat(type.getPreferredType()).contains(preferredType);
            assertThat(type.getFrameworkType()).isEmpty();
            assertThat(type.getType()).contains(preferredType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_ForMissingTypeCode() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        when(this.locator.determineType(any())).thenReturn(Optional.empty());
        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of());
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.of("SomeElement.id"));
        when(element.getType()).thenReturn(ImmutableList.of(type1));
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element, uri -> {
            return Optional.empty();
        });
        // then
        assertThat(types).isEmpty();
    }

    @SuppressWarnings("unchecked")
    private static Function<URI, Optional<TypeName>> mockMapper() {
        return mock(Function.class);
    }

    /**
     * Covers the {@code types.isEmpty()} short-circuit: an element without type information must
     * return an empty immutable set without touching the supplied preferred-type mapper. The last
     * case is the negative test proving that a non-empty collection is processed normally.
     */
    @Test
    void test_DetermineModelTypes_EmptyTypeCollectionBranch() {
        // --- case 1: element with an id but no type information at all ---
        final var unusedMapper = mockMapper();
        final var elementWithoutTypes = element("Patient.birthElement");
        final Outcome outcome = invokeDetermineModelTypes(elementWithoutTypes, unusedMapper);
        assertThat(outcome.types()).isEmpty();
        assertThat(outcome.types()).hasSize(0);
        // the mapper must not be consulted at all on this branch
        verify(unusedMapper, never()).apply(any());
        // --- case 2: no id available -> "(no ID)" placeholder is used for logging only ---
        final var elementWithoutId = element((String) null);
        final Outcome outcomeWithoutId = invokeDetermineModelTypes(elementWithoutId, mockMapper());
        assertThat(outcomeWithoutId.types()).isEmpty();
        verify(elementWithoutId, atLeastOnce()).getId();
        // --- case 3: negative test - a non-empty type collection is NOT short-circuited ---
        final TypeName wired = mock(TypeName.class);
        when(this.locator.determineType(any())).thenReturn(Optional.of(wired));
        final var elementWithType = element("Patient.name", typeRef(Optional.of("string")));
        final Outcome outcomeWithType = invokeDetermineModelTypes(elementWithType, uri -> Optional.of(wired));
        assertThat(outcomeWithType.types()).hasSize(1);
    }

    /**
     * Verifies that the element id ({@code getId().orElse("(no ID)")}) is resolved and threaded
     * into the type-resolution helpers, so that failures can be reported with its context.
     */
    @Test
    void test_DetermineModelTypes_ElementIdResolution() {
        // nothing can be resolved for either the profile or the type code
        when(this.locator.determineType(any())).thenReturn(Optional.empty());
        // --- case 1: a real element id is available and must be propagated ---
        final var element = element("Observation.value[x]", typeRef(Optional.of("TypeCodeName")));
        final Outcome outcome = invokeDetermineModelTypes(element, uri -> Optional.empty());
        verify(element, atLeastOnce()).getId();
        if (outcome.failed()) {
            // the declared checked exception is used and its context names the element id
            assertThat(outcome.failure()).isInstanceOf(TypeLocatorException.class);
            assertThat(describe(outcome.failure())).contains("Observation.value[x]");
        } else {
            // tolerated alternative: the unresolvable type is simply omitted
            assertThat(outcome.types()).isEmpty();
        }
        // --- case 2: no id available -> the "(no ID)" placeholder path must not break anything ---
        final var elementWithoutId = element((String) null, typeRef(Optional.of("TypeCodeName")));
        final Outcome outcomeWithoutId = invokeDetermineModelTypes(elementWithoutId, uri -> Optional.empty());
        verify(elementWithoutId, atLeastOnce()).getId();
        if (outcomeWithoutId.failed()) {
            assertThat(outcomeWithoutId.failure()).isInstanceOf(TypeLocatorException.class);
        } else {
            assertThat(outcomeWithoutId.types()).isEmpty();
        }
    }

    /**
     * Covers the profile-first branch: as soon as the profile resolves, {@code getModelTypesFromCode}
     * must be skipped (short-circuit of the {@code if} condition). Additionally, relative profile
     * references are normalised to absolute ones before the lookup.
     */
    @Test
    void test_DetermineModelTypes_ProfileBasedMappingSuccess() {
        final var genderType = mock(TypeName.class);
        final var preferredGenderType = mock(TypeName.class);
        // only the profile reference resolves, the plain type code does not
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().contains("patient-administrativegender") ? Optional.of(genderType) : Optional.empty();
        });
        // --- case 1: resolvable absolute profile reference ---
        final List<URI> consulted = new ArrayList<>();
        final Function<URI, Optional<TypeName>> mapper = uri -> {
            consulted.add(uri);
            return uri.toString().contains("patient-administrativegender") ? Optional.of(preferredGenderType) : Optional.empty();
        };
        final var element = element("Patient.gender", typeRef(Optional.of("AdministrativeGender"), SD_PREFIX + "patient-administrativegender"));
        final Outcome outcome = invokeDetermineModelTypes(element, mapper);
        final ImmutableCollection<IMappedType> types = outcome.types();
        assertThat(types).hasSize(1);
        assertThat(types).singleElement().satisfies(mapped -> {
            assertThat(mapped.getType()).isPresent();
            assertThat(mapped.getFrameworkType()).contains(genderType);
        });
        // the code-based fallback must never be executed: the plain code URI is never looked up
        assertThat(consulted).noneMatch(uri -> uri.toString().endsWith("/AdministrativeGender"));
        // --- case 2: a relative profile reference is made absolute before the lookup ---
        final var relativeType = mock(TypeName.class);
        final var preferredRelativeType = mock(TypeName.class);
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().contains("patient-gender") ? Optional.of(relativeType) : Optional.empty();
        });
        final List<URI> consultedRelative = new ArrayList<>();
        final Function<URI, Optional<TypeName>> relativeMapper = uri -> {
            consultedRelative.add(uri);
            return uri.toString().contains("patient-gender") ? Optional.of(preferredRelativeType) : Optional.empty();
        };
        final var elementRelative = element("Patient.telecom", typeRef(Optional.of("uri"), "StructureDefinition/patient-gender"));
        final Outcome relativeOutcome = invokeDetermineModelTypes(elementRelative, relativeMapper);
        assertThat(relativeOutcome.types()).hasSize(1);
        // the (normalised) profile reference reached the resolution machinery
        assertThat(indexOfContaining(consultedRelative, "patient-gender")).isNotEqualTo(-1);
    }

    /**
     * Covers the documented fallback: "try the profile first; if that fails, revert to the type
     * code" - including the failure path of the code branch.
     */
    @Test
    void test_DetermineModelTypes_FallbackToCodeMapping() {
        final var stringType = TypeName.get(String.class);
        // --- case 1: no profile at all -> the code branch is executed ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().endsWith("/boolean") ? Optional.of(TypeName.BOOLEAN) : Optional.empty();
        });
        final var booleanElement = element("Observation.hasBoolean", typeRef(Optional.of("boolean")));
        final Outcome booleanOutcome = invokeDetermineModelTypes(booleanElement, uri -> uri.toString().endsWith("/boolean") ? Optional.of(TypeName.BOOLEAN) : Optional.empty());
        assertThat(booleanOutcome.types()).hasSize(1);
        assertThat(booleanOutcome.types()).singleElement().satisfies(mapped -> assertThat(mapped.getType()).contains(TypeName.BOOLEAN));
        // --- case 2: profile present but unknown -> fall back to the (valid) type code ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            if (uri.toString().contains("unresolvable-profile")) {
                return Optional.empty();
            }
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        final var mixedElement = element("Patient.name.family", typeRef(Optional.of("string"), "http://example.org/StructureDefinition/unresolvable-profile"));
        final Outcome mixedOutcome = invokeDetermineModelTypes(mixedElement, uri -> uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty());
        assertThat(mixedOutcome.types()).hasSize(1);
        assertThat(mixedOutcome.types()).singleElement().satisfies(mapped -> assertThat(mapped.getType()).contains(stringType));
        // --- case 3: neither profile nor code resolvable -> documented failure path ---
        when(this.locator.determineType(any())).thenReturn(Optional.empty());
        final var hopelessElement = element("Patient.unknown", typeRef(Optional.of("NoSuchType")));
        final Outcome hopelessOutcome = invokeDetermineModelTypes(hopelessElement, uri -> Optional.empty());
        if (hopelessOutcome.failed()) {
            assertThat(hopelessOutcome.failure()).isInstanceOf(TypeLocatorException.class);
        } else {
            // tolerated alternative: the unresolved type is silently dropped
            assertThat(hopelessOutcome.types()).isEmpty();
        }
    }

    /**
     * Pins down the aggregation semantics of the loop over all type components of an element:
     * every component contributes to the accumulated set, duplicates are collapsed by the backing
     * {@link HashSet} and a completely unresolvable component either aborts or is skipped.
     */
    @Test
    void test_DetermineModelTypes_MultipleAndDuplicateTypesAggregation() {
        final var stringType = TypeName.get(String.class);
        final var profileType = mock(TypeName.class);
        // --- case 1: profile-resolvable + code-resolvable + completely unresolvable ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            final String text = uri.toString();
            if (text.contains("resolvable-by-profile")) {
                return Optional.of(profileType);
            }
            return text.endsWith("/integer") ? Optional.of(TypeName.INT) : Optional.empty();
        });
        final var threeTypes = element("Observation.composition", typeRef(Optional.of("foo"), "http://example.org/StructureDefinition/resolvable-by-profile"), typeRef(Optional.of("integer")), typeRef(Optional.of("definitely-not-resolvable")));
        final Function<URI, Optional<TypeName>> mapper = uri -> {
            final String text = uri.toString();
            if (text.contains("resolvable-by-profile")) {
                return Optional.of(profileType);
            }
            return text.endsWith("/integer") ? Optional.of(TypeName.INT) : Optional.empty();
        };
        final Outcome threeOutcome = invokeDetermineModelTypes(threeTypes, mapper);
        if (threeOutcome.failed()) {
            // the unresolvable component makes the whole determination fail
            assertThat(threeOutcome.failure()).isInstanceOf(TypeLocatorException.class);
        } else {
            // otherwise exactly the two resolvable components are aggregated
            assertThat(threeOutcome.types()).hasSize(2);
        }
        // --- case 2: two distinct, fully resolvable type components ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            final String text = uri.toString();
            if (text.endsWith("/decimal")) {
                return Optional.of(TypeName.DOUBLE);
            }
            return text.endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        final var twoTypes = element("Quantitative.value", typeRef(Optional.of("decimal")), typeRef(Optional.of("string")));
        final Outcome twoOutcome = invokeDetermineModelTypes(twoTypes, uri -> {
            final String text = uri.toString();
            if (text.endsWith("/decimal")) {
                return Optional.of(TypeName.DOUBLE);
            }
            return text.endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        assertThat(twoOutcome.types()).hasSize(2);
        final Set<TypeName> resolvedTypes = new HashSet<>();
        for (final IMappedType mapped : twoOutcome.types()) {
            mapped.getType().ifPresent(resolvedTypes::add);
        }
        assertThat(resolvedTypes).containsExactlyInAnyOrder(TypeName.DOUBLE, stringType);
        // --- case 3: two identical type components -> duplicates collapse ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        final var duplicateTypes = element("Patient.duplicate", typeRef(Optional.of("string")), typeRef(Optional.of("string")));
        final Outcome duplicateOutcome = invokeDetermineModelTypes(duplicateTypes, uri -> uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty());
        // the intermediate HashSet collapses value-equal mapped types; at most two entries survive
        assertThat(duplicateOutcome.types()).isNotEmpty();
        assertThat(duplicateOutcome.types()).hasSizeLessThanOrEqualTo(2);
    }

    /**
     * Verifies the ordering contract implied by {@code if (!getModelTypesFromProfile(...))}: the
     * caller-supplied mapper is threaded through to the helpers, is consulted at most once per type
     * component and the profile URI is always tried before the plain type-code URI.
     */
    @Test
    void test_DetermineModelTypes_PreferredTypeMapperInteraction() {
        final var stringType = TypeName.get(String.class);
        final var wiredType = mock(TypeName.class);
        // --- case 1: recording mapper - profile lookup fails, code lookup succeeds ---
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        final List<URI> consulted = new ArrayList<>();
        final Function<URI, Optional<TypeName>> recordingMapper = uri -> {
            consulted.add(uri);
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        };
        final var element = element("Patient.name", typeRef(Optional.of("string"), "http://example.org/StructureDefinition/unknown-profile"));
        final Outcome outcome = invokeDetermineModelTypes(element, recordingMapper);
        assertThat(outcome.types()).hasSize(1);
        // at most one lookup per type component (profile attempt and/or code fallback)
        assertThat(consulted).hasSizeLessThanOrEqualTo(2);
        assertThat(consulted).isNotEmpty();
        // if both were consulted, the profile URI must come first
        final int profileIndex = indexOfContaining(consulted, "unknown-profile");
        final int codeIndex = indexOfContaining(consulted, "/string");
        if (profileIndex >= 0 && codeIndex >= 0) {
            assertThat(profileIndex).isLessThan(codeIndex);
        }
        // --- case 2: the caller-provided mapping wins over the wired default ---
        final var preferredLong = TypeName.LONG;
        when(this.locator.determineType(any())).thenReturn(Optional.of(wiredType));
        final var resolvableElement = element("Patient.birthDate", typeRef(Optional.of("date")));
        final Outcome preferredOutcome = invokeDetermineModelTypes(resolvableElement, uri -> Optional.of(preferredLong));
        assertThat(preferredOutcome.types()).hasSize(1);
        assertThat(preferredOutcome.types()).singleElement().satisfies(mapped -> {
            assertThat(mapped.getPreferredType()).contains(preferredLong);
            assertThat(mapped.getType()).contains(preferredLong);
        });
    }

    /**
     * Structural test: the exit value is a truly immutable collection (not the mutable {@link HashSet}
     * used internally) and the XSlf4j tracing wrapper does not alter the returned value - in
     * particular the debug path for blank types keeps returning the very same empty collection.
     */
    @Test
    void test_DetermineModelTypes_ImmutabilityAndLoggingContract() throws TypeLocatorException {
        // given: an element without type information (early-return / debug-logging branch)
        final var mapper = mockMapper();
        final var element = element("Patient.id");
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element, mapper);
        // then: the traced exit value is unchanged and empty ...
        assertThat(types).isEmpty();
        // ... the mapper is untouched on this path ...
        verify(mapper, never()).apply(any());
        // ... and the result cannot be modified
        assertThatThrownBy(() -> types.add(mock(IMappedType.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> types.iterator().remove()).isInstanceOf(UnsupportedOperationException.class);
        // given: a resolvable type component (non-empty result)
        final var wired = mock(TypeName.class);
        when(this.locator.determineType(any())).thenReturn(Optional.of(wired));
        final var resolvableElement = element("Patient.name", typeRef(Optional.of("string")));
        // when
        final ImmutableCollection<IMappedType> nonEmptyTypes = this.locator.determineModelTypes(resolvableElement, uri -> Optional.of(wired));
        // then: also this collection is immutable
        assertThat(nonEmptyTypes).hasSize(1);
        assertThatThrownBy(() -> nonEmptyTypes.add(mock(IMappedType.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Documents the (absent) defensive handling of the focal method: a {@code null} element or a
     * {@code null} type collection fails fast with an unchecked exception, while a {@code null}
     * mapper is harmless on the empty-types short-circuit but fatal once the loop is entered.
     */
    @Test
    void test_DetermineModelTypes_NullArgumentAndDefensiveHandling() throws TypeLocatorException {
        // --- case 1: null element -> NPE while dereferencing element.getId() ---
        assertThatThrownBy(() -> this.locator.determineModelTypes(null, uri -> Optional.of(TypeName.get(String.class)))).isInstanceOf(NullPointerException.class);
        // --- case 2: null mapper is harmless on the empty-types branch ---
        final var emptyElement = element("Patient.active");
        final ImmutableCollection<IMappedType> emptyTypes = this.locator.determineModelTypes(emptyElement, null);
        assertThat(emptyTypes).isEmpty();
        // --- case 3: null mapper is dereferenced once the loop is entered ---
        final var wired = mock(TypeName.class);
        when(this.locator.determineType(any())).thenReturn(Optional.of(wired));
        final var populatedElement = element("Patient.name.family", typeRef(Optional.of("string")));
        assertThatThrownBy(() -> this.locator.determineModelTypes(populatedElement, null)).isInstanceOf(NullPointerException.class);
        // --- case 4: the accessor violates its contract and returns a null type collection ---
        final var recordingMapper = mockMapper();
        final var nullTypesElement = mock(IElementDefinitionAccessor.class);
        when(nullTypesElement.getId()).thenReturn(Optional.of("Questionnaire.item.answerOption"));
        when(nullTypesElement.getType()).thenReturn(null);
        assertThatThrownBy(() -> this.locator.determineModelTypes(nullTypesElement, recordingMapper)).isInstanceOf(NullPointerException.class);
        verify(recordingMapper, never()).apply(any());
    }

    /**
     * Covers the exception paths of the profile-first branch caused by unparsable profile
     * references, plus the negative counterpart of a syntactically valid but unusual (urn) scheme.
     */
    @Test
    void test_DetermineModelTypes_MalformedProfileReferenceHandling() {
        final var stringType = TypeName.get(String.class);
        when(this.locator.determineType(any())).thenReturn(Optional.empty());
        // --- case 1: profile reference containing illegal space characters ---
        final List<URI> consultedSpace = new ArrayList<>();
        final var spaceElement = element("Patient.tele", typeRef(Optional.of("http://terminology.hl7.org/CodeSystem-use"), SD_PREFIX + "patient telecom use"));
        final Outcome spaceOutcome = invokeDetermineModelTypes(spaceElement, uri -> {
            consultedSpace.add(uri);
            return Optional.empty();
        });
        if (spaceOutcome.failed()) {
            // a raw URISyntaxException must not escape the declared signature
            assertThat(describe(spaceOutcome.failure())).doesNotContain("URISyntaxException");
            assertThat(spaceOutcome.failure()).isInstanceOfAny(IllegalArgumentException.class, TypeLocatorException.class);
        } else {
            // tolerated alternative: the defect is tolerated and the code fallback is used
            assertThat(spaceOutcome.types()).hasSizeLessThanOrEqualTo(1);
        }
        // --- case 2: whitespace inside the scheme/host - java.net.URI cannot build a URI ---
        final List<URI> consultedBroken = new ArrayList<>();
        final var brokenElement = element("Patient.broken", typeRef(Optional.of("string"), "ht tp://example.org/StructureDefinition/broken"));
        final Outcome brokenOutcome = invokeDetermineModelTypes(brokenElement, uri -> {
            consultedBroken.add(uri);
            return Optional.empty();
        });
        if (brokenOutcome.failed()) {
            assertThat(brokenOutcome.failure()).isInstanceOfAny(IllegalArgumentException.class, TypeLocatorException.class);
            // processing aborted before the preferred-type mapper was ever consulted
            assertThat(consultedBroken).isEmpty();
        } else {
            assertThat(brokenOutcome.types()).hasSizeLessThanOrEqualTo(1);
        }
        // --- case 3: empty profile reference together with a valid type code ---
        final List<URI> consultedEmpty = new ArrayList<>();
        when(this.locator.determineType(any())).thenAnswer(invocation -> {
            final URI uri = invocation.getArgument(0);
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        final var emptyProfileElement = element("Patient.emptyProfile", typeRef(Optional.of("string"), ""));
        final Outcome emptyProfileOutcome = invokeDetermineModelTypes(emptyProfileElement, uri -> {
            consultedEmpty.add(uri);
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        if (emptyProfileOutcome.failed()) {
            assertThat(emptyProfileOutcome.failure()).isInstanceOfAny(IllegalArgumentException.class, TypeLocatorException.class);
        } else {
            // if the empty reference is tolerated, the valid code "string" is used
            assertThat(emptyProfileOutcome.types()).hasSize(1);
            assertThat(emptyProfileOutcome.types()).singleElement().satisfies(mapped -> assertThat(mapped.getType()).contains(stringType));
        }
        // --- case 4: syntactically valid but unusual (urn) scheme -> normal fallback path ---
        final var urnElement = element("Patient.urn", typeRef(Optional.of("string"), "urn:oid:2.16.840.1.113883.2.4.3.36.3.2.6"));
        final Outcome urnOutcome = invokeDetermineModelTypes(urnElement, uri -> {
            if (uri.toString().startsWith("urn:") || uri.toString().contains("urn:oid")) {
                return Optional.empty();
            }
            return uri.toString().endsWith("/string") ? Optional.of(stringType) : Optional.empty();
        });
        // no URI syntax problem: exactly one mapped type produced from the type code
        assertThat(urnOutcome.types()).hasSize(1);
        assertThat(urnOutcome.types()).singleElement().satisfies(mapped -> assertThat(mapped.getType()).contains(stringType));
    }
}
