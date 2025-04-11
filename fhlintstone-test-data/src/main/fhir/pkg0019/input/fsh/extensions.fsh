Extension: TestExtensionParent
Id: test-extension-parent
Context: Patient
Title: "Extension of Parent"
Description: "Extension of Parent"
* ^url = "http://fhlintstone.org/test/pkg0019/test-extension-parent"
* value[x] 0..1
* value[x] only string

Extension: TestExtensionChild
Id: test-extension-child
Context: Patient
Title: "Extension of Child"
Description: "Extension of Child"
* ^url = "http://fhlintstone.org/test/pkg0019/test-extension-child"
* value[x] 0..1
* value[x] only string

