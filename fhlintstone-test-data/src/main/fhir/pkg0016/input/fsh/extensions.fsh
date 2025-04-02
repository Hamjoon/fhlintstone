Extension: TestExtensionSimple
Id: test-extension-simple
Context: Patient
Title: "Simple Extension"
Description: "Simple Extension"
* ^url = "http://fhlintstone.org/test/pkg0016/test-extension-simple"
* value[x] 0..1
* value[x] only string

Extension: TestExtensionComplex
Id: test-extension-complex
Context: Patient
Title: "Complex Extension"
Description: "Complex Extension"
* ^url = "http://fhlintstone.org/test/pkg0016/test-extension-complex"
* extension contains 
    fieldFoo 0..* and
    fieldBar 0..1
* extension[fieldFoo].value[x] only Period
* extension[fieldBar].value[x] only Coding

