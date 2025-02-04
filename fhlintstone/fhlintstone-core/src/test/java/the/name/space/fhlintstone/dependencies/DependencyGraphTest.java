package the.name.space.fhlintstone.dependencies;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class DependencyGraphTest {

	@Test
	void test_GetNode_ForExistingResource() {
		final var resource1 = mock(IBaseResource.class, "resource 1");
		final var node1 = mock(INode.class, "node 1");
		when(node1.getResource()).thenReturn(resource1);

		final var resource2 = mock(IBaseResource.class, "resource 2");
		final var node2 = mock(INode.class, "node 2");
		when(node2.getResource()).thenReturn(resource2);

		final var graph = new DependencyGraph(List.of(node1, node2), List.of());

		final var result1 = graph.getNode(resource1);
		assertTrue(result1.isPresent());
		assertSame(node1, result1.get());

		final var result2 = graph.getNode(resource2);
		assertTrue(result2.isPresent());
		assertSame(node2, result2.get());
	}

	@Test
	void test_GetNode_ForNonexistentResource() {
		final var resource1 = mock(IBaseResource.class, "resource 1");
		final var node1 = mock(INode.class, "node 1");
		when(node1.getResource()).thenReturn(resource1);

		final var resource2 = mock(IBaseResource.class, "resource 2");

		final var graph = new DependencyGraph(List.of(node1), List.of());

		final var result2 = graph.getNode(resource2);
		assertFalse(result2.isPresent());
	}

	@Test
	void test_GetNode_MustThrowException_ForDuplicateNode() {
		final var resource = mock(IBaseResource.class, "resource 1");

		final var node1 = mock(INode.class, "node 1");
		when(node1.getResource()).thenReturn(resource);

		final var node2 = mock(INode.class, "node 2");
		when(node2.getResource()).thenReturn(resource);

		final var graph = new DependencyGraph(List.of(node1, node2), List.of());

		assertThrows(IllegalStateException.class, () -> graph.getNode(resource));
	}

	@Test
	@Disabled("Test needs to be written")
	void testGetOrderedNodeList() {
		fail("Not yet implemented");
		// TODO implement this test
	}

}
