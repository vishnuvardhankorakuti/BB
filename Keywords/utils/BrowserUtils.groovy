package utils

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.util.KeywordUtil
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
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import org.openqa.selenium.WebDriver
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.edge.EdgeDriver
import org.openqa.selenium.edge.EdgeOptions
import org.openqa.selenium.firefox.FirefoxDriver
import org.openqa.selenium.firefox.FirefoxOptions
import org.openqa.selenium.WindowType
import org.openqa.selenium.JavascriptExecutor
import java.nio.file.Files
import java.nio.file.Path

import internal.GlobalVariable

public class BrowserUtils {
	
	
	@Keyword
	def  openBrowser(String url) {

		WebUI.openBrowser(url)
		WebUI.maximizeWindow()
	}
	
	
	@Keyword
	def closeBrowser() {
		
		WebUI.closeBrowser()
	}
	
	@Keyword
	def openChromeIncognitoAndNavigate(String url) {
		ChromeOptions options = new ChromeOptions()
		//options.addArguments('--incognito')
		options.addArguments('--disable-notifications')

		WebDriver driver = new ChromeDriver(options)
		DriverFactory.changeWebDriver(driver)

		WebUI.navigateToUrl(url)
	}
	
	@Keyword
	def openFreshSessionAndNavigate(String url) {
  
	  // Detect browser selected in Katalon Run toolbar / Console mode
	  def executedBrowser = DriverFactory.getExecutedBrowser()
	  String browserName = executedBrowser?.getName()?.toLowerCase() ?: ""
  
	  WebDriver driver
  
	  if (browserName.contains('chrome')) {
		Path profileDir = Files.createTempDirectory('ks-chrome-profile-')
  
		ChromeOptions options = new ChromeOptions()
		options.addArguments('--disable-notifications')
		// Force a brand-new session (do NOT use your real Chrome profile)
		options.addArguments("--user-data-dir=${profileDir.toAbsolutePath().toString()}")
		options.addArguments('--no-first-run')
		options.addArguments('--no-default-browser-check')
  
		driver = new ChromeDriver(options)
  
	  } else if (browserName.contains('edge')) {
		Path profileDir = Files.createTempDirectory('ks-edge-profile-')
  
		EdgeOptions options = new EdgeOptions()
		options.addArguments('--disable-notifications')
		// Force a brand-new session (do NOT use your real Edge profile)
		options.addArguments("--user-data-dir=${profileDir.toAbsolutePath().toString()}")
		options.addArguments('--no-first-run')
		options.addArguments('--no-default-browser-check')
  
		driver = new EdgeDriver(options)
  
	  } else if (browserName.contains('firefox')) {
		// Firefox: use a temporary profile folder
		Path profileDir = Files.createTempDirectory('ks-ff-profile-')
  
		FirefoxOptions options = new FirefoxOptions()
		// Make Firefox use this temp profile
		options.addArguments('-profile')
		options.addArguments(profileDir.toAbsolutePath().toString())
  
		driver = new FirefoxDriver(options)
  
	  } else {
		// Fallback: use Katalon's normal openBrowser behavior
		WebUI.openBrowser('')
		WebUI.navigateToUrl(url)
		return
	  }
	  //open browser with applied options
	  DriverFactory.changeWebDriver(driver)	 
	  WebUI.navigateToUrl(url)
	  WebUI.maximizeWindow()
	} 
	
  }



