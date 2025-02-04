package the.name.space.fhlintstone.cli.config;

import java.net.URI;

import jakarta.xml.bind.annotation.XmlElement;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public class ValueSetEnum {

	private URI valueSet = null;
	private String targetNamespace = null;
	private String enumName = null;

	/**
	 * @return the URI of the ValueSet
	 */
	@XmlElement(name = "valueSet")
	public URI getValueSet() {
		return this.valueSet;
	}

	/**
	 * @param valueSet the URI of the ValueSet to set
	 */
	public void setValueSet(URI valueSet) {
		this.valueSet = valueSet;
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
	 * @return the enum name
	 */
	@XmlElement(name = "enumName")
	public String getEnumName() {
		return this.enumName;
	}

	/**
	 * @param enumName the enum name to set
	 */
	public void setEnumName(String enumName) {
		this.enumName = enumName;
	}

}
