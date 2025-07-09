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
package de.fhlintstone.systemtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.function.Supplier;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.StringType;

/**
 * Implementation of the tests of the aspects of the behavior of a class
 * generated for a StructureDefinition that are not related to any particular
 * attribute.
 *
 * Since the class under test will be derived from {@link DomainResource}, that is what
 * the object under test is called throughout this class.
 *
 * @param <T1> the generated type under test (the domainResource type)
 */
@Builder(setterPrefix = "with")
public class AttributeIndependentDomainResourceTester<T1 extends DomainResource> {

    /**
     * Creates a new domain resource (object under test).
     */
    @Getter
    @NonNull
    private final Supplier<T1> domainResourceSupplier;

    /**
     * The expected FHIR type (optional).
     */
    @Getter
    private final String fhirType;

    /**
     * Executes the tests.
     */
    public void runTests() {
        testFhirType();
        testAddChildWithInvalidName();
        testAddChildOfBaseType();
        testRemoveChildOfBaseType();
        testGetNamedPropertyWithInvalidName();
        testGetPropertyWithInvalidName();
        testGetTypesForProperty();
        testMakePropertyOfBaseType();
        testSetPropertyOfBaseTypeWithHash();
        testSetPropertyOfBaseTypeWithoutHash();
        testEqualsDeepWithDifferingBaseAttributes();
        testEqualsDeepWithDifferingType();
        testEqualsShallowWithDifferingBaseAttributes();
        testEqualsShallowWithDifferingType();
    }

    /**
     * Tests {@link DomainResource#fhirType()}.
     */
    void testFhirType() {
        if (this.fhirType != null) {
            var domainResource = this.domainResourceSupplier.get();
            assertThat(domainResource.fhirType()).isEqualTo(this.fhirType);
        }
    }

