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
package de.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.packages.IPackageRegistry;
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
class ElementTreeBuilderTest {

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IStructureDefinitionIntrospector structureDefinitionIntrospector;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    ElementTreeBuilder builder;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.builder = new ElementTreeBuilder(
                this.accessorProvider, this.structureDefinitionIntrospector, this.frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenCurrentSnapshotIsMissing() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenBaseSnapshotIsMissing() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot())
                .thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        when(structureDefinition.getDifferential())
                .thenReturn(Optional.of(mock(IStructureDefinitionDifferentialComponentAccessor.class)));

        final var baseDefinition = mock(IStructureDefinitionAccessor.class);
        when(baseDefinition.getSnapshot()).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> this.builder.buildElementTree(structureDefinition, baseDefinition));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenDifferentialFromBaseIsMissing() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot())
                .thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        when(structureDefinition.getDifferential()).thenReturn(Optional.empty());

        final var baseDefinition = mock(IStructureDefinitionAccessor.class);
        when(baseDefinition.getSnapshot())
                .thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));

        assertThrows(
                IllegalArgumentException.class,
                () -> this.builder.buildElementTree(structureDefinition, baseDefinition));
    }
}
