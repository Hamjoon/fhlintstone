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

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Singular;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.StringType;

/**
 * Implementation of the tests of the aspects of the behavior of a class
 * generated for a StructureDefinition that are related to a repeating
 * attribute of a primitive type.
 *
 * Since the class under test will be derived from {@link Element}, that is what
 * the object under test is called throughout this class.
 *
 * @param <T1> the generated type under test (the element type)
 * @param <T2> the type of the attribute under test (e.g. {@link StringType})
 * @param <T3> the primitive type of the value the attribute carries (e.g {@link String})
 *
 */
@Builder(setterPrefix = "with")
public class MultiplePrimitiveElementAttributeTester<T1 extends Element, T2 extends Element, T3> {

    /**
     * The name of the attribute under test.
     */
    @Getter
    @NonNull
    private final String attributeName;

    /**
     * The expected individual names of the properties.
     * If not set, the attributeName will be used.
     */
    @Getter
    private final List<String> propertyNames;

    /**
     * The expected type codes of the attribute. If multiple type codes are given, they all have to be present separated
     * by pipe in any order.
     */
    @Getter
    @Singular
    @NonNull
    private final List<String> attributeTypeCodes;

    /**
     * The expected individual type codes of the property.
     * If not set, the attributeTypeCode will be used.
     */
    @Getter
    @Singular
    private final List<String> propertyTypeCodes;

    /**
     * The expected minimum cardinality
     */
    @Getter
    @NonNull
    private final Integer attributeMinCardinality;

    /**
     * The expected maximum cardinality.
     */
    @Getter
    @NonNull
    private final Integer attributeMaxCardinality;

    /**
     * Whether the attribute is an extension attribute
     */
    @Getter
    @Builder.Default
    private final Boolean isExtension = false;

    /**
     * Creates a new element (object under test).
     */
    @Getter
    @NonNull
    private final Supplier<T1> elementSupplier;

    /**
     * Creates a new empty instance of the type of the attribute under test.
     */
    @Getter
    @NonNull
    private final Supplier<T2> attributeSupplier;

    /**
     * Provides one of two mutually different values to perform tests.
     */
    @Getter
    @NonNull
    private final T3 valueRed;

    /**
     * Provides one of two mutually different values to perform tests.
     */
    @Getter
    @NonNull
    private final T3 valueBlue;

    /**
     * The method used to add an initial instance to the attribute (e.g.
     * {@link Address#addLineElement()}).
     */
    @Getter
    @NonNull
    private final Function<T1, T2> addInitialMethod;

    /**
     * The method used to add an instance to the attribute based on a primitive
     * value (e.g. {@link Address#addLine(String)}).
     */
    @Getter
    @NonNull
    private final BiFunction<T1, T2, T1> addWithValueMethod;

    /**
     * The method used to perform an existence check (e.g.
     * {@link Address#hasLine()}).
     */
    @Getter
    @NonNull
    private final Predicate<T1> hasMethod;

    /**
     * The method used to retrieve the list of values (e.g.
     * {@link Address#getLine()}).
     */
    @Getter
    @NonNull
    private final Function<T1, List<T2>> getMethod;

    /**
     * The method used to retrieve the first element list of values. This method
     * will auto-create an element if necessary.
     */
    @Getter
    @NonNull
    private final Function<T1, T2> getFirstRepMethod;

    /**
     * The method used to change the entire list of values (e.g.
     * {@link Address#setLine(List)}).
     */
    @Getter
    @NonNull
    private final BiConsumer<T1, List<T2>> setMethod;

    /**
     * The method of the attribute type to set its value from the primitive type
     * (e.h. {@link StringType#getValue()}).
     */
    @Getter
    @NonNull
    private final Function<T2, T3> attributeGetMethod;

    /**
     * The method of the attribute type to retrieve its value as the primitive type
     * (e.h. {@link StringType#setValue()}).
     */
    @Getter
    @NonNull
    private final BiConsumer<T2, T3> attributeSetMethod;

