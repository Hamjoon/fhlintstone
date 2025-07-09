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

import com.ibm.icu.util.Calendar;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import org.hl7.fhir.utilities.npm.NpmPackage;

/**
 * Auxiliary methods for all tests.
 */
public class TestUtilities {

    private static final String TEST_PACKAGE_FILE = "target/maven-shared-archive-resources/test-data-pkg0024.tgz";

    private TestUtilities() {
        // do not instantiate
    }

    /**
     * Reads the contents of a resource file from the NPM package file.
     * @param fileName the name of the file to read
     * @return the contents of the file, if it could be read
     */
    public static String readResource(String fileName) {
        try (var fileInputStream = new FileInputStream(TEST_PACKAGE_FILE)) {
            // prepare access to contents and check folder structure
            final var npmPackage = NpmPackage.fromPackage(fileInputStream);
            final var inputStream = npmPackage.loadResource(fileName);
            final var resourceContents = new String(inputStream.readAllBytes());
            return resourceContents;
        } catch (final IOException e) {
            throw new RuntimeException("Unable to load pre-generated demo resource", e);
        }
    }

    /**
     * Utility method to generate a "legacy" {@link Date} (still used by the HAPI
     * structures).
     * @param year the year to set
     * @param month  the month to set
     * @param day the day to set
     * @return the date containing the values specified
     */
    public static Date getDate(final int year, final int month, final int day) {
        return getDate(year, month, day, 0, 0, 0);
    }
    /**
     * Utility method to generate a "legacy" {@link Date} (still used by the HAPI
     * structures).
     * @param year the year to set
     * @param month  the month to set
     * @param day the day to set
     * @param hour the hour to set
     * @param minute the minute to set
     * @param second the second to set
     * @return the date containing the values specified
     */
    public static Date getDate(final int year, final int month, final int day, int hour, int minute, int second) {
        final var date = Calendar.getInstance();
        date.setTimeInMillis(0);
        final var stupidMonth =
                month - 1; // because some "§$"§$$$"!!! thought that zero-based months would be a great idea
        date.set(year, stupidMonth, day, hour, minute, second);
        return date.getTime();
    }
}
