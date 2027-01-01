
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
package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.BackboneType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.cache.CacheLoader;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;

/**
 * Tests for {@link AccessorCacheR4B}.
 */
public class AccessorCacheR4BTest {

    private AccessorCacheR4B cache;
    private CacheLoader<Object, IAccessor> cacheLoader;

    @Before
    public void setUp() {
        this.cache = new AccessorCacheR4B();
        this.cacheLoader = this.cache.provideCacheLoader();
    }

    // ------------------------------------------------------------------
    // basic setup / API tests
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        final AccessorCacheR4B instance = new AccessorCacheR4B();
        assertNotNull(instance);
        assertTrue(instance instanceof AccessorCache);
        assertTrue(instance instanceof IAccessorCache);
    }

    @Test
    public void testProvideCacheLoaderIsNotNull() {
        assertNotNull(this.cacheLoader);
    }

    @Test
    public void testGetAccessorReturnsCachedInstance() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("TestCodeSystem");

        final IAccessor firstCall = this.cache.getAccessor(codeSystem);
        final IAccessor secondCall = this.cache.getAccessor(codeSystem);

        assertNotNull(firstCall);
        assertSame(firstCall, secondCall);
        assertTrue(firstCall instanceof CodeSystemAccessorR4B);
    }

    @Test
    public void testGetAccessorWithAccessorType() {
        final Property property = new Property();

        final IPropertyAccessor accessor = this.cache.getAccessor(property, IPropertyAccessor.class);

        assertNotNull(accessor);
        assertTrue(accessor instanceof PropertyAccessorR4B);
    }

    @Test
    public void testGetAccessorWithBaseAccessorType() {
        final Base base = new Base();

        final IBaseAccessor accessor = this.cache.getAccessor(base, IBaseAccessor.class);

        assertNotNull(accessor);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testDifferentObjectsResultInDifferentAccessors() throws Exception {
        final IAccessor first = this.cacheLoader.load(new Element());
        final IAccessor second = this.cacheLoader.load(new Element());

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    // ------------------------------------------------------------------
    // Property
    // ------------------------------------------------------------------

    @Test
    public void testLoadProperty() throws Exception {
        final Property property = new Property();

        final IAccessor accessor = this.cacheLoader.load(property);

        assertNotNull(accessor);
        assertTrue(accessor instanceof PropertyAccessorR4B);
        assertTrue(accessor instanceof IPropertyAccessor);
        assertNotNull(((PropertyAccessorR4B) accessor).toString());
    }

    // ------------------------------------------------------------------
    // metadata resources
    // ------------------------------------------------------------------

    @Test
    public void testLoadCodeSystem() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");
        codeSystem.setName("TestCodeSystem");

        final IAccessor accessor = this.cacheLoader.load(codeSystem);

        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4B);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(accessor instanceof DomainResourceAccessorR4B);
        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof ICodeSystemAccessor);
    }

    @Test
    public void testCodeSystemAccessorContent() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("TestCodeSystem");
        codeSystem.setTitle("Test Code System");

        final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("code-one");
        concept.setDisplay("Code One");
        codeSystem.addConcept(concept);

        final ICodeSystemAccessor accessor = (ICodeSystemAccessor) this.cacheLoader.load(codeSystem);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("TestCodeSystem")));
        assertEquals(1, accessor.getConcept().size());

        final IConceptDefinitionComponentAccessor conceptAccessor = accessor.getConcept().get(0);
        assertTrue(conceptAccessor instanceof ConceptDefinitionComponentAccessorR4B);
        assertTrue(conceptAccessor instanceof IBackboneElementAccessor);
        assertThat(conceptAccessor.getCode(), Matchers.equalTo(Optional.of("code-one")));
        assertThat(conceptAccessor.getDisplay(), Matchers.equalTo(Optional.of("Code One")));
        assertThat(conceptAccessor.getProperty(), Matchers.empty());
        assertThat(conceptAccessor.getChildConcept(), Matchers.empty());
    }

    @Test
    public void testLoadStructureDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-structure-definition");
        structureDefinition.setName("TestStructureDefinition");
        structureDefinition.setType("Patient");

        final IAccessor accessor = this.cacheLoader.load(structureDefinition);

        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4B);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
    }

    @Test
    public void testStructureDefinitionAccessorContent() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("TestStructureDefinition");
        structureDefinition.setType("Patient");
        structureDefinition.setBaseDefinition("DomainResource");

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.id");
        elementDefinition.setPath("Patient.id");
        elementDefinition.setMin(0);
        elementDefinition.setMax("*");

        final List<ElementDefinition> elements = new ArrayList<>();
        elements.add(elementDefinition);

        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.setElement(elements);
        structureDefinition.setSnapshot(snapshot);

        final StructureDefinition.StructureDefinitionDifferentialComponent differential =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        differential.setElement(elements);
        structureDefinition.setDifferential(differential);

        final Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/test-extension");
        structureDefinition.addExtension(extension);

        final Extension modifierExtension = new Extension();
        modifierExtension.setUrl("http://example.org/StructureDefinition/test-modifier-extension");
        structureDefinition.addModifierExtension(modifierExtension);

        final IStructureDefinitionAccessor accessor =
                (IStructureDefinitionAccessor) this.cacheLoader.load(structureDefinition);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("TestStructureDefinition")));
        assertThat(accessor.getType(), Matchers.equalTo(Optional.of("Patient")));
        assertThat(accessor.getBaseDefinition(), Matchers.equalTo(Optional.of("DomainResource")));

        assertTrue(accessor.getSnapshot().isPresent());
        final IStructureDefinitionSnapshotComponentAccessor snapshotAccessor = accessor.getSnapshot().get();
        assertTrue(snapshotAccessor instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertEquals(1, snapshotAccessor.getElement().size());

        assertTrue(accessor.getDifferential().isPresent());
        final IStructureDefinitionDifferentialComponentAccessor differentialAccessor = accessor.getDifferential().get();
        assertTrue(differentialAccessor instanceof StructureDefinitionDifferentialComponentAccessorR4B);
        assertEquals(1, differentialAccessor.getElement().size());

        assertEquals(1, accessor.getExtensions().size());
        assertTrue(accessor.getExtensions().get(0) instanceof ExtensionAccessorR4B);
        assertEquals(1, accessor.getModifierExtensions().size());
        assertTrue(accessor.getModifierExtensions().get(0) instanceof ExtensionAccessorR4B);

        final IElementDefinitionAccessor elementAccessor = snapshotAccessor.getElement().get(0);
        assertTrue(elementAccessor instanceof ElementDefinitionAccessorR4B);
        assertThat(elementAccessor.getPath(), Matchers.equalTo(Optional.of("Patient.id")));
        assertThat(elementAccessor.getMin(), Matchers.equalTo(Optional.of(0)));
        assertThat(elementAccessor.getMax(), Matchers.equalTo(Optional.of("*")));
    }

    @Test
    public void testLoadValueSet() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("test-value-set");
        valueSet.setName("TestValueSet");

        final IAccessor accessor = this.cacheLoader.load(valueSet);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetAccessorR4B);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(accessor instanceof IValueSetAccessor);
    }

    @Test
    public void testValueSetAccessorContent() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("TestValueSet");

        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://terminology.hl7.org/CodeSystem/test");
        final ValueSet.ConceptReferenceComponent conceptReference = new ValueSet.ConceptReferenceComponent();
        conceptReference.setCode("code-one");
        conceptReference.setDisplay("Code One");
        include.addConcept(conceptReference);
        compose.addInclude(include);

        final ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem("http://terminology.hl7.org/CodeSystem/test-exclude");
        compose.addExclude(exclude);

        valueSet.setCompose(compose);

        final IValueSetAccessor accessor = (IValueSetAccessor) this.cacheLoader.load(valueSet);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("TestValueSet")));
        assertTrue(accessor.getCompose().isPresent());

        final IValueSetComposeComponentAccessor composeAccessor = accessor.getCompose().get();
        assertTrue(composeAccessor instanceof ValueSetComposeComponentAccessorR4B);
        assertEquals(1, composeAccessor.getInclude().size());
        assertEquals(1, composeAccessor.getExclude().size());

        final IConceptSetComponentAccessor includeAccessor = composeAccessor.getInclude().get(0);
        assertTrue(includeAccessor instanceof ConceptSetComponentAccessorR4B);
        assertThat(includeAccessor.getSystem(),
                Matchers.equalTo(Optional.of("http://terminology.hl7.org/CodeSystem/test")));
        assertEquals(1, includeAccessor.getConcept().size());
        assertThat(includeAccessor.getFilter(), Matchers.empty());
        assertThat(includeAccessor.getValueSet(), Matchers.empty());

        final IConceptReferenceComponentAccessor conceptAccessor = includeAccessor.getConcept().get(0);
        assertTrue(conceptAccessor instanceof ConceptReferenceComponentAccessorR4B);
        assertThat(conceptAccessor.getCode(), Matchers.equalTo(Optional.of("code-one")));
        assertThat(conceptAccessor.getDisplay(), Matchers.equalTo(Optional.of("Code One")));
    }

    @Test
    public void testLoadCanonicalResource() throws Exception {
        // CanonicalResource is an abstract model type - only reachable via a subclass/mock
        final CanonicalResource canonicalResource = Mockito.mock(CanonicalResource.class);

        final IAccessor accessor = this.cacheLoader.load(canonicalResource);

        assertNotNull(accessor);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
    }

    @Test
    public void testLoadDomainResource() throws Exception {
        final DomainResource domainResource = Mockito.mock(DomainResource.class);

        final IAccessor accessor = this.cacheLoader.load(domainResource);

        assertNotNull(accessor);
        assertTrue(accessor instanceof DomainResourceAccessorR4B);
        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof IDomainResourceAccessor);
    }

    @Test
    public void testLoadResource() throws Exception {
        final Resource resource = Mockito.mock(Resource.class);

        final IAccessor accessor = this.cacheLoader.load(resource);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IResourceAccessor);
    }

    // ------------------------------------------------------------------
    // components
    // ------------------------------------------------------------------

    @Test
    public void testLoadConceptDefinitionComponent() throws Exception {
        final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();

        final IAccessor accessor = this.cacheLoader.load(concept);

        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
    }

    @Test
    public void testLoadConceptPropertyComponent() throws Exception {
        final CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();

        final IAccessor accessor = this.cacheLoader.load(property);

        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
    }

    @Test
    public void testLoadConceptReferenceComponent() throws Exception {
        final ValueSet.ConceptReferenceComponent component = new ValueSet.ConceptReferenceComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
    }

    @Test
    public void testLoadConceptSetComponent() throws Exception {
        final ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof ConceptSetComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
    }

    @Test
    public void testLoadConceptSetFilterComponent() throws Exception {
        final ValueSet.ConceptSetFilterComponent component = new ValueSet.ConceptSetFilterComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
    }

    @Test
    public void testLoadValueSetComposeComponent() throws Exception {
        final ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
    }

    @Test
    public void testLoadStructureDefinitionDifferentialComponent() throws Exception {
        final StructureDefinition.StructureDefinitionDifferentialComponent component =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertThat(((IStructureDefinitionDifferentialComponentAccessor) accessor).getElement(), Matchers.empty());
    }

    @Test
    public void testLoadStructureDefinitionSnapshotComponent() throws Exception {
        final StructureDefinition.StructureDefinitionSnapshotComponent component =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        final IAccessor accessor = this.cacheLoader.load(component);

        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertThat(((IStructureDefinitionSnapshotComponentAccessor) accessor).getElement(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // Element / Type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testLoadBackboneElement() throws Exception {
        final IAccessor accessor = this.cacheLoader.load(new BackboneElement());

        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testLoadBackboneType() throws Exception {
        final IAccessor accessor = this.cacheLoader.load(new BackboneType());

        assertTrue(accessor instanceof BackboneTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
    }

    @Test
    public void testLoadElement() throws Exception {
        final Element element = new Element();

        final IAccessor accessor = this.cacheLoader.load(element);

        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertNotNull(((BaseAccessorR4B) accessor).toString());
        assertThat(((BaseAccessorR4B) accessor).children(), Matchers.notNullValue());
        assertFalse(((BaseAccessorR4B) accessor).getChildByName("doesNotExist").isPresent());
    }

    @Test
    public void testLoadBase() throws Exception {
        final IAccessor accessor = this.cacheLoader.load(new Base());

        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testLoadElementDefinition() throws Exception {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.test");
        elementDefinition.setPath("test");
        elementDefinition.setMin(1);
        elementDefinition.setMax("1");
        elementDefinition.setShort("A short definition");
        elementDefinition.setDefinition("A long definition");

        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("string");
        elementDefinition.addType(typeRef);

        final ElementDefinition.ElementDefinitionBindingComponent binding =
                new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setValueSet("http://example.org/ValueSet/test");
        elementDefinition.setBinding(binding);

        final IElementDefinitionAccessor accessor = (IElementDefinitionAccessor) this.cacheLoader.load(elementDefinition);

        assertTrue(accessor instanceof ElementDefinitionAccessorR4B);
        assertTrue(accessor instanceof BackboneTypeAccessorR4B);
        assertTrue(accessor instanceof IElementDefinitionAccessor);

        assertThat(accessor.getId(), Matchers.equalTo(Optional.of("ElementDefinition.test")));
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of("test")));
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(1)));
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("1")));
        assertThat(accessor.getShort(), Matchers.equalTo(Optional.of("A short definition")));
        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.of("A long definition")));
        assertThat(accessor.getFixed(), Matchers.empty());
        assertThat(accessor.getPattern(), Matchers.empty());

        assertEquals(1, accessor.getType().size());
        final IElementTypeRefComponentAccessor typeAccessor = accessor.getType().get(0);
        assertTrue(typeAccessor instanceof ElementTypeRefComponentAccessorR4B);
        assertThat(typeAccessor.getCode(), Matchers.equalTo(Optional.of("string")));
        assertThat(typeAccessor.getProfile(), Matchers.empty());

        assertTrue(accessor.getBinding().isPresent());
        final IElementDefinitionBindingComponentAccessor bindingAccessor = accessor.getBinding().get();
        assertTrue(bindingAccessor instanceof ElementDefinitionBindingComponentAccessorR4B);
        assertThat(bindingAccessor.getValueSet(), Matchers.equalTo(Optional.of("http://example.org/ValueSet/test")));
    }

    @Test
    public void testLoadElementDefinitionBindingComponent() throws Exception {
        final ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();

        final IAccessor accessor = this.cacheLoader.load(bindingComponent);

        assertTrue(accessor instanceof ElementDefinitionBindingComponentAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
    }

    @Test
    public void testLoadElementTypeRefComponent() throws Exception {
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final IAccessor accessor = this.cacheLoader.load(typeRefComponent);

        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
    }

    @Test
    public void testLoadExtension() throws Exception {
        final Extension extension = new Extension();
        extension.setUrl("http://example.org/Extension/test");

        final IAccessor accessor = this.cacheLoader.load(extension);

        assertTrue(accessor instanceof ExtensionAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof IExtensionAccessor);
    }

    @Test
    public void testLoadCanonicalType() throws Exception {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("http://example.org/Canonical");

        final IAccessor accessor = this.cacheLoader.load(canonicalType);

        assertTrue(accessor instanceof CanonicalTypeAccessorR4B);
        assertTrue(accessor instanceof UriTypeAccessorR4B);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);

        assertThat(((ICanonicalTypeAccessor) accessor).getValue(),
                Matchers.equalTo(Optional.of("http://example.org/Canonical")));
    }

    @Test
    public void testLoadUriType() throws Exception {
        final UriType uriType = new UriType();
        uriType.setValue("http://example.org/Uri");

        final IAccessor accessor = this.cacheLoader.load(uriType);

        assertTrue(accessor instanceof UriTypeAccessorR4B);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    }

    @Test
    public void testLoadPrimitiveType() throws Exception {
        final BooleanType booleanType = new BooleanType(true);

        final IAccessor accessor = this.cacheLoader.load(booleanType);

        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    }

    @Test
    public void testLoadDataType() throws Exception {
        final Coding coding = new Coding();
        coding.setSystem("http://terminology.hl7.org/CodeSystem/test");
        coding.setCode("code-one");

        final IAccessor accessor = this.cacheLoader.load(coding);

        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    // ------------------------------------------------------------------
    // error handling
    // ------------------------------------------------------------------

    @Test
    public void testLoadUnsupportedObjectTypeThrowsException() throws Exception {
        try {
            this.cacheLoader.load(new Object());
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLoadUnsupportedEnumTypeThrowsException() throws Exception {
        try {
            this.cacheLoader.load(AccessorCacheR4BTest.class);
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }
}

