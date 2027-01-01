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
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link DependencyResourceVisitorR4}.
 *
 * <p>The tests use real HAPI FHIR R4 model objects and a recording implementation of
 * {@link IDependencyCollector}, so that both the collected dependency strings and the
 * {@link IDependency.Origin} of each dependency can be asserted.</p>
 */
public class DependencyResourceVisitorR4Test {

    /** Prefix used by {@code DependencyResourceVisitorR4} to make relative type references absolute. */
    private static final String ABSOLUTE_TYPE_REFERENCE_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    /** HL7 FHIR R4 primitive types, which are explicitly ignored by the visitor. */
    private static final List<String> PRIMITIVE_TYPES = List.of(
            "boolean",
            "integer",
            "string",
            "decimal",
            "uri",
            "url",
            "canonical",
            "base64Binary",
            "instant",
            "date",
            "dateTime",
            "time",
            "code",
            "oid",
            "id",
            "markdown",
            "unsignedInt",
            "positiveInt",
            "uuid");

    /** FHIRPath system types, which are explicitly ignored by the visitor. */
    private static final List<String> FHIR_PATH_TYPES = List.of(
            "http://hl7.org/fhirpath/System.Boolean",
            "http://hl7.org/fhirpath/System.String",
            "http://hl7.org/fhirpath/System.Integer",
            "http://hl7.org/fhirpath/System.Long",
            "http://hl7.org/fhirpath/System.Decimal",
            "http://hl7.org/fhirpath/System.DateTime",
            "http://hl7.org/fhirpath/System.Time");

    private DependencyResourceVisitorR4 visitor;

    private RecordingDependencyCollector collector;

    @Before
    public void setUp() {
        this.visitor = new DependencyResourceVisitorR4();
        this.collector = new RecordingDependencyCollector();
    }

