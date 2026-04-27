package custom

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement

/**
 * Reusable helpers for Dynamics 365 Cases UI.
 *
 * Notes:
 * - These keywords use WebDriver directly for flexible DOM traversal.
 * - They are locator-agnostic where possible (label-based lookups).
 */
class CaseKeywords {

	@Keyword
	List<WebElement> getCaseIdLinksFromGrid() {
		WebDriver driver = DriverFactory.getWebDriver()
		// Based on current view: Case id is rendered as a link in 2nd gridcell.
		return driver.findElements(By.xpath("//div[@role='treegrid'][1]//div[@role='rowgroup'][2]//div[@role='row']//div[@role='gridcell'][2]//a"))
	}

	@Keyword
	String clickRandomCaseFromGrid() {
		List<WebElement> links = getCaseIdLinksFromGrid()
		assert links != null && links.size() > 0 : 'No case links found in cases grid'

		int index = new Random().nextInt(links.size())
		WebElement chosen = links.get(index)
		String caseId = chosen.getText()?.trim()
		WebUI.comment("Clicked Case ID: ${caseId} (index=${index})")
		chosen.click()
		return caseId
	}

	@Keyword
	String getHeaderCaseId() {
		WebDriver driver = DriverFactory.getWebDriver()
		// Common header selector observed in your app.
		WebElement h1 = driver.findElement(By.xpath("//h1"))
		return h1.getText()?.trim()
	}

	@Keyword
	String getCentauriCaseIdLine() {
		WebDriver driver = DriverFactory.getWebDriver()
		List<WebElement> els = driver.findElements(By.xpath("//*[contains(normalize-space(.),'Centauri Case ID') and contains(normalize-space(.),'CAS-')][1]"))
		return (els && els.size() > 0) ? els.get(0).getText()?.trim() : ''
	}

	@Keyword
	String getSummaryValue(String label) {
		WebDriver driver = DriverFactory.getWebDriver()
		String xpath = """
		//*[normalize-space()='$label']/following-sibling::*[1]
		| //*[normalize-space()='$label']/ancestor::*[1]//following-sibling::*[1]
		""".trim()
		List<WebElement> els = driver.findElements(By.xpath(xpath))
		return (els && els.size() > 0) ? els.get(0).getText()?.trim() : ''
	}

	@Keyword
	String getSsnBlockText() {
		WebDriver driver = DriverFactory.getWebDriver()
		try {
			return driver.findElement(By.xpath("//*[normalize-space()='SSN #' or normalize-space()='SSN#' or normalize-space()='SSN']/ancestor::*[1]")).getText()
		} catch (Throwable t) {
			return ''
		}
	}
}
