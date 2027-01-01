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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyResourceVisitorR4B}.
 *
 * <p>The class under test is package private and exposes {@link IDependencyResourceVisitor#visit} as its
 * only public operation, therefore every private visitor method (structure definitions, element definitions,
 * element definition types, value sets, value set components, code systems and the URI resolution helper)
 * is exercised through {@code visit(...)}.
 *
 * <p>{@link IDependencyCollector} is an interface of this library and is therefore not mocked: a small
 * hand written test double records everything the visitor hands over.
 */
public class DependencyResourceVisitorR4BTest {

    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String PATIENT_URL = STRUCTURE_DEFINITION_PREFIX + "Patient";
    private static final String ENCOUNTER_URL = STRUCTURE_DEFINITION_PREFIX + "Encounter";

    private DependencyResourceVisitorR4B visitor;
    private RecordingCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4B();
        collector = new RecordingCollector();
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesUsableVisitor() {
        final IDependencyResourceVisitor visitorUnderTest = new DependencyResourceVisitorR4B();

        assertThat(visitorUnderTest, notNullValue());
    }

    // ------------------------------------------------------------------
    // visit(resource, collector) - dispatching
    // ------------------------------------------------------------------

    @Test
    public void visitDispatchesStructureDefinitionAndCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Patient");
        structureDefinition.setUrl("http://example.org/StructureDefinition/my-patient");
        structureDefinition.setBaseDefinition(PATIENT_URL);

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), contains(PATIENT_URL));
        assertThat(
                collector.originOf(PATIENT_URL),
                equalTo(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void visitCollectsNothingForStructureDefinitionWithoutDependencies() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("No-Dependencies");

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), empty());
    }

    @Test
    public void visitWarnsAboutUnsupportedResourceImplementation() throws DependencyException {
        // A resource that is neither StructureDefinition, ValueSet nor CodeSystem hits the default branch.
        final IBaseResource unsupportedResource = Mockito.mock(IBaseResource.class);

        visitor.visit(unsupportedResource, collector);

        assertThat(collector.dependencies(), empty());
    }

    @Test
    public void visitPropagatesDependencyExceptionThrownByCollector() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition(PATIENT_URL);

        try {
            visitor.visit(structureDefinition, new ThrowingCollector());
            fail("Expected the DependencyException of the collector to be propagated");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString(PATIENT_URL));
        }
    }

    @Test
    public void visitorCanBeReusedForSeveralResources() throws DependencyException {
        final StructureDefinition first =
                structureDefinitionWith(elementDefinitionWithTypeCode("Observation.subject", "Patient"));
        final StructureDefinition second =
                structureDefinitionWith(elementDefinitionWithTypeCode("Encounter.subject", "Patient"));
        final RecordingCollector firstCollector = new RecordingCollector();
        final RecordingCollector secondCollector = new RecordingCollector();

        visitor.visit(first, firstCollector);
        visitor.visit(second, secondCollector);

        assertThat(firstCollector.dependencies(), contains(PATIENT_URL));
        assertThat(secondCollector.dependencies(), contains(PATIENT_URL));
    }

    // ------------------------------------------------------------------
    // visitStructureDefinition(...)
    // ------------------------------------------------------------------

    @Test
    public void visitTraversesDifferentialAndSnapshotElements() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Observation-Laboratory");
        structureDefinition
                .getDifferential()
                .getElement()
                .add(elementDefinitionWithTypeCode("Observation.value[x]", "Observation.valueQuantity"));
        // "code" is a FHIR primitive type and is therefore ignored
        structureDefinition
                .getSnapshot()
                .getElement()
                .add(elementDefinitionWithTypeCode("Observation.status", "code"));

        visitor.visit(structureDefinition, collector);

        assertThat(
                collector.dependencies(),
                contains(STRUCTURE_DEFINITION_PREFIX + "Observation.valueQuantity"));
        assertThat(collector.size(), equalTo(1));
    }

    @Test
    public void visitCollectsAllDependenciesOfComplexStructureDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Encounter");
        structureDefinition.setBaseDefinition(ENCOUNTER_URL);

        final ElementDefinition statusElement = elementDefinition("Encounter.status");
        statusElement.getBinding().setStrength(BindingStrength.REQUIRED);
        statusElement.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/event-status");
        structureDefinition.getDifferential().getElement().add(statusElement);

        final ElementDefinition subjectElement = elementDefinition("Encounter.subject");
        final var subjectType = subjectElement.addType();
        subjectType.setCode("Reference");
        subjectType.addTargetProfile("Group");
        structureDefinition.getDifferential().getElement().add(subjectElement);

        visitor.visit(structureDefinition, collector);

        assertThat(
                collector.dependencies(),
                contains(
                        ENCOUNTER_URL,
                        "http://hl7.org/fhir/ValueSet/event-status",
                        STRUCTURE_DEFINITION_PREFIX + "Reference",
                        STRUCTURE_DEFINITION_PREFIX + "Group"));
    }

    // ------------------------------------------------------------------
    // visitElementDefinition(...) - bindings
    // ------------------------------------------------------------------

    @Test
    public void visitCollectsValueSetOfRequiredBinding() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.status");
        element.getBinding().setStrength(BindingStrength.REQUIRED);
        element.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/observation-status");

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(
                collector.dependencies(),
                contains("http://hl7.org/fhir/ValueSet/observation-status"));
        assertThat(
                collector.originOf("http://hl7.org/fhir/ValueSet/observation-status"),
                equalTo(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitIgnoresBindingWithoutStrength() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.status");
        element.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/observation-status");

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(collector.dependencies(), empty());
    }

    @Test
    public void visitIgnoresExampleBinding() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.status");
        element.getBinding().setStrength(BindingStrength.EXAMPLE);
        element.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/observation-status");

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(collector.dependencies(), empty());
    }

    @Test
    public void visitIgnoresRequiredBindingWithoutValueSet() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.status");
        element.getBinding().setStrength(BindingStrength.REQUIRED);

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(collector.dependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitElementDefinition(...) + visitElementDefinitionType(...)
    // ------------------------------------------------------------------

    @Test
    public void visitMakesRelativeTypeCodeAbsolute() throws DependencyException {
        visitor.visit(
                structureDefinitionWith(elementDefinitionWithTypeCode("Observation.subject", "Patient")),
                collector);

        assertThat(collector.dependencies(), contains(PATIENT_URL));
        assertThat(collector.originOf(PATIENT_URL), equalTo(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitKeepsAbsoluteTypeCodeUnchanged() throws DependencyException {
        final String customType = "http://example.org/StructureDefinition/Custom-Observation";

        visitor.visit(
                structureDefinitionWith(elementDefinitionWithTypeCode("Observation.subject", customType)),
                collector);

        assertThat(collector.dependencies(), contains(customType));
        assertThat(collector.originOf(customType), equalTo(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitIgnoresPrimitiveAndFhirPathTypes() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.value[x]");
        for (final String ignoredType :
                new String[] {
                    "boolean", "integer", "string", "decimal", "uri", "url", "canonical", "base64Binary",
                    "instant", "date", "dateTime", "time", "code", "oid", "id", "markdown", "unsignedInt",
                    "positiveInt", "uuid",
                    "http://hl7.org/fhirpath/System.Boolean", "http://hl7.org/fhirpath/System.String",
                    "http://hl7.org/fhirpath/System.Integer", "http://hl7.org/fhirpath/System.Long",
                    "http://hl7.org/fhirpath/System.Decimal", "http://hl7.org/fhirpath/System.DateTime",
                    "http://hl7.org/fhirpath/System.Time" }) {
            element.addType().setCode(ignoredType);
        }

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(collector.dependencies(), empty());
    }

    @Test
    public void visitCollectsTypeProfilesAndTargetProfiles() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.subject");
        final var type = element.addType();
        type.setCode("Reference");
        type.addProfile("http://hl7.org/fhir/StructureDefinition/CommonResource");
        type.addProfile("http://example.org/StructureDefinition/Local-Subject");
        type.addTargetProfile("http://hl7.org/fhir/StructureDefinition/Patient");
        type.addTargetProfile("http://hl7.org/fhir/StructureDefinition/Group");

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(
                collector.dependencies(),
                contains(
                        STRUCTURE_DEFINITION_PREFIX + "Reference",
                        "http://hl7.org/fhir/StructureDefinition/CommonResource",
                        "http://example.org/StructureDefinition/Local-Subject",
                        STRUCTURE_DEFINITION_PREFIX + "Patient",
                        STRUCTURE_DEFINITION_PREFIX + "Group"));
        assertThat(
                collector.origins(),
                contains(
                        IDependency.Origin.TYPE_CODE,
                        IDependency.Origin.TYPE_PROFILE,
                        IDependency.Origin.TYPE_PROFILE,
                        IDependency.Origin.TYPE_TARGET_PROFILE,
                        IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitCollectsProfilesEvenIfTypeCodeIsMissing() throws DependencyException {
        final ElementDefinition element = elementDefinition("Observation.subject");
        element.addType().addProfile("http://example.org/StructureDefinition/Restricted-Subject");

        visitor.visit(structureDefinitionWith(element), collector);

        assertThat(
                collector.dependencies(),
                contains("http://example.org/StructureDefinition/Restricted-Subject"));
        assertThat(
                collector.originOf("http://example.org/StructureDefinition/Restricted-Subject"),
                equalTo(IDependency.Origin.TYPE_PROFILE));
    }

    @Test
    public void visitThrowsDependencyExceptionForMalformedTypeReference() throws DependencyException {
        final StructureDefinition structureDefinition =
                structureDefinitionWith(elementDefinitionWithTypeCode("Observation.value[x]", "not a valid uri"));

        try {
            visitor.visit(structureDefinition, collector);
            fail("Expected a DependencyException for the malformed type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI not a valid uri"));
            assertThat(e.getCause(), instanceOf(URISyntaxException.class));
        }

        assertThat(collector.dependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitValueSet(...) + visitValueSetComponents(...)
    // ------------------------------------------------------------------

    @Test
    public void visitCollectsValueSetComposeIncludes() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ConceptSetComponent include = new ConceptSetComponent();
        include.setSystem("http://hl7.org/fhir/AdministrativeGender");
        include.addValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        valueSet.getCompose().getInclude().add(include);

        visitor.visit(valueSet, collector);

        assertThat(
                collector.dependencies(),
                contains(
                        "http://hl7.org/fhir/AdministrativeGender",
                        "http://hl7.org/fhir/ValueSet/administrative-gender"));
        assertThat(
                collector.originOf("http://hl7.org/fhir/AdministrativeGender"),
                equalTo(IDependency.Origin.COMPOSE_CODE_SYSTEM));
        assertThat(
                collector.originOf("http://hl7.org/fhir/ValueSet/administrative-gender"),
                equalTo(IDependency.Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void visitCollectsValueSetComposeExcludes() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ConceptSetComponent exclude = new ConceptSetComponent();
        exclude.setSystem("http://hl7.org/fhir/CodeSystem/deprecated-codes");
        valueSet.getCompose().getExclude().add(exclude);

        visitor.visit(valueSet, collector);

        assertThat(
                collector.dependencies(),
                contains("http://hl7.org/fhir/CodeSystem/deprecated-codes"));
        assertThat(
                collector.originOf("http://hl7.org/fhir/CodeSystem/deprecated-codes"),
                equalTo(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void visitIgnoresValueSetWithoutRelevantComposeContent() throws DependencyException {
        final ValueSet withoutCompose = new ValueSet();
        visitor.visit(withoutCompose, collector);
        assertThat(collector.dependencies(), empty());

        final ValueSet emptyComponent = new ValueSet();
        emptyComponent.getCompose().getInclude().add(new ConceptSetComponent());
        visitor.visit(emptyComponent, collector);
        assertThat(collector.dependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitCodeSystem(...)
    // ------------------------------------------------------------------

    @Test
    public void visitCollectsCodeSystemSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("my-code-system");
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/administrative-gender");

        visitor.visit(codeSystem, collector);

        assertThat(
                collector.dependencies(),
                contains("http://hl7.org/fhir/CodeSystem/administrative-gender"));
        assertThat(
                collector.originOf("http://hl7.org/fhir/CodeSystem/administrative-gender"),
                equalTo(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void visitIgnoresCodeSystemWithoutSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("standalone-code-system");

        visitor.visit(codeSystem, collector);

        assertThat(collector.dependencies(), empty());
    }

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    private static ElementDefinition elementDefinition(final String id) {
        final ElementDefinition element = new ElementDefinition();
        element.setId(id);
        return element;
    }

    private static ElementDefinition elementDefinitionWithTypeCode(final String id, final String... typeCodes) {
        final ElementDefinition element = elementDefinition(id);
        for (final String typeCode : typeCodes) {
            element.addType().setCode(typeCode);
        }
        return element;
    }

    private static StructureDefinition structureDefinitionWith(final ElementDefinition... elements) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Test-Profile");
        for (final ElementDefinition element : elements) {
            structureDefinition.getDifferential().getElement().add(element);
        }
        return structureDefinition;
    }

    /** Records every dependency handed to it instead of doing anything useful. */
    private static final class RecordingCollector implements IDependencyCollector {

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

        private List<String> dependencies() {
            return Collections.unmodifiableList(this.dependencies);
        }

        private List<IDependency.Origin> origins() {
            return Collections.unmodifiableList(this.origins);
        }

        private IDependency.Origin originOf(final String dependency) {
            final int index = this.dependencies.indexOf(dependency);
            return index < 0 ? null : this.origins.get(index);
        }

        private int size() {
            return this.dependencies.size();
        }
    }

    /** Always refuses to collect, used to verify exception propagation. */
    private static final class ThrowingCollector implements IDependencyCollector {

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            throw new DependencyException("Cannot collect " + dependency);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            throw new DependencyException("Cannot collect " + dependency);
        }
    }
}
