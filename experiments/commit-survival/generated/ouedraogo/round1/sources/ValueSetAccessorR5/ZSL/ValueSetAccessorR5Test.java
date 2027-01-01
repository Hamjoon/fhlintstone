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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ValueSetAccessorR5}.
 */
public class ValueSetAccessorR5Test {

    private static final String URL = "http://terminology.hl7.org/ValueSet/test-value-set";
    private static final String NAME = "TestValueSet";
    private static final String DESCRIPTION = "A value set used for unit testing purposes.";
    private static final String ID = "test-value-set";

    private IAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR5 accessor;

    @Before
    public void setUp() {
        // The accessor cache is a collaborator that is looked up by the accessor;
        // a stub is used here so that the accessor's own logic can be verified.
        this.cache = Mockito.mock(IAccessorCache.class);

        this.valueSet = new ValueSet();
        this.valueSet.setId(ID);
        this.valueSet.setUrl(URL);
        this.valueSet.setName(NAME);
        this.valueSet.setDescription(DESCRIPTION);
        this.valueSet.setCompose(new ValueSet.ConceptSetComponent());

        this.accessor = new ValueSetAccessorR5(this.cache, this.valueSet);
    }

    // ------------------------------------------------------------------
    // Construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesFullyTypedAccessor() {
        assertNotNull(this.accessor);
        assertTrue("accessor must implement IValueSetAccessor",
                this.accessor instanceof IValueSetAccessor);
        assertTrue("accessor must implement IMetadataResourceAccessor",
                this.accessor instanceof IMetadataResourceAccessor);
        assertTrue("accessor must implement ICanonicalResourceAccessor",
                this.accessor instanceof ICanonicalResourceAccessor);
        assertTrue("accessor must implement IDomainResourceAccessor",
                this.accessor instanceof IDomainResourceAccessor);
        assertTrue("accessor must implement IResourceAccessor",
                this.accessor instanceof IResourceAccessor);
        assertTrue("accessor must be a MetadataResourceAccessorR5",
                this.accessor instanceof MetadataResourceAccessorR5);
        assertTrue("accessor must be a CanonicalResourceAccessorR5",
                this.accessor instanceof CanonicalResourceAccessorR5);
        assertTrue("accessor must be a DomainResourceAccessorR5",
                this.accessor instanceof DomainResourceAccessorR5);
        assertTrue("accessor must be a ResourceAccessorR5",
                this.accessor instanceof ResourceAccessorR5);
    }

    @Test
    public void testTwoAccessorsAreDistinctInstances() {
        ValueSetAccessorR5 other = new ValueSetAccessorR5(this.cache, this.valueSet);
        assertNotNull(other);
        assertNotSame(this.accessor, other);
    }

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        assertEquals(this.accessor, this.accessor);
        int first = this.accessor.hashCode();
        assertEquals(first, this.accessor.hashCode());
    }

    @Test
    public void testToStringIsAvailable() {
        assertNotNull(this.accessor.toString());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsPresentWhenNameIsSet() {
        Optional<String> name = this.accessor.getName();
        assertTrue("name must be present", name.isPresent());
        assertEquals(NAME, name.get());
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameIsNotSet() {
        ValueSet bare = new ValueSet();
        bare.setUrl(URL);
        ValueSetAccessorR5 bareAccessor = new ValueSetAccessorR5(this.cache, bare);

        Optional<String> name = bareAccessor.getName();
        assertFalse("name must be empty", name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void testGetNameReturnsEmptyStringWhenNameIsEmptyString() {
        ValueSet vs = new ValueSet();
        vs.setName("");
        ValueSetAccessorR5 emptyNameAccessor = new ValueSetAccessorR5(this.cache, vs);

        Optional<String> name = emptyNameAccessor.getName();
        assertTrue("name must be present for an empty string", name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void testGetNameIsRepeatable() {
        assertEquals(this.accessor.getName(), this.accessor.getName());
        assertEquals(NAME, this.accessor.getName().get());
    }

    @Test
    public void testGetNameReflectsChangesOfWrappedValueSet() {
        ValueSet vs = new ValueSet();
        ValueSetAccessorR5 dynamicAccessor = new ValueSetAccessorR5(this.cache, vs);
        assertFalse(dynamicAccessor.getName().isPresent());

        vs.setName("LaterName");
        Optional<String> name = dynamicAccessor.getName();
        assertTrue(name.isPresent());
        assertEquals("LaterName", name.get());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsPresentWhenUrlIsSet() {
        Optional<String> url = this.accessor.getUrl();
        assertTrue("url must be present", url.isPresent());
        assertEquals(URL, url.get());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlIsNotSet() {
        ValueSet bare = new ValueSet();
        bare.setName(NAME);
        ValueSetAccessorR5 bareAccessor = new ValueSetAccessorR5(this.cache, bare);

        Optional<String> url = bareAccessor.getUrl();
        assertFalse("url must be empty", url.isPresent());
        assertEquals(Optional.empty(), url);
    }

    @Test
    public void testGetUrlReturnsEmptyStringWhenUrlIsEmptyString() {
        ValueSet vs = new ValueSet();
        vs.setUrl("");
        ValueSetAccessorR5 emptyUrlAccessor = new ValueSetAccessorR5(this.cache, vs);

        Optional<String> url = emptyUrlAccessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void testGetUrlIsRepeatable() {
        assertEquals(this.accessor.getUrl(), this.accessor.getUrl());
        assertEquals(URL, this.accessor.getUrl().get());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsPresentWhenDescriptionIsSet() {
        Optional<String> description = this.accessor.getDescription();
        assertTrue("description must be present", description.isPresent());
        assertEquals(DESCRIPTION, description.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        ValueSet bare = new ValueSet();
        bare.setUrl(URL);
        ValueSetAccessorR5 bareAccessor = new ValueSetAccessorR5(this.cache, bare);

        Optional<String> description = bareAccessor.getDescription();
        assertFalse("description must be empty", description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringWhenDescriptionIsEmptyString() {
        ValueSet vs = new ValueSet();
        vs.setDescription("");
        ValueSetAccessorR5 emptyDescriptionAccessor = new ValueSetAccessorR5(this.cache, vs);

        Optional<String> description = emptyDescriptionAccessor.getDescription();
        assertTrue(description.isPresent());
        assertEquals("", description.get());
    }

    @Test
    public void testGetDescriptionIsRepeatable() {
        assertEquals(this.accessor.getDescription(), this.accessor.getDescription());
        assertEquals(DESCRIPTION, this.accessor.getDescription().get());
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeReturnsAccessorFromCacheWhenComposeIsSet() {
        ValueSet.ConceptSetComponent compose = this.valueSet.getCompose();
        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);

        Mockito.when(this.cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(this.cache, this.valueSet);
        Optional<IValueSetComposeComponentAccessor> composeAccessor = localAccessor.getCompose();

        assertTrue("compose accessor must be present", composeAccessor.isPresent());
        assertSame("the cached accessor must be returned", expected, composeAccessor.get());

        Mockito.verify(this.cache).getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    public void testGetComposeReturnsEmptyWhenComposeIsNotSet() {
        ValueSet bare = new ValueSet();
        bare.setUrl(URL);
        ValueSetAccessorR5 bareAccessor = new ValueSetAccessorR5(this.cache, bare);

        Optional<IValueSetComposeComponentAccessor> composeAccessor = bareAccessor.getCompose();

        assertFalse("compose accessor must be empty", composeAccessor.isPresent());
        assertEquals(Optional.empty(), composeAccessor);
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    public void testGetComposeUsesCurrentComposeInstance() {
        ValueSet vs = new ValueSet();
        ValueSetAccessorR5 dynamicAccessor = new ValueSetAccessorR5(this.cache, vs);
        assertFalse(dynamicAccessor.getCompose().isPresent());

        ValueSet.ConceptSetComponent compose = new ValueSet.ConceptSetComponent();
        vs.setCompose(compose);

        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        Optional<IValueSetComposeComponentAccessor> result = dynamicAccessor.getCompose();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void testGetComposeIsRepeatable() {
        ValueSet.ConceptSetComponent compose = this.valueSet.getCompose();
        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(this.cache, this.valueSet);
        assertSame(localAccessor.getCompose().get(), localAccessor.getCompose().get());
    }

    // ------------------------------------------------------------------
    // Combinations of properties
    // ------------------------------------------------------------------

    @Test
    public void testCompletelyEmptyValueSetYieldsEmptyOptionals() {
        ValueSet empty = new ValueSet();
        ValueSetAccessorR5 emptyAccessor = new ValueSetAccessorR5(this.cache, empty);

        assertFalse(emptyAccessor.getName().isPresent());
        assertFalse(emptyAccessor.getUrl().isPresent());
        assertFalse(emptyAccessor.getDescription().isPresent());
        assertFalse(emptyAccessor.getCompose().isPresent());
    }

    @Test
    public void testOnlyUrlSetYieldsSinglePresentProperty() {
        ValueSet vs = new ValueSet();
        vs.setUrl(URL);
        ValueSetAccessorR5 urlOnlyAccessor = new ValueSetAccessorR5(this.cache, vs);

        assertTrue(urlOnlyAccessor.getUrl().isPresent());
        assertEquals(URL, urlOnlyAccessor.getUrl().get());
        assertFalse(urlOnlyAccessor.getName().isPresent());
        assertFalse(urlOnlyAccessor.getDescription().isPresent());
        assertFalse(urlOnlyAccessor.getCompose().isPresent());
    }

    @Test
    public void testAllPropertiesTogether() {
        ValueSet.ConceptSetComponent compose = this.valueSet.getCompose();
        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(this.cache, this.valueSet);

        assertEquals(Optional.of(NAME), localAccessor.getName());
        assertEquals(Optional.of(URL), localAccessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), localAccessor.getDescription());
        assertEquals(Optional.of(expected), localAccessor.getCompose());
    }

    // ------------------------------------------------------------------
    // Interaction with the wrapped resource (inherited behaviour)
    // ------------------------------------------------------------------

    @Test
    public void testInheritedIdIsDerivedFromWrappedValueSet() {
        Optional<String> id = this.accessor.getId();
        assertTrue("id must be present for a resource with an id", id.isPresent());
        assertEquals(ID, id.get());
    }

    @Test
    public void testInheritedIdIsEmptyForResourceWithoutId() {
        ValueSet vs = new ValueSet();
        vs.setUrl(URL);
        ValueSetAccessorR5 noIdAccessor = new ValueSetAccessorR5(this.cache, vs);

        Optional<String> id = noIdAccessor.getId();
        assertFalse(id.isPresent());
        assertNull(id.orElse(null));
    }

    @Test
    public void testChildrenIsNeverNull() {
        assertThat(this.accessor.children(), org.hamcrest.Matchers.notNullValue());
    }

    @Test
    public void testGetChildByNameForUnknownNameIsEmpty() {
        Optional<?> child = this.accessor.getChildByName("thisPropertyDoesNotExist");
        assertThat(child, org.hamcrest.Matchers.instanceOf(Optional.class));
        assertFalse(child.isPresent());
    }

    @Test
    public void testCacheIsUsedForComposeLookupOnly() {
        ValueSet bare = new ValueSet();
        bare.setUrl(URL);
        ValueSetAccessorR5 bareAccessor = new ValueSetAccessorR5(this.cache, bare);

        bareAccessor.getName();
        bareAccessor.getUrl();
        bareAccessor.getDescription();

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testUnusedImportedTypesRemainUsable() {
        // Guard against accidental removal of the referenced accessor types.
        assertNotNull(IConceptSetComponentAccessor.class);
        assertNotNull(IBaseAccessor.class);
    }
}
