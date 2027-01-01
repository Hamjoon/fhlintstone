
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
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionAccessorR4B}.
 */
public class StructureDefinitionAccessorR4BTest {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private StructureDefinition newStructureDefinition() {
        return new StructureDefinition();
    }

    private StructureDefinitionAccessorR4B newAccessor(final StructureDefinition structureDefinition) {
        return new StructureDefinitionAccessorR4B(this.cache, structureDefinition);
    }

    // ------------------------------------------------------------------
    // type hierarchy / contract
    // ------------------------------------------------------------------

    @Test
    public void testAccessorIsAnInstanceOfExpectedHierarchy() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertTrue("must implement IStructureDefinitionAccessor",
                accessor instanceof IStructureDefinitionAccessor);
        assertTrue("must implement IMetadataResourceAccessor",
                accessor instanceof IMetadataResourceAccessor);
        assertTrue("must implement ICanonicalResourceAccessor",
                accessor instanceof de.fhlintstone.accessors.model.ICanonicalResourceAccessor);
        assertTrue("must implement IDomainResourceAccessor", accessor instanceof IDomainResourceAccessor);
        assertTrue("must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("must extend DomainResourceAccessorR4B", accessor instanceof DomainResourceAccessorR4B);
        assertTrue("must extend CanonicalResourceAccessorR4B", accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue("must extend ResourceAccessorR4B", accessor instanceof ResourceAccessorR4B);
        assertTrue("must be an Accessor", accessor instanceof Accessor);
        assertNotNull(accessor);
    }

    @Test
    public void testToStringDoesNotThrow() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setName("SomeProfile");
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsWrappedNameIfPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setName("Patient Profile");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertEquals(Optional.of("Patient Profile"), accessor.getName());
        assertThat(accessor.getName(), equalTo(Optional.of("Patient Profile")));
        assertTrue(accessor.getName().isPresent());
    }

    @Test
    public void testGetNameReturnsEmptyIfAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(Optional.empty(), accessor.getName());
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetNameReflectsLaterChangesOfWrappedModel() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertFalse(accessor.getName().isPresent());

        structureDefinition.setName("Changed Name");

