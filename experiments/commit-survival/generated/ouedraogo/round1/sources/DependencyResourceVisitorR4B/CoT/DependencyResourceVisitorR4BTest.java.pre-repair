package de.fhlintstone.accessors.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CanonicalType;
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
 * Comprehensive JUnit 4 test suite for {@link DependencyResourceVisitorR4B}.
 *
 * <p>Public API under test:</p>
 * <ul>
 *   <li>{@code public DependencyResourceVisitorR4B()}</li>
 *   <li>{@code public void visit(IBaseResource resource, IDependencyCollector collector)
 *       throws DependencyException}</li>
 * </ul>
 *
 * <p>All private visitor methods ({@code visitStructureDefinition}, {@code visitElementDefinition},
 * {@code visitElementDefinitionType}, {@code visitValueSet}, {@code visitValueSetComponents},
 * {@code visitCodeSystem}, {@code makeAbsoluteTypeReference}) are covered indirectly through
 * {@link #visit(org.hl7.fhir.instance.model.api.IBaseResource, IDependencyCollector)}.</p>
 */
public class DependencyResourceVisitorR4BTest {

  private static final String ABSOLUTE_BASE_DEFINITION =
      "http://hl7.org/fhir/StructureDefinition/DomainResource";

  private DependencyResourceVisitorR4B visitor;
  private IDependencyCollector collector;

  @Before
  public void setUp() {
    visitor = new DependencyResourceVisitorR4B();
    collector = Mockito.mock(IDependencyCollector.class);
  }

  // ==========================================================================================
  // Test helpers
  // ==========================================================================================

  private static StructureDefinition newStructureDefinition(final String id) {
    final StructureDefinition structureDefinition = new StructureDefinition();
    structureDefinition.setId(id);
    return structureDefinition;
  }

  private static CanonicalType newCanonical(final String value) {
    final CanonicalType canonical = new CanonicalType();
    canonical.setValue(value);
    return canonical;
  }

  private static ConceptSetComponent newConceptSetComponent(final String system, final String... valueSets) {
    final ConceptSetComponent component = new ConceptSetComponent();
    if (system != null) {
      component.setSystem(system);
    }
    for (final String valueSet : valueSets) {
      component.getValueSet().add(newCanonical(valueSet));
    }
    return component;
  }

  // ==========================================================================================
  // 1. Basic tests of the public API
  // ==========================================================================================

  @Test
  public void constructorCreatesVisitorImplementingInterface() {
    final DependencyResourceVisitorR4B newVisitor = new DependencyResourceVisitorR4B();

    assertNotNull("new visitor must not be null", newVisitor);
    assertTrue("visitor must implement IDependencyResourceVisitor",
        newVisitor instanceof IDependencyResourceVisitor);
  }

  @Test
  public void visitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
    structureDefinition.setBaseDefinition(ABSOLUTE_BASE_DEFINITION);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector).collect(ABSOLUTE_BASE_DEFINITION, IDependency.Origin.BASE_DEFINITION);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitEmptyStructureDefinitionCollectsNothing() throws DependencyException {
    visitor.visit(newStructureDefinition("EmptyStructureDefinition"), collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitStructureDefinitionCollectsDifferentialAndSnapshotElementTypes() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("MyPatient");
    structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Patient");

    final ElementDefinition differentialElement = new ElementDefinition();
    final var differentialType = differentialElement.getTypeFirstRep();
    differentialType.setCode("Reference");
    differentialType.getProfile().add(newCanonical("http://example.org/StructureDefinition/SubjectProfile"));
    structureDefinition.getDifferential().addElement(differentialElement);

    final ElementDefinition snapshotElement = new ElementDefinition();
    final var snapshotType = snapshotElement.getTypeFirstRep();
    snapshotType.setCode("Reference");
    snapshotType.getTargetProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/Group"));
    structureDefinition.getSnapshot().addElement(snapshotElement);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Patient", IDependency.Origin.BASE_DEFINITION);
    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Reference", IDependency.Origin.TYPE_CODE);
    Mockito.verify(collector).collect("http://example.org/StructureDefinition/SubjectProfile",
        IDependency.Origin.TYPE_PROFILE);
    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Group", IDependency.Origin.TYPE_TARGET_PROFILE);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitValueSetCollectsComposeIncludeSystemAndValueSets() throws DependencyException {
    final ValueSet valueSet = new ValueSet();
    valueSet.getCompose().getInclude()
        .add(newConceptSetComponent("http://terminology.hl7.org/CodeSystem/administrative-gender",
            "http://hl7.org/fhir/ValueSet/administrative-gender"));

    visitor.visit(valueSet, collector);

    Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/administrative-gender",
        IDependency.Origin.COMPOSE_CODE_SYSTEM);
    Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/administrative-gender",
        IDependency.Origin.COMPOSE_VALUE_SET);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitValueSetCollectsComposeExcludeSystems() throws DependencyException {
    final ValueSet valueSet = new ValueSet();
    valueSet.getCompose().getExclude()
        .add(newConceptSetComponent("http://terminology.hl7.org/CodeSystem/expired-codes"));

    visitor.visit(valueSet, collector);

    Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/expired-codes",
        IDependency.Origin.COMPOSE_CODE_SYSTEM);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitValueSetWithoutComposeCollectsNothing() throws DependencyException {
    visitor.visit(new ValueSet(), collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitCodeSystemCollectsSupplements() throws DependencyException {
    final CodeSystem codeSystem = new CodeSystem();
    codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/administrative-gender");

    visitor.visit(codeSystem, collector);

    Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/administrative-gender",
        IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
    visitor.visit(new CodeSystem(), collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitUnsupportedResourceTypeCollectsNothing() throws DependencyException {
    final IBaseResource unsupportedResource = Mockito.mock(IBaseResource.class);

    visitor.visit(unsupportedResource, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void visitMixedResourcesAccumulatesAllDependencies() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("Mixed");
    structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Element");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);
    elementDefinition.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/names-use");
    elementDefinition.getTypeFirstRep().setCode("Coding");
    structureDefinition.getSnapshot().addElement(elementDefinition);

    final ValueSet valueSet = new ValueSet();
    valueSet.getCompose().getInclude().add(newConceptSetComponent("http://terminology.hl7.org/CodeSystem/v2-0001",
        "http://hl7.org/fhir/ValueSet/v2-0001"));

    final CodeSystem codeSystem = new CodeSystem();
    codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/administrative-gender");

    visitor.visit(structureDefinition, collector);
    visitor.visit(valueSet, collector);
    visitor.visit(codeSystem, collector);

    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Element", IDependency.Origin.BASE_DEFINITION);
    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/ValueSet/names-use", IDependency.Origin.BINDING_VALUE_SET);
    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Coding", IDependency.Origin.TYPE_CODE);
    Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/v2-0001",
        IDependency.Origin.COMPOSE_CODE_SYSTEM);
    Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/v2-0001",
        IDependency.Origin.COMPOSE_VALUE_SET);
    Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/administrative-gender",
        IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    Mockito.verifyNoMoreInteractions(collector);
  }

  // ==========================================================================================
  // 2. Edge cases and exception handling
  // ==========================================================================================

  @Test
  public void relativeBaseDefinitionIsCollectedVerbatim() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("RelativeBase");
    structureDefinition.setBaseDefinition("DomainResource");

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector).collect("DomainResource", IDependency.Origin.BASE_DEFINITION);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void primitiveTypeCodesAreIgnored() throws DependencyException {
    final String[] ignoredTypes = {"boolean", "integer", "string", "decimal", "uri", "url", "canonical",
        "base64Binary", "instant", "date", "dateTime", "time", "code", "oid", "id", "markdown", "unsignedInt",
        "positiveInt", "uuid"};

    for (final String ignoredType : ignoredTypes) {
      final IDependencyCollector localCollector = Mockito.mock(IDependencyCollector.class);
      final StructureDefinition structureDefinition = newStructureDefinition("PrimitiveTypes");
      final ElementDefinition elementDefinition = new ElementDefinition();
      elementDefinition.getTypeFirstRep().setCode(ignoredType);
      structureDefinition.getDifferential().addElement(elementDefinition);

      visitor.visit(structureDefinition, localCollector);

      Mockito.verifyNoMoreInteractions(localCollector);
    }
  }

  @Test
  public void fhirPathTypeCodesAreIgnored() throws DependencyException {
    final String[] ignoredFhirPathTypes = {"http://hl7.org/fhirpath/System.Boolean",
        "http://hl7.org/fhirpath/System.String", "http://hl7.org/fhirpath/System.Integer",
        "http://hl7.org/fhirpath/System.Long", "http://hl7.org/fhirpath/System.Decimal",
        "http://hl7.org/fhirpath/System.DateTime", "http://hl7.org/fhirpath/System.Time"};

    for (final String ignoredType : ignoredFhirPathTypes) {
      final IDependencyCollector localCollector = Mockito.mock(IDependencyCollector.class);
      final StructureDefinition structureDefinition = newStructureDefinition("FhirPathTypes");
      final ElementDefinition elementDefinition = new ElementDefinition();
      elementDefinition.getTypeFirstRep().setCode(ignoredType);
      structureDefinition.getSnapshot().addElement(elementDefinition);

      visitor.visit(structureDefinition, localCollector);

      Mockito.verifyNoMoreInteractions(localCollector);
    }
  }

  @Test
  public void absoluteTypeReferenceIsNotPrefixed() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("AbsoluteType");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getTypeFirstRep().setCode("http://example.org/StructureDefinition/Custom");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector)
        .collect("http://example.org/StructureDefinition/Custom", IDependency.Origin.TYPE_CODE);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void relativeTypeReferenceIsMadeAbsolute() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("RelativeType");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getTypeFirstRep().setCode("Patient");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Patient", IDependency.Origin.TYPE_CODE);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void multipleProfilesAndTargetProfilesAreAllCollected() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("ManyProfiles");
    final ElementDefinition elementDefinition = new ElementDefinition();
    final var type = elementDefinition.getTypeFirstRep();
    type.setCode("Reference");
    type.getProfile().add(newCanonical("http://example.org/StructureDefinition/ProfileA"));
    type.getProfile().add(newCanonical("http://example.org/StructureDefinition/ProfileB"));
    type.getTargetProfile().add(newCanonical("http://example.org/StructureDefinition/TargetA"));
    structureDefinition.getSnapshot().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Reference", IDependency.Origin.TYPE_CODE);
    Mockito.verify(collector)
        .collect("http://example.org/StructureDefinition/ProfileA", IDependency.Origin.TYPE_PROFILE);
    Mockito.verify(collector)
        .collect("http://example.org/StructureDefinition/ProfileB", IDependency.Origin.TYPE_PROFILE);
    Mockito.verify(collector)
        .collect("http://example.org/StructureDefinition/TargetA", IDependency.Origin.TYPE_TARGET_PROFILE);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void memoizedIgnoredTypesStayStableOverRepeatedVisits() throws DependencyException {
    final ElementDefinition primitiveElement = new ElementDefinition();
    primitiveElement.getTypeFirstRep().setCode("integer");
    final StructureDefinition first = newStructureDefinition("First");
    first.getDifferential().addElement(primitiveElement);
    visitor.visit(first, collector);
    Mockito.verifyNoMoreInteractions(collector);

    final ElementDefinition customElement = new ElementDefinition();
    customElement.getTypeFirstRep().setCode("Observation");
    final StructureDefinition second = newStructureDefinition("Second");
    second.getSnapshot().addElement(customElement);
    visitor.visit(second, collector);

    Mockito.verify(collector)
        .collect("http://hl7.org/fhir/StructureDefinition/Observation", IDependency.Origin.TYPE_CODE);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void requiredBindingWithValueSetIsCollected() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("BoundElement");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getBinding().setStrength(BindingStrength.REQUIRED);
    elementDefinition.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/administrative-gender",
        IDependency.Origin.BINDING_VALUE_SET);
    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void exampleBindingIsIgnored() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("ExampleBinding");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getBinding().setStrength(BindingStrength.EXAMPLE);
    elementDefinition.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/example-only");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void missingBindingStrengthIsIgnored() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("NoStrength");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getBinding().setValueSet("http://hl7.org/fhir/ValueSet/no-strength");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void bindingWithoutValueSetIsIgnored() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("NoValueSet");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getBinding().setStrength(BindingStrength.required());
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void elementDefinitionCodeIsNotCollected() throws DependencyException {
    final StructureDefinition structureDefinition = newStructureDefinition("CodedElement");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.setCode("subject");
    structureDefinition.getDifferential().addElement(elementDefinition);

    visitor.visit(structureDefinition, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void composeComponentWithoutSystemOrValueSetIsIgnored() throws DependencyException {
    final ValueSet valueSet = new ValueSet();
    valueSet.getCompose().getInclude().add(newConceptSetComponent(null));

    visitor.visit(valueSet, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void emptyComposeElementCollectsNothing() throws DependencyException {
    final ValueSet valueSet = new ValueSet();
    assertNotNull("compose element must be created lazily", valueSet.getCompose());

    visitor.visit(valueSet, collector);

    Mockito.verifyNoMoreInteractions(collector);
  }

  @Test
  public void invalidTypeCodeThrowsDependencyException() {
    final StructureDefinition structureDefinition = newStructureDefinition("InvalidType");
    final ElementDefinition elementDefinition = new ElementDefinition();
    elementDefinition.getTypeFirstRep().setCode("Patient Profile");
    structureDefinition.getDifferential().addElement(elementDefinition);

    try {
      visitor.visit(structureDefinition, collector);
      fail("expected a DependencyException for an invalid type reference");
    } catch (final DependencyException e) {
      assertThat(e.getMessage(), startsWith("Invalid URI Patient Profile in "));
      assertThat(e.getCause(), instanceOf(URISyntaxException.class));
    }
  }

  @Test
  public void invalidProfileThrowsDependencyException() {
    final StructureDefinition structureDefinition = newStructureDefinition("InvalidProfile");
    final ElementDefinition elementDefinition = new ElementDefinition();
    final var type = elementDefinition.getTypeFirstRep();
    type.setCode("Reference");
    type.getProfile().add(newCanonical("http://example.org/Structure Definition/Broken"));
    structureDefinition.getSnapshot().addElement(elementDefinition);

    try {
      visitor.visit(structureDefinition, collector);
      fail("expected a DependencyException for an invalid profile reference");
    } catch (final DependencyException e) {
      assertThat(e.getMessage(), startsWith("Invalid URI http://example.org/Structure Definition/Broken in "));
      assertThat(e.getCause(), instanceOf(URISyntaxException.class));
    }
  }

  @Test
  public void invalidTargetProfileThrowsDependencyException() {
    final StructureDefinition structureDefinition = newStructureDefinition("InvalidTargetProfile");
    final ElementDefinition elementDefinition = new ElementDefinition();
    final var type = elementDefinition.getTypeFirstRep();
    type.setCode("Reference");
    type.getTargetProfile().add(newCanonical("broken target profile"));
    structureDefinition.getDifferential().addElement(elementDefinition);

    try {
      visitor.visit(structureDefinition, collector);
      fail("expected a DependencyException for an invalid target profile reference");
    } catch (final DependencyException e) {
      assertThat(e.getMessage(), startsWith("Invalid URI broken target profile in "));
      assertThat(e.getCause(), instanceOf(URISyntaxException.class));
    }
  }

  @Test
  public void dependencyExceptionOfCollectorIsPropagated() {
    final StructureDefinition structureDefinition = newStructureDefinition("FailingCollector");
    structureDefinition.setBaseDefinition(ABSOLUTE_BASE_DEFINITION);

    Mockito.doThrow(new DependencyException("dependency collection failed")).when(collector)
        .collect(Mockito.anyString(), Mockito.any(IDependency.Origin.class));

    try {
      visitor.visit(structureDefinition, collector);
      fail("expected the DependencyException of the collector to be propagated");
    } catch (final DependencyException e) {
      assertEquals("dependency collection failed", e.getMessage());
    }

    Mockito.verify(collector).collect(ABSOLUTE_BASE_DEFINITION, IDependency.Origin.BASE_DEFINITION);
  }

  @Test
  public void dependencyExceptionOfCollectorDuringValueSetIsPropagated() {
    final ValueSet valueSet = new ValueSet();
    valueSet.getCompose().getInclude()
        .add(newConceptSetComponent("http://terminology.hl7.org/CodeSystem/administrative-gender"));

    Mockito.doThrow(new DependencyException("nope")).when(collector)
        .collect(Mockito.anyString(), Mockito.any(IDependency.Origin.class));

    try {
      visitor.visit(valueSet, collector);
      fail("expected the DependencyException of the collector to be propagated");
    } catch (final DependencyException e) {
      assertEquals("nope", e.getMessage());
    }
  }

  @Test
  public void visitNullResourceThrowsNullPointerException() {
    try {
      visitor.visit(null, collector);
      fail("expected a NullPointerException for a null resource");
    } catch (final NullPointerException e) {
      // expected: pattern switch without a 'null' label
    } catch (final DependencyException e) {
      fail("unexpected DependencyException: " + e);
    }

    Mockito.verifyNoMoreInteractions(collector);
  }
}
