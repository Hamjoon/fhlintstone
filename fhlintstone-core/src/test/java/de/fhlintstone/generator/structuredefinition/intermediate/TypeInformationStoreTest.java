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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class TypeInformationStoreTest {

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    MockitoSession mockito;

    TypeInformationStore store;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.store = new TypeInformationStore(this.generatedTypeNameRegistry);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void testAdd_mustThrowException_forConflictingTopLevelURI() {
        // GIVEN an instance with a known canonical URI is already registered.
        final var canonical = mock(URI.class, "canonical URI");
        final var typeInformation1 = mockTypeInformation(canonical, "type information 1");
        this.store.add(typeInformation1);

        // WHEN a second instance with the same canonical is added
        // THEN an exception must be thrown
        final var typeInformation2 = mockTypeInformation(canonical, "type information 2");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.store.add(typeInformation2));
    }

    @Test
    void testAdd_mustThrowException_forConflictingTopLevelName() {
        // GIVEN an instance with a known type name is already registered.
        final var typeName = mock(ClassName.class, "type name");
        final var typeInformation1 = mockTypeInformation("type information 1");
        when(typeInformation1.getFrameworkType()).thenReturn(Optional.of(typeName));
        this.store.add(typeInformation1);

        // GIVEN a second instance with a canonical mapping to the same type name
        final var canonical = mock(URI.class, "canonical URI");
        final var typeInformation2 = mockTypeInformation(canonical, "type information 2");
        when(this.generatedTypeNameRegistry.getClassName(canonical)).thenReturn(Optional.of(typeName));

        // WHEN the second instance is added
        // THEN an exception must be thrown
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.store.add(typeInformation2));
    }

    @Test
    void testAdd_mustAllow_conflictingNestedURI() {
        // GIVEN an instance with a known canonical URI is already registered.
        final var canonical1 = mock(URI.class, "canonical URI 1");
        final var typeInformation1 = mockTypeInformation(canonical1, "type information 1");
        this.store.add(typeInformation1);

        // GIVEN a second instance with different canonical URI AND a nested class with the same canonical as abovr
        final var nestedType = mockNestedTypeInformation(canonical1, "element 1", "nested type information");

        final var canonical2 = mock(URI.class, "canonical URI 2");
        final var typeInformation2 =
                mockTypeInformation(canonical2, "type information 2", ImmutableList.of(nestedType));

        // WHEN a second instance with the same canonical is added
        // THEN NO exception must be thrown
        this.store.add(typeInformation2);
    }

    @Test
    void testAdd_mustThrowException_forConflictingNestedName() {
        // GIVEN a nested instance and a top-level type that contains the nested type
        final var canonical1 = mock(URI.class, "canonical URI 1");
        final var element1 = "element 1";
        final var nestedType1 = mockNestedTypeInformation(canonical1, element1, "nested type information 1");
        final var typeInformation1 =
                mockTypeInformation(canonical1, "type information 1", ImmutableList.of(nestedType1));
        final var typeName1 = mock(ClassName.class, "type name 1");
        when(this.generatedTypeNameRegistry.getClassName(canonical1)).thenReturn(Optional.of(typeName1));

        // GIVEN a type name assigned to that nested instance
        final var nestedName = mock(ClassName.class, "nested name");
        when(this.generatedTypeNameRegistry.getNestedClassName(canonical1, element1))
                .thenReturn(Optional.of(nestedName));

        this.store.add(typeInformation1);

        // GIVEN a second nested instance and a second top-level type that contains the second nested instance
        final var canonical2 = mock(URI.class, "canonical URI 2");
        final var element2 = "element 2";
        final var nestedType2 = mockNestedTypeInformation(canonical2, element2, "nested type information 2");
        final var typeInformation2 =
                mockTypeInformation(canonical2, "type information 2", ImmutableList.of(nestedType2));
        final var typeName2 = mock(ClassName.class, "type name 2");
        when(this.generatedTypeNameRegistry.getClassName(canonical2)).thenReturn(Optional.of(typeName2));

        // GIVEN the same type name is assigned to the second nested type
        when(this.generatedTypeNameRegistry.getNestedClassName(canonical2, element2))
                .thenReturn(Optional.of(nestedName));

        // WHEN the second instance is added
        // THEN an exception must be thrown
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.store.add(typeInformation2));
    }

    @Test
    void testGetByCanonical_forExistingEntry() {
        // GIVEN an instance with a known canonical URI is already registered.
        final var canonical1 = mock(URI.class, "canonical URI 1");
        final var typeInformation1 = mockTypeInformation(canonical1, "type information 1");
        this.store.add(typeInformation1);

        // WHEN a search by canonical is performed
        final var result = this.store.getByCanonical(canonical1);

        // THEN the instance must be returned
        assertThat(result).contains(typeInformation1);
    }

    @Test
    void testGetByCanonical_forMissingEntry() {
        // GIVEN an instance with a known canonical URI is already registered.
        final var canonical1 = mock(URI.class, "canonical URI 1");
        final var typeInformation1 = mockTypeInformation(canonical1, "type information 1");
        this.store.add(typeInformation1);

        // WHEN a search for a different canonical is performed
        final var canonical2 = mock(URI.class, "canonical URI 2");
        final var result = this.store.getByCanonical(canonical2);

        // THEN no instance must be returned
        assertThat(result).isEmpty();
    }

    @Test
    void testGetByType_forExistingEntry_withFrameworkType() {
        // GIVEN an instance with a known type name is already registered.
        final var typeName = mock(ClassName.class, "type name");
        final var typeInformation = mockTypeInformation("type information");
        when(typeInformation.getFrameworkType()).thenReturn(Optional.of(typeName));
        this.store.add(typeInformation);

        // WHEN a search by name is performed
        final var result = this.store.getByType(typeName);

        // THEN the instance must be returned
        assertThat(result).contains(typeInformation);
    }

    @Test
    void testGetByType_forExistingEntry_withGeneratedType() {
        // GIVEN an instance with a known type name is already registered.
        final var canonical = mock(URI.class, "canonical URI");
        final var typeName = mock(ClassName.class, "type name");
        final var typeInformation = mockTypeInformation(canonical, "type information");
        when(typeInformation.getFrameworkType()).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getClassName(canonical)).thenReturn(Optional.of(typeName));
        this.store.add(typeInformation);

        // WHEN a search by name is performed
        final var result = this.store.getByType(typeName);

        // THEN the instance must be returned
        assertThat(result).contains(typeInformation);
    }

    @Test
    void testGetByType_forMissingEntry() {
        // GIVEN an instance with a known type name is already registered.
        final var typeName1 = mock(ClassName.class, "type name 1");
        final var typeInformation = mockTypeInformation("type information");
        when(typeInformation.getFrameworkType()).thenReturn(Optional.of(typeName1));
        this.store.add(typeInformation);

        // WHEN a search by a different name is performed
        final var typeName2 = mock(ClassName.class, "type name 2");
        final var result = this.store.getByType(typeName2);

        // THEN no instance must be returned
        assertThat(result).isEmpty();
    }

    @Test
    void testGetByType_forExistingNestedEntry() {
        final var element1 = "element 1";

        // GIVEN a nested instance and a top-level type that contains the nested type
        final var canonical1 = mock(URI.class, "canonical URI 1");
        final var nestedType1 = mockNestedTypeInformation(canonical1, element1, "nested type information 1");
        final var typeInformation1 =
                mockTypeInformation(canonical1, "type information 1", ImmutableList.of(nestedType1));
        final var typeName1 = mock(ClassName.class, "type name 1");
        when(this.generatedTypeNameRegistry.getClassName(canonical1)).thenReturn(Optional.of(typeName1));

        // GIVEN a type name assigned to that nested instance
        final var nestedName = mock(ClassName.class, "nested name");
        when(this.generatedTypeNameRegistry.getNestedClassName(canonical1, element1))
                .thenReturn(Optional.of(nestedName));

        this.store.add(typeInformation1);

        // WHEN a search by name is performed
        final var result = this.store.getByType(nestedName);

        // THEN the instance must be returned
        assertThat(result).contains(nestedType1);
    }

    // ================================================================================================================

    private ITypeInformation mockTypeInformation(
            final URI canonical, final String description, ImmutableList<ITypeInformation> nestedTypes) {
        final var typeInformation = mock(ITypeInformation.class, description);
        when(typeInformation.getCanonicalURI()).thenReturn(canonical);
        when(typeInformation.getNestedTypes()).thenReturn(nestedTypes);
        return typeInformation;
    }

    private ITypeInformation mockTypeInformation(final URI canonical, final String description) {
        return mockTypeInformation(canonical, description, ImmutableList.of());
    }

    private ITypeInformation mockTypeInformation(final String description) {
        final var canonical = mock(URI.class, String.format("canonical URI for %s", description));
        return mockTypeInformation(canonical, description);
    }

    private ITypeInformation mockNestedTypeInformation(
            final URI canonical, final URI parentCanonical, final String elementId, final String description) {
        final var typeInformation = mockTypeInformation(canonical, description, ImmutableList.of());
        when(typeInformation.getParentCanonicalURI()).thenReturn(Optional.of(parentCanonical));
        when(typeInformation.getElementId()).thenReturn(Optional.of(elementId));
        when(typeInformation.getNestedConfiguration()).thenReturn(Optional.of(mock(NestedClassConfiguration.class)));
        return typeInformation;
    }

    private ITypeInformation mockNestedTypeInformation(
            final URI parentCanonical, final String elementId, final String description) {
        final var canonical = mock(URI.class, String.format("canonical URI for %s", description));
        return mockNestedTypeInformation(canonical, parentCanonical, elementId, description);
    }
}
