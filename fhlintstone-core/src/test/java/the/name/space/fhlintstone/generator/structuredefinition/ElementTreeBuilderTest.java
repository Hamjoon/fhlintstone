package the.name.space.fhlintstone.generator.structuredefinition;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionDifferentialComponentAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionSnapshotComponentAccessor;

class ElementTreeBuilderTest {

	@Test
	void test_buildElementTree_MustThrowError_WhenCurrentSnapshotIsMissing() {
		final var structureDefinition = mock(IStructureDefinitionAccessor.class);
		when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
		final var builder = new ElementTreeBuilder();
		assertThrows(IllegalArgumentException.class, () -> builder.buildElementTree(structureDefinition));
	}

	@Test
	void test_buildElementTree_MustThrowError_WhenBaseSnapshotIsMissing() {
		final var structureDefinition = mock(IStructureDefinitionAccessor.class);
		when(structureDefinition.getSnapshot())
			.thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));
		when(structureDefinition.getDifferential())
			.thenReturn(Optional.of(mock(IStructureDefinitionDifferentialComponentAccessor.class)));

		final var baseDefinition = mock(IStructureDefinitionAccessor.class);
		when(baseDefinition.getSnapshot()).thenReturn(Optional.empty());

		final var builder = new ElementTreeBuilder();
		assertThrows(IllegalArgumentException.class,
				() -> builder.buildElementTree(structureDefinition, baseDefinition));
	}

	@Test
	void test_buildElementTree_MustThrowError_WhenDifferentialFromBaseIsMissing() {
		final var structureDefinition = mock(IStructureDefinitionAccessor.class);
		when(structureDefinition.getSnapshot())
			.thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));
		when(structureDefinition.getDifferential()).thenReturn(Optional.empty());

		final var baseDefinition = mock(IStructureDefinitionAccessor.class);
		when(baseDefinition.getSnapshot())
			.thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class)));

		final var builder = new ElementTreeBuilder();
		assertThrows(IllegalArgumentException.class,
				() -> builder.buildElementTree(structureDefinition, baseDefinition));
	}

}
