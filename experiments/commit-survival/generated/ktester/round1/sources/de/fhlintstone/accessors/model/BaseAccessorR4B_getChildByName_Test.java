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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import java.util.List;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.HumanName;
import org.hl7.fhir.r4b.model.IdType;
import org.hl7.fhir.r4b.model.Patient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.r4b.model.StringType;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR4B_getChildByName_Test {

    /**
     * Name of the child element that is looked up.
     */
    private static final String CHILD_NAME = "foobar";

    /**
     * Name that is not resolvable by the underlying {@link Base}.
     */
    private static final String UNKNOWN_CHILD_NAME = "boofar";

    // ---- given: dependencies / collaborators -------------------------------------------
    private static IAccessorCache cache;

    private static Base base;

    private static Property property;

    private static IPropertyAccessor propertyAccessor;

    // ---- given: object under test ------------------------------------------------------
    private static BaseAccessorR4B accessor;

    /**
     * Value used for the {@code id} element of the real {@link Patient} fixtures.
     */
    private static final String PATIENT_ID = "Patient/123";

    /**
     * Family name of the first {@link HumanName} fixture.
     */
    private static final String FAMILY_SMITH = "Smith";

    /**
     * Family name of the second (repeating) {@link HumanName} fixture.
     */
    private static final String FAMILY_DOE = "Doe";

    /**
     * Given name of the {@link HumanName} fixture.
     */
    private static final String GIVEN_JOHN = "John";

    /**
     * An absurdly long, yet perfectly valid, child name (size boundary).
     */
    private static final String OVERSIZED_NAME = "a".repeat(10_000);

    @BeforeEach
    void setupBeforeEach() {
        // given: the FHIR element whose children are accessed
        base = mock(Base.class);
        // given: the child that is expected to be found
        property = mock(Property.class);
        // given: the accessor that the cache delivers for the child above
        propertyAccessor = mock(IPropertyAccessor.class);
        // given: the accessor cache (accessor factory)
        cache = mock(IAccessorCache.class);
        // given: the behaviour of the mocked collaborators
        when(base.getChildByName(CHILD_NAME)).thenReturn(property);
        when(cache.getAccessor(eq(property), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor);
        // given: the object under test
        accessor = new BaseAccessorR4B(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the references of the current test case
        accessor = null;
        cache = null;
        base = null;
        property = null;
        propertyAccessor = null;
    }

    /**
     * Creates an accessor around the given base, backed by the shared (deliberately unstubbed for
     * these scenarios) accessor cache mock.
     *
     * @param target the FHIR element whose children shall be accessed
     * @return a new {@link BaseAccessorR4B} wrapping {@code target}
     */
    private static BaseAccessorR4B accessorAround(final Base target) {
        return new BaseAccessorR4B(cache, target);
    }

    /**
     * Builds a {@link Patient} whose only populated child is its {@code id} element.
     */
    private static Patient patientWithId() {
        final Patient patient = new Patient();
        patient.setIdElement(new IdType(PATIENT_ID));
        return patient;
    }

    /**
     * Builds a {@link Patient} carrying a single {@link HumanName} child.
     */
    private static Patient patientWithName(final String family) {
        final Patient patient = new Patient();
        patient.addName(humanName(family, null));
        return patient;
    }

    /**
     * Builds a {@link Patient} with an {@code id} element and a single {@link HumanName} child.
     */
    private static Patient patientWithIdAndName() {
        final Patient patient = patientWithName(FAMILY_SMITH);
        patient.setIdElement(new IdType(PATIENT_ID));
        return patient;
    }

    /**
     * Builds a {@link HumanName} with the given family name and (optionally) a given name.
     */
    private static HumanName humanName(final String family, final String given) {
        final HumanName name = new HumanName();
        name.setFamily(family);
        if (given != null) {
            name.setGiven(List.of(new StringType(given)));
        }
        return name;
    }

    @Test
    @DisplayName("getChildByName returns the cached accessor of an existing child")
    void test_getChildByName_existingChild() {
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(CHILD_NAME);
        // then
        assertThat(result).isPresent().contains(propertyAccessor);
        verify(base).getChildByName(CHILD_NAME);
        verify(cache).getAccessor(property, IPropertyAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName returns an empty optional for an unknown child")
    void test_getChildByName_unknownChild() {
        // given: the underlying element does not know the requested child (mock returns null)
        when(base.getChildByName(UNKNOWN_CHILD_NAME)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(UNKNOWN_CHILD_NAME);
        // then
        assertThat(result).isEmpty();
        verify(base).getChildByName(UNKNOWN_CHILD_NAME);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName - every unresolved child name yields an empty Optional")
    void test_getChildByName_unresolvedChildren_yieldEmptyOptional() {
        // given: a completely empty resource - no child element is set at all
        final Patient emptyPatient = new Patient();
        // given: a resource that only carries an id element (no "name" child)
        final Patient idOnlyPatient = patientWithId();
        // given: a resource with an unrelated sibling child ("active" = true)
        final Patient activePatient = new Patient();
        activePatient.setActive(true);
        // given: a resource with a name child - used for the empty-name boundary below
        final Patient namedPatient = patientWithName(FAMILY_SMITH);
        // when / then: all of these lookups hit the "child == null" branch of the focal method
        // boundary: an empty child name can never match a FHIR element
        assertAll(// boundary: an empty child name can never match a FHIR element
        () -> assertThat(accessorAround(emptyPatient).getChildByName("gender")).isEmpty(), // boundary: an empty child name can never match a FHIR element
        () -> assertThat(accessorAround(idOnlyPatient).getChildByName("name")).isEmpty(), // boundary: an empty child name can never match a FHIR element
        () -> assertThat(accessorAround(activePatient).getChildByName("deceasedBoolean")).isEmpty(), // the ternary operator short-circuits: the accessor cache must not be touched
        () -> assertThat(accessorAround(namedPatient).getChildByName("")).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getChildByName - a null child name never produces a present Optional")
    void test_getChildByName_nullName_neverYieldsPresentOptional() {
        // given: a resource with a name child, looked up through a null name
        final BaseAccessorR4B localAccessor = accessorAround(patientWithName(FAMILY_SMITH));
        // when
        final Optional<IPropertyAccessor> result;
        try {
            result = localAccessor.getChildByName(null);
        } catch (final RuntimeException delegateFailure) {
            // Some HAPI releases reject a null name outright - the delegate's exception is
            // propagated unchanged and the cache is never consulted.
            assertThat(delegateFailure).isNotNull();
            verifyNoInteractions(cache);
            return;
        }
        // then: a null name must never resolve to a child (and never to a null accessor)
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildByName - a resolved child is wrapped by the accessor delivered from the cache")
    void test_getChildByName_resolvedChildren_returnCachedAccessors() {
        // given: a resource with an id element and a single name child
        final Patient patient = patientWithIdAndName();
        final Base idChild = patient.getIdElement();
        final Base nameChild = patient.getNameFirstRep();
        // given: a cache that maps the resolved children onto dedicated accessors
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IPropertyAccessor idAccessor = mock(IPropertyAccessor.class);
        final IPropertyAccessor nameAccessor = mock(IPropertyAccessor.class);
        when(localCache.getAccessor(same(idChild), eq(IPropertyAccessor.class))).thenReturn(idAccessor);
        when(localCache.getAccessor(same(nameChild), eq(IPropertyAccessor.class))).thenReturn(nameAccessor);
        // when
        final BaseAccessorR4B localAccessor = new BaseAccessorR4B(localCache, patient);
        final Optional<IPropertyAccessor> idResult = localAccessor.getChildByName("id");
        final Optional<IPropertyAccessor> nameResult = localAccessor.getChildByName("name");
        // then
        // the value inside the Optional is a typed accessor, never a raw HAPI element
        assertAll(// the value inside the Optional is a typed accessor, never a raw HAPI element
        () -> assertThat(idResult).isPresent().contains(idAccessor), // the value inside the Optional is a typed accessor, never a raw HAPI element
        () -> assertThat(nameResult).isPresent().contains(nameAccessor), // exactly the child instance resolved by the delegate (not a copy) is cached
        () -> assertThat(idResult).get().isInstanceOf(IPropertyAccessor.class), () -> verify(localCache).getAccessor(same(idChild), eq(IPropertyAccessor.class)), () -> verify(localCache).getAccessor(same(nameChild), eq(IPropertyAccessor.class)), () -> verifyNoMoreInteractions(localCache));
    }

    @Test
    @DisplayName("getChildByName - repeating elements, nested (backbone) bases and primitive children")
    void test_getChildByName_repeatsNestedBasesAndPrimitives() {
        // ---- repeating element ----------------------------------------------------------
        // given: a resource with two name children ("Smith" and "Doe")
        final Patient patient = patientWithName(FAMILY_SMITH);
        patient.addName(humanName(FAMILY_DOE, null));
        final Base firstRepeat = patient.getNameFirstRep();
        final IAccessorCache repeatCache = mock(IAccessorCache.class);
        final IPropertyAccessor repeatAccessor = mock(IPropertyAccessor.class);
        when(repeatCache.getAccessor(same(firstRepeat), eq(IPropertyAccessor.class))).thenReturn(repeatAccessor);
        // when: the repeating child is looked up
        final Optional<IPropertyAccessor> repeatResult = new BaseAccessorR4B(repeatCache, patient).getChildByName("name");
        // then: the accessor of the element the delegate resolves is returned (no aggregation)
        assertThat(repeatResult).isPresent().contains(repeatAccessor);
        verify(repeatCache).getAccessor(same(firstRepeat), eq(IPropertyAccessor.class));
        verifyNoMoreInteractions(repeatCache);
        // ---- nested / backbone base -----------------------------------------------------
        // given: an accessor around the "name" backbone element itself (non-Resource base)
        final HumanName name = patient.getNameFirstRep();
        final IAccessorCache nestedCache = mock(IAccessorCache.class);
        final IPropertyAccessor familyAccessor = mock(IPropertyAccessor.class);
        when(nestedCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(familyAccessor);
        // when: the nested child "family" is resolved on the backbone element
        final Optional<IPropertyAccessor> familyResult = new BaseAccessorR4B(nestedCache, name).getChildByName("family");
        // then: the focal method also works for complex/nested bases
        assertThat(familyResult).isPresent().contains(familyAccessor);
        // ---- primitive child ------------------------------------------------------------
        // given: a resource whose only child is the primitive "active" element
        final Patient primitivePatient = new Patient();
        primitivePatient.setActive(true);
        final IAccessorCache primitiveCache = mock(IAccessorCache.class);
        final IPropertyAccessor activeAccessor = mock(IPropertyAccessor.class);
        when(primitiveCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(activeAccessor);
        // when
        final Optional<IPropertyAccessor> activeResult = new BaseAccessorR4B(primitiveCache, primitivePatient).getChildByName("active");
        // then: the Optional carries an IPropertyAccessor - the typed cache lookup succeeded
        assertThat(activeResult).isPresent().contains(activeAccessor);
        assertThat(activeResult).get().isInstanceOf(IPropertyAccessor.class);
        // ---- primitive child "birthDate" (mirrors the delegate, whatever it resolves) ----
        // given: a resource carrying a (possibly empty) primitive date element
        final Patient datedPatient = new Patient();
        datedPatient.setBirthDateElement(new DateType());
        final IAccessorCache dateCache = mock(IAccessorCache.class);
        final IPropertyAccessor birthDateAccessor = mock(IPropertyAccessor.class);
        when(dateCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(birthDateAccessor);
        // when
        final Optional<IPropertyAccessor> birthDateResult = new BaseAccessorR4B(dateCache, datedPatient).getChildByName("birthDate");
        // then: the result mirrors the delegate exactly and never leaks a raw HAPI element
        if (datedPatient.getChildByName("birthDate") != null) {
            assertThat(birthDateResult).contains(birthDateAccessor);
        } else {
            assertThat(birthDateResult).isEmpty();
        }
    }

    @Test
    @DisplayName("getChildByName - the cache is consulted exactly once per lookup and results stay stable")
    void test_getChildByName_cacheInteractionAndRepeatedCalls() {
        // ---- repeated lookups (idempotency) ---------------------------------------------
        // when: the very same child is looked up twice through the shared fixtures
        final Optional<IPropertyAccessor> first = accessor.getChildByName(CHILD_NAME);
        final Optional<IPropertyAccessor> second = accessor.getChildByName(CHILD_NAME);
        // then: both lookups are served by the cache and are equivalent (cache-backed stability)
        assertAll(() -> assertThat(first).isPresent().contains(propertyAccessor), () -> assertThat(second).isPresent().contains(propertyAccessor), () -> assertThat(first).isEqualTo(second), () -> verify(base, times(2)).getChildByName(CHILD_NAME), () -> verify(cache, times(2)).getAccessor(property, IPropertyAccessor.class), () -> verifyNoMoreInteractions(cache));
        // ---- the resolved child (not the base, not the name) reaches the cache ----------
        // (covered above by verify(cache, times(2)).getAccessor(property, IPropertyAccessor.class))
        // ---- a cache that cannot deliver an accessor ------------------------------------
        // given: the child exists, but the cache answers with null (unstubbed mock default)
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        final BaseAccessorR4B failingAccessor = new BaseAccessorR4B(failingCache, base);
        // when / then: Optional.of(null) is not permitted - the failure surfaces as an NPE
        assertThatThrownBy(() -> failingAccessor.getChildByName(CHILD_NAME)).isInstanceOf(NullPointerException.class);
        verify(failingCache).getAccessor(property, IPropertyAccessor.class);
        // NOTE: "no child -> cache never touched" is asserted by test_getChildByName_unknownChild()
        // and by test_getChildByName_unresolvedChildren_yieldEmptyOptional().
    }

    @Test
    @DisplayName("getChildByName - the accessor mirrors the current state of the wrapped base")
    void test_getChildByName_accessorMirrorsStateOfWrappedBase() {
        // given: a freshly created accessor around an empty resource (construction must not fail)
        final Patient patient = new Patient();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IPropertyAccessor nameAccessor = mock(IPropertyAccessor.class);
        final BaseAccessorR4B localAccessor = new BaseAccessorR4B(localCache, patient);
        // when / then: nothing is resolvable yet - the lookup yields an empty Optional
        assertThat(localAccessor.getChildByName("name")).isEmpty();
        verifyNoInteractions(localCache);
        // given: the resource is populated after the accessor has been created
        patient.addName(humanName(FAMILY_SMITH, GIVEN_JOHN));
        when(localCache.getAccessor(same(patient.getNameFirstRep()), eq(IPropertyAccessor.class))).thenReturn(nameAccessor);
        // when / then: the very same accessor instance now resolves the child
        assertThat(localAccessor.getChildByName("name")).contains(nameAccessor);
        verify(localCache).getAccessor(same(patient.getNameFirstRep()), eq(IPropertyAccessor.class));
    }

    @Test
    @DisplayName("getChildByName - name-form variations are forwarded to the delegate without normalisation")
    void test_getChildByName_nameFormVariations() {
        // given: a resource with an id element and a name child (family "Smith")
        final Patient patient = patientWithIdAndName();
        final HumanName name = patient.getNameFirstRep();
        // given: a cache able to serve any resolved child - used for the positive control only
        final IAccessorCache servingCache = mock(IAccessorCache.class);
        final IPropertyAccessor childAccessor = mock(IPropertyAccessor.class);
        when(servingCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(childAccessor);
        // positive control: the correctly cased child name is resolved and served
        assertThat(new BaseAccessorR4B(servingCache, name).getChildByName("family")).contains(childAccessor);
        // given: accessors backed by the shared cache - none of the lookups below may reach it
        final BaseAccessorR4B patientAccessor = new BaseAccessorR4B(cache, patient);
        final BaseAccessorR4B nameAccessor = new BaseAccessorR4B(cache, name);
        // when / then: no normalisation, trimming, fuzzy matching or path traversal is applied
        // case sensitivity: "family"/"name" are set, "Family"/"Name" are not
        assertAll(// an element that is not set at all
        () -> assertThat(nameAccessor.getChildByName("Family")).isEmpty(), // an element that is not set at all
        () -> assertThat(patientAccessor.getChildByName("Name")).isEmpty(), // whitespace is not trimmed - the existing "id" child is not matched
        () -> assertThat(patientAccessor.getChildByName("Gender")).isEmpty(), // FHIRPath-style dotted expressions are not traversed
        () -> assertThat(patientAccessor.getChildByName(" id ")).isEmpty(), // non-ASCII / accented characters are ordinary, unmatched names
        () -> assertThat(patientAccessor.getChildByName("name.family")).isEmpty(), // size boundary: a 10 000 character name is handled gracefully
        () -> assertThat(patientAccessor.getChildByName("m\u00fcller")).isEmpty(), // consequently the accessor cache is never consulted
        () -> assertThat(patientAccessor.getChildByName(OVERSIZED_NAME)).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @ParameterizedTest(name = "[{index}] name = \"{0}\"")
    @ValueSource(strings = { "getClass", "hashCode", "toString", "base", "_id" })
    @DisplayName("getChildByName - Java member names and escaping forms are never resolvable")
    void test_getChildByName_javaMemberNamesAreNotResolvable(final String name) {
        // given: a resource with an id element set
        final Patient patient = patientWithId();
        final BaseAccessorR4B localAccessor = new BaseAccessorR4B(cache, patient);
        // when: inherited Object methods, private field names and JSON escaping forms are queried
        final Optional<IPropertyAccessor> result = localAccessor.getChildByName(name);
        // then: the lookup stays confined to FHIR child elements - no reflective fallback occurs
        assertThat(result).isEmpty();
        // and: the result mirrors the delegate exactly (e.g. "_id" never matches the "id" child)
        assertThat(result.isPresent()).isEqualTo(patient.getChildByName(name) != null);
        // the accessor cache is not involved in such lookups
        verifyNoInteractions(cache);
    }
}