        assertEquals(Optional.of("Changed Name"), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsWrappedUrlIfPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setUrl("http://example.org/StructureDefinition/patient-profile");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertEquals(Optional.of("http://example.org/StructureDefinition/patient-profile"), accessor.getUrl());
        assertTrue(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetUrlReturnsEmptyIfAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(Optional.empty(), accessor.getUrl());
        assertFalse(accessor.getUrl().isPresent());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsWrappedDescriptionIfPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setDescription("A profile describing patients.");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertEquals(Optional.of("A profile describing patients."), accessor.getDescription());
        assertTrue(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetDescriptionReturnsEmptyIfAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(Optional.empty(), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsWrappedTypeIfPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setType("Patient");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertEquals(Optional.of("Patient"), accessor.getType());
        assertTrue(accessor.getType().isPresent());
    }

    @Test
    public void testGetTypeReturnsEmptyIfAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(Optional.empty(), accessor.getType());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionReturnsWrappedBaseDefinitionIfPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setBaseDefinition("DomainResource");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertEquals(Optional.of("DomainResource"), accessor.getBaseDefinition());
        assertTrue(accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetBaseDefinitionReturnsEmptyIfAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // all scalar properties at once
    // ------------------------------------------------------------------

    @Test
    public void testAllScalarPropertiesAreReadFromWrappedStructureDefinition() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        structureDefinition.setName("Complete Profile");
        structureDefinition.setUrl("http://example.org/StructureDefinition/complete");
        structureDefinition.setDescription("Complete description");
        structureDefinition.setType("Observation");
        structureDefinition.setBaseDefinition("Observation");

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertThat(accessor.getName(), equalTo(Optional.of("Complete Profile")));
        assertThat(accessor.getUrl(), equalTo(Optional.of("http://example.org/StructureDefinition/complete")));
        assertThat(accessor.getDescription(), equalTo(Optional.of("Complete description")));
        assertThat(accessor.getType(), equalTo(Optional.of("Observation")));
        assertThat(accessor.getBaseDefinition(), equalTo(Optional.of("Observation")));
    }

    @Test
    public void testAllScalarPropertiesAreEmptyForFreshStructureDefinition() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertThat(accessor.getName(), equalTo(Optional.empty()));
        assertThat(accessor.getUrl(), equalTo(Optional.empty()));
        assertThat(accessor.getDescription(), equalTo(Optional.empty()));
        assertThat(accessor.getType(), equalTo(Optional.empty()));
        assertThat(accessor.getBaseDefinition(), equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotReturnsCachedAccessorIfSnapshotIsPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        final IStructureDefinitionSnapshotComponentAccessor expected = Mockito
                .mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expected);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertThat(result.get(), sameInstance(expected));
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetSnapshotPassesExactSnapshotComponentToCache() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        Mockito.when(this.cache.getAccessor(Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class));

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertTrue(accessor.getSnapshot().isPresent());
        Mockito.verify(this.cache)
                .getAccessor(Mockito.same(snapshot), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetSnapshotReturnsEmptyIfSnapshotIsAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertThat(accessor.getSnapshot(), equalTo(Optional.empty()));
        assertFalse(accessor.getSnapshot().isPresent());
        Mockito.verifyZeroInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialReturnsCachedAccessorIfDifferentialIsPresent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(differential);

        final IStructureDefinitionDifferentialComponentAccessor expected = Mockito
                .mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expected);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue(result.isPresent());
        assertThat(result.get(), sameInstance(expected));
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetDifferentialReturnsEmptyIfDifferentialIsAbsent() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertThat(accessor.getDifferential(), equalTo(Optional.empty()));
        Mockito.verifyZeroInteractions(this.cache);
    }

    @Test
    public void testGetSnapshotAndDifferentialAreIndependent() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        final StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        structureDefinition.setSnapshot(snapshot);
        structureDefinition.setDifferential(differential);

        final IStructureDefinitionSnapshotComponentAccessor snapshotAccessor = Mockito
                .mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final IStructureDefinitionDifferentialComponentAccessor differentialAccessor = Mockito
                .mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(snapshotAccessor);
        Mockito.when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(differentialAccessor);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertThat(accessor.getSnapshot().orElse(null), sameInstance(snapshotAccessor));
        assertThat(accessor.getDifferential().orElse(null), sameInstance(differentialAccessor));
        assertSame(snapshotAccessor, accessor.getSnapshot().orElse(null));
        assertNotEquals((Object) snapshotAccessor, (Object) differentialAccessor);
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsReturnsEmptyListIfNoExtensionsExist() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        final ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertThat(extensions, hasSize(0));
        assertTrue(extensions.isEmpty());
        assertThat(extensions, instanceOf(ImmutableList.class));
        Mockito.verifyZeroInteractions(this.cache);
    }

    @Test
    public void testGetExtensionsMapsEveryExtensionThroughCacheInOrder() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final Extension extensionOne = new Extension().setUrl("http://example.org/StructureDefinition/ext-one");
        final Extension extensionTwo = new Extension().setUrl("http://example.org/StructureDefinition/ext-two");
        structureDefinition.addExtension(extensionOne);
        structureDefinition.addExtension(extensionTwo);

        final IExtensionAccessor accessorOne = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorTwo = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(extensionOne, IExtensionAccessor.class)).thenReturn(accessorOne);
        Mockito.when(this.cache.getAccessor(extensionTwo, IExtensionAccessor.class)).thenReturn(accessorTwo);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        final ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertThat(extensions, hasSize(2));
        assertThat(extensions, contains(sameInstance(accessorOne), sameInstance(accessorTwo)));
        assertThat(extensions.get(0), sameInstance(accessorOne));
        Mockito.verify(this.cache).getAccessor(Mockito.same(extensionOne), Mockito.eq(IExtensionAccessor.class));
        Mockito.verify(this.cache).getAccessor(Mockito.same(extensionTwo), Mockito.eq(IExtensionAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetExtensionsReflectsLaterAddedExtension() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertThat(accessor.getExtensions(), hasSize(0));

        final Extension extension = new Extension().setUrl("http://example.org/StructureDefinition/late");
        structureDefinition.addExtension(extension);
        final IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(extensionAccessor);

        final ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertThat(extensions, hasSize(1));
        assertThat(extensions.get(0), sameInstance(extensionAccessor));
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsReturnsEmptyListIfNoModifierExtensionsExist() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        final ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertThat(modifierExtensions, hasSize(0));
        assertTrue(modifierExtensions.isEmpty());
        assertThat(modifierExtensions, instanceOf(ImmutableList.class));
        Mockito.verifyZeroInteractions(this.cache);
    }

    @Test
    public void testGetModifierExtensionsMapsEveryModifierExtensionThroughCacheInOrder() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final Extension modifierOne = new Extension().setUrl("http://example.org/StructureDefinition/mod-one");
        final Extension modifierTwo = new Extension().setUrl("http://example.org/StructureDefinition/mod-two");
        structureDefinition.addModifierExtension(modifierOne);
        structureDefinition.addModifierExtension(modifierTwo);

        final IExtensionAccessor accessorOne = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorTwo = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(modifierOne, IExtensionAccessor.class)).thenReturn(accessorOne);
        Mockito.when(this.cache.getAccessor(modifierTwo, IExtensionAccessor.class)).thenReturn(accessorTwo);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        final ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertThat(modifierExtensions, hasSize(2));
        assertThat(modifierExtensions, contains(sameInstance(accessorOne), sameInstance(accessorTwo)));
        Mockito.verify(this.cache).getAccessor(Mockito.same(modifierOne), Mockito.eq(IExtensionAccessor.class));
        Mockito.verify(this.cache).getAccessor(Mockito.same(modifierTwo), Mockito.eq(IExtensionAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // extensions vs. modifier extensions
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsIgnoresModifierExtensionsAndViceVersa() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final Extension regularExtension = new Extension().setUrl("http://example.org/StructureDefinition/regular");
        final Extension modifierExtension = new Extension().setUrl("http://example.org/StructureDefinition/modifier");
        structureDefinition.addExtension(regularExtension);
        structureDefinition.addModifierExtension(modifierExtension);

        final IExtensionAccessor regularAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(regularExtension, IExtensionAccessor.class)).thenReturn(regularAccessor);
        Mockito.when(this.cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(modifierAccessor);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertThat(accessor.getExtensions(), contains(sameInstance(regularAccessor)));
        assertThat(accessor.getModifierExtensions(), contains(sameInstance(modifierAccessor)));
    }

    @Test
    public void testGetExtensionsHandlesBothRegularAndModifierExtensionsTogether() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final Extension regularExtension = new Extension().setUrl("http://example.org/StructureDefinition/regular");
        final Extension modifierExtension = new Extension().setUrl("http://example.org/StructureDefinition/modifier");
        structureDefinition.addExtension(regularExtension);
        structureDefinition.addModifierExtension(modifierExtension);

        final IExtensionAccessor regularAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(this.cache.getAccessor(regularExtension, IExtensionAccessor.class)).thenReturn(regularAccessor);
        Mockito.when(this.cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(modifierAccessor);

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertThat(accessor.getExtensions(), hasSize(1));
        assertThat(accessor.getExtensions().get(0), not(nullValue()));
        assertThat(accessor.getModifierExtensions(), hasSize(1));
        assertThat(accessor.getModifierExtensions().get(0), sameInstance(modifierAccessor));
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        final StructureDefinitionAccessorR4B accessor = this.newAccessor(this.newStructureDefinition());

        assertFalse(accessor.equals(null));
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals(new Object()));
        assertNotEquals(accessor, "a plain string");
        assertFalse(accessor.equals("a plain string"));
    }

    // ------------------------------------------------------------------
    // interaction with unrelated interfaces stays untouched
    // ------------------------------------------------------------------

    @Test
    public void testReadingSnapshotDoesNotRequestElementDefinitionAccessors() {
        final StructureDefinition structureDefinition = this.newStructureDefinition();
        final StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class));

        final StructureDefinitionAccessorR4B accessor = this.newAccessor(structureDefinition);

        assertTrue(accessor.getSnapshot().isPresent());
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }
}
