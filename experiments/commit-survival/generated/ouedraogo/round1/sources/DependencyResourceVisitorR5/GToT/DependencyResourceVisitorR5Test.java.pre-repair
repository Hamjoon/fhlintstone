/*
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
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations.BindingStrength;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyResourceVisitorR5}.
 * <p>
 * The class under test is package private, therefore this test lives in the very same package. Only the
 * public surface ({@link DependencyResourceVisitorR5#DependencyResourceVisitorR5()} and
 * {@link DependencyResourceVisitorR5#visit(IBaseResource, IDependencyCollector)}) is called directly; all
 * private methods ({@code visitStructureDefinition}, {@code visitElementDefinition},
 * {@code visitElementDefinitionType}, {@code makeAbsoluteTypeReference}, {@code visitValueSet},
 * {@code visitValueSetComponents}, {@code visitCodeSystem}) are covered through the dispatched resource types.
 * </p>
 * <p>
 * Interfaces of the library under test are deliberately <b>not</b> mocked; hand written test doubles are used
 * instead. {@code Mockito} is used only for the foreign HAPI marker interface {@link IBaseResource}, for which
 * no constructible "unsupported" resource exists in the available API.
 * </p>
 */
public class DependencyResourceVisitorR5Test {

    /** Canonical URL used as base definition of a StructureDefinition. */
    private static final String BASE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/DomainResource";

    /** Canonical URL of a value set referenced by an ElementDefinition binding. */
    private static final String BINDING_VALUE_SET_URL = "http://example.org/ValueSet/NameUsage";

    /** Relative type reference which is resolved against the FHIR structure definition namespace. */
    private static final String RELATIVE_TYPE_CODE = "Reference";

    /** Absolute URL that {@link #RELATIVE_TYPE_CODE} is resolved to. */
    private static final String ABSOLUTE_REFERENCE_URL =
            "http://hl7.org/fhir/StructureDefinition/" + RELATIVE_TYPE_CODE;

    /** Another relative type reference. */
    private static final String OBSERVATION_TYPE_CODE = "Observation";

    /** Absolute URL of {@link #OBSERVATION_TYPE_CODE}. */
    private static final String OBSERVATION_URL = "http://hl7.org/fhir/StructureDefinition/" + OBSERVATION_TYPE_CODE;

    /** Type reference which is already absolute and therefore kept unchanged. */
    private static final String ABSOLUTE_TYPE_CODE_URL = "http://example.org/StructureDefinition/CustomElement";

    /** Profile applied to an element type. */
    private static final String TYPE_PROFILE_URL = "http://example.org/StructureDefinition/MyProfile";

    /** Target profile of a Reference type. */
    private static final String TYPE_TARGET_PROFILE_URL = "http://example.org/StructureDefinition/MyTargetProfile";

    /** Type references which are silently skipped by the visitor. */
    private static final String[] IGNORED_TYPE_CODES = {"string", "boolean", "integer",
            "http://hl7.org/fhirpath/System.String"};

    /** Code system included by a ValueSet compose component. */
    private static final String COMPOSE_SYSTEM_URL = "http://terminology.hl7.org/CodeSystem/administration-of-system1";

    /** Nested value set of a ValueSet compose include. */
    private static final String COMPOSE_VALUE_SET_URL = "http://example.org/ValueSet/Nested";

    /** Code system of an excluded compose component. */
    private static final String EXCLUDE_SYSTEM_URL = "http://terminology.hl7.org/CodeSystem/excluded-system";

    /** Code system a CodeSystem supplements. */
    private static final String SUPPLEMENTS_URL = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    /** Type reference which cannot be parsed as a URI (illegal characters). */
    private static final String INVALID_TYPE_REFERENCE = "invalid type reference";

    // ------------------------------------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesVisitorForInterface() {
        final DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();

