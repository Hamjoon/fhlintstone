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
package de.fhlintstone.process.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import de.fhlintstone.config.api.IValueSetRule;
import java.net.URI;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ValueSetEnumConfigurationTest {

    private static ValueSetEnumConfiguration.ValueSetEnumConfigurationBuilder aConfig() {
        return ValueSetEnumConfiguration.builder()
                .withValueSet(URI.create("http://example.org/valueset"))
                .withEnumName("ExampleValueSet");
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ValueSetEnumConfiguration.class).verify();
    }

    @Test
    void test_ImplementsIValueSetRule() {
        assertThat(aConfig().build()).isInstanceOf(IValueSetRule.class);
    }

    @Test
    void test_GetCanonicalURI_ReturnsValueSetField() {
        final var uri = URI.create("http://example.org/valueset");
        final var config = ValueSetEnumConfiguration.builder()
                .withValueSet(uri)
                .withEnumName("ExampleValueSet")
                .build();
        assertThat(config.getCanonicalURI()).isEqualTo(uri);
    }

    @Test
    @SuppressWarnings("deprecation")
    void test_GetValueSet_DelegatesToGetCanonicalURI() {
        final var config = aConfig().build();
        assertThat(config.getValueSet()).isEqualTo(config.getCanonicalURI());
    }

    @Test
    void test_GetComment_IsEmpty() {
        assertThat(aConfig().build().getComment()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithValidField_IsEmpty() {
        final var config = aConfig().build();
        assertThat(config.getFieldComment("canonicalURI")).isEmpty();
        assertThat(config.getFieldComment("targetNamespace")).isEmpty();
        assertThat(config.getFieldComment("enumName")).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var config = aConfig().build();
        assertThatIllegalArgumentException().isThrownBy(() -> config.getFieldComment("bogus"));
    }
}
