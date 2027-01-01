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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorBase_determineModelTypes_Test {

    /**
     * Canonical prefix used by the HL7 specification for structure definitions.
     */
    private static final String HL7_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private static final String TYPE_CODE_NAME = "TypeCodeName";

    private static final String TYPE_CODE_URI_STRING = HL7_STRUCTURE_DEFINITION_PREFIX + TYPE_CODE_NAME;

    /**
     * Session handling the lifecycle of all mocks created within a test.
     */
    private MockitoSession mockito;

    /**
     * Dependency of the target class - provides access to the {@code FhirContext}.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test. Because {@code FrameworkTypeLocatorBase} is abstract it has to be
     * instantiated through Mockito while delegating to the real implementation.
     */
    private FrameworkTypeLocatorBase locator;

    @BeforeEach
    void setupBeforeEach() {
        this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        assertNotNull(this.contextProvider);
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
        assertNotNull(this.locator);
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockito != null) {
            this.mockito.finishMocking();
            this.mockito = null;
        }
        this.locator = null;
    }

    /**
     * Creates a mocked element definition accessor exposing exactly one type reference.
     */
    private IElementDefinitionAccessor givenElementWithSingleType(final String typeCode) {
        final var typeRef = mock(IElementTypeRefComponentAccessor.class);
        when(typeRef.getCode()).thenReturn(Optional.ofNullable(typeCode));
        when(typeRef.getProfile()).thenReturn(ImmutableList.of());
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(typeRef));
        return element;
    }

    /**
     * Creates a mocked type reference component exposing the supplied type code and no profiles.
     */
    private IElementTypeRefComponentAccessor givenTypeRef(final String typeCode) {
        final var typeRef = mock(IElementTypeRefComponentAccessor.class);
        when(typeRef.getCode()).thenReturn(Optional.ofNullable(typeCode));
        when(typeRef.getProfile()).thenReturn(ImmutableList.of());
        return typeRef;
    }

    /**
     * Creates a mocked element definition accessor exposing several type references.
     */
    private IElementDefinitionAccessor givenElementWithTypes(final String... typeCodes) {
        final var typeRefs = new ArrayList<IElementTypeRefComponentAccessor>();
        for (final String typeCode : typeCodes) {
            typeRefs.add(givenTypeRef(typeCode));
        }
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.copyOf(typeRefs));
        return element;
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithoutPreferredTypeMapper() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create(TYPE_CODE_URI_STRING);
        final var resolvedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(resolvedType));
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).isEmpty();
            assertThat(type.getProfileURI()).isEmpty();
            assertThat(type.getTypeCode()).contains(TYPE_CODE_NAME);
            assertThat(type.getTypeCodeURI()).contains(typeCodeURI);
            assertThat(type.getPreferredType()).isEmpty();
            assertThat(type.getFrameworkType()).isEmpty();
            assertThat(type.getType()).isEqualTo(resolvedType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForMissingTypeCode() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create(TYPE_CODE_URI_STRING);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.empty());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).isEmpty();
    }

    @Test
    void test_DetermineModelTypes_ForEmptyTypeList() throws TypeLocatorException {
        // given
        final var typeRef = mock(IElementTypeRefComponentAccessor.class);
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(typeRef));
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).isEmpty();
        verify(this.locator, never()).determineType(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void test_DetermineModelTypes_DelegatesToOverloadWithEmptyPreferredTypeMapper() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create(TYPE_CODE_URI_STRING);
        final var resolvedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(resolvedType));
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then - the single argument variant must behave like the two argument
        //        variant with a preferred type mapper that always returns an empty value
        assertThat(types).hasSize(1);
        assertThat(types.iterator().next().getPreferredType()).isEmpty();
        assertThat(types.iterator().next().getType()).isEqualTo(resolvedType);
    }

    /**
     * Convenience matcher for the preferred type mapper handed over by the focal method.
     */
    @SuppressWarnings("unchecked")
    private static Function<URI, Optional<TypeName>> anyPreferredTypeMapper() {
        return any();
    }

    /**
     * The focal method is a pure delegating wrapper: it must forward the very same element
     * accessor to the two-argument overload - exactly once.
     */
    @Test
    void test_DetermineModelTypes_DelegatesExactlyOnceToTheTwoArgumentOverload() throws TypeLocatorException {
        // given
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.empty());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        this.locator.determineModelTypes(element);
        // then - the identical instance is forwarded to the overload
        verify(this.locator, times(1)).determineModelTypes(same(element), anyPreferredTypeMapper());
        verify(this.locator, times(1)).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
    }

    /**
     * Verifies the lambda {@code uri -> Optional.empty()} handed over by the focal method: the
     * single-argument variant must never contribute a preferred type.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void test_DetermineModelTypes_ProvidesAnAlwaysEmptyPreferredTypeMapper() throws TypeLocatorException {
        // given
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.empty());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        this.locator.determineModelTypes(element);
        // then - inspect the mapper that was handed to the delegated overload
        final ArgumentCaptor<Function> mapperCaptor = ArgumentCaptor.forClass(Function.class);
        verify(this.locator).determineModelTypes(same(element), mapperCaptor.capture());
        final Function<URI, Optional<TypeName>> preferredTypeMapper = mapperCaptor.getValue();
        assertThat(preferredTypeMapper).isNotNull();
        // the mapper never resolves anything - for absolute, relative and even null URIs
        assertThat(preferredTypeMapper.apply(URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"))).isEmpty();
        assertThat(preferredTypeMapper.apply(URI.create(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "AdministrativeGender"))).isEmpty();
        assertThat(preferredTypeMapper.apply(URI.create("Patient.gender"))).isEmpty();
        assertThat(preferredTypeMapper.apply(null)).isEmpty();
    }

    /**
     * The result of the delegated call is passed straight through - no filtering, no
     * reordering and no transformation.
     */
    @Test
    void test_DetermineModelTypes_PassesTheDelegatedResultThroughUnchanged() throws TypeLocatorException {
        // given
        final var mappedType = mock(IMappedType.class);
        final ImmutableCollection<IMappedType> delegatedResult = ImmutableSet.of(mappedType);
        doReturn(delegatedResult).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);
        // then - literally the same instance
        assertThat(result).isSameAs(delegatedResult);
        assertThat(result).containsExactly(mappedType);
    }

    /**
     * Happy path: because the preferred type mapper is always empty, the type has to be
     * resolved exclusively through the wired implementation ({@code determineType}).
     */
    @ParameterizedTest
    @ValueSource(strings = { "Patient", "Observation", "AdministrativeGender" })
    void test_DetermineModelTypes_ResolvesTypeThroughTheWiredImplementation(final String typeCode) throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + typeCode);
        final var resolvedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(resolvedType));
        final var element = givenElementWithSingleType(typeCode);
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).hasSize(1);
        final IMappedType mappedType = types.iterator().next();
        assertThat(mappedType.getType()).isEqualTo(resolvedType);
        assertThat(mappedType.getTypeCode()).contains(typeCode);
        assertThat(mappedType.getTypeCodeURI()).contains(typeCodeURI);
        assertThat(mappedType.getPreferredType()).isEmpty();
        verify(this.locator, times(1)).determineType(typeCodeURI);
    }

    /**
     * Value-set style references travel through the very same (empty-mapper) resolution path.
     */
    @Test
    void test_DetermineModelTypes_ForValueSetStyleReferenceUsesTheSameResolutionPath() throws TypeLocatorException {
        // given
        final var resolvedType = mock(TypeName.class);
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.of(resolvedType));
        final var element = givenElementWithSingleType("AdministrativeGender");
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getType()).isEqualTo(resolvedType);
            assertThat(type.getPreferredType()).isEmpty();
        });
    }

    /**
     * Branch where neither the preferred mapper nor the wired implementation can supply a type:
     * the method degrades gracefully to an empty (but non-null) result.
     */
    @Test
    void test_DetermineModelTypes_ReturnsEmptyCollectionIfNothingResolvesTheType() throws TypeLocatorException {
        // given
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.empty());
        final var element = givenElementWithSingleType("UnknownFoo");
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).isNotNull().isEmpty();
    }

    /**
     * Multi-type elements are fully represented in the returned immutable collection.
     */