    /**
     * Executes the tests.
     */
    public void runTests() {
        testHasGetSet();
        testAddInitial();
        testAddWithValue();
        testAddNullValue();
        testAddChild();
        testGetFirstRep();
        testGetNamedPropertyWithoutHash();
        testGetNamedPropertyWithHash();
        testGetProperty();
        testGetTypesForProperty();
        testCopy();
        testIsEmpty();
        testEqualsDeep();
        testEqualsShallow();
        testListChildren();
        testMakeProperty();
        testRemoveChild();
        testSetPropertyWithoutHash();
        testSetPropertyWithHash();
        if (this.elementSupplier.get().isPrimitive()) {
            testGetExtension();
            testHasExtension();
        }
    }

    /**
     * Ensures that the accessors that use a list type of the primitive type
     * (getAttribute, hasAttribute, setAttribute) work correctly.
     */
    private void testHasGetSet() {
        final var element = this.elementSupplier.get();
        assertThat(this.hasMethod.test(element))
                .as("result of has... before adding value")
                .isFalse();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        this.setMethod.accept(element, List.of(attribute));
        assertThat(this.hasMethod.test(element))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an initial attribute values works
     * correctly.
     */
    private void testAddInitial() {
        final var element = this.elementSupplier.get();
        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        assertThat(this.hasMethod.test(element))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an attribute value based on a primitive
     * value works correctly.
     */
    private void testAddWithValue() {
        final var element = this.elementSupplier.get();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        final var element2 = this.addWithValueMethod.apply(element, attribute);
        assertThat(element2).as("reference returned from add...").isSameAs(element);
        assertThat(this.hasMethod.test(element))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to add an attribute value based on a primitive
     * value handles null values correctly.
     */
    private void testAddNullValue() {
        final var element = this.elementSupplier.get();
        final var element2 = this.addWithValueMethod.apply(element, null);
        assertThat(element2).as("reference returned from add...").isSameAs(element);
        assertThat(this.hasMethod.test(element))
                .as("result of has... after attempting to add null value")
                .isFalse();
        assertThat(this.getMethod.apply(element))
                .as("result of get... after attempting to add null value")
                .isEmpty();
    }

    /**
     * Ensures that the generic method to add a child element
     * ({@link Element#addChild(String)}) correctly creates a new initial instance
     * of the attribute type.
     */
    private void testAddChild() {
        final var element = this.elementSupplier.get();
        @SuppressWarnings("unchecked")
        final var attribute = (T2) element.addChild(this.attributeName);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        assertThat(this.hasMethod.test(element))
                .as("result of has... after adding value")
                .isTrue();
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding value")
                .containsExactly(attribute);
    }

    /**
     * Ensures that the method to get the first repetition of the list works
     * correctly.
     */
    private void testGetFirstRep() {
        final var element = this.elementSupplier.get();
        final var attributeRed = this.getFirstRepMethod.apply(element);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        assertThat(this.getFirstRepMethod.apply(element))
                .as("result of get...FirstRep after adding first value")
                .isEqualTo(attributeRed);
        final var attributeBlue = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(this.getFirstRepMethod.apply(element))
                .as("result of get...FirstRep after adding second value")
                .isEqualTo(attributeRed);
    }

    /**
     * Ensures that the generic method {@link Element#getNamedProperty(String)}
     * returns a correct initial property object.
     */
    void testGetNamedPropertyWithoutHash() {
        final var names = this.propertyNames != null ? this.propertyNames : List.of(this.attributeName);
        for (final var propertyName : names) {
            final var element = this.elementSupplier.get();
            final var property = element.getNamedProperty(propertyName);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(propertyName);
            assertThat(property.getTypeCode().split("\\|"))
                    .as("type code of property generated for attribute")
                    .containsAll(this.attributeTypeCodes);
            assertThat(property.getMinCardinality())
                    .as("minimum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMinCardinality);
            assertThat(property.getMaxCardinality())
                    .as("maximum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMaxCardinality);
            assertThat(property.hasValues())
                    .as("result of hasValues of property before setting a value")
                    .isFalse();
            assertThat(property.getValues())
                    .as("result of getValues of property before setting a value")
                    .isEmpty();
        }
    }

    /**
     * Ensures that the generic method {@link Element#getNamedProperty(int, String, boolean)}
     * returns a correct initial property object.
     */
    void testGetNamedPropertyWithHash() {
        final var names = this.propertyNames != null ? this.propertyNames : List.of(this.attributeName);
        for (final var propertyName : names) {
            final var element = this.elementSupplier.get();
            final var property = element.getNamedProperty(propertyName.hashCode(), propertyName, false);
            assertThat(property.getName())
                    .as("name of property generated for attribute")
                    .isEqualTo(this.attributeName);
            assertThat(property.getTypeCode().split("\\|"))
                    .as("type code of property generated for attribute")
                    .containsAll(this.attributeTypeCodes);
            assertThat(property.getMinCardinality())
                    .as("minimum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMinCardinality);
            assertThat(property.getMaxCardinality())
                    .as("maximum cardinality of property generated for attribute")
                    .isEqualTo(this.attributeMaxCardinality);
            assertThat(property.hasValues())
                    .as("result of hasValues of property before setting a value")
                    .isFalse();
            assertThat(property.getValues())
                    .as("result of getValues of property before setting a value")
                    .isEmpty();
        }
    }

    /**
     * Ensures that {@link Element#getProperty(int, String, boolean)} correctly
     * reacts to a write access to the attribute.
     */
    void testGetProperty() {
        final var element = this.elementSupplier.get();
        final var hash = this.attributeName.hashCode();

        var properties = element.getProperty(hash, this.attributeName, true);
        assertThat(properties).as("properties before value is set").isEmpty();

        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        properties = element.getProperty(hash, this.attributeName, true);
        assertThat(properties)
                .singleElement()
                .as("value of property")
                .usingRecursiveComparison()
                .isEqualTo(attribute);
    }

    /**
     * Ensures that the method {@link Element#getTypesForProperty(int, String)}
     * returns the correct type information.
     */
    private void testGetTypesForProperty() {
        final var element = this.elementSupplier.get();
        final var hash = this.attributeName.hashCode();
        if (this.propertyTypeCodes != null) {
            assertThat(element.getTypesForProperty(hash, this.attributeName))
                    .as("types reported for property")
                    .containsAll(this.propertyTypeCodes);
        } else {
            assertThat(element.getTypesForProperty(hash, this.attributeName))
                    .as("types reported for property")
                    .containsAll(this.attributeTypeCodes);
        }
    }

    /**
     * Ensures that the method {@link Element#copy()} correctly copies the value of
     * the attribute.
     */
    private void testCopy() {
        final var element = this.elementSupplier.get();
        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);

        @SuppressWarnings("unchecked")
        final T1 elementCopy = (T1) element.copy();

        // DateTimeTypes might differ in the time zone naming when cloned (Europe/Berlin vs. GMT+01:00)
        final BiPredicate<DateTimeType, DateTimeType> dateTimeComparison = Base::equalsShallow;

        assertThat(this.hasMethod.test(elementCopy))
                .as("result of has... after copying element")
                .isTrue();
        assertThat(this.getMethod.apply(elementCopy))
                .as("result of get... after copying element")
                .singleElement()
                .usingRecursiveComparison()
                .withEqualsForType(dateTimeComparison, DateTimeType.class)
                .isEqualTo(attribute);
    }

    /**
     * Ensures that the method {@link Element#isEmpty()} correctly considers the
     * attribute under test.
     */
    private void testIsEmpty() {
        final var element = this.elementSupplier.get();
        assertThat(element.isEmpty()).as("result of isEmpty after creation").isTrue();
        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        assertThat(element.isEmpty())
                .as("result of isEmpty after setting a value")
                .isFalse();
    }

    /**
     * Ensures that the method
     * {@link Element#equalsDeep(org.hl7.fhir.r4.model.Base)} correctly considers
     * the attribute under test.
     */
    private void testEqualsDeep() {
        final var elementRed = this.elementSupplier.get();
        final var elementBlue = this.elementSupplier.get();
        assertThat(elementRed.equalsDeep(elementBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        final var attributeRed = this.addInitialMethod.apply(elementRed);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        final var attributeBlue = this.addInitialMethod.apply(elementBlue);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(elementRed.equalsDeep(elementBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        this.attributeSetMethod.accept(attributeBlue, this.valueRed);
        assertThat(elementRed.equalsDeep(elementBlue))
                .as("result of equalsDeep when comparing two identical objects")
                .isTrue();
    }

    /**
     * Ensures that the method
     * {@link Element#equalsShallow(org.hl7.fhir.r4.model.Base)} correctly considers
     * the attribute under test.
     */
    private void testEqualsShallow() {
        final var elementRed = this.elementSupplier.get();
        final var elementBlue = this.elementSupplier.get();
        assertThat(elementRed.equalsShallow(elementBlue))
                .as("result of equalsDeep when comparing two initial objects")
                .isTrue();
        final var attributeRed = this.addInitialMethod.apply(elementRed);
        this.attributeSetMethod.accept(attributeRed, this.valueRed);
        final var attributeBlue = this.addInitialMethod.apply(elementBlue);
        this.attributeSetMethod.accept(attributeBlue, this.valueBlue);
        assertThat(elementRed.equalsShallow(elementBlue))
                .as("result of equalsDeep when comparing two different objects")
                .isFalse();
        this.attributeSetMethod.accept(attributeBlue, this.valueRed);
        assertThat(elementRed.equalsShallow(elementBlue))
                .as("result of equalsDeep when comparing two identical objects")
                .isTrue();
    }

    /**
     * Ensures that the method {@link Element#children()} (which internally calls
     * the overridden method <code>listChildren</code>) correctly considers the
     * attribute under test.
     */
    private void testListChildren() {
        final var element = this.elementSupplier.get();
        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);

        final var isChoiceField = (this.propertyTypeCodes != null) && (!this.propertyTypeCodes.isEmpty());
        final var propertyName = isChoiceField ? this.attributeName + "[x]" : this.attributeName;
        final var children = element.children();
        assertThat(children)
                .filteredOn(c -> c.getName().equals(propertyName))
                .as("list of child elements with attribute name %s", propertyName)
                .singleElement()
                .satisfies(property -> {
                    assertThat(property.getTypeCode().split("\\|"))
                            .as("type code of property generated for attribute")
                            .containsAll(this.attributeTypeCodes);
                    assertThat(property.getMinCardinality())
                            .as("minimum cardinality of property generated for attribute")
                            .isEqualTo(this.attributeMinCardinality);
                    assertThat(property.getMaxCardinality())
                            .as("maximum cardinality of property generated for attribute")
                            .isEqualTo(this.attributeMaxCardinality);
                    assertThat(property.hasValues())
                            .as("result of hasValues of property")
                            .isTrue();
                    assertThat(property.getValues())
                            .singleElement()
                            .as("value of property")
                            .usingRecursiveComparison()
                            .isEqualTo(attribute);
                });
    }

    /**
     * Ensures that the method {@link Element#makeProperty(int, String)} correctly
     * returns the representation of the attribute under test.
     */
    private void testMakeProperty() {
        final var element = this.elementSupplier.get();
        final var attribute = this.attributeSupplier.get();
        final var isChoiceField = (this.propertyTypeCodes != null) && (!this.propertyTypeCodes.isEmpty());
        final var propertyName = isChoiceField ? this.attributeName + "[x]" : this.attributeName;
        final var property = element.makeProperty(propertyName.hashCode(), propertyName);
        if (isChoiceField) {
            // for choice fields, auto-creation is not possible
            assertThat(property).isNull();
        } else {
            assertThat(property).usingRecursiveComparison().isEqualTo(attribute);
        }
    }

    /**
     * Ensures that the method
     * {@link Element#removeChild(String, org.hl7.fhir.r4.model.Base)} correctly
     * handles the attribute under test.
     */
    private void testRemoveChild() {
        final var element = this.elementSupplier.get();
        final var attribute = this.addInitialMethod.apply(element);
        this.attributeSetMethod.accept(attribute, this.valueRed);
        assertThat(this.hasMethod.test(element))
                .as("result of has... before removing value")
                .isTrue();
        element.removeChild(this.attributeName, attribute);
        assertThat(this.hasMethod.test(element))
                .as("result of has... after removing value")
                .isFalse();
    }

    /**
     * Ensures that the method
     * {@link Element#setProperty(String, org.hl7.fhir.r4.model.Base)} correctly
     * transfers the value of the attribute under test.
     */
    private void testSetPropertyWithoutHash() {
        final var element = this.elementSupplier.get();
        final var propertyRed = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyRed, this.valueRed);
        element.setProperty(this.attributeName, propertyRed);
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        final var propertyBlue = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyBlue, this.valueBlue);
        element.setProperty(this.attributeName, propertyBlue);
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding second value")
                .containsExactly(propertyRed, propertyBlue);
    }

    /**
     * Ensures that the method
     * {@link Element#setProperty(int, String, org.hl7.fhir.r4.model.Base)} correctly
     * transfers the value of the attribute under test.
     */
    private void testSetPropertyWithHash() {
        final var element = this.elementSupplier.get();
        final var propertyRed = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyRed, this.valueRed);
        element.setProperty(this.attributeName.hashCode(), this.attributeName, propertyRed);
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding first value")
                .containsExactly(propertyRed);
        final var propertyBlue = this.attributeSupplier.get();
        this.attributeSetMethod.accept(propertyBlue, this.valueBlue);
        element.setProperty(this.attributeName.hashCode(), this.attributeName, propertyBlue);
        assertThat(this.getMethod.apply(element))
                .as("result of get... after adding second value")
                .containsExactly(propertyRed, propertyBlue);
    }

    /**
     * Ensures that the method {@link Element#getExtension()} returns the attribute correctly.
     */
    private void testGetExtension() {
        final var element = this.elementSupplier.get();
        assertThat(element.getExtension())
                .as("result of getExtension before setting attribute value")
                .isEmpty();
        final var attribute1 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute1, this.valueRed);
        final var attribute2 = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute2, this.valueBlue);
        this.setMethod.accept(element, List.of(attribute1, attribute2));
        if (isExtension)
            assertThat(element.getExtension())
                    .as("result of getExtension after setting attribute value which is an extension")
                    .hasSize(2)
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueRed)))
                    .anySatisfy(extension -> assertThat(
                                    extension.getValueAsPrimitive().getValueAsString())
                            .isEqualTo(String.valueOf(this.valueBlue)));
        else
            assertThat(element.getExtension())
                    .as("result of getExtension after setting attribute value which is not an extension")
                    .isEmpty();
    }

    /**
     * Ensures that the method {@link Element#hasExtension()} considers the attribute correctly.
     */
    private void testHasExtension() {
        final var element = this.elementSupplier.get();

        assertThat(element.hasExtension())
                .as("result of hasExtension before setting attribute value")
                .isFalse();
        final var attribute = this.attributeSupplier.get();
        this.attributeSetMethod.accept(attribute, this.valueRed);
        this.setMethod.accept(element, List.of(attribute));
        if (isExtension)
            assertThat(element.hasExtension())
                    .as("result of hasExtension after setting attribute value which is an extension")
                    .isTrue();
        else
            assertThat(element.hasExtension())
                    .as("result of hasExtension after setting attribute value which is not an extension")
                    .isFalse();
    }
}
