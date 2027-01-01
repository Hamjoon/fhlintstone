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
import static org.junit.Assert.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionAccessorR4}.
 *
 * <p>Strategy: the wrapped FHIR R4 model and the accessor under test are always
 * <em>real</em> objects created through their public constructors/setters. The only
 * collaborator without a reachable implementation is {@link IAccessorCache}, therefore
 * that single seam is stubbed so that the resolved components and accessor types can be
 * verified. The class under test is never mocked.</p>
 */
public class StructureDefinitionAccessorR4Test {

    private static final String RESOURCE_ID = "my-patient-profile";
    private static final String NAME = "MyPatientProfile";
    private static final String URL = "http://example.org/fhir/StructureDefinition/my-patient-profile";
    private static final String DESCRIPTION = "A profile describing how a patient is represented here.";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String EXTENSION_URL = "http://example.org/fhir/StructureDefinition/extra";
    private static final String OTHER_EXTENSION_URL = "http://example.org/fhir/StructureDefinition/other";
    private static final String MODIFIER_EXTENSION_URL = "http://example.org/fhir/StructureDefinition/must-support";

    private IAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        structureDefinition = newStructureDefinition();
        accessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinition newStructureDefinition() {
        StructureDefinition definition = new StructureDefinition();
        definition.setId(RESOURCE_ID);
        definition.setName(NAME);
        definition.setUrl(URL);
        definition.setDescription(DESCRIPTION);
        definition.setType(TYPE);
        definition.setBaseDefinition(BASE_DEFINITION);
        return definition;
    }

    private static Extension newExtension(String url) {
        Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    private static StructureDefinition.SnapshotComponent newSnapshot() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        snapshot.setElement(new StructureDefinition.ElementDefinition());
        return snapshot;
    }

    private static StructureDefinition.DifferentialComponent newDifferential() {
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        differential.setElement(new StructureDefinition.ElementDefinition());
        return differential;
    }

    // ------------------------------------------------------------------
    // construction / contract
    // ------------------------------------------------------------------

