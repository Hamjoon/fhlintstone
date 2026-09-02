/**
 * Configuration file handling: loading and saving YAML configuration documents, and the supporting
 * variable substitution mechanism.
 *
 * {@link de.fhlintstone.config.io.IConfigurationRepository} is the sole entry point for obtaining a
 * {@code de.fhlintstone.config.edit.IMutableConfiguration} from a file (or writing one back to a
 * file); callers never construct {@code de.fhlintstone.config.model} classes directly.
 */
package de.fhlintstone.config.io;