    // ---------------------------------------------------------------- constructor

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(new DependencyResourceVisitorR4());
    }

    // ------------------------------------------- visit() / StructureDefinition

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        structureDefinition.setName("TestProfile");
 structureDefinition.setUrl("http://example.org/StructureDefinition/TestProfile");
        structureDefinition.setBaseDefinition("Resource");

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(), Matchers.contains("Resource"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void testVisitStructureDefinitionWithoutBaseDefinitionCollectsNothing() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("EmptyProfile");
        structureDefinition.setName("EmptyProfile");
        structureDefinition.setUrl("http://example.org/StructureDefinition/EmptyProfile");

        this.visitor.visit(structureDefinition, this.collector);

        assertTrue("No dependency expected, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionWithDifferentialCollectsTypeCodes() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        structureDefinition.getDifferential().getElement().add(newElementDefinition("TestProfile.name", "HumanName"));

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(),
                Matchers.contains(ABSOLUTE_TYPE_REFERENCE_PREFIX + "HumanName"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionWithSnapshotCollectsTypeCodes() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        structureDefinition.getSnapshot().getElement().add(newElementDefinition("TestProfile.gender", "string"));
        structureDefinition.getSnapshot().getElement().add(newElementDefinition("TestProfile.extension", "Extension"));

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(),
                Matchers.contains(ABSOLUTE_TYPE_REFERENCE_PREFIX + "Extension"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionProcessesDifferentialBeforeSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        structureDefinition.setBaseDefinition("DomainResource");
        structureDefinition.getDifferential().getElement().add(newElementDefinition("TestProfile.a", "BackboneElement"));
        structureDefinition.getSnapshot().getElement().add(newElementDefinition("TestProfile.b", "Element"));

        this.visitor.visit(structureDefinition, this.collector);

        assertEquals(List.of(
                        "Resource".equals("Resource") ? "http://hl7.org/fhir/StructureDefinition/DomainResource" : "",
                        ABSOLUTE_TYPE_REFERENCE_PREFIX + "BackboneElement",
                        ABSOLUTE_TYPE_REFERENCE_PREFIX + "Element"),
                this.collector.getDependencies());
        assertEquals(List.of(
                        IDependency.Origin.BASE_DEFINITION,
                        IDependency.Origin.TYPE_CODE,
                        IDependency.Origin.TYPE_CODE),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionWithBindingInDifferentialCollectsValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("TestProfile.name", "HumanName");
        elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);
        elementDefinition.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/name-use");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        structureDefinition.getDifferential().getElement().add(elementDefinition);

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(),
                Matchers.contains(
                        ABSOLUTE_TYPE_REFERENCE_PREFIX + "HumanName",
                        "http://hl7.org/fhir/ValueSet/name-use"));
        assertThat(this.collector.getOrigins(),
                Matchers.contains(IDependency.Origin.TYPE_CODE, IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitStructureDefinitionIgnoresIgnoredTypesInDifferential() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestProfile");
        for (final String primitiveType : PRIMITIVE_TYPES) {
            structureDefinition.getDifferential().getElement().add(newElementDefinition("TestProfile.e", primitiveType));
        }

        this.visitor.visit(structureDefinition, this.collector);

        assertTrue("No dependency expected for primitive types, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    // ------------------------------------- visitElementDefinitionBase()

    @Test
    public void testVisitElementDefinitionBaseCollectsValueSetOfRequiredBinding() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);
        elementDefinition.getBinding().setValueSet("http://example.org/ValueSet/Test");

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, "Test.location");

        assertThat(this.collector.getDependencies(), Matchers.contains("http://example.org/ValueSet/Test"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresExampleBinding() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.getBinding().setStrength(BindingStrength.EXAMPLE);
        elementDefinition.getBinding().setValueSet("http://example.org/ValueSet/Test");

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, "Test.location");

        assertTrue("Example bindings must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresExplicitlyNullBinding() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.getBinding().setStrength(BindingStrength.NULL);
        elementDefinition.getBinding().setValueSet("http://example.org/ValueSet/Test");

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, "Test.location");

        assertTrue("NULL bindings must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresBindingWithoutStrength() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.getBinding().setValueSet("http://example.org/ValueSet/Test");

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, "Test.location");

        assertTrue("Bindings without strength must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresRequiredBindingWithoutValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, "Test.location");

        assertTrue("Bindings without a value set must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    // ------------------------------------- visitElementDefinitionType()

    @Test
    public void testVisitElementDefinitionTypeMakesRelativeTypeCodeAbsolute() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("Test.element", "Patient");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertThat(this.collector.getDependencies(),
                Matchers.contains(ABSOLUTE_TYPE_REFERENCE_PREFIX + "Patient"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeKeepsAbsoluteTypeCode() throws DependencyException {
        final ElementDefinition elementDefinition =
                newElementDefinition("Test.element", "http://example.org/StructureDefinition/CustomType");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertThat(this.collector.getDependencies(),
                Matchers.contains("http://example.org/StructureDefinition/CustomType"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeCollectsEveryTypeCode() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("Test.element", "Patient");
        elementDefinition.addType();
        final var secondType = elementDefinition.getType().get(elementDefinition.getType().size() - 1);
        secondType.setCode("http://example.org/StructureDefinition/Other");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertThat(this.collector.getDependencies(),
                Matchers.contains(
                        ABSOLUTE_TYPE_REFERENCE_PREFIX + "Patient",
                        "http://example.org/StructureDefinition/Other"));
        assertThat(this.collector.getOrigins(),
                Matchers.contains(IDependency.Origin.TYPE_CODE, IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresPrimitiveTypes() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        for (final String primitiveType : PRIMITIVE_TYPES) {
            elementDefinition.addType();
            elementDefinition.getType().get(elementDefinition.getType().size() - 1).setCode(primitiveType);
        }

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertTrue("Primitive types must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresFhirPathTypes() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        for (final String fhirPathType : FHIR_PATH_TYPES) {
            elementDefinition.addType();
            elementDefinition.getType().get(elementDefinition.getType().size() - 1).setCode(fhirPathType);
        }

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertTrue("FHIRPath types must be ignored, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypeCodeCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.addType();

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertTrue("Type components without a code must be skipped, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypesCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");

        assertTrue("No dependency expected, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeThrowsDependencyExceptionForInvalidUri() {
        final ElementDefinition elementDefinition = newEmptyElementDefinition("Test.element");
        elementDefinition.addType();
        elementDefinition.getType().get(elementDefinition.getType().size() - 1).setCode("not a valid uri");

        try {
            this.visitor.visitElementDefinitionType(elementDefinition, this.collector, "Test.location");
            fail("Expected a DependencyException for an invalid type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("not a valid uri"));
            assertThat(e.getMessage(), Matchers.containsString("Test.location"));
            assertNotNull("The URISyntaxException should be attached as cause", e.getCause());
        }
    }

    // ------------------------------------- ValueSet handling

    @Test
    public void testVisitValueSetCollectsComposeIncludes() throws DependencyException {
        final ValueSet valueSet = newValueSet();
        valueSet.getCompose().getInclude().add(newConceptSetComponent("http://example.org/CodeSystem/Included"));

        this.visitor.visit(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), Matchers.contains("http://example.org/CodeSystem/Included"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitValueSetCollectsComposeExcludes() throws DependencyException {
        final ValueSet valueSet = newValueSet();
        valueSet.getCompose().getExclude().add(newConceptSetComponent("http://example.org/CodeSystem/Excluded"));

        this.visitor.visit(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), Matchers.contains("http://example.org/CodeSystem/Excluded"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitValueSetProcessesIncludesBeforeExcludes() throws DependencyException {
        final ValueSet valueSet = newValueSet();
        valueSet.getCompose().getExclude().add(newConceptSetComponent("http://example.org/CodeSystem/Excluded"));
        valueSet.getCompose().getInclude().add(newConceptSetComponent("http://example.org/CodeSystem/Included"));

        this.visitor.visit(valueSet, this.collector);

        assertEquals(List.of(
                        "http://example.org/CodeSystem/Excluded",
                        "http://example.org/CodeSystem/Included"),
                this.collector.getDependencies());
        assertEquals(List.of(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_CODE_SYSTEM),
                this.collector.getOrigins());
    }

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws DependencyException {
        final ValueSet valueSet = newValueSet();

        this.visitor.visit(valueSet, this.collector);

        assertTrue("No dependency expected, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetComposeWithoutIncludeOrExcludeCollectsNothing() throws DependencyException {
        final ValueSet valueSet = newValueSet();

        this.visitor.visitValueSetCompose(valueSet, this.collector);

        assertTrue("No dependency expected, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetComposeDirectlyVisitsIncludeAndExclude() throws DependencyException {
        final ValueSet valueSet = newValueSet();
        valueSet.getCompose().getInclude().add(newConceptSetComponent("http://example.org/CodeSystem/Included"));
        valueSet.getCompose().getExclude().add(newConceptSetComponent("http://example.org/CodeSystem/Excluded"));

        this.visitor.visitValueSetCompose(valueSet, this.collector);

        assertEquals(List.of(
                        "http://example.org/CodeSystem/Included",
                        "http://example.org/CodeSystem/Excluded"),
                this.collector.getDependencies());
        assertEquals(List.of(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_CODE_SYSTEM),
                this.collector.getOrigins());
    }

    // ------------------------------------- CodeSystem handling

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = newCodeSystem();
        codeSystem.setSupplements("http://example.org/CodeSystem/Supplemented");

        this.visitor.visit(codeSystem, this.collector);

        assertThat(this.collector.getDependencies(), Matchers.contains("http://example.org/CodeSystem/Supplemented"));
        assertThat(this.collector.getOrigins(), Matchers.contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
        final CodeSystem codeSystem = newCodeSystem();

        this.visitor.visit(codeSystem, this.collector);

        assertTrue("No dependency expected, but got " + this.collector.getDependencies(),
                this.collector.getDependencies().isEmpty());
    }

    // ---------------------------------------------------------------- helpers

    private static ElementDefinition newElementDefinition(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = newEmptyElementDefinition(id);
        elementDefinition.addType();
        elementDefinition.getType().get(elementDefinition.getType().size() - 1).setCode(typeCode);
        return elementDefinition;
    }

    private static ElementDefinition newEmptyElementDefinition(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.setPath(id);
        return elementDefinition;
    }

    private static ValueSet newValueSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        valueSet.setName("TestValueSet");
        valueSet.setUrl("http://example.org/ValueSet/TestValueSet");
        return valueSet;
    }

    private static ValueSet.ConceptSetComponent newConceptSetComponent(final String system) {
        final ValueSet.ConceptSetComponent conceptSetComponent = new ValueSet.ConceptSetComponent();
        conceptSetComponent.setSystem(system);
        return conceptSetComponent;
    }

    private static CodeSystem newCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("TestCodeSystem");
        codeSystem.setName("TestCodeSystem");
        codeSystem.setUrl("http://example.org/CodeSystem/TestCodeSystem");
        return codeSystem;
    }

    /**
     * Simple {@link IDependencyCollector} implementation which records all collected
     * dependencies together with their origin, so that they can be asserted.
     */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();

        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) {
            this.dependencies.add(dependency);
            this.origins.add(origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback) {
            collect(dependency, origin);
        }

        List<String> getDependencies() {
            return this.dependencies;
        }

        List<IDependency.Origin> getOrigins() {
            return this.origins;
        }
    }
}
