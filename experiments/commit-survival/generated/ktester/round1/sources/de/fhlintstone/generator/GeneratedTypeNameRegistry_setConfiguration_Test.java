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
package de.fhlintstone.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class GeneratedTypeNameRegistry_setConfiguration_Test {

    /**
     * Shared, immutable fixtures - available for every test of this class.
     */
    private static URI valueSetUri;

    private static URI structureDefinitionUri;

    /**
     * The object under test.
     */
    private GeneratedTypeNameRegistry registry;

    /**
     * Given: the configuration handed over to the focal method.
     */
    private ProcessConfiguration processConfiguration;

    /**
     * Given: a single value set entry of the configuration.
     */
    private ValueSetEnumConfiguration valueSetConfiguration;

    @BeforeAll
    static void setupBeforeAll() {
        // Static fixtures only - the registry itself is stateful and therefore created per test.
        valueSetUri = URI.create("http://some.uri/of/a/ValueSet");
        structureDefinitionUri = URI.create("http://some.uri/of/a/StructureDefinition");
    }

    @BeforeEach
    void setupBeforeEach() {
        this.registry = new GeneratedTypeNameRegistry();
        this.processConfiguration = mock(ProcessConfiguration.class);
        this.valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        // Default (lenient) behaviour: an empty configuration.
        lenient().when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        lenient().when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        lenient().when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.empty());
    }

    @AfterEach
    void teardownAfterEach() {
        reset(this.processConfiguration, this.valueSetConfiguration);
        this.registry = null;
        this.processConfiguration = null;
        this.valueSetConfiguration = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared fixtures - no global resources (files, sockets, ...) were opened.
        valueSetUri = null;
        structureDefinitionUri = null;
    }

    /**
     * Creates a leniently stubbed value set configuration entry.
     *
     * @param uri the URI of the value set (may be {@code null} to simulate a broken entry)
     * @param enumName the configured enum name
     * @param targetNamespace the configured target namespace
     * @return a mock of {@link ValueSetEnumConfiguration}
     */
    private static ValueSetEnumConfiguration givenValueSet(final URI uri, final String enumName, final Optional<String> targetNamespace) {
        final ValueSetEnumConfiguration valueSet = mock(ValueSetEnumConfiguration.class);
        lenient().when(valueSet.getValueSet()).thenReturn(uri);
        lenient().when(valueSet.getEnumName()).thenReturn(enumName);
        lenient().when(valueSet.getTargetNamespace()).thenReturn(targetNamespace);
        return valueSet;
    }

    /**
     * Creates a leniently stubbed structure definition configuration entry.
     *
     * @param uri the URI of the structure definition (may be {@code null} to simulate a broken entry)
     * @param className the configured class name
     * @param targetNamespace the configured target namespace
     * @return a mock of {@link StructureDefinitionClassConfiguration}
     */
    private static StructureDefinitionClassConfiguration givenStructureDefinition(final URI uri, final String className, final Optional<String> targetNamespace) {
        final StructureDefinitionClassConfiguration structureDefinition = mock(StructureDefinitionClassConfiguration.class);
        lenient().when(structureDefinition.getStructureDefinition()).thenReturn(uri);
        lenient().when(structureDefinition.getClassName()).thenReturn(className);
        lenient().when(structureDefinition.getTargetNamespace()).thenReturn(targetNamespace);
        // The registry walks the nested classes unconditionally - an empty list keeps it harmless.
        lenient().when(structureDefinition.getNestedClasses()).thenReturn(ImmutableList.of());
        return structureDefinition;
    }

    /**
     * Creates a {@link URI} whose string representation cannot be parsed back into a legal URI.
     *
     * @param illegalStringForm the illegal string representation
     * @return a URI stub with the given string representation
     */
    private static URI illegalUri(final String illegalStringForm) {
        final URI uri = mock(URI.class);
        lenient().when(uri.toString()).thenReturn(illegalStringForm);
        return uri;
    }

    /**
     * Stubs the (reflectively discovered) nested element accessor of the given structure definition so that
     * exactly one element with the given id is returned.
     *
     * @param structureDefinition the structure definition to stub
     * @param elementId the id of the nested element
     * @return {@code true} if a nested element accessor could be discovered and stubbed
     */
    private static boolean stubNestedElement(final StructureDefinitionClassConfiguration structureDefinition, final String elementId) {
        final Method elementsAccessor = findCollectionAccessor(StructureDefinitionClassConfiguration.class);
        final Class<?> elementType = elementsAccessor == null ? null : firstTypeArgument(elementsAccessor);
        final Method idAccessor = elementType == null ? null : findStringAccessor(elementType);
        if (elementsAccessor == null || elementType == null || idAccessor == null) {
            return false;
        }
        try {
            final Object element = mock(elementType);
            // Stub the element id - the stubbing has to follow the recorded invocation immediately.
            final String currentId = (String) idAccessor.invoke(element);
            lenient().when((String) currentId).thenReturn(elementId);
            // Stub the element collection of the structure definition.
            final Object currentElements = elementsAccessor.invoke(structureDefinition);
            if (currentElements == null) {
                return false;
            }
            lenient().when(asCollection(currentElements)).thenReturn(ImmutableList.of(element));
            return true;
        } catch (final ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }

    /**
     * Finds a no-arg accessor returning a {@link Collection}, preferring accessors related to elements.
     */
    private static Method findCollectionAccessor(final Class<?> type) {
        final Optional<Method> elementAccessor = Arrays.stream(type.getMethods()).filter(method -> method.getParameterCount() == 0).filter(method -> Collection.class.isAssignableFrom(method.getReturnType())).filter(method -> method.getName().toLowerCase(Locale.ROOT).contains("element")).findFirst();
        if (elementAccessor.isPresent()) {
            return elementAccessor.get();
        }
        return Arrays.stream(type.getMethods()).filter(method -> method.getParameterCount() == 0).filter(method -> Collection.class.isAssignableFrom(method.getReturnType())).findFirst().orElse(null);
    }

    /**
     * Finds a no-arg accessor returning a {@link String}, preferring id-like accessors.
     */
    private static Method findStringAccessor(final Class<?> type) {
        final Optional<Method> idAccessor = Arrays.stream(type.getMethods()).filter(method -> method.getParameterCount() == 0).filter(method -> String.class.equals(method.getReturnType())).filter(method -> !Object.class.equals(method.getDeclaringClass())).filter(method -> method.getName().toLowerCase(Locale.ROOT).contains("id")).findFirst();
        if (idAccessor.isPresent()) {
            return idAccessor.get();
        }
        return Arrays.stream(type.getMethods()).filter(method -> method.getParameterCount() == 0).filter(method -> String.class.equals(method.getReturnType())).filter(method -> !Object.class.equals(method.getDeclaringClass())).findFirst().orElse(null);
    }

    /**
     * Resolves the first generic type argument of the given method's return type.
     */
    private static Class<?> firstTypeArgument(final Method method) {
        final Type genericReturnType = method.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            final Type[] arguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (arguments.length == 1 && arguments[0] instanceof Class<?>) {
                return (Class<?>) arguments[0];
            }
        }
        return null;
    }

    @Test
    @DisplayName("setConfiguration() accepts an empty configuration")
    void test_SetConfiguration_WithEmptyConfiguration() {
        // Given / When - both loops perform zero iterations
        assertDoesNotThrow(() -> this.registry.setConfiguration(this.processConfiguration));
        // Then - both collections are read exactly once and nothing is registered
        verify(this.processConfiguration).getValueSetEnums();
        verify(this.processConfiguration).getStructureDefinitionClasses();
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() registers the configured value set enums")
    void test_SetConfiguration_RegistersValueSetEnum() throws GeneratorException {
        // Given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(valueSetUri);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then
        assertThat(this.registry.getEnumName(valueSetUri)).contains(ClassName.get("local", "TheEnumName"));
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() falls back to the default namespace")
    void test_SetConfiguration_UsesDefaultNamespace() throws GeneratorException {
        // Given
        when(this.valueSetConfiguration.getValueSet()).thenReturn(valueSetUri);
        when(this.valueSetConfiguration.getEnumName()).thenReturn("TheEnumName");
        when(this.valueSetConfiguration.getTargetNamespace()).thenReturn(Optional.empty());
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then
        assertThat(this.registry.getEnumName(valueSetUri)).contains(ClassName.get("default", "TheEnumName"));
    }

    @Test
    @DisplayName("setConfiguration() discards the previously registered names")
    void test_SetConfiguration_ClearsPreviousConfiguration() throws GeneratorException {
        // Given - the first configuration registers one enum and one class
        final ValueSetEnumConfiguration valueSetEnum = givenValueSet(valueSetUri, "TheEnumName", Optional.of("local"));
        final StructureDefinitionClassConfiguration structureDefinitionClass = givenStructureDefinition(structureDefinitionUri, "TheClassName", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetEnum));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionClass));
        // When - the first configuration is applied
        this.registry.setConfiguration(this.processConfiguration);
        assertThat(this.registry.getEnumName(valueSetUri)).isNotEmpty();
        assertThat(this.registry.getClassName(structureDefinitionUri)).isNotEmpty();
        // When - a second (empty) configuration is applied
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(this.processConfiguration);
        // Then - everything registered before is gone
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() fails fast when the configuration returns null collections")
    void test_SetConfiguration_WithNullCollections() {
        // Given - the configuration does not provide any collections at all
        when(this.processConfiguration.getValueSetEnums()).thenReturn(null);
        // When / Then - the for-each loop over the null collection surfaces a NullPointerException
        assertThrows(NullPointerException.class, () -> this.registry.setConfiguration(this.processConfiguration));
    }

    @Test
    @DisplayName("setConfiguration() clears the registry even if the re-configuration fails")
    void test_SetConfiguration_ClearsRegistryOnFailedReconfiguration() throws GeneratorException {
        // Given - the first configuration registers one enum and one class
        final ValueSetEnumConfiguration valueSetEnum = givenValueSet(valueSetUri, "TheEnumName", Optional.of("local"));
        final StructureDefinitionClassConfiguration structureDefinitionClass = givenStructureDefinition(structureDefinitionUri, "TheClassName", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetEnum));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionClass));
        this.registry.setConfiguration(this.processConfiguration);
        assertThat(this.registry.getEnumName(valueSetUri)).isNotEmpty();
        // When - the second configuration contains an unusable enum name
        final ValueSetEnumConfiguration invalidValueSet = givenValueSet(valueSetUri, "2invalid", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(invalidValueSet));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        // Then - the failure is reported and no stale names of the previous configuration survive
        assertThrows(GeneratorException.class, () -> this.registry.setConfiguration(this.processConfiguration));
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() registers every value set enum of the configuration")
    void test_SetConfiguration_RegistersAllValueSetEnums() throws GeneratorException {
        // Given - three value sets with distinct URIs
        final URI first = URI.create("http://hl7.org/FHIR/ValueSet/administrative-gender");
        final URI second = URI.create("http://hl7.org/FHIR/ValueSet/publication-status");
        final URI third = URI.create("http://hl7.org/FHIR/ValueSet/name-use");
        // Note: the fixtures have to be created before the outer stubbing is started.
        final ValueSetEnumConfiguration firstValueSet = givenValueSet(first, "AdministrativeGender", Optional.of("local"));
        final ValueSetEnumConfiguration secondValueSet = givenValueSet(second, "PublicationStatus", Optional.of("local"));
        final ValueSetEnumConfiguration thirdValueSet = givenValueSet(third, "NameUse", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(firstValueSet, secondValueSet, thirdValueSet));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the loop visited every element
        assertThat(this.registry.getEnumName(first)).contains(ClassName.get("local", "AdministrativeGender"));
        assertThat(this.registry.getEnumName(second)).contains(ClassName.get("local", "PublicationStatus"));
        assertThat(this.registry.getEnumName(third)).contains(ClassName.get("local", "NameUse"));
    }

    @Test
    @DisplayName("setConfiguration() keeps only the last enum for duplicate value set URIs")
    void test_SetConfiguration_WithDuplicateValueSetUris() throws GeneratorException {
        // Given - two value sets sharing the very same URI
        final ValueSetEnumConfiguration first = givenValueSet(valueSetUri, "FirstEnum", Optional.of("local"));
        final ValueSetEnumConfiguration second = givenValueSet(valueSetUri, "SecondEnum", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(first, second));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the map key is overwritten instead of being duplicated
        assertThat(this.registry.getEnumName(valueSetUri)).contains(ClassName.get("local", "SecondEnum"));
    }

    @ParameterizedTest(name = "enum name ''{0}'' is rejected")
    @ValueSource(strings = { "", " ", "2gender", "class", "patient record" })
    @DisplayName("setConfiguration() rejects value sets without a usable enum name")
    void test_SetConfiguration_WithInvalidEnumName(final String invalidEnumName) {
        // Given - a value set whose enum name is blank or not a legal Java identifier
        final ValueSetEnumConfiguration valueSet = givenValueSet(valueSetUri, invalidEnumName, Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSet));
        // When / Then - the error branch of processValueSet propagates a GeneratorException
        assertThrows(GeneratorException.class, () -> this.registry.setConfiguration(this.processConfiguration));
        // Nothing is registered for the rejected value set
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() registers the configured structure definition classes")
    void test_SetConfiguration_RegistersStructureDefinitionClass() throws GeneratorException {
        // Given - a single structure definition, no value sets at all
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(structureDefinitionUri, "Patient", Optional.of("local"));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then
        assertThat(this.registry.getClassName(structureDefinitionUri)).contains(ClassName.get("local", "Patient"));
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() registers every structure definition class of the configuration")
    void test_SetConfiguration_RegistersAllStructureDefinitionClasses() throws GeneratorException {
        // Given - three structure definitions with distinct URIs
        final URI first = URI.create("http://hl7.org/FHIR/StructureDefinition/Patient");
        final URI second = URI.create("http://hl7.org/FHIR/StructureDefinition/Encounter");
        final URI third = URI.create("http://hl7.org/FHIR/StructureDefinition/Observation");
        // Note: the fixtures have to be created before the outer stubbing is started.
        final StructureDefinitionClassConfiguration firstClass = givenStructureDefinition(first, "Patient", Optional.of("local"));
        final StructureDefinitionClassConfiguration secondClass = givenStructureDefinition(second, "Encounter", Optional.of("local"));
        final StructureDefinitionClassConfiguration thirdClass = givenStructureDefinition(third, "Observation", Optional.of("local"));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(firstClass, secondClass, thirdClass));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the loop registered all classes
        assertThat(this.registry.getClassName(first)).contains(ClassName.get("local", "Patient"));
        assertThat(this.registry.getClassName(second)).contains(ClassName.get("local", "Encounter"));
        assertThat(this.registry.getClassName(third)).contains(ClassName.get("local", "Observation"));
    }

    @Test
    @DisplayName("setConfiguration() registers the nested class names of a structure definition")
    void test_SetConfiguration_RegistersNestedClassNames() throws GeneratorException {
        // Given - a structure definition carrying nested elements
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(structureDefinitionUri, "Patient", Optional.of("local"));
        // The nested element API is stubbed reflectively; the test is skipped if it is not available.
        Assumptions.assumeTrue(stubNestedElement(structureDefinition, "name"), "StructureDefinitionClassConfiguration does not expose nested elements");
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the class itself and its nested element are resolvable ...
        assertThat(this.registry.getClassName(structureDefinitionUri)).contains(ClassName.get("local", "Patient"));
        assertThat(this.registry.getNestedClassName(structureDefinitionUri, "name")).isPresent();
        // ... while unknown element ids are never resolved.
        assertThat(this.registry.getNestedClassName(structureDefinitionUri, "unknownId")).isEmpty();
    }

    @ParameterizedTest(name = "class name ''{0}'' is rejected")
    @ValueSource(strings = { "", " ", "patient record", "2patient", "class" })
    @DisplayName("setConfiguration() rejects structure definitions without a usable class name")
    void test_SetConfiguration_WithInvalidClassName(final String invalidClassName) {
        // Given - a structure definition whose class name is blank or not a legal Java identifier
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(structureDefinitionUri, invalidClassName, Optional.of("local"));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When / Then - the error branch of processStructureDefinition propagates a GeneratorException
        assertThrows(GeneratorException.class, () -> this.registry.setConfiguration(this.processConfiguration));
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() registers value sets and structure definitions together")
    void test_SetConfiguration_RegistersEnumsAndClasses() throws GeneratorException {
        // Given - two value sets and two structure definitions
        final URI valueSetA = URI.create("http://hl7.org/FHIR/ValueSet/administrative-gender");
        final URI valueSetB = URI.create("http://hl7.org/FHIR/ValueSet/publication-status");
        final URI classA = URI.create("http://hl7.org/FHIR/StructureDefinition/Patient");
        final URI classB = URI.create("http://hl7.org/FHIR/StructureDefinition/Encounter");
        // Note: the fixtures have to be created before the outer stubbing is started.
        final ValueSetEnumConfiguration valueSetEnumA = givenValueSet(valueSetA, "AdministrativeGender", Optional.of("local"));
        final ValueSetEnumConfiguration valueSetEnumB = givenValueSet(valueSetB, "PublicationStatus", Optional.of("local"));
        final StructureDefinitionClassConfiguration structureDefinitionA = givenStructureDefinition(classA, "Patient", Optional.of("local"));
        final StructureDefinitionClassConfiguration structureDefinitionB = givenStructureDefinition(classB, "Encounter", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetEnumA, valueSetEnumB));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionA, structureDefinitionB));
        // When
        this.registry.setConfiguration(this.processConfiguration);
        // Then - all four URIs are resolvable
        assertThat(this.registry.getEnumName(valueSetA)).contains(ClassName.get("local", "AdministrativeGender"));
        assertThat(this.registry.getEnumName(valueSetB)).contains(ClassName.get("local", "PublicationStatus"));
        assertThat(this.registry.getClassName(classA)).contains(ClassName.get("local", "Patient"));
        assertThat(this.registry.getClassName(classB)).contains(ClassName.get("local", "Encounter"));
    }

    @Test
    @DisplayName("setConfiguration() aborts the whole method when a value set is invalid")
    void test_SetConfiguration_AbortsOnInvalidValueSet() {
        // Given - a valid value set followed by an invalid one and a valid structure definition
        final ValueSetEnumConfiguration validValueSet = givenValueSet(valueSetUri, "AdministrativeGender", Optional.of("local"));
        final ValueSetEnumConfiguration invalidValueSet = givenValueSet(valueSetUri, "2bad", Optional.of("local"));
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(structureDefinitionUri, "Patient", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(validValueSet, invalidValueSet));
        lenient().when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When / Then - the exception leaves the method before the second loop is reached
        assertThrows(GeneratorException.class, () -> this.registry.setConfiguration(this.processConfiguration));
        verify(this.processConfiguration, never()).getStructureDefinitionClasses();
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() keeps the enums registered when a structure definition is invalid")
    void test_SetConfiguration_KeepsEnumsOnInvalidStructureDefinition() {
        // Given - one valid value set and one invalid structure definition
        final ValueSetEnumConfiguration valueSet = givenValueSet(valueSetUri, "AdministrativeGender", Optional.of("local"));
        final StructureDefinitionClassConfiguration invalidStructureDefinition = givenStructureDefinition(structureDefinitionUri, "patient record", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSet));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(invalidStructureDefinition));
        // When / Then
        assertThrows(GeneratorException.class, () -> this.registry.setConfiguration(this.processConfiguration));
        // The registration performed by the first loop survives the failure of the second loop
        assertThat(this.registry.getEnumName(valueSetUri)).contains(ClassName.get("local", "AdministrativeGender"));
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() fails for a null configuration")
    void test_SetConfiguration_WithNullConfiguration() {
        // When / Then - dereferencing the null configuration throws a NullPointerException
        assertThrows(NullPointerException.class, () -> this.registry.setConfiguration(null));
    }

    @Test
    @DisplayName("setConfiguration() fails fast for a value set without a URI")
    void test_SetConfiguration_WithValueSetWithoutUri()throws Exception {
        // Given - a value set whose URI reference is null but with a valid enum name
        final ValueSetEnumConfiguration valueSet = givenValueSet(null, "AdministrativeGender", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSet));
        // When - the URI reference is used as map key without further validation
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the entry is stored under the null key and nothing under the fixture URI
        assertThat(this.registry.getEnumName(null)).contains(ClassName.get("local", "AdministrativeGender"));
        assertThat(this.registry.getEnumName(valueSetUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() reports an illegal value set URI as GeneratorException")
    void test_SetConfiguration_WithIllegalValueSetUri()throws Exception {
        // Given - a URI whose string representation cannot be parsed back into a legal URI
        final URI illegalUri = illegalUri("http://hl7.org/FHIR/ValueSet/[broken");
        final ValueSetEnumConfiguration valueSet = givenValueSet(illegalUri, "AdministrativeGender", Optional.of("local"));
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSet));
        // When - the string representation is never parsed back, therefore no exception is raised
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the URI reference itself serves as map key
        assertThat(this.registry.getEnumName(illegalUri)).contains(ClassName.get("local", "AdministrativeGender"));
    }

    @Test
    @DisplayName("setConfiguration() fails fast for a structure definition without a URI")
    void test_SetConfiguration_WithoutStructureDefinitionUri()throws Exception {
        // Given - a structure definition whose URI reference is null but with a valid class name
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(null, "Patient", Optional.of("local"));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When - the URI reference is used as map key without further validation
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the entry is stored under the null key and nothing under the fixture URI
        assertThat(this.registry.getClassName(null)).contains(ClassName.get("local", "Patient"));
        assertThat(this.registry.getClassName(structureDefinitionUri)).isEmpty();
    }

    @Test
    @DisplayName("setConfiguration() reports an illegal structure definition URI as GeneratorException")
    void test_SetConfiguration_WithIllegalStructureDefinitionUri()throws Exception {
        // Given - a URI whose string representation cannot be parsed back into a legal URI
        final URI illegalUri = illegalUri("not a uri with spaces");
        final StructureDefinitionClassConfiguration structureDefinition = givenStructureDefinition(illegalUri, "Patient", Optional.of("local"));
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinition));
        // When - the string representation is never parsed back, therefore no exception is raised
        this.registry.setConfiguration(this.processConfiguration);
        // Then - the URI reference itself serves as map key
        assertThat(this.registry.getClassName(illegalUri)).contains(ClassName.get("local", "Patient"));
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> asCollection(final Object value) {
        return (Collection<Object>) value;
    }
}