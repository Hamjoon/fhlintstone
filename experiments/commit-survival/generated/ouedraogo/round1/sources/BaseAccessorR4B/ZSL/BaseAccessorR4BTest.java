/*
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
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.AdministrativeGender;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Reference;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link BaseAccessorR4B}.
 *
 * <p>The FHIR objects handed to the accessor are real {@link Base} instances of the R4B model, whereas the
 * {@link IAccessorCache} is replaced by a test double so that the delegation of the wrapped children to the
 * cache can be observed.</p>
 */
public class BaseAccessorR4BTest {

    /** The cache used by every accessor created in this test. */
    private IAccessorCache cache;

    /** Remembers which {@link IPropertyAccessor} was handed out for a wrapped child. */
    private Map<Base, IPropertyAccessor> accessorsByChild;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        accessorsByChild = new IdentityHashMap<Base, IPropertyAccessor>();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenAnswer(invocation -> accessorsByChild.computeIfAbsent(
                        (Base) invocation.getArgument(0), key -> Mockito.mock(IPropertyAccessor.class)));
    }

    // ------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------

    private BaseAccessorR4B accessorFor(final Base base) {
        return new BaseAccessorR4B(cache, base);
    }

    private Patient populatedPatient() {
        final Patient patient = new Patient();
        patient.setId("Patient/example");
        patient.setGender(AdministrativeGender.MALE);
        patient.addName().addFamily("Smith").addGiven("John");
        return patient;
    }

    private Patient emptyPatient() {
        return new Patient();
    }

    private Observation populatedObservation() {
        final Observation observation = new Observation();
        observation.setId("Observation/example");
        observation.setStatus(Observation.ObservationStatus.FINAL);
        observation.setSubject(new Reference("Patient/example"));
        observation.setCode(new CodeableConcept());
        return observation;
    }

    /**
     * Verifies that {@link BaseAccessorR4B#getChildByName(String)} mirrors the behaviour of the wrapped base
     * object: the returned {@link Optional} is present exactly if the base delivers a child and the delivered
     * child is the one resolved by the cache.
     */
    private void assertGetChildByNameMirrorsBase(final Base base, final String name) {
        final Base rawChild = base.getChildByName(name);
        final Optional<IPropertyAccessor> result = accessorFor(base).getChildByName(name);

        assertEquals("presence must mirror the wrapped base for '" + name + "'", rawChild != null, result.isPresent());

        if (rawChild == null) {
            assertEquals(Optional.empty(), result);
            return;
        }

        final IPropertyAccessor expected = accessorsByChild.get(rawChild);
        assertNotNull("the child must have been resolved through the cache", expected);
        assertSame(expected, result.get());
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForBase() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        assertNotNull(accessor);
        assertTrue("must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must implement IAccessor", accessor instanceof IAccessor);
        assertTrue("must be an Accessor", accessor instanceof Accessor);
        assertTrue("must be a BaseAccessorR4B", accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testConstructorStoresBaseWithoutTouchingCache() {
        final Patient patient = populatedPatient();

        final BaseAccessorR4B accessor = accessorFor(patient);

        assertNotNull(accessor);
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testWrappedBaseIsKeptInternally() throws Exception {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final Method getter = BaseAccessorR4B.class.getDeclaredMethod("getBase");
        getter.setAccessible(true);

        assertSame(patient, getter.invoke(accessor));
    }

    @Test
    public void testConstructorWithNullBaseDoesNotFailImmediately() {
        final BaseAccessorR4B accessor = new BaseAccessorR4B(cache, null);
        assertNotNull(accessor);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullBaseThrowsNullPointerException() {
        new BaseAccessorR4B(cache, null).toString();
    }

    @Test(expected = NullPointerException.class)
    public void testChildrenWithNullBaseThrowsNullPointerException() {
        new BaseAccessorR4B(cache, null).children();
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildByNameWithNullBaseThrowsNullPointerException() {
        new BaseAccessorR4B(cache, null).getChildByName("gender");
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringReturnsRepresentationOfWrappedResource() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        assertEquals(patient.toString(), accessor.toString());
        assertNotNull(accessor.toString());
        assertFalse(accessor.toString().isEmpty());
    }

    @Test
    public void testToStringReturnsRepresentationOfWrappedDataType() {
        final StringType value = new StringType("example");
        final BaseAccessorR4B accessor = accessorFor(value);

        assertEquals(value.toString(), accessor.toString());
        assertFalse(accessor.toString().isEmpty());
    }

    @Test
    public void testToStringFollowsChangesOfStateInWrappedBase() {
        final Patient patient = emptyPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final String before = accessor.toString();
        patient.setGender(AdministrativeGender.FEMALE);
        final String after = accessor.toString();

        assertNotNull(before);
        assertNotNull(after);
        assertEquals(patient.toString(), after);
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void testChildrenIsEmptyForBaseWithoutChildren() {
        final Patient patient = emptyPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        assertThat(children, hasSize(patient.children().size()));
    }

    @Test
    public void testChildrenHasOneEntryPerBaseChild() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, hasSize(patient.children().size()));
        for (final IPropertyAccessor child : children) {
            assertNotNull(child);
            assertTrue(child instanceof IPropertyAccessor);
        }
    }

    @Test
    public void testChildrenAreResolvedByCacheInOrderOfBaseChildren() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final List<Base> rawChildren = patient.children();
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, hasSize(rawChildren.size()));
        for (int i = 0; i < rawChildren.size(); i++) {
            final IPropertyAccessor expected = accessorsByChild.get(rawChildren.get(i));
            assertNotNull("child at index " + i + " must come from the cache", expected);
            assertSame("child at index " + i + " must match the wrapped base child", expected, children.get(i));
        }
    }

    @Test
    public void testChildrenAsksCacheExactlyOnceForEveryBaseChild() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final int expectedCalls = patient.children().size();
        accessor.children();

        final ArgumentCaptor<Object> targets = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache, Mockito.times(expectedCalls))
                .getAccessor(targets.capture(), Mockito.eq(IPropertyAccessor.class));

        final List<Base> rawChildren = patient.children();
        assertEquals(expectedCalls, targets.getAllValues().size());
        for (int i = 0; i < rawChildren.size(); i++) {
            assertSame(rawChildren.get(i), targets.getAllValues().get(i));
        }
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testChildrenReturnsIndependentListsOnRepeatedCalls() {
        final Observation observation = populatedObservation();
        final BaseAccessorR4B accessor = accessorFor(observation);

        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();

        assertThat(first, hasSize(second.size()));
        assertNotSame(first, second);
        for (int i = 0; i < first.size(); i++) {
            assertSame(first.get(i), second.get(i));
        }
    }

    @Test
    public void testChildrenListIsImmutable() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        try {
            children.add(Mockito.mock(IPropertyAccessor.class));
            fail("the returned children list must not be modifiable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getChildByName()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildByNameReturnsEmptyOptionalForUnsetElement() {
        final Patient patient = emptyPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final Optional<IPropertyAccessor> gender = accessor.getChildByName("gender");
        final Optional<IPropertyAccessor> birthDate = accessor.getChildByName("birthDate");

        assertFalse(gender.isPresent());
        assertEquals(Optional.empty(), gender);
        assertFalse(birthDate.isPresent());
        assertEquals(Optional.empty(), birthDate);
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameResolvesExistingElementThroughCache() {
        final Patient patient = populatedPatient();
        final Base rawChild = patient.getChildByName("gender");
        final Optional<IPropertyAccessor> result = accessorFor(patient).getChildByName("gender");

        if (rawChild == null) {
            assertFalse(result.isPresent());
            Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
        } else {
            assertTrue(result.isPresent());
            assertSame(accessorsByChild.get(rawChild), result.get());
            Mockito.verify(cache).getAccessor(Mockito.same(rawChild), Mockito.eq(IPropertyAccessor.class));
        }
    }

    @Test
    public void testGetChildByNameMirrorsBaseForResourceElements() {
        final Patient patient = populatedPatient();

        assertGetChildByNameMirrorsBase(patient, "id");
        assertGetChildByNameMirrorsBase(patient, "gender");
        assertGetChildByNameMirrorsBase(patient, "name");
        assertGetChildByNameMirrorsBase(patient, "birthDate");
    }

    @Test
    public void testGetChildByNameMirrorsBaseForObservationElements() {
        final Observation observation = populatedObservation();

        assertGetChildByNameMirrorsBase(observation, "status");
        assertGetChildByNameMirrorsBase(observation, "subject");
        assertGetChildByNameMirrorsBase(observation, "code");
        assertGetChildByNameMirrorsBase(observation, "identifier");
    }

    @Test
    public void testGetChildByNameMirrorsBaseForDataType() {
        final StringType value = new StringType("example");

        assertGetChildByNameMirrorsBase(value, "value");
        assertGetChildByNameMirrorsBase(value, "id");
    }

    @Test
    public void testGetChildByNameIsRepeatable() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        final Optional<IPropertyAccessor> first = accessor.getChildByName("gender");
        final Optional<IPropertyAccessor> second = accessor.getChildByName("gender");

        assertEquals(first.isPresent(), second.isPresent());
        if (first.isPresent()) {
            assertSame(first.get(), second.get());
        }
    }

    @Test
    public void testGetChildByNameDoesNotAffectChildren() {
        final Patient patient = populatedPatient();
        final BaseAccessorR4B accessor = accessorFor(patient);

        accessor.getChildByName("gender");
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, hasSize(patient.children().size()));
    }
}
