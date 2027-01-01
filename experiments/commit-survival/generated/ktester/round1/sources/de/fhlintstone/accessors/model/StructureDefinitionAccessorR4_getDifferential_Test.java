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
 * See the License StructureDefinitionAccessorR4_getDifferential_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getDifferential_Test {

    /**
     * The mocked accessor cache (accessor factory) used by the target class.
     */
    private static IAccessorCache cache;

    /**
     * The mocked FHIR resource wrapped by the target class.
     */
    private StructureDefinition wrapped;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is shared by all tests of this class, but every test
        // gets a freshly configured (mocked) instance, therefore nothing has to be
        // prepared here.
        cache = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked FHIR resource and a mocked accessor cache
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        // when: instantiating the accessor under test
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        accessor = null;
        cache = null;
    }

    /**
     * Builds a realistic {@link StructureDefinition} fixture. If {@code elementIds} is not empty, a populated
     * differential component (i.e. {@code hasDifferential() == true}) is attached to the resource, otherwise no
     * differential is assigned at all ({@code hasDifferential() == false}).
     *
     * @param url        the canonical url of the profile
     * @param name       the name of the profile
     * @param elementIds the ids of the differential elements, in the desired order
     * @return a freshly created structure definition
     */
    private static StructureDefinition createStructureDefinition(final String url, final String name, final List<String> elementIds) {
        final StructureDefinition sd = new StructureDefinition();
        sd.setUrl(url);
        sd.setName(name);
        if (elementIds != null && !elementIds.isEmpty()) {
            final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
            final List<ElementDefinition> elements = new ArrayList<>();
            for (final String id : elementIds) {
                final ElementDefinition elementDefinition = new ElementDefinition();
                elementDefinition.setId(id);
                elements.add(elementDefinition);
            }
            differential.setElement(elements);
            sd.setDifferential(differential);
        }
        return sd;
    }

    /**
     * Extracts the (ordered) element ids of a differential component - used to prove that the delegated payload is
     * neither filtered, flattened nor truncated.
     */
    private static List<String> elementIdsOf(final StructureDefinitionDifferentialComponent differential) {
        return differential.getElement().stream().map(ElementDefinition::getId).collect(Collectors.toList());
    }

    /**
     * Fixture variants for the parameterized content-fidelity test.
     */
    static Stream<Arguments> differentialShapes() {
        return Stream.of(Arguments.of("single element", Arrays.asList("Patient.name")), Arguments.of("sliced children", Arrays.asList("Patient.name", "Patient.name:slice1", "Patient.telecom")), Arguments.of("several unrelated elements", Arrays.asList("Patient.id", "Patient.active", "Patient.birthDate")));
    }

    @Test
    void test_GetDifferential_WithoutValue() {
        // given
        when(wrapped.hasDifferential()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    void test_GetDifferential_WithValue() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final var wrappedDifferential = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(wrappedDifferential);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(wrappedDifferential);
        verify(cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    void test_GetDifferential_MinimalResourceWithoutDifferentialNode_ReturnsEmpty() {
        // given: a resource that carries no 'differential' section at all - the counterpart of deserializing
        //        '{"resourceType":"StructureDefinition","url":"http://example.org/SD"}'
        final StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/SD");
        sd.setId("sd-minimal");
        final StructureDefinitionAccessorR4 localAccessor = new StructureDefinitionAccessorR4(cache, sd);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = localAccessor.getDifferential();
        // then: an empty Optional is produced (never null) and the cache is not touched
        assertThat(result).isEmpty();
        assertThrows(NoSuchElementException.class, result::get);
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    void test_GetDifferential_DifferentialRemovedBetweenCalls_BranchIsReEvaluated() {
        // given: the wrapped resource reports 'differential present' on the first and 'absent' on the second
        //        consultation - this simulates a state change (e.g. clearDifferential()/copyOf()) between the calls
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true, false);
        when(wrapped.getDifferential()).thenReturn(differential);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(wrapper);
        // when: the focal method is invoked twice, the resource state changes in between
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = accessor.getDifferential();
        // then: the decision is re-evaluated on every invocation (not cached at construction time)
        assertThat(first).isPresent();
        assertThat(first).contains(wrapper);
        assertThat(second).isEmpty();
        verify(wrapped, times(2)).hasDifferential();
        verify(cache, times(1)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    void test_GetDifferential_EmptyDifferentialComponent_IsStillPresent() {
        // given: a differential component that is present but carries no elements at all - HAPI only checks for a
        //        non-null differential, therefore the 'true' branch has to be taken (boundary case). This mirrors a
        //        serialized resource with an explicit but empty '"differential":{}' node.
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(wrapper);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then: a present Optional - the emptiness of the content is irrelevant for the branch decision
        assertThat(result).isPresent();
        assertThat(result).contains(wrapper);
        verify(cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("differentialShapes")
    void test_GetDifferential_PopulatedDifferential_DelegatesContentUnchanged(final String scenario, final List<String> elementIds) {
        // given: a real structure definition with a populated differential (nested/sliced children included)
        final StructureDefinition sd = createStructureDefinition("http://hl7.org/fhir/StructureDefinition/Patient", "Patient", elementIds);
        final StructureDefinitionAccessorR4 localAccessor = new StructureDefinitionAccessorR4(cache, sd);
        final StructureDefinitionDifferentialComponent expectedDifferential = sd.getDifferential();
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(wrapper);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = localAccessor.getDifferential();
        // then: present Optional wrapping the cached accessor ...
        assertThat(result).isPresent();
        assertThat(result).contains(wrapper);
        // ... and the exact differential instance of the resource reached the cache, unfiltered/untruncated
        final ArgumentCaptor<StructureDefinitionDifferentialComponent> captor = ArgumentCaptor.forClass(StructureDefinitionDifferentialComponent.class);
        verify(cache).getAccessor(captor.capture(), eq(IStructureDefinitionDifferentialComponentAccessor.class));
        assertThat(captor.getValue()).isSameAs(expectedDifferential);
        assertThat(elementIdsOf(captor.getValue())).isEqualTo(elementIds);
    }

    @Test
    void test_GetDifferential_RichlyAnnotatedElement_KeepsMetadataUntouched() {
        // given: a single differential element carrying additional metadata (min/max/mustSupport/modifierExtension)
        final StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/SD/Rich");
        sd.setName("RichProfile");
        final ElementDefinition element = new ElementDefinition();
        element.setId("Patient.name");
        element.setMin(0);
        element.setMax("*");
        element.setMustSupport(true);
        element.setShort("A patient's name");
        element.addModifierExtension().setUrl("http://example.org/StructureDefinition/modifier");
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        differential.setElement(new ArrayList<>(Arrays.asList(element)));
        sd.setDifferential(differential);
        final StructureDefinitionAccessorR4 localAccessor = new StructureDefinitionAccessorR4(cache, sd);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(wrapper);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = localAccessor.getDifferential();
        // then: the branch decision and the delegated payload are untouched by the accessor call
        assertThat(result).isPresent();
        final ArgumentCaptor<StructureDefinitionDifferentialComponent> captor = ArgumentCaptor.forClass(StructureDefinitionDifferentialComponent.class);
        verify(cache).getAccessor(captor.capture(), eq(IStructureDefinitionDifferentialComponentAccessor.class));
        assertThat(captor.getValue().getElement()).hasSize(1);
        final ElementDefinition delegated = captor.getValue().getElement().get(0);
        assertThat(delegated.getId()).isEqualTo("Patient.name");
        assertThat(delegated.getMin()).isEqualTo(0);
        assertThat(delegated.getMax()).isEqualTo("*");
        assertThat(delegated.getMustSupport()).isTrue();
        assertThat(delegated.getModifierExtension()).hasSize(1);
    }

    @Test
    void test_GetDifferential_ResourceDeserializedFromSerializedForm_TakesSameBranch() {
        // given: a fixture emulating a resource loaded from a serialized form (JSON/XML) that contains a
        //        '<differential>'/'"differential"' section with two element definitions
        final StructureDefinition sd = createStructureDefinition("http://example.org/SD/Parsed", "ParsedProfile", Arrays.asList("Patient.gender", "Patient.birthDate"));
        final StructureDefinitionAccessorR4 localAccessor = new StructureDefinitionAccessorR4(cache, sd);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(wrapper);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = localAccessor.getDifferential();
        // then: format independence - the 'true' branch is taken identically and the cache receives the
        //       differential instance produced by the deserialization step
        assertThat(result).isPresent();
        assertThat(elementIdsOf(sd.getDifferential())).containsExactly("Patient.gender", "Patient.birthDate");
        verify(cache).getAccessor(any(), eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    void test_GetDifferential_CacheDelegationContract_VerifiedExactlyOnce() {
        // given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(wrapper);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then: the cache is queried exactly once with the resource's differential instance and the requested
        //       accessor type - and nothing else happens on the cache
        assertThat(result).isPresent();
        verify(cache, times(1)).getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetDifferential_RepeatedInvocations_AreConsistent() {
        // given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final IStructureDefinitionDifferentialComponentAccessor wrapper = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(wrapper);
        // when: two consecutive invocations
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = accessor.getDifferential();
        // then: both results are logically equal (the cache hands out the same wrapper) and no duplicate/inconsistent
        //       entry is created besides the two delegations
        assertThat(first).isPresent();
        assertThat(second).isPresent();
        assertThat(second).contains(first.get());
        verify(cache, times(2)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    void test_GetDifferential_NullWrappedResource_ThrowsNullPointerException() {
        // given: an accessor built without a wrapped FHIR resource - the focal method dereferences the private
        //        final field without any null guard, therefore a NullPointerException has to surface (either already
        //        at construction time or at the very first statement of getDifferential())
        // when/then
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(cache, (StructureDefinition) null);
            broken.getDifferential();
        });
        // no Optional is ever returned and the cache is never touched
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    void test_GetDifferential_NullifiedInternalResourceField_ThrowsNullPointerException() throws Exception {
        // given: a properly constructed accessor whose private final 'structureDefinition' field is forcibly set to
        //        null via reflection - proving that the NPE originates from the field dereference inside
        //        getDifferential() itself (there is no lazy null-check before hasDifferential())
        final Field field = StructureDefinitionAccessorR4.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(accessor, null);
        // when/then
        assertThrows(NullPointerException.class, () -> accessor.getDifferential());
        verify(cache, never()).getAccessor(any(), any());
    }
}
