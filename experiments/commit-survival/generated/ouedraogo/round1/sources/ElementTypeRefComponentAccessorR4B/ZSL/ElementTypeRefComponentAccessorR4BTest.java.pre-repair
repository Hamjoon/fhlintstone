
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4B}.
 */
public class ElementTypeRefComponentAccessorR4BTest {

    private static final String PROFILE_A = "http://example.com/StructureDefinition/a";
    private static final String PROFILE_B = "http://example.com/StructureDefinition/b";
    private static final String PROFILE_C = "http://example.com/StructureDefinition/c";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition.TypeRefComponent newTypeRefComponent() {
        return new ElementDefinition.TypeRefComponent();
    }

    private static CanonicalType newCanonicalType(String value) {
        CanonicalType canonicalType = new CanonicalType();
        if (value != null) {
            canonicalType.setValue(value);
        }
        return canonicalType;
    }

    private ElementTypeRefComponentAccessorR4B newAccessor(ElementDefinition.TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR4B(this.cache, component);
    }

    private ICanonicalTypeAccessor stubProfileAccessor(CanonicalType canonicalType) {
        ICanonicalTypeAccessor accessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(canonicalType, ICanonicalTypeAccessor.class)).thenReturn(accessor);
        return accessor;
    }

    // ------------------------------------------------------------------
    // type / construction
    // ------------------------------------------------------------------

    @Test
    public void testClassIsFinal() {
        assertTrue("ElementTypeRefComponentAccessorR4B must be final",
                Modifier.isFinal(ElementTypeRefComponentAccessorR4B.class.getModifiers()));
    }

    @Test
    public void testConstructorCreatesInstanceOfExpectedTypes() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4B.class));
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void testConstructorAcceptsEmptyTypeRefComponent() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertThat(accessor.getCode(), is(Optional.empty()));
        assertThat(accessor.getProfile().isEmpty(), is(true));
    }

    @Test
    public void testToStringIsAvailable() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenCodeIsSet() {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.setCode("patient");
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals("patient", code.get());
        assertThat(code, is(Optional.of("patient")));
    }

    @Test
    public void testGetCodeReturnsEmptyWhenCodeIsNotSet() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertThat(code, is(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsComplexCodingValue() {
        String code = "http://terminology.hl7.org/CodeSystem/resource-types|Observation";
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.setCode(code);
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), is(Optional.of(code)));
    }

    @Test
    public void testGetCodeReflectsCodeSetAfterConstruction() {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), is(Optional.empty()));

        component.setCode("Encounter");

        assertThat(accessor.getCode(), is(Optional.of("Encounter")));
    }

    @Test
    public void testGetCodeIgnoresOtherContent() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        componentWithProfile(canonicalType).setCode("Condition");

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(componentWithProfile(canonicalType));

        assertThat(accessor.getCode(), is(Optional.of("Condition")));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    private ElementDefinition.TypeRefComponent componentWithProfile(CanonicalType canonicalType) {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        return component;
    }

    @Test
    public void testGetCodeReturnsSameValueOnRepeatedCalls() {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.setCode("Group");
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), is(Optional.of("Group")));
        assertThat(accessor.getCode(), is(Optional.of("Group")));
        assertEquals(accessor.getCode(), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void testGetProfileReturnsEmptyListWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertEquals(0, profiles.size());
    }

    @Test
    public void testGetProfileReturnsEmptyListWhenOnlyCodeIsSet() {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.setCode("patient");

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getProfile().isEmpty());
    }

    @Test
    public void testGetProfileDoesNotQueryCacheWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        accessor.getProfile();

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetProfileReturnsEmptyImmutableList() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetProfileReturnsAccessorForSingleProfile() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull(profiles);
        assertEquals(1, profiles.size());
        assertThat(profiles, contains(sameInstance(expected)));
        Mockito.verify(this.cache).getAccessor(canonicalType, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfilePreservesOrderAndMapsEveryProfile() {
        CanonicalType first = newCanonicalType(PROFILE_A);
        CanonicalType second = newCanonicalType(PROFILE_B);
        CanonicalType third = newCanonicalType(PROFILE_C);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(first);
        component.addProfile(second);
        component.addProfile(third);

        ICanonicalTypeAccessor firstAccessor = stubProfileAccessor(first);
        ICanonicalTypeAccessor secondAccessor = stubProfileAccessor(second);
        ICanonicalTypeAccessor thirdAccessor = stubProfileAccessor(third);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(3, profiles.size());
        assertThat(profiles,
                contains(sameInstance(firstAccessor), sameInstance(secondAccessor), sameInstance(thirdAccessor)));
        Mockito.verify(this.cache).getAccessor(first, ICanonicalTypeAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, ICanonicalTypeAccessor.class);
        Mockito.verify(this.cache).getAccessor(third, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileMapsSameProfileElementTwice() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(2, profiles.size());
        assertThat(profiles, contains(sameInstance(expected), sameInstance(expected)));
        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(canonicalType, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileHandlesProfileElementWithoutValue() {
        CanonicalType canonicalType = newCanonicalType(null);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(1, profiles.size());
        assertThat(profiles, contains(sameInstance(expected)));
    }

    @Test
    public void testGetProfileIsIndependentOfCacheStubs() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(canonicalType, ICanonicalTypeAccessor.class))
                .thenReturn(first)
                .thenReturn(second);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getProfile(), contains(sameInstance(first)));
        assertThat(accessor.getProfile(), contains(sameInstance(second)));
    }

    @Test
    public void testGetProfileReturnsEqualListsOnRepeatedCalls() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> first = accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> second = accessor.getProfile();

        assertThat(first, contains(sameInstance(expected)));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(canonicalType, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileReturnsImmutableList() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_A);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.addProfile(canonicalType);
        stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.set(0, Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetProfileReflectsProfilesAddedAfterConstruction() {
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getProfile().isEmpty());

        CanonicalType canonicalType = newCanonicalType(PROFILE_B);
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertEquals(1, profiles.size());
        assertThat(profiles, contains(sameInstance(expected)));
    }

    @Test
    public void testGetCodeAndGetProfileCanBeCombined() {
        CanonicalType canonicalType = newCanonicalType(PROFILE_C);
        ElementDefinition.TypeRefComponent component = newTypeRefComponent();
        component.setCode("patient");
        component.addProfile(canonicalType);
        ICanonicalTypeAccessor expected = stubProfileAccessor(canonicalType);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), is(Optional.of("patient")));
        assertThat(accessor.getProfile(), contains(sameInstance(expected)));
        assertThat(accessor.getCode(), is(Optional.of("patient")));
        assertEquals(1, accessor.getProfile().size());
    }

    // ------------------------------------------------------------------
    // equals()/hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertEquals(accessor, accessor);
        assertThat(accessor, is(notNullValue()));
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("ElementTypeRefComponentAccessorR4B"));
        assertFalse(accessor.equals(newTypeRefComponent()));
    }

    @Test
    public void testEqualsDistinguishesDifferentTypeRefComponents() {
        ElementDefinition.TypeRefComponent firstComponent = newTypeRefComponent();
        firstComponent.setCode("patient");
        ElementTypeRefComponentAccessorR4B first = newAccessor(firstComponent);

        ElementDefinition.TypeRefComponent secondComponent = newTypeRefComponent();
        secondComponent.setCode("patient");
        ElementTypeRefComponentAccessorR4B second = newAccessor(secondComponent);

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void testHashCodeIsStable() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(newTypeRefComponent());

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
