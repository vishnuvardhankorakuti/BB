package custom

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import org.openqa.selenium.By
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement

/**
 * Custom keywords for PHI Verification popup in Dynamics 365.
 */
class PHI_Verification {

	private static final int DEFAULT_TIMEOUT = 30

	@Keyword
	TestObject waitForPhiDialog(TestObject dialogObj, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(dialogObj, timeout)
		return dialogObj
	}

	@Keyword
	void searchMember(TestObject searchInputObj, String text, boolean hitEnter = true, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(searchInputObj, timeout)
		WebUI.setText(searchInputObj, text)
		if (hitEnter) {
			WebUI.sendKeys(searchInputObj, Keys.chord(Keys.ENTER))
		}
	}

	@Keyword
	String getPhiCounterText() {
		WebDriver driver = DriverFactory.getWebDriver()
		String xpath = "//*[@role='dialog' and .//*[@role='heading' and normalize-space(.)='PHI Verification']]//*[contains(normalize-space(.),'Showing result') or contains(normalize-space(.),'Showing result(s)')]"
		List<WebElement> els = driver.findElements(By.xpath(xpath))
		for (WebElement e : els) {
			String t = e.getText()?.trim()
			if (t) return t
		}
		return ''
	}

	@Keyword
	Map parseCounter(String rawText) {
		if (!rawText) return [current: null, total: null, raw: rawText]
		def m = (rawText =~ /(\d+)\s*\/\s*(\d+)/)
		if (m.find()) {
			return [current: Integer.parseInt(m.group(1)), total: Integer.parseInt(m.group(2)), raw: rawText]
		}
		return [current: null, total: null, raw: rawText]
	}

	@Keyword
	void verifyNextPrevious(TestObject nextObj, TestObject prevObj, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(nextObj, timeout)
		WebUI.waitForElementVisible(prevObj, timeout)

		String beforeTxt = getPhiCounterText()
		Map before = parseCounter(beforeTxt)
		WebUI.comment("PHI counter before paging: '${beforeTxt}' parsed=${before}")

		WebUI.click(nextObj, FailureHandling.STOP_ON_FAILURE)
		WebUI.delay(1)
		String afterNextTxt = getPhiCounterText()
		Map afterNext = parseCounter(afterNextTxt)
		WebUI.comment("PHI counter after NEXT: '${afterNextTxt}' parsed=${afterNext}")

		WebUI.click(prevObj, FailureHandling.STOP_ON_FAILURE)
		WebUI.delay(1)
		String afterPrevTxt = getPhiCounterText()
		Map afterPrev = parseCounter(afterPrevTxt)
		WebUI.comment("PHI counter after PREVIOUS: '${afterPrevTxt}' parsed=${afterPrev}")

		assert afterNextTxt != null : 'Counter text missing after NEXT'
		assert afterPrevTxt != null : 'Counter text missing after PREVIOUS'

		if (before.current != null && afterNext.current != null) {
			assert afterNext.current >= before.current : "NEXT did not move forward (or stayed). before=${before} afterNext=${afterNext}"
		}
		if (afterPrev.current != null && afterNext.current != null) {
			assert afterPrev.current <= afterNext.current : "PREVIOUS did not move back (or stayed). afterNext=${afterNext} afterPrev=${afterPrev}"
		}
	}

	@Keyword
	void clickRandomCheckboxInPhiDialog() {
		WebDriver driver = DriverFactory.getWebDriver()
		String chkXpath = "//*[@role='dialog' and .//*[@role='heading' and normalize-space(.)='PHI Verification']]//*[@role='checkbox' or self::input[@type='checkbox']]"
		List<WebElement> cbs = driver.findElements(By.xpath(chkXpath))
		assert cbs.size() > 0 : 'No checkbox found in PHI dialog.'

		int pick = new Random().nextInt(cbs.size())
		WebElement cb = cbs.get(pick)
		WebUI.comment("Selecting random checkbox index=${pick} of ${cbs.size()}")
		WebUI.executeJavaScript('arguments[0].scrollIntoView({block:"center"});', [cb])
		WebUI.delay(1)
		WebUI.executeJavaScript('arguments[0].click();', [cb])
	}
}
