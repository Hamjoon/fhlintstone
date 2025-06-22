Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient"
* ^url = "http://fhlintstone.de/test/pkg0020/test-patient"
* extension         contains TestExtensionPatient named patientExt 0..1
* name.extension    contains TestExtensionName    named nameExt    0..1
* contact.extension contains TestExtensionContact named contactExt 0..1

Profile: TestAddress
Id: test-address
Parent: Address
Title: "Test Address"
Description: "Test Address"
* ^url = "http://fhlintstone.de/test/pkg0020/test-address"
* line 
  * extension contains
      $iso21090-ADXP-streetName named streetName 0..1 and
      $iso21090-ADXP-houseNumber named houseNumber 0..1 
