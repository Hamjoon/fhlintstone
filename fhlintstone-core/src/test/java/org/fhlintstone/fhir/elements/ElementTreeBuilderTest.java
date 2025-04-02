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
package org.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionDifferentialComponentAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionSnapshotComponentAccessor;
import org.junit.jupiter.api.Test;

class ElementTreeBuilderTest {

    @Test
    void test_buildElementTree_MustThrowError_WhenCurrentSnapshotIsMissing() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
        final var builder = new ElementTreeBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.buildElementTree(structureDefinition));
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

        final var builder = new ElementTreeBuilder();
        assertThrows(
                IllegalArgumentException.class, () -> builder.buildElementTree(structureDefinition, baseDefinition));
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

        final var builder = new ElementTreeBuilder();
        assertThrows(
                IllegalArgumentException.class, () -> builder.buildElementTree(structureDefinition, baseDefinition));
    }
}
