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
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class ConstantGeneratorTest {

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IFilterCalculator filterCalculator;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        when(this.frameworkTypeLocator.getCodingType()).thenReturn(ClassName.get(Coding.class));
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_GenerateEnumConstants_IncludeOnly_WithSelectedCodes() throws GeneratorException {

        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
        final var conceptDefinitionComponent2 = mockConceptDefinitionComponentAccessor("two", "The Number Two");
        final var conceptDefinitionComponent3 = mockConceptDefinitionComponentAccessor("three", "The Number Three");
        final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
        final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getConcept())
                .thenReturn(ImmutableList.of(
                        conceptDefinitionComponent1,
                        conceptDefinitionComponent2,
                        conceptDefinitionComponent3,
                        conceptDefinitionComponent4,
                        conceptDefinitionComponent5));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);
        /*
         * Testing the correct selection of displays
         * If the value set concept provides it's own display, this value should be used.
         * If the value set concept doesn't provide a display, the display of it's related code system concept should be used.
         */
        final var conceptReferenceComponent1 =
                mockConceptReferenceComponent("one", Optional.of("Overwritten display 1"));
        final var conceptReferenceComponent2 = mockConceptReferenceComponent("two", Optional.empty());
        final var conceptReferenceComponent3 =
                mockConceptReferenceComponent("three", Optional.of("Overwritten display 2"));

        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept())
                .thenReturn(ImmutableList.of(
                        conceptReferenceComponent1, conceptReferenceComponent2, conceptReferenceComponent3));

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        final var valueSetAccessor = mock(IValueSetAccessor.class);
        when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(valueSetAccessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(valueSetAccessor.getCompose()).thenReturn(Optional.of(composeComponent));

        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(valueSetAccessor);

        assertThat(constants).hasSize(3);

        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getConstantName()).isEqualTo("ONE");
        assertThat(constant1.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant1.get().getDisplay()).hasValue("Overwritten display 1");

        final var constant2 =
                constants.stream().filter(c -> c.getCode().equals("two")).findAny();
        assertThat(constant2).isPresent();
        assertThat(constant2.get().getConstantName()).isEqualTo("TWO");
        assertThat(constant2.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant2.get().getDisplay()).hasValue("The Number Two");

        final var constant3 =
                constants.stream().filter(c -> c.getCode().equals("three")).findAny();
        assertThat(constant3).isPresent();
        assertThat(constant3.get().getConstantName()).isEqualTo("THREE");
        assertThat(constant3.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant3.get().getDisplay()).hasValue("Overwritten display 2");
    }

    @Test
    void test_GenerateEnumConstants_IncludeOnly_WithAllCodes() throws GeneratorException {

        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
        final var conceptDefinitionComponent2 = mockConceptDefinitionComponentAccessor("two", "The Number Two");
        final var conceptDefinitionComponent3 = mockConceptDefinitionComponentAccessor("three", "The Number Three");
        final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
        final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getConcept())
                .thenReturn(ImmutableList.of(
                        conceptDefinitionComponent1,
                        conceptDefinitionComponent2,
                        conceptDefinitionComponent3,
                        conceptDefinitionComponent4,
                        conceptDefinitionComponent5));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);

        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(accessor.getCompose()).thenReturn(Optional.of(composeComponent));

        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(accessor);

        assertThat(constants).hasSize(5);

        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getConstantName()).isEqualTo("ONE");
        assertThat(constant1.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant1.get().getDisplay()).hasValue("The Number One");

        final var constant2 =
                constants.stream().filter(c -> c.getCode().equals("two")).findAny();
        assertThat(constant2).isPresent();
        assertThat(constant2.get().getConstantName()).isEqualTo("TWO");
        assertThat(constant2.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant2.get().getDisplay()).hasValue("The Number Two");

        final var constant3 =
                constants.stream().filter(c -> c.getCode().equals("three")).findAny();
        assertThat(constant3).isPresent();
        assertThat(constant3.get().getConstantName()).isEqualTo("THREE");
        assertThat(constant3.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant3.get().getDisplay()).hasValue("The Number Three");

        final var constant4 =
                constants.stream().filter(c -> c.getCode().equals("four")).findAny();
        assertThat(constant4).isPresent();
        assertThat(constant4.get().getConstantName()).isEqualTo("FOUR");
        assertThat(constant4.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant4.get().getDisplay()).hasValue("The Number Four");

        final var constant5 =
                constants.stream().filter(c -> c.getCode().equals("five")).findAny();
        assertThat(constant5).isPresent();
        assertThat(constant5.get().getConstantName()).isEqualTo("FIVE");
        assertThat(constant5.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant5.get().getDisplay()).hasValue("The Number Five");
    }

    /*
     * Testcase for when a ValueSet's include section only contains a reference to
     * another ValueSet
     */
    @Test
    void test_GenerateEnumConstants_IncludeOnly_WithOneValueSetReference() throws GeneratorException {
        // SETUP
        // Set up the CodeSystem that is returned by the referenced ValueSet
        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
        final var conceptDefinitionComponent2 =
                mockConceptDefinitionComponentAccessor("two-with.special", "The Number Two");
        final var conceptDefinitionComponent3 =
                mockConceptDefinitionComponentAccessor("three with blanks", "The Number Three");
        final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
        final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getConcept())
                .thenReturn(ImmutableList.of(
                        conceptDefinitionComponent1,
                        conceptDefinitionComponent2,
                        conceptDefinitionComponent3,
                        conceptDefinitionComponent4,
                        conceptDefinitionComponent5));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);

        // Set up the Include and compose section of the referenced ValueSet
        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        // Set up the referenced ValueSet
        final var referencedValueSetUri = URI.create("http://the.referenced.value.set");
        final var referencedValueSetResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(referencedValueSetUri))
                .thenReturn(Optional.of(referencedValueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, referencedValueSetUri))
                .thenReturn(Optional.of(referencedValueSetResource));
        final var referencedValueSetTypeAccessor = mock(ICanonicalTypeAccessor.class);
        when(referencedValueSetTypeAccessor.getValue()).thenReturn(Optional.of(referencedValueSetUri.toString()));

        final var referencedValueSetAccessor = mock(IValueSetAccessor.class);
        when(referencedValueSetAccessor.getName()).thenReturn(Optional.of("ReferencedValueSet"));
        when(referencedValueSetAccessor.getUrl()).thenReturn(Optional.of(referencedValueSetUri.toString()));
        when(referencedValueSetAccessor.getDescription()).thenReturn(Optional.of("The ReferencedValueSet Description"));
        when(referencedValueSetAccessor.getCompose()).thenReturn(Optional.of(composeComponent));
        when(this.accessorProvider.provideValueSetAccessor(referencedValueSetResource))
                .thenReturn(referencedValueSetAccessor);

        // Set up the Include and compose section of the base ValueSet
        final var includeConceptSetComponent2 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent2.getSystem()).thenReturn(Optional.empty());
        when(includeConceptSetComponent2.getValueSet()).thenReturn(ImmutableList.of(referencedValueSetTypeAccessor));
        when(includeConceptSetComponent2.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent2.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent2 = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent2.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent2));
        when(composeComponent2.getExclude()).thenReturn(ImmutableList.of());

        // Set up the base ValueSet
        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(accessor.getCompose()).thenReturn(Optional.of(composeComponent2));

        // TEST
        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(accessor);

        // VERIFY
        assertThat(constants).hasSize(5);

        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getConstantName()).isEqualTo("ONE");
        assertThat(constant1.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant1.get().getDisplay()).hasValue("The Number One");

        final var constant2 = constants.stream()
                .filter(c -> c.getCode().equals("two-with.special"))
                .findAny();
        assertThat(constant2).isPresent();
        assertThat(constant2.get().getConstantName()).isEqualTo("TWO_WITH_SPECIAL");
        assertThat(constant2.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant2.get().getDisplay()).hasValue("The Number Two");

        final var constant3 = constants.stream()
                .filter(c -> c.getCode().equals("three with blanks"))
                .findAny();
        assertThat(constant3).isPresent();
        assertThat(constant3.get().getConstantName()).isEqualTo("THREE_WITH_BLANKS");
        assertThat(constant3.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant3.get().getDisplay()).hasValue("The Number Three");

        final var constant4 =
                constants.stream().filter(c -> c.getCode().equals("four")).findAny();
        assertThat(constant4).isPresent();
        assertThat(constant4.get().getConstantName()).isEqualTo("FOUR");
        assertThat(constant4.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant4.get().getDisplay()).hasValue("The Number Four");

        final var constant5 =
                constants.stream().filter(c -> c.getCode().equals("five")).findAny();
        assertThat(constant5).isPresent();
        assertThat(constant5.get().getConstantName()).isEqualTo("FIVE");
        assertThat(constant5.get().getSystem()).isEqualTo("http://the.code.system");
        assertThat(constant5.get().getDisplay()).hasValue("The Number Five");
    }

    @Test
    void test_GenerateEnumConstants_ResolvesVersion_NoCodeSystemVersionNoIncludeVersion() throws GeneratorException {
        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getVersion()).thenReturn(Optional.empty());
        when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(conceptDefinitionComponent1));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);

        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getVersion()).thenReturn(Optional.empty());
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(accessor.getCompose()).thenReturn(Optional.of(composeComponent));

        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(accessor);

        assertThat(constants).hasSize(1);
        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getVersion()).isEmpty();
    }

    @Test
    void test_GenerateEnumConstants_ResolvesVersion_UsesCodeSystemVersion() throws GeneratorException {
        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getVersion()).thenReturn(Optional.of("2.0.0"));
        when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(conceptDefinitionComponent1));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);

        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getVersion()).thenReturn(Optional.empty());
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(accessor.getCompose()).thenReturn(Optional.of(composeComponent));

        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(accessor);

        assertThat(constants).hasSize(1);
        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getVersion()).hasValue("2.0.0");
    }

    @Test
    void test_GenerateEnumConstants_ResolvesVersion_IncludeVersionTakesPrecedenceOverCodeSystemVersion()
            throws GeneratorException {
        final var codeSystemURI = URI.create("http://the.code.system");
        final var codeSystemResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
                .thenReturn(Optional.of(codeSystemResource));

        final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");

        final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
        when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
        when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
        when(codeSystemAccessor.getVersion()).thenReturn(Optional.of("2.0.0"));
        when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(conceptDefinitionComponent1));
        when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource))
                .thenReturn(codeSystemAccessor);

        final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
        when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
        when(includeConceptSetComponent1.getVersion()).thenReturn(Optional.of("1.0.0"));
        when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
        when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

        final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
        when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
        when(accessor.getCompose()).thenReturn(Optional.of(composeComponent));

        final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, this.filterCalculator);
        final var constants = generator.generateEnumConstants(accessor);

        assertThat(constants).hasSize(1);
        final var constant1 =
                constants.stream().filter(c -> c.getCode().equals("one")).findAny();
        assertThat(constant1).isPresent();
        assertThat(constant1.get().getVersion()).hasValue("1.0.0");
    }

    private IConceptDefinitionComponentAccessor mockConceptDefinitionComponentAccessor(String code, String display) {
        final var conceptDefinitionComponent1 = mock(IConceptDefinitionComponentAccessor.class);
        when(conceptDefinitionComponent1.getCode()).thenReturn(Optional.of(code));
        when(conceptDefinitionComponent1.getDisplay()).thenReturn(Optional.of(display));
        when(conceptDefinitionComponent1.getChildConcept()).thenReturn(ImmutableList.of());
        return conceptDefinitionComponent1;
    }

    private IConceptReferenceComponentAccessor mockConceptReferenceComponent(String code, Optional<String> display) {
        final var conceptReferenceComponent1 = mock(IConceptReferenceComponentAccessor.class);
        when(conceptReferenceComponent1.getCode()).thenReturn(Optional.of(code));
        when(conceptReferenceComponent1.getDisplay()).thenReturn(display);
        return conceptReferenceComponent1;
    }
}
