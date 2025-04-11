Profile: TestPatientParent
Id: test-patient-parent
Parent: Patient
Title: "Parent Patient"
Description: "Parent Patient (first level of derivation)"
* ^url = "http://fhlintstone.org/test/pkg0019/test-patient-parent"
* extension contains
    TestExtensionParent named extParent 0..1

Profile: TestPatientChild
Id: test-patient-child
Parent: TestPatientParent
Title: "Child Patient"
Description: "Child Patient (second level of derivation)"
* ^url = "http://fhlintstone.org/test/pkg0019/test-patient-child"
* extension contains
    TestExtensionChild named extChild 0..1