    /**
     * Ensures that {@link DomainResource#addChild(String)} correctly handles invalid child
     * names.
     */
    void testAddChildWithInvalidName() {
        var domainResource = this.domainResourceSupplier.get();
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> domainResource.addChild("DoesNotExist"));
    }

    /**
     * Ensures that {@link DomainResource#addChild(String)} correctly delegates to the base
     * type hierarchy.
     */
    void testAddChildOfBaseType() {
        var domainResource = this.domainResourceSupplier.get();
        var child = domainResource.addChild("extension");
        assertThat(child).isNotNull();
        assertThat(child).isInstanceOf(Extension.class);
    }

    /**
     * Ensures that {@link DomainResource#removeChild(String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testRemoveChildOfBaseType() {
        var domainResource = this.domainResourceSupplier.get();
        var extension1 = (Extension)
                domainResource.addExtension().setUrl("http://some.extension/1").setId("ext1");
        var extension2 = (Extension)
                domainResource.addExtension().setUrl("http://some.extension/2").setId("ext2");
        domainResource.removeChild("extension", extension1);
        assertThat(domainResource.getExtension()).containsExactly(extension2);
    }

    /**
     * Ensures that {@link DomainResource#getNamedProperty(String)} and
     * {@link DomainResource#getNamedProperty(int, String, boolean)} correctly handle
     * invalid child names (if requested by the caller using the
     * <code>checkValid</code> parameter).
     */
    void testGetNamedPropertyWithInvalidName() {
        final var fieldName = "DoesNotExist";
        final var hash = fieldName.hashCode();
        var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.getNamedProperty(fieldName)).isNull();
        assertThatExceptionOfType(FHIRException.class)
                .isThrownBy(() -> domainResource.getNamedProperty(hash, fieldName, true));
        assertThat(domainResource.getNamedProperty(hash, fieldName, false)).isNull();
    }

    /**
     * Ensures that {@link DomainResource#getProperty(int, String, boolean)} correctly
     * handles invalid child names (if requested by the caller using the
     * <code>checkValid</code> parameter).
     */
    void testGetPropertyWithInvalidName() {
        final var fieldName = "DoesNotExist";
        final var hash = fieldName.hashCode();
        var domainResource = this.domainResourceSupplier.get();
        assertThat(domainResource.getProperty(hash, fieldName, false)).isNull();
        assertThatExceptionOfType(FHIRException.class)
                .isThrownBy(() -> domainResource.getProperty(hash, fieldName, true));
    }

    /**
     * Ensures that {@link DomainResource#getTypesForProperty(int, String)} correctly
     * delegates to the base type hierarchy.
     */
    void testGetTypesForProperty() {
        var domainResource = this.domainResourceSupplier.get();
        final var fieldName = "extension";
        final var hash = fieldName.hashCode();
        var types = domainResource.getTypesForProperty(hash, fieldName);
        assertThat(types).containsExactly("Extension");
    }

    /**
     * Ensures that {@link DomainResource#makeProperty(int, String)} correctly delegates to
     * the base type hierarchy.
     */
    void testMakePropertyOfBaseType() {
        var domainResource = this.domainResourceSupplier.get();
        final var fieldName = "extension";
        final var hash = fieldName.hashCode();
        var property = domainResource.makeProperty(hash, fieldName);
        assertThat(property).isNotNull();
        assertThat(property).isInstanceOf(Extension.class);
    }

    /**
     * Ensures that
     * {@link DomainResource#setProperty(int, String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testSetPropertyOfBaseTypeWithHash() {
        var domainResource = this.domainResourceSupplier.get();
        final var fieldName = "id";
        final var hash = fieldName.hashCode();
        domainResource.setProperty(hash, fieldName, new IdType("id42"));
        assertThat(domainResource.getId()).isEqualTo("id42");
    }

    /**
     * Ensures that
     * {@link DomainResource#setProperty(String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testSetPropertyOfBaseTypeWithoutHash() {
        var domainResource = this.domainResourceSupplier.get();
        final var fieldName = "id";
        domainResource.setProperty(fieldName, new IdType("id42"));
        assertThat(domainResource.getId()).isEqualTo("id42");
    }

    /**
     * Ensures that
     * {@link DomainResource#equalsDeep(org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testEqualsDeepWithDifferingBaseAttributes() {
        final var domainResource1 = this.domainResourceSupplier.get();
        domainResource1.setId("id1");
        final var domainResource2 = this.domainResourceSupplier.get();
        domainResource2.setId("id2");
        assertThat(domainResource1.equalsDeep(domainResource2))
                .as("result of equalsDeep with differing base attributes")
                .isFalse();
    }

    /**
     * Ensures that
     * {@link DomainResource#equalsDeep(org.hl7.fhir.r4.model.Base)}
     * correctly recognizes differing types.
     */
    void testEqualsDeepWithDifferingType() {
        final var domainResource = this.domainResourceSupplier.get();
        domainResource.setId("id1");
        final var otherElement = new StringType();
        otherElement.setId("id1");
        assertThat(domainResource.equalsDeep(otherElement))
                .as("result of equalsDeep with differing types")
                .isFalse();
    }

    /**
     * Ensures that
     * {@link DomainResource#equalsShallow(org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testEqualsShallowWithDifferingBaseAttributes() {
        final var domainResource1 = this.domainResourceSupplier.get();
        domainResource1.setId("id1");
        final var domainResource2 = this.domainResourceSupplier.get();
        domainResource2.setId("id2");
        assertThat(domainResource1.equalsShallow(domainResource2))
                .as("result of equalsShallow with differing base attributes")
                .isFalse();
    }

    /**
     * Ensures that
     * {@link DomainResource#equalsShallow(org.hl7.fhir.r4.model.Base)}
     * correctly recognizes differing types.
     */
    void testEqualsShallowWithDifferingType() {
        final var domainResource = this.domainResourceSupplier.get();
        domainResource.setId("id1");
        final var otherElement = new StringType();
        otherElement.setId("id1");
        assertThat(domainResource.equalsShallow(otherElement))
                .as("result of equalsShallow with differing types")
                .isFalse();
    }
}
