package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r5.model.*;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent.ValueSetComponent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DependencyResourceVisitorR5Test {

    /** Simple collector that records every call to {@link IDependencyCollector#collect(String, Origin)}. */
    private static class TestCollector implements IDependencyCollector {
        private final List<String> dependencies = new ArrayList<>();
        private final List<Origin> origins = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            // fallback is not used in the visitor, delegate to the simple method
            collect(dependency, origin);
        }

        List<String> getDependencies() {
            return dependencies;
        }

        List<Origin> getOrigins() {
            return origins;
        }
    }

    private final DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();

    @Test
    public void visitStructureDefinition_collectsBaseDefinition() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MySD");
        sd.setBaseDefinition("http://example.org/BaseDef");

        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        assertThat(collector.getDependencies(), contains("http://example.org/BaseDef"));
        assertThat(collector.getOrigins(), contains(Origin.BASE_DEFINITION));
    }

    @Test
    public void visitStructureDefinition_collectsBindingValueSet() throws Exception {
        // Build a StructureDefinition with a differential element that has a binding to a ValueSet
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD1");

        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("elem1");
        diffElem.setName("elem1");
        diffElem.setBinding(new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/ValueSetBinding"));
        sd.getDifferential().addElement(diffElem);

        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        assertThat(collector.getDependencies(),
                hasItem("http://example.org/ValueSetBinding"));
        assertThat(collector.getOrigins(),
                hasItem(Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitStructureDefinition_ignoresPrimitiveTypeCodes() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD2");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem2");
        elem.setName("elem2");
        // primitive type "string" should be ignored
        elem.addType().setCode("string");
        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // No dependency should be recorded for the ignored primitive type
        assertThat(collector.getDependencies(), is(empty()));
        assertThat(collector.getOrigins(), is(empty()));
    }

    @Test
    public void visitStructureDefinition_convertsNonIgnoredTypeToAbsoluteReference() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD3");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem3");
        elem.setName("elem3");
        // non‑primitive type – should be converted to absolute URL
        elem.addType().setCode("MyCustomType");
        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        assertThat(collector.getDependencies(),
                contains("http://hl7.org/fhir/StructureDefinition/MyCustomType"));
        assertThat(collector.getOrigins(),
                contains(Origin.TYPE_CODE));
    }

    @Test
    public void visitStructureDefinition_collectsTypeProfileAndTargetProfile() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD4");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem4");
        elem.setName("elem4");
        ElementDefinition.TypeRefComponent typeRef = elem.addType().setCode("CustomType");
        typeRef.addProfile("http://example.org/profile1");
        typeRef.addTargetProfile("http://example.org/targetProfile1");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Expect three collections: type.code, type.profile, type.targetProfile
        assertThat(collector.getDependencies(),
                containsInAnyOrder(
                        "http://hl7.org/fhir/StructureDefinition/CustomType",
                        "http://example.org/profile1",
                        "http://example.org/targetProfile1"));
        assertThat(collector.getOrigins(),
                containsInAnyOrder(Origin.TYPE_CODE, Origin.TYPE_PROFILE, Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitStructureDefinition_invalidTypeReferenceThrowsDependencyException() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD5");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem5");
        elem.setName("elem5");
        // This string is not a valid URI and is not in the ignored list
        elem.addType().setCode("http://[invalid]");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        try {
            visitor.visit(sd, collector);
        } catch (DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
            // No dependency should have been recorded
            assertThat(collector.getDependencies(), is(empty()));
            return;
        }
        // If we reach here the exception was not thrown – fail the test
        assertThat("DependencyException expected but not thrown", false);
    }

    @Test
    public void visitValueSet_collectsComposeSystemAndValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("VS1");
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // include component
        ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://example.org/system");
        include.addValueSet("http://example.org/includedVS");

        // exclude component
        ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/excludeSystem");
        exclude.addValueSet("http://example.org/excludedVS");

        TestCollector collector = new TestCollector();

        visitor.visit(vs, collector);

        assertThat(collector.getDependencies(),
                containsInAnyOrder(
                        "http://example.org/system",
                        "http://example.org/includedVS",
                        "http://example.org/excludeSystem",
                        "http://example.org/excludedVS"));
        assertThat(collector.getOrigins(),
                everyItem(isOneOf(
                        Origin.COMPOSE_CODE_SYSTEM,
                        Origin.COMPOSE_VALUE_SET)));
    }

    @Test
    public void visitCodeSystem_collectsSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("CS1");
        cs.setSupplements("http://example.org/supplementVS");

        TestCollector collector = new TestCollector();

        visitor.visit(cs, collector);

        assertThat(collector.getDependencies(),
                contains("http://example.org/supplementVS"));
        assertThat(collector.getOrigins(),
                contains(Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void visit_unknownResourceDoesNotCollectAnything() throws Exception {
        // Parameters is a concrete FHIR resource not handled by the visitor's switch
        Parameters unknown = new Parameters();
        unknown.setId("unknown");

        TestCollector collector = new TestCollector();

        visitor.visit(unknown, collector);

        // No collection should happen
        assertThat(collector.getDependencies(), is(empty()));
        assertThat(collector.getOrigins(), is(empty()));
    }
}