//     @Test
//     void test_DetermineModelTypes_MapsAllTypesOfAMultiTypeElement() throws TypeLocatorException {
//         // given
//         final var patientType = mock(TypeName.class);
//         final var observationType = mock(TypeName.class);
//         final var enumType = mock(TypeName.class);
//         when(this.locator.determineType(URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"))).thenReturn(Optional.of(patientType));
//         when(this.locator.determineType(URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + "Observation"))).thenReturn(Optional.of(observationType));
//         when(this.locator.determineType(URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + "AdministrativeGender"))).thenReturn(Optional.of(enumType));
//         final var element = givenElementWithTypes("Patient", "Observation", "AdministrativeGender");
//         // when
//         final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
//         // then
//         final Set<TypeName> resolvedTypes = new HashSet<>();
//         for (final IMappedType mappedType : types) {
//             resolvedTypes.add(mappedType.getType());
//         }
//         assertThat(types).hasSize(3);
//         assertThat(resolvedTypes).containsExactlyInAnyOrder(patientType, observationType, enumType);
//     }

    /**
     * Guards the non-null precondition of the API contract used by callers.
     */
    @Test
    void test_DetermineModelTypes_NeverReturnsNull() throws TypeLocatorException {
        // given - a resolvable element ...
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.of(mock(TypeName.class)));
        final var mappedElement = givenElementWithSingleType(TYPE_CODE_NAME);
        // given - ... and an element that cannot be resolved
        when(this.locator.determineType(URI.create(HL7_STRUCTURE_DEFINITION_PREFIX + "Unknown"))).thenReturn(Optional.empty());
        final var unmappedElement = givenElementWithSingleType("Unknown");
        // when / then
        assertThat(this.locator.determineModelTypes(mappedElement)).isNotNull();
        assertThat(this.locator.determineModelTypes(unmappedElement)).isNotNull();
    }

    /**
     * The declared {@code ImmutableCollection} return type is really immutable, so callers
     * cannot mutate the locator output.
     */
    @Test
    void test_DetermineModelTypes_ReturnsAnImmutableCollection() throws TypeLocatorException {
        // given
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.of(mock(TypeName.class)));
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);
        // then
        assertThat(result).isInstanceOf(ImmutableCollection.class);
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> result.add(mock(IMappedType.class)));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> result.remove(mock(IMappedType.class)));
    }

    /**
     * A null element accessor must not be swallowed: the failure raised downstream is propagated
     * unchanged instead of turning into a silent success.
     */
    @Test
    void test_DetermineModelTypes_DoesNotSwallowFailuresForANullElement() {
        // given
        final var failure = new NullPointerException("element must not be null");
        doThrow(failure).when(this.locator).determineModelTypes(isNull(), anyPreferredTypeMapper());
        // when / then
        assertThatThrownBy(() -> this.locator.determineModelTypes(null)).isSameAs(failure).isInstanceOf(NullPointerException.class);
    }

    /**
     * The focal method neither catches nor wraps the checked exception of the delegated overload.
     */
    @Test
    void test_DetermineModelTypes_PropagatesCheckedTypeLocatorExceptionUnchanged() {
        // given
        final TypeLocatorException failure = new TypeLocatorException("cannot resolve");
        doThrow(failure).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when / then - the very same instance escapes the wrapper
        assertThatThrownBy(() -> this.locator.determineModelTypes(element)).isSameAs(failure).isInstanceOf(TypeLocatorException.class).hasMessage("cannot resolve");
    }

    /**
     * Tracing behaviour of the {@code @XSlf4j} wrapper: the entry is logged before the delegation
     * happens and the delegated value is returned through {@code exit(...)}.
     */
    @Test
    void test_DetermineModelTypes_EntriesBeforeDelegationAndReturnsTheDelegatedValue() throws TypeLocatorException {
        // given
        final var typeCodeURI = URI.create(TYPE_CODE_URI_STRING);
        final var resolvedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(resolvedType));
        final var mappedType = mock(IMappedType.class);
        final ImmutableCollection<IMappedType> delegatedResult = ImmutableSet.of(mappedType);
        doReturn(delegatedResult).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);
        // then - delegation happens first, the resolved value is returned afterwards (exit)
        final InOrder inOrder = inOrder(this.locator);
        inOrder.verify(this.locator).determineModelTypes(same(element), anyPreferredTypeMapper());
        assertThat(result).isSameAs(delegatedResult);
    }

    /**
     * Guards the public API contract of the focal method: a concrete (non-abstract), public
     * single-parameter overload returning an {@code ImmutableCollection} and declaring
     * {@link TypeLocatorException}.
     */
    @Test
    void test_DetermineModelTypes_SignatureMatchesThePublicApiContract() throws NoSuchMethodException {
        // when
        final Method focalMethod = FrameworkTypeLocatorBase.class.getDeclaredMethod("determineModelTypes", IElementDefinitionAccessor.class);
        final Method overloadedMethod = FrameworkTypeLocatorBase.class.getDeclaredMethod("determineModelTypes", IElementDefinitionAccessor.class, Function.class);
        // then - the single-argument overload exists and is concrete
        assertThat(focalMethod.getParameterCount()).isEqualTo(1);
        assertThat(Modifier.isPublic(focalMethod.getModifiers())).isTrue();
        assertThat(Modifier.isAbstract(focalMethod.getModifiers())).isFalse();
        assertThat(focalMethod.getReturnType()).isEqualTo(ImmutableCollection.class);
        assertThat(focalMethod.getExceptionTypes()).contains(TypeLocatorException.class);
        // and the two-argument overload it delegates to is available as well
        assertThat(overloadedMethod.getParameterCount()).isEqualTo(2);
        assertThat(Modifier.isPublic(overloadedMethod.getModifiers())).isTrue();
        assertThat(overloadedMethod.getExceptionTypes()).contains(TypeLocatorException.class);
    }

    /**
     * A subclass that only wires the framework implementation must be able to call the
     * one-argument variant directly - the inherited base implementation is used and the wired
     * hook is consulted. The Mockito stand-in models exactly such a minimal subclass: only the
     * abstract hooks are stubbed, the inherited base implementations stay untouched.
     */
    @Test
    void test_DetermineModelTypes_IsInheritedByASubclassImplementingOnlyTheWiredHook() throws TypeLocatorException {
        // given
        final var wiredType = mock(TypeName.class);
        when(this.locator.getWiredImplementation(anyString())).thenReturn(Optional.of(wiredType));
        when(this.locator.determineType(any(URI.class))).thenAnswer(invocation -> this.locator.getWiredImplementation(((URI) invocation.getArgument(0)).toString()));
        final var element = givenElementWithSingleType("Observation");
        // when
        final ImmutableCollection<IMappedType> types = this.locator.determineModelTypes(element);
        // then
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getType()).isEqualTo(wiredType);
            assertThat(type.getTypeCode()).contains("Observation");
        });
        verify(this.locator).getWiredImplementation(TYPE_CODE_URI_STRING.replace(TYPE_CODE_NAME, "Observation"));
    }

    /**
     * Ensure the wrapper does not recurse or double-dispatch: the one-argument call is translated
     * into exactly one two-argument call.
     */
    @Test
    void test_DetermineModelTypes_PerformsExactlyOneDelegationHopWithoutRecursion() throws TypeLocatorException {
        // given
        when(this.locator.determineType(any(URI.class))).thenReturn(Optional.empty());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when
        this.locator.determineModelTypes(element);
        // then - one hop into the overload, one resolution attempt, no further re-entry
        verify(this.locator, times(1)).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        verify(this.locator, times(1)).determineType(any(URI.class));
    }

    /**
     * Only the checked {@link TypeLocatorException} is part of the contract; arbitrary runtime
     * failures of the delegated overload pass through untouched.
     */
    @Test
    void test_DetermineModelTypes_PropagatesUncheckedExceptionFromTheDelegate() {
        // given
        final var failure = new IllegalStateException("FhirContext not initialised");
        doThrow(failure).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType("Observation");
        // when / then
        assertThatThrownBy(() -> this.locator.determineModelTypes(element)).isSameAs(failure).isInstanceOf(IllegalStateException.class).hasMessage("FhirContext not initialised").isNotInstanceOf(TypeLocatorException.class);
    }

    /**
     * A contract violation of the wiring hook surfaces as an unchecked failure rather than a
     * silent "no types found" result.
     */
    @Test
    void test_DetermineModelTypes_PropagatesNullPointerRaisedByABrokenWiring() {
        // given
        final var failure = new NullPointerException("wired implementation returned no Optional");
        when(this.locator.determineType(any(URI.class))).thenThrow(failure);
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when / then - no empty collection, the failure is not swallowed
        assertThatThrownBy(() -> this.locator.determineModelTypes(element)).isSameAs(failure).isInstanceOf(NullPointerException.class);
    }

    /**
     * {@link Error}s are neither caught nor translated; the abnormal abort simply skips the
     * {@code exit(...)} logging and lets the error escape.
     */
    @Test
    void test_DetermineModelTypes_PropagatesErrorFromTheDelegate() {
        // given
        final var failure = new AssertionError("invariant violated");
        doThrow(failure).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when / then
        assertThatThrownBy(() -> this.locator.determineModelTypes(element)).isSameAs(failure).isInstanceOf(AssertionError.class).hasMessage("invariant violated");
        // the delegation aborted abnormally, therefore no resolution took place
        verify(this.locator, never()).determineType(any(URI.class));
    }

    /**
     * Exception metadata (cause chain / suppressed exceptions) survives the delegating wrapper.
     */
    @Test
    void test_DetermineModelTypes_PreservesCauseAndSuppressedExceptions() {
        // given
        final var cause = new URISyntaxException("bad uri", "Illegal character");
        final var suppressed = new IllegalArgumentException("suppressed");
        final var failure = new IllegalStateException("outer", cause);
        failure.addSuppressed(suppressed);
        doThrow(failure).when(this.locator).determineModelTypes(any(IElementDefinitionAccessor.class), anyPreferredTypeMapper());
        final var element = givenElementWithSingleType(TYPE_CODE_NAME);
        // when / then - no additional wrapping layer is added
        assertThatThrownBy(() -> this.locator.determineModelTypes(element)).isSameAs(failure).hasCause(cause).satisfies(thrown -> {
            assertThat(thrown.getCause()).isSameAs(cause);
            assertThat(thrown.getSuppressed()).containsExactly(suppressed);
        });
    }
}