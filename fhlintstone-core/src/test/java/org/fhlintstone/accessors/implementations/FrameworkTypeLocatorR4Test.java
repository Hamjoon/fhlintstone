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
package org.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;

import com.palantir.javapoet.ClassName;
import org.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class FrameworkTypeLocatorR4Test {

    MockitoSession mockito;

    @Mock
    IContextProvider contextProvider;

    FrameworkTypeLocatorR4 locator;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_DirectSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)))
                .isTrue();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_NestedSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(CodeType.class)))
                .isTrue();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_NonSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(Patient.class)))
                .isFalse();
    }
}
