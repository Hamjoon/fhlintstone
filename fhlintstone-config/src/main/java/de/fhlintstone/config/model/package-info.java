/**
 * SnakeYAML-backed implementation of the configuration model.
 *
 * Each class in this package implements both the read-only ({@code de.fhlintstone.config.api}) and
 * the mutable ({@code de.fhlintstone.config.edit}) view of one configuration element, operating on a
 * shared SnakeYAML {@link org.yaml.snakeyaml.nodes.Node} subtree so that edits are immediately
 * visible through both views and structure/comments survive a load-edit-save roundtrip (ADR-03,
 * option O01). These classes are internal implementation details; the only supported way to obtain
 * an instance is {@code de.fhlintstone.config.io.IConfigurationRepository}.
 */
package de.fhlintstone.config.model;
