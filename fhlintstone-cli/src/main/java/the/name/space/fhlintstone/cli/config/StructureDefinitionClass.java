package the.name.space.fhlintstone.cli.config;

import java.net.URI;

import jakarta.xml.bind.annotation.XmlElement;
import the.name.space.fhlintstone.process.config.StructureClassInstantiation;

/**
 * This class describes the configuration used to generate an {@link Class} for a
 * FHIR <a href="https://hl7.org/fhir/structuredefinition.html">StructureDefinition</a>.
 */
public class StructureDefinitionClass {

	private URI structureDefinition = null;
	private String targetNamespace = null;
	private String className = null;
	private StructureClassInstantiation instantiation;

	/**
	 * @return the URI of the StructureDefinition
	 */
	@XmlElement(name = "structureDefinition")
	public URI getStructureDefinition() {
		return this.structureDefinition;
	}

	/**
	 * @param structureDefinition the URI of the StructureDefinition to set
	 */
	public void setStructureDefinition(URI structureDefinition) {
		this.structureDefinition = structureDefinition;
	}

	/**
	 * @return the target namespace
	 */
	@XmlElement(name = "targetNamespace")
	public String getTargetNamespace() {
		return this.targetNamespace;
	}

	/**
	 * @param targetNamespace the target namespace to set
	 */
	public void setTargetNamespace(String targetNamespace) {
		this.targetNamespace = targetNamespace;
	}

	/**
	 * @return the class name
	 */
	@XmlElement(name = "className")
	public String getClassName() {
		return this.className;
	}

	/**
	 * @param className the class name to set
	 */
	public void setClassName(String className) {
		this.className = className;
	}

	/**
	 * @return the instantiation mode
	 */
	@XmlElement(name = "instantiation")
	public StructureClassInstantiation getInstantiation() {
		return this.instantiation;
	}

	/**
	 * @param instantiation the instantiation mode to set
	 */
	public void setInstantiation(StructureClassInstantiation instantiation) {
		this.instantiation = instantiation;
	}



}
