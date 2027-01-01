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
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link BaseAccessorR5}.
 *
 * <p>The wrapped {@link Base} instance as well as the cache management are supplied by test doubles
 * (only the cache/property accessor contracts of this library are unavailable as concrete
 * implementations), therefore the behaviour of the accessor can be verified in isolation.</p>
 */
public class BaseAccessorR5Test {

    private IAccessorCache cache;

    private Base base;

    private BaseAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.base = Mockito.mock(Base.class);
        this.accessor = new BaseAccessorR5(this.cache, this.base);
    }

    /**
     * Stubs the cache so that the given child model object is resolved to a new property accessor
     * and returns that accessor for further assertions.
     */
    private IPropertyAccessor stubPropertyAccessorFor(final Base child) {
        final IPropertyAccessor propertyAccessor = Mockito.mock(IPropertyAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(propertyAccessor);
        return propertyAccessor;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperForGivenBase() {
        assertNotNull(this.accessor);
        assertThat(this.accessor, is(instanceOf(BaseAccessorR5.class)));
        assertThat(this.accessor, is(instanceOf(Accessor.class)));
        assertThat(this.accessor, is(instanceOf(IAccessor.class)));
        assertThat(this.accessor, is(instanceOf(IBaseAccessor.class)));
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringDelegatesToWrappedBase() {
        Mockito.when(this.base.toString()).thenReturn("wrapped-base-representation");

        assertEquals("wrapped-base-representation", this.accessor.toString());
    }

    @Test
    public void testToStringMatchesToStringOfWrappedBase() {
        assertEquals(this.base.toString(), this.accessor.toString());
    }

    @Test
    public void testToStringIsStableForRepeatedCalls() {
        final String first = this.accessor.toString();
        final String second = this.accessor.toString();

        assertEquals(first, second);
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void testChildrenReturnsEmptyListIfWrappedBaseHasNoChildren() {
        Mockito.when(this.base.children()).thenReturn(Collections.<Base>emptyList());

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertNotNull(children);
        assertThat(children, is(empty()));
        assertThat(children, is(instanceOf(ImmutableList.class)));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenMapsEveryChildThroughTheCacheInOriginalOrder() {
        final Base childA = Mockito.mock(Base.class);
        final Base childB = Mockito.mock(Base.class);
        final Base childC = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(Arrays.asList(childA, childB, childC));

        final IPropertyAccessor accessorA = stubPropertyAccessorFor(childA);
        final IPropertyAccessor accessorB = stubPropertyAccessorFor(childB);
        final IPropertyAccessor accessorC = stubPropertyAccessorFor(childC);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertEquals(3, children.size());
        assertSame(accessorA, children.get(0));
        assertSame(accessorB, children.get(1));
        assertSame(accessorC, children.get(2));
        assertThat(children, Matchers.contains(accessorA, accessorB, accessorC));
        assertEquals(ImmutableList.of(accessorA, accessorB, accessorC), children);
        Mockito.verify(this.cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenKeepsRepeatedOccurrencesOfTheSameChild() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(Arrays.asList(child, child, child));

        final IPropertyAccessor mapped = stubPropertyAccessorFor(child);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertEquals(3, children.size());
        assertSame(mapped, children.get(0));
        assertSame(mapped, children.get(1));
        assertSame(mapped, children.get(2));
    }

    @Test
    public void testChildrenReflectsCurrentStateOfTheWrappedBase() {
        final Base childA = Mockito.mock(Base.class);
        final Base childB = Mockito.mock(Base.class);
        stubPropertyAccessorFor(childA);
        stubPropertyAccessorFor(childB);

        Mockito.when(this.base.children()).thenReturn(Collections.singletonList(childA));
        assertEquals(1, this.accessor.children().size());

        Mockito.when(this.base.children()).thenReturn(Arrays.asList(childA, childB));
        assertEquals(2, this.accessor.children().size());

        Mockito.when(this.base.children()).thenReturn(Collections.<Base>emptyList());
        assertThat(this.accessor.children(), is(empty()));
    }

    @Test
    public void testChildrenResultIsImmutable() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(Collections.singletonList(child));
        stubPropertyAccessorFor(child);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();
        assertEquals(1, children.size());

        try {
            children.add(Mockito.mock(IPropertyAccessor.class));
            fail("Adding to the list of children must not be supported.");
        } catch (final UnsupportedOperationException expected) {
            assertEquals(1, children.size());
        }

        try {
            children.set(0, Mockito.mock(IPropertyAccessor.class));
            fail("Replacing an element of the list of children must not be supported.");
        } catch (final UnsupportedOperationException expected) {
            assertEquals(1, children.size());
        }
    }

    // ------------------------------------------------------------------
    // getChildByName(String)
    // ------------------------------------------------------------------

    @Test
    public void testGetChildByNameReturnsMappedAccessorIfChildExists() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.getChildByName("name")).thenReturn(child);

        final IPropertyAccessor expected = stubPropertyAccessorFor(child);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("name");

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(this.cache).getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalIfChildIsMissing() {
        Mockito.when(this.base.getChildByName("unknownChild")).thenReturn(null);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("unknownChild");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameResolvesDifferentNamesIndependently() {
        final Base nameChild = Mockito.mock(Base.class);
        final Base birthDateChild = Mockito.mock(Base.class);
        Mockito.when(this.base.getChildByName("name")).thenReturn(nameChild);
        Mockito.when(this.base.getChildByName("birthDate")).thenReturn(birthDateChild);

        final IPropertyAccessor nameAccessor = stubPropertyAccessorFor(nameChild);
        final IPropertyAccessor birthDateAccessor = stubPropertyAccessorFor(birthDateChild);

        final Optional<IPropertyAccessor> foundName = this.accessor.getChildByName("name");
        final Optional<IPropertyAccessor> foundBirthDate = this.accessor.getChildByName("birthDate");

        assertTrue(foundName.isPresent());
        assertTrue(foundBirthDate.isPresent());
        assertSame(nameAccessor, foundName.get());
        assertSame(birthDateAccessor, foundBirthDate.get());
        assertNotSame(foundName.get(), foundBirthDate.get());
    }

    @Test
    public void testGetChildByNameDelegatesToTheCacheOnEveryInvocation() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.getChildByName("name")).thenReturn(child);

        final IPropertyAccessor first = stubPropertyAccessorFor(child);
        final IPropertyAccessor second = stubPropertyAccessorFor(child);

        final Optional<IPropertyAccessor> resultOne = this.accessor.getChildByName("name");
        final Optional<IPropertyAccessor> resultTwo = this.accessor.getChildByName("name");

        assertSame(first, resultOne.get());
        assertSame(second, resultTwo.get());
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class));
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() (generated by lombok, calling super)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeAreConsistent() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
        assertFalse(this.accessor.equals(null));
        assertFalse(this.accessor.equals(new Object()));
    }

    @Test
    public void testTwoWrappersAroundDifferentBasesAreNotEqual() {
        final Base otherBase = Mockito.mock(Base.class);
        final BaseAccessorR5 other = new BaseAccessorR5(this.cache, otherBase);

        assertFalse(this.accessor.equals(other));
        assertFalse(other.equals(this.accessor));
    }
}
