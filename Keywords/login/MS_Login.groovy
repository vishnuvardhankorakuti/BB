package login

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.keyword.builtin.OpenBrowserKeyword
import com.kms.katalon.core.webui.keyword.builtin.WaitForElementVisibleKeyword
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import internal.GlobalVariable
import utils.BrowserUtils
import utils.MicrosoftAuthUtil

public class MS_Login {

	@Keyword
	def doLogin(String username, String encryptedPassword) {

			// ===== Test Objects =====
		TestObject txtMsUsername  = findTestObject('Object Repository/MSLogin/input_eMail')
		TestObject txtMsPass    = findTestObject('Object Repository/MSLogin/input_MS_Password')
		TestObject btnMsVerify  = findTestObject('Object Repository/MSLogin/btn_MS_Verify')
		TestObject homeTile       = findTestObject('Object Repository/BBLandingPage/tile_Appname_BB2.0')
		TestObject frame = findTestObject('Object Repository/BBLandingPage/frame_landingpage')
		TestObject bestBenefitsTile = findTestObject('Object Repository/BBLandingPage/tile_Appname_BB2.0')
		
		// ===== 1) Open the browser in new session =====
		//new BrowserUtils().openFreshSessionAndNavigate(GlobalVariable.url)
		new BrowserUtils().openBrowser(GlobalVariable.url)
		
		// ===== 4) Wait for element to visisble (username) =====
		WebUI.waitForElementVisible(txtMsUsername, GlobalVariable.L_Delay)
		
		// ===== 5) Enter username =====
		WebUI.setText(txtMsUsername, username)
		
		// Click on Next button
		WebUI.enhancedClick(findTestObject('Object Repository/MSLogin/btn_Next'))
		
		// ===== 6) Enter Password =====
		// Okta password field
		WebUI.waitForElementVisible(txtMsPass, GlobalVariable.VL_Delay)
		WebUI.setEncryptedText(txtMsPass, encryptedPassword)
		
		
		// ===== 7) Click on sign in (Verify) =====
		WebUI.waitForElementClickable(btnMsVerify, GlobalVariable.L_Delay)
		WebUI.enhancedClick(btnMsVerify)
		
		// ===== 8) Click on Yes button (Stay signed in?) =====
		new MicrosoftAuthUtil().clickKmsiYesIfPresent()
		
		
		// Click on the application		
		WebUI.waitForPageLoad(60)
		WebUI.switchToDefaultContent()		
		WebUI.waitForElementPresent(frame, 30)
		WebUI.switchToFrame(frame, 30)		
		WebUI.waitForElementClickable(bestBenefitsTile, 30)
		WebUI.click(bestBenefitsTile)
		
		// Optional: if the click causes navigation outside iframe, go back to default content
		WebUI.switchToDefaultContent()
		
		//Validate landing  page
		WebUI.waitForElementVisible(findTestObject('Object Repository/BBLandingPage/menu_Dashboard'), GlobalVariable.L_Delay)
		WebUI.verifyElementVisible(findTestObject('Object Repository/BBLandingPage/menu_Dashboard'))
		
		// Print Login is success
		print("Login success")
		}

}


