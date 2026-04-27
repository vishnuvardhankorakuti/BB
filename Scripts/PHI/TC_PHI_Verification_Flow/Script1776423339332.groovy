import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// ===================== CONFIG =====================
String LOGIN_TC_ID = 'Test Cases/Okta_Login/TC_Login_ValidCredentials'
int TIMEOUT = 30

// ===================== HELPERS =====================
TestObject makeTO(String id, String xpath) {
	TestObject to = new TestObject(id)
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

// ===================== TEST =====================
// 1) Login (Using your login script)
WebUI.callTestCase(findTestCase(LOGIN_TC_ID), [:], FailureHandling.STOP_ON_FAILURE)

// 2) Click on Members Menu (Dynamics left navigation)
TestObject navMembers = makeTO('dyn_nav_members', "//*[@role='treeitem' and normalize-space(.)='Members']")
WebUI.waitForElementClickable(navMembers, TIMEOUT)
WebUI.click(navMembers)

// 3) Click on any Member ID (currently first row; can be enhanced to random)
WebUI.waitForElementClickable(findTestObject('Members/lnk_MemberID_FirstRow'), TIMEOUT)
WebUI.click(findTestObject('Members/lnk_MemberID_FirstRow'))

// 4) Verify page is navigated to member screen
WebUI.waitForPageLoad(TIMEOUT)
String currentUrl = WebUI.getUrl()
WebUI.comment('Current URL: ' + currentUrl)
assert currentUrl.contains('pagetype=entityrecord') && currentUrl.contains('etn=bb_members') :
	'Not navigated to Member record screen (entityrecord bb_members).'

// 5) Click on PHI verification (top menu)
WebUI.waitForElementClickable(findTestObject('MemberDetails/TopMenu/mnu_PHI_Verification'), TIMEOUT)
WebUI.click(findTestObject('MemberDetails/TopMenu/mnu_PHI_Verification'))

// Wait for PHI dialog
CustomKeywords.'custom.PHI_Verification.waitForPhiDialog'(findTestObject('PHI/dlg_PHI_Verification'), TIMEOUT)

// 6) Search with text (parameterized)
CustomKeywords.'custom.PHI_Verification.searchMember'(findTestObject('PHI/txt_SearchMember'), searchText, true, TIMEOUT)

// 7) Click on View all Button
WebUI.waitForElementClickable(findTestObject('PHI/lnk_ViewAll'), TIMEOUT)
WebUI.click(findTestObject('PHI/lnk_ViewAll'))

// 8) Verify Next and previous buttons are working fine (based on counter)
CustomKeywords.'custom.PHI_Verification.verifyNextPrevious'(findTestObject('PHI/lnk_Next'), findTestObject('PHI/lnk_Previous'), TIMEOUT)

// 9) Select one record by clicking checkbox
CustomKeywords.'custom.PHI_Verification.clickRandomCheckboxInPhiDialog'()

// 10) Click on PHI verification button
WebUI.waitForElementClickable(findTestObject('PHI/btn_PHI_Verification_Submit'), TIMEOUT)
WebUI.click(findTestObject('PHI/btn_PHI_Verification_Submit'))
