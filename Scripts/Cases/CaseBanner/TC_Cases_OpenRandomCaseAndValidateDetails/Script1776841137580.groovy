import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import org.openqa.selenium.WebDriver
import com.kms.katalon.core.webui.driver.DriverFactory

// NOTE:
// If your left-side navigation (Cases link) is inside the landing page iframe,
// you must switch to that iframe before clicking.

String baseUrl = 'https://centauribbdev.crm.dynamics.com/'
String expectedViewTitle = 'case view'

//WebUI.openBrowser('')
//WebUI.maximizeWindow()
//WebUI.navigateToUrl(baseUrl)

// 1. Login
WebUI.callTestCase(findTestCase('Test Cases/Okta_Login/TC_Login_ValidCredentials'), [:], FailureHandling.STOP_ON_FAILURE)
WebUI.delay(5)

// 2. Navigate to Cases
// Safeguard: reset to top document first
WebUI.switchToDefaultContent()

// Click Cases from your repository (under Object Repository/Cases/...)
WebUI.waitForElementClickable(findTestObject('Object Repository/BBLandingPage/menu_Cases'), 60)
WebUI.click(findTestObject('Object Repository/BBLandingPage/menu_Cases'))

// IMPORTANT: go back to default content after clicking (next pages may render outside this iframe)
WebUI.switchToDefaultContent()

// 3. Validate on Case View screen
WebUI.waitForPageLoad(60)
WebUI.waitForElementVisible(findTestObject('Object Repository/Cases/CasesView/lbl_CaseViewName'), 60)
WebUI.verifyMatch(WebUI.getText(findTestObject('Object Repository/Cases/CasesView/lbl_CaseViewName')).trim().toLowerCase(), expectedViewTitle, false)

// 4. Verify grid contains records >= 1 (read from footer "Rows: N")
WebUI.switchToDefaultContent()
WebUI.waitForElementPresent(findTestObject('Object Repository/Cases/CasesView/grid_Cases_treegrid'), 60)

WebDriver driver = DriverFactory.getWebDriver()

TestObject footerRowCountTO = new TestObject('footerRowCountTO')
footerRowCountTO.addProperty('xpath', ConditionType.EQUALS, "//*[starts-with(normalize-space(.),'Rows:')]")
WebUI.waitForElementVisible(footerRowCountTO, 60)

String footerText = WebUI.getText(footerRowCountTO).trim()
WebUI.comment("Footer row count text: ${footerText}")

int rowCount = 0
java.util.regex.Matcher m = (footerText =~ /(?i)rows\s*:\s*(\d+)/)
if (m.find()) {
	rowCount = Integer.parseInt(m.group(1))
}
WebUI.comment("Parsed row count: ${rowCount}")

WebUI.verifyGreaterThan(rowCount, 0, FailureHandling.STOP_ON_FAILURE)

// 5. Click on a random case id (only when rowCount >= 1)
String caseLinkXpath = "//div[@role='row' and @row-index]//div[@role='gridcell' and @col-id='title']//a"

TestObject anyCaseLinkTO = new TestObject('anyCaseLinkTO')
anyCaseLinkTO.addProperty('xpath', ConditionType.EQUALS, caseLinkXpath)
WebUI.waitForElementVisible(anyCaseLinkTO, 60)

List<org.openqa.selenium.WebElement> caseLinks = driver.findElements(org.openqa.selenium.By.xpath(caseLinkXpath))
WebUI.comment("Case links found: ${caseLinks.size()}")

int randomIndex = new Random().nextInt(caseLinks.size())
int oneBased = randomIndex + 1

// Click the Nth visible link directly (avoids re-finding by text)
String chosenXpath = "(${caseLinkXpath})[${oneBased}]"
TestObject chosenTO = new TestObject('chosenTO')
chosenTO.addProperty('xpath', ConditionType.EQUALS, chosenXpath)

// capture the text just for later validation
String clickedCaseId = WebUI.getText(chosenTO).trim()
WebUI.comment("Clicked Case ID: ${clickedCaseId} (index=${randomIndex})")

WebUI.waitForElementClickable(chosenTO, 30)
WebUI.click(chosenTO)

// 6. Validate navigated to correct case ID
WebUI.waitForPageLoad(60)
WebUI.waitForElementVisible(findTestObject('Object Repository/Cases/CaseDetails/lbl_CaseHeader_CaseId'), 60)

String headerCaseId = WebUI.getText(findTestObject('Object Repository/Cases/CaseDetails/lbl_CaseHeader_CaseId')).trim()
String centauriLine = ''
try {
	centauriLine = WebUI.getText(findTestObject('Object Repository/Cases/CaseDetails/lbl_CaseDetails_CentauriCaseIdLine')).trim()
} catch (Throwable t) {
	WebUI.comment('Centauri Case ID line not found - will validate with header only')
}

WebUI.verifyMatch(headerCaseId, /.*${java.util.regex.Pattern.quote(clickedCaseId)}.*/, true)
if (centauriLine) {
	WebUI.verifyMatch(centauriLine, /.*${java.util.regex.Pattern.quote(clickedCaseId)}.*/, true)
}

// 7. Validate required details are populated (Case Details summary block)
Closure<String> getSummaryValue = { String label ->
	String xpath = "//*[normalize-space()='$label']/following::*[normalize-space(.)!=''][1]"
	List els = driver.findElements(org.openqa.selenium.By.xpath(xpath))
	return (els && els.size() > 0) ? els.get(0).getText().trim() : ''
}

String ssnBlock = ''
try {
	ssnBlock = driver.findElement(org.openqa.selenium.By.xpath("//*[normalize-space()='SSN #' or normalize-space()='SSN#' or normalize-space()='SSN']/ancestor::*[1]")).getText()
} catch (Throwable t) {
	ssnBlock = ''
}

Map<String, String> details = [:]
details['Centauri Number'] = getSummaryValue('Centauri Number')
details['DOB'] = getSummaryValue('DOB')
details['Phone #'] = getSummaryValue('Phone #')
details['Client Name'] = getSummaryValue('Client Name')
details['Member ID'] = getSummaryValue('Member ID')
details['Account Owner'] = getSummaryValue('Account Owner')

WebUI.verifyNotEqual(details['Centauri Number'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyNotEqual(details['DOB'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyNotEqual(details['Phone #'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyNotEqual(details['Client Name'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyNotEqual(details['Member ID'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyNotEqual(details['Account Owner'], '', FailureHandling.CONTINUE_ON_FAILURE)
WebUI.verifyMatch(ssnBlock, /.*SSN.*/, true, FailureHandling.CONTINUE_ON_FAILURE)

WebUI.comment('===== Captured summary details =====')
details.each { k, v -> WebUI.comment("${k}: ${v}") }
WebUI.comment("SSN block: ${ssnBlock}")

WebUI.takeScreenshot()

//WebUI.closeBrowser()
