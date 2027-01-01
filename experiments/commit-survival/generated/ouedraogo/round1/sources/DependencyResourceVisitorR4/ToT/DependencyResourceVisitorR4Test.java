
/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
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

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;

/**
 * Tests for {@link DependencyResourceVisitorR4}.
 *
 * <p>The visitor itself is package private, therefore this test lives in the very same package. All collaborators
 * are real objects: the {@link IDependencyCollector} is implemented by a small recording stub instead of being
 * mocked, so that both the collected dependency <em>and</em> the order of the calls can be verified.</p>
 */
public class DependencyResourceVisitorR4Test {

    /** Prefix every relative FHIR type reference is made absolute with. */
    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    // ----------------------------------------------------------------------------------------------------------------------------------
    // test support
    // ----------------------------------------------------------------------------------------------------------------------------------

    /** Deterministic collector that records every collected dependency together with its origin. */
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
            fail("DependencyResourceVisitorR4 must never use the fallback overload, but tried to collect " + dependency);
        }

        private List<String> dependencies() {
            return Collections.unmodifiableList(this.dependencies);
        }

        private List<IDependency.Origin> origins() {
            return Collections.unmodifiableList(this.origins);
        }
    }

    private static ElementDefinition.TypeComponent type(final String code) {
        final var typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.setCode(code);
        return typeComponent;
    }

    private static ElementDefinition elementDefinition(
            final String id, final String path, final ElementDefinition.TypeComponent... types) {
        final var elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.setPath(path);
        if (types.length > 0) {
            elementDefinition.setType(List.of(types));
        }
        return elementDefinition;
    }

    private static ElementDefinition.Binding binding(
            final BindingStrength strength, final String valueSet) {
        final var binding = new ElementDefinition.Binding();
        if (strength != null) {
            binding.setStrength(strength);
        }
        if (valueSet != null) {
            binding.setValueSet(valueSet);
        }
        return binding;
    }

    private static StructureDefinition structureDefinition(final String id) {
        final var structureDefinition = new StructureDefinition();
        structureDefinition.setId(id);
        return structureDefinition;
    }

    private static void differential(final StructureDefinition structureDefinition,
            final ElementDefinition... elements) {
        final var differential = new StructureDefinition.Differential();
        differential.setElement(List.of(elements));
        structureDefinition.setDifferential(differential);
    }

    private static void snapshot(final StructureDefinition structureDefinition,
            final ElementDefinition... elements) {
        final var snapshot = new StructureDefinition.Snapshot();
        snapshot.setElement(List.of(elements));
        structureDefinition.setSnapshot(snapshot);
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visit() -- dispatch
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitCollectsBaseDefinitionOfStructureDefinition() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("MyObservation");
        structureDefinition.setBaseDefinition(STRUCTURE_DEFINITION_PREFIX + "DomainResource");

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.contains(STRUCTURE_DEFINITION_PREFIX + "DomainResource"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void visitCollectsNothingForBareStructureDefinition() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        visitor.visit(structureDefinition("NoDependencies"), collector);

        assertThat(collector.dependencies(), Matchers.empty());
        assertThat(collector.origins(), Matchers.empty());
    }

    @Test
    public void visitMakesRelativeTypeCodeOfDifferentialAbsolute() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("MyObservation");
        differential(structureDefinition,
                elementDefinition("MyObservation.status", "MyObservation.status", type("Observation")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(),
                Matchers.contains(STRUCTURE_DEFINITION_PREFIX + "Observation"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitMakesRelativeTypeCodeOfSnapshotAbsolute() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("MyObservation");
        snapshot(structureDefinition,
                elementDefinition("MyObservation.status", "MyObservation.status", type("Observation")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(),
                Matchers.contains(STRUCTURE_DEFINITION_PREFIX + "Observation"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitTraversesDifferentialAndSnapshot() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("MyObservation");
        differential(structureDefinition,
                elementDefinition("MyObservation.status", "MyObservation.status", type("Observation")));
        snapshot(structureDefinition,
                elementDefinition("MyObservation.subject", "MyObservation.subject", type("Condition")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                STRUCTURE_DEFINITION_PREFIX + "Observation",
                STRUCTURE_DEFINITION_PREFIX + "Condition"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitCollectsBindingBeforeTypeOfElementDefinition() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("MyObservation.status", "MyObservation.status", type("Observation"));
        element.setBinding(binding(BindingStrength.REQUIRED, "http://example.org/ValueSet/ObservationStatus"));

        final var structureDefinition = structureDefinition("MyObservation");
        differential(structureDefinition, element);

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                "http://example.org/ValueSet/ObservationStatus",
                STRUCTURE_DEFINITION_PREFIX + "Observation"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.BINDING_VALUE_SET,
                IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitCollectsNothingForElementDefinitionWithoutRelevantProperties() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("MyObservation");
        differential(structureDefinition, elementDefinition("MyObservation.note", "MyObservation.note"));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visit() -- ignored types / absolute references
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitIgnoresFhirPrimitiveTypes() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("Primitives");
        differential(structureDefinition,
                elementDefinition("Primitives.a", "Primitives.a", type("string")),
                elementDefinition("Primitives.b", "Primitives.b", type("integer")),
                elementDefinition("Primitives.c", "Primitives.c", type("boolean")),
                elementDefinition("Primitives.d", "Primitives.d", type("markdown")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitIgnoresFhirPathSystemTypesEvenThoughTheyAreAbsolute() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("FhirPath");
        differential(structureDefinition,
                elementDefinition("FhirPath.a", "FhirPath.a", type("http://hl7.org/fhirpath/System.String")),
                elementDefinition("FhirPath.b", "FhirPath.b", type("http://hl7.org/fhirpath/System.Boolean")),
                elementDefinition("FhirPath.c", "FhirPath.c", type("http://hl7.org/fhirpath/System.DateTime")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitKeepsAlreadyAbsoluteTypeReferencesUnchanged() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("Absolute");
        differential(structureDefinition, elementDefinition("Absolute.custom", "Absolute.custom",
                type("http://example.org/StructureDefinition/CustomThing")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(),
                Matchers.contains("http://example.org/StructureDefinition/CustomThing"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitorIsReusableAndStillIgnoresPrimitiveTypesOnSecondVisit() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var primitiveOnly = structureDefinition("PrimitiveOnly");
        differential(primitiveOnly, elementDefinition("PrimitiveOnly.a", "PrimitiveOnly.a", type("string")));
        visitor.visit(primitiveOnly, collector);

        final var withRealType = structureDefinition("WithRealType");
        differential(withRealType, elementDefinition("WithRealType.a", "WithRealType.a", type("Observation")));
        visitor.visit(withRealType, collector);

        assertThat(collector.dependencies(), Matchers.contains(STRUCTURE_DEFINITION_PREFIX + "Observation"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visit() -- profiles, target profiles, choice types
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitCollectsTypeCodeProfileAndTargetProfileInThatOrder() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var typeComponent = type("Reference");
        typeComponent.getProfile().add(new CanonicalType("http://example.org/StructureDefinition/MyProfile"));
        typeComponent.getTargetProfile().add(new CanonicalType("http://example.org/StructureDefinition/MyTarget"));

        final var structureDefinition = structureDefinition("Profiled");
        differential(structureDefinition,
                elementDefinition("Profiled.element", "Profiled.element", typeComponent));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                STRUCTURE_DEFINITION_PREFIX + "Reference",
                "http://example.org/StructureDefinition/MyProfile",
                "http://example.org/StructureDefinition/MyTarget"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitCollectsProfilesEvenWhenTypeCodeIsMissing() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.getProfile().add(new CanonicalType("http://example.org/StructureDefinition/NoCodeProfile"));

        final var structureDefinition = structureDefinition("NoCode");
        differential(structureDefinition,
                elementDefinition("NoCode.element", "NoCode.element", typeComponent));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(),
                Matchers.contains("http://example.org/StructureDefinition/NoCodeProfile"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_PROFILE));
    }

    @Test
    public void visitCollectsOnlyNonIgnoredTypesOfChoiceTypes() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var referenceType = type("Reference");
        referenceType.getTargetProfile().add(new CanonicalType(STRUCTURE_DEFINITION_PREFIX + "Patient"));

        final var structureDefinition = structureDefinition("Choices");
        differential(structureDefinition, elementDefinition("Choices.choice", "Choices.choice",
                type("string"), type("decimal"), referenceType));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                STRUCTURE_DEFINITION_PREFIX + "Reference",
                STRUCTURE_DEFINITION_PREFIX + "Patient"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visitElementDefinitionType(ElementDefinition, ...) -- direct invocation
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitElementDefinitionTypeCollectsEveryTypeComponent() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var observation = type("Observation");
        observation.getProfile().add(new CanonicalType("http://example.org/StructureDefinition/Acute"));

        final var reference = type("Reference");
        reference.getTargetProfile().add(new CanonicalType(STRUCTURE_DEFINITION_PREFIX + "Patient"));

        final var element = elementDefinition("Patient.encounter", "Patient.encounter",
                observation, type("string"), reference);

        visitor.visitElementDefinitionType(element, collector, "StructureDefinition[Patient].snapshot");

        assertThat(collector.dependencies(), Matchers.contains(
                STRUCTURE_DEFINITION_PREFIX + "Observation",
                "http://example.org/StructureDefinition/Acute",
                STRUCTURE_DEFINITION_PREFIX + "Reference",
                STRUCTURE_DEFINITION_PREFIX + "Patient"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitElementDefinitionTypeCollectsNothingWithoutTypeComponents() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.text", "Patient.text");

        visitor.visitElementDefinitionType(element, collector, "StructureDefinition[Patient].snapshot");

        assertThat(collector.dependencies(), Matchers.empty());
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visitElementDefinitionBase(...) -- direct invocation
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitElementDefinitionBaseCollectsRequiredBindingValueSet() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.gender", "Patient.gender");
        element.setBinding(binding(BindingStrength.REQUIRED,
                "http://terminology.hl7.org/ValueSet/administrative-gender"));

        visitor.visitElementDefinitionBase(element, collector,
                "StructureDefinition[Patient].snapshot/ElementDefinition[Patient.gender]");

        assertThat(collector.dependencies(),
                Matchers.contains("http://terminology.hl7.org/ValueSet/administrative-gender"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitElementDefinitionBaseIgnoresExampleBindings() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.gender", "Patient.gender");
        element.setBinding(binding(BindingStrength.EXAMPLE, "http://example.org/ValueSet/JustAnExample"));

        visitor.visitElementDefinitionBase(element, collector, "ExampleBinding");

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitElementDefinitionBaseIgnoresBindingWithoutStrength() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.active", "Patient.active");
        element.setBinding(binding(null, "http://example.org/ValueSet/NoStrength"));

        visitor.visitElementDefinitionBase(element, collector, "NoStrengthBinding");

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitElementDefinitionBaseIgnoresExplicitlyNullStrength() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.active", "Patient.active");
        element.setBinding(binding(BindingStrength.NULL, "http://example.org/ValueSet/NullStrength"));

        visitor.visitElementDefinitionBase(element, collector, "NullStrengthBinding");

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitElementDefinitionBaseIgnoresRequiredBindingWithoutValueSet() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var element = elementDefinition("Patient.status", "Patient.status");
        element.setBinding(binding(BindingStrength.REQUIRED, null));

        visitor.visitElementDefinitionBase(element, collector, "NoValueSetBinding");

        assertThat(collector.dependencies(), Matchers.empty());
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visitValueSetCompose(...) -- direct invocation
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitValueSetComposeCollectsIncludedSystemsAndValueSets() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var valueSet = new ValueSet();
        final var compose = new ValueSet.ValueSetComposeComponent();

        final var include = compose.addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        include.getValueSet().add(new CanonicalType("http://example.org/ValueSet/First"));
        include.getValueSet().add(new CanonicalType("http://example.org/ValueSet/Second"));

        valueSet.setCompose(compose);

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "http://example.org/ValueSet/First",
                "http://example.org/ValueSet/Second"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET,
                IDependency.Origin.COMPOSE_VALUE_SET));
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // visit() -- ValueSet, CodeSystem and unknown resources
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitCollectsValueSetComposeIncludesAndExcludesInOrder() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var valueSet = new ValueSet();
        final var compose = new ValueSet.ValueSetComposeComponent();

        final var include = compose.addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/administrative-gender");
        include.getValueSet().add(new CanonicalType("http://example.org/ValueSet/Gender"));

        final var exclude = compose.addExclude();
        exclude.setSystem("http://example.org/CodeSystem/Deprecated");

        valueSet.setCompose(compose);

        visitor.visit(valueSet, collector);

        assertThat(collector.dependencies(), Matchers.contains(
                "http://terminology.hl7.org/CodeSystem/administrative-gender",
                "http://example.org/ValueSet/Gender",
                "http://example.org/CodeSystem/Deprecated"));
        assertThat(collector.origins(), Matchers.contains(
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET,
                IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void visitCollectsNothingForValueSetWithoutCompose() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var valueSet = new ValueSet();
        valueSet.setName("EmptyValueSet");

        visitor.visit(valueSet, collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitCollectsNothingForValueSetComposeWithoutIncludeOrExclude() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var valueSet = new ValueSet();
        valueSet.setCompose(new ValueSet.ValueSetComposeComponent());

        visitor.visit(valueSet, collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitCollectsCodeSystemSupplements() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        visitor.visit(codeSystem, collector);

        assertThat(collector.dependencies(),
                Matchers.contains("http://terminology.hl7.org/CodeSystem/v3-ActCode"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void visitCollectsNothingForCodeSystemWithoutSupplements() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        visitor.visit(new CodeSystem(), collector);

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitIgnoresUnsupportedResourceImplementations() throws DependencyException {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var patient = new Patient();
        patient.addName().addFamily("Mustermann");

        visitor.visit(patient, collector);

        assertThat(collector.dependencies(), Matchers.empty());
        assertThat(collector.origins(), Matchers.empty());
    }

    // ----------------------------------------------------------------------------------------------------------------------------------
    // error scenarios
    // ----------------------------------------------------------------------------------------------------------------------------------

    @Test
    public void visitThrowsDependencyExceptionForUnparsableTypeReference() {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var structureDefinition = structureDefinition("Broken");
        differential(structureDefinition,
                elementDefinition("Broken.broken", "Broken.broken", type("My Invalid Type")));

        try {
            visitor.visit(structureDefinition, collector);
            fail("Expected a DependencyException for a type reference that is not a valid URI");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("My Invalid Type"));
            assertThat(e.getMessage(), Matchers.containsString("type.code"));
        }

        assertThat(collector.dependencies(), Matchers.empty());
    }

    @Test
    public void visitElementDefinitionTypeThrowsDependencyExceptionForUnparsableProfile() {
        final var visitor = new DependencyResourceVisitorR4();
        final var collector = new RecordingDependencyCollector();

        final var typeComponent = type("Reference");
        typeComponent.getProfile().add(new CanonicalType("also not a valid uri"));

        final var element = elementDefinition("Broken.reference", "Broken.reference", typeComponent);

        try {
            visitor.visitElementDefinitionType(element, collector, "StructureDefinition[Broken].snapshot");
            fail("Expected a DependencyException for a profile that is not a valid URI");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("also not a valid uri"));
            assertThat(e.getMessage(), Matchers.containsString("type.profile"));
        }

        // the valid type code of the same component was already collected before the failure
        assertThat(collector.dependencies(),
                Matchers.contains(STRUCTURE_DEFINITION_PREFIX + "Reference"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }
}

