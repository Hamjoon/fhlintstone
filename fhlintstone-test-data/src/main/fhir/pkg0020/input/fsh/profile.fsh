Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient"
* ^url = "http://fhlintstone.org/test/pkg0020/test-patient"
* extension         contains TestExtensionPatient named patientExt 0..1
* name.extension    contains TestExtensionName    named nameExt    0..1
* contact.extension contains TestExtensionContact named contactExt 0..1
