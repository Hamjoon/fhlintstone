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
package de.fhlintstone.config.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.google.common.collect.ImmutableMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;

@Tag("UnitTest")
class ILoggingConfigTest {

    @Test
    void test_NONE_hasDefaultLevelInfo() {
        assertThat(ILoggingConfig.NONE.getDefaultLevel()).isEqualTo(Level.INFO);
    }

    @Test
    void test_NONE_hasNoClassLevels() {
        assertThat(ILoggingConfig.NONE.getClassLevels()).isEqualTo(ImmutableMap.of());
    }

    @Test
    void test_NONE_hasNoComment() {
        assertThat(ILoggingConfig.NONE.getComment()).isEmpty();
    }

    @Test
    void test_NONE_hasNoFieldCommentForValidFields() {
        assertThat(ILoggingConfig.NONE.getFieldComment("defaultLevel")).isEmpty();
        assertThat(ILoggingConfig.NONE.getFieldComment("classLevels")).isEmpty();
    }

    @Test
    void test_NONE_throwsOnUnknownFieldName() {
        assertThatIllegalArgumentException().isThrownBy(() -> ILoggingConfig.NONE.getFieldComment("bogus"));
    }
}
