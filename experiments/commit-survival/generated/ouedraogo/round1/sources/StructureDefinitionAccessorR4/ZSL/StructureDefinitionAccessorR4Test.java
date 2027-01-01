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
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionAccessorR4}.
 */
public class StructureDefinitionAccessorR4Test {

    private static final String NAME = "PatientMotherMaidenName";
    private static final String URL = "http://hl7.org/fhir/StructureDefinition/patient-mothersMaidenName";
    private static final String DESCRIPTION = "Mother's maiden name for the patient";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Resource";
    private static final String EXTENSION_URL_ONE = "http://example.org/fhir/StructureDefinition/ext-one";
    private static final String EXTENSION_URL_TWO = "http://example.org/fhir/StructureDefinition/ext-two";

    private IAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        // Every requested accessor type is provided by a (mock) instance of the requested type,
        // so that the accessor can wrap model objects without a real cache implementation.
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.<Class<IAccessor>>any()))
                .thenAnswer(invocation -> {
                    Class<?> accessorType = invocation.getArgument(1);
                    return Mockito.mock(accessorType);
                });

        this.structureDefinition = new StructureDefinition();
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.structureDefinition);
    }

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private static Extension newExtension(String url, String value) {
        Extension extension = new Extension();
        extension.setUrl(url);
        if (value != null) {
            extension.setValue(new StringType(value));
        }
        return extension;
    }

    // ------------------------------------------------------------------
    // constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperForGivenStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);
        StructureDefinitionAccessorR4 wrapper = new StructureDefinitionAccessorR4(this.cache, sd);

        assertNotNull(wrapper);
        assertEquals(Optional.of(NAME), wrapper.getName());
    }

    @Test
    public void testWrapperImplementsExpectedInterfaces() {
        assertTrue("should implement IStructureDefinitionAccessor",
                this.accessor instanceof IStructureDefinitionAccessor);
        assertTrue("should implement IMetadataResourceAccessor",
                this.accessor instanceof IMetadataResourceAccessor);
        assertTrue("should implement ICanonicalResourceAccessor",
                this.accessor instanceof ICanonicalResourceAccessor);
        assertTrue("should implement IDomainResourceAccessor",
                this.accessor instanceof IDomainResourceAccessor);
        assertTrue("should implement IResourceAccessor",
                this.accessor instanceof IResourceAccessor);
        assertTrue("should implement IBaseAccessor",
                this.accessor instanceof IBaseAccessor);
        assertTrue("should implement IAccessor",
                this.accessor instanceof IAccessor);
        assertTrue("should be a MetadataResourceAccessorR4",
                this.accessor instanceof MetadataResourceAccessorR4);
        assertTrue("should be a DomainResourceAccessorR4",
                this.accessor instanceof DomainResourceAccessorR4);
        assertTrue("should be a ResourceAccessorR4",
                this.accessor instanceof ResourceAccessorR4);
        assertTrue("should be a BaseAccessorR4",
                this.accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testWrapperReflectsChangesOfWrappedStructureDefinition() {
        StructureDefinitionAccessorR4 wrapper = new StructureDefinitionAccessorR4(this.cache, this.structureDefinition);

        assertEquals(Optional.empty(), wrapper.getName());

        this.structureDefinition.setName("LaterName");

        assertEquals(Optional.of("LaterName"), wrapper.getName());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsValueWhenNameIsSet() {
        this.structureDefinition.setName(NAME);

        Optional<String> result = this.accessor.getName();

        assertTrue(result.isPresent());
        assertEquals(NAME, result.get());
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameIsNotSet() {
        Optional<String> result = this.accessor.getName();

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsValueWhenUrlIsSet() {
        this.structureDefinition.setUrl(URL);

        Optional<String> result = this.accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals(URL, result.get());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlIsNotSet() {
        Optional<String> result = this.accessor.getUrl();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsValueWhenDescriptionIsSet() {
        this.structureDefinition.setDescription(DESCRIPTION);

        Optional<String> result = this.accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals(DESCRIPTION, result.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        Optional<String> result = this.accessor.getDescription();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsValueWhenTypeIsSet() {
        this.structureDefinition.setType(TYPE);

        Optional<String> result = this.accessor.getType();

        assertTrue(result.isPresent());
        assertEquals(TYPE, result.get());
    }

    @Test
    public void testGetTypeReturnsEmptyWhenTypeIsNotSet() {
        Optional<String> result = this.accessor.getType();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseDefinitionReturnsValueWhenBaseDefinitionIsSet() {
        this.structureDefinition.setBaseDefinition(BASE_DEFINITION);

        Optional<String> result = this.accessor.getBaseDefinition();

        assertTrue(result.isPresent());
        assertEquals(BASE_DEFINITION, result.get());
    }

    @Test
    public void testGetBaseDefinitionReturnsEmptyWhenBaseDefinitionIsNotSet() {
        Optional<String> result = this.accessor.getBaseDefinition();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotReturnsAccessorWhenSnapshotIsSet() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        this.structureDefinition.setSnapshot(snapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = this.accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertNotNull(result.get());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        Mockito.verify(this.cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    public void testGetSnapshotReturnsEmptyWhenSnapshotIsNotSet() {
        Optional<IStructureDefinitionSnapshotComponentAccessor> result = this.accessor.getSnapshot();

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.<Class<IStructureDefinitionSnapshotComponentAccessor>>any());
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void testGetDifferentialReturnsAccessorWhenDifferentialIsSet() {
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        this.structureDefinition.setDifferential(differential);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();

        assertTrue(result.isPresent());
        assertNotNull(result.get());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));
        Mockito.verify(this.cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    public void testGetDifferentialReturnsEmptyWhenDifferentialIsNotSet() {
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.<Class<IStructureDefinitionDifferentialComponentAccessor>>any());
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsReturnsEmptyListWhenNoExtensionsAreSet() {
        ImmutableList<IExtensionAccessor> result = this.accessor.getExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.hasSize(0));
    }

    @Test
    public void testGetExtensionsReturnsAccessorPerExtensionInOrder() {
        Extension first = newExtension(EXTENSION_URL_ONE, "first");
        Extension second = newExtension(EXTENSION_URL_TWO, "second");
        this.structureDefinition.addExtension(first);
        this.structureDefinition.addExtension(second);

        ImmutableList<IExtensionAccessor> result = this.accessor.getExtensions();

        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(
                Matchers.instanceOf(IExtensionAccessor.class),
                Matchers.instanceOf(IExtensionAccessor.class)));
        Mockito.verify(this.cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetExtensionsReturnsImmutableList() {
        this.structureDefinition.addExtension(newExtension(EXTENSION_URL_ONE, "value"));

        ImmutableList<IExtensionAccessor> result = this.accessor.getExtensions();

        try {
            result.add(Mockito.mock(IExtensionAccessor.class));
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetExtensionsIgnoresModifierExtensions() {
        this.structureDefinition.addModifierExtension(newExtension(EXTENSION_URL_ONE, "modifier"));

        ImmutableList<IExtensionAccessor> result = this.accessor.getExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void testGetModifierExtensionsReturnsEmptyListWhenNoModifierExtensionsAreSet() {
        ImmutableList<IExtensionAccessor> result = this.accessor.getModifierExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.hasSize(0));
    }

    @Test
    public void testGetModifierExtensionsReturnsAccessorPerModifierExtensionInOrder() {
        Extension first = newExtension(EXTENSION_URL_ONE, "first");
        Extension second = newExtension(EXTENSION_URL_TWO, "second");
        this.structureDefinition.addModifierExtension(first);
        this.structureDefinition.addModifierExtension(second);

        ImmutableList<IExtensionAccessor> result = this.accessor.getModifierExtensions();

        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(
                Matchers.instanceOf(IExtensionAccessor.class),
                Matchers.instanceOf(IExtensionAccessor.class)));
        Mockito.verify(this.cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IExtensionAccessor.class);
    }

    @Test
    public void testGetModifierExtensionsReturnsImmutableList() {
        this.structureDefinition.addModifierExtension(newExtension(EXTENSION_URL_ONE, "value"));

        ImmutableList<IExtensionAccessor> result = this.accessor.getModifierExtensions();

        try {
            result.add(Mockito.mock(IExtensionAccessor.class));
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetModifierExtensionsIgnoresRegularExtensions() {
        this.structureDefinition.addExtension(newExtension(EXTENSION_URL_ONE, "regular"));

        ImmutableList<IExtensionAccessor> result = this.accessor.getModifierExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------
    // combined / integration-like tests
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsOnFullyPopulatedStructureDefinition() {
        this.structureDefinition.setName(NAME);
        this.structureDefinition.setUrl(URL);
        this.structureDefinition.setDescription(DESCRIPTION);
        this.structureDefinition.setType(TYPE);
        this.structureDefinition.setBaseDefinition(BASE_DEFINITION);
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        this.structureDefinition.setSnapshot(snapshot);
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        this.structureDefinition.setDifferential(differential);
        Extension extension = newExtension(EXTENSION_URL_ONE, "value");
        Extension modifierExtension = newExtension(EXTENSION_URL_TWO, "modifier value");
        this.structureDefinition.addExtension(extension);
        this.structureDefinition.addModifierExtension(modifierExtension);

        StructureDefinitionAccessorR4 wrapper = new StructureDefinitionAccessorR4(this.cache, this.structureDefinition);

        assertEquals(Optional.of(NAME), wrapper.getName());
        assertEquals(Optional.of(URL), wrapper.getUrl());
        assertEquals(Optional.of(DESCRIPTION), wrapper.getDescription());
        assertEquals(Optional.of(TYPE), wrapper.getType());
        assertEquals(Optional.of(BASE_DEFINITION), wrapper.getBaseDefinition());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotAccessor = wrapper.getSnapshot();
        assertTrue(snapshotAccessor.isPresent());
        assertThat(snapshotAccessor.get(), Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));

        Optional<IStructureDefinitionDifferentialComponentAccessor> differentialAccessor = wrapper.getDifferential();
        assertTrue(differentialAccessor.isPresent());
        assertThat(differentialAccessor.get(), Matchers.instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));

        ImmutableList<IExtensionAccessor> extensions = wrapper.getExtensions();
        assertThat(extensions, Matchers.hasSize(1));
        assertThat(extensions, Matchers.contains(Matchers.instanceOf(IExtensionAccessor.class)));

        ImmutableList<IExtensionAccessor> modifierExtensions = wrapper.getModifierExtensions();
        assertThat(modifierExtensions, Matchers.hasSize(1));
        assertThat(modifierExtensions, Matchers.contains(Matchers.instanceOf(IExtensionAccessor.class)));

        Mockito.verify(this.cache).getAccessor(extension, IExtensionAccessor.class);
        Mockito.verify(this.cache).getAccessor(modifierExtension, IExtensionAccessor.class);
    }

    @Test
    public void testAccessorsOnEmptyStructureDefinition() {
        StructureDefinitionAccessorR4 wrapper = new StructureDefinitionAccessorR4(this.cache, new StructureDefinition());

        assertEquals(Optional.empty(), wrapper.getName());
        assertEquals(Optional.empty(), wrapper.getUrl());
        assertEquals(Optional.empty(), wrapper.getDescription());
        assertEquals(Optional.empty(), wrapper.getType());
        assertEquals(Optional.empty(), wrapper.getBaseDefinition());
        assertEquals(Optional.empty(), wrapper.getSnapshot());
        assertEquals(Optional.empty(), wrapper.getDifferential());
        assertTrue(wrapper.getExtensions().isEmpty());
        assertTrue(wrapper.getModifierExtensions().isEmpty());
    }
}
