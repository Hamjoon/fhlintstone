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
package de.fhlintstone.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Main class of the command line application.
 * This application uses <a href="https://picocli.info/#_subcommands">subcommands</a>, so the actual implementation
 * is contained in the referred subcommand implementation classes.
 */
@Command(
        name = "fhlintstone",
        description = "Fhlintstone command line interface",
        subcommands = {GenerateCodeCommand.class})
public class CommandLineProcessor {

    /** Create a new instance of CommandLineProcessor */
    public CommandLineProcessor() {
        // Default constructor with generated JavaDoc
    }

    /**
     * Entry point for the command line application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        final int exitCode = new CommandLine(CommandLineProcessor.class, new CommandLineFactory()).execute(args);
        System.exit(exitCode);
    }
}
