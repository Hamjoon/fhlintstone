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
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.StringType;

/**
 * Implementation of the tests of the aspects of the behavior of a class
 * generated for a StructureDefinition that are not related to any particular
 * attribute.
 *
 * Since the class under test will be derived from {@link Element}, that is what
 * the object under test is called throughout this class.
 *
 * @param <T1> the generated type under test (the element type)
 */
@Builder(setterPrefix = "with")
public class AttributeIndependentElementTester<T1 extends Element> {

    /**
     * Creates a new element (object under test).
     */
    @Getter
    @NonNull
    private final Supplier<T1> elementSupplier;

    /**
     * The expected FHIR type (optional).
     */
    @Getter
    private final String fhirType;

    /**
     * Whether the type is derived from a primitive type (that does not have an id attribute
     * or that ignores any id in comparisons).
     */
    @Getter
    @Builder.Default
    private final boolean primitive = false;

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
     * Tests {@link Element#fhirType()}.
     */
    void testFhirType() {
        if (this.fhirType != null) {
            var element = this.elementSupplier.get();
            assertThat(element.fhirType()).isEqualTo(this.fhirType);
        }
    }

    /**
     * Ensures that {@link Element#addChild(String)} correctly handles invalid child
     * names.
     */
    void testAddChildWithInvalidName() {
        var element = this.elementSupplier.get();
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> element.addChild("DoesNotExist"));
    }

    /**
     * Ensures that {@link Element#addChild(String)} correctly delegates to the base
     * type hierarchy.
     */
    void testAddChildOfBaseType() {
        var element = this.elementSupplier.get();
        var child = element.addChild("extension");
        assertThat(child).isNotNull();
        assertThat(child).isInstanceOf(Extension.class);
    }

    /**
     * Ensures that {@link Element#removeChild(String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testRemoveChildOfBaseType() {
        var element = this.elementSupplier.get();
        var extension1 = (Extension)
                element.addExtension().setUrl("http://some.extension/1").setId("ext1");
        var extension2 = (Extension)
                element.addExtension().setUrl("http://some.extension/2").setId("ext2");
        element.removeChild("extension", extension1);
        assertThat(element.getExtension()).containsExactly(extension2);
    }

    /**
     * Ensures that {@link Element#getNamedProperty(String)} and
     * {@link Element#getNamedProperty(int, String, boolean)} correctly handle
     * invalid child names (if requested by the caller using the
     * <code>checkValid</code> parameter).
     */
    void testGetNamedPropertyWithInvalidName() {
        final var fieldName = "DoesNotExist";
        final var hash = fieldName.hashCode();
        var element = this.elementSupplier.get();
        assertThat(element.getNamedProperty(fieldName)).isNull();
        assertThatExceptionOfType(FHIRException.class)
                .isThrownBy(() -> element.getNamedProperty(hash, fieldName, true));
        assertThat(element.getNamedProperty(hash, fieldName, false)).isNull();
    }

    /**
     * Ensures that {@link Element#getProperty(int, String, boolean)} correctly
     * handles invalid child names (if requested by the caller using the
     * <code>checkValid</code> parameter).
     */
    void testGetPropertyWithInvalidName() {
        final var fieldName = "DoesNotExist";
        final var hash = fieldName.hashCode();
        var element = this.elementSupplier.get();
        assertThat(element.getProperty(hash, fieldName, false)).isNull();
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> element.getProperty(hash, fieldName, true));
    }

    /**
     * Ensures that {@link Element#getTypesForProperty(int, String)} correctly
     * delegates to the base type hierarchy.
     */
    void testGetTypesForProperty() {
        var element = this.elementSupplier.get();
        final var fieldName = "extension";
        final var hash = fieldName.hashCode();
        var types = element.getTypesForProperty(hash, fieldName);
        assertThat(types).containsExactly("Extension");
    }

    /**
     * Ensures that {@link Element#makeProperty(int, String)} correctly delegates to
     * the base type hierarchy.
     */
    void testMakePropertyOfBaseType() {
        var element = this.elementSupplier.get();
        final var fieldName = "extension";
        final var hash = fieldName.hashCode();
        var property = element.makeProperty(hash, fieldName);
        assertThat(property).isNotNull();
        assertThat(property).isInstanceOf(Extension.class);
    }

    /**
     * Ensures that
     * {@link Element#setProperty(int, String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testSetPropertyOfBaseTypeWithHash() {
        var element = this.elementSupplier.get();
        final var fieldName = "id";
        final var hash = fieldName.hashCode();
        element.setProperty(hash, fieldName, new IdType("id42"));
        assertThat(element.getId()).isEqualTo("id42");
    }

    /**
     * Ensures that
     * {@link Element#setProperty(String, org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testSetPropertyOfBaseTypeWithoutHash() {
        var element = this.elementSupplier.get();
        final var fieldName = "id";
        element.setProperty(fieldName, new IdType("id42"));
        assertThat(element.getId()).isEqualTo("id42");
    }

    /**
     * Ensures that
     * {@link Element#equalsDeep(org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testEqualsDeepWithDifferingBaseAttributes() {
        if (!isPrimitive()) {
            final var element1 = this.elementSupplier.get();
            final var element2 = this.elementSupplier.get();
            element1.setId("id1");
            element2.setId("id2");
            assertThat(element1.equalsDeep(element2))
                    .as("result of equalsDeep with differing base attributes")
                    .isFalse();
        }
    }

    /**
     * Ensures that
     * {@link Element#equalsDeep(org.hl7.fhir.r4.model.Base)}
     * correctly recognizes differing types.
     */
    void testEqualsDeepWithDifferingType() {
        if (!isPrimitive()) {
            final var element = this.elementSupplier.get();
            element.setId("id1");
            final var otherElement = new StringType();
            otherElement.setId("id1");
            assertThat(element.equalsDeep(otherElement))
                    .as("result of equalsDeep with differing types")
                    .isFalse();
        }
    }

    /**
     * Ensures that
     * {@link Element#equalsShallow(org.hl7.fhir.r4.model.Base)}
     * correctly delegates to the base type hierarchy.
     */
    void testEqualsShallowWithDifferingBaseAttributes() {
        if (!isPrimitive()) {
            final var element1 = this.elementSupplier.get();
            element1.setId("id1");
            final var element2 = this.elementSupplier.get();
            element2.setId("id2");
            assertThat(element1.equalsShallow(element2))
                    .as("result of equalsShallow with differing base attributes")
                    .isFalse();
        }
    }

    /**
     * Ensures that
     * {@link Element#equalsShallow(org.hl7.fhir.r4.model.Base)}
     * correctly recognizes differing types.
     */
    void testEqualsShallowWithDifferingType() {
        if (!isPrimitive()) {
            final var element = this.elementSupplier.get();
            element.setId("id1");
            final var otherElement = new StringType();
            otherElement.setId("id1");
            assertThat(element.equalsShallow(otherElement))
                    .as("result of equalsShallow with differing types")
                    .isFalse();
        }
    }
}
