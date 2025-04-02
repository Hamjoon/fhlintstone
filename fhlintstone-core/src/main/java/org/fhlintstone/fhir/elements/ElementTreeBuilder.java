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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Named;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IElementTreeBuilder}.
 */
@Named
public class ElementTreeBuilder implements IElementTreeBuilder {

    final XLogger logger = XLoggerFactory.getXLogger(ElementTreeBuilder.class);

    @Override
    public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) {
        this.logger.entry(structureDefinition);
        final var tree = new ElementTree(structureDefinition);
        final var rootNode = buildTreeInternal(tree, structureDefinition, Optional.empty());
        tree.setRootNode(rootNode);
        return this.logger.exit(tree);
    }

    @Override
    public IElementTree buildElementTree(
            IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) {
        this.logger.entry(structureDefinition, baseStructure);
        final var tree = new ElementTree(structureDefinition, baseStructure);
        final var rootNode = buildTreeInternal(tree, structureDefinition, Optional.of(baseStructure));
        tree.setRootNode(rootNode);
        return this.logger.exit(tree);
    }

    private IElementTreeNode buildTreeInternal(
            ElementTree tree,
            IStructureDefinitionAccessor structureDefinition,
            Optional<IStructureDefinitionAccessor> baseStructure) {
        this.logger.entry();
        validateStructures(structureDefinition, baseStructure);

        // build some maps (Element ID --> Element) to look up the elements later on
        final var snapshotElements =
                structureDefinition.getSnapshot().orElseThrow().getElement();
        final Map<String, IElementDefinitionAccessor> snapshotElementIndex = snapshotElements.stream()
                .collect(Collectors.toMap(e -> e.getId().orElseThrow(), e -> e));
        final Map<String, IElementDefinitionAccessor> differentialElementIndex = baseStructure.isPresent()
                ? structureDefinition.getDifferential().orElseThrow().getElement().stream()
                        .collect(Collectors.toMap(e -> e.getId().orElseThrow(), e -> e))
                : new HashMap<>();
        final Map<String, IElementDefinitionAccessor> baseElementIndex = baseStructure.isPresent()
                ? baseStructure.orElseThrow().getSnapshot().orElseThrow().getElement().stream()
                        .collect(Collectors.toMap(e -> e.getId().orElseThrow(), e -> e))
                : new HashMap<>();
        this.logger.debug(
                "snapshot element index: %d entries, differential element index: %d entries, base element index: %d entries",
                snapshotElementIndex.size(), differentialElementIndex.size(), baseElementIndex.size());

        ElementTreeNode rootNode = null;
        for (final var snapshotElement : snapshotElements) {
            final var elementId = snapshotElement.getId().orElseThrow();
            final var differentialElement = Optional.ofNullable(differentialElementIndex.get(elementId));
            final var baseElement = Optional.ofNullable(baseElementIndex.get(elementId));

            // determine the base relationship of the element (see the comments of
            // ElementBaseRelationship)
            ElementBaseRelationship baseRelationship;
            if (baseStructure.isPresent()) {
                if (!baseElementIndex.containsKey(elementId)) {
                    baseRelationship = ElementBaseRelationship.ADDED;
                } else if (differentialElementIndex.containsKey(elementId)) {
                    baseRelationship = ElementBaseRelationship.CHANGED;
                } else {
                    baseRelationship = ElementBaseRelationship.UNCHANGED;
                }
            } else {
                baseRelationship = ElementBaseRelationship.NO_BASE;
            }

            if (rootNode == null) {
                // first element: create root node
                this.logger.debug("Creating root node {}", elementId);
                rootNode = ElementTreeNode.builder()
                        .withTree(tree)
                        .withSnapshotElement(snapshotElement)
                        .withLocalName(elementId) // local name and ID are identical for the root element
                        .withDifferentialElement(differentialElement)
                        .withBaseElement(baseElement)
                        .withBaseRelationship(baseRelationship)
                        .build();
            } else {
                // remaining element: traverse the tree to locate the parent element, then
                // create the node there
                addElementToTree(tree, rootNode, snapshotElement, differentialElement, baseElement, baseRelationship);
            }
        }

        return this.logger.exit(rootNode);
    }

    private void validateStructures(
            IStructureDefinitionAccessor structureDefinition, Optional<IStructureDefinitionAccessor> baseStructure) {
        this.logger.entry();

        // current structure: snapshot is required
        if (structureDefinition.getSnapshot().isEmpty()) {
            throw new IllegalArgumentException(String.format(
                    "No snapshot is provided for StructureDefinition %s",
                    structureDefinition
                            .getUrl()
                            .orElse(structureDefinition.getName().orElse("???"))));
        }

        // if a base structure is given, a snapshot is required
        if (baseStructure.isPresent() && baseStructure.get().getSnapshot().isEmpty()) {
            final var baseStructureDefinition = baseStructure.get();
            throw new IllegalArgumentException(String.format(
                    "No snapshot is provided for base StructureDefinition %s",
                    baseStructureDefinition
                            .getUrl()
                            .orElse(baseStructureDefinition.getName().orElse("???"))));
        }

        // if a base structure is given, the differential is required as well
        if (baseStructure.isPresent() && structureDefinition.getDifferential().isEmpty()) {
            throw new IllegalArgumentException(String.format(
                    "No differential is provided for StructureDefinition %s",
                    structureDefinition
                            .getUrl()
                            .orElse(structureDefinition.getName().orElse("???"))));
        }

        this.logger.exit();
    }

    private void addElementToTree(
            ElementTree tree,
            ElementTreeNode currentNode,
            IElementDefinitionAccessor snapshotElement,
            Optional<IElementDefinitionAccessor> differentialElement,
            Optional<IElementDefinitionAccessor> baseElement,
            ElementBaseRelationship baseRelationship) {
        this.logger.entry(currentNode, snapshotElement);

        // important background information:
        // . https://hl7.org/fhir/R4/elementdefinition.html#id
        // - https://fire.ly/blog/element-identifiers-in-fhir/
        // Assumption: the preferred identifier format
        // "elementName[:sliceName].elementName[:sliceName]..." is used.

        final var currentId = currentNode.getId();
        final var newId = snapshotElement.getId().orElseThrow();
        if (newId.startsWith(currentId)) {
            // cut off the path up to the current element
            var newSubId = newId.substring(currentId.length());

            // evaluate and cut off leading separator
            final var isChild = newSubId.startsWith(".");
            final var isSlice = newSubId.startsWith(":");
            newSubId = newSubId.substring(1);

            // extract the next path element
            newSubId = determineLeadingIdFragment(newSubId);

            if (isChild) {
                final var child = currentNode.getChild(newSubId);
                if (child.isPresent()) {
                    this.logger.trace("Handing element {} to existing child {}", newId, newSubId);
                    addElementToTree(
                            tree,
                            (ElementTreeNode) child.get(),
                            snapshotElement,
                            differentialElement,
                            baseElement,
                            baseRelationship);
                } else {
                    this.logger.trace("Adding element {} as child {} of {}", newId, newSubId, currentId);
                    final var childNode = ElementTreeNode.builder()
                            .withTree(tree)
                            .withSnapshotElement(snapshotElement)
                            .withLocalName(newSubId)
                            .withDifferentialElement(differentialElement)
                            .withBaseElement(baseElement)
                            .withBaseRelationship(baseRelationship)
                            .withParent(Optional.of(currentNode))
                            .build();
                    currentNode.addChild(childNode);
                }
            } else if (isSlice) {
                final var slice = currentNode.getSlice(newSubId);
                if (slice.isPresent()) {
                    this.logger.trace("Handing element {} to existing slice {}", newId, newSubId);
                    addElementToTree(
                            tree,
                            (ElementTreeNode) slice.get(),
                            snapshotElement,
                            differentialElement,
                            baseElement,
                            baseRelationship);
                } else {
                    this.logger.trace("Adding element {} as slice {} of {}", newId, newSubId, currentId);
                    final var sliceNode = ElementTreeNode.builder()
                            .withTree(tree)
                            .withSnapshotElement(snapshotElement)
                            .withLocalName(currentNode.getLocalName())
                            .withSliceName(Optional.of(newSubId))
                            .withDifferentialElement(differentialElement)
                            .withBaseElement(baseElement)
                            .withBaseRelationship(baseRelationship)
                            .withParent(Optional.of(currentNode))
                            .build();
                    currentNode.addSlice(sliceNode);
                }
            } else {
                throw this.logger.throwing(new IllegalStateException(String.format(
                        "Element with id %s arrived at id %s, but can not be identified as either slice or child (unknown separator)",
                        newId, currentId)));
            }
        } else {
            throw this.logger.throwing(new IllegalStateException(String.format(
                    "Element with id %s arrived at id %s with completely different path - don't know how to handle this.",
                    newId, currentId)));
        }

        this.logger.exit();
    }

    private String determineLeadingIdFragment(String currentId) {
        this.logger.entry(currentId);
        final var dotPosition = currentId.indexOf('.');
        final var colonPosition = currentId.indexOf(':');
        if ((dotPosition < 0) && (colonPosition < 0)) {
            // neither separator found, keep subId as is
        } else if ((dotPosition >= 0) && (colonPosition < 0)) {
            currentId = currentId.substring(0, dotPosition);
        } else if ((dotPosition < 0) && (colonPosition >= 0)) {
            currentId = currentId.substring(0, colonPosition);
        } else {
            // ((dotPosition >= 0) && (colonPosition >= 0)) {
            currentId = currentId.substring(0, Math.min(dotPosition, colonPosition));
        }
        return this.logger.exit(currentId);
    }
}
