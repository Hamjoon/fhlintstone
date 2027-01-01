/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

/**
 * Unit tests for {@link StructureDefinitionAccessorR4B}.
 */
public class StructureDefinitionAccessorR4BTest {

    private static final String ID = "patient-profile";
    private static final String NAME = "PatientProfile";
    private static final String URL = "http://hl7.org/fhir/StructureDefinition/patient-profile";
    private static final String DESCRIPTION = "A profile on the FHIR Patient resource";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Patient";

    private IAccessorCache cache;
    private StructureDefinition definition;
    private StructureDefinitionAccessorR4B accessor;

    // ---------------------------------------------------------------------------------------------
    // fixtures
    // ---------------------------------------------------------------------------------------------

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        definition = newStructureDefinition();
        accessor = new StructureDefinitionAccessorR4B(cache, definition);
    }

    private static StructureDefinition newStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setId(ID);
        sd.setName(NAME);
        sd.setUrl(URL);
        sd.setDescription(DESCRIPTION);
        sd.setType(TYPE);
        sd.setBaseDefinition(BASE_DEFINITION);
        return sd;
    }

    private static Extension newExtension(String url) {
        Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    private void stubExtensionAccessor(Extension extension, IExtensionAccessor toReturn) {
        Mockito.when(cache.<IExtensionAccessor>getAccessor(Mockito.same(extension),
                Mockito.eq(IExtensionAccessor.class))).thenReturn(toReturn);
    }

    // ---------------------------------------------------------------------------------------------
    // constructor
    // ---------------------------------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenStructureDefinitionAndExposesTheWholeTypeHierarchy() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinitionAccessorR4B created = new StructureDefinitionAccessorR4B(cache, sd);

        assertNotNull(created);
        assertTrue(created instanceof StructureDefinitionAccessorR4B);
        assertTrue(created instanceof CanonicalResourceAccessorR4B);
        assertTrue(created instanceof DomainResourceAccessorR4B);
        assertTrue(created instanceof ResourceAccessorR4B);
        assertTrue(created instanceof BaseAccessorR4B);
        assertTrue(created instanceof Accessor);
        assertTrue(created instanceof IAccessor);
        assertTrue(created instanceof IBaseAccessor);
        assertTrue(created instanceof IResourceAccessor);
        assertTrue(created instanceof IDomainResourceAccessor);
        assertTrue(created instanceof ICanonicalResourceAccessor);
        assertTrue(created instanceof IMetadataResourceAccessor);
        assertTrue(created instanceof IStructureDefinitionAccessor);
    }

    @Test
    public void constructorWorksForAMinimalStructureDefinition() {
        StructureDefinition empty = new StructureDefinition();
        StructureDefinitionAccessorR4B created = new StructureDefinitionAccessorR4B(cache, empty);

        assertNotNull(created);
        assertEquals(Optional.empty(), created.getName());
        assertEquals(Optional.empty(), created.getUrl());
        assertEquals(Optional.empty(), created.getDescription());
        assertEquals(Optional.empty(), created.getType());
        assertEquals(Optional.empty(), created.getBaseDefinition());
        assertEquals(Optional.empty(), created.getSnapshot());
        assertEquals(Optional.empty(), created.getDifferential());
        assertTrue(created.getExtensions().isEmpty());
        assertTrue(created.getModifierExtensions().isEmpty());
    }

    // ---------------------------------------------------------------------------------------------
    // getName()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getNameReturnsWrappedNameWhenPresent() {
        assertTrue(accessor.getName().isPresent());
        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(NAME, accessor.getName().get());
    }

    @Test
    public void getNameReturnsEmptyWhenNameIsMissing() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl(URL); // everything else missing

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertFalse(subject.getName().isPresent());
        assertEquals(Optional.empty(), subject.getName());
    }

    // ---------------------------------------------------------------------------------------------
    // getUrl()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getUrlReturnsWrappedUrlWhenPresent() {
        assertTrue(accessor.getUrl().isPresent());
        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void getUrlReturnsEmptyWhenUrlIsMissing() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getUrl());
    }

    // ---------------------------------------------------------------------------------------------
    // getDescription()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsWrappedDescriptionWhenPresent() {
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getDescriptionReturnsEmptyWhenDescriptionIsMissing() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getDescription());
    }

    // ---------------------------------------------------------------------------------------------
    // getType()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getTypeReturnsWrappedTypeWhenPresent() {
        assertEquals(Optional.of(TYPE), accessor.getType());
    }

    @Test
    public void getTypeReturnsEmptyWhenTypeIsMissing() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getType());
    }

    // ---------------------------------------------------------------------------------------------
    // getBaseDefinition()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getBaseDefinitionReturnsWrappedValueWhenPresent() {
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());
    }

    @Test
    public void getBaseDefinitionReturnsEmptyWhenBaseDefinitionIsMissing() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getBaseDefinition());
    }

    // ---------------------------------------------------------------------------------------------
    // inherited getId()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void inheritedIdAccessorFollowsTheWrappedResource() {
        assertEquals(Optional.of(ID), accessor.getId());

        StructureDefinition noId = new StructureDefinition();
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, noId);
        assertEquals(Optional.empty(), subject.getId());
    }

    // ---------------------------------------------------------------------------------------------
    // getSnapshot()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getSnapshotReturnsEmptyWhenSnapshotIsMissing() {
        assertFalse(accessor.getSnapshot().isPresent());
        assertEquals(Optional.empty(), accessor.getSnapshot());
    }

    @Test
    public void getSnapshotDelegatesTheSnapshotComponentToTheCache() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        sd.setSnapshot(snapshot);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(
                Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<IStructureDefinitionSnapshotComponentAccessor> result = subject.getSnapshot();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        assertEquals(Optional.of(expected), result);
        Mockito.verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void getSnapshotResolvesEvenForAnEmptySnapshotComponent() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        assertTrue(snapshot.getElement().isEmpty());
        sd.setSnapshot(snapshot);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(
                Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertTrue(subject.getSnapshot().isPresent());
        assertSame(expected, subject.getSnapshot().get());
    }

    @Test
    public void getSnapshotIsStableAcrossRepeatedInvocations() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        sd.setSnapshot(snapshot);

        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(
                Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertSame(expected, subject.getSnapshot().get());
        assertSame(expected, subject.getSnapshot().get());
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    // ---------------------------------------------------------------------------------------------
    // getDifferential()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getDifferentialReturnsEmptyWhenDifferentialIsMissing() {
        assertFalse(accessor.getDifferential().isPresent());
        assertEquals(Optional.empty(), accessor.getDifferential());
    }

    @Test
    public void getDifferentialDelegatesTheDifferentialComponentToTheCache() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        sd.setDifferential(differential);

        IStructureDefinitionDifferentialComponentAccessor expected =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.<IStructureDefinitionDifferentialComponentAccessor>getAccessor(
                Mockito.same(differential),
                Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(expected);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = subject.getDifferential();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(differential,
                IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void snapshotAndDifferentialAreResolvedIndependently() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        sd.setSnapshot(snapshot);
        sd.setDifferential(differential);

        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(
                Mockito.same(snapshot),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);
        Mockito.when(cache.<IStructureDefinitionDifferentialComponentAccessor>getAccessor(
                Mockito.same(differential),
                Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class)))
                .thenReturn(differentialAccessor);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.of(snapshotAccessor), subject.getSnapshot());
        assertEquals(Optional.of(differentialAccessor), subject.getDifferential());
    }

    // ---------------------------------------------------------------------------------------------
    // getExtensions() / getModifierExtensions()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getExtensionsReturnsAnEmptyImmutableListWhenNoExtensionsExist() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertTrue(extensions.isEmpty());
        assertEquals(Collections.emptyList(), extensions);
        assertEquals(0, definition.getExtension().size());
    }

    @Test
    public void getModifierExtensionsReturnsAnEmptyImmutableListWhenNoModifierExtensionsExist() {
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
        assertEquals(Collections.emptyList(), modifierExtensions);
        assertEquals(0, definition.getModifierExtension().size());
    }

    @Test
    public void getExtensionsMapsEveryExtensionThroughTheCacheKeepingInsertionOrder() {
        StructureDefinition sd = newStructureDefinition();
        Extension first = newExtension("http://example.org/fhir/StructureDefinition/first");
        Extension second = newExtension("http://example.org/fhir/StructureDefinition/second");
        Extension third = newExtension("http://example.org/fhir/StructureDefinition/third");
        sd.addExtension(first);
        sd.addExtension(second);
        sd.addExtension(third);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor thirdAccessor = Mockito.mock(IExtensionAccessor.class);
        stubExtensionAccessor(first, firstAccessor);
        stubExtensionAccessor(second, secondAccessor);
        stubExtensionAccessor(third, thirdAccessor);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        ImmutableList<IExtensionAccessor> extensions = subject.getExtensions();

        assertEquals(3, extensions.size());
        assertSame(firstAccessor, extensions.get(0));
        assertSame(secondAccessor, extensions.get(1));
        assertSame(thirdAccessor, extensions.get(2));
        assertEquals(Arrays.asList(firstAccessor, secondAccessor, thirdAccessor), extensions);

        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(third, IExtensionAccessor.class);
    }

    @Test
    public void getModifierExtensionsMapsEveryModifierExtensionThroughTheCacheKeepingOrder() {
        StructureDefinition sd = newStructureDefinition();
        Extension first = newExtension("http://example.org/fhir/StructureDefinition/mod-first");
        Extension second = newExtension("http://example.org/fhir/StructureDefinition/mod-second");
        sd.addModifierExtension(first);
        sd.addModifierExtension(second);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        stubExtensionAccessor(first, firstAccessor);
        stubExtensionAccessor(second, secondAccessor);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        ImmutableList<IExtensionAccessor> modifierExtensions = subject.getModifierExtensions();

        assertEquals(2, modifierExtensions.size());
        assertSame(firstAccessor, modifierExtensions.get(0));
        assertSame(secondAccessor, modifierExtensions.get(1));
    }

    @Test
    public void extensionsAndModifierExtensionsAreReportedSeparately() {
        StructureDefinition sd = newStructureDefinition();
        Extension regular = newExtension("http://example.org/fhir/StructureDefinition/regular");
        Extension modifier = newExtension("http://example.org/fhir/StructureDefinition/modifier");
        sd.addExtension(regular);
        sd.addModifierExtension(modifier);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(1, subject.getExtensions().size());
        assertEquals(1, subject.getModifierExtensions().size());
        assertTrue(subject.getExtensions().get(0) != subject.getModifierExtensions().get(0));
        Mockito.verify(cache).getAccessor(regular, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(modifier, IExtensionAccessor.class);
    }

    @Test
    public void getExtensionsAlsoMapsExtensionsWithoutAnyContent() {
        StructureDefinition sd = newStructureDefinition();
        Extension bare = new Extension();
        assertFalse(bare.hasUrl());
        sd.addExtension(bare);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(1, subject.getExtensions().size());
        Mockito.verify(cache).getAccessor(bare, IExtensionAccessor.class);
    }

    @Test
    public void getExtensionsKeepsDuplicateEntries() {
        StructureDefinition sd = newStructureDefinition();
        Extension duplicate = newExtension("http://example.org/fhir/StructureDefinition/duplicate");
        sd.addExtension(duplicate);
        sd.addExtension(duplicate);

        IExtensionAccessor duplicateAccessor = Mockito.mock(IExtensionAccessor.class);
        stubExtensionAccessor(duplicate, duplicateAccessor);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        ImmutableList<IExtensionAccessor> extensions = subject.getExtensions();

        assertEquals(2, extensions.size());
        assertSame(duplicateAccessor, extensions.get(0));
        assertSame(duplicateAccessor, extensions.get(1));
    }

    @Test
    public void getExtensionsHandlesManyExtensions() {
        StructureDefinition sd = newStructureDefinition();
        List<Extension> extensions = new ArrayList<>();
        List<IExtensionAccessor> accessors = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            Extension extension = newExtension("http://example.org/fhir/StructureDefinition/ext-" + i);
            IExtensionAccessor extensionAccessor = Mockito.mock(IExtensionAccessor.class);
            extensions.add(extension);
            accessors.add(extensionAccessor);
            sd.addExtension(extension);
            stubExtensionAccessor(extension, extensionAccessor);
        }

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        ImmutableList<IExtensionAccessor> result = subject.getExtensions();

        assertEquals(25, result.size());
        for (int i = 0; i < 25; i++) {
            assertSame(accessors.get(i), result.get(i));
        }
    }

    @Test
    public void returnedExtensionListsAreImmutable() {
        StructureDefinition sd = newStructureDefinition();
        sd.addExtension(newExtension("http://example.org/fhir/StructureDefinition/x"));
        sd.addModifierExtension(newExtension("http://example.org/fhir/StructureDefinition/y"));
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = subject.getExtensions();
        try {
            extensions.add(Mockito.mock(IExtensionAccessor.class));
            fail("Expected an UnsupportedOperationException when adding to the extension list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            extensions.clear();
            fail("Expected an UnsupportedOperationException when clearing the extension list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        ImmutableList<IExtensionAccessor> modifierExtensions = subject.getModifierExtensions();
        try {
            modifierExtensions.add(Mockito.mock(IExtensionAccessor.class));
            fail("Expected an UnsupportedOperationException when adding to the modifier extension list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // the underlying model was untouched
        assertEquals(1, extensions.size());
        assertEquals(1, modifierExtensions.size());
    }

    // ---------------------------------------------------------------------------------------------
    // edge cases around the scalar properties
    // ---------------------------------------------------------------------------------------------

    @Test
    public void emptyStringsAreTreatedAsMissingValues() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("");
        sd.setUrl("");
        sd.setDescription("");
        sd.setType("");
        sd.setBaseDefinition("");

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getName());
        assertEquals(Optional.empty(), subject.getUrl());
        assertEquals(Optional.empty(), subject.getDescription());
        assertEquals(Optional.empty(), subject.getType());
        assertEquals(Optional.empty(), subject.getBaseDefinition());
    }

    @Test
    public void blankValuesAreStillReportedAsPresent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(" ");
        sd.setUrl("\t");
        sd.setDescription("\n");
        sd.setType("  ");
        sd.setBaseDefinition(" \u00a0 ");

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.of(" "), subject.getName());
        assertEquals(Optional.of("\t"), subject.getUrl());
        assertEquals(Optional.of("\n"), subject.getDescription());
        assertEquals(Optional.of("  "), subject.getType());
        assertEquals(Optional.of(" \u00a0 "), subject.getBaseDefinition());
    }

    @Test
    public void specialCharactersAndUnicodeArePassedThroughUnchanged() {
        String name = "Patient\u00fcnüé <>&\"' \\|";
        String url = "http://example.org/fhir/StructureDefinition/p%C3%A4tient?a=b#c";
        String description = "Beschreibung \u00fcber Pr\u00fcfung (\u65e5\u672c\u8a9e)";

        StructureDefinition sd = new StructureDefinition();
        sd.setName(name);
        sd.setUrl(url);
        sd.setDescription(description);
        sd.setType("logical");
        sd.setBaseDefinition(url);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.of(name), subject.getName());
        assertEquals(Optional.of(url), subject.getUrl());
        assertEquals(Optional.of(description), subject.getDescription());
        assertEquals(Optional.of("logical"), subject.getType());
        assertEquals(Optional.of(url), subject.getBaseDefinition());
    }

    @Test
    public void veryLongValuesArePassedThroughUnchanged() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            builder.append("0123456789");
        }
        String longDescription = builder.toString();

        StructureDefinition sd = new StructureDefinition();
        sd.setDescription(longDescription);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.of(longDescription), subject.getDescription());
        assertEquals(20000, subject.getDescription().get().length());
    }

    @Test
    public void typeMayRepeatTheNameAndBaseDefinitionMayRepeatTheUrl() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("SelfReferencing");
        sd.setUrl(URL);
        sd.setType("SelfReferencing");
        sd.setBaseDefinition(URL);

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(subject.getName(), subject.getType());
        assertEquals(subject.getUrl(), subject.getBaseDefinition());
    }

    @Test
    public void accessorReflectsLaterChangesOfTheWrappedStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(Optional.empty(), subject.getName());

        sd.setName("LateName");
        sd.setUrl("http://example.org/fhir/StructureDefinition/late");
        sd.setDescription("changed later");
        sd.setType("Organization");
        sd.setBaseDefinition("http://example.org/fhir/StructureDefinition/DomainResource");

        assertEquals(Optional.of("LateName"), subject.getName());
        assertEquals(Optional.of("http://example.org/fhir/StructureDefinition/late"), subject.getUrl());
        assertEquals(Optional.of("changed later"), subject.getDescription());
        assertEquals(Optional.of("Organization"), subject.getType());
        assertEquals(Optional.of("http://example.org/fhir/StructureDefinition/DomainResource"),
                subject.getBaseDefinition());
    }

    @Test
    public void accessorsDoNotModifyTheWrappedStructureDefinition() {
        StructureDefinition sd = newStructureDefinition();
        sd.addExtension(newExtension("http://example.org/fhir/StructureDefinition/x"));
        int extensionsBefore = sd.getExtension().size();
        int modifiersBefore = sd.getModifierExtension().size();

        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);
        subject.getName();
        subject.getUrl();
        subject.getDescription();
        subject.getType();
        subject.getBaseDefinition();
        subject.getSnapshot();
        subject.getDifferential();
        subject.getExtensions();
        subject.getModifierExtensions();

        assertEquals(extensionsBefore, sd.getExtension().size());
        assertEquals(modifiersBefore, sd.getModifierExtension().size());
        assertTrue(sd.hasExtension());
        assertFalse(sd.hasModifierExtension());
        assertEquals(NAME, sd.getName());
        assertEquals(URL, sd.getUrl());
    }

    // ---------------------------------------------------------------------------------------------
    // exceptional scenarios: the cache cannot deliver an accessor
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getSnapshotFailsFastWhenTheCacheReturnsNoAccessor() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        sd.setSnapshot(snapshot);
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        try {
            subject.getSnapshot();
            fail("Expected a NullPointerException because Optional.of(..) rejects null accessors");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getDifferentialFailsFastWhenTheCacheReturnsNoAccessor() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        sd.setDifferential(differential);
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        try {
            subject.getDifferential();
            fail("Expected a NullPointerException because Optional.of(..) rejects null accessors");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getExtensionsFailsFastWhenTheCacheReturnsNoAccessor() {
        StructureDefinition sd = newStructureDefinition();
        sd.addExtension(newExtension("http://example.org/fhir/StructureDefinition/x"));
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        try {
            subject.getExtensions();
            fail("Expected a NullPointerException because immutable lists reject null elements");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getModifierExtensionsFailsFastWhenTheCacheReturnsNoAccessor() {
        StructureDefinition sd = newStructureDefinition();
        sd.addModifierExtension(newExtension("http://example.org/fhir/StructureDefinition/x"));
        StructureDefinitionAccessorR4B subject = new StructureDefinitionAccessorR4B(cache, sd);

        try {
            subject.getModifierExtensions();
            fail("Expected a NullPointerException because immutable lists reject null elements");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ---------------------------------------------------------------------------------------------
    // value semantics (generated equals/hashCode with callSuper = true)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeAreReflexiveAndConsistentForIdenticalState() {
        StructureDefinition sd = newStructureDefinition();
        StructureDefinitionAccessorR4B first = new StructureDefinitionAccessorR4B(cache, sd);
        StructureDefinitionAccessorR4B second = new StructureDefinitionAccessorR4B(cache, sd);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void accessorsWrappingDifferentStructureDefinitionsAreNotEqual() {
        StructureDefinition other = newStructureDefinition();
        other.setUrl("http://example.org/fhir/StructureDefinition/other");

        StructureDefinitionAccessorR4B first = new StructureDefinitionAccessorR4B(cache, definition);
        StructureDefinitionAccessorR4B second = new StructureDefinitionAccessorR4B(cache, other);

        assertNotEquals(first, second);
        assertNotEquals(second, first);
    }

    @Test
    public void accessorIsNeitherEqualToNullNorToAForeignObjectType() {
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "not-an-accessor");
    }

    @Test
    public void accessorsWrappingEquivalentButDistinctStructureDefinitionsAreEqual() {
        StructureDefinition left = newStructureDefinition();
        StructureDefinition right = newStructureDefinition();

        StructureDefinitionAccessorR4B leftAccessor = new StructureDefinitionAccessorR4B(cache, left);
        StructureDefinitionAccessorR4B rightAccessor = new StructureDefinitionAccessorR4B(cache, right);

        assertEquals(left, right);
        assertEquals(leftAccessor, rightAccessor);
        assertEquals(leftAccessor.hashCode(), rightAccessor.hashCode());
    }
}
