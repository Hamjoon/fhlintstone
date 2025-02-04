Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with some simple extensions"
* ^url = "http://the.name.space/fhlintstone/test/pkg0010/test-patient"

* extension contains
    TestExtensionString  named stringExt  0..* and
    TestExtensionDate    named dateExt    0..1 and
    TestExtensionInteger named integerExt 1..* and
    TestExtensionBoolean named booleanExt 1..1
