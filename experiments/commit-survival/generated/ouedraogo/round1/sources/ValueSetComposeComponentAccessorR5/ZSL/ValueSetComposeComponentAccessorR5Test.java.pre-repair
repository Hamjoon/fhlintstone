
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
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR5}.
 */
public class ValueSetComposeComponentAccessorR5Test {

    private RecordingAccessorCache cache;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
    }

    // ---------------------------------------------------------------------
    // construction / wiring
    // ---------------------------------------------------------------------

    @Test
    public void testConstructorWrapsGivenComposeComponent() throws Exception {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(1, 1);

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, composeComponent);

        assertNotNull(accessor);
        Field field = ValueSetComposeComponentAccessorR5.class.getDeclaredField("composeComponent");
        field.setAccessible(true);
        assertSame(composeComponent, field.get(accessor));
    }

    @Test
    public void testConstructorAcceptsNullSafeEmptyComposeComponent() throws Exception {
        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, composeComponent);

        Field field = ValueSetComposeComponentAccessorR5.class.getDeclaredField("composeComponent");
        field.setAccessible(true);
        assertSame(composeComponent, field.get(accessor));
        assertThat(accessor.getInclude(), hasSize(0));
        assertThat(accessor.getExclude(), hasSize(0));
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(0, 0));

        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR5);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testAccessorUsableThroughInterfaceType() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(2, 1);
        IValueSetComposeComponentAccessor accessor = newAccessor(composeComponent);

        assertThat(accessor.getInclude(), hasSize(2));
        assertThat(accessor.getExclude(), hasSize(1));
    }

    // ---------------------------------------------------------------------
    // getInclude()
    // ---------------------------------------------------------------------

    @Test
    public void testGetIncludeReturnsEmptyListIfNoIncludeElements() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(0, 2));

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertNotNull(include);
        assertThat(include, hasSize(0));
        assertTrue(include instanceof ImmutableList);
    }

    @Test
    public void testGetIncludeWrapsEveryIncludeInOriginalOrder() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(3, 1);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertThat(include, hasSize(3));
        assertThat(include.get(0).getSystem(), is(Optional.of("include-0")));
        assertThat(include.get(1).getSystem(), is(Optional.of("include-1")));
        assertThat(include.get(2).getSystem(), is(Optional.of("include-2")));

        assertNotSame(include.get(0), include.get(1));
        assertNotSame(include.get(1), include.get(2));
    }

    @Test
    public void testGetIncludePreservesOrderWithManyElements() {
        int count = 10;
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(count, 0);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertThat(include, hasSize(count));
        for (int i = 0; i < count; i++) {
            assertThat(include.get(i).getSystem(), is(Optional.of("include-" + i)));
        }
    }

    @Test
    public void testGetIncludeRequestsConceptSetAccessorsFromCache() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(2, 1);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        accessor.getInclude();

        assertEquals(Arrays.asList(IConceptSetComponentAccessor.class, IConceptSetComponentAccessor.class),
                cache.requestedAccessorTypes());
        assertEquals(includeElements(composeComponent), cache.requestedModelObjects());
    }

    @Test
    public void testGetIncludeDoesNotTouchExcludeElements() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(1, 2);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        accessor.getInclude();

        assertEquals(Collections.singletonList(IConceptSetComponentAccessor.class),
                cache.requestedAccessorTypes());
        assertEquals(includeElements(composeComponent), cache.requestedModelObjects());
        assertThat(cache.requestedModelObjects(), hasSize(1));
    }

    @Test
    public void testGetIncludeReturnsImmutableList() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(2, 0));

        final ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();
        assertThat(include, greaterThanOrEqualTo(hasSize(1)));

        try {
            include.add(new StubConceptSetComponentAccessor("illegal"));
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertThat(include, hasSize(2));
    }

    @Test
    public void testRepeatedGetIncludeCallsReturnEquivalentButDistinctLists() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(2, 0));

        ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();

        assertNotSame(first, second);
        assertEquals(first, second);
        assertThat(second, hasSize(2));
    }

    @Test
    public void testGetIncludeResultIsASnapshotOfTheModelState() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(1, 0);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> before = accessor.getInclude();
        assertThat(before, hasSize(1));

        composeComponent.addInclude();
        registerAccessors(composeComponent);

        assertThat(before, hasSize(1));
        assertThat(accessor.getInclude(), hasSize(2));
    }

    // ---------------------------------------------------------------------
    // getExclude()
    // ---------------------------------------------------------------------

    @Test
    public void testGetExcludeReturnsEmptyListIfNoExcludeElements() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(2, 0));

        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertNotNull(exclude);
        assertThat(exclude, hasSize(0));
        assertTrue(exclude instanceof ImmutableList);
    }

    @Test
    public void testGetExcludeWrapsEveryExcludeInOriginalOrder() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(1, 3);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertThat(exclude, hasSize(3));
        assertThat(exclude.get(0).getSystem(), is(Optional.of("exclude-0")));
        assertThat(exclude.get(1).getSystem(), is(Optional.of("exclude-1")));
        assertThat(exclude.get(2).getSystem(), is(Optional.of("exclude-2")));

        assertNotSame(exclude.get(0), exclude.get(1));
        assertNotSame(exclude.get(1), exclude.get(2));
    }

    @Test
    public void testGetExcludeRequestsConceptSetAccessorsFromCache() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(2, 2);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        accessor.getExclude();

        assertEquals(Arrays.asList(IConceptSetComponentAccessor.class, IConceptSetComponentAccessor.class),
                cache.requestedAccessorTypes());
        assertEquals(excludeElements(composeComponent), cache.requestedModelObjects());
    }

    @Test
    public void testGetExcludeReturnsImmutableList() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(0, 1));

        final ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();
        assertThat(exclude, hasSize(1));

        try {
            exclude.add(new StubConceptSetComponentAccessor("illegal"));
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertThat(exclude, hasSize(1));
    }

    // ---------------------------------------------------------------------
    // interplay of include / exclude
    // ---------------------------------------------------------------------

    @Test
    public void testIncludeAndExcludeAreEvaluatedIndependently() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(2, 3);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertThat(include, hasSize(2));
        assertThat(exclude, hasSize(3));
        assertThat(include.get(0).getSystem(), is(Optional.of("include-0")));
        assertThat(exclude.get(0).getSystem(), is(Optional.of("exclude-0")));
        assertNotSame(include.get(0), exclude.get(0));

        // both directions were resolved through the cache
        assertThat(cache.requestedAccessorTypes(), hasSize(5));
        for (Class<?> requestedType : cache.requestedAccessorTypes()) {
            assertThat(requestedType, is((Class<?>) IConceptSetComponentAccessor.class));
        }
    }

    @Test
    public void testSameModelObjectIsAlwaysResolvedToTheSameAccessor() {
        ValueSet.ValueSetComposeComponent composeComponent = newComposeComponent(2, 1);
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(composeComponent);

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        // the cached accessors are reused on subsequent calls
        assertEquals(include, accessor.getInclude());
        assertEquals(exclude, accessor.getExclude());
        assertSame(include.get(0), accessor.getInclude().get(0));
        assertSame(exclude.get(0), accessor.getExclude().get(0));
    }

    // ---------------------------------------------------------------------
    // equals / hashCode (generated by Lombok)
    // ---------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(1, 1));

        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndForeignTypes() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(1, 1));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("ValueSetComposeComponentAccessorR5"));
    }

    @Test
    public void testAccessorsWrappingDifferentComponentsAreNotEqual() {
        ValueSetComposeComponentAccessorR5 accessor = newAccessor(newComposeComponent(1, 1));
        ValueSetComposeComponentAccessorR5 other = newAccessor(newComposeComponent(2, 2));

        assertFalse(accessor.equals(other));
        assertFalse(other.equals(accessor));
    }

    // ---------------------------------------------------------------------
    // helpers / fixtures
    // ---------------------------------------------------------------------

    private ValueSetComposeComponentAccessorR5 newAccessor(ValueSet.ValueSetComposeComponent composeComponent) {
        registerAccessors(composeComponent);
        return new ValueSetComposeComponentAccessorR5(cache, composeComponent);
    }

    private static ValueSet.ValueSetComposeComponent newComposeComponent(int includeCount, int excludeCount) {
        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        for (int i = 0; i < includeCount; i++) {
            composeComponent.addInclude();
        }
        for (int i = 0; i < excludeCount; i++) {
            composeComponent.addExclude();
        }
        return composeComponent;
    }

    private static List<?> includeElements(ValueSet.ValueSetComposeComponent composeComponent) {
        List<?> includeElements = composeComponent.getInclude();
        return includeElements == null ? Collections.emptyList() : includeElements;
    }

    private static List<?> excludeElements(ValueSet.ValueSetComposeComponent composeComponent) {
        List<?> excludeElements = composeComponent.getExclude();
        return excludeElements == null ? Collections.emptyList() : excludeElements;
    }

    private void registerAccessors(ValueSet.ValueSetComposeComponent composeComponent) {
        int index = 0;
        for (Object include : includeElements(composeComponent)) {
            cache.register(include, new StubConceptSetComponentAccessor("include-" + index++));
        }
        index = 0;
        for (Object exclude : excludeElements(composeComponent)) {
            cache.register(exclude, new StubConceptSetComponentAccessor("exclude-" + index++));
        }
    }

    /**
     * Minimal {@link IConceptSetComponentAccessor} implementation used as a cache result.
     */
    private static final class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        private final String identifier;

        private StubConceptSetComponentAccessor(String identifier) {
            this.identifier = identifier;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.of(identifier);
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
        }

        @Override
        public String toString() {
            return "StubConceptSetComponentAccessor[" + identifier + "]";
        }
    }

    /**
     * Simple recording implementation of {@link IAccessorCache} handing out pre-registered accessors.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new IdentityHashMap<>();
        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<>();

        void register(Object modelObject, IAccessor accessor) {
            accessors.put(modelObject, accessor);
        }

        List<Object> requestedModelObjects() {
            return new ArrayList<>(requestedModelObjects);
        }

        List<Class<?>> requestedAccessorTypes() {
            return new ArrayList<>(requestedAccessorTypes);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            IAccessor accessor = accessors.get(modelObject);
            if (accessor == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            return accessor;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            IAccessor accessor = accessors.get(modelObject);
            if (accessor == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            return accessorType.cast(accessor);
        }
    }
}