        assertNotNull("The visitor must be instantiated", visitor);
        assertTrue("The visitor must implement IDependencyResourceVisitor",
                visitor instanceof IDependencyResourceVisitor);
    }

    @Test
    public void testVisitorsAreStatelessAndProduceIdenticalResults() throws DependencyException {
        final IDependencyResourceVisitor firstVisitor = new DependencyResourceVisitorR5();
        final IDependencyResourceVisitor secondVisitor = new DependencyResourceVisitorR5();
        final StructureDefinition structureDefinition = newStructureDefinition(
                newElementDefinitionWithTypeCode("My-Thing.element", RELATIVE_TYPE_CODE));

        final RecordingDependencyCollector firstCollector = new RecordingDependencyCollector();
        final RecordingDependencyCollector secondCollector = new RecordingDependencyCollector();

        firstVisitor.visit(structureDefinition, firstCollector);
        secondVisitor.visit(structureDefinition, secondCollector);

        assertEquals("Two visitors must behave identically",
                firstCollector.getDependencies(), secondCollector.getDependencies());
    }

    // ------------------------------------------------------------------------------------------------
    // visit(...) - StructureDefinition
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testVisitCollectsBaseDefinitionOfStructureDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertEquals(1, collector.size());
        assertEquals(IDependency.Origin.BASE_DEFINITION, collector.originOf(BASE_DEFINITION_URL));
    }

    @Test
    public void testVisitIgnoresStructureDefinitionWithoutDependencies() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertTrue("A structure definition without base definition, differential and snapshot "
                        + "must not produce dependencies", collector.isEmpty());
    }

    @Test
    public void testVisitCollectsBindingValueSetOfDifferentialElement() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.boundElement");
        elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);
        elementDefinition.getBinding().setValueSet(BINDING_VALUE_SET_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertEquals(1, collector.size());
        assertEquals(IDependency.Origin.BINDING_VALUE_SET, collector.originOf(BINDING_VALUE_SET_URL));
    }

    @Test
    public void testVisitCollectsTypeCodeProfileAndTargetProfile() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.referenceElement");
        final ElementDefinition.TypeRefComponent typeRefComponent = elementDefinition.getTypeFirstRep();
        typeRefComponent.setCode(RELATIVE_TYPE_CODE);
        typeRefComponent.addProfile(TYPE_PROFILE_URL);
        typeRefComponent.addTargetProfile(TYPE_TARGET_PROFILE_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertEquals(3, collector.size());
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_REFERENCE_URL));
        assertEquals(IDependency.Origin.TYPE_PROFILE, collector.originOf(TYPE_PROFILE_URL));
        assertEquals(IDependency.Origin.TYPE_TARGET_PROFILE, collector.originOf(TYPE_TARGET_PROFILE_URL));
    }

    @Test
    public void testVisitResolvesRelativeTypeCodeToAbsoluteUrl() throws DependencyException {
        final ElementDefinition elementDefinition =
                newElementDefinitionWithTypeCode("My-Thing.element", RELATIVE_TYPE_CODE);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertEquals(1, collector.size());
        assertEquals("A relative type reference must be made absolute",
                ABSOLUTE_REFERENCE_URL, collector.getDependencies().get(0));
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_REFERENCE_URL));
    }

    @Test
    public void testVisitKeepsAbsoluteTypeCodeUnchanged() throws DependencyException {
        final ElementDefinition elementDefinition =
                newElementDefinitionWithTypeCode("My-Thing.element", ABSOLUTE_TYPE_CODE_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertEquals(1, collector.size());
        assertEquals(ABSOLUTE_TYPE_CODE_URL, collector.getDependencies().get(0));
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_TYPE_CODE_URL));
    }

    @Test
    public void testVisitIgnoresPrimitiveAndFhirPathTypes() throws DependencyException {
        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        final DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();

        for (final String ignoredTypeCode : IGNORED_TYPE_CODES) {
            visitor.visit(newStructureDefinition(
                    newElementDefinitionWithTypeCode("My-Thing.element", ignoredTypeCode)), collector);
        }

        assertTrue("Primitive and FHIRPath types must not be collected, but got "
                + collector.getDependencies(), collector.isEmpty());
    }

    @Test
    public void testVisitIgnoresElementDefinitionWithoutTypeCode() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.untypedElement");
        final ElementDefinition.TypeRefComponent typeRefComponent = elementDefinition.getTypeFirstRep();
        assertNotNull("getTypeFirstRep() must create the type component", typeRefComponent);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertTrue("A type component without code must only be reported, not collected",
                collector.isEmpty());
    }

    @Test
    public void testVisitIgnoresBindingWithoutStrength() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.boundElement");
        elementDefinition.getBinding().setValueSet(BINDING_VALUE_SET_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertTrue("A binding without strength must be ignored", collector.isEmpty());
    }

    @Test
    public void testVisitIgnoresExampleBinding() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.boundElement");
        elementDefinition.getBinding().setStrength(BindingStrength.EXAMPLE);
        elementDefinition.getBinding().setValueSet(BINDING_VALUE_SET_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertTrue("An example binding must be ignored", collector.isEmpty());
    }

    @Test
    public void testVisitIgnoresBindingWithoutValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.boundElement");
        elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);

        assertTrue("A binding without value set must only be reported, not collected",
                collector.isEmpty());
    }

    @Test
    public void testVisitCollectsSnapshotElements() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");
        structureDefinition.getSnapshot().getElement()
                .add(newElementDefinitionWithTypeCode("My-Thing.element", OBSERVATION_TYPE_CODE));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertEquals(1, collector.size());
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(OBSERVATION_URL));
    }

    @Test
    public void testVisitCollectsDifferentialAndSnapshotElements() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");
        structureDefinition.getDifferential().getElement()
                .add(newElementDefinitionWithTypeCode("My-Thing.differential", RELATIVE_TYPE_CODE));
        structureDefinition.getSnapshot().getElement()
                .add(newElementDefinitionWithTypeCode("My-Thing.snapshot", OBSERVATION_TYPE_CODE));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertEquals("Both differential and snapshot must be visited", 2, collector.size());
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_REFERENCE_URL));
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(OBSERVATION_URL));
    }

    @Test
    public void testVisitCollectsCompleteDependencySetOfStructureDefinition() throws DependencyException {
        final ElementDefinition boundElement = newElementDefinition("My-Thing.bound");
        boundElement.getBinding().setStrength(BindingStrength.REQUIRED);
        boundElement.getBinding().setValueSet(BINDING_VALUE_SET_URL);

        final ElementDefinition referencedElement = newElementDefinition("My-Thing.reference");
        referencedElement.getTypeFirstRep().setCode(RELATIVE_TYPE_CODE);
        referencedElement.getTypeFirstRep().addTargetProfile(TYPE_TARGET_PROFILE_URL);

        final StructureDefinition structureDefinition = newStructureDefinition(boundElement, referencedElement);
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertEquals(4, collector.size());
        assertEquals(IDependency.Origin.BASE_DEFINITION, collector.originOf(BASE_DEFINITION_URL));
        assertEquals(IDependency.Origin.BINDING_VALUE_SET, collector.originOf(BINDING_VALUE_SET_URL));
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_REFERENCE_URL));
        assertEquals(IDependency.Origin.TYPE_TARGET_PROFILE, collector.originOf(TYPE_TARGET_PROFILE_URL));
    }

    // ------------------------------------------------------------------------------------------------
    // visit(...) - ValueSet
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testVisitCollectsValueSetComposeInclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("My-ValueSet");
        final ValueSet.ConceptSetComponent include = valueSet.getCompose().addInclude();
        include.setSystem(COMPOSE_SYSTEM_URL);
        include.addValueSet(COMPOSE_VALUE_SET_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertEquals(2, collector.size());
        assertEquals(IDependency.Origin.COMPOSE_CODE_SYSTEM, collector.originOf(COMPOSE_SYSTEM_URL));
        assertEquals(IDependency.Origin.COMPOSE_VALUE_SET, collector.originOf(COMPOSE_VALUE_SET_URL));
    }

    @Test
    public void testVisitCollectsValueSetComposeExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("My-ValueSet");
        valueSet.getCompose().addInclude().setSystem(COMPOSE_SYSTEM_URL);
        valueSet.getCompose().addExclude().setSystem(EXCLUDE_SYSTEM_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertEquals(2, collector.size());
        assertEquals(IDependency.Origin.COMPOSE_CODE_SYSTEM, collector.originOf(COMPOSE_SYSTEM_URL));
        assertEquals(IDependency.Origin.COMPOSE_CODE_SYSTEM, collector.originOf(EXCLUDE_SYSTEM_URL));
    }

    @Test
    public void testVisitIgnoresValueSetWithoutComposeContent() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("My-ValueSet");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertTrue("A value set without compose includes/excludes must not produce dependencies",
                collector.isEmpty());
    }

    // ------------------------------------------------------------------------------------------------
    // visit(...) - CodeSystem
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testVisitCollectsCodeSystemSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("my-code-system");
        codeSystem.setSupplements(SUPPLEMENTS_URL);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(codeSystem, collector);

        assertEquals(1, collector.size());
        assertEquals(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS, collector.originOf(SUPPLEMENTS_URL));
    }

    @Test
    public void testVisitIgnoresCodeSystemWithoutSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("my-code-system");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(codeSystem, collector);

        assertTrue("A code system without supplements must not produce dependencies", collector.isEmpty());
    }

    // ------------------------------------------------------------------------------------------------
    // visit(...) - unsupported resource types
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testVisitIgnoresUnknownResourceType() throws DependencyException {
        final IBaseResource unknownResource = Mockito.mock(IBaseResource.class);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        new DependencyResourceVisitorR5().visit(unknownResource, collector);

        assertTrue("An unknown resource implementation must only be reported, not collected",
                collector.isEmpty());
    }

    // ------------------------------------------------------------------------------------------------
    // Exception handling
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testVisitThrowsDependencyExceptionForInvalidTypeCode() throws DependencyException {
        final ElementDefinition elementDefinition =
                newElementDefinitionWithTypeCode("My-Thing.invalidElement", INVALID_TYPE_REFERENCE);

        try {
            new DependencyResourceVisitorR5()
                    .visit(newStructureDefinition(elementDefinition), new RecordingDependencyCollector());
            fail("A DependencyException must be raised for the unparseable type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
            assertThat(e.getMessage(), containsString(INVALID_TYPE_REFERENCE));
            assertTrue("The URISyntaxException must be preserved as cause",
                    e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void testVisitKeepsCollectedDependenciesWhenTargetProfileIsInvalid() throws DependencyException {
        final ElementDefinition elementDefinition = newElementDefinition("My-Thing.invalidTargetElement");
        elementDefinition.getTypeFirstRep().setCode(RELATIVE_TYPE_CODE);
        elementDefinition.getTypeFirstRep().addTargetProfile(INVALID_TYPE_REFERENCE);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        try {
            new DependencyResourceVisitorR5().visit(newStructureDefinition(elementDefinition), collector);
            fail("A DependencyException must be raised for the unparseable target profile");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
        }

        assertEquals("The valid type code must have been collected before the failure",
                1, collector.size());
        assertEquals(IDependency.Origin.TYPE_CODE, collector.originOf(ABSOLUTE_REFERENCE_URL));
    }

    @Test
    public void testVisitPropagatesDependencyExceptionOfCollector() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);

        try {
            new DependencyResourceVisitorR5().visit(structureDefinition, new ThrowingDependencyCollector());
            fail("The DependencyException raised by the collector must not be swallowed");
        } catch (final DependencyException e) {
            assertEquals(ThrowingDependencyCollector.FAILURE_MESSAGE, e.getMessage());
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Fixture builders
    // ------------------------------------------------------------------------------------------------

    private static ElementDefinition newElementDefinition(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    private static ElementDefinition newElementDefinitionWithTypeCode(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = newElementDefinition(id);
        elementDefinition.getTypeFirstRep().setCode(typeCode);
        return elementDefinition;
    }

    private static StructureDefinition newStructureDefinition(final ElementDefinition... differentialElements) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-StructureDefinition");
        for (final ElementDefinition differentialElement : differentialElements) {
            structureDefinition.getDifferential().getElement().add(differentialElement);
        }
        return structureDefinition;
    }

    // ------------------------------------------------------------------------------------------------
    // Test doubles (hand written, no mocks of library interfaces)
    // ------------------------------------------------------------------------------------------------

    /** Records every dependency handed to the visitor's collector. */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();
        private final Map<String, IDependency.Origin> collectedByDependency = new LinkedHashMap<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            dependencies.add(dependency);
            origins.add(origin);
            collectedByDependency.put(dependency, origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            collect(dependency, origin);
        }

        private boolean isEmpty() {
            return dependencies.isEmpty();
        }

        private int size() {
            return dependencies.size();
        }

        private List<String> getDependencies() {
            return dependencies;
        }

        private List<IDependency.Origin> getOrigins() {
            return origins;
        }

        private IDependency.Origin originOf(final String dependency) {
            return collectedByDependency.get(dependency);
        }
    }

    /** Collector which refuses every dependency. */
    private static final class ThrowingDependencyCollector implements IDependencyCollector {

        private static final String FAILURE_MESSAGE = "collector refused the dependency";

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            throw new DependencyException(FAILURE_MESSAGE);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            throw new DependencyException(FAILURE_MESSAGE);
        }
    }
}
