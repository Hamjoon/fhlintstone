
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link BaseAccessorR4}.
 *
 * <p>{@code BaseAccessorR4} itself is built with real FHIR R4 model objects. The surrounding
 * infrastructure ({@link IAccessorCache} and the returned {@link IPropertyAccessor}s) has no
 * public implementation in the API under test, therefore a Mockito double is used for those
 * collaborators so that the behaviour of the accessor under test can be observed.
 */
public class BaseAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    /**
     * Creates a collaborator accessor that is handed out by the stubbed cache.
     */
    private static IPropertyAccessor newPropertyAccessor() {
        return Mockito.mock(IPropertyAccessor.class);
    }

    private static Observation observedObservation() {
        final Observation observation = new Observation();
        observation.setStatus(Observation.ObservationStatus.FINAL);
        observation.setText("patient observed");
        return observation;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void constructorProducesAnBaseAccessorForTheR4Release() {
        final Observation observation = new Observation();

        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    @Test
    public void constructorAcceptsAnyBaseDerivedModelObject() {
        final IBaseAccessor primitive = new BaseAccessorR4(this.cache, new StringType("value"));
        final IBaseAccessor resource = new BaseAccessorR4(this.cache, new Observation());

        assertThat(primitive, is(notNullValue()));
        assertThat(resource, is(notNullValue()));
        assertNotEquals(primitive, resource);
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringDelegatesToTheWrappedResource() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        assertThat(accessor.toString(), is(observation.toString()));
    }

    @Test
    public void toStringDelegatesToTheWrappedPrimitiveElement() {
        final StringType stringType = new StringType("hello");
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, stringType);

        assertThat(accessor.toString(), is(stringType.toString()));
    }

    @Test
    public void toStringFollowsChangesOfTheWrappedBase() {
        final Observation observation = new Observation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);
        final String before = accessor.toString();

        observation.setStatus(Observation.ObservationStatus.FINAL);

        assertNotEquals(before, accessor.toString());
        assertEquals(observation.toString(), accessor.toString());
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void childrenReturnsEmptyListIfTheWrappedBaseHasNoChildren() {
        final StringType stringType = new StringType("childless");
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, stringType);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, is(notNullValue()));
        assertThat(children.size(), is(stringType.children().size()));
        assertThat(children.isEmpty(), is(true));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void childrenReturnsOneAccessorPerChildOfTheWrappedBase() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        final IPropertyAccessor expected = newPropertyAccessor();
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(expected);

        final List<Base> baseChildren = observation.children();
        assertThat(baseChildren.size(), is(greaterThan(0)));

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, is(notNullValue()));
        assertThat(children.size(), is(baseChildren.size()));
        for (final IPropertyAccessor child : children) {
            assertThat(child, is(sameInstance(expected)));
        }
        Mockito.verify(this.cache, Mockito.times(baseChildren.size()))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void childrenRequestsAnAccessorOfPropertyTypeForEveryChildOfTheBase() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        final Map<Base, IPropertyAccessor> requested = new IdentityHashMap<Base, IPropertyAccessor>();
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenAnswer(new Answer<IPropertyAccessor>() {
                    @Override
                    public IPropertyAccessor answer(final InvocationOnMock invocation) {
                        final Base child = (Base) invocation.getArguments()[0];
                        IPropertyAccessor created = requested.get(child);
                        if (created == null) {
                            created = Mockito.mock(IPropertyAccessor.class);
                            requested.put(child, created);
                        }
                        return created;
                    }
                });

        final List<Base> baseChildren = observation.children();
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children.size(), is(baseChildren.size()));
        assertThat(requested.size(), is(baseChildren.size()));
        for (int i = 0; i < baseChildren.size(); i++) {
            assertThat(children.get(i), is(sameInstance(requested.get(baseChildren.get(i)))));
        }
    }

    @Test
    public void childrenReturnsAnImmutableList() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);
        final IPropertyAccessor expected = newPropertyAccessor();
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(expected);

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, is(instanceOf(ImmutableList.class)));
        try {
            children.add(expected);
            fail("the list returned by children() is expected to be immutable");
        } catch (final UnsupportedOperationException expectedException) {
            // expected
        }
    }

    @Test
    public void childrenReflectsTheCurrentStateOfTheWrappedBase() {
        final Observation observation = new Observation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);
        final IPropertyAccessor expected = newPropertyAccessor();
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(expected);

        final int before = observation.children().size();
        assertThat(accessor.children().size(), is(before));

        observation.setStatus(Observation.ObservationStatus.FINAL);

        assertThat(accessor.children().size(), is(observation.children().size()));
        assertThat(accessor.children().size(), is(greaterThan(before)));
    }

    // ------------------------------------------------------------------
    // getChildByName(String)
    // ------------------------------------------------------------------

    @Test
    public void getChildByNameReturnsEmptyOptionalIfTheWrappedBaseHasNoChildForThatName() {
        final Observation observation = new Observation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        final Optional<IPropertyAccessor> child = accessor.getChildByName("status");

        assertThat(child, is(notNullValue()));
        assertFalse(child.isPresent());
        assertEquals(Optional.empty(), child);
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void getChildByNameReturnsEmptyOptionalIfTheBaseHasNoPropertyWithThatName() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        final Optional<IPropertyAccessor> child = accessor.getChildByName("thisIsNotAFhirProperty");

        assertThat(child, is(Optional.<IPropertyAccessor>empty()));
        assertFalse(child.isPresent());
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void getChildByNameReturnsTheAccessorOfTheMatchingChild() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);

        final Base expectedChild = observation.getChildByName("status");
        assertThat(expectedChild, is(notNullValue()));

        final IPropertyAccessor expected = newPropertyAccessor();
        Mockito.when(this.cache.getAccessor(Mockito.same(expectedChild), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(expected);

        final Optional<IPropertyAccessor> child = accessor.getChildByName("status");

        assertThat(child, is(notNullValue()));
        assertTrue(child.isPresent());
        assertThat(child.get(), is(sameInstance(expected)));
        Mockito.verify(this.cache).getAccessor(Mockito.same(expectedChild), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void getChildByNameReturnsADifferentOptionalOnEveryInvocation() {
        final Observation observation = observedObservation();
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observation);
        final IPropertyAccessor expected = newPropertyAccessor();
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(expected);

        final Optional<IPropertyAccessor> first = accessor.getChildByName("status");
        final Optional<IPropertyAccessor> second = accessor.getChildByName("status");

        assertThat(first, is(second));
        assertThat(first.get(), is(sameInstance(second.get())));
    }

    @Test
    public void getChildByNameReturnsEmptyForAPrimitiveElementWithoutChildren() {
        final StringType stringType = new StringType("childless");
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, stringType);

        final Optional<IPropertyAccessor> child = accessor.getChildByName("unknown");

        assertThat(child, is(Optional.<IPropertyAccessor>empty()));
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, new StringType("value"));

        assertEquals(accessor, accessor);
        assertTrue(accessor.equals(accessor));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void accessorsWrappingDifferentBasesAreNotEqual() {
        final BaseAccessorR4 first = new BaseAccessorR4(this.cache, new StringType("a"));
        final BaseAccessorR4 second = new BaseAccessorR4(this.cache, new StringType("b"));

        assertNotEquals(first, second);
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
    }

    @Test
    public void accessorIsNotEqualToNullAndNotEqualToOtherTypes() {
        final BaseAccessorR4 accessor = new BaseAccessorR4(this.cache, observedObservation());

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("a string"));
        assertFalse(accessor.equals(new Observation()));
    }
}
