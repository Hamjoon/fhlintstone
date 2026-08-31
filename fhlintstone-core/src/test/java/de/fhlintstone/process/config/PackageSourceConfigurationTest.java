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

import de.fhlintstone.config.api.ISourceFHIRPackage;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class PackageSourceConfigurationTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(PackageSourceConfiguration.class).verify();
    }

    @Test
    void test_ImplementsISourceFHIRPackage() {
        assertThat(PackageSourceConfiguration.builder().build()).isInstanceOf(ISourceFHIRPackage.class);
    }

    @Test
    void test_GetComment_IsEmpty() {
        assertThat(PackageSourceConfiguration.builder().build().getComment()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithValidField_IsEmpty() {
        assertThat(PackageSourceConfiguration.builder().build().getFieldComment("sourceFile"))
                .isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var config = PackageSourceConfiguration.builder().build();
        assertThatIllegalArgumentException().isThrownBy(() -> config.getFieldComment("bogus"));
    }
}
