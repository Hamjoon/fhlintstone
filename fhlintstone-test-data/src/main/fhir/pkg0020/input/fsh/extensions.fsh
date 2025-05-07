Extension: TestExtensionPatient
Id: test-extension-patient
Context: Patient
Title: "Extension of Patient"
Description: "Simple Extension of Patient"
* ^url = "http://fhlintstone.org/test/pkg0020/test-extension-patient"
* value[x] 0..1
* value[x] only dateTime

Extension: TestExtensionName
Id: test-extension-name
Context: HumanName
Title: "Extension of HumanName"
Description: "Simple Extension of HumanName"
* ^url = "http://fhlintstone.org/test/pkg0020/test-extension-name"
* value[x] 0..1
* value[x] only string

Extension: TestExtensionContact
Id: test-extension-contact
Context: BackboneElement
Title: "Extension of Patient.contaxt"
Description: "Simple Extension of Patient.contact"
* ^url = "http://fhlintstone.org/test/pkg0020/test-extension-contact"
* value[x] 0..1
* value[x] only integer