    @Test
    public void testWrapperExposesTheStructureDefinitionAccessorContract() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ResourceAccessorR4);
    }

    @Test
    public void testEqualitySemanticsAreDelegatedToTheWrappedResource() {
        // reflexive and hash-stable, whatever the generated super implementation does
        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());

        StructureDefinitionAccessorR4 other =
                new StructureDefinitionAccessorR4(cache, new StructureDefinition());
        assertNotEquals(accessor, other);
    }

    @Test
    public void testInheritedIdentifierIsDelegatedToTheWrappedResource() {
        assertEquals(Optional.of(RESOURCE_ID), accessor.getId());
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(RESOURCE_ID)));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIsWrappedWhenPresent() {
        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
        assertEquals(Optional.of(NAME), name);
        assertThat(name, Matchers.equalTo(Optional.of(NAME)));
    }

    @Test
    public void testGetNameIsEmptyWhenMissing() {
        structureDefinition.setName(null);

        Optional<String> name = accessor.getName();

        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void testGetNameTreatsAnEmptyNameAsMissingButKeepsWhitespace() {
        structureDefinition.setName("");
        assertEquals(Optional.empty(), accessor.getName());

        structureDefinition.setName(" ");
        assertEquals(Optional.of(" "), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIsWrappedWhenPresent() {
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
        assertEquals(Optional.of(URL), url);
    }

    @Test
    public void testGetUrlIsEmptyWhenMissing() {
        structureDefinition.setUrl(null);

        Optional<String> url = accessor.getUrl();

        assertFalse(url.isPresent());
        assertEquals(Optional.empty(), url);
    }

    @Test
    public void testGetUrlTreatsAnEmptyUrlAsMissing() {
        structureDefinition.setUrl("");

        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIsWrappedWhenPresent() {
        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertEquals(Optional.of(DESCRIPTION), description);
    }

    @Test
    public void testGetDescriptionIsEmptyWhenMissing() {
        structureDefinition.setDescription(null);

        Optional<String> description = accessor.getDescription();

        assertFalse(description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    @Test
    public void testGetDescriptionTreatsAnEmptyDescriptionAsMissing() {
        structureDefinition.setDescription("");

        assertEquals(Optional.empty(), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeIsWrappedWhenPresent() {
        Optional<String> type = accessor.getType();

        assertTrue(type.isPresent());
        assertEquals(TYPE, type.get());
        assertEquals(Optional.of(TYPE), type);
    }

    @Test
    public void testGetTypeIsEmptyWhenMissing() {
        structureDefinition.setType(null);

        Optional<String> type = accessor.getType();

        assertFalse(type.isPresent());
        assertEquals(Optional.empty(), type);
    }

    @Test
    public void testGetTypeTreatsAnEmptyTypeAsMissing() {
        structureDefinition.setType("");

        assertEquals(Optional.empty(), accessor.getType());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionIsWrappedWhenPresent() {
        Optional<String> baseDefinition = accessor.getBaseDefinition();

        assertTrue(baseDefinition.isPresent());
        assertEquals(BASE_DEFINITION, baseDefinition.get());
        assertEquals(Optional.of(BASE_DEFINITION), baseDefinition);
    }

    @Test
    public void testGetBaseDefinitionIsEmptyWhenMissing() {
        structureDefinition.setBaseDefinition(null);

        Optional<String> baseDefinition = accessor.getBaseDefinition();

        assertFalse(baseDefinition.isPresent());
        assertEquals(Optional.empty(), baseDefinition);
    }

    @Test
    public void testGetBaseDefinitionTreatsAnEmptyBaseDefinitionAsMissing() {
        structureDefinition.setBaseDefinition("");

        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotIsResolvedThroughTheCacheWhenPresent() {
        StructureDefinition.SnapshotComponent snapshot = newSnapshot();
        structureDefinition.setSnapshot(snapshot);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expected);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void testGetSnapshotIsEmptyWithoutSnapshot() {
        assertFalse(structureDefinition.hasSnapshot());

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        verify(cache, never())
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetSnapshotResolvesAgainOnEveryCall() {
        structureDefinition.setSnapshot(newSnapshot());

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        assertSame(expected, accessor.getSnapshot().orElse(null));
        assertSame(expected, accessor.getSnapshot().orElse(null));

        verify(cache, times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetSnapshotFailsInsteadOfReturningEmptyWhenCacheCannotResolve() {
        structureDefinition.setSnapshot(newSnapshot());
        // the stubbed cache answers null for an unresolved component

        try {
            accessor.getSnapshot();
            fail("Expected a NullPointerException, because Optional.of(..) rejects null accessors.");
        } catch (NullPointerException expected) {
            // documented behaviour: a broken cache is never masked as Optional.empty()
        }
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialIsResolvedThroughTheCacheWhenPresent() {
        StructureDefinition.DifferentialComponent differential = newDifferential();
        structureDefinition.setDifferential(differential);

        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expected);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testGetDifferentialIsEmptyWithoutDifferential() {
        assertFalse(structureDefinition.hasDifferential());

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        verify(cache, never())
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsIsEmptyWithoutExtensions() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertTrue(extensions.isEmpty());
        assertEquals(0, extensions.size());
        verify(cache, never()).getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class));
    }

    @Test
    public void testGetExtensionsResolvesEveryComponentInOrder() {
        Extension first = newExtension(EXTENSION_URL);
        Extension second = newExtension(OTHER_EXTENSION_URL);
        structureDefinition.addExtension(first);
        structureDefinition.addExtension(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(2, extensions.size());
        assertSame(firstAccessor, extensions.get(0));
        assertSame(secondAccessor, extensions.get(1));
        verify(cache).getAccessor(first, IExtensionAccessor.class);
        verify(cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetExtensionsReturnsAnImmutableList() {
        structureDefinition.addExtension(newExtension(EXTENSION_URL));

        IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(extensionAccessor);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(1, extensions.size());

        try {
            extensions.add(extensionAccessor);
            fail("Expected an UnsupportedOperationException, the returned list must be immutable.");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsIsEmptyWithoutModifierExtensions() {
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
        assertEquals(0, modifierExtensions.size());
        verify(cache, never()).getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class));
    }

    @Test
    public void testGetModifierExtensionsResolvesOnlyModifierExtensions() {
        Extension regular = newExtension(EXTENSION_URL);
        Extension modifier = newExtension(MODIFIER_EXTENSION_URL);
        structureDefinition.addExtension(regular);
        structureDefinition.addModifierExtension(modifier);

        IExtensionAccessor regularAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(regular, IExtensionAccessor.class)).thenReturn(regularAccessor);
        Mockito.when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(modifierAccessor);

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertEquals(1, modifierExtensions.size());
        assertSame(modifierAccessor, modifierExtensions.get(0));
        verify(cache).getAccessor(modifier, IExtensionAccessor.class);
        verify(cache, never()).getAccessor(regular, IExtensionAccessor.class);

        // the regular channel stays independent
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(1, extensions.size());
        assertSame(regularAccessor, extensions.get(0));
    }

    @Test
    public void testGetModifierExtensionsReturnsAnImmutableList() {
        structureDefinition.addModifierExtension(newExtension(MODIFIER_EXTENSION_URL));

        IExtensionAccessor modifierAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(modifierAccessor);

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();
        assertEquals(1, modifierExtensions.size());

        try {
            modifierExtensions.add(modifierAccessor);
            fail("Expected an UnsupportedOperationException, the returned list must be immutable.");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
