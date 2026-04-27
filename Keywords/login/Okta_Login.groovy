package login

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable
import utils.FailureUtils
import utils.BrowserUtils

public class Okta_Login {

	@Keyword
	def Okta_login(String username, String password, String appName, String environment) {
		
		//new BrowserUtils().openBrowser(GlobalVariable.oktaBaseUrl)
		// Utility to stop execution with a clear message (and screenshot if enabled)
		//FailureUtils fail = new FailureUtils()
		new BrowserUtils().openFreshSessionAndNavigate(GlobalVariable.oktaBaseUrl)
		
		// ===== 3) Maximize window =====
		WebUI.maximizeWindow()

		//WebUI.delay(2)

		WaitforOktaLoginPagetoLoad(findTestObject('Object Repository/OktaLogin/input_Username'))

		WebUI.setText(findTestObject('Object Repository/OktaLogin/input_Username'), '')
		WebUI.setText(findTestObject('Object Repository/OktaLogin/input_Username'), username)

		if (WebUI.waitForElementVisible(findTestObject('Object Repository/OktaLogin/btn_Next'), GlobalVariable.S_Delay)) {
			WebUI.enhancedClick(findTestObject('Object Repository/OktaLogin/btn_Next'))
		}

		if (WebUI.waitForElementVisible(findTestObject('Object Repository/OktaLogin/input_Password'), GlobalVariable.L_Delay)) {

			WebUI.setText(findTestObject('Object Repository/OktaLogin/input_Password'), '')
			WebUI.setEncryptedText(findTestObject('Object Repository/OktaLogin/input_Password'), password)
			WebUI.enhancedClick(findTestObject('Object Repository/OktaLogin/btn_Verify'))

			WebUI.delay(GlobalVariable.M_Delay)

			TestObject appTile = findTestObject('Object Repository/OktaAppDashboard/tile_AppName', ['appTitle': appName])

			if (WebUI.waitForElementVisible(appTile, GlobalVariable.L_Delay)) {
				WebUI.scrollToElement(appTile, GlobalVariable.M_Delay)
				WebUI.enhancedClick(appTile)

				WebUI.switchToWindowIndex(1)
				WebUI.waitForPageLoad(GlobalVariable.L_Delay)
			} 
			else {
				fail.markFailAndStop(appName + ' card not visible')
			}
		}
	}

	def WaitforOktaLoginPagetoLoad(TestObject UsernameinOkta) {

		for (int i = 0; i < 12; i++) {

			if (WebUI.waitForElementVisible(UsernameinOkta, 3)) {
				break
			} 
			else {

				if (i > 10) {
					FailureUtils fail = new FailureUtils()

					WebUI.comment('User Name still not Visible even after 10 seconds. So, trying to refresh the page')

					WebUI.navigateToUrl(GlobalVariable.oktaBaseUrl)
					WebUI.waitForPageLoad(GlobalVariable.VL_Delay)
					WebUI.delay(5)

					UsernameinOkta = findTestObject('Object Repository/OktaLogin/input_Username')

					if (WebUI.waitForElementVisible(UsernameinOkta, GlobalVariable.L_Delay)) {
						break
					} 
					else {
						fail.markFailAndStop('User Name still not visible even after 2 seconds after refreshing the page')
						break
					}
				}
			}
		}
	}
}