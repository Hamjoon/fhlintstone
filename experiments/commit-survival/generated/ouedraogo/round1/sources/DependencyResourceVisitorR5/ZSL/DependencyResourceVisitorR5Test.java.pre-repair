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
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations.BindingStrength;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link DependencyResourceVisitorR5}.
 */
public class DependencyResourceVisitorR5Test {

    private static final String STRUCTURE_DEFINITION_BASE = "http://hl7.org/fhir/StructureDefinition/";

    private DependencyResourceVisitorR5 visitor;
    private RecordingDependencyCollector collector;

    @Before
    public void setUp() {
        this.visitor = new DependencyResourceVisitorR5();
        this.collector = new RecordingDependencyCollector();
    }

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(new DependencyResourceVisitorR5());
    }

    @Test
    public void testVisitUnknownResourceTypeCollectsNoDependencies() throws Exception {
        final IBaseResource resource = new Patient();
        this.visitor.visit(resource, this.collector);
        assertTrue(this.collector.getDependencies().isEmpty());
        assertTrue(this.collector.getOrigins().isEmpty());
    }

    @Test
    public void testVisitEmptyStructureDefinitionCollectsNoDependencies() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        this.visitor.visit(structureDefinition, this.collector);
        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        this.visitor.visit(structureDefinition, this.collector);

        assertEquals(
                Arrays.asList("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.BASE_DEFINITION),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionDifferentialTypeCodeIsMadeAbsolute() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.field");
        elementDefinition.addType().setCode("Patient");

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertEquals(
                Arrays.asList(STRUCTURE_DEFINITION_BASE + "Patient"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.TYPE_CODE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionTypeCodeKeepsAbsoluteReferences() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.field");
        elementDefinition.addType().setCode("http://example.org/StructureDefinition/Custom");

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertEquals(
                Arrays.asList("http://example.org/StructureDefinition/Custom"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.TYPE_CODE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionIgnoresPrimitiveAndFhirPathTypes() throws Exception {
        final ElementDefinition primitiveElement = newElementDefinition("TestStructure.primitive");
        primitiveElement.addType().setCode("string");
        final ElementDefinition fhirPathElement = newElementDefinition("TestStructure.fhirPath");
        fhirPathElement.addType().setCode("http://hl7.org/fhirpath/System.String");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(primitiveElement);
        differential.addElement(fhirPathElement);
        structureDefinition.setDifferential(differential);

        this.visitor.visit(structureDefinition, this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionCollectsTypeProfile() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.field");
        final ElementDefinition.TypeComponent typeComponent = elementDefinition.addType();
        typeComponent.setCode("Reference");
        typeComponent.getProfile().add(canonical("http://example.org/StructureDefinition/MyProfile"));

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertEquals(
                Arrays.asList("http://example.org/StructureDefinition/MyProfile"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.TYPE_PROFILE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionCollectsTypeTargetProfile() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.field");
        final ElementDefinition.TypeComponent typeComponent = elementDefinition.addType();
        typeComponent.setCode("Reference");
        typeComponent.getTargetProfile().add(canonical("http://example.org/StructureDefinition/TargetProfile"));

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertEquals(
                Arrays.asList("http://example.org/StructureDefinition/TargetProfile"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.TYPE_TARGET_PROFILE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionCollectsAllTypeAttributesOfMultipleElements() throws Exception {
        final ElementDefinition first = newElementDefinition("TestStructure.first");
        final ElementDefinition.TypeComponent firstType = first.addType();
        firstType.setCode("BackboneElement");
        firstType.getProfile().add(canonical("http://example.org/StructureDefinition/ProfileA"));
        firstType.getTargetProfile().add(canonical("http://example.org/StructureDefinition/TargetA"));

        final ElementDefinition second = newElementDefinition("TestStructure.second");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/BoundValues");
        second.setBinding(binding);
        second.addType().setCode("code");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(first);
        differential.addElement(second);
        structureDefinition.setDifferential(differential);

        this.visitor.visit(structureDefinition, this.collector);

        assertEquals(
                Arrays.asList(
                        "http://hl7.org/fhir/StructureDefinition/DomainResource",
                        STRUCTURE_DEFINITION_BASE + "BackboneElement",
                        "http://example.org/StructureDefinition/ProfileA",
                        "http://example.org/StructureDefinition/TargetA",
                        "http://example.org/ValueSet/BoundValues"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(
                        IDependency.Origin.BASE_DEFINITION,
                        IDependency.Origin.TYPE_CODE,
                        IDependency.Origin.TYPE_PROFILE,
                        IDependency.Origin.TYPE_TARGET_PROFILE,
                        IDependency.Origin.BINDING_VALUE_SET),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionSnapshotIsVisited() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.snapshotField");
        elementDefinition.addType().setCode("Observation");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        final StructureDefinition.Snapshot snapshot = new StructureDefinition.Snapshot();
        snapshot.addElement(elementDefinition);
        structureDefinition.setSnapshot(snapshot);

        this.visitor.visit(structureDefinition, this.collector);

        assertEquals(
                Arrays.asList(STRUCTURE_DEFINITION_BASE + "Observation"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.TYPE_CODE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionDifferentialAndSnapshotAreBothVisited() throws Exception {
        final ElementDefinition differentialElement = newElementDefinition("TestStructure.diff");
        differentialElement.addType().setCode("Patient");
        final ElementDefinition snapshotElement = newElementDefinition("TestStructure.snap");
        snapshotElement.addType().setCode("Encounter");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(differentialElement);
        structureDefinition.setDifferential(differential);
        final StructureDefinition.Snapshot snapshot = new StructureDefinition.Snapshot();
        snapshot.addElement(snapshotElement);
        structureDefinition.setSnapshot(snapshot);

        this.visitor.visit(structureDefinition, this.collector);

        assertEquals(
                Arrays.asList(
                        STRUCTURE_DEFINITION_BASE + "Patient",
                        STRUCTURE_DEFINITION_BASE + "Encounter"),
                this.collector.getDependencies());
    }

    @Test
    public void testVisitElementDefinitionBindingRequiredCollectsValueSet() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.bound");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/BoundValues");
        elementDefinition.setBinding(binding);

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertEquals(
                Arrays.asList("http://example.org/ValueSet/BoundValues"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.BINDING_VALUE_SET),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitElementDefinitionBindingWithExampleStrengthIsIgnored() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.exampleBound");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet("http://example.org/ValueSet/ExampleValues");
        elementDefinition.setBinding(binding);

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBindingWithoutStrengthIsIgnored() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.nullBound");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet("http://example.org/ValueSet/UnboundValues");
        elementDefinition.setBinding(binding);

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBindingWithoutValueSetCollectsNothing() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.emptyBound");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength EXTENDED_STRENGTH_PLACEHOLDER);
        elementDefinition.setBinding(binding);

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionWithoutTypeCodeCollectsNothing() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.noCode");
        elementDefinition.addType();

        this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionWithInvalidTypeUriThrowsDependencyException() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.invalid");
        elementDefinition.addType().setCode("not a valid uri");

        try {
            this.visitor.visit(structureDefinitionWithDifferential(elementDefinition), this.collector);
            fail("expected a DependencyException for an invalid type URI");
        } catch (final DependencyException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage(), e.getMessage().contains("Invalid URI"));
            assertTrue(e.getCause() instanceof java.net.URISyntaxException);
        }
        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetComposeIncludeCollectsValueSetReferences() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        final ValueSet.ConceptSetComponent include = compose.addInclude();
        include.getValueSet().add(canonical("http://example.org/ValueSet/IncludedA"));
        include.getValueSet().add(canonical("http://example.org/ValueSet/IncludedB"));
        valueSet.setCompose(compose);

        this.visitor.visit(valueSet, this.collector);

        assertEquals(
                Arrays.asList(
                        "http://example.org/ValueSet/IncludedA",
                        "http://example.org/ValueSet/IncludedB"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.COMPOSE_VALUE_SET, IDependency.Origin.COMPOSE_VALUE_SET),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitValueSetComposeExcludeCollectsValueSetReferences() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        final ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.getValueSet().add(canonical("http://example.org/ValueSet/Excluded"));
        valueSet.setCompose(compose);

        this.visitor.visit(valueSet, this.collector);

        assertEquals(
                Arrays.asList("http://example.org/ValueSet/Excluded"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.COMPOSE_VALUE_SET),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitValueSetComposeWithoutComponentsCollectsNothing() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        valueSet.setCompose(new ValueSet.ValueSetComposeComponent());

        this.visitor.visit(valueSet, this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");

        this.visitor.visit(valueSet, this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitCodeSystemWithSupplementsCollectsDependency() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("TestCodeSystem");
        codeSystem.setSupplements("http://example.org/CodeSystem/BaseCodes");

        this.visitor.visit(codeSystem, this.collector);

        assertEquals(
                Arrays.asList("http://example.org/CodeSystem/BaseCodes"),
                this.collector.getDependencies());
        assertEquals(
                Arrays.asList(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("TestCodeSystem");

        this.visitor.visit(codeSystem, this.collector);

        assertTrue(this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitPropagatesExceptionFromCollector() throws Exception {
        this.collector.setFailOnCollect(true);
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        try {
            this.visitor.visit(structureDefinition, this.collector);
            fail("expected the collector exception to be propagated");
        } catch (final DependencyException e) {
            assertEquals("simulated collector failure", e.getMessage());
        }
    }

    @Test
    public void testRepeatedVisitsProduceConsistentResults() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("TestStructure.repeat");
        elementDefinition.addType().setCode("Patient");
        final IBaseResource resource = structureDefinitionWithDifferential(elementDefinition);

        this.visitor.visit(resource, this.collector);
        final List<String> firstRun = new ArrayList<>(this.collector.getDependencies());
        this.collector.clear();
        this.visitor.visit(resource, this.collector);

        assertEquals(Arrays.asList(STRUCTURE_DEFINITION_BASE + "Patient"), firstRun);
        assertEquals(firstRun, this.collector.getDependencies());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition newElementDefinition(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    private static StructureDefinition structureDefinitionWithDifferential(final ElementDefinition element) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(element);
        structureDefinition.setDifferential(differential);
        return structureDefinition;
    }

    private static CanonicalType canonical(final String value) {
        final CanonicalType canonical = new CanonicalType();
        canonical.setValue(value);
        return canonical;
    }

    /**
     * Simple {@link IDependencyCollector} implementation that records all collected dependencies.
     */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();
        private boolean failOnCollect = false;

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            if (this.failOnCollect) {
                throw new DependencyException("simulated collector failure");
            }
            this.dependencies.add(dependency);
            this.origins.add(origin);
        }

        @Override
        public void collect(
                final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            collect(dependency, origin);
        }

        public List<String> getDependencies() {
            return this.dependencies;
        }

        public List<IDependency.Origin> getOrigins() {
            return this.origins;
        }

        public void setFailOnCollect(final boolean failOnCollect) {
            this.failOnCollect = failOnCollect;
        }

        public void clear() {
            this.dependencies.clear();
            this.origins.clear();
        }
    }
}
